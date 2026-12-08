<div align="center">

# AeroMaint AI

### AI-Powered Aviation Maintenance, Fleet Health Monitoring & Predictive Reliability Platform

[![CI](https://github.com/Njbalamani/AERO-MAINT-AI/actions/workflows/ci.yml/badge.svg)](https://github.com/Njbalamani/AERO-MAINT-AI/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=0b1220)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)

**AeroMaint AI** is a full-stack, role-based aviation MRO decision-support system that unifies fleet operations, maintenance execution, health monitoring, and ML-driven predictive indicators in one secure platform.

[Features](#key-features) • [Architecture](#system-architecture) • [Quick Start](#quick-start) • [API](#api-overview) • [Demo Accounts](#demo-accounts) • [License](#license)

</div>

> [!IMPORTANT]
> **Decision-support only.** AeroMaint AI does **not** certify airworthiness, does **not** issue regulatory certification, and does **not** replace certified maintenance personnel or approved maintenance programs. Predictive outputs are advisory. Development data is synthetic/simulated.

---

## Table of Contents
- [Key Features](#key-features)
- [Tech Stack](#tech-stack)
- [System Architecture](#system-architecture)
- [Core Workflow](#core-workflow)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Configuration](#configuration)
- [Demo Accounts](#demo-accounts)
- [API Overview](#api-overview)
- [Reports & Exports](#reports--exports)
- [Security & Compliance Notes](#security--compliance-notes)
- [Deployment](#deployment)
- [License](#license)
- [Author](#author)

## Key Features

| Area | Capabilities |
|---|---|
| **Fleet Management** | Aircraft registry, model catalog, utilization (hours/cycles), status tracking (In Service / Maintenance / AOG / Stored) |
| **Maintenance Execution** | Work orders with enforced status workflow, task checklists, priority, assignment, manager/inspector approval gate |
| **Scheduling & Inspections** | Maintenance schedules, interval tracking, inspections with findings/results |
| **Component Lifecycle** | Component install/remove history, life limits, operating hours/cycles |
| **Health Monitoring** | Sensor/health readings, anomaly flagging, per-aircraft health snapshot |
| **Predictive AI (Advisory)** | RUL / failure-risk predictions via ML service integration with graceful fallback, severity & confidence scoring |
| **Alerts & Notifications** | Rule/health/prediction alerts with acknowledge/resolve lifecycle, in-app notification feed, real-time WebSocket events |
| **Inventory** | Spare parts stock, minimum thresholds, below-minimum flags, supplier/purchase records |
| **Reporting** | One-click CSV exports (fleet, work orders, predictions, inventory) |
| **Governance** | JWT auth, RBAC (Admin/Manager/Technician/Inspector/Viewer), audit log, validation, rate limiting, structured errors |

## Tech Stack

- **Frontend:** React 18, Vite, React Router, Recharts, Axios, Lucide Icons
- **Backend:** Java 21, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA, Validation, WebSocket (STOMP), Actuator
- **Data:** PostgreSQL 16, Flyway migrations, Redis 7
- **ML:** Python ML microservice integration (RUL/failure-risk) with safe fallback
- **DevOps:** Docker / Docker Compose, GitHub Actions CI, Nginx-ready static frontend

## System Architecture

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

## Core Workflow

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

## Project Structure

```text
Aero-Maint-AI/
├── backend/                  # Spring Boot API
│   ├── src/main/java/com/aeromaint/
│   │   ├── config/           # Security, CORS, WebSocket, seeder
│   │   ├── domain/           # JPA entities
│   │   ├── dto/              # Request/response DTOs
│   │   ├── repository/       # Spring Data repositories
│   │   ├── security/         # JWT, RBAC, rate limit
│   │   ├── service/          # Business logic
│   │   └── web/              # REST controllers
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/     # Flyway SQL migrations
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                 # React dashboard
│   ├── src/
│   │   ├── api/              # API client
│   │   ├── components/       # Layout/UI
│   │   ├── pages/            # Dashboard, Fleet, WO, Alerts, etc.
│   │   └── styles/
│   ├── package.json
│   └── vite.config.js
├── .github/workflows/ci.yml  # CI build (backend + frontend)
├── docker-compose.yml        # Postgres, Redis, backend
├── .env.example
├── LICENSE
└── README.md
```

## Prerequisites

- **Java 21+** (backend)
- **Maven 3.9+** (or use IDE / Docker build)
- **Node.js 20+** and npm (frontend)
- **Docker Desktop** (for Postgres/Redis/compose)

## Quick Start

### 1) Clone
```bash
git clone https://github.com/Njbalamani/AERO-MAINT-AI.git
cd AERO-MAINT-AI
```

### 2) Configure environment
```bash
# Windows (PowerShell)
Copy-Item .env.example .env

# macOS/Linux
cp .env.example .env
```
> Set a strong `JWT_SECRET` before any non-local use.

### 3) Start infrastructure (PostgreSQL + Redis)
```bash
docker compose up -d postgres redis
```

### 4) Run the backend
```bash
cd backend
mvn spring-boot:run
```
Backend: `http://localhost:8080` &nbsp;|&nbsp; Swagger UI: `http://localhost:8080/swagger-ui.html` &nbsp;|&nbsp; Health: `http://localhost:8080/actuator/health`

### 5) Run the frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend: `http://localhost:5173` (proxies `/api` and `/ws` to the backend).

### One-command (Docker)
```bash
docker compose up -d --build
```
Runs Postgres, Redis, and the backend container. Then start the frontend with `npm run dev` (or serve `frontend/dist` via Nginx).

## Configuration

Key settings (`.env.example`):

| Variable | Description | Default |
|---|---|---|
| `POSTGRES_DB/USER/PASSWORD` | Database credentials | `aeromaint` / `change-me-postgres` |
| `DB_URL` | JDBC URL | `jdbc:postgresql://localhost:5432/aeromaint` |
| `JWT_SECRET` | JWT signing secret (use 64+ chars) | change-me |
| `JWT_EXPIRATION_MS` | Token TTL | `86400000` (24h) |
| `CORS_ALLOWED_ORIGINS` | Allowed frontend origin | `http://localhost:5173` |
| `ML_SERVICE_URL` | ML microservice base URL | `http://localhost:8000` |
| `SEED_DATA` | Seed synthetic demo data | `true` |

## Demo Accounts

Seeded on first run (organization: `AERODEMO`, synthetic data):

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `Admin@12345` |
| Maintenance Manager | `manager` | `Manager@12345` |
| Technician | `technician` | `Technician@12345` |
| Inspector | `inspector` | `Inspector@12345` |
| Viewer | `viewer` | `Viewer@12345` |

## API Overview

Base path: `/api` (JWT Bearer auth required except login). Full spec at `/swagger-ui.html`.

| Module | Endpoints (examples) |
|---|---|
| Auth | `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/change-password` |
| Dashboard | `GET /api/dashboard` |
| Aircraft | `GET/POST/PUT /api/aircraft`, `GET /api/aircraft/models` |
| Work Orders | `GET/POST /api/work-orders`, `PATCH /api/work-orders/{id}/status`, `PATCH .../tasks/{taskId}` |
| Alerts | `GET /api/alerts`, `POST /api/alerts/{id}/acknowledge`, `POST /api/alerts/{id}/resolve` |
| Predictions | `GET /api/predictions`, `POST /api/predictions/generate` |
| Inventory | `GET /api/inventory/parts` (+ CRUD) |
| Inspections / Schedules | `GET/POST /api/inspections`, `GET/POST /api/maintenance-schedules` |
| Health / Flights | `GET/POST /api/health-readings`, `GET/POST /api/flight-records` |
| Reports | `GET /api/reports/fleet.csv`, `work-orders.csv`, `predictions.csv`, `inventory.csv` |
| Notifications | `GET /api/notifications`, `POST /api/notifications/{id}/read` |
| System/Audit | `GET /api/system/info`, `GET /api/audit-logs` |

## Reports & Exports

The Reports page exports authenticated CSVs for operational review:
- **Fleet report** — registry, status, utilization, next due
- **Work orders report** — status, priority, costs, timestamps
- **Predictions report** — RUL/risk/confidence (advisory)
- **Inventory report** — stock, minimums, below-minimum flags

## Security & Compliance Notes

- Stateless JWT authentication + role-based access control.
- Passwords hashed with BCrypt; secrets via environment variables (never committed).
- Input validation, structured error responses, and per-client rate limiting.
- Audit logging for key actions (auth, work orders, alerts, predictions).
- CORS restricted to configured origins.
- **Safety boundary:** predictive outputs and health scores are decision-support indicators only and must not be treated as airworthiness certification.

## Deployment

- **Frontend:** `cd frontend && npm run build` → serve `frontend/dist` (Nginx/Static host). Set proxy to backend `/api` and `/ws`.
- **Backend:** `mvn -DskipTests package` → run `target/aeromaint-backend.jar` (Java 21) or use `backend/Dockerfile`.
- **Database:** managed PostgreSQL + Redis; Flyway auto-applies migrations on startup.
- Configure production `JWT_SECRET`, DB credentials, CORS origin, and TLS at the edge.

## License

Distributed under the **MIT License**. See [`LICENSE`](LICENSE) for details.

## Author

**N J Bala Manikantan**  
GitHub: [@Njbalamani](https://github.com/Njbalamani)

---
<div align="center">
<sub>Built for safer, smarter, data-driven aviation maintenance operations — decision support, not certification.</sub>
</div>
