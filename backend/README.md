# Backend

Spring Boot 3 / Java 17 service using a hexagonal structure. The first completed module is the product-catalog persistence adapter: domain model and port, JPA persistence adapter, relational SQL schema, and development seed data.

## Run locally

From this directory, run `gradle bootRun`. The default `dev` profile starts an H2 in-memory database and loads the catalog seed data. The service listens on port 8080 and the H2 console is available at `/h2-console`.

## Test

Run `gradle test` from this directory.

## Authentication and orders

Request a bearer access token with `POST /api/auth/token` and a JSON body containing `username` and `password`. The development users are `Seller1`, `Seller2`, `Seller3` (Seller role), and `OpsLeadershipAdmin` (Ops Leadership role); each uses password `Colombia123`.

Use the returned token in the `Authorization: Bearer <token>` header for `GET /api/seller/orders`. Seller tokens can only read their own orders. Optional query parameters are `status` (`ACCEPTED`, `IN_PREPARATION`, `SHIPPED`, or `DELIVERED`), `createdOn` (`YYYY-MM-DD`), and `buyerId`.

## Questions, metrics, and Ops

Buyers can submit an unauthenticated question with `POST /api/orders/{orderId}/questions`. Send a JSON body with `body` and optional `productId`. The service stores it as `OPEN`, assigns `NORMAL`, `HIGH_PRIORITY`, or `CRITICAL` priority from an explainable keyword policy, and logs a notification through the replaceable notification port for the latter two priorities.

Seller tokens can use `GET /api/seller/metrics` for the complete summary or individual metric paths: `orders-per-status`, `top-selling-products`, `average-response-time`, `revenue-trend`, and `unresolved-questions` below `/api/seller/metrics/`.

Ops Leadership tokens can use `GET /api/ops/sellers/health` and `GET /api/ops/open-questions?sort=timeWaiting|orderValue|category|keywords`.

## Run with Docker

Build with `docker build -t challenge-backend .`, then run `docker run --rm -p 8080:8080 challenge-backend`.

## Run with Redis

From the repository root, run `docker compose up --build`. This starts Redis and the backend with Redis Pub/Sub enabled. Question state changes are committed first, then published to the `question-state-updates` channel and streamed by the BFF endpoint at `/api/bff/question-events`.
