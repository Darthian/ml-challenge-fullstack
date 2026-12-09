# Security Model

## Authentication

`POST /api/auth/token` accepts username/password credentials and returns a signed JWT access token. The backend uses stateless bearer-token authentication; it does not create server HTTP sessions.

## Roles

- `SELLER`: can access only its own orders, questions, question state changes, and seller analytics.
- `OPS_LEADERSHIP`: can access cross-seller health and open-question operations views.

## Authorization layers

- **RBAC**: application services check the current role before completing seller or Ops workflows.
- **ABAC / ownership**: seller endpoints use the JWT user ID and verify that the requested order/question belongs to that seller. Caller-provided seller IDs never grant access.
- **Frontend routing**: browser role checks redirect users to an appropriate dashboard. This does not replace backend authorization.

## Public access

`POST /api/orders/{orderId}/questions` is intentionally unauthenticated so buyers can create order questions. Login and all other `/api/**` routes require a bearer token unless explicitly permitted by Spring Security.

## Configuration guidance

Set a high-entropy `JWT_SECRET` outside local development. Do not commit production secrets. JWT lifetime defaults to 3600 seconds through `JWT_EXPIRATION_SECONDS`.