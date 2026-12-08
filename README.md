<div align="center">

# ✈️ AeroMaint AI

### AI-Powered Aviation Maintenance, Fleet Health Monitoring & Predictive Reliability Platform

**Enterprise-style full-stack MRO decision-support system for safer, smarter, data-driven aircraft maintenance.**

<p>
  <a href="https://github.com/Njbalamani/AERO-MAINT-AI/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/Njbalamani/AERO-MAINT-AI/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Java" src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white">
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-3.3-6DB33F?logo=springboot&logoColor=white">
  <img alt="React" src="https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=0b1220">
  <img alt="PostgreSQL" src="https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white">
  <img alt="Redis" src="https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white">
  <img alt="License" src="https://img.shields.io/badge/License-MIT-green.svg">
</p>

<p>
  <a href="#-overview">Overview</a> •
  <a href="#-key-features">Features</a> •
  <a href="#-system-architecture">Architecture</a> •
  <a href="#-quick-start">Quick Start</a> •
  <a href="#-api-reference">API</a> •
  <a href="#-demo-accounts">Demo Accounts</a> •
  <a href="#-license">License</a>
</p>

</div>

---

> [!IMPORTANT]
> **Decision-support only.** AeroMaint AI does **not** certify airworthiness, does **not** issue regulatory certification, and does **not** replace certified maintenance personnel or approved maintenance programs. Predictive outputs are advisory. Demo data is synthetic/simulated.

---

## 📑 Table of Contents

<details open>
<summary><b>Expand / Collapse</b></summary>

