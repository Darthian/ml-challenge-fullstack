# Marketplace Backend

Spring Boot 3.2 / Java 17 service for the seller and operations dashboards. It uses H2 development seed data, JWT bearer authentication, Redis Pub/Sub for question updates, and a hexagonal-style product persistence adapter.

## Prerequisites

- Java 17
- Gradle 8+ available on `PATH`
- Redis 7+ for local real-time question updates, or Docker with Docker Compose

## Run locally without Docker

1. Start Redis in a separate terminal:

	```bash
	redis-server --port 6379
	```

	On Debian/Ubuntu, install it first with `sudo apt-get install redis-server`. Verify it with `redis-cli ping`; it should return `PONG`.

2. In this directory, start the API with Redis subscription enabled:

	```bash
	REDIS_HOST=localhost REDIS_PORT=6379 REDIS_SUBSCRIPTION_ENABLED=true gradle bootRun
	```

3. The API is available at `http://localhost:8080`. The H2 console is at `http://localhost:8080/h2-console` using JDBC URL `jdbc:h2:mem:challengedb`, user `sa`, and an empty password.

For backend work that does not require Redis subscriptions, run `gradle bootRun`. Redis subscription is disabled by default in that mode.

## Run with Docker

From the repository root, start the backend and Redis together:

```bash
docker compose up --build
```

The service listens on port 8080; Redis listens on port 6379. Stop the stack with `docker compose down`. Add `-v` to also remove the persistent Redis volume:

```bash
docker compose down -v
```

To build only the backend image from this directory:

```bash
docker build -t challenge-backend .
docker run --rm -p 8080:8080 challenge-backend
```

The standalone image does not start Redis. Prefer Docker Compose for real-time question events.

## Test and package

```bash
gradle test
gradle bootJar
```

The generated executable JAR is written below `build/libs/`.

## Development accounts

The `dev` profile loads H2 seed data on every service start.

| Username | Password | Role |
| --- | --- | --- |
| Seller1 | Colombia123 | `SELLER` |
| Seller2 | Colombia123 | `SELLER` |
| Seller3 | Colombia123 | `SELLER` |
| OpsLeadershipAdmin | Colombia123 | `OPS_LEADERSHIP` |

## Authentication

Request a JWT bearer token:

```bash
curl -X POST http://localhost:8080/api/auth/token \
  -H 'Content-Type: application/json' \
  -d '{"username":"Seller1","password":"Colombia123"}'
```

For protected endpoints, pass the returned `accessToken` as `Authorization: Bearer <token>`. JWT expiration defaults to 3600 seconds and can be changed with `JWT_EXPIRATION_SECONDS`. Set `JWT_SECRET` outside development.

## API overview

| Audience | Endpoint | Description |
| --- | --- | --- |
| Public buyer | `POST /api/orders/{orderId}/questions` | Create an order question. |
| Seller | `GET /api/seller/orders` | Read owned orders; optional `status`, `createdOn`, `buyerId`. |
| Seller | `GET /api/bff/sellers/{sellerId}/questions` | Read owned questions. |
| Seller | `PATCH /api/questions/{questionId}/state` | Set `OPEN`, `RESOLVED`, or `BLOCKED`. |
| Seller | `GET /api/seller/metrics/*` | Read order status, products, response-time, revenue, and backlog metrics. |
| Ops | `GET /api/ops/sellers/health` | Read each seller health score. |
| Ops | `GET /api/ops/open-questions?sort=...` | Read all open questions. |
| Seller | `GET /api/bff/question-events` | Authenticated SSE question-update stream. |

Question updates persist within the transaction and publish after commit to Redis channel `question-state-updates`. More implementation details are in [../docs/architecture.md](../docs/architecture.md) and [../docs/api-reference.md](../docs/api-reference.md).

For five ready-to-run curl examples for buyer questions, seller order listing, and seller order creation, see [../docs/manual-testing.md](../docs/manual-testing.md).
