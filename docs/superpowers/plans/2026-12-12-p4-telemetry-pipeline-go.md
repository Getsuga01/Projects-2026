# Telemetry Pipeline and Anomaly Detection (Go) — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a real-time telemetry ingestion and anomaly-detection pipeline in Go that proves cloud-native/platform engineering: high-throughput ingestion, backpressure with durable buffering, windowed aggregation, simple statistical anomaly detection (z-score/EWMA), alerting, load testing, and OpenTelemetry instrumentation.

**Architecture:** HTTP/gRPC ingestion API → Redis Streams (or in-memory channel with disk spill) as durable buffer → worker pool consumers → windowed aggregator (time-based tumbling windows) → anomaly detector → alert sink (log/email simulation) + Prometheus metrics endpoint. Single binary, horizontally stateless behind Redis.

**Tech Stack:** Go 1.23+, standard library net/http, `google.golang.org/grpc` (optional), `redis/go-redis` or `github.com/redis/go-redis-v9`, `pgx` for PostgreSQL, `prometheus/client_golang`, `opentelemetry-go`, `k6` for load tests, Docker Compose, GitHub Actions, testify.

**Spec:** docs/superpowers/specs/2026-12-12-portfolio-senior-design.md (section P4)

## Global Constraints
- Go 1.23+; idiomatic Go (context, errors as values, interfaces).
- No frontend; API-first with `/metrics` (Prometheus) and `/health`.
- Docker Compose brings up api, redis, postgres, prometheus.
- No secrets in git; `.env.example` only.
- One ADR per significant decision; ADR-004 covers at-least-once vs exactly-once delivery.
- CI: `go vet`, `gofmt -l`, `golangci-lint`, `go test ./...`, `k6` load test, `trivy`/`govulncheck`, image build.
- k6 test must run in CI and assert throughput + error rate SLO.

## Review Focus
1. Ingestion under burst load must not lose events (at-least-once) and must apply backpressure (429/queue-full) when buffer nears capacity.
2. Windowed aggregation must produce correct counts/sums for fixed tumbling windows even with late-arriving events within grace period.
3. Anomaly detector must fire on z-score > threshold and not fire on normal variance.
4. Consumer crash mid-batch must not lose unacknowledged messages (Redis Streams XAck pattern).
5. Every span must carry `service.name=telemetry-pipeline` and trace context propagated from ingestion to alert.

---

### Task 1: Scaffold Go project, Docker Compose, and CI

**Files:**
- Create: `telemetry-pipeline/go.mod`
- Create: `telemetry-pipeline/cmd/server/main.go`
- Create: `telemetry-pipeline/internal/config/config.go`
- Create: `telemetry-pipeline/docker-compose.yml`
- Create: `telemetry-pipeline/.github/workflows/ci.yml`
- Create: `telemetry-pipeline/.env.example`
- Create: `telemetry-pipeline/README.md`

**Interfaces:**
- Consumes: nothing (project root).
- Produces: `go run ./cmd/server` starts API on port 8080; `docker compose up` starts API, Redis, Postgres, Prometheus.

- [ ] **Step 1: Create Go module** with dependencies: `github.com/redis/go-redis/v9`, `github.com/jackc/pgx/v5`, `github.com/prometheus/client_golang`, `go.opentelemetry.io/otel`, `go.opentelemetry.io/otel/exporters/otlp/otlptrace`, `github.com/stretchr/testify`.
- [ ] **Step 2: Create `docker-compose.yml`** with api, redis, postgres, prometheus.
- [ ] **Step 3: Create CI workflow** on push/PR: `gofmt -l .`, `go vet ./...`, `golangci-lint run`, `go test ./...`, `k6 run tests/load/loadtest.js`, `govulncheck ./...`, `docker compose up --abort-on-container-exit`.
- [ ] **Step 4: Verify `docker compose up`** and `GET /health` returns healthy; `GET /metrics` exposes Prometheus format.
- [ ] **Step 5: Commit** `feat: scaffold Go telemetry pipeline project`

