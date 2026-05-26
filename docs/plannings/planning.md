# Kế hoạch dự án Website bán quần áo

## Trạng thái hiện tại

| Mục | Trạng thái |
|---|---|
| Current phase | ✅ Phase 6 — Admin và vận hành |
| Next phase | ⏳ Phase 7 — Production hardening |
| Workspace root | `D:\clothingstore` |
| Mục tiêu | Website e-commerce bán quần áo, chịu tải tốt, dễ bảo trì, giao dịch an toàn |

## Nguyên tắc triển khai

- Kiến trúc 8 thành phần: Frontend, Proxy/Load Balancer, Core API, Message Broker, Worker, Cache, Relational Database, Object Storage.
- Toàn hệ thống áp dụng Clean Architecture theo đúng vai trò từng thành phần, không chỉ backend.
- Frontend tách rõ pages/routes, components, hooks, services/API clients, state, schemas/types, styles; UI không chứa business logic hoặc gọi hạ tầng trực tiếp.
- Backend/worker tách rõ domain/entity, use case/service, ports/interfaces, adapters/controllers/repositories/messaging.
- Hạ tầng như Redis, Kafka, MariaDB, MinIO, NGINX là adapter/implementation detail; business rules không phụ thuộc trực tiếp vào chúng.
- Không tạo abstraction sớm; mỗi phase chỉ thêm phần cần thiết để chạy và verify.
- Giao dịch mua hàng phải bảo toàn dữ liệu: order, inventory, payment, notification xử lý rõ ràng, có trạng thái.
- Tác vụ nặng chạy bất đồng bộ qua Kafka/worker, không chặn luồng request chính.
- Ảnh/video sản phẩm lưu ở object storage; database chỉ lưu metadata và URL/key.
- Cache chỉ tăng tốc, không là source of truth.

## Chuẩn Clean Architecture theo thành phần

### Frontend

- `pages`/`routes`: điều hướng, SSR/ISR, composition cấp trang.
- `components`: UI thuần, nhận props, không chứa logic gọi API phức tạp.
- `hooks`: orchestration cho UI state, form, interaction, data fetching ở biên UI.
- `services`/`api-clients`: gọi Backend API, mapping request/response.
- `schemas`/`types`: contract dữ liệu, validation form/API payload.
- `state`: cart/session/UI state nếu cần; không biến thành nơi chứa toàn bộ business rules.
- `styles`: Tailwind config, global styles, design tokens.

### Core API

- `domain`: entity/value object/business rule thuần.
- `use cases`/`services`: điều phối nghiệp vụ như catalog, cart, checkout, promotion.
- `ports`: interface cho persistence, cache, message broker, object storage, payment provider.
- `adapters`: REST controllers, JPA repositories, Redis/Kafka/MinIO clients, payment integrations.

### Worker

- `message handlers`: nhận Kafka event.
- `use cases`: xử lý inventory, payment, notification, loyalty.
- `ports/adapters`: Kafka consumer/producer, DB repository, email/payment provider.
- Worker phải idempotent với event xử lý lại.

### Infrastructure

- NGINX, Kafka, Redis, MariaDB, MinIO nằm ngoài business logic.
- Config/runtime tách khỏi source logic.
- Docker/compose chỉ orchestration môi trường, không chứa rule nghiệp vụ.

## Tech Stack mục tiêu

| Thành phần | Công nghệ | Vai trò |
|---|---|---|
| Frontend | Next.js + React + Tailwind CSS | UI bán quần áo, SEO, SSR, trang sản phẩm nhanh |
| Proxy / Load Balancer | NGINX | SSL termination, routing, reverse proxy, bảo vệ lớp ngoài |
| Core API | Java Spring Boot | API nghiệp vụ: sản phẩm, user, giỏ hàng, order, promotion, payment orchestration |
| Message Broker | Apache Kafka | Hàng đợi sự kiện order/payment/inventory/notification |
| Worker | Spring `@KafkaListener` | Xử lý bất đồng bộ: trừ kho, gọi thanh toán, gửi email, cộng điểm |
| Cache | Redis | Cache sản phẩm hot, session/cart tạm, dữ liệu đọc nhiều |
| Relational Database | MariaDB | Source of truth: users, products, orders, order_items, inventory |
| Object Storage | MinIO | Lưu ảnh/video sản phẩm, avatar, media assets |
| Monitoring | Prometheus | Pull/scrape metrics từ backend/worker để admin xem dashboard vận hành |
| Container runtime | Docker Compose | Orchestration môi trường dev/prod template cho toàn bộ services |

