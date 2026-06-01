# Backend Explanation

## Vai trò

Backend là Spring Boot Core API cho hệ thống bán quần áo. Backend giữ catalog sản phẩm, auth session cookie Admin/User, cart Redis theo user, admin API CRUD sản phẩm kèm upload ảnh MinIO, admin metrics API, admin order dashboard API và checkout order/payment. Backend chỉ publish order event sang Kafka; worker riêng ở root module `worker/` xử lý tồn kho, COD payment, notification, loyalty.

## Cấu trúc

```text
backend/
├── src/main/java/com/clothingstore/
│   ├── ClothingStoreApplication.java     ← main Spring Boot
│   ├── controllers/                      ← REST controllers và web request helpers
│   │   ├── product/                      ← ProductController
│   │   ├── auth|cart|checkout|loyalty/   ← API user/auth/cart/order/loyalty
│   │   └── admin/                        ← Admin product/account/order/metrics controllers
│   ├── dtos/                             ← Request/response API contracts
│   │   ├── product|auth|cart|checkout/   ← Public API DTOs
│   │   └── admin/                        ← Admin request/response DTOs
│   ├── services/                         ← Use cases/services nghiệp vụ
│   │   ├── product/                      ← Catalog + admin product use cases
│   │   ├── auth|cart|checkout|health/    ← Auth, cart, checkout, health services
│   │   └── order|user/admin/             ← Admin order/user use cases
│   ├── repositories/                     ← Data/integration boundary
│   │   ├── persistence/                  ← Domain-scoped Repository interfaces, RepositoryImpl, JPA repositories
│   │   ├── cache/                        ← CatalogCache, CartCache + Redis implementations
│   │   ├── messaging/                    ← OrderEventPublisher + Kafka publisher
│   │   └── storage/                      ← ObjectStorage + MinIO implementation
│   ├── models/                           ← Domain models/enums và JPA entities
│   │   ├── product|user|cart/            ← Product/user/cart models
│   │   └── order|payment|loyalty|health/ ← Order/payment/loyalty/health models
│   ├── middlewares/                      ← Security/auth và global API error handling
│   └── configs/                          ← Redis config, seed runner
├── src/main/resources/application.yml
├── src/main/resources/db/migration/      ← Flyway bootstrap schema, hiện squash thành một `V1` duy nhất
└── src/test/                             ← Focused controller/middleware/service/DTO tests
```

## Endpoint hiện có

| Method | Path | Mục đích |
|---|---|---|
| GET | `/api/health` | Health check cho Core API |
| GET | `/api/products` | Danh sách sản phẩm active |
| GET | `/api/products/{slug}` | Chi tiết sản phẩm theo slug |
| POST | `/api/auth/register` | Đăng ký user role `USER`, trạng thái ban đầu `INACTIVE` chờ admin kích hoạt |
| POST | `/api/auth/login` | Đăng nhập bằng session cookie, chặn tài khoản `INACTIVE` |
| POST | `/api/auth/logout` | Hủy session |
| GET | `/api/auth/me` | User hiện tại |
| GET | `/api/cart` | Xem cart Redis của user đăng nhập |
| POST | `/api/cart/items` | Thêm item vào cart |
| PUT | `/api/cart/items/{variantId}` | Cập nhật số lượng |
| DELETE | `/api/cart/items/{variantId}` | Xóa item |
| GET/POST/PUT/DELETE | `/api/admin/products/**` | Admin CRUD sản phẩm; `DELETE /api/admin/products/{id}` soft-delete/inactive, `DELETE /api/admin/products/{id}/hard` xóa vĩnh viễn kèm dọn media/cache/cart và ẩn danh order item snapshot |
| POST | `/api/admin/products/media` | Admin upload ảnh sản phẩm lên MinIO |
| GET/PUT/DELETE | `/api/admin/accounts/**` | Admin quản lý tài khoản: xem danh sách, đổi role, active/inactive tài khoản khác; `DELETE /api/admin/accounts/{id}/hard` xóa vĩnh viễn tài khoản khác, chặn tự xóa bản thân |
| GET | `/api/admin/metrics` | Admin xem metrics tổng hợp toàn stack từ Prometheus: frontend, NGINX, backend, worker, MariaDB, Redis, Kafka, MinIO, Prometheus và ops UIs |
| GET | `/api/admin/orders` | Admin xem toàn bộ đơn hàng |
| GET | `/api/admin/orders/{orderCode}` | Admin xem chi tiết bất kỳ đơn hàng |
| POST | `/api/checkout` | Tạo order/payment từ cart Redis của user đăng nhập |
| GET | `/api/orders` | Danh sách đơn hàng của user đăng nhập |
| GET | `/api/orders/{orderCode}` | Chi tiết đơn hàng của user đăng nhập |
| GET | `/api/loyalty/me` | Điểm thành viên hiện tại của user đăng nhập |
| GET | `/actuator/health` | Spring Actuator health cho Docker/ops |

