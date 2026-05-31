<div align="center">

# ClothingStore

**Website bán quần áo theo kiến trúc 8 thành phần, có catalog, auth, cart, checkout, admin và vận hành local.**

![Java](https://img.shields.io/badge/Java-21-red?style=for-the-badge)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-green?style=for-the-badge)
![Next.js](https://img.shields.io/badge/Next.js-App_Router-black?style=for-the-badge)
![Kafka](https://img.shields.io/badge/Kafka-Orders-orange?style=for-the-badge)
![MariaDB](https://img.shields.io/badge/MariaDB-Database-brown?style=for-the-badge)
![Redis](https://img.shields.io/badge/Redis-Cache%2FCart-red?style=for-the-badge)
![MinIO](https://img.shields.io/badge/MinIO-Product_Media-red?style=for-the-badge)
![Prometheus](https://img.shields.io/badge/Prometheus-Metrics-orange?style=for-the-badge)

[Overview](#overview) · [System Flow](#system-flow) · [Quick Start](#quick-start) · [Pipelines](#application-pipelines) · [Repository Map](#repository-map) · [Docs](#docs-index)

</div>

---

## Overview

ClothingStore là website e-commerce bán quần áo local-first. Hệ thống gồm Next.js frontend, Spring Boot Core API, Kafka worker, NGINX reverse proxy, MariaDB, Redis, MinIO và Prometheus để phục vụ catalog, cart, checkout, admin sản phẩm/order và dashboard vận hành.

| Area | Current state |
|---|---|
| Frontend | Implemented: catalog, product detail, auth, cart, checkout, orders, admin metrics/orders/products/accounts |
| Backend API | Implemented: catalog, auth/session, cart, checkout, order APIs, admin APIs, account activation, metrics proxy |
| Worker | Implemented: Kafka order consumer, inventory, COD payment, notification, loyalty |
| Infrastructure | Implemented: Docker Compose dev stack, NGINX dev proxy, MariaDB, Redis, Kafka, MinIO, Prometheus |
| Source whitelist | Git is configured to commit only required source/config; local artifacts such as backups/scripts/assets/templates/prod secrets stay ignored |
| Next phase | Planned: Phase 9 — not defined yet |

---

## System Flow

```mermaid
flowchart LR
    Browser[Browser] --> NGINX[NGINX / Reverse Proxy]
    NGINX --> Frontend[Next.js Frontend]
    NGINX --> API[Spring Boot Core API]

    API --> MariaDB[(MariaDB)]
    API --> Redis[(Redis cache/cart)]
    API --> MinIO[(MinIO product media)]
    API --> Kafka[(Kafka orders topic)]

    Kafka --> Worker[Spring Kafka Worker]
    Worker --> MariaDB
    Worker --> Redis

    Prometheus[Prometheus] --> API
    Prometheus --> Worker
    Frontend --> AdminMetrics[Admin metrics UI]
    AdminMetrics --> API
```

---

## Quick Start

Run commands from the repository root.

### 1. Full local runtime

```powershell
Copy-Item .env.example .env
docker compose up --build -d
```

`docker-compose.yml` reads required centralized values from the root `.env` and fails fast when a required variable is missing. The committed `.env.example` is only a placeholder template; the real local `.env` is ignored by git.

The local Compose stack is dev-hot-reload oriented: frontend source is bind-mounted into Next dev, backend/worker run `mvn spring-boot:run` with DevTools restart, and Prometheus config is reloaded by a small watcher sidecar.

Main entry point:

```text
http://localhost:8080
```

### 2. Verify core routes

```powershell
Invoke-WebRequest http://localhost:8080
Invoke-WebRequest http://localhost:8080/api/products
Invoke-WebRequest http://localhost:8080/api/health
```

### 3. Admin account

| Email | Password |
|---|---|
| `admin@clothingstore.local` | `admin123` |

Admin pages:

| Page | URL |
|---|---|
| Metrics dashboard | `http://localhost:8080/admin` |
| Orders dashboard | `http://localhost:8080/admin/orders` |
| Products dashboard | `http://localhost:8080/admin/products` |
| Accounts dashboard | `http://localhost:8080/admin/accounts` |

### 4. Source files committed to git

The repository uses a whitelist `.gitignore`. Commit only the source/config needed to run the app:

```text
backend/
frontend/
worker/
infras/
docs/explanations/
.env.example
docker-compose.yml
README.md
LICENSE
```

Local/generated material stays ignored, including `.env`, `.claude/`, `backups/`, `scripts/`, root `assets/`, `templates/`, production overlays/certs/secrets, `docs/plannings/`, build outputs and dependencies.

---

## Manual Start

### 1. Infrastructure and services

```powershell
docker compose up --build -d
```

This starts NGINX, frontend, backend, worker, MariaDB, Redis, Kafka, MinIO, Prometheus, internal metrics exporters, phpMyAdmin, Kafka UI and RedisInsight. Prometheus scrapes application metrics, exporters and blackbox availability probes; `/admin` displays the full-stack metrics summary through the backend API.

### 2. Frontend only

```powershell
npm --prefix frontend install
npm --prefix frontend run dev
```

Frontend default dev URL:

```text
http://localhost:3000
```

### 3. Backend / worker checks

```powershell
docker run --rm -v "${PWD}\backend:/workspace" -w /workspace maven:3.9.11-eclipse-temurin-21 mvn test -q
docker run --rm -v "${PWD}\worker:/workspace" -w /workspace maven:3.9.11-eclipse-temurin-21 mvn test -q
```

### 4. Frontend build

```powershell
npm --prefix frontend run build
```

---

## Application Pipelines

### Catalog pipeline

| Step | Component | Action |
|---:|---|---|
| 1 | Browser | Opens home/product page |
| 2 | NGINX | Routes `/` to frontend and `/api/*` to backend |
| 3 | Frontend | Fetches catalog/product data |
| 4 | Backend | Reads Redis cache first, MariaDB on miss |
| 5 | MinIO | Serves product image URLs |

### Cart and checkout pipeline

| Step | Component | Action |
|---:|---|---|
| 1 | User | Adds product variant to cart |
| 2 | Backend | Validates product/variant and stores cart in Redis |
| 3 | User | Checks out cart |
| 4 | Backend | Creates order/payment in MariaDB |
| 5 | Backend | Publishes order event to Kafka |
| 6 | Worker | Processes inventory, COD payment, notification and loyalty points |

### Admin operations pipeline

| Step | Component | Action |
|---:|---|---|
| 1 | Admin | Logs in with `ADMIN` role |
| 2 | Frontend | Shows admin dashboard links |
| 3 | Backend | Protects `/api/admin/**` with admin role |
| 4 | Admin products | Creates/updates/soft-deletes products, variants and media |
| 5 | Admin orders | Lists all orders and opens order detail |
| 6 | Admin metrics | Reads backend-proxied Prometheus metrics |

### Monitoring pipeline

| Step | Component | Action |
|---:|---|---|
| 1 | Backend/Worker | Export `/actuator/prometheus` metrics |
| 2 | Prometheus | Pulls metrics from backend and worker |
| 3 | Backend admin API | Queries Prometheus |
| 4 | Admin dashboard | Displays service uptime, memory and request counts |

---

## Deployment Profiles

| Profile | Command / Entry point | Includes | Status |
|---|---|---|---|
| Local full stack | `docker compose up --build -d` | NGINX, frontend, backend, worker, DB/cache/broker/storage/monitoring | Implemented |
| Frontend dev | `npm --prefix frontend run dev` | Next.js app on host | Implemented |
| Backend test | Maven container command | Spring Boot test suite | Implemented |
| Local source stack | `docker compose up --build -d` | Dev Compose stack driven by root `.env` | Implemented |
| Production deployment | external/private config | Keep production env, HTTPS config, certs and overlays outside the committed source whitelist | Planned/ops-owned |
| Production hardening | completed Phase 7 baseline | publish only NGINX `80/443`, keep app/infra services internal, use real secrets outside git | Implemented baseline |

---

## Repository Map

```text
.
├── README.md                         Project overview and local usage
├── LICENSE                           MIT license
├── docker-compose.yml                Local full-stack orchestration, env-driven
├── .env.example                      Local/dev placeholder environment template
├── infras/
│   ├── nginx.conf                    Dev reverse proxy config
│   ├── nginx.prod.conf               Production NGINX template config without certs/secrets
│   ├── prometheus.yml                Prometheus scrape config and reloadable dev monitoring config
│   ├── redis.conf                    Redis runtime config for local Compose
│   ├── mariadb.cnf                   MariaDB server config for local Compose
│   └── kafka.properties              Kafka single-node KRaft config reference for local Compose
├── frontend/                         Next.js storefront and admin UI
│   ├── Dockerfile
│   └── src/
│       ├── app/                      Next.js App Router route/layout files
│       ├── features/                 Feature modules: API, DTOs, hooks, screens, state, types, components
│       ├── layouts/                  App shell layout components
│       └── styles/                   Design tokens and shared class helpers
├── backend/                          Spring Boot Core API source
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/clothingstore/
│       │   ├── controllers/          REST controllers and web helpers
│       │   ├── dtos/                 Request/response API contracts
│       │   ├── services/             Use cases and business orchestration
│       │   ├── repositories/         Cache/storage/messaging and domain-scoped persistence repositories
│       │   ├── models/               Domain models/enums and JPA entities
│       │   ├── middlewares/          Security/auth pipeline and global API error handling
│       │   └── configs/              Redis config and seed runner
│       └── test/                     Backend controller/middleware/service/DTO tests
├── worker/                           Spring Boot Kafka worker source
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       └── main/java/com/clothingstore/
│           ├── middlewares/          Kafka message listener pipeline
│           ├── services/             Order event use case orchestration
│           ├── repositories/         Persistence/cache/payment/notification integrations
│           ├── models/               Domain models/enums and JPA entities
│           └── configs/              Redis config
└── docs/
    └── explanations/                 Service-level technical explanations committed as source context
        ├── backend-explanation.md
        ├── worker-explanation.md
        ├── frontend-explanation.md
        └── infrastructure-explanation.md
```

---

## Docs Index

| Document | Purpose |
|---|---|
| `docs/explanations/backend-explanation.md` | Backend Core API architecture, APIs and publisher flow |
| `docs/explanations/worker-explanation.md` | Kafka worker structure, order event processing and idempotency |
| `docs/explanations/frontend-explanation.md` | Next.js UI structure, pages, services and behavior |
| `docs/explanations/infrastructure-explanation.md` | Docker Compose, NGINX, Prometheus, MinIO/MariaDB backup and runtime ports |

---

## Local Service Ports

| Service | URL / Port | Notes |
|---|---|---|
| NGINX entry | `http://localhost:8080` | Public local entry point |
| Frontend | `frontend:3000` | Internal Docker network via NGINX |
| Backend API | `backend:8080` | Internal Docker network via NGINX, Kafka listener disabled |
| Worker | `worker:8080` | Internal Docker network, builds from `worker/`, Kafka listener enabled |
| Prometheus | `http://localhost:9005` | Dev host port only; production internal-only |
| MariaDB | `localhost:3306` | Dev host port only; production internal-only, database `BanHangDB`, config `infras/mariadb.cnf` |
| Redis | `localhost:6379` | Dev host port only; production internal-only, config `infras/redis.conf` |
| Kafka | `localhost:9092` | Dev host port only; production internal-only, topic `orders`, config reference `infras/kafka.properties` |
| MinIO API | `http://localhost:9000` | Dev host port only; production internal-only, bucket `clothes`, configured by env/command |
| MinIO Console | `http://localhost:9001` | Dev credentials only; production internal-only |
| phpMyAdmin | `http://localhost:9002` | MariaDB UI |
| Kafka UI | `http://localhost:9003` | Kafka topic/consumer UI |
| RedisInsight | `http://localhost:9004` | Redis UI |

---

## Notes On Accuracy

- The committed source whitelist intentionally excludes local/runtime/private material such as `.env`, `.claude/`, `backups/`, `scripts/`, root `assets/`, `templates/`, production overlays/certs/secrets and `docs/plannings/`.
- Production secrets/certs/overlays should live outside the committed source whitelist; production should publish only NGINX `80/443`, while frontend/backend/worker/infra services stay on Docker/internal networks.
- Backend and worker now use Layered Java packages. Persistence repositories are grouped by domain subpackage with `Repository` interfaces, `RepositoryImpl` implementations and JPA files.
- The worker is a separate Docker service and now builds from its own root `worker/` Spring Boot source module; backend only publishes order events.
- Prometheus actively scrapes metrics; backend and worker only export metrics, and production Prometheus should remain internal-only.
- MariaDB, Redis, Kafka, NGINX and Prometheus source configs live under `infras/`; MinIO stays env/command configured instead of using a comparable source `.conf` file.
- Product delete in admin is soft delete: products become `INACTIVE`, public catalog/detail no longer show them.
- Default credentials and secrets are development-only.
- Backup data under `backups/` and generated folders such as `frontend/.next/`, `frontend/node_modules/`, `backend/target/` should not be treated as source of truth.