## Kiến trúc luồng chính

### Duyệt sản phẩm

1. User mở website Next.js.
2. Next.js render trang sản phẩm bằng SSR/ISR khi phù hợp.
3. Request đi qua NGINX.
4. Backend đọc cache Redis trước cho danh mục/hot products.
5. Nếu cache miss, backend đọc MariaDB rồi ghi lại Redis.
6. Ảnh sản phẩm lấy qua URL/key từ MinIO.

### Giỏ hàng

1. User thêm/bớt sản phẩm trên frontend.
2. Backend validate product/variant tồn tại.
3. Cart lưu nhanh trong Redis.
4. Database chỉ ghi order thật khi checkout.

### Checkout / đặt hàng

1. User bấm thanh toán.
2. Core API validate user, cart, giá, tồn kho khả dụng.
3. Core API tạo order trạng thái pending/created trong MariaDB.
4. Core API publish order event vào Kafka.
5. API trả kết quả cho frontend sau khi order được ghi nhận.
6. Worker nhận event để xử lý inventory, payment, email, loyalty point.
7. Worker cập nhật trạng thái order theo kết quả từng bước.

## Mô hình dữ liệu cốt lõi dự kiến

Tên database dự kiến: `BanHangDB`.

Bảng lõi:

- `users`: tài khoản khách hàng/admin.
- `products`: sản phẩm quần áo.
- `product_variants`: size, màu, SKU, giá, tồn kho logic.
- `product_media`: key/URL ảnh/video trong MinIO.
- `carts`: giỏ hàng nếu cần persistence ngoài Redis.
- `cart_items`: item trong giỏ nếu cần persistence.
- `orders`: đơn hàng, trạng thái, tổng tiền.
- `order_items`: snapshot sản phẩm/giá tại thời điểm mua.
- `payments`: giao dịch thanh toán, trạng thái provider.
- `promotions`: mã giảm giá/chương trình khuyến mãi.
- `inventory_transactions`: lịch sử cộng/trừ/giữ hàng.
- `notifications`: notification xác nhận đơn hàng.
- `loyalty_accounts`, `loyalty_transactions`: điểm thành viên và lịch sử cộng điểm.

## Roadmap theo phase

### ✅ Phase 0 — Khởi tạo kế hoạch

> **Status:** Complete

**Mục tiêu:** Chốt kiến trúc, tech stack, luồng nghiệp vụ chính.

**Việc đã làm:**

- [x] Tạo `docs/plannings/planning.md` làm roadmap chính.
- [x] Chọn Docker Compose làm môi trường dev Phase 1.

**Còn lại cho phase sau:**

- [ ] Chốt phạm vi MVP chi tiết: catalog, product detail, cart, checkout, admin sản phẩm.
- [ ] Chốt cách auth: session cookie hoặc JWT.

### ✅ Phase 1 — Dựng khung kiến trúc

> **Status:** Complete
> **Context for future sessions:** Read `docs/explanations/frontend-explanation.md`, `docs/explanations/backend-explanation.md`, `docs/explanations/infrastructure-explanation.md`.

**Mục tiêu:** Tạo cấu trúc repo tối thiểu cho 8 thành phần, chưa cần đủ nghiệp vụ.

**Việc đã làm:**

- [x] Tạo app frontend Next.js + Tailwind CSS theo Clean Architecture frontend: routes/pages, components, hooks, services, schemas/types, state, styles.
- [x] Tạo backend Spring Boot theo Clean Architecture backend: domain, use cases, ports, adapters.
- [x] Tạo cấu hình NGINX reverse proxy.
- [x] Tạo Docker Compose cho MariaDB, Redis, Kafka, MinIO.
- [x] Tạo healthcheck tối thiểu cho frontend/backend/infra qua build/config/Actuator.
- [x] Tạo explanation docs tương ứng sau khi cấu trúc thật tồn tại.
- [x] Verify full runtime bằng `docker compose up --build -d`.

