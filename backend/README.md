# Backend

Spring Boot 4.1.1, Java 21, PostgreSQL 16, Maven wrapper.

## Requirements

- JDK 21
- Docker (PostgreSQL via `compose.yml`, integration tests via Testcontainers)

## Run locally

```bash
cd backend
SPRING_PROFILES_ACTIVE=local ./mvnw spring-boot:run
```

- Profile `local` (`application-local.yaml`): dev JWT secret, cookie allowed over plain HTTP.
  Not for production.
- Without the profile, `JWT_SECRET` must be set, otherwise startup fails.
- PostgreSQL starts through `spring-boot-docker-compose`, or manually with `docker compose up -d`.

## Configuration

Defaults are in [`src/main/resources/application.yaml`](src/main/resources/application.yaml).

| Env var | Purpose | Default |
|---|---|---|
| `JWT_SECRET` | Signing key, min. 32 characters | none (required) |
| `JWT_EXPIRATION_MS` | Token lifetime | `86400000` (24 h) |
| `JWT_COOKIE_SECURE` | `Secure` flag on JWT cookie | `true` |
| `FRONTEND_URL` | CORS allowed origin | `http://localhost:3000` |

## Tests

```bash
./mvnw test                  # unit + integration, needs Docker
./mvnw checkstyle:check      # expected: 0 violations
```

- Integration tests start PostgreSQL via Testcontainers and set their own JWT secret.
- CI runs `./mvnw clean test` (`.github/workflows/backend-ci.yml`).

## API

- Public: `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `/v3/api-docs/**`
- Authenticated: `POST /api/v1/auth/logout`, `GET /api/v1/users/me`, `GET /api/v1/users/{id}`

## Further docs

- [ARCHITECTURE.md](ARCHITECTURE.md): layers, dependency rules, request flow
- [docs/adr/](docs/adr/): architecture decisions
