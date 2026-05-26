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
| Frontend | Implemented: catalog, product detail, auth, cart, checkout, orders, admin metrics/orders/products |
| Backend API | Implemented: catalog, auth/session, cart, checkout, order APIs, admin APIs, metrics proxy |
| Worker | Implemented: Kafka order consumer, inventory, COD payment, notification, loyalty |
| Infrastructure | Implemented: Docker Compose, NGINX dev proxy, MariaDB, Redis, Kafka, MinIO, Prometheus |
| Production template | Implemented: HTTPS NGINX template and local backup scripts |
| Next phase | Planned: production hardening |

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
docker compose up --build -d
```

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
| `admin@clothingstore.local` | `password123` |

Admin pages:

| Page | URL |
|---|---|
| Metrics dashboard | `http://localhost:8080/admin` |
| Orders dashboard | `http://localhost:8080/admin/orders` |
| Products dashboard | `http://localhost:8080/admin/products` |

### 4. Backup local data

Requires the Docker stack and `clothingstore_default` network to be running.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/backup-mariadb.ps1
powershell -ExecutionPolicy Bypass -File scripts/backup-minio.ps1
powershell -ExecutionPolicy Bypass -File scripts/backup-all.ps1
```

Backups are written under `backups/` and should not be committed or shared.

---

## Manual Start

### 1. Infrastructure and services

```powershell
docker compose up --build -d
```

This starts NGINX, frontend, backend, worker, MariaDB, Redis, Kafka, MinIO, Prometheus, phpMyAdmin, Kafka UI and RedisInsight.

### 2. Frontend only

```powershell
npm --prefix frontend install
npm --prefix frontend run dev
```

Frontend default dev URL:

```text
http://localhost:3000
```

### 3. Backend tests

```powershell
docker run --rm -v "${PWD}/backend:/workspace" -w /workspace maven:3.9.11-eclipse-temurin-21 mvn test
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
| Production NGINX template | `nginx/nginx.prod.conf` | HTTPS proxy template for frontend/backend | Implemented |
| Production hardening | Phase 7 roadmap | prod env/compose/security/restore/observability | Planned |

---

## Repository Map

```text
.
├── README.md                         Project overview and local usage
├── LICENSE                           MIT license
├── CLAUDE.md                         Project rules for Claude Code
├── docker-compose.yml                Local full-stack orchestration
├── .env.example                      Sample environment variables
├── assets/                           Seed product images for dev catalog
├── nginx/
│   ├── nginx.conf                    Dev reverse proxy config
│   └── nginx.prod.conf               Production HTTPS reverse proxy template
├── monitoring/
│   └── prometheus.yml                Prometheus scrape config for backend/worker
├── scripts/
│   ├── backup-all.ps1                Runs all local backups
│   ├── backup-mariadb.ps1            MariaDB dump backup
│   └── backup-minio.ps1              MinIO bucket mirror backup
├── backups/                          Local backup output, do not commit data
├── frontend/                         Next.js storefront and admin UI
│   ├── Dockerfile
│   └── src/
│       ├── app/                      App Router pages
│       ├── components/               Product/cart/order/admin UI components
│       ├── hooks/                    UI orchestration hooks
│       ├── services/                 Backend API clients
│       ├── schemas/                  Contract and validation constants
│       ├── state/                    UI/cart state skeleton
│       ├── styles/                   Design tokens/style helpers
│       └── types/                    Shared frontend contracts
├── backend/                          Spring Boot Core API and worker source
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/clothingstore/
│       │   ├── domain/               Domain models and business rules
│       │   ├── application/          Use cases
│       │   ├── ports/                Persistence/cache/storage/messaging ports
│       │   └── adapters/             Web/persistence/cache/security/storage adapters
│       └── test/                     Backend tests
└── docs/
    ├── explanations/                 Service-level technical explanations
    └── plannings/planning.md         Roadmap and current project context
```

---

## Docs Index

| Document | Purpose |
|---|---|
| `docs/plannings/planning.md` | Roadmap, current phase, target architecture and runtime context |
| `docs/explanations/backend-explanation.md` | Backend architecture, APIs, worker and business flow |
| `docs/explanations/frontend-explanation.md` | Next.js UI structure, pages, services and behavior |
| `docs/explanations/infrastructure-explanation.md` | Docker Compose, NGINX, Prometheus, MinIO/MariaDB backup and runtime ports |

---

## Local Service Ports

| Service | URL / Port | Notes |
|---|---|---|
| NGINX entry | `http://localhost:8080` | Public local entry point |
| Frontend | `frontend:3000` | Internal Docker network via NGINX |
| Backend API | `backend:8080` | Internal Docker network via NGINX, Kafka listener disabled |
| Worker | `worker:8080` | Internal Docker network, Kafka listener enabled |
| Prometheus | `http://localhost:9005` | Scrapes backend/worker metrics |
| MariaDB | `localhost:3306` | Database `BanHangDB` |
| Redis | `localhost:6379` | Catalog cache and cart cache |
| Kafka | `localhost:9092` | Topic `orders` |
| MinIO API | `http://localhost:9000` | Bucket `clothes` |
| MinIO Console | `http://localhost:9001` | Dev credentials only |
| phpMyAdmin | `http://localhost:9002` | MariaDB UI |
| Kafka UI | `http://localhost:9003` | Kafka topic/consumer UI |
| RedisInsight | `http://localhost:9004` | Redis UI |

---

## Notes On Accuracy

- Phase 6 is complete: admin products/media, admin orders, Prometheus metrics dashboard, worker separation, production NGINX template and backup scripts are present.
- The worker is a separate Docker service but currently uses the same backend source/image with Kafka listener enabled.
- Prometheus actively scrapes metrics; backend and worker only export metrics.
- Product delete in admin is soft delete: products become `INACTIVE`, public catalog/detail no longer show them.
- Default credentials and secrets are development-only.
- Backup data under `backups/` and generated folders such as `frontend/.next/`, `frontend/node_modules/`, `backend/target/` should not be treated as source of truth.
