# Frontend Guide

## Routes

- `/`: login screen. Authenticates against the backend and routes by JWT role.
- `/seller`: seller-only questions and sales analytics dashboard.
- `/ops`: Ops Leadership-only seller-health and open-question dashboard.

## Data access

`app/lib/auth.ts` derives the backend URL from the browser host and attaches the bearer token through `apiFetch()`. This means the backend must be reachable at the matching host on port 8080.

## Seller dashboard

The Seller dashboard fetches seller-owned questions plus these seller metric endpoints: order status, product metrics, average response time, revenue trend, and unresolved question backlog. Charts use Recharts.

## Ops dashboard

The Ops dashboard calls the health and open-question endpoints and visualizes health distribution, seller workload, and open-question order values. Queue sorting is sent to the backend.

## Extension notes

Native browser `EventSource` cannot add an `Authorization` header. If restoring a browser-side SSE subscription, use a secure authenticated transport such as an HTTP-only cookie/session strategy or a token-validating backend-for-frontend proxy route; do not expose long-lived bearer tokens in URLs.