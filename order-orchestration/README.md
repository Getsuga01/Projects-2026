# Order Orchestration

Order-to-payment backend (modular monolith) that proves distributed-consistency
decisions: Saga orchestration, Outbox pattern, idempotency, circuit breaking,
and distributed tracing.

## Status

Tasks 1–5 complete:
- Task 1: Project scaffold, Docker Compose, CI
- Task 2: Order domain, idempotent create-order API, Outbox
- Task 3: Payment context with Saga compensation and circuit breaker
- Task 4: Inventory context and idempotent event consumers
- Task 5: Notifications context, OpenTelemetry distributed tracing, ADR-001

Task 6 (ArchUnit, contract tests, README completion) pending.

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

## Project layout (Tasks 1–5)

```
order-orchestration/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── .gitignore
├── .github/workflows/ci.yml
├── README.md
├── docs/
│   └── adr/
│       └── ADR-001-saga-vs-distributed-transaction.md
├── src/main/java/com/portfolio/
│   ├── order/
│   │   ├── OrderApplication.java
│   │   ├── api/ (OrderController, OrderRequest, OrderResponse)
│   │   ├── domain/ (Order, OrderRepository, OutboxEvent, OutboxEventRepository)
│   │   └── outbox/ (OutboxRelay)
│   ├── payment/
│   │   ├── api/ (PaymentController, PaymentRequest, PaymentResponse)
│   │   ├── domain/ (Payment, PaymentRepository)
│   │   └── service/ (PaymentService, OrderSaga, PaymentGateway, SimulatedPaymentGateway, events)
│   ├── inventory/
│   │   ├── domain/ (Inventory, InventoryRepository)
│   │   ├── service/ (InventoryService)
│   │   └── consumer/ (OrderEventConsumer, OrderCreated, OrderCancelled)
│   ├── notification/
│   │   ├── domain/ (Notification, NotificationRepository)
│   │   ├── service/ (NotificationService)
│   │   └── consumer/ (NotificationEventConsumer, PaymentCompleted, PaymentFailed, OrderCancelled)
│   └── observability/
│       └── TraceConfig.java
└── src/test/java/com/portfolio/
    ├── order/ (OrderControllerTest, OrderRepositoryTest)
    ├── payment/ (PaymentServiceTest, OrderSagaTest)
    ├── inventory/ (OrderEventConsumerTest)
    └── observability/ (DistributedTracingTest)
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

### Run tests

```bash
# All tests
mvn -B test

# Specific test classes (run after Tasks 2–5)
mvn -B test -Dtest=OrderControllerTest
mvn -B test -Dtest=PaymentServiceTest
mvn -B test -Dtest=OrderSagaTest
mvn -B test -Dtest=OrderEventConsumerTest
mvn -B test -Dtest=DistributedTracingTest
```

## API Quick Reference

### Create Order (idempotent)
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -H "idempotency-key: unique-key-123" \
  -d '{"total": "99.99"}'
```
Response: `201 Created` with order ID. Repeating with same `idempotency-key` returns same order.

### Health & Metrics
```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/metrics
curl http://localhost:8080/actuator/prometheus
```

## Observability

### Distributed Tracing (OpenTelemetry → Zipkin)

OpenTelemetry auto-instrumentation exports traces to Zipkin
(`otel.exporter.zipkin.endpoint`). Service name: `order-orchestration`. W3C trace
context propagation is enabled so traces flow across order → payment → inventory → notifications.

**Trace flow for `POST /orders`:**
```
order-service (createOrder)
  └── outbox relay → Kafka
       ├── payment-saga (onOrderCreated) → payment gateway
       │    └── Kafka: payments.completed / payments.failed
       ├── inventory-service (onOrderCreated) → reserve stock
       └── notification-service (onPaymentCompleted/Failed, onOrderCancelled) → email/SMS
```

**View traces:**
1. Open Zipkin UI: `http://localhost:9411`
2. Search by service name: `order-orchestration`
3. Click a trace to see spans: `order.create`, `payment.charge`, `inventory.reserve`, `notification.send`
4. Trace ID propagates via `traceparent` Kafka headers and event payload fields (`traceId`, `spanId`)

