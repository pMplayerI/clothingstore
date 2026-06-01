# Infrastructure Explanation

## Vai trò

Infrastructure chạy môi trường dev cho 8 thành phần chính: Frontend, NGINX, Core API, Kafka, Worker, Redis, MariaDB, MinIO. Cấu hình local tập trung qua `.env` root, Docker Compose fail-fast khi thiếu biến bắt buộc, frontend/backend/worker/infra chạy sau Docker network. Các config hạ tầng nằm trong `infras/`; production secrets/certs/overlays, scripts, root assets, backups và local Claude context không nằm trong source push.

## Cấu trúc

```text
├── docker-compose.yml       ← Dev stack orchestration, đọc biến từ .env root
├── .env.example             ← Template env local/dev dùng placeholder, không chứa secret thật
├── .env                     ← Env local thật, Docker Compose tự đọc, không commit
├── infras/nginx.conf        ← Reverse proxy routes dev
├── infras/nginx.prod.conf   ← Production NGINX template, không chứa certs/secrets
├── infras/prometheus.yml    ← Prometheus scrape config nội bộ
├── infras/redis.conf        ← Redis runtime config cho local Compose
├── infras/mariadb.cnf       ← MariaDB server config cho local Compose
├── infras/kafka.properties  ← Kafka single-node KRaft config reference
├── frontend/Dockerfile      ← Next.js dev container
├── backend/Dockerfile       ← Spring Boot Core API build/runtime container
└── worker/Dockerfile        ← Spring Boot Kafka worker build/runtime container
```

## Services và ports

Dev ports lấy từ `.env` root hoặc default trong `docker-compose.yml`.

| Service | Dev host port | Production exposure | Vai trò |
|---|---:|---|---|
| NGINX | 8080 | public `80/443` | Entry point, route `/` và `/api/` |
| Frontend | internal `3000` | internal only | Next.js app, user truy cập public qua NGINX/domain |
| Backend | internal `8080` | internal only | Spring Boot Core API, quản lý HTTP API và publish Kafka event, chỉ NGINX/container gọi nội bộ |
| Worker | internal `8080` | internal only | Spring Boot worker image build từ `worker/`, listener Kafka bật, xử lý order async |
| Prometheus | 9005 | internal only | Scrape backend/worker Actuator, exporters, MinIO metrics, blackbox probes và Prometheus self-metrics |
| MariaDB | 3306 | internal only | Database `BanHangDB`, source of truth catalog, chạy với `infras/mariadb.cnf`; metrics qua `mariadb-exporter` |
| Redis | 6379 | internal only | Catalog cache + user cart cache, chạy với `infras/redis.conf`; metrics qua `redis-exporter` |
| Kafka | 9092 | internal only | Message broker topic `orders` cho worker xử lý inventory/COD payment/notification/loyalty; có `infras/kafka.properties` làm config reference và metrics topic/partition/lag qua `kafka-exporter` |
| MinIO API | 9000 | internal only | Object storage API cấu hình bằng env/command; public URL nên đi qua domain/proxy khi production |
| MinIO Console | 9001 | internal only | Object storage UI |
| phpMyAdmin | 9002 | internal/profile ops only | MariaDB web UI dev/ops |
| Kafka UI | 9003 | internal/profile ops only | Kafka topics/messages/consumer groups UI dev/ops |
| RedisInsight | 9004 | internal/profile ops only | Redis keys/cache UI dev/ops |

## Routing

- `http://localhost:8080/` → frontend.
- `http://localhost:8080/api/*` → backend.
- `http://localhost:8080/api/health` → backend health qua NGINX.
- `http://localhost:8080/api/products` → catalog API qua NGINX.
- NGINX dùng Docker DNS resolver `127.0.0.11` với `valid=10s` để tự resolve lại `frontend`/`backend` khi container được recreate.
- Frontend `3000`, backend `8080` và worker `8080` chỉ expose nội bộ Docker, không publish ra host.
- Frontend container gọi backend qua `NEXT_PUBLIC_API_BASE_URL=http://nginx/api`.
- Prometheus scrape backend/worker qua Docker network, MinIO metrics endpoints, Prometheus self-metrics và exporter services cho frontend availability, NGINX, MariaDB, Redis, Kafka, phpMyAdmin, Kafka UI, RedisInsight, MinIO Console. Frontend dashboard gọi `/api/admin/metrics`, không gọi Prometheus trực tiếp; backend cache snapshot admin metrics trong Redis key `admin:metrics:snapshot` TTL 10 giây trước khi query lại Prometheus.
- Production config không nằm trong source whitelist hiện tại. Khi triển khai production, tạo overlay/env/HTTPS config riêng ngoài git; trạng thái production đúng vẫn là chỉ NGINX public `80/443`, frontend/backend/worker/Prometheus/MariaDB/Redis/Kafka/MinIO/ops UIs giữ internal-only.

## Env tập trung

