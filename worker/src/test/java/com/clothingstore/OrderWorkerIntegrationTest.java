package com.clothingstore;

import com.clothingstore.models.order.Order;
import com.clothingstore.models.order.OrderItem;
import com.clothingstore.models.order.OrderStatus;
import com.clothingstore.models.payment.Payment;
import com.clothingstore.models.payment.PaymentStatus;
import com.clothingstore.models.product.ProductCategory;
import com.clothingstore.models.user.User;
import com.clothingstore.models.user.UserRole;
import com.clothingstore.repositories.payment.PaymentProvider;
import com.clothingstore.repositories.persistence.order.OrderRepository;
import com.clothingstore.repositories.persistence.payment.PaymentRepository;
import com.clothingstore.repositories.persistence.product.ProductJpaEntity;
import com.clothingstore.repositories.persistence.product.ProductMediaJpaEntity;
import com.clothingstore.repositories.persistence.product.ProductVariantJpaEntity;
import com.clothingstore.repositories.persistence.user.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.utility.MountableFile;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;

/** Sends real order events through the same MariaDB, Redis and Kafka versions as docker-compose.yml. */
@SpringBootTest
@Testcontainers
class OrderWorkerIntegrationTest {

    /** The backend owns the schema, so the test loads the backend's migration instead of keeping a second copy. */
    @Container
    @ServiceConnection
    static final MariaDBContainer<?> mariadb = new MariaDBContainer<>("mariadb:11.8").withCopyFileToContainer(
            MountableFile.forHostPath("../backend/src/main/resources/db/migration/V1__create_catalog_tables.sql"),
            "/docker-entrypoint-initdb.d/schema.sql");

    @Container
    @ServiceConnection(name = "redis")
    static final GenericContainer<?> redis = new GenericContainer<>("redis:8.4-alpine").withExposedPorts(6379);

    @Container
    @ServiceConnection
    static final KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.1");

    @TestConfiguration
    static class DeadLetters {
        @Bean
        BlockingQueue<String> deadLetters() {
            return new LinkedBlockingQueue<>();
        }

        @Bean
        DeadLetterProbe deadLetterProbe(BlockingQueue<String> deadLetters) {
            return new DeadLetterProbe(deadLetters);
        }
    }

    record DeadLetterProbe(BlockingQueue<String> deadLetters) {
        @KafkaListener(topics = "orders-dlt", groupId = "test", properties = "auto.offset.reset=earliest")
        void on(String event) {
            deadLetters.add(event);
        }
    }

    @Autowired
    KafkaTemplate<Object, Object> kafkaTemplate;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    StringRedisTemplate redisTemplate;
    @Autowired
    BlockingQueue<String> deadLetters;
    @Autowired
    OrderRepository orderRepository;
    @Autowired
    PaymentRepository paymentRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    EntityManager entityManager;
    @Autowired
    TransactionTemplate transactions;
    @MockitoSpyBean
    PaymentProvider paymentProvider;

    @BeforeEach
    void cleanUp() {
        for (String table : List.of("loyalty_transactions", "loyalty_accounts", "notifications", "inventory_transactions",
                "payments", "order_items", "orders", "product_media", "product_variants", "products", "users")) {
            jdbc.update("DELETE FROM " + table);
        }
        jdbc.update("INSERT INTO users(id, email, password_hash, full_name, role, status) VALUES (7, 'buyer@test.vn', 'x', 'Buyer', 'USER', 'ACTIVE')");
        jdbc.update("INSERT INTO products(id, name, slug, description, category, price, status) VALUES (1, 'Shirt', 'shirt', 'd', 'SHIRT', 299000, 'ACTIVE')");
        jdbc.update("INSERT INTO product_variants(id, product_id, size, color, sku, price, stock_quantity, status) VALUES (101, 1, 'M', 'Black', 'SHIRT-M', 299000, 5, 'ACTIVE')");
        deadLetters.clear();
    }

    @Test
    void paidOrderTakesStockAddsPointsAndConfirms() {
        redisTemplate.opsForValue().set("catalog:product:shirt", "{}", Duration.ofMinutes(10));
        redisTemplate.opsForValue().set("catalog:product:other", "{}", Duration.ofMinutes(10));
        redisTemplate.opsForValue().set("catalog:products", "[]", Duration.ofMinutes(10));
        createOrder(1, 2);

        send(1);

        awaitStatus(1, "PAID");
        assertThat(stock()).isEqualTo(3);
        assertThat(count("SELECT points FROM loyalty_accounts WHERE user_id = 7")).isEqualTo(59);
        assertThat(count("SELECT COUNT(*) FROM notifications WHERE order_id = 1")).isEqualTo(1);
        await().atMost(Duration.ofSeconds(5)).until(() -> !redisTemplate.hasKey("catalog:product:shirt"));
        assertThat(redisTemplate.hasKey("catalog:product:other")).as("products outside the order stay cached").isTrue();
        assertThat(redisTemplate.getExpire("catalog:products")).as("the list is refreshed soon").isLessThanOrEqualTo(5);
    }

    @Test
    void sameEventTwiceIsProcessedOnce() {
        createOrder(1, 2);
        send(1);
        send(1);
        createOrder(2, 1);
        send(2);

        awaitStatus(2, "PAID");
        assertThat(stock()).isEqualTo(2);
        assertThat(count("SELECT COUNT(*) FROM loyalty_transactions WHERE order_id = 1")).isEqualTo(1);
    }

    @Test
    void orderBeyondStockFailsAndLeavesStockAlone() {
        createOrder(1, 6);

        send(1);

        awaitStatus(1, "PAYMENT_FAILED");
        assertThat(stock()).isEqualTo(5);
        assertThat(count("SELECT COUNT(*) FROM payments WHERE status = 'FAILED'")).isEqualTo(1);
    }

    @Test
    void declinedPaymentPutsTheStockBack() {
        doReturn(PaymentStatus.FAILED).when(paymentProvider).charge(any(), any());
        createOrder(1, 2);

        send(1);

        awaitStatus(1, "PAYMENT_FAILED");
        assertThat(stock()).isEqualTo(5);
        assertThat(count("SELECT COUNT(*) FROM inventory_transactions WHERE order_id = 1")).as("taken and returned").isEqualTo(2);
        assertThat(count("SELECT COUNT(*) FROM loyalty_transactions")).isZero();
    }

    @Test
    void paymentServiceDownForAMomentDoesNotLoseTheOrder() {
        doThrow(new IllegalStateException("down")).doCallRealMethod().when(paymentProvider).charge(any(), any());
        createOrder(1, 2);

        send(1);

        awaitStatus(1, "PAID");
        assertThat(stock()).as("the failed attempt was rolled back").isEqualTo(3);
    }

    @Test
    void eventThatOvertakesItsOrderIsRetried() throws Exception {
        send(1);
        Thread.sleep(700);
        createOrder(1, 1);

        awaitStatus(1, "PAID");
    }

    @Test
    void eventsThatNeverSucceedAreParkedAndDoNotBlockTheNextOne() throws Exception {
        kafkaTemplate.send("orders", "not json");
        createOrder(1, 1);
        send(1);

        assertThat(deadLetters.poll(40, TimeUnit.SECONDS)).isEqualTo("not json");
        awaitStatus(1, "PAID");
    }

    @Test
    void savedOrderComesBackWithEveryFieldAndItem() {
        LocalDateTime at = LocalDateTime.of(2026, 12, 23, 10, 30);
        OrderItem shirt = new OrderItem(null, 101L, "shirt", "Shirt", "M", "Black", new BigDecimal("299000.00"), 2, new BigDecimal("598000.00"));
        Order saved = orderRepository.save(new Order(null, "ORD-NEW", 7L, OrderStatus.PENDING_PAYMENT,
                new BigDecimal("598000.00"), new BigDecimal("628000.00"), at, at, List.of(shirt)));

        assertThat(saved.id()).isNotNull();
        Order found = orderRepository.findById(saved.id()).orElseThrow();
        assertThat(found).usingRecursiveComparison().ignoringFields("id", "items.id").isEqualTo(
                new Order(null, "ORD-NEW", 7L, OrderStatus.PENDING_PAYMENT, new BigDecimal("598000.00"), new BigDecimal("628000.00"), at, at, List.of(shirt)));
        assertThat(found.items()).allSatisfy(item -> assertThat(item.id()).isNotNull());
    }

    @Test
    void paymentIsSavedOncePerOrderAndKeepsItsReference() {
        createOrder(1, 1);
        jdbc.update("DELETE FROM payments");
        LocalDateTime at = LocalDateTime.of(2026, 1, 5, 10, 30);
        paymentRepository.save(new Payment(null, 1L, "COD", PaymentStatus.PENDING, new BigDecimal("299000.00"), null, at, at));

        paymentRepository.updateStatus(1L, PaymentStatus.SUCCESS, "COD-1");

        Payment found = paymentRepository.findByOrderId(1L).orElseThrow();
        assertThat(found.status()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(found.transactionRef()).isEqualTo("COD-1");
        assertThat(found.amount()).isEqualByComparingTo("299000");
        assertThat(found.createdAt()).isEqualTo(at);
        assertThat(found.updatedAt()).isAfter(at);
        assertThat(paymentRepository.findByOrderId(2L)).isEmpty();
    }

    @Test
    void userIsFoundByEmailAndUpdatedInPlace() {
        User buyer = userRepository.findByEmail("buyer@test.vn").orElseThrow();
        assertThat(buyer).isEqualTo(new User(7L, "buyer@test.vn", "x", "Buyer", UserRole.USER, "ACTIVE"));

        userRepository.save(new User(7L, "buyer@test.vn", "y", "Buyer Two", UserRole.ADMIN, "LOCKED"));

        assertThat(userRepository.findById(7L)).contains(new User(7L, "buyer@test.vn", "y", "Buyer Two", UserRole.ADMIN, "LOCKED"));
        assertThat(userRepository.existsByEmail("buyer@test.vn")).isTrue();
        assertThat(userRepository.existsByEmail("nobody@test.vn")).isFalse();
        assertThat(count("SELECT COUNT(*) FROM users")).isEqualTo(1);
    }

    @Test
    void productIsStoredWithItsVariantsAndMediaInOrder() {
        Long id = transactions.execute(status -> {
            ProductJpaEntity product = new ProductJpaEntity();
            product.setName("Jacket");
            product.setSlug("jacket");
            product.setDescription("warm");
            product.setCategory(ProductCategory.JACKET);
            product.setPrice(new BigDecimal("499000.00"));
            product.setStatus("ACTIVE");
            product.addVariant(variant("L", "JACKET-L", 4));
            product.addVariant(variant("M", "JACKET-M", 0));
            product.addMedia(media("back.webp", 2));
            product.addMedia(media("front.webp", 1));
            entityManager.persist(product);
            return product.getId();
        });

        transactions.executeWithoutResult(status -> {
            ProductJpaEntity found = entityManager.find(ProductJpaEntity.class, id);
            assertThat(found).extracting(ProductJpaEntity::getName, ProductJpaEntity::getSlug, ProductJpaEntity::getDescription,
                    ProductJpaEntity::getCategory, ProductJpaEntity::getStatus).containsExactly("Jacket", "jacket", "warm", ProductCategory.JACKET, "ACTIVE");
            assertThat(found.getPrice()).isEqualByComparingTo("499000");
            assertThat(found.getVariants()).extracting(ProductVariantJpaEntity::getSku, ProductVariantJpaEntity::getSize,
                    ProductVariantJpaEntity::getColor, ProductVariantJpaEntity::getStockQuantity)
                    .containsExactly(org.assertj.core.groups.Tuple.tuple("JACKET-L", "L", "Navy", 4), org.assertj.core.groups.Tuple.tuple("JACKET-M", "M", "Navy", 0));
            assertThat(found.getMedia()).as("sorted by sort_order").extracting(ProductMediaJpaEntity::getUrl).containsExactly("/front.webp", "/back.webp");
            assertThat(found.getMedia()).allSatisfy(item -> assertThat(item.getProduct().getId()).isEqualTo(id));
        });
    }

    private static ProductVariantJpaEntity variant(String size, String sku, int stock) {
        ProductVariantJpaEntity variant = new ProductVariantJpaEntity();
        variant.setSize(size);
        variant.setColor("Navy");
        variant.setSku(sku);
        variant.setPrice(new BigDecimal("499000.00"));
        variant.setStockQuantity(stock);
        return variant;
    }

    private static ProductMediaJpaEntity media(String key, int sortOrder) {
        ProductMediaJpaEntity media = new ProductMediaJpaEntity();
        media.setObjectKey(key);
        media.setUrl("/" + key);
        media.setAltText("Jacket");
        media.setSortOrder(sortOrder);
        return media;
    }

    private void createOrder(long id, int quantity) {
        jdbc.update("INSERT INTO orders(id, order_code, user_id, status, subtotal, total, created_at, updated_at) VALUES (?, ?, 7, 'PENDING_PAYMENT', ?, ?, NOW(), NOW())",
                id, "ORD-" + id, 299000 * quantity, 299000 * quantity);
        jdbc.update("INSERT INTO payments(order_id, provider, status, amount, created_at, updated_at) VALUES (?, 'COD', 'PENDING', ?, NOW(), NOW())", id, 299000 * quantity);
        jdbc.update("INSERT INTO order_items(order_id, variant_id, product_slug, product_name, size, color, unit_price, quantity, line_total) VALUES (?, 101, 'shirt', 'Shirt', 'M', 'Black', 299000, ?, ?)",
                id, quantity, 299000 * quantity);
    }

    private void send(long orderId) {
        kafkaTemplate.send("orders", "{\"orderId\":" + orderId + "}");
    }

    private void awaitStatus(long orderId, String status) {
        await().atMost(Duration.ofSeconds(40)).pollInterval(Duration.ofMillis(200)).untilAsserted(() ->
                assertThat(jdbc.queryForList("SELECT status FROM orders WHERE id = ?", String.class, orderId)).containsExactly(status));
    }

    private int stock() {
        return count("SELECT stock_quantity FROM product_variants WHERE id = 101");
    }

    private int count(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }
}
