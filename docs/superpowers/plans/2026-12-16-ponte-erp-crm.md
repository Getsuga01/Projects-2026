# Ponte: ERP-CRM Integration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build an event-driven synchronization service between a simulated ERP and CRM with outbox pattern, idempotency, retry with backoff, and dead-letter queue.

**Architecture:** Two FastAPI services (ERP-sim, CRM-sim) + sync service. PostgreSQL for each, RabbitMQ for events. Outbox table in ERP for reliable publishing. Idempotency keys on all mutations. OpenTelemetry tracing across services.

**Tech Stack:** Python 3.11+, FastAPI, SQLAlchemy 2.0, asyncpg, aio-pika (RabbitMQ), Pydantic v2, pytest, httpx, Docker Compose.

**Spec:** docs/superpowers/specs/2026-12-12-portfolio-senior-design.md (section P3) + attached portfolio markdown

## Global Constraints

- Python 3.11 minimum; FastAPI 0.100+.
- Two independent databases: `erp_db`, `crm_db` (PostgreSQL each).
- RabbitMQ for event transport; JSON messages with `event_id`, `event_type`, `payload`, `timestamp`.
- Outbox pattern: ERP writes to `outbox` table in same transaction as order; relay publishes to RabbitMQ.
- Idempotency: all `POST`/`PUT` require `Idempotency-Key` header; duplicate returns same result.
- Retry: exponential backoff (1s, 2s, 4s, 8s, max 5 attempts); then dead-letter queue.
- Contracts based on public TOTVS Protheus/Datasul REST API docs.
- Sync service stateless; can run multiple replicas.
- Dashboard: failed events, retry count, reprocess button.
- OpenTelemetry: trace ID propagates ERP → Sync → CRM.
- No real TOTVS credentials; simulated endpoints only.
- Docker Compose: erp-sim, crm-sim, sync, postgres-erp, postgres-crm, rabbitmq, jaeger.

## Review Focus

1. **Outbox reliability** — ERP crash after order commit but before publish must not lose events.
2. **Idempotency** — duplicate order with same key creates exactly one order in CRM.
3. **Retry with backoff** — CRM failure triggers 5 retries with increasing delay; then DLQ.
3. **Trace propagation** — single trace ID visible in Jaeger across ERP → Sync → CRM.
4. **Dead-letter handling** — DLQ events inspectable, manually replayable via dashboard.

---

### Task 1: Scaffold Monorepo, Docker Compose, CI

**Files:**
- Create: `ponte/pyproject.toml`
- Create: `ponte/docker-compose.yml`
- Create: `ponte/.github/workflows/ci.yml`
- Create: `ponte/.env.example`
- Create: `ponte/README.md`
- Create: `ponte/services/erp_sim/__init__.py`
- Create: `ponte/services/crm_sim/__init__.py`
- Create: `ponte/services/sync/__init__.py`
- Create: `ponte/shared/__init__.py`
- Create: `ponte/shared/events.py`
- Create: `ponte/shared/config.py`
- Create: `ponte/tests/test_health.py`

**Interfaces:**
- Consumes: nothing.
- Produces: `docker compose up` starts 7 services; each has `/health`.

- [ ] **Step 1: Write failing test** — each service `/health` returns 200.
- [ ] **Step 2: Create `pyproject.toml`** with workspace: `erp-sim`, `crm-sim`, `sync`, `shared`. Deps: fastapi, uvicorn, sqlalchemy, asyncpg, aio-pika, pydantic, pydantic-settings, httpx, pytest, pytest-asyncio, ruff, mypy.
- [ ] **Step 3: Create `shared/events.py`** — Pydantic models: `EventBase`, `OrderCreated`, `OrderUpdated`, `CustomerCreated`, `CustomerUpdated`, `SyncResult`.
- [ ] **Step 4: Create `shared/config.py`** — BaseSettings for each service (DB URLs, RabbitMQ, service names).
- [ ] **Step 4: Create `docker-compose.yml`** — services: erp-sim (8001), crm-sim (8002), sync (8003), postgres-erp (5432), postgres-crm (5433), rabbitmq (5672), jaeger (16686).
- [ ] **Step 5: Scaffold each service** — FastAPI app, lifespan (DB pool, RabbitMQ connection), health endpoint.
- [ ] **Step 6: Create CI workflow** — ruff, mypy, pytest per service.
- [ ] **Step 7: Verify all `/health` endpoints return 200**.
- [ ] **Step 8: Commit** `feat: scaffold Ponte monorepo with 3 services`

---

### Task 2: ERP Simulator with Outbox

**Files:**
- Create: `ponte/services/erp_sim/main.py`
- Create: `ponte/services/erp_sim/models.py`
- Create: `ponte/services/erp_sim/outbox.py`
- Create: `ponte/services/erp_sim/routes.py`
- Create: `ponte/services/erp_sim/outbox_relay.py`
- Create: `ponte/tests/test_erp_sim.py`
- Create: `ponte/tests/test_outbox.py`

**Interfaces:**
- Consumes: `shared.events.OrderCreated`, `shared.events.CustomerCreated`.
- Produces: `POST /orders`, `POST /customers` with `Idempotency-Key`; writes to `outbox` table; relay publishes to RabbitMQ `erp.events`.