### Logging with Trace Context

All log lines include `traceId` and `spanId` when available (MDC). Example:
```
2026-12-12 10:15:30.123 INFO  [order-orchestration,traceId=abc123,spanId=def456] Reserved inventory for order 550e8400-e29b-41d4-a716-446655440000: sku=SKU-001, qty=2
```

### Metrics

Key metrics exposed at `/actuator/prometheus`:
- `payment.charge.success` / `payment.charge.failure` (counter)
- `resilience4j.circuitbreaker.calls` (success/failure/ignored)
- `kafka.consumer.records.consumed` / `kafka.producer.records.sent`
- `http.server.requests` (latency, status)
- `process.*` (JVM, GC, memory)

## Configuration

Configuration lives in `src/main/resources/application.yml` and is overridable via
environment variables (Spring Boot relaxed binding). `.env.example` documents the
variables consumed by Docker Compose. No secrets are stored in git; `.env` is
gitignored and must be created locally from `.env.example`.

Key environment variables:

| Variable | Default | Description |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/orders` | PostgreSQL JDBC URL |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka brokers |
| `OTEL_EXPORTER_ZIPKIN_ENDPOINT` | `http://localhost:9411/api/v2/spans` | Zipkin collector endpoint |
| `OTEL_SERVICE_NAME` | `order-orchestration` | Service name for traces |
| `OTEL_TRACES_SAMPLER` | `always_on` | Sampler (use `parentbased_always_on` in prod) |

## CI

`.github/workflows/ci.yml` runs on push/PR to `main`:

1. Lint: `mvn -B spotless:check`
2. Build + tests: `mvn -B verify -Pci` (unit tests, integration tests with
   Testcontainers, OWASP dependency scan)
3. Docker image build: `docker build ...`
4. Compose bring-up: `docker compose up -d`, then poll `GET /actuator/health`
   until UP
5. Teardown: `docker compose down` (`if: always()`)

## Architecture Decisions

See [docs/adr/ADR-001-saga-vs-distributed-transaction.md](docs/adr/ADR-001-saga-vs-distributed-transaction.md) for the Saga vs 2PC decision record.

Key decisions:
- **Choreographed Saga with transactional outbox** over 2PC (ADR-001)
- **PostgreSQL as single source of truth**; Kafka only for event transport
- **Idempotency keys** on all mutating endpoints and event consumers
- **Circuit breaker** on external payment gateway calls (Resilience4j)
- **W3C trace context** propagation via Kafka headers and event payloads

## Security notes

- No secrets in git (`.env.example` only; `.env` is gitignored).
- Use strong passwords; bind PostgreSQL/Kafka to an internal Docker network in production.
- Actuator endpoints exposed: `health`, `info`, `metrics` (add auth in production).

## Limitations (Current State)

- Local Maven build could not be executed here (Java/Maven not installed — see Blockers).
- Notification service simulates email/SMS via logs; no real provider integration.
- Idempotency cache is in-memory (ConcurrentHashMap); use Redis for production horizontal scaling.
- No authentication/authorization on API endpoints.
- No rate limiting on public endpoints (Resilience4j config exists but not applied to controllers).

## Blockers

- **Java 21 not installed** in this environment — cannot run `mvn` or `docker compose up` locally.
- **Maven not in PATH** — use `./mvnw` wrapper if Java were available.
- **Docker not available** — cannot run `docker compose up` in this sandbox.

To run this project, provision a machine with:
- Java 21 (Temurin/OpenJDK)
- Maven 3.9+ (or use `./mvnw`)
- Docker + Docker Compose v2

## Roadmap

- Task 6: ArchUnit rules, contract tests, README completion
- Add authentication (JWT/OAuth2) and authorization
- Add rate limiting on public endpoints
- Integrate real email/SMS providers (SendGrid, Twilio)
- Add Redis for distributed idempotency cache
- Add Prometheus + Grafana dashboards
- Contract testing with Pact/Spring Cloud Contract