## Catalog flow

```text
controllers/product/ProductController
→ services/product/ListProductsUseCase / GetProductDetailUseCase
→ repositories/cache/CatalogCache
→ repositories/persistence/product/ProductRepository
→ repositories/persistence/product/ProductRepositoryImpl
→ repositories/persistence/product/ProductJpaRepository
→ models/product JPA entities
→ MariaDB
```

Cache Redis dùng key `catalog:products` và `catalog:product:{slug}` với TTL 10 phút. Admin create/update/delete product evict catalog cache để public catalog đọc lại từ MariaDB.

## Auth và role

Spring Security dùng session cookie. Public API gồm health, catalog, login/register. `/api/cart/**` yêu cầu đăng nhập; `/api/admin/**` yêu cầu role `ADMIN`. Register tạo role `USER` với status `INACTIVE`, không cho trùng email và trả `400` kèm message lỗi từ use case; user chỉ login được sau khi admin kích hoạt. Login với tài khoản inactive trả `Tài khoản chưa được kích hoạt`; dev admin seed là `admin@clothingstore.local` / `admin123`.

User lưu ở bảng `users`, password hash bằng BCrypt. CSRF đang tắt cho MVP API same-origin qua NGINX để POST/PUT/DELETE đơn giản trong Phase 3.

## Cart flow

```text
CartController
→ Cart use cases
→ CartCache port
→ Redis key cart:user:{userId}
```

Cart lưu snapshot product/variant/image/price theo user, TTL 7 ngày, không ghi MariaDB. Khi add, backend chỉ nhận variant `ACTIVE` của product `ACTIVE` và validate quantity không vượt stock; checkout cũng reject variant inactive/stale/vượt stock rồi xóa cart để user không giữ item không còn bán.

## Admin product/account CRUD

`/api/admin/products/**` dùng ProductRepository hiện có để list/create/update/soft-delete sản phẩm. Create/update validate slug là một URL segment an toàn chỉ gồm chữ thường, số và dấu gạch ngang; slug có `/`, khoảng trắng, query/hash hoặc ký tự path khác bị trả `400` để không tạo link catalog sai route. `DELETE /api/admin/products/{id}` vẫn là soft delete bằng `status=INACTIVE`; public catalog chỉ trả product `ACTIVE`. Product vẫn có status tổng, và từng variant cũng có `status` riêng để admin tắt/mở từng size/màu; cart/checkout chỉ chấp nhận variant `ACTIVE`. Admin product form gửi toàn bộ list variants/media; JPA product dùng cascade + orphan removal để lưu lại children.

`DELETE /api/admin/products/{id}/hard` xóa vĩnh viễn sản phẩm: xóa ảnh MinIO theo `objectKey`, xóa Redis cart có chứa product/variant đó, evict catalog cache, ẩn danh `order_items.product_slug/product_name` để giữ lịch sử đơn hàng, xóa `inventory_transactions` theo variant rồi xóa product/variant/media khỏi MariaDB. Kafka topic/record không bị xóa vì Kafka được giữ như event log.

`/api/admin/accounts/**` dùng UserRepository để list toàn bộ tài khoản, đổi role `ADMIN`/`USER` và đổi status `ACTIVE`/`INACTIVE`. Backend chặn admin tự đổi role hoặc tự active/inactive chính mình để tránh tự khóa quyền quản trị. Hai email `admin@clothingstore.local` và `deleted-user@clothingstore.local` là tài khoản hệ thống: không thể đổi role, đổi status hoặc hard-delete qua admin API. Tombstone `deleted-user@clothingstore.local` được seed sẵn từ `V1` với role `USER`, status `INACTIVE` để không đăng nhập được, và được hệ thống giữ đúng trạng thái này khi dùng làm fallback nhận lịch sử đơn hàng ẩn danh. `DELETE /api/admin/accounts/{id}/hard` xóa vĩnh viễn tài khoản thường khác, chặn tự xóa bản thân, xóa cart Redis và loyalty account của user, xóa notifications, chuyển orders/loyalty transactions sang tombstone user để giữ lịch sử đơn hàng nhưng ẩn danh tài khoản đã xóa.

`POST /api/admin/products/media` nhận multipart image `jpg/jpeg/png/webp`, upload vào MinIO qua `ObjectStorage`, trả `objectKey` + public `url` để form gắn vào product media. Hard-delete product gọi `ObjectStorage.delete(objectKey)` để xóa object tương ứng khỏi MinIO.

## Checkout / order / payment flow

```text
CheckoutController
→ CheckoutUseCase
→ CartCache Redis cart:user:{userId}
→ ProductRepository validate variant hiện tại
→ OrderRepository + PaymentRepository
→ MariaDB orders/order_items/payments
→ OrderEventPublisher
→ Kafka topic orders
```

