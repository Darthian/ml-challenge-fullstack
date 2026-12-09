# API Reference

Base URL: `http://localhost:8080`. Send `Authorization: Bearer <accessToken>` for protected routes.

## Authentication

| Method | Path | Access | Request |
| --- | --- | --- | --- |
| POST | `/api/auth/token` | Public | `{ "username": "Seller1", "password": "Colombia123" }` |

## Buyer questions

| Method | Path | Access | Request |
| --- | --- | --- | --- |
| POST | `/api/orders/{orderId}/questions` | Public | `{ "body": "...", "productId": 1 }`; `productId` is optional. |

## Seller APIs

| Method | Path | Notes |
| --- | --- | --- |
| GET | `/api/seller/orders` | Optional query: `status`, `createdOn` (`YYYY-MM-DD`), `buyerId`. |
| POST | `/api/seller/orders` | Creates an order owned by the authenticated seller. |
| GET | `/api/bff/sellers/{sellerId}/questions` | Caller must own `sellerId`. |
| PATCH | `/api/questions/{questionId}/state` | Body: `{ "state": "OPEN|RESOLVED|BLOCKED" }`. |
| GET | `/api/bff/question-events` | Seller-only SSE stream. |
| GET | `/api/seller/metrics` | Complete seller metric response. |
| GET | `/api/seller/metrics/orders-per-status` | Status counts. |
| GET | `/api/seller/metrics/top-selling-products` | Product metric list. |
| GET | `/api/seller/metrics/average-response-time` | Average resolved-question response time. |
| GET | `/api/seller/metrics/revenue-trend` | Last-week revenue summary. |
| GET | `/api/seller/metrics/unresolved-questions` | Current unresolved backlog. |

## Operations APIs

| Method | Path | Notes |
| --- | --- | --- |
| GET | `/api/ops/sellers/health` | Ops Leadership only. |
| GET | `/api/ops/open-questions` | Ops Leadership only; `sort` is `timeWaiting`, `orderValue`, `category`, or `keywords`. |

## Manual testing

Use the repeatable examples in [manual-testing.md](manual-testing.md) to create orders and questions, then observe dashboard changes.