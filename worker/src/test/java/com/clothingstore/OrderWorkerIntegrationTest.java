package com.clothingstore;

import com.clothingstore.models.payment.PaymentStatus;
import com.clothingstore.repositories.payment.PaymentProvider;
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
import org.testcontainers.utility.MountableFile;

import java.time.Duration;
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