### ✅ Phase 2 — Catalog sản phẩm

> **Status:** Complete
> **Context for future sessions:** Read `docs/explanations/frontend-explanation.md`, `docs/explanations/backend-explanation.md`, `docs/explanations/infrastructure-explanation.md`.

**Mục tiêu:** User xem danh sách/chi tiết sản phẩm với ảnh từ MinIO.

**Việc đã làm:**

- [x] Thiết kế entity product, variant, media.
- [x] Tạo migration/schema MariaDB bằng Flyway.
- [x] Tạo API danh sách sản phẩm, chi tiết sản phẩm.
- [x] Tạo cache Redis cho catalog list/detail.
- [x] Tạo seed dev từ ảnh trong `assets/`, upload lên MinIO và lưu metadata vào MariaDB.
- [x] Tạo UI listing/detail trong Next.js.

**Verify đã chạy:**

- [x] `docker compose up --build -d` sau thay đổi Phase 2.
- [x] `GET /api/products` trả 51 sản phẩm seed.
- [x] `GET /api/products/ao-hoodie-1-hd1` trả detail + variants/media.
- [x] `http://localhost:8080` trả 200.
- [x] `http://localhost:9000/clothes/products/hd1.jpg` trả 200.

### ✅ Phase 3 — Auth, giỏ hàng và admin CRUD sản phẩm

> **Status:** Complete
> **Context for future sessions:** Read `docs/explanations/frontend-explanation.md`, `docs/explanations/backend-explanation.md`, `docs/explanations/infrastructure-explanation.md`.

**Mục tiêu:** User đăng ký/đăng nhập, thêm/bớt sản phẩm trong cart Redis; admin quản lý sản phẩm cơ bản.

**Việc đã làm:**

- [x] Tạo auth session cookie bằng Spring Security.
- [x] Tạo role `ADMIN`/`USER`, register user và dev admin seed.
- [x] Tạo API login/logout/me/register.
- [x] Tạo API add/remove/update/get cart item.
- [x] Redis key strategy `cart:user:{userId}` cho cart, TTL 7 ngày.
- [x] Validate variant, size, màu, giá hiện tại và stock khi add/update cart.
- [x] Tạo UI login/register/cart page và add-to-cart trong product detail.
- [x] Tạo admin product CRUD API + dashboard MVP.
- [x] Admin create/update/delete evict catalog cache; delete là soft delete `INACTIVE`.

**Verify đã chạy:**

- [x] `npm --prefix frontend run build`.
- [x] `docker run --rm -v "${PWD}/backend:/workspace" -w /workspace maven:3.9.11-eclipse-temurin-21 mvn test -q`.
- [x] `docker compose config`.
- [x] `docker compose up --build -d backend frontend nginx`.
- [x] Register/login user, `/api/auth/me` trả role `USER`.
- [x] User add cart item qua `/api/cart/items`.
- [x] User bị chặn `/api/admin/products` với 403.
- [x] Admin login `admin@clothingstore.local` / `password123`, `/api/auth/me` trả role `ADMIN`.
- [x] Admin create product, public detail đọc được, soft delete xong public detail trả 404.

### ✅ Phase 4 — Checkout và order

> **Status:** Complete
> **Context for future sessions:** Read `docs/explanations/frontend-explanation.md`, `docs/explanations/backend-explanation.md`, `docs/explanations/infrastructure-explanation.md`.

**Mục tiêu:** Tạo order an toàn, publish event sang Kafka và mock payment async.

**Việc đã làm:**