- [ ] **Step 1: Write failing tests** — create order persists + outbox row; duplicate idempotency key returns same order; relay publishes to RabbitMQ.
- [ ] **Step 2: Implement `Order`, `Customer` models** — SQLAlchemy async; `id`, `external_id`, `data_json`, `created_at`.
- [ ] **Step 3: Implement `OutboxEvent` model** — `id`, `event_type`, `payload_json`, `created_at`, `published_at`.
- [ ] **Step 4: Implement routes** — `POST /orders` validates, saves order + outbox in same transaction.
- [ ] **Step 5: Implement `OutboxRelay`** — background task polls unpublished events, publishes to RabbitMQ, marks `published_at`.
- [ ] **Step 6: Run tests** — order created → outbox row → RabbitMQ message.
- [ ] **Step 7: Commit** `feat: ERP simulator with transactional outbox`

---

### Task 3: CRM Simulator with Idempotent Consumers

**Files:**
- Create: `ponte/services/crm_sim/main.py`
- Create: `ponte/services/crm_sim/models.py`
- Create: `ponte/services/crm_sim/consumers.py`
- Create: `ponte/services/crm_sim/routes.py`
- Create: `ponte/tests/test_crm_sim.py`
- Create: `ponte/tests/test_consumers.py`

**Interfaces:**
- Consumes: RabbitMQ `erp.events` (OrderCreated, CustomerCreated).
- Produces: `GET /customers/{id}`, `GET /orders/{id}`; idempotent upsert on consume.

- [ ] **Step 1: Write failing tests** — consume `OrderCreated` creates CRM order; duplicate event (same `event_id`) is idempotent; poison pill goes to DLQ.
- [ ] **Step 2: Implement `CRMCustomer`, `CRMOrder` models** — `external_id` unique (from ERP).
- [ ] **Step 3: Implement consumers** — `aio-pika` consumer with manual ack; idempotency by `event_id`; DLQ for exceptions after max retries.
- [ ] **Step 4: Implement retry logic** — nack with requeue=False, publish to `erp.events.retry` with delay header; max 5 attempts.
- [ ] **Step 5: Run tests** — event consumed → CRM record created; duplicate ignored; failed → DLQ after 5 retries.
- [ ] **Step 6: Commit** `feat: CRM simulator with idempotent consumers and DLQ`

---

### Task 4: Sync Service & Dashboard

**Files:**
- Create: `ponte/services/sync/main.py`
- Create: `ponte/services/sync/dashboard.py`
- Create: `ponte/services/sync/reprocess.py`
- Create: `ponte/tests/test_sync.py`
- Create: `ponte/tests/test_dashboard.py`

**Interfaces:**
- Consumes: RabbitMQ `erp.events`, `crm.events` (bidirectional).
- Produces: Syncs both directions; dashboard at `/dashboard` (HTML/HTMX); `POST /reprocess/{event_id}`.

- [ ] **Step 1: Write failing tests** — sync propagates CRM updates back to ERP; dashboard shows failed events with retry count; reprocess works.
- [ ] **Step 2: Implement bidirectional sync** — consumes from both `erp.events` and `crm.events`; transforms payload.
- [ ] **Step 3: Implement dashboard** — FastAPI + Jinja2/HTMX table: event_id, type, status, retries, last_error, reprocess button.
- [ ] **Step 4: Implement reprocess endpoint** — republishes event to original queue.
- [ ] **Step 5: Run tests** — bidirectional sync works; dashboard renders; reprocess fixes failed event.
- [ ] **Step 6: Commit** `feat: sync service with dashboard and reprocess`

---

### Task 5: Observability, Contract Tests, E2E Test

**Files:**
- Create: `ponte/services/erp_sim/observability.py` (and crm_sim, sync)
- Create: `ponte/tests/test_contract.py`
- Create: `ponte/tests/test_e2e.py`
- Modify: `ponte/docker-compose.yml` (add prometheus, grafana)
- Create: `ponte/README.md` (complete)
- Create: `ponte/CHANGELOG.md`

**Interfaces:**
- Consumes: OpenTelemetry, Prometheus.
- Produces: Distributed traces in Jaeger; `/metrics` on each service; contract tests.

- [ ] **Step 1: Add OpenTelemetry** — instrument FastAPI, SQLAlchemy, aio-pika; trace context propagates via RabbitMQ headers.
- [ ] **Step 2: Add Prometheus metrics** — `events_published_total`, `events_consumed_total`, `consumer_retries_total`, `dlq_size`.
- [ ] **Step 3: Contract tests** — `OrderCreated` schema validated on publish/consume; `sync` compatible with TOTVS-like payloads.
- [ ] **Step 4: E2E test** — create order in ERP → appears in CRM → update in CRM → appears in ERP; kill CRM mid-sync → no data loss.
- [ ] **Step 5: Complete README** — architecture, run, contracts, dashboard, failure scenarios.
- [ ] **Step 6: Run full test suite** — `pytest -q` all pass.
- [ ] **Step 7: Commit** `feat: observability, contract tests, E2E validation`

---

## Checkpoint: After Task 2 (ERP + Outbox)

- [ ] Order created → outbox row in same transaction
- [ ] Relay publishes to RabbitMQ
- [ ] Duplicate idempotency key returns same order

## Checkpoint: After Task 3 (CRM + Consumers)

- [ ] Event consumed → CRM record
- [ ] Duplicate event_id ignored
- [ ] Failed event → retry → DLQ after 5 attempts

## Checkpoint: After Task 5 (Full System)

- [ ] E2E: ERP order → CRM → CRM update → ERP
- [ ] Trace ID visible in Jaeger across all 3 services
- [ ] Dashboard shows failed events, reprocess works
- [ ] Contract tests pass