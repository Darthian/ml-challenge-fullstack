# Architecture

## Backend structure

The product catalog follows a hexagonal-style split: domain models and ports are separated from application services and JPA persistence adapters. Other marketplace workflows are implemented through Spring application services, JPA entities/repositories, web adapters, and security adapters.

## Runtime flow

1. Next.js authenticates through `POST /api/auth/token`.
2. The backend validates seeded H2 credentials and issues a signed JWT with user ID, username, and role claims.
3. The frontend stores the token locally and includes it in protected API requests.
4. Spring Security installs `CurrentUser` from the bearer token.
5. Services enforce role and seller-ownership rules before querying or mutating data.

## Question update flow

1. A seller calls `PATCH /api/questions/{questionId}/state`.
2. `QuestionService` validates seller ownership and persists the state change transactionally.
3. An after-commit event publishes the update to Redis channel `question-state-updates`.
4. The Redis subscriber forwards the update into the in-process SSE stream exposed by `/api/bff/question-events`.

This sequence avoids publishing a notification for a transaction that later rolls back.

## Data and development profile

The `dev` profile uses H2 in-memory database `challengedb`. `schema.sql` creates tables and `data.sql` supplies development users, products, orders, and questions. Data is reset whenever the development service restarts.

## Deployment shape

Docker Compose starts Redis and the backend. The frontend can run separately on port 3000. Configure the backend `FRONTEND_ORIGIN` when the browser origin differs from `http://localhost:3000`.