# Restaurant Management System

[![CI](https://github.com/AAU-CTBE-SiTE/EAD-project-yadeni-getu-ugr-7202-16/actions/workflows/ci.yml/badge.svg)](https://github.com/AAU-CTBE-SiTE/EAD-project-yadeni-getu-ugr-7202-16/actions/workflows/ci.yml)

Enterprise Application Development final capstone (Addis Ababa University, CTBE, SiTE).
A production-style microservices system for running a restaurant: menu, tables, orders with a
kitchen workflow, billing and payments, and an AI assistant that answers from real data.

## Architecture

```mermaid
flowchart LR
    Browser["React frontend<br/>(nginx, :5173)"] --> Gateway["API Gateway<br/>Spring Cloud Gateway :8080"]
    Gateway --> Auth["auth-user-service<br/>:8081"]
    Gateway --> Menu["menu-inventory-service<br/>:8082"]
    Gateway --> Order["order-service<br/>:8083"]
    Gateway --> AI["ai-service<br/>Spring AI :8084"]
    Auth --> DBA[("MySQL auth_db")]
    Menu --> DBM[("MySQL menu_db")]
    Order --> DBO[("MySQL order_db")]
    Order -- "price and availability" --> Menu
    AI -- "tool calls with caller's JWT" --> Menu
    AI -- "tool calls with caller's JWT" --> Order
    AI --> Ollama["Ollama<br/>LLM"]
    Config["Config Server :8888"] --> ConfigRepo[("GitHub config repository")]
    Auth -.-> Config
    Menu -.-> Config
    Order -.-> Config
    AI -.-> Config
    Gateway -.-> Config
    Eureka["Eureka :8761"]
    Auth -.-> Eureka
    Menu -.-> Eureka
    Order -.-> Eureka
    AI -.-> Eureka
    Gateway -.-> Eureka
    Gateway -. "OTLP traces" .-> Jaeger["Jaeger UI :16686"]
    Auth -. "OTLP traces" .-> Jaeger
    Order -. "OTLP traces" .-> Jaeger
```

| Service | Responsibility | Database |
|---|---|---|
| `config-server` | Serves per-service, per-profile configuration from a private GitHub repository | none |
| `discovery-server` | Eureka service registry | none |
| `api-gateway` | Single entry point, routing, CORS, aggregated Swagger UI | none |
| `auth-user-service` | Registration, JWT login, roles, staff accounts | MySQL `auth_db` |
| `menu-inventory-service` | Categories and foods: search, pagination, availability | MySQL `menu_db` |
| `order-service` | Tables, orders, status workflow, billing and payments | MySQL `order_db` |
| `ai-service` | Spring AI assistant using tool calling over the other services | none |
| `frontend` | React + TypeScript client with role-aware screens | none |

### Order workflow

`PENDING -> CONFIRMED -> PREPARING -> READY -> SERVED -> PAID`, and `CANCELLED` while still `PENDING` or `CONFIRMED`.
Invalid transitions are rejected. Totals, discount limits and tax are calculated on the server.

### Roles

| Role | Can do |
|---|---|
| ADMIN | Everything, including creating staff accounts |
| WAITER | Create and confirm orders, serve, manage table status |
| KITCHEN | Start preparing and mark orders ready, change food availability |
| CASHIER | Record payments (discount limited to 10%) |
| INVENTORY_MANAGER | Reserved for stock features (not part of this version) |
| CUSTOMER | Browse the menu, place and cancel own pending orders, ask the AI assistant about own data |

## Quick start

Requirements: Docker Desktop and about 12 GB of free RAM.

```bash
cp .env.example .env      # then fill in the real values
docker compose up --build
```

The first start takes a while (image builds and the AI model download). When `docker compose ps` shows the
services as healthy, open:

| What | URL |
|---|---|
| Application | http://localhost:5173 |
| API Gateway health | http://localhost:8080/actuator/health |
| Swagger UI (all services) | http://localhost:8080/swagger-ui.html |
| Jaeger (traces) | http://localhost:16686 |

See [DEPLOYMENT.md](DEPLOYMENT.md) for details, troubleshooting and teardown.

## Environment variables

Defined in `.env` (git-ignored). `.env.example` lists every variable with a placeholder.

| Variable | Purpose |
|---|---|
| `CONFIG_REPO_URI`, `GIT_USERNAME`, `GIT_TOKEN` | Config Server access to the private config repository |
| `DB_ROOT_PASSWORD`, `DB_USERNAME`, `DB_PASSWORD` | MySQL containers and the services' database login |
| `JWT_SECRET` | Signing key shared by the services (at least 32 characters) |
| `ADMIN_PASSWORD` | Password of the seeded administrator |
| `DEMO_PASSWORD` | Password of the seeded demo users (one per role) |
| `OLLAMA_MODEL` | Model pulled and used by the AI service (default `qwen2.5:3b`) |

## Test users

Seeded at start-up by `auth-user-service`. The administrator password is `ADMIN_PASSWORD`; every other user has `DEMO_PASSWORD`.

| Role | Email |
|---|---|
| ADMIN | admin@restaurant.local |
| WAITER | waiter@restaurant.local |
| KITCHEN | kitchen@restaurant.local |
| CASHIER | cashier@restaurant.local |
| INVENTORY_MANAGER | inventory@restaurant.local |
| CUSTOMER | customer@restaurant.local |

## API documentation

- Swagger UI with every service: http://localhost:8080/swagger-ui.html (use the Authorize button with a token from `/api/auth/login`)
- OpenAPI JSON per service: `docs/openapi/` (generate with `scripts/export-openapi.sh` or `.ps1`)
- Postman collection, including the AI endpoints: `docs/postman/restaurant.postman_collection.json`
- Distributed trace screenshot: `docs/jaeger-trace.png`

## Development

Run the services from the IDE with the `dev` profile (set `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_PASSWORD`
and, for Config Server, `CONFIG_REPO_URI`, `GIT_USERNAME`, `GIT_TOKEN` as environment variables). Start order: Config Server,
Eureka, Gateway, then the other services. A local Jaeger for traces:

```bash
docker run --rm -p 16686:16686 -p 4318:4318 jaegertracing/jaeger:latest
```

Tests (unit tests with Mockito, integration tests against an in-memory database) run with `mvn verify` in each service folder
and in CI.

## Configuration

Service settings live in a separate GitHub repository (`...-config`) and are served by the Config Server:
`<service>-dev.yml` for local runs, `<service>-docker.yml` for Docker Compose, plus shared `application*.yml` files.
Passwords and keys are never stored there; they appear only as `${PLACEHOLDERS}` and come from environment variables.
