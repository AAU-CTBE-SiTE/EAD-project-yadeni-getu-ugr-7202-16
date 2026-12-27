# Deployment guide

## 1. Prerequisites

- Docker Desktop (or Docker Engine with the Compose plugin) running
- About 12 GB of free RAM and 15 GB of disk space (images, databases and the AI model)
- Access to the private GitHub config repository (a personal access token with the `repo` scope)
- An internet connection for the first start (image builds and the model download)

## 2. Environment variables

```bash
cp .env.example .env
```

Edit `.env` and set real values. `.env` is git-ignored; never commit it.

| Variable | Meaning |
|---|---|
| `CONFIG_REPO_URI` | HTTPS URL of the config repository |
| `GIT_USERNAME` / `GIT_TOKEN` | GitHub login and token used by the Config Server |
| `DB_ROOT_PASSWORD` | MySQL root password (containers only) |
| `DB_USERNAME` / `DB_PASSWORD` | Application database user (use `restaurant`, not `root`) |
| `JWT_SECRET` | Random secret, at least 32 characters |
| `ADMIN_PASSWORD` | Password of `admin@restaurant.local` |
| `DEMO_PASSWORD` | Password of the other seeded users |
| `OLLAMA_MODEL` | AI model, default `qwen2.5:3b` (must support tool calling) |

## 3. Start everything with one command

```bash
docker compose up --build
```

First start: 10 to 20 minutes. Check progress with `docker compose ps`; every service should become `healthy`
(`ollama-pull` exits when the model is downloaded). Startup order is enforced with healthchecks:
databases and Config Server, then Eureka, then the services.

## 4. URLs

| What | URL |
|---|---|
| Application | http://localhost:5173 |
| API Gateway health | http://localhost:8080/actuator/health |
| Swagger UI (all services) | http://localhost:8080/swagger-ui.html |
| Jaeger UI | http://localhost:16686 |

Only the gateway (8080), the frontend (5173) and the Jaeger UI (16686, local machine only) are published.
All other services are reachable only inside the Docker network.

## 5. Seeded test users

| Role | Email | Password |
|---|---|---|
| ADMIN | admin@restaurant.local | value of `ADMIN_PASSWORD` |
| WAITER | waiter@restaurant.local | value of `DEMO_PASSWORD` |
| KITCHEN | kitchen@restaurant.local | value of `DEMO_PASSWORD` |
| CASHIER | cashier@restaurant.local | value of `DEMO_PASSWORD` |
| INVENTORY_MANAGER | inventory@restaurant.local | value of `DEMO_PASSWORD` |
| CUSTOMER | customer@restaurant.local | value of `DEMO_PASSWORD` |

The menu (categories and foods) and five tables are seeded automatically too.

## 6. Verify the system

1. Log in as the waiter, create an order for a table, and confirm it.
2. Log in as the kitchen user: start preparing, mark ready. The dashboard updates by itself.
3. As the waiter, mark it served. As the cashier, record the payment and read the receipt.
4. Open the AI Assistant and ask "Which available foods cost less than 400 ETB?". The panel on the right shows the tool calls.
5. Open Jaeger, choose the `api-gateway` service and open a trace of `POST /api/orders`: it shows the gateway, order-service,
   the call to menu-inventory-service and the database queries. Save a screenshot as `docs/jaeger-trace.png`.

### Change a configuration value live (config repository demo)

1. In the config repository, edit `auth-user-service-docker.yml` (for example `app.jwt.expiration-seconds`) and push.
2. Restart the service so it reads the new value: `docker compose restart auth-user-service`.
3. Check the effect (for example the `expiresInSeconds` field of a login response).

## 7. Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `variable is not set` when starting | A value is missing in `.env` |
| A service stays `unhealthy` | `docker compose logs <service>`. The first suspect is the Config Server: check `GIT_TOKEN` and `CONFIG_REPO_URI` |
| `port is already allocated` | Another program uses 8080, 5173 or 16686. Stop it (for example a service started from the IDE) |
| Out of memory, containers killed | Give Docker Desktop more RAM, or use a smaller `OLLAMA_MODEL` |
| AI answers "model is not responding" | The model is still downloading: `docker compose logs ollama-pull` |
| Login fails after changing passwords in `.env` | The old password hashes are in the volume. Run `docker compose down -v` and start again |
| Swagger UI shows an empty service list | The gateway could not reach a service. Wait until all services are healthy |

## 8. Stop and clean up

```bash
docker compose down        # stop, keep the data
docker compose down -v     # stop and delete databases and the downloaded model
```
