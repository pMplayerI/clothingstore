# Infrastructure Explanation

## Vai trò

Infrastructure chạy môi trường dev cho 8 thành phần chính: Frontend, NGINX, Core API, Kafka, Worker, Redis, MariaDB, MinIO. Phase 6 tách service `worker` riêng, thêm Prometheus scrape metrics backend/worker, thêm template NGINX production và script backup MariaDB/MinIO; `assets/` vẫn mount vào backend để seed catalog và upload ảnh lên MinIO.

## Cấu trúc

```text
├── docker-compose.yml    ← Dev stack orchestration
├── .env.example          ← Biến môi trường mẫu
├── assets/               ← Ảnh seed local, chỉ dùng để import dev catalog
├── nginx/nginx.conf      ← Reverse proxy routes dev
├── nginx/nginx.prod.conf ← Template reverse proxy HTTPS production
├── monitoring/           ← Prometheus scrape config
├── scripts/backup-*.ps1  ← Backup MariaDB/MinIO local
├── backups/              ← Output backup local, không commit dữ liệu backup
├── frontend/Dockerfile   ← Next.js dev container
└── backend/Dockerfile    ← Spring Boot build/runtime container
```

## Services và ports

| Service | Host port | Vai trò |
|---|---:|---|
| NGINX | 8080 | Entry point dev, route `/` và `/api/` |
| Frontend | internal `3000` | Next.js dev server, chỉ NGINX gọi nội bộ |
| Backend | internal `8080` | Spring Boot Core API, listener Kafka tắt, NGINX/container gọi nội bộ |
| Worker | internal `8080` | Cùng backend image, listener Kafka bật, xử lý order async |
| Prometheus | 9005 | Scrape `/actuator/prometheus` từ backend và worker |
| MariaDB | 3306 | Database `BanHangDB`, source of truth catalog |
| Redis | 6379 | Catalog cache + user cart cache |
| Kafka | 9092 | Message broker topic `orders` cho worker xử lý inventory/COD payment/notification/loyalty |
| MinIO API | 9000 | Object storage API + public image URLs |
| MinIO Console | 9001 | Object storage UI |
| phpMyAdmin | 9002 | MariaDB web UI |
| Kafka UI | 9003 | Kafka topics/messages/consumer groups UI |
| RedisInsight | 9004 | Redis keys/cache UI |

## Routing

- `http://localhost:8080/` → frontend.
- `http://localhost:8080/api/*` → backend.
- `http://localhost:8080/api/health` → backend health qua NGINX.
- `http://localhost:8080/api/products` → catalog API qua NGINX.
- Frontend `3000`, backend `8080` và worker `8080` chỉ expose nội bộ Docker, không publish ra host.
- Frontend container gọi backend qua `NEXT_PUBLIC_API_BASE_URL=http://nginx/api`.
- Prometheus scrape backend/worker qua Docker network; frontend dashboard gọi `/api/admin/metrics`, không gọi Prometheus trực tiếp.
- `nginx/nginx.prod.conf` là template production: port `80` redirect HTTPS, port `443` proxy `/api/` tới backend và `/` tới frontend, `/actuator/` trả 404 công khai.

## Infra UI

- phpMyAdmin: `http://localhost:9002`, auto-connect MariaDB service `mariadb:3306`.
- Kafka UI: `http://localhost:9003`, cluster `clothingstore`, bootstrap `kafka:9092`, xem topic `orders` và consumer group `clothingstore-worker` xử lý tồn kho, COD payment, notification, loyalty.
- RedisInsight: `http://localhost:9004`, dùng để cấu hình/xem Redis `redis:6379`, gồm catalog keys và cart keys `cart:user:{userId}`.
- Prometheus: `http://localhost:9005`, scrape job `backend` và `worker` tại `/actuator/prometheus`; admin UI đọc qua backend API `/api/admin/metrics`.

## Catalog seed runtime

Docker Compose backend config:

- Mount `./assets:/app/assets:ro`.
- `APP_SEED_ENABLED=true`.
- `APP_SEED_ASSETS_PATH=/app/assets`.
- `MINIO_ENDPOINT=http://minio:9000` cho backend upload nội bộ.
- `MINIO_PUBLIC_ENDPOINT=http://localhost:9000` cho URL ảnh browser đọc được.

Seed chỉ chạy khi bảng product đang trống. Sau khi seed, runtime đọc ảnh từ MinIO, không đọc từ source folder.

## Backup local

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backup-mariadb.ps1
powershell -ExecutionPolicy Bypass -File scripts/backup-minio.ps1
powershell -ExecutionPolicy Bypass -File scripts/backup-all.ps1
```

- MariaDB dump ghi vào `backups/mariadb/BanHangDB-<timestamp>.sql`.
- MinIO mirror bucket `clothes` vào `backups/minio/clothes-<timestamp>/`.
- Backup scripts cần Docker stack đang chạy và network `clothingstore_default` tồn tại.

## Verification commands

```powershell
docker compose config
npm --prefix frontend run build
docker run --rm -v "${PWD}/backend:/workspace" -w /workspace maven:3.9.11-eclipse-temurin-21 mvn test
docker compose up --build -d
```

Runtime checks:

```powershell
Invoke-WebRequest http://localhost:8080/api/products
Invoke-WebRequest http://localhost:8080
```

*Tài liệu phản ánh trạng thái infrastructure tại **Phase 6 — Admin và vận hành**.*
