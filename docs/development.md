# Development Guide

## Common commands

| Goal | Command | Directory |
| --- | --- | --- |
| Start Redis locally | `redis-server --port 6379` | any |
| Start backend | `REDIS_SUBSCRIPTION_ENABLED=true gradle bootRun` | `backend/` |
| Test backend | `gradle test` | `backend/` |
| Start full Docker stack | `docker compose up --build` | repository root |
| Install frontend packages | `npm install` | `frontend/` |
| Start frontend | `npm start` | `frontend/` |
| Build frontend | `npm run build` | `frontend/` |

## Environment variables

| Variable | Default | Purpose |
| --- | --- | --- |
| `REDIS_HOST` | `localhost` | Redis host. |
| `REDIS_PORT` | `6379` | Redis port. |
| `REDIS_SUBSCRIPTION_ENABLED` | `false` | Enables Redis subscriber locally. |
| `JWT_SECRET` | development-only value | JWT signing key. |
| `JWT_EXPIRATION_SECONDS` | `3600` | JWT lifetime. |
| `FRONTEND_ORIGIN` | `http://localhost:3000` | Allowed origin for question-controller CORS. |

## Troubleshooting

- **Port already in use**: stop the process on port 8080, 6379, or 3000, or select a different port and update the matching service configuration.
- **Redis connection errors**: start Redis first, confirm `redis-cli ping` returns `PONG`, and check `REDIS_HOST`/`REDIS_PORT`.
- **401 or 403 response**: sign in again, ensure the bearer header is sent, and use an account with the correct role.
- **No development records**: restart the backend with the `dev` profile; H2 is in-memory and resets at restart.
- **Frontend cannot reach the API**: confirm frontend uses port 3000 and backend uses port 8080 on the same host as described in `app/lib/auth.ts`.