- Local/dev: `.env.example` chỉ là template placeholder; copy thành `.env` hoặc dùng `.env` local đã tạo, chỉnh port/credential dev nếu cần, chạy `docker compose up --build -d` lần đầu hoặc khi dependency/build config đổi.
- Production: tạo `.env`/overlay/HTTPS config riêng ngoài git, thay toàn bộ secret thật bằng cơ chế secret production phù hợp; không commit production env/compose/nginx templates vào source whitelist.
- `docker-compose.yml` dùng `${VAR:?VAR is required}` cho database, Redis, Kafka, MinIO, Prometheus, session cookie, seed, frontend API base URL và dev host ports, nên Compose sẽ fail loud nếu thiếu `.env` hoặc thiếu biến bắt buộc.
- Backend và worker vẫn có fallback trong `application.yml`, nhưng Docker runtime lấy giá trị rõ ràng từ `.env` để tránh hardcode trong compose.

## Dev hot reload

- Frontend mount `./frontend:/app`, giữ `node_modules` và `.next` trong container volume, bật polling watcher để Next dev server nhận thay đổi source trên Windows/Docker Desktop mà không cần rebuild image.
- Backend mount `./backend:/app`, chạy `mvn spring-boot:run` từ Maven build stage và dùng `spring-boot-devtools` để restart app khi source/resource đổi; Maven dependencies cache trong volume `maven-repo`.
- Worker mount `./worker:/app`, chạy `mvn spring-boot:run` với `spring-boot-devtools` và dùng chung cache volume `maven-repo`.
- Prometheus mount `./infras/prometheus.yml` và bật `--web.enable-lifecycle`; service `prometheus-reloader` theo dõi file config và POST `/-/reload` khi `infras/prometheus.yml` đổi.
- Đổi dependency (`package.json`, `pom.xml`) hoặc Dockerfile vẫn nên chạy lại `docker compose up --build -d <service>` để image/dependency được cập nhật.

## Infra UI

- phpMyAdmin: `http://localhost:9002`, auto-connect MariaDB service `mariadb:3306`.
- Kafka UI: `http://localhost:9003`, cluster `clothingstore`, bootstrap `kafka:9092`, xem topic `orders` và consumer group `clothingstore-worker` xử lý tồn kho, COD payment, notification, loyalty.
- RedisInsight: `http://localhost:9004`, dùng để cấu hình/xem Redis `redis:6379`, gồm catalog keys, cart keys `cart:user:{userId}` và snapshot admin metrics ngắn hạn `admin:metrics:snapshot`.
- Prometheus: `http://localhost:9005`, scrape jobs `backend`, `worker`, `prometheus`, `nginx`, `mariadb`, `redis`, `kafka`, `minio-*` và `blackbox`; admin UI đọc dashboard tổng hợp qua backend API `/api/admin/metrics`.
- Exporters nội bộ: `blackbox-exporter:9115`, `nginx-exporter:9113`, `mariadb-exporter:9104`, `redis-exporter:9121`, `kafka-exporter:9308`; các port này không publish ra host.

## Service config files

`infras/` giữ các config file hạ tầng có dạng source rõ ràng: NGINX, Prometheus, Redis, MariaDB và Kafka. MariaDB mount `infras/mariadb.cnf` vào include path `/etc/mysql/conf.d/`; Redis chạy trực tiếp bằng `infras/redis.conf`. Kafka vẫn giữ env `KAFKA_*` trong Compose làm runtime chính để không phá flow KRaft/entrypoint của image `apache/kafka`, đồng thời mount `infras/kafka.properties` làm config reference cùng giá trị single-node dev hiện tại. MinIO không có file `.conf` source tương đương trong setup này; cấu hình MinIO vẫn đi qua command/env và data directory.

## Catalog seed runtime

Docker Compose backend config:

- `APP_SEED_ENABLED=true`.
- `APP_SEED_ASSETS_PATH=/app/assets`.
- `MINIO_ENDPOINT=http://minio:9000` cho backend upload nội bộ.
- `MINIO_PUBLIC_ENDPOINT=http://localhost:9000` cho URL ảnh browser đọc được.

Seed chỉ chạy khi bảng product đang trống. Root `assets/` hiện được xem là local/runtime artifact và không nằm trong source whitelist; nếu cần seed data có thể commit lâu dài, đặt nó vào một source path được whitelist có chủ đích.

## Source whitelist và local artifacts

`.gitignore` dùng whitelist: chỉ commit root source/config chính, `backend/`, `frontend/`, `worker/`, `infras/` và `docs/explanations/`.

Các path local/generated/private không push:

```text
.env
.env.*
.claude/
backups/
scripts/
assets/
templates/
docs/plannings/
docker-compose.prod.yml
.env.production.example
```

Nếu một script/asset/template trở thành bắt buộc để build hoặc chạy app, cần whitelist từng file cụ thể thay vì mở cả thư mục.

## Verification commands

```powershell
docker compose --env-file .env.example config
npm --prefix frontend run build
docker compose build backend worker
docker compose up --build -d
```

Runtime checks:

```powershell
Invoke-WebRequest http://localhost:8080/api/products
Invoke-WebRequest http://localhost:8080
```

*Tài liệu phản ánh trạng thái infrastructure hiện tại sau Phase 8 và source whitelist/docs sync, với NGINX/Prometheus/Redis/MariaDB/Kafka config trong `infras/` và local/runtime/private artifacts nằm ngoài phần push.*