- [x] Tạo schema `orders`, `order_items`, `payments` bằng Flyway.
- [x] Tạo domain/ports/adapters cho order và payment.
- [x] Tạo API `POST /api/checkout`, `GET /api/orders`, `GET /api/orders/{orderCode}`.
- [x] Checkout đọc cart Redis, validate variant hiện tại, tạo order `PENDING_PAYMENT` và payment `MOCK/PENDING`.
- [x] Checkout publish order event JSON vào Kafka topic `orders`.
- [x] Worker nhận event bằng `@KafkaListener`, skip payment không còn `PENDING`, mock success và cập nhật order `PAID`.
- [x] Frontend thêm checkout button, order list/detail UI và nav `Đơn hàng`.
- [x] Cart Redis được giữ nguyên sau checkout theo quyết định MVP Phase 4.

**Verify đã chạy:**

- [x] `docker run --rm -v "${PWD}/backend:/workspace" -w /workspace maven:3.9.11-eclipse-temurin-21 mvn test -q`.
- [x] `npm --prefix frontend run build`.
- [x] `docker compose config`.
- [x] `flyway repair` cho dev DB sau checksum mismatch migration V3.
- [x] `docker compose up --build -d backend frontend nginx`.
- [x] Register/login user, add cart item, `POST /api/checkout` tạo order `PENDING_PAYMENT`.
- [x] Kafka worker mock chuyển order `PAID`, payment `SUCCESS`.
- [x] Cart Redis vẫn còn item sau checkout.

### ✅ Phase 5 — Inventory, payment, notification

> **Status:** Complete
> **Context for future sessions:** Read `docs/explanations/frontend-explanation.md`, `docs/explanations/backend-explanation.md`, `docs/explanations/infrastructure-explanation.md`.

**Mục tiêu:** Worker xử lý nghiệp vụ nặng sau checkout.

**Việc đã làm:**

- [x] Tạo schema `inventory_transactions`, `notifications`, `loyalty_accounts`, `loyalty_transactions` bằng Flyway.
- [x] Trừ tồn kho từ `product_variants.stock_quantity` bằng transaction có điều kiện và ghi inventory transaction.
- [x] Đổi payment provider Phase 5 sang adapter nội bộ `COD`.
- [x] Worker xử lý order event qua `ProcessOrderEventUseCase`: inventory, COD payment, notification, loyalty.
- [x] Cộng điểm thành viên sau payment thành công theo `floor(total / 10000)`.
- [x] Notification xác nhận đơn hàng được tạo dạng async worker và đánh dấu `SENT`.
- [x] Replay event được guard bằng payment status và unique key inventory/notification/loyalty.

**Verify đã chạy:**

- [x] `docker run --rm -v "${PWD}/backend:/workspace" -w /workspace maven:3.9.11-eclipse-temurin-21 mvn test -q`.
- [x] `npm --prefix frontend run build`.
- [x] `docker compose config`.
- [x] `docker compose up --build -d backend frontend nginx`.
- [x] Runtime checkout COD chuyển order `PAID`, payment `SUCCESS`.
- [x] Stock giảm đúng 1 lần và có row `inventory_transactions`.
- [x] Có row `notifications` và `loyalty_transactions`.
- [x] Replay event không nhân đôi side effect.
- [x] Stock failure chuyển order `PAYMENT_FAILED`, payment `FAILED`, không làm tồn kho âm, không tạo notification/loyalty.

### ✅ Phase 6 — Admin và vận hành

> **Status:** Complete
> **Context for future sessions:** Read `docs/explanations/frontend-explanation.md`, `docs/explanations/backend-explanation.md`, `docs/explanations/infrastructure-explanation.md`.

**Mục tiêu:** Hoàn thiện admin sản phẩm/media, dashboard vận hành, order dashboard và backup/NGINX production template.

**Việc đã làm:**

- [x] Admin CRUD sản phẩm/variant/media cơ bản đã kéo sớm vào Phase 3.
- [x] Admin form hỗ trợ nhiều variant và nhiều media.
- [x] Admin upload ảnh lên MinIO qua `/api/admin/products/media`.
- [x] Tách Docker service `worker` riêng, backend API tắt Kafka listener.
- [x] Thêm Prometheus service và `monitoring/prometheus.yml` scrape backend/worker.
- [x] Thêm admin metrics dashboard `/admin` đọc `/api/admin/metrics`.
- [x] Runtime verify admin upload ảnh + CRUD multi-variant/media.
- [x] Runtime verify Prometheus targets backend/worker và admin metrics dashboard.
- [x] Dashboard order cơ bản.
- [x] NGINX production config template.
- [x] Backup strategy cho MariaDB và MinIO.

### ⏳ Phase 7 — Production hardening

> **Status:** Planned
> **Context for future sessions:** Read `docs/explanations/frontend-explanation.md`, `docs/explanations/backend-explanation.md`, `docs/explanations/infrastructure-explanation.md` trước khi implement.

**Mục tiêu:** Chuẩn bị hệ thống chạy production an toàn hơn, không thêm nghiệp vụ bán hàng mới nếu chưa cần.

**Đề xuất việc cần làm:**

- [ ] Tách cấu hình dev/prod: `.env.production.example`, bỏ hardcode password/domain trong config production mẫu.
- [ ] Thêm `docker-compose.prod.yml` hoặc hướng dẫn deploy production chỉ expose NGINX `80/443`, không expose trực tiếp DB/Redis/Kafka/MinIO/Prometheus.
- [ ] Hoàn thiện NGINX production với domain/cert thật, upload limit, security headers, route nội bộ rõ ràng.
- [ ] Hardening auth/session: cookie flags cho production, CSRF strategy, rate limit login/API nhạy cảm.
- [ ] Bảo vệ monitoring/ops: Actuator/Prometheus/infra UI chỉ nội bộ, admin metrics vẫn qua backend.
- [ ] Backup/restore production: restore script MariaDB/MinIO, retention policy, hướng dẫn test restore.
- [ ] Observability nâng cao: request latency, error rate, worker lag, alert threshold cơ bản.
- [ ] Admin order operations tối thiểu nếu cần demo vận hành: confirm/cancel/ship/delivered.

**Không làm trong Phase 7 nếu chưa được yêu cầu:**

- [ ] Tích hợp payment gateway thật.
- [ ] Tách source module `worker/` riêng khỏi backend.
- [ ] Cloud deployment/provider-specific automation.

### ⏳ Phase 8 — Nâng cấp UI/UX

> **Status:** Planned
> **Context for future sessions:** Read `docs/explanations/frontend-explanation.md` trước khi implement; chỉ đọc backend/infrastructure docs nếu UI thay đổi API/runtime.

**Mục tiêu:** Nâng chất lượng trải nghiệm người dùng và giao diện admin/customer sau khi nền production đã an toàn hơn.

**Đề xuất việc cần làm:**

- [ ] Thiết kế lại layout tổng thể: spacing, typography, màu sắc, responsive breakpoints nhất quán.
- [ ] Nâng cấp homepage/catalog: filter/sort/search cơ bản, trạng thái loading/empty/error rõ ràng.
- [ ] Nâng cấp product detail: gallery ảnh tốt hơn, chọn size/màu trực quan, trạng thái hết hàng rõ ràng.
- [ ] Nâng cấp cart/checkout: summary rõ hơn, confirm checkout, feedback sau khi đặt hàng.
- [ ] Nâng cấp order UI: timeline trạng thái đơn hàng, payment status dễ hiểu.
- [ ] Nâng cấp admin UI: dashboard cards/table polish, form validation UX, upload preview, confirm destructive actions.
- [ ] Accessibility: focus states, keyboard navigation, label/form semantics, contrast tối thiểu.
- [ ] Mobile UX: header/nav/cart/admin pages dùng tốt trên màn nhỏ.
- [ ] Tối ưu frontend performance: image sizes, skeleton states, giảm render/fetch không cần thiết.

**Không làm trong Phase 8 nếu chưa được yêu cầu:**

- [ ] Đổi framework UI hoặc thêm design system lớn.
- [ ] Thay đổi nghiệp vụ checkout/payment/order.
- [ ] Viết lại toàn bộ frontend.

## Quy ước cập nhật tài liệu

- File này là roadmap chính cho future sessions.
- Khi tạo service/folder thật, cập nhật lại phần phase và cấu trúc repo.
- Khi có `docs/explanations/`, mỗi thay đổi behavior/structure phải cập nhật explanation doc tương ứng.
- Không đánh dấu phase complete nếu chưa implement và verify.

