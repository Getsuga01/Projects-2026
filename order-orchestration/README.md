# Order Orchestration

Order-to-payment backend (modular monolith) that proves distributed-consistency
decisions: Saga orchestration, Outbox pattern, idempotency, circuit breaking,
and distributed tracing.

## Status

Task 1 complete: project scaffold only. No business endpoints yet — see Roadmap.

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.4+ |
| API | Spring MVC + SpringDoc OpenAPI |
| Data | Spring Data JPA + PostgreSQL (single source of truth) |
| Events | Spring Cloud Stream + Apache Kafka (KRaft) — events only, not state |
| Resilience | Resilience4j (circuit breaker, rate limiter) |
| Tracing / metrics | Micrometer Tracing + OpenTelemetry → Zipkin |
| Testing | JUnit 5, Testcontainers, ArchUnit |
| Build / CI | Maven, Docker Compose, GitHub Actions |

## Project layout (Task 1)

```
order-orchestration/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── .gitignore
├── .github/workflows/ci.yml
├── README.md
└── src/main/java/com/portfolio/order/OrderApplication.java
```

`src/main/resources/application.yml` holds externalized configuration.

## Run locally

### With Docker Compose (recommended — one command)

```bash
cd order-orchestration
cp .env.example .env   # adjust passwords for local development
docker compose up
```

This starts, with a single command:

| Service | Port |
|---|---|
| app (Spring Boot) | 8080 |
| PostgreSQL 15 | 5432 |
| Kafka (KRaft) | 9092 |
| Zipkin | 9411 |

The app service waits for PostgreSQL and Kafka (`depends_on` with `condition: service_healthy`).

Endpoints:

- `GET http://localhost:8080/actuator/health` — health; should return `{"status":"UP"}`
- `http://localhost:8080/swagger-ui.html` — OpenAPI UI (SpringDoc)
- `http://localhost:8080/v3/api-docs` — OpenAPI JSON
- `http://localhost:9411` — Zipkin UI (distributed traces)

### With Maven (Java 21 required)

```bash
cd order-orchestration
mvn -B compile          # compile
mvn -B spotless:check   # lint (google-java-format via spotless)
mvn -B verify           # build + unit and integration tests (Testcontainers)
```

Java 21+ and Maven are required locally. Neither is installed in this environment — see **Blockers** below.

## Configuration

Configuration lives in `src/main/resources/application.yml` and is overridable via
environment variables (Spring Boot relaxed binding). `.env.example` documents the
variables consumed by Docker Compose. No secrets are stored in git; `.env` is
gitignored and must be created locally from `.env.example`.

## CI

`.github/workflows/ci.yml` runs on push/PR to `main`:

1. Lint: `mvn -B spotless:check`
2. Build + tests: `mvn -B verify -Pci` (unit tests, integration tests with
   Testcontainers, OWASP dependency scan)
3. Docker image build: `docker build ...`
4. Compose bring-up: `docker compose up -d`, then poll `GET /actuator/health`
   until UP
5. Teardown: `docker compose down` (`if: always()`)

## Observability

OpenTelemetry auto-instrumentation exports traces to Zipkin
(`otel.exporter.zipkin.endpoint`). Service name: `order-orchestration`. W3C trace
context propagation is enabled so traces flow across order → payment → inventory
in later tasks.

## Security notes

- No secrets in git (`.env.example` only; `.env` is gitignored).
- Use strong passwords; bind PostgreSQL/Kafka to an internal Docker network in production.

## Limitations (Task 1 scaffold)

- No domain endpoints yet (`POST /orders`, etc. arrive in Task 2).
- No Kafka bindings/consumers yet (outbox + events arrive in Tasks 2–4).
- Local Maven build could not be executed here (Java/Maven not installed — see Blockers).

## Roadmap

- Task 2: Order domain, idempotent create-order API, Outbox
- Task 3: Payment context with Saga compensation and circuit breaker
- Task 4: Inventory context and event consumers
- Task 5: Notifications, observability, ADR-001
- Task 6: ArchUnit rules, contract tests, README completion