- [✨ Overview](#-overview)
- [🚀 Key Features](#-key-features)
- [🧰 Tech Stack](#-tech-stack)
- [🏗️ System Architecture](#-system-architecture)
- [🔄 Core Workflow](#-core-workflow)
- [📁 Repository Structure](#-repository-structure)
- [✅ Prerequisites](#-prerequisites)
- [⚡ Quick Start](#-quick-start)
  - [1. Clone](#1-clone)
  - [2. Configure Environment](#2-configure-environment)
  - [3. Start Infrastructure](#3-start-infrastructure)
  - [4. Run the Backend](#4-run-the-backend)
  - [5. Run the Frontend](#5-run-the-frontend)
  - [Docker (One Command)](#docker-one-command)
- [⚙️ Configuration](#-configuration)
- [🔐 Demo Accounts](#-demo-accounts)
- [📡 API Reference](#-api-reference)
- [📊 Reports & Exports](#-reports--exports)
- [🛡️ Security & Compliance Notes](#-security--compliance-notes)
- [🌐 Deployment](#-deployment)
- [🧪 CI / Quality](#-ci--quality)
- [🗺️ Roadmap](#-roadmap)
- [📄 License](#-license)
- [👤 Author](#-author)

</details>

---

## ✨ Overview

**AeroMaint AI** is a production-style, role-based aviation MRO platform that brings fleet operations, maintenance execution, health monitoring, and ML-driven predictive indicators into one secure system.

It is designed to demonstrate real-world engineering: clean modular architecture, JWT/RBAC security, auditable workflows, real-time alerts, and a modern operations dashboard.

## 🚀 Key Features

| Domain | What you get |
|---|---|
| **Fleet Management** | Aircraft registry, model catalog, utilization (hours/cycles), status tracking (In Service / Maintenance / AOG / Stored) |
| **Maintenance Execution** | Work orders with enforced workflow, task checklists, priority, assignment, manager/inspector approval gate |
| **Scheduling & Inspections** | Maintenance schedules, interval tracking, inspections with findings/results |
| **Component Lifecycle** | Component install/remove history, life limits, operating hours/cycles |
| **Health Monitoring** | Sensor/health readings, anomaly flagging, per-aircraft health snapshot |
| **Predictive AI (Advisory)** | RUL / failure-risk predictions via ML integration with graceful fallback, severity & confidence scoring |
| **Alerts & Notifications** | Alerts with acknowledge/resolve lifecycle, in-app notification feed, real-time WebSocket events |
| **Inventory** | Spare parts stock, minimum thresholds, below-minimum flags, supplier/purchase records |
| **Reporting** | One-click CSV exports (fleet, work orders, predictions, inventory) |
| **Governance** | JWT auth, RBAC (Admin/Manager/Technician/Inspector/Viewer), audit log, validation, rate limiting, structured errors |

## 🧰 Tech Stack

| Layer | Technologies |
|---|---|
| **Frontend** | React 18, Vite, React Router, Recharts, Axios, Lucide Icons |
| **Backend** | Java 21, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA, Validation, WebSocket (STOMP), Actuator |
| **Data** | PostgreSQL 16, Flyway migrations, Redis 7 |
| **ML** | Python ML microservice integration (RUL/failure-risk) with safe fallback |
| **DevOps** | Docker / Docker Compose, GitHub Actions CI, Nginx-ready static frontend |

## 🏗️ System Architecture

```mermaid
flowchart LR
    U[User / Browser] -->|HTTPS| FE[React + Vite Dashboard]
    FE -->|REST /api + JWT| BE[Spring Boot API]
    FE <-->|STOMP /ws| BE
    BE --> PG[(PostgreSQL)]
    BE --> RD[(Redis)]
    BE -->|Predict / Train| ML[ML Service :8000]
    BE --> AUD[(Audit Log)]
    BE --> FS[(Document Storage)]

    subgraph Core Modules
      BE --> FLEET[Fleet & Components]
      BE --> WO[Work Orders & Inspections]
      BE --> HEALTH[Health Monitoring]
      BE --> PRED[Predictive Engine]
      BE --> INV[Inventory]
      BE --> REP[Reports / CSV]
    end
```

## 🔄 Core Workflow

```mermaid
flowchart TD
    A[Health Reading / Flight Data] --> B{Anomaly or Threshold?}
    B -- Yes --> C[Create Alert + Notification]
    B -- No --> D[Store & Update Health Snapshot]
    C --> E[Predictive Assessment RUL/Risk]
    D --> E
    E --> F{High / Critical Risk?}
    F -- Yes --> G[Generate Advisory + Alert]
    F -- No --> H[Monitor]
    G --> I[Create / Assign Work Order]
    I --> J[Technician Executes Tasks]
    J --> K[Inspection / Manager Approval]
    K --> L[Close WO + Audit Trail + Report]
```

## 📁 Repository Structure

```text
AERO-MAINT-AI/
├── .github/workflows/ci.yml          # CI (backend + frontend)
├── Aero-Maint-AI/                    # Application source (deployable)
│   ├── backend/                      # Spring Boot API (Java 21)
│   │   ├── src/main/java/com/aeromaint/
│   │   │   ├── config/               # Security, CORS, WebSocket, seeder
│   │   │   ├── domain/               # JPA entities
│   │   │   ├── dto/                  # Request/response DTOs
│   │   │   ├── repository/           # Spring Data repositories
│   │   │   ├── security/             # JWT, RBAC, rate limit
│   │   │   ├── service/              # Business logic
│   │   │   └── web/                  # REST controllers
│   │   ├── src/main/resources/
│   │   │   ├── application.yml
│   │   │   └── db/migration/         # Flyway SQL migrations
│   │   ├── Dockerfile
│   │   └── pom.xml
│   ├── frontend/                     # React + Vite dashboard
│   │   ├── src/api/                  # API client
│   │   ├── src/components/           # Layout/UI
│   │   ├── src/pages/                # Dashboard, Fleet, WO, Alerts, etc.
│   │   ├── src/styles/
│   │   ├── package.json
│   │   └── vite.config.js
│   ├── docs/                         # Project docs/notes
│   ├── docker-compose.yml            # Postgres, Redis, backend
│   ├── .env.example
│   ├── .gitignore
│   └── LICENSE
├── .gitignore
├── LICENSE
└── README.md
```

## ✅ Prerequisites

- **Java 21+**
- **Maven 3.9+** (or Docker build)
- **Node.js 20+** and npm
- **Docker Desktop** (recommended for Postgres/Redis)

## ⚡ Quick Start

### 1. Clone
```bash
git clone https://github.com/Njbalamani/AERO-MAINT-AI.git
cd AERO-MAINT-AI/Aero-Maint-AI
```

### 2. Configure Environment
```bash
# Windows (PowerShell)
Copy-Item .env.example .env

# macOS/Linux
cp .env.example .env
```
> Set a strong JWT_SECRET before any non-local use.

### 3. Start Infrastructure
```bash
docker compose up -d postgres redis
```

### 4. Run the Backend
```bash
cd backend
mvn spring-boot:run
```
- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

### 5. Run the Frontend
```bash
cd ../frontend
npm install
npm run dev
```
- App: http://localhost:5173 (proxies /api and /ws to backend)

### Docker (One Command)
```bash
docker compose up -d --build
```
Runs Postgres, Redis, and the backend container. Start the frontend via 
pm run dev or serve 
rontend/dist.

## ⚙️ Configuration

Key settings (Aero-Maint-AI/.env.example):

| Variable | Description | Default |
|---|---|---|
| POSTGRES_DB/USER/PASSWORD | Database credentials | eromaint / change-me-postgres |
| DB_URL | JDBC URL | jdbc:postgresql://localhost:5432/aeromaint |
| JWT_SECRET | JWT signing secret (64+ chars) | change-me |
| JWT_EXPIRATION_MS | Token TTL | 86400000 (24h) |
| CORS_ALLOWED_ORIGINS | Allowed frontend origin | http://localhost:5173 |
| ML_SERVICE_URL | ML microservice base URL | http://localhost:8000 |
| SEED_DATA | Seed synthetic demo data | 	rue |

## 🔐 Demo Accounts

Seeded on first run (organization: AERODEMO, synthetic data):

| Role | Username | Password |
|---|---|---|
| Admin | dmin | Admin@12345 |
| Maintenance Manager | manager | Manager@12345 |
| Technician | 	echnician | Technician@12345 |
| Inspector | inspector | Inspector@12345 |
| Viewer | 
iewer | Viewer@12345 |

## 📡 API Reference

Base path: /api (JWT Bearer auth required except login). Full spec: /swagger-ui.html.

| Module | Examples |
|---|---|
| Auth | POST /api/auth/login, GET /api/auth/me, POST /api/auth/change-password |
| Dashboard | GET /api/dashboard |
| Aircraft | GET/POST/PUT /api/aircraft, GET /api/aircraft/models |
| Work Orders | GET/POST /api/work-orders, PATCH /api/work-orders/{id}/status |
| Alerts | GET /api/alerts, POST /api/alerts/{id}/acknowledge, POST /api/alerts/{id}/resolve |
| Predictions | GET /api/predictions, POST /api/predictions/generate |
| Inventory | GET /api/inventory/parts (+ CRUD) |
| Health / Flights | GET/POST /api/health-readings, GET/POST /api/flight-records |
| Reports | GET /api/reports/fleet.csv, work-orders.csv, predictions.csv, inventory.csv |
| Notifications | GET /api/notifications, POST /api/notifications/{id}/read |
| Audit/System | GET /api/audit-logs, GET /api/system/info |

## 📊 Reports & Exports

Authenticated CSV exports for operational review:
- **Fleet** — registry, status, utilization, next due
- **Work Orders** — status, priority, costs, timestamps
- **Predictions** — RUL/risk/confidence (advisory)
- **Inventory** — stock, minimums, below-minimum flags

## 🛡️ Security & Compliance Notes

- Stateless JWT authentication + role-based access control.
- Passwords hashed with BCrypt; secrets via environment variables (never committed).
- Input validation, structured error responses, and per-client rate limiting.
- Audit logging for key actions (auth, work orders, alerts, predictions).
- CORS restricted to configured origins.
- **Safety boundary:** predictive outputs and health scores are decision-support indicators only and must not be treated as airworthiness certification.

## 🌐 Deployment

- **Frontend:** cd Aero-Maint-AI/frontend && npm run build → serve dist/ (Nginx/static host). Proxy /api and /ws to backend.
- **Backend:** cd Aero-Maint-AI/backend && mvn -DskipTests package → run 	arget/aeromaint-backend.jar (Java 21) or use ackend/Dockerfile.
- **Data:** managed PostgreSQL + Redis; Flyway auto-applies migrations on startup.
- Configure production JWT_SECRET, DB credentials, CORS origin, and TLS at the edge.

## 🧪 CI / Quality

GitHub Actions CI (.github/workflows/ci.yml) builds:
- **backend-build:** mvn -B -DskipTests package (Java 21)
- **frontend-build:** 
pm ci && npm run build (Node 20)

## 🗺️ Roadmap

- [ ] Full test suite (backend integration + frontend e2e)
- [ ] Role-aware UI actions & richer analytics drill-downs
- [ ] Production observability (metrics/tracing/log aggregation)
- [ ] Optional ML service container in compose
- [ ] PDF report exports & scheduled reporting

## 📄 License

Distributed under the **MIT License**. See [LICENSE](LICENSE) (root) and [Aero-Maint-AI/LICENSE](Aero-Maint-AI/LICENSE).

## 👤 Author

**N J Bala Manikantan**  
GitHub: [@Njbalamani](https://github.com/Njbalamani)

---
<div align="center">

**AeroMaint AI** — built for safer, smarter, data-driven aviation maintenance operations.  
<sub>Decision support, not certification.</sub>

</div>
