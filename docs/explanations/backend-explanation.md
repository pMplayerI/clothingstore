# Backend Explanation

## Vai trò

Backend là Spring Boot Core API cho hệ thống bán quần áo. Phase 7 hiện đã tách worker thành root module `worker/`; backend giữ catalog sản phẩm, auth session cookie Admin/User, cart Redis theo user, admin API CRUD sản phẩm kèm upload ảnh MinIO, admin metrics API, admin order dashboard API và checkout order/payment. Backend chỉ publish order event sang Kafka; worker riêng xử lý tồn kho, COD payment, notification, loyalty.

## Cấu trúc

```text
backend/
├── src/main/java/com/clothingstore/
│   ├── ClothingStoreApplication.java     ← main
│   ├── domain/                           ← Entity/value object/business rule thuần
│   │   ├── product/                      ← Product, variant, media, category
│   │   ├── user/                         ← User + role
│   │   ├── cart/                         ← Cart + cart item snapshot
│   │   ├── order/                        ← Order + order items/status
│   │   ├── payment/                      ← Payment + status
│   │   └── loyalty/                      ← Loyalty account/transaction domain
│   ├── application/                      ← Use cases/services
│   │   ├── product/                      ← Catalog + admin product use cases
│   │   ├── auth/                         ← Register/current user use cases
│   │   ├── cart/                         ← Cart Redis use cases
│   │   ├── checkout/                     ← Checkout/list/detail order use cases
│   │   └── order/admin/                  ← Admin list/detail order use cases
│   ├── ports/                            ← Interfaces cho adapter hạ tầng
│   │   ├── cache/                        ← CatalogCache, CartCache
│   │   ├── persistence/                  ← Product/User/Order/Payment/Loyalty repositories
│   │   ├── messaging/                    ← OrderEventPublisher
│   │   └── storage/                      ← ObjectStorage
│   └── adapters/                         ← Web, persistence, cache, storage, messaging, seed
│       ├── web/product/                  ← ProductController + response schemas
│       ├── web/auth|cart|checkout|admin/ ← Auth, cart, checkout/order, admin product/media/metrics controllers
│       ├── persistence/product|user|order|payment|loyalty/ ← JPA adapters
│       ├── security/                     ← Spring Security session config
│       ├── cache/                        ← Redis cache adapters
│       ├── storage/                      ← MinIO adapter
│       └── seed/                         ← Catalog seed runner
├── src/main/resources/application.yml
├── src/main/resources/db/migration/      ← Flyway schema migrations
└── src/test/                             ← Tests tối thiểu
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
| GET/POST/PUT/DELETE | `/api/admin/products/**` | Admin CRUD sản phẩm |
| POST | `/api/admin/products/media` | Admin upload ảnh sản phẩm lên MinIO |
| GET/PUT | `/api/admin/accounts/**` | Admin quản lý tài khoản: xem danh sách, đổi role, active/inactive tài khoản khác |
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
ProductController
→ ListProductsUseCase / GetProductDetailUseCase
→ CatalogCache port
→ ProductRepository port
→ ProductPersistenceAdapter
→ JPA repositories/entities
→ MariaDB
```

Cache Redis dùng key `catalog:products` và `catalog:product:{slug}` với TTL 10 phút. Admin create/update/delete product evict catalog cache để public catalog đọc lại từ MariaDB.

## Auth và role

Spring Security dùng session cookie. Public API gồm health, catalog, login/register. `/api/cart/**` yêu cầu đăng nhập; `/api/admin/**` yêu cầu role `ADMIN`. Register tạo role `USER` với status `INACTIVE`, không cho trùng email và trả `400` kèm message lỗi từ use case; user chỉ login được sau khi admin kích hoạt. Login với tài khoản inactive trả `Tài khoản chưa được kích hoạt`; dev admin seed là `admin@clothingstore.local` / `password123`.

User lưu ở bảng `users`, password hash bằng BCrypt. CSRF đang tắt cho MVP API same-origin qua NGINX để POST/PUT/DELETE đơn giản trong Phase 3.

## Cart flow

```text
CartController
→ Cart use cases
→ CartCache port
→ Redis key cart:user:{userId}
```

Cart lưu snapshot product/variant/image/price theo user, TTL 7 ngày, không ghi MariaDB. Khi add/update, backend validate variant còn tồn tại và quantity không vượt stock.

## Admin product/account CRUD

`/api/admin/products/**` dùng ProductRepository hiện có để list/create/update/soft-delete sản phẩm. Delete là soft delete bằng `status=INACTIVE`; public catalog chỉ trả product `ACTIVE`. Admin product form gửi toàn bộ list variants/media; JPA product dùng cascade + orphan removal để lưu lại children.

`/api/admin/accounts/**` dùng UserRepository để list toàn bộ tài khoản, đổi role `ADMIN`/`USER` và đổi status `ACTIVE`/`INACTIVE`. Backend chặn admin tự đổi role hoặc tự active/inactive chính mình để tránh tự khóa quyền quản trị.

`POST /api/admin/products/media` nhận multipart image `jpg/jpeg/png/webp`, upload vào MinIO qua `ObjectStorage`, trả `objectKey` + public `url` để form gắn vào product media.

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

Checkout yêu cầu session đăng nhập, reject cart rỗng hoặc item stale/vượt stock, recompute tổng tiền từ variant hiện tại, tạo order `PENDING_PAYMENT` và payment provider `COD` status `PENDING`. Cart Redis được giữ nguyên sau checkout.

`GET /api/orders` và `GET /api/orders/{orderCode}` chỉ trả đơn thuộc user hiện tại. `GET /api/admin/orders` và `GET /api/admin/orders/{orderCode}` trả order cho admin toàn hệ thống. Payment được load từ `payments` theo `order_id`.

## Kafka order worker

`KafkaOrderEventPublisher` trong backend publish JSON `{ orderId, orderCode }` vào topic `orders`. Root module `worker/` có `OrderEventListener` riêng để parse event rồi gọi `ProcessOrderEventUseCase`; backend không còn chứa Kafka consumer xử lý order.

Worker bỏ qua payment không còn `PENDING`. Với payment `PENDING`, worker kiểm tra tồn kho hiện tại, trừ `product_variants.stock_quantity` bằng update có điều kiện, ghi `inventory_transactions`, evict catalog cache, xử lý COD payment, cập nhật payment `SUCCESS` với transaction ref `COD-{orderCode}` và order `PAID`. Sau payment thành công, worker cộng loyalty point theo công thức `floor(total / 10000)` và tạo notification xác nhận đơn hàng trạng thái `SENT`.

Nếu thiếu tồn kho tại thời điểm worker xử lý, order chuyển `PAYMENT_FAILED`, payment chuyển `FAILED`, không để tồn kho âm. Unique key trên inventory/notification/loyalty transaction giúp replay event không nhân đôi side effect.

Docker Compose tách `backend` và `worker`: backend build từ `backend/` và chỉ chạy Core API/publisher; worker build từ `worker/`, bật Kafka listener bằng `APP_WORKER_KAFKA_LISTENERS_ENABLED=true` và export metrics riêng cho Prometheus scrape.

## Monitoring

Backend export Prometheus metrics qua `/actuator/prometheus` nhờ Micrometer registry. Endpoint này không được route công khai qua NGINX; Prometheus scrape nội bộ Docker từ service `backend` và `worker`.

Admin dashboard không gọi Prometheus trực tiếp từ browser. Frontend gọi `/api/admin/metrics`, backend query Prometheus HTTP API (`PROMETHEUS_URL`, mặc định `http://prometheus:9090`) và trả metrics gọn cho backend/worker.

## Seed ảnh sản phẩm

`adapters/seed/CatalogSeedRunner` chạy khi `APP_SEED_ENABLED=true`, DB chưa có product và `APP_SEED_ASSETS_PATH` tồn tại.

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

Flyway hiện có bảng `users`, `products`, `product_variants`, `product_media`, `orders`, `order_items`, `payments`, `inventory_transactions`, `notifications`, `loyalty_accounts`, `loyalty_transactions`. Backend giữ migrations để quản lý schema toàn hệ thống; worker là service ghi `inventory_transactions` và `notifications`. Order item snapshot lưu product slug/name, size/color, unit price, quantity và line total tại thời điểm checkout.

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

*Tài liệu phản ánh trạng thái backend tại **Phase 7 — Production hardening**.*
