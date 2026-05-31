# Worker Explanation

## Vai trò

Worker là Spring Boot service riêng nhận Kafka order event từ Core API và xử lý các tác vụ hậu checkout: kiểm tra/trừ tồn kho, xử lý COD payment, cập nhật trạng thái order/payment, cộng loyalty point, tạo notification và evict catalog cache. Worker không expose HTTP business API riêng; nó chạy nội bộ Docker network, bật Kafka listener bằng `APP_WORKER_KAFKA_LISTENERS_ENABLED=true` và export metrics cho Prometheus scrape.

## Cấu trúc

```text
worker/
├── src/main/java/com/clothingstore/
│   ├── ClothingStoreWorkerApplication.java ← main Spring Boot worker
│   ├── middlewares/                        ← Kafka message listener pipeline
│   │   └── messaging/                      ← OrderEvent, OrderEventListener
│   ├── services/                           ← Use cases xử lý event
│   │   └── order/                          ← ProcessOrderEventUseCase
│   ├── repositories/                       ← Data/integration boundary
│   │   ├── persistence/                    ← Domain-scoped Repository interfaces, RepositoryImpl, JPA files
│   │   ├── cache/                          ← CatalogCache + Redis implementation
│   │   ├── payment/                        ← PaymentProvider + COD implementation
│   │   └── notification/                   ← NotificationSender + logging implementation
│   ├── models/                             ← Domain models/enums và JPA entities
│   │   ├── order|payment|inventory/        ← Order, payment, inventory models
│   │   └── notification|loyalty|product|user/
│   └── configs/                            ← Redis config
└── src/main/resources/application.yml
```

Worker không có `controllers/` hoặc `dtos/` HTTP vì input nghiệp vụ hiện tại là Kafka message, không phải HTTP request. `middlewares/messaging/OrderEventListener` là boundary nhận message tương đương controller trong luồng async.

## Order event flow

Core API tạo order/payment `PENDING` trong MariaDB rồi publish JSON `{ orderId, orderCode }` vào Kafka topic `orders`.

```text
Kafka topic orders
→ middlewares/messaging/OrderEventListener
→ services/order/ProcessOrderEventUseCase
→ repositories/persistence/order/OrderRepository
→ repositories/persistence/payment/PaymentRepository
→ repositories/persistence/inventory/InventoryRepository
→ repositories/payment/PaymentProvider
→ repositories/notification/NotificationSender
→ repositories/cache/CatalogCache
→ MariaDB / Redis
```

`OrderEventListener` parse JSON event và gọi `ProcessOrderEventUseCase.execute(orderId)`. Nếu message không parse được, worker throw `IllegalStateException` để lỗi lộ rõ thay vì silently ignore.

## Business behavior

Worker bỏ qua event nếu payment không còn `PENDING`, giúp replay event không nhân đôi side effect.

Với payment `PENDING`, worker xử lý theo thứ tự:

1. Load order và payment từ MariaDB.
2. Kiểm tra tồn kho hiện tại cho toàn bộ order items.
3. Nếu thiếu tồn kho: cập nhật payment `FAILED`, order `PAYMENT_FAILED`, không trừ kho.
4. Nếu đủ tồn kho: trừ `product_variants.stock_quantity` bằng update có điều kiện.
5. Ghi `inventory_transactions` với status `SUCCESS` hoặc `FAILED`.
6. Evict catalog cache để public catalog đọc lại stock từ MariaDB.
7. Xử lý COD payment qua `PaymentProvider`.
8. Nếu COD thành công: cập nhật payment `SUCCESS` với transaction ref `COD-{orderCode}`, order `PAID`.
9. Cộng loyalty point theo `floor(order.total / 10000)`.
10. Tạo notification xác nhận đơn hàng trạng thái `SENT`.

Nếu trừ kho thất bại sau bước kiểm tra tồn kho, worker throw `IllegalStateException("Cannot deduct order stock")` để transaction rollback thay vì ghi trạng thái sai.

## Idempotency

Worker idempotent theo các guard chính:

- Payment status guard: event chỉ xử lý khi payment còn `PENDING`.
- Inventory transaction check: nếu đã có transaction `DEDUCT` cho `orderId + variantId`, `deductStock` trả success mà không trừ kho lần nữa.
- Notification check: nếu đã tồn tại notification `ORDER_CONFIRMATION` cho order, worker không gửi lại.
- Unique key ở database cho inventory/notification/loyalty transaction ngăn replay tạo duplicate side effects.

## Persistence layout

Persistence worker được gom theo domain subpackage. Ví dụ:

```text
repositories/persistence/inventory/
├── InventoryRepository.java              ← service-facing interface
├── InventoryRepositoryImpl.java          ← implementation dùng JPA repositories
├── InventoryTransactionJpaEntity.java    ← table mapping
├── InventoryTransactionJpaRepository.java
└── ProductVariantStockJpaRepository.java
```

Các domain persistence khác theo cùng pattern:

```text
order/          ← OrderRepository, OrderRepositoryImpl, OrderJpaEntity, OrderItemJpaEntity, OrderJpaRepository
payment/        ← PaymentRepository, PaymentRepositoryImpl, PaymentJpaEntity, PaymentJpaRepository
loyalty/        ← LoyaltyRepository, LoyaltyRepositoryImpl, LoyaltyAccount/LoyaltyTransaction JPA files
notification/   ← NotificationRepository, NotificationRepositoryImpl, NotificationJpaEntity, NotificationJpaRepository
product/        ← ProductRepository, ProductRepositoryImpl, Product/ProductVariant/ProductMedia JPA files
user/           ← UserRepository, UserRepositoryImpl, UserJpaEntity, UserJpaRepository
```

`services/order/ProcessOrderEventUseCase` phụ thuộc vào `Repository` interfaces, còn `RepositoryImpl` nối interface với Spring Data `JpaRepository` và mapping model/entity.

## Runtime config

Config đọc từ env trong `application.yml`/Docker Compose:

- MariaDB: `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.
- Kafka: `SPRING_KAFKA_BOOTSTRAP_SERVERS`, topic `orders`, group `clothingstore-worker`.
- Worker listener: `APP_WORKER_KAFKA_LISTENERS_ENABLED=true` trong Docker worker service.
- Redis: `SPRING_DATA_REDIS_HOST`, `SPRING_DATA_REDIS_PORT`.
- Monitoring: Actuator/Prometheus endpoints nội bộ để Prometheus scrape.

Worker production không publish port ra host/public internet; service chỉ chạy internal Docker network và nhận event từ Kafka.

## Verification

Worker compile/test bằng Maven container:

```powershell
docker run --rm -v "D:\clothingstore\worker:/workspace" -w /workspace maven:3.9.11-eclipse-temurin-21 mvn test -q
```

Runtime verification nên đi qua checkout flow của Core API: checkout tạo order/payment `PENDING`, backend publish event, worker chuyển order sang `PAID` hoặc `PAYMENT_FAILED` tùy tồn kho/payment result.

*Tài liệu phản ánh trạng thái worker hiện tại sau Phase 8 và các refactor cấu trúc Layered backend/worker.*