---

### Task 2: Ingestion API with backpressure and durable buffer

**Files:**
- Create: `telemetry-pipeline/internal/ingestion/handler.go`
- Create: `telemetry-pipeline/internal/ingestion/router.go`
- Create: `telemetry-pipeline/internal/buffer/redis_stream.go`
- Create: `telemetry-pipeline/internal/buffer/buffer.go`
- Create: `telemetry-pipeline/internal/ingestion/handler_test.go`
- Create: `telemetry-pipeline/internal/buffer/buffer_test.go`

**Interfaces:**
- Consumes: `POST /ingest` with JSON events (`{trace_id, service, metric, value, timestamp}`).
- Produces: `202 Accepted` when enqueued; `429 Too Many Requests` when buffer near capacity; event persisted to Redis Stream.

- [ ] **Step 1: Write failing test** — `handler_test` posts N events rapidly; expects 202 for all until buffer threshold, then 429; all enqueued events retrievable from Redis Stream.

```go
func TestIngest_backpressure(t *testing.T) {
    for i := 0; i < bufferCapacity; i++ {
        assert.Equal(t, 202, postEvent().StatusCode)
    }
    assert.Equal(t, 429, postEvent().StatusCode)
}
```

- [ ] **Step 2: Run test to verify it fails.**
- [ ] **Step 3: Implement `buffer.Buffer` interface** — `Enqueue(event) error`, `Dequeue(ctx, count) ([]Event, error)`, `Ack(ids)`, `Pending()`.
- [ ] **Step 4: Implement `redis_stream.RedisStream`** — XADD for enqueue, XREADGROUP for dequeue, XACK for ack; track pending entries for crash recovery.
- [ ] **Step 5: Implement `handler.IngestHandler`** — validate event schema, check buffer pending count, return 429 if near capacity, enqueue else 202.
- [ ] **Step 6: Implement `router`** — chi or stdlib mux with `/ingest`, `/health`, `/metrics`.
- [ ] **Step 7: Run tests to verify they pass.**
- [ ] **Step 8: Commit** `feat: ingestion API with Redis Stream buffer and backpressure`

---

### Task 3: Worker pool consumer with at-least-once and crash recovery

**Files:**
- Create: `telemetry-pipeline/internal/consumer/worker_pool.go`
- Create: `telemetry-pipeline/internal/consumer/consumer.go`
- Create: `telemetry-pipeline/internal/consumer/consumer_test.go`
- Create: `telemetry-pipeline/internal/consumer/recovery.go`

**Interfaces:**
- Consumes: events from Redis Stream (buffer).
- Produces: events forwarded to aggregator channel; acked only after successful processing; unacked entries reclaimed on consumer restart.

- [ ] **Step 1: Write failing test** — `consumer_test` starts consumer, kills it mid-batch (simulate), restarts, expects unacked events from previous batch reprocessed exactly once (at-least-once).

```go
func TestConsumer_crashRecovery_reprocessesUnacked(t *testing.T) {
    enqueue(events...)
    consumer.Start()
    consumer.StopMidBatch() // no ack
    consumer.Start()
    assert.ProcessedOnce(t, events)
}
```

- [ ] **Step 2: Run test to verify it fails.**
- [ ] **Step 3: Implement `worker_pool.WorkerPool`** — N goroutines reading from buffer via consumer group; each worker processes batch then XACK.
- [ ] **Step 4: Implement `consumer.Consumer`** — claim pending messages (XAUTOCLAIM) on startup to recover crashes; process batch with context timeout.
- [ ] **Step 5: Implement `recovery`** — dead-letter stream for repeatedly failing events; max retry count.
- [ ] **Step 6: Run tests to verify they pass.**
- [ ] **Step 7: Commit** `feat: worker pool consumer with at-least-once and crash recovery`

---

### Task 4: Windowed aggregation and anomaly detection