## Cấu trúc repo hiện tại

Phase 1 đã tạo app structure tối thiểu.

```text
D:\clothingstore
├── README.md
├── LICENSE
├── .gitignore
├── CLAUDE.md
├── .env.example
├── docker-compose.yml
├── assets\
├── nginx\nginx.conf
├── nginx\nginx.prod.conf
├── monitoring\prometheus.yml
├── scripts\backup-all.ps1
├── scripts\backup-mariadb.ps1
├── scripts\backup-minio.ps1
├── backups\.gitkeep
├── frontend\
│   ├── Dockerfile
│   └── src\
│       ├── app\                 # home, product detail, login/register, cart, orders, admin dashboard/order/product routes
│       ├── components\          # hero/product/auth/cart/order/admin UI components
│       ├── hooks\
│       ├── services\            # health/product/auth/cart/checkout/admin order/product/metrics API clients
│       ├── schemas\
│       ├── state\
│       ├── styles\
│       └── types\               # health/product/auth/cart/order contracts
├── backend\
│   ├── Dockerfile
│   ├── pom.xml
│   └── src\              # Java source + Flyway migrations
│       ├── main\java\com\clothingstore\
│       │   ├── domain\           # health/product/user/cart/order/payment/inventory/notification/loyalty domain
│       │   ├── application\      # health/product/auth/cart/checkout/order/admin use cases
│       │   ├── ports\            # persistence/cache/storage/messaging/payment/notification interfaces
│       │   └── adapters\         # web/persistence/cache/security/storage/messaging/payment/notification/seed
│       └── test\
├── docs\
│   ├── explanations\
│   └── plannings\planning.md
└── .claude\rules\
```

## Runtime dev hiện tại

| Service | URL/Port |
|---|---|
| NGINX entry | `http://localhost:8080` |
| Frontend internal | `frontend:3000` qua Docker network |
| Backend internal | `backend:8080` qua Docker network, Kafka listener tắt |
| Worker internal | `worker:8080` qua Docker network, Kafka listener bật |
| Prometheus UI | `http://localhost:9005` |
| Backend health | `http://localhost:8080/api/health` qua NGINX |
| MariaDB | `localhost:3306`, database `BanHangDB` |
| Redis | `localhost:6379` |
| Kafka | `localhost:9092` |
| MinIO API | `http://localhost:9000` |
| MinIO Console | `http://localhost:9001` |
| phpMyAdmin | `http://localhost:9002` |
| Kafka UI | `http://localhost:9003` |
| RedisInsight | `http://localhost:9004` |
| Catalog API | `http://localhost:8080/api/products` |
| Auth API | `http://localhost:8080/api/auth/*` |
| Cart API | `http://localhost:8080/api/cart` |
| Checkout API | `http://localhost:8080/api/checkout` |
| Orders UI | `http://localhost:8080/orders` |
| Orders API | `http://localhost:8080/api/orders` |
| Loyalty API | `http://localhost:8080/api/loyalty/me` |
| Admin dashboard UI | `http://localhost:8080/admin` |
| Admin orders UI | `http://localhost:8080/admin/orders` |
| Admin products UI | `http://localhost:8080/admin/products` |
| Admin metrics API | `http://localhost:8080/api/admin/metrics` |
| Admin orders API | `http://localhost:8080/api/admin/orders` |
| Admin seed | `admin@clothingstore.local` / `password123` |
| Seed assets | `assets/` mounted to backend `/app/assets` |

## Success criteria cho MVP

- User xem danh sách và chi tiết sản phẩm quần áo.
- User thêm sản phẩm theo size/màu vào giỏ hàng.
- User checkout tạo order trong MariaDB.
- Kafka worker xử lý order async.
- Redis tăng tốc cart/catalog nhưng không giữ dữ liệu nguồn duy nhất.
- MinIO lưu media sản phẩm.
- NGINX route frontend/API ổn định.
- Tài liệu planning/explanation phản ánh đúng source hiện tại.