Checkout yêu cầu session đăng nhập, reject cart rỗng hoặc item stale/variant inactive/vượt stock, recompute tổng tiền từ variant hiện tại, tạo order `PENDING_PAYMENT` và payment provider `COD` status `PENDING`. Sau khi tạo order/payment thành công, backend xóa Redis cart của user; nếu cart bị reject do item không còn hợp lệ, backend cũng xóa cart để tránh checkout lại item cũ khi admin inactive sản phẩm, hết tồn kho hoặc chỉnh sửa variant.

`GET /api/orders` và `GET /api/orders/{orderCode}` chỉ trả đơn thuộc user hiện tại. `GET /api/admin/orders` và `GET /api/admin/orders/{orderCode}` trả order cho admin toàn hệ thống. Payment được load từ `payments` theo `order_id`.

## Kafka order worker

`KafkaOrderEventPublisher` trong backend publish JSON `{ orderId, orderCode }` vào topic `orders`. Backend không chứa Kafka consumer xử lý order; Docker Compose tách `backend` và `worker`: backend build từ `backend/` và chỉ chạy Core API/publisher, worker build từ `worker/`, bật Kafka listener bằng `APP_WORKER_KAFKA_LISTENERS_ENABLED=true` và export metrics riêng cho Prometheus scrape.

Chi tiết worker, order event handling, inventory/COD/notification/loyalty side effects và idempotency nằm trong `docs/explanations/worker-explanation.md`.

## Monitoring

Backend export Prometheus metrics qua `/actuator/prometheus` nhờ Micrometer registry. Endpoint này không được route công khai qua NGINX; Prometheus scrape nội bộ Docker từ service `backend` và `worker`.

Admin dashboard không gọi Prometheus trực tiếp từ browser. Frontend gọi `/api/admin/metrics`, backend đọc snapshot Redis `admin:metrics:snapshot` TTL 10 giây nếu còn hạn; khi cache miss/cache lỗi, backend query Prometheus HTTP API (`PROMETHEUS_URL`, mặc định `http://prometheus:9090`), lưu snapshot ngắn hạn rồi trả metrics gọn cho frontend.

## Seed ảnh sản phẩm

`configs/seed/CatalogSeedRunner` chạy khi `APP_SEED_ENABLED=true`, DB chưa có product và `APP_SEED_ASSETS_PATH` tồn tại.

Seed flow:

```text
local seed images
→ suy đoán category/name/price/variant từ filename prefix
→ upload MinIO bucket clothes
→ lưu products/product_variants/product_media vào MariaDB
```

Prefix seed:

| Prefix | Category | Giá seed |
|---|---|---:|
| `hd*` | `HOODIE` | 399000 |
| `jk*` | `JACKET` | 599000 |
| `pc*` | `PANTS` | 349000 |
| `qj*` | `JEANS` | 449000 |
| `si*` | `SHIRT` | 299000 |

Mỗi product có variant size `S/M/L/XL`, tồn kho `20` mỗi variant.

## Database schema

Flyway hiện bootstrap toàn bộ schema từ một file `V1__create_catalog_tables.sql`, tạo các bảng `users`, `products`, `product_variants`, `product_media`, `orders`, `order_items`, `payments`, `inventory_transactions`, `notifications`, `loyalty_accounts`, `loyalty_transactions`, seed admin mặc định và seed sẵn tombstone user `deleted-user@clothingstore.local`. `product_variants` có `status` riêng để tắt/mở từng variant bên cạnh `products.status` tổng. Worker là service ghi `inventory_transactions` và `notifications`. Order item snapshot lưu product slug/name, size/color, unit price, quantity và line total tại thời điểm checkout.

## Runtime config

Config đọc từ env trong `application.yml`:

- MariaDB: `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.
- Kafka: `SPRING_KAFKA_BOOTSTRAP_SERVERS`.
- Redis: `SPRING_DATA_REDIS_HOST`, `SPRING_DATA_REDIS_PORT`.
- MinIO: `MINIO_ENDPOINT`, `MINIO_PUBLIC_ENDPOINT`, `MINIO_ACCESS_KEY`, `MINIO_SECRET_KEY`, `MINIO_BUCKET`.
- Seed: `APP_SEED_ENABLED`, `APP_SEED_ASSETS_PATH`.
- Monitoring: `PROMETHEUS_URL`, `MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE`.
- Session cookie: `SERVER_SERVLET_SESSION_COOKIE_NAME`, `SERVER_SERVLET_SESSION_COOKIE_HTTP_ONLY`, `SERVER_SERVLET_SESSION_COOKIE_SECURE`, `SERVER_SERVLET_SESSION_COOKIE_SAME_SITE`.

Phase 7 chuyển các giá trị runtime quan trọng sang env tập trung từ `.env`/`.env.example`. Production nên đặt cookie `Secure=true`, giữ `HttpOnly=true`, và chỉ expose actuator cần thiết cho Docker health/Prometheus scrape nội bộ.

*Tài liệu phản ánh trạng thái backend hiện tại sau Phase 8 và các refactor cấu trúc Layered backend/worker.*