**Files:**
- Create: `telemetry-pipeline/internal/aggregator/window.go`
- Create: `telemetry-pipeline/internal/aggregator/aggregator.go`
- Create: `telemetry-pipeline/internal/aggregator/aggregator_test.go`
- Create: `telemetry-pipeline/internal/anomaly/detector.go`
- Create: `telemetry-pipeline/internal/anomaly/detector_test.go`
- Create: `telemetry-pipeline/internal/alert/sink.go`

**Interfaces:**
- Consumes: stream of events from consumer.
- Produces: windowed metrics (count, sum, avg, min, max per service/metric per window) and anomaly alerts.

- [ ] **Step 1: Write failing test** — `aggregator_test` feeds events with timestamps across window boundaries; expects correct per-window aggregates including late events within grace. `detector_test` feeds normal values then a spike; expects alert only on spike.

```go
func TestAggregator_tumblingWindows(t *testing.T) {
    feed(events across two windows)
    assert window1.Count == expected
    assert window2.Count == expected
}

func TestDetector_zScoreAlert(t *testing.T) {
    feed(normal values...)
    feed(spike value)
    assert alert.Fired == true
}
```

- [ ] **Step 2: Run test to verify it fails.**
- [ ] **Step 3: Implement `aggregator.Window`** — tumbling fixed windows keyed by service+metric; late-event grace buffer.
- [ ] **Step 4: Implement `aggregator.Aggregator`** — consumes events, updates window state, emits window closed events to alert pipeline.
- [ ] **Step 5: Implement `anomaly.Detector`** — EWMA mean/variance or z-score per window; threshold config; emit anomaly event.
- [ ] **Step 6: Implement `alert.Sink`** — log-based alert (simulate email/webhook); store anomaly in PostgreSQL.
- [ ] **Step 7: Run tests to verify they pass.**
- [ ] **Step 8: Commit** `feat: windowed aggregation and anomaly detection`

---

### Task 5: OpenTelemetry instrumentation, Prometheus metrics, k6 load test, ADR

**Files:**
- Create: `telemetry-pipeline/internal/observability/trace.go`
- Create: `telemetry-pipeline/internal/observability/metrics.go`
- Create: `telemetry-pipeline/tests/load/loadtest.js`
- Create: `telemetry-pipeline/docs/adr/ADR-004-at-least-once-vs-exactly-once.md`
- Modify: `telemetry-pipeline/README.md`

**Interfaces:**
- Consumes: none external.
- Produces: traces exported to OTLP (tempo/jaeger) via docker compose; Prometheus counters (`events_ingested_total`, `events_processed_total`, `anomalies_detected_total`, `buffer_pending`); k6 asserts throughput >= X rps and error rate < 1%.

- [ ] **Step 1: Write failing test** — k6 load test sends burst; asserts error rate < 1% and no event loss (reconcile ingested vs processed count via metrics).

```javascript
export default function () {
    http.post("http://localhost:8080/ingest", JSON.stringify(event));
    check(res, { "status is 202 or 429": (r) => r.status === 202 || r.status === 429 });
}
```

- [ ] **Step 2: Run k6 to verify it meets SLO.**
- [ ] **Step 3: Implement `observability.Trace`** — OpenTelemetry Go SDK, OTLP exporter, service name `telemetry-pipeline`, trace context propagation (W3C) across ingestion→consumer→aggregator→alert.
- [ ] **Step 4: Implement `observability.Metrics`** — Prometheus counters/gauges; `/metrics` endpoint.
- [ ] **Step 5: Write ADR-004** — at-least-once (Redis Streams + ack) vs exactly-once (idempotent consumers + transactions); chosen: at-least-once with idempotent processing, simpler and fits eventual consistency.
- [ ] **Step 6: Complete README** — run, test, observe, SLOs, limitations, roadmap.
- [ ] **Step 7: Commit** `feat: observability, k6 load test, and ADR-004`
