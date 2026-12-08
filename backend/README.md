# Backend

Spring Boot 3 / Java 17 service using a hexagonal structure. The first completed module is the product-catalog persistence adapter: domain model and port, JPA persistence adapter, relational SQL schema, and development seed data.

## Run locally

From this directory, run `gradle bootRun`. The default `dev` profile starts an H2 in-memory database and loads the catalog seed data. The service listens on port 8080 and the H2 console is available at `/h2-console`.

## Test

Run `gradle test` from this directory.

## Authentication and orders

Request a bearer access token with `POST /api/auth/token` and a JSON body containing `username` and `password`. The development users are `seller.one`, `seller.two`, and `ops.lead`; each uses password `password`.

Use the returned token in the `Authorization: Bearer <token>` header for `GET /api/seller/orders`. Seller tokens can only read their own orders. Optional query parameters are `status` (`ACCEPTED`, `IN_PREPARATION`, `SHIPPED`, or `DELIVERED`), `createdOn` (`YYYY-MM-DD`), and `buyerId`.

## Run with Docker

Build with `docker build -t challenge-backend .`, then run `docker run --rm -p 8080:8080 challenge-backend`.

## Run with Redis

From the repository root, run `docker compose up --build`. This starts Redis and the backend with Redis Pub/Sub enabled. Question state changes are committed first, then published to the `question-state-updates` channel and streamed by the BFF endpoint at `/api/bff/question-events`.
