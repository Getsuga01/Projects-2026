# Telemetry Pipeline

A high-throughput, real-time telemetry ingestion and anomaly detection pipeline built in Go. Designed to demonstrate cloud-native/platform engineering practices including durable buffering, backpressure handling, windowed aggregation, statistical anomaly detection, and full OpenTelemetry observability.

## Architecture

```
┌─────────────┐     ┌──────────────┐     ┌─────────────┐     ┌──────────────┐     ┌─────────────┐
│   Client    │────▶│  Ingestion   │────▶│  Redis      │────▶│   Worker     │────▶│ Aggregator  │
│  (Producer) │     │    API       │     │  Streams    │     │   Pool       │     │  & Detector │
└─────────────┘     └──────────────┘     └──────────────┘     └──────────────┘     └──────┬──────┘
                                                                                          │
                                                                                   ┌──────▼──────┐
                                                                                   │   Alert     │
                                                                                   │   Sink      │
                                                                                   │ (Postgres)  │
                                                                                   └─────────────┘
```

### Components

- **Ingestion API** (`/ingest`, `/health`, `/metrics`) — HTTP endpoint with schema validation, backpressure (429), and Prometheus metrics
- **Redis Streams** — Durable buffer with consumer groups for at-least-once delivery
- **Worker Pool** — Horizontal consumers with crash recovery via `XAUTOCLAIM`
- **Windowed Aggregator** — Tumbling time windows with late-event grace period
- **Anomaly Detector** — Z-score/EWMA based detection with configurable thresholds
- **Alert Sink** — Persists anomalies to PostgreSQL, logs alerts
- **Observability** — OpenTelemetry traces, Prometheus metrics, structured logging

## Quick Start

### Prerequisites

- Go 1.23+
- Docker & Docker Compose
- Make (optional)

### Using Docker Compose (Recommended)

```bash
# Start all services
docker compose up -d

# Verify health
curl http://localhost:8080/health
# {"status":"healthy","version":"dev","commit":"unknown","date":"unknown"}

# Check metrics
curl http://localhost:8080/metrics

# View logs
docker compose logs -f api

# Stop services
docker compose down -v
```

### Local Development

```bash
# Install dependencies
go mod download

# Run server (requires Redis & Postgres running)
go run ./cmd/server

# Run tests
go test -v -race ./...

# Run linter
golangci-lint run
```

## API Endpoints

### `POST /ingest`

Ingest a telemetry event.

**Request:**
```json
{
  "trace_id": "trace-abc123",
  "service": "api-gateway",
  "metric": "latency_ms",
  "value": 145.2,
  "timestamp": "2026-12-12T10:30:00Z"
}
```

**Responses:**
- `202 Accepted` — Event enqueued successfully
- `400 Bad Request` — Invalid payload
- `429 Too Many Requests` — Buffer near capacity (backpressure)

### `GET /health`

Health check endpoint.

**Response:**
```json
{
  "status": "healthy",
  "version": "dev",
  "commit": "abc123",
  "date": "2026-12-12T10:30:00Z"
}
```

### `GET /metrics`

Prometheus metrics exposition endpoint.

**Key Metrics:**
- `events_ingested_total` — Counter of accepted events
- `events_rejected_total` — Counter of rejected events (429)
- `events_processed_total` — Counter of processed events
- `anomalies_detected_total` — Counter of detected anomalies
- `buffer_pending` — Gauge of pending messages in Redis Stream
- `http_request_duration_seconds` — Histogram of HTTP request latency

## Configuration

Environment variables (see `.env.example`):

| Variable | Default | Description |
|----------|---------|-------------|
| `SERVER_PORT` | `8080` | HTTP server port |
| `REDIS_ADDR` | `localhost:6379` | Redis address |
| `REDIS_STREAM_KEY` | `telemetry:events` | Redis Stream key |
| `REDIS_CONSUMER_GROUP` | `telemetry-workers` | Consumer group name |
| `POSTGRES_DSN` | `postgres://...` | PostgreSQL connection string |
| `OTEL_ENDPOINT` | `http://localhost:4317` | OTLP gRPC endpoint |
| `OTEL_SERVICE_NAME` | `telemetry-pipeline` | Service name for traces |
| `OTEL_ENABLED` | `true` | Enable OpenTelemetry |

## Testing

### Unit Tests

```bash
go test -v -race -coverprofile=coverage.out ./...
```

### Load Testing (k6)

```bash
# With Docker Compose running
docker run --rm -i --network host grafana/k6 run - < tests/load/loadtest.js

# Or locally with k6 installed
k6 run tests/load/loadtest.js
```

**SLOs:**
- Error rate < 1%
- P95 latency < 500ms
- Throughput > 500 req/s

### Integration Tests

```bash
docker compose up -d --wait
# Run integration tests against running services
docker compose down -v
```

## Observability

### Prometheus

Access at `http://localhost:9090`. Pre-configured to scrape:
- `telemetry-pipeline` (api:8080/metrics)
- `redis` (redis:6379)
- `postgres` (postgres:5432)
- `otel-collector` (otel-collector:8888)

### OpenTelemetry

Traces exported to OTLP endpoint (default: `http://localhost:4317`). Configured via `otel-collector-config.yml` to forward to Tempo (if available) and log to stdout.

### Grafana Dashboards

Import dashboards for:
- Go runtime metrics
- Redis Stream lag
- PostgreSQL performance
- Custom business metrics (events ingested, anomalies detected)

## Project Structure

```
telemetry-pipeline/
├── cmd/server/           # Main entry point
├── internal/
│   ├── config/           # Configuration management
│   ├── ingestion/        # HTTP handlers, routing
│   ├── buffer/           # Redis Stream buffer implementation
│   ├── consumer/         # Worker pool, crash recovery
│   ├── aggregator/       # Windowed aggregation
│   ├── anomaly/          # Anomaly detection
│   ├── alert/            # Alert sink (Postgres)
│   └── observability/    # Tracing, metrics
├── tests/load/           # k6 load tests
├── scripts/              # Database initialization
├── docs/adr/             # Architecture Decision Records
├── docker-compose.yml    # Local development stack
├── Dockerfile            # Multi-stage build
├── prometheus.yml        # Prometheus config
├── otel-collector-config.yml
└── Makefile              # Common tasks
```

## CI/CD Pipeline

GitHub Actions workflow (`.github/workflows/ci.yml`):

1. **Lint & Test** — `gofmt`, `go vet`, `golangci-lint`, `go test -race`
2. **Security** — `govulncheck`, `trivy` (SARIF upload)
3. **Build** — Multi-stage Docker build
4. **Integration Test** — `docker compose up`, health/metrics verification, k6 load test
5. **Release** — Push to GHCR on main branch

## Architecture Decision Records

- [ADR-001: Redis Streams for Durable Buffering](docs/adr/ADR-001-redis-streams.md)
- [ADR-002: At-Least-Once Delivery](docs/adr/ADR-002-at-least-once.md)
- [ADR-003: Tumbling Window Aggregation](docs/adr/ADR-003-tumbling-windows.md)
- [ADR-004: At-Least-Once vs Exactly-Once](docs/adr/ADR-004-at-least-once-vs-exactly-once.md)

## Roadmap

- [ ] gRPC ingestion endpoint
- [ ] Exactly-once semantics with idempotent consumers
- [ ] Multi-tenant support
- [ ] Dynamic window sizing
- [ ] ML-based anomaly detection
- [ ] Webhook alert notifications
- [ ] Kubernetes deployment manifests

## License

MIT License — see [LICENSE](LICENSE) for details.