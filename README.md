# Marketplace Seller Command Center

Full-stack marketplace operations application with a Spring Boot API, Redis-enabled question-update flow, and Next.js TypeScript dashboards.

## Quick start

1. Start backend and Redis from the repository root:

   ```bash
   docker compose up --build
   ```

2. In another terminal, start the frontend:

   ```bash
   cd frontend
   npm install
   npm start
   ```

3. Open `http://localhost:3000` and sign in as `Seller1` or `OpsLeadershipAdmin` with password `Colombia123`.

Read [backend/README.md](backend/README.md) for backend-only and non-Docker setup. Read [frontend/README.md](frontend/README.md) for frontend commands.

## AI onboarding knowledge base

The [docs/](docs/) directory is intentionally split into small, retrieval-friendly Markdown documents:

- [docs/overview.md](docs/overview.md): purpose, capabilities, and directory map.
- [docs/architecture.md](docs/architecture.md): components, data flow, persistence, and real-time flow.
- [docs/security.md](docs/security.md): JWT authentication, RBAC, ownership checks, and public routes.
- [docs/api-reference.md](docs/api-reference.md): REST endpoint reference and authorization.
- [docs/frontend.md](docs/frontend.md): frontend routes, dashboards, and API integration.
- [docs/development.md](docs/development.md): local workflows, configuration, testing, and troubleshooting.
- [docs/manual-testing.md](docs/manual-testing.md): curl scenarios for orders and buyer questions.

When onboarding an AI assistant, retrieve the relevant document first and use source code as the authority for behavior not yet documented.