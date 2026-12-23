package com.clothingstore;

import com.clothingstore.repositories.persistence.order.OrderRepository;
import com.clothingstore.services.order.RepublishPendingOrdersUseCase;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs the whole API against the same MariaDB, Redis and Kafka versions as docker-compose.yml. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@TestPropertySource(properties = {"app.orders.republish-every=1h", "app.orders.republish-after=0s"})
class ShopApiIntegrationTest {

    @Container
    @ServiceConnection
    static final MariaDBContainer<?> mariadb = new MariaDBContainer<>("mariadb:11.8");

    @Container
    @ServiceConnection(name = "redis")
    static final GenericContainer<?> redis = new GenericContainer<>("redis:8.4-alpine").withExposedPorts(6379);

    @Container
    @ServiceConnection
    static final KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.1");

    private static final String PASSWORD = "long-enough-1";

    static final AtomicBoolean prometheusUp = new AtomicBoolean();

    /** A Prometheus that sees the backend and Redis up, and reports 60 seconds of uptime. */
    @DynamicPropertySource
    static void prometheus(DynamicPropertyRegistry registry) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v1/query", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            String value = query.contains("up{job=\"backend\"}") || query.contains("up{job=\"redis\"}") ? "1" : query.contains("process_uptime_seconds") ? "60" : null;
            byte[] answer = ("{\"status\":\"success\",\"data\":{\"result\":[" + (value == null ? "" : "{\"value\":[0,\"" + value + "\"]}") + "]}}").getBytes();
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(prometheusUp.get() ? 200 : 503, answer.length);
            exchange.getResponseBody().write(answer);
            exchange.close();
        });
        server.start();
        registry.add("app.monitoring.prometheus-url", () -> "http://127.0.0.1:" + server.getAddress().getPort());
    }

    @TestConfiguration
    static class OrderEvents {
        final BlockingQueue<Boolean> orderVisibleOnArrival = new LinkedBlockingQueue<>();

        @Autowired
        OrderRepository orders;

        @Bean
        BlockingQueue<Boolean> orderVisibleOnArrival() {
            return orderVisibleOnArrival;
        }

        @KafkaListener(topics = "orders", groupId = "test", properties = "auto.offset.reset=earliest")
        void on(String event) throws Exception {
            orderVisibleOnArrival.add(orders.findById(new ObjectMapper().readTree(event).get("orderId").asLong()).isPresent());
        }
    }

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    StringRedisTemplate redisTemplate;
    @Autowired
    BlockingQueue<Boolean> orderVisibleOnArrival;
    @Autowired
    RepublishPendingOrdersUseCase republishPendingOrders;

    @BeforeEach
    void cleanUp() {
        for (String table : List.of("payments", "order_items", "orders", "product_media", "product_variants", "products")) {
            jdbc.update("DELETE FROM " + table);
        }
        jdbc.update("DELETE FROM users WHERE email LIKE '%@test.vn'");
        redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();
        orderVisibleOnArrival.clear();
    }

    @Test
    void customerBuysAProduct() throws Exception {
        long variant = createProduct("ao-khoac-den", 5);
        MockHttpSession customer = login(createUser("buyer@test.vn", "USER"));

        mvc.perform(get("/api/products")).andExpect(status().isOk()).andExpect(jsonPath("$[0].slug").value("ao-khoac-den"));
        mvc.perform(get("/api/products/ao-khoac-den")).andExpect(status().isOk());
        mvc.perform(get("/api/products/khong-co")).andExpect(status().isNotFound());

        addToCart(customer, variant, 2).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1198000));
        addToCart(customer, variant, 9).andExpect(status().isBadRequest());
        send(put("/api/cart/items/" + variant).session(customer), "{\"quantity\":3}").andExpect(status().isOk()).andExpect(jsonPath("$.items[0].quantity").value(3));
        mvc.perform(get("/api/cart").session(customer)).andExpect(jsonPath("$.items.length()").value(1));

        String code = body(mvc.perform(post("/api/checkout").session(customer)).andExpect(status().isOk())).get("orderCode").asText();

        assertThat(orderVisibleOnArrival.poll(20, TimeUnit.SECONDS)).as("order row exists when its event arrives").isTrue();
        mvc.perform(get("/api/orders").session(customer)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/orders/" + code).session(customer)).andExpect(status().isOk());
        mvc.perform(get("/api/orders/ORD-NONE").session(customer)).andExpect(status().isNotFound());
        mvc.perform(post("/api/checkout").session(customer)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/loyalty/me").session(customer)).andExpect(status().isOk());

        MockHttpSession other = login(createUser("other@test.vn", "USER"));
        mvc.perform(get("/api/orders/" + code).session(other)).andExpect(status().isNotFound());

        assertThat(republishPendingOrders.execute()).isEqualTo(1);
        assertThat(orderVisibleOnArrival.poll(20, TimeUnit.SECONDS)).isTrue();
    }

    @Test
    void catalogueIsServedFromTheCacheUntilItIsEvicted() throws Exception {
        createProduct("ao-khoac-den", 5);
        String list = mvc.perform(get("/api/products")).andReturn().getResponse().getContentAsString();
        String detail = mvc.perform(get("/api/products/ao-khoac-den")).andReturn().getResponse().getContentAsString();
        jdbc.update("UPDATE products SET name = 'Changed behind the cache'");

        mvc.perform(get("/api/products")).andExpect(content().json(list, JsonCompareMode.STRICT));
        mvc.perform(get("/api/products/ao-khoac-den")).andExpect(content().json(detail, JsonCompareMode.STRICT));

        redisTemplate.opsForValue().set("catalog:products", "[\"java.util.ImmutableCollections$ListN\"]");
        mvc.perform(get("/api/products")).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Changed behind the cache"));
    }

    @Test
    void pressingCheckoutManyTimesAtOnceCreatesOneOrder() throws Exception {
        long variant = createProduct("ao-khoac-den", 50);
        MockHttpSession customer = login(createUser("buyer@test.vn", "USER"));
        addToCart(customer, variant, 1).andExpect(status().isOk());

        List<Callable<Integer>> presses = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            presses.add(() -> mvc.perform(post("/api/checkout").session(customer)).andReturn().getResponse().getStatus());
        }
        List<Integer> statuses = new ArrayList<>();
        try (var pool = Executors.newFixedThreadPool(8)) {
            for (Future<Integer> press : pool.invokeAll(presses)) {
                statuses.add(press.get());
            }
        }

        assertThat(statuses).filteredOn(code -> code == 200).hasSize(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM orders", Integer.class)).isEqualTo(1);
    }

    @Test
    void customerEditsTheCart() throws Exception {
        long variant = createProduct("ao-khoac-den", 5);
        MockHttpSession customer = login(createUser("buyer@test.vn", "USER"));
        addToCart(customer, variant, 1);

        mvc.perform(delete("/api/cart/items/" + variant).session(customer)).andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(0));
        send(put("/api/cart/items/" + variant).session(customer), "{\"quantity\":0}").andExpect(status().is4xxClientError());
    }

    @Test
    void onlyAdminsReachTheAdminApi() throws Exception {
        List<String> paths = List.of("/api/admin/products", "/api/admin/orders", "/api/admin/accounts", "/api/admin/metrics");
        MockHttpSession customer = login(createUser("buyer@test.vn", "USER"));
        for (String path : paths) {
            mvc.perform(get(path)).andExpect(status().isForbidden());
            mvc.perform(get(path).session(customer)).andExpect(status().isForbidden());
        }
        for (String path : List.of("/api/cart", "/api/orders", "/api/loyalty", "/api/auth/me")) {
            mvc.perform(get(path)).andExpect(status().isForbidden());
        }
    }

    @Test
    void adminManagesProductsAndOrders() throws Exception {
        MockHttpSession admin = login(createUser("boss@test.vn", "ADMIN"));
        JsonNode created = body(send(post("/api/admin/products").session(admin), product("ao-moi", "ACTIVE")).andExpect(status().isOk()));
        long id = created.get("id").asLong();

        send(post("/api/admin/products").session(admin), product("Áo Mới", "ACTIVE")).andExpect(status().isBadRequest());
        send(put("/api/admin/products/" + id).session(admin), product("ao-moi-2", "ACTIVE")).andExpect(status().isOk()).andExpect(jsonPath("$.slug").value("ao-moi-2"));
        mvc.perform(get("/api/admin/products").session(admin)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/admin/products/" + id).session(admin)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/products/999999").session(admin)).andExpect(status().isNotFound());
        mvc.perform(get("/api/admin/orders").session(admin)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/admin/orders/ORD-NONE").session(admin)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/admin/products/" + id).session(admin)).andExpect(status().isNoContent());
        mvc.perform(get("/api/products/ao-moi-2")).andExpect(status().isNotFound());
        mvc.perform(multipart("/api/admin/products/media").file(new MockMultipartFile("file", "run.exe", "application/octet-stream", new byte[]{1})).session(admin))
                .andExpect(status().isBadRequest());
    }

    @Test
    void erasingACustomerKeepsTheirOrdersWithoutTheirName() throws Exception {
        long customer = createUser("buyer@test.vn", "USER");
        long variant = createProduct("ao-khoac-den", 5);
        MockHttpSession session = login(customer);
        addToCart(session, variant, 1).andExpect(status().isOk());
        String code = body(mvc.perform(post("/api/checkout").session(session)).andExpect(status().isOk())).get("orderCode").asText();
        long boss = createUser("boss@test.vn", "ADMIN");
        MockHttpSession admin = login(boss);

        mvc.perform(delete("/api/admin/accounts/" + boss + "/hard").session(admin)).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/admin/accounts/" + customer + "/hard").session(admin)).andExpect(status().is2xxSuccessful());

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE id = ?", Integer.class, customer)).isZero();
        assertThat(jdbc.queryForObject("SELECT u.full_name FROM orders o JOIN users u ON u.id = o.user_id WHERE o.order_code = ?", String.class, code)).isEqualTo("Deleted user");
        assertThat(mvc.perform(get("/api/orders").session(session)).andReturn().getResponse().getStatus()).as("their open session").isIn(401, 403);
    }

    @Test
    void erasingAProductKeepsThePastOrders() throws Exception {
        long variant = createProduct("ao-khoac-den", 5);
        MockHttpSession customer = login(createUser("buyer@test.vn", "USER"));
        addToCart(customer, variant, 1).andExpect(status().isOk());
        String code = body(mvc.perform(post("/api/checkout").session(customer)).andExpect(status().isOk())).get("orderCode").asText();
        addToCart(customer, variant, 1).andExpect(status().isOk());
        long product = jdbc.queryForObject("SELECT id FROM products WHERE slug = 'ao-khoac-den'", Long.class);
        MockHttpSession admin = login(createUser("boss@test.vn", "ADMIN"));

        mvc.perform(delete("/api/admin/products/" + product + "/hard").session(admin)).andExpect(status().is2xxSuccessful());

        mvc.perform(get("/api/products/ao-khoac-den")).andExpect(status().isNotFound());
        mvc.perform(get("/api/cart").session(customer)).andExpect(jsonPath("$.items.length()").value(0));
        mvc.perform(get("/api/orders/" + code).session(customer)).andExpect(status().isOk()).andExpect(jsonPath("$.items[0].productName").value("Deleted product"));
    }

    @Test
    void metricsPageCountsTheServicesPrometheusSeesAndSurvivesWithoutIt() throws Exception {
        MockHttpSession admin = login(createUser("boss@test.vn", "ADMIN"));
        prometheusUp.set(false);
        mvc.perform(get("/api/admin/metrics").session(admin)).andExpect(status().isOk()).andExpect(jsonPath("$.summary.upServices").value(0));

        redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();
        prometheusUp.set(true);
        admin = login(jdbc.queryForObject("SELECT id FROM users WHERE email = 'boss@test.vn'", Long.class));
        mvc.perform(get("/api/admin/metrics").session(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.upServices").value(2))
                .andExpect(jsonPath("$.services[0].metrics[0].value").value(60));
    }

    @Test
    void deactivatingAnAccountEndsItsOpenSession() throws Exception {
        MockHttpSession admin = login(createUser("boss@test.vn", "ADMIN"));
        long buyer = createUser("buyer@test.vn", "USER");
        MockHttpSession customer = login(buyer);
        mvc.perform(get("/api/cart").session(customer)).andExpect(status().isOk());

        send(put("/api/admin/accounts/" + buyer + "/status").session(admin), "{\"status\":\"INACTIVE\"}").andExpect(status().isOk());

        mvc.perform(get("/api/cart").session(customer)).andExpect(status().isForbidden());
    }

    @Test
    void removingTheAdminRoleTakesEffectAtOnce() throws Exception {
        MockHttpSession admin = login(createUser("boss@test.vn", "ADMIN"));
        long second = createUser("second@test.vn", "ADMIN");
        MockHttpSession secondAdmin = login(second);
        mvc.perform(get("/api/admin/accounts").session(secondAdmin)).andExpect(status().isOk());

        send(put("/api/admin/accounts/" + second + "/role").session(admin), "{\"role\":\"USER\"}").andExpect(status().isOk());

        mvc.perform(get("/api/admin/accounts").session(secondAdmin)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/admin/accounts/" + second + "/hard").session(admin)).andExpect(status().isNoContent());
    }

    @Test
    void registersThenBlocksPasswordGuessing() throws Exception {
        String credentials = "{\"email\":\"new@test.vn\",\"password\":\"" + PASSWORD + "\",\"fullName\":\"New\"}";
        send(post("/api/auth/register"), credentials).andExpect(status().isOk());
        send(post("/api/auth/register"), credentials).andExpect(status().isBadRequest());
        send(post("/api/auth/login"), credentials).andExpect(status().isForbidden());

        String guess = "{\"email\":\"new@test.vn\",\"password\":\"wrong-guess\"}";
        jdbc.update("UPDATE users SET status='ACTIVE' WHERE email='new@test.vn'");
        for (int i = 0; i < 10; i++) {
            send(post("/api/auth/login"), guess).andExpect(status().isUnauthorized());
        }
        send(post("/api/auth/login"), credentials).andExpect(status().isTooManyRequests());
    }

    @Test
    void answersBadRequestsWithTheRightStatus() throws Exception {
        send(post("/api/auth/login"), "{broken").andExpect(status().isBadRequest());
        mvc.perform(get("/api/health")).andExpect(status().isOk());
        mvc.perform(put("/api/products")).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/api/nothing-here")).andExpect(status().isNotFound());
    }

    private long createUser(String email, String role) throws Exception {
        send(post("/api/auth/register"), "{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\",\"fullName\":\"Test\"}").andExpect(status().isOk());
        jdbc.update("UPDATE users SET status='ACTIVE', role=? WHERE email=?", role, email);
        return jdbc.queryForObject("SELECT id FROM users WHERE email=?", Long.class, email);
    }

    private MockHttpSession login(long userId) throws Exception {
        String email = jdbc.queryForObject("SELECT email FROM users WHERE id=?", String.class, userId);
        return (MockHttpSession) send(post("/api/auth/login"), "{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}")
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
    }

    private long createProduct(String slug, int stock) {
        jdbc.update("INSERT INTO products(name,slug,description,category,price,status) VALUES('Áo',?,'Mô tả','JACKET',599000,'ACTIVE')", slug);
        Long product = jdbc.queryForObject("SELECT id FROM products WHERE slug=?", Long.class, slug);
        jdbc.update("INSERT INTO product_variants(product_id,size,color,sku,price,stock_quantity,status) VALUES(?,'M','Đen',?,599000,?,'ACTIVE')", product, slug + "-M", stock);
        return jdbc.queryForObject("SELECT id FROM product_variants WHERE sku=?", Long.class, slug + "-M");
    }

    private String product(String slug, String status) {
        return """
                {"name":"Áo mới","slug":"%s","description":"Mô tả","category":"JACKET","price":599000,"status":"%s",
                 "variants":[{"id":0,"size":"M","color":"Đen","sku":"%s-M","price":599000,"stockQuantity":3,"status":"ACTIVE"}],
                 "media":[{"id":0,"objectKey":"products/a.jpg","url":"http://cdn/a.jpg","altText":"Áo","sortOrder":1}]}
                """.formatted(slug, status, slug);
    }

    private ResultActions addToCart(MockHttpSession session, long variant, int quantity) throws Exception {
        return send(post("/api/cart/items").session(session), "{\"productSlug\":\"ao-khoac-den\",\"variantId\":" + variant + ",\"quantity\":" + quantity + "}");
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String content) throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(content));
    }

    private JsonNode body(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsString());
    }
}
