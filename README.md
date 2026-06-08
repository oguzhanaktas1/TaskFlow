# TaskFlow

A full-stack project management application built with **Spring Boot 4** and **Next.js 14**. Features a Kanban board, real-time notifications via WebSocket, file attachments via MinIO, and JWT authentication with refresh token rotation.

## Features

- **Kanban Boards** — drag-and-drop task management with customizable columns
- **Workspaces** — organize projects into isolated workspaces with role-based access (Owner / Admin / Member)
- **Tasks** — priorities, due dates, assignees, comments, and file attachments
- **Real-time** — WebSocket notifications for task assignments, comments, and board updates
- **Auth** — JWT access tokens (15 min) + refresh token rotation stored in Redis, rate-limited brute-force protection
- **File Storage** — MinIO object storage for task attachments with pre-signed download URLs
- **Activity Log** — full audit trail per workspace/board/task
- **REST API** — documented via Swagger UI at `/swagger-ui`

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 4.0, Spring Security, Hibernate 7, Flyway |
| Frontend | Next.js 14 (App Router), TypeScript, Tailwind CSS, TanStack Query |
| Database | PostgreSQL 17 |
| Cache | Redis 7 |
| Object Storage | MinIO |
| Containerization | Docker + Docker Compose |

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Browser                                  │
│              localhost:3000  (Next.js frontend)                  │
└──────────────────────┬──────────────────────────────────────────┘
                       │ /api/* (proxy rewrite)
┌──────────────────────▼──────────────────────────────────────────┐
│                  Spring Boot 4.0  :8080                          │
│                                                                  │
│   auth │ workspace │ board │ task │ comment │ attachment │ ...  │
│                                                                  │
│   JwtAuthFilter → SecurityConfig → Controllers → Services        │
└──────┬─────────────────────┬──────────────────┬─────────────────┘
       │                     │                  │
┌──────▼──────┐   ┌──────────▼──────┐  ┌───────▼───────┐
│ PostgreSQL  │   │     Redis        │  │     MinIO     │
│  (Flyway    │   │ (refresh tokens  │  │ (attachments) │
│  migrations)│   │  + Spring Cache) │  │               │
└─────────────┘   └─────────────────┘  └───────────────┘
```

## Project Structure

```
taskflow-java/
├── src/main/java/com/example/taskman/
│   ├── activity/          # Activity log module
│   ├── attachment/        # File upload / MinIO integration
│   ├── auth/              # JWT auth, refresh token rotation
│   ├── board/             # Boards and Kanban columns
│   ├── comment/           # Task comments
│   ├── notification/      # In-app notifications
│   ├── task/              # Tasks, assignees, drag-and-drop move
│   ├── user/              # User profile management
│   ├── websocket/         # WebSocket / STOMP broker
│   ├── workspace/         # Workspaces and membership
│   └── common/            # Security, config, exceptions, rate-limit
├── src/main/resources/
│   ├── db/migration/      # Flyway SQL migrations (V1–V3)
│   └── application.yml
├── frontend/
│   ├── src/
│   │   ├── app/           # Next.js App Router pages
│   │   │   ├── (auth)/    # Login / register
│   │   │   └── (app)/     # Protected workspace / board pages
│   │   ├── components/    # UI components (Kanban, TaskModal, Sidebar…)
│   │   ├── lib/           # Axios API client, TypeScript types
│   │   └── store/         # Zustand auth store
│   └── prisma/            # Prisma schema (mirrors Flyway — dev tooling only)
├── Dockerfile             # Backend container
└── docker-compose.yml     # Full local stack
```

## Prerequisites

- [Docker](https://www.docker.com/) + Docker Compose v2

That's it — everything else runs inside containers.

## Quick Start

```bash
# 1. Clone
git clone https://github.com/your-username/taskflow-java.git
cd taskflow-java

# 2. Create your env file
cp .env.example .env
# Open .env and set the passwords / JWT secret (see table below)

# 3. Start the full stack
docker compose up -d

# 4. Open
#   App:        http://localhost:3000
#   Swagger UI: http://localhost:8080/swagger-ui
#   MinIO:      http://localhost:9001
```

On first run, Docker will build both images and Flyway will run all DB migrations automatically.

## Environment Variables

| Variable | Description | Example |
|---|---|---|
| `DB_URL` | JDBC PostgreSQL URL | `jdbc:postgresql://postgres:5432/taskman` |
| `DB_USER` | Database username | `taskman` |
| `DB_PASSWORD` | Database password | `strongpassword` |
| `REDIS_PASSWORD` | Redis password | `redispass` |
| `JWT_SECRET` | HMAC-SHA512 key (min 32 chars) | `openssl rand -hex 32` |
| `MINIO_ACCESS_KEY` | MinIO root user | `minioadmin` |
| `MINIO_PASSWORD` | MinIO root password | `miniopass` |

Generate a secure JWT secret:
```bash
openssl rand -hex 32
```

## Database

Schema is managed by **Flyway**. Migrations in `src/main/resources/db/migration/`:

| Migration | Content |
|---|---|
| V1 | Core schema — users, workspaces, boards, columns, tasks, comments, attachments, labels |
| V2 | Performance indexes |
| V3 | Notifications and activity logs |

Runs automatically on startup — no manual steps needed.

## API

All endpoints under `/api/v1`, authenticated via `Authorization: Bearer <token>`.

| Module | Path |
|---|---|
| Auth | `/api/v1/auth` |
| Users | `/api/v1/users` |
| Workspaces | `/api/v1/workspaces` |
| Boards & Columns | `/api/v1/boards`, `/api/v1/columns` |
| Tasks | `/api/v1/tasks` |
| Comments | `/api/v1/comments` |
| Attachments | `/api/v1/attachments` |
| Notifications | `/api/v1/notifications` |
| Activity | `/api/v1/activity` |

Full interactive docs at **http://localhost:8080/swagger-ui**

## License

MIT
