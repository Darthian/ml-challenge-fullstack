# Marketplace Frontend

Next.js 14 / React 18 / TypeScript dashboards for Seller and Ops Leadership users. The app renders charts with Recharts and sends JWT bearer tokens to the backend APIs.

## Prerequisites

- Node.js 18.17+ (Node 20 LTS recommended)
- npm
- A running backend at port 8080

Start the backend and Redis first using the instructions in [../backend/README.md](../backend/README.md). For local real-time support, start Redis before the backend.

## Install and run

From this directory:

```bash
npm install
npm start
```

The development server listens on `0.0.0.0:3000`. Open `http://localhost:3000` and sign in with one of the seeded accounts.

The app derives the API host from the current browser host by replacing port `3000` with `8080`. Therefore, run the backend on port 8080 when using the local frontend.

## Production build

```bash
npm run build
npm start
```

`npm start` currently launches the Next development server, including after a production build. Use `npm run build` as the compile/type validation command.

## Tests

```bash
npm test
```

This project-level script delegates to the backend Gradle test suite. No separate browser test runner is configured.

## Roles and access

The sign-in page stores the access token and decoded role in browser local storage.

- `SELLER` users are routed to `/seller`, which shows seller-owned question management and sales metrics.
- `OPS_LEADERSHIP` users are routed to `/ops`, which shows seller health and the cross-store open-question queue.

The client redirects an incorrect role to the sign-in page. It is only a usability guard: the backend independently verifies the bearer token, role, and seller ownership for every protected API call.

Development users and passwords are listed in [../backend/README.md](../backend/README.md).

## Dashboard data

Seller charts use the secured `/api/seller/metrics/` endpoints for order status, product metrics, average response time, weekly revenue, and unresolved backlog. Ops charts use `/api/ops/sellers/health` and `/api/ops/open-questions`.

See [../docs/frontend.md](../docs/frontend.md) for route, data-flow, and extension guidance.