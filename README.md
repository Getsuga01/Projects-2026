# Portfolio Senior 2026

> **Five production-grade backend systems** demonstrating senior-level engineering across Java, .NET, Python, Go, and Infrastructure-as-Code.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Code of Conduct](https://img.shields.io/badge/Code%20of%20Conduct-Contributor%20Covenant-blue.svg)](CODE_OF_CONDUCT.md)
[![Security Policy](https://img.shields.io/badge/Security-Policy-green.svg)](SECURITY.md)

---

## 📋 Projects Overview

| Project | Stack | Focus | Status | CI |
|---------|-------|-------|--------|----|
| [**Order Orchestration**](./order-orchestration) | Java 21, Spring Boot 3, Kafka, PostgreSQL | Distributed saga, outbox pattern, idempotency, circuit breaker, distributed tracing | ✅ Complete | ![Java CI](https://github.com/Getsuga01/portfolio-senior-2026/actions/workflows/ci-java.yml/badge.svg) |
| [**API Gateway Platform**](./api-gateway-platform) | .NET 9, Minimal APIs, MediatR, Polly | JWT/API Key auth, rate limiting, OpenAPI v1/v2, resilience, observability | ✅ Complete | ![.NET CI](https://github.com/Getsuga01/portfolio-senior-2026/actions/workflows/ci-dotnet.yml/badge.svg) |
| [**RAG Document Assistant**](./rag-assistant) | Python 3.11, FastAPI, pgvector, Ollama | RAG with guardrails, golden-set eval, cost tracking, quotas, human-in-the-loop | ✅ Complete | ![Python CI](https://github.com/Getsuga01/portfolio-senior-2026/actions/workflows/ci-python.yml/badge.svg) |
| [**Telemetry Pipeline**](./telemetry-pipeline) | Go 1.23, Redis Streams, Prometheus | High-throughput ingestion, backpressure, tumbling windows, Z-score/EWMA anomaly detection, k6 | ✅ Complete | ![Go CI](https://github.com/Getsuga01/portfolio-senior-2026/actions/workflows/ci-go.yml/badge.svg) |
| [**Delivery Platform**](./delivery-platform) | OpenTofu, Helm, ArgoCD, OPA | Kind clusters, GitOps, observability stack (OTel/Prom/Grafana/Loki/Tempo), policy-as-code | ✅ Complete | ![IaC CI](https://github.com/Getsuga01/portfolio-senior-2026/actions/workflows/ci-iac.yml/badge.svg) |

---

## 🏗️ Architecture Highlights

### Cross-Cutting Concerns (All Projects)
- **Observability**: OpenTelemetry (traces + metrics), W3C TraceContext propagation, structured JSON logging
- **Security**: No secrets in code, dependency scanning, input validation, rate limiting
- **Testing**: Unit, integration, contract tests; CI gates on every PR
- **Documentation**: ADRs for every significant decision, OpenAPI specs, runbooks
- **CI/CD**: GitHub Actions with lint, test, build, security scan, deploy preview

### Technology Choices by Project

| Concern | P1 Java | P2 .NET | P3 Python | P4 Go | P5 IaC |
|---------|---------|---------|-----------|-------|--------|
| **API Style** | REST + OpenAPI | Minimal APIs + OpenAPI v1/v2 | FastAPI + OpenAPI | REST + Prometheus metrics | GitOps (ArgoCD) |
| **Messaging** | Kafka (Spring Cloud Stream) | In-process (MediatR) | In-process + Redis | Redis Streams | N/A |
| **Database** | PostgreSQL (JPA) | In-memory / EF Core ready | PostgreSQL + pgvector | PostgreSQL + TimescaleDB | N/A |
| **Resilience** | Resilience4j (CB, retry) | Polly (CB, retry, fallback) | Custom + async | Custom worker pool | OPA policies |
| **Tracing** | Micrometer + OTel Agent | OpenTelemetry .NET | OpenTelemetry Python | OpenTelemetry Go | OTel Collector |
| **Metrics** | Micrometer + Prometheus | OpenTelemetry + Prometheus | Prometheus client | Prometheus client | Prometheus Operator |
| **Testing** | JUnit 5, Testcontainers, ArchUnit | xUnit, Testcontainers | pytest, pytest-asyncio | testify, k6 | conftest, helm unittest |

---

## 🚀 Quick Start

### Prerequisites

```bash
# Core tools
git docker docker-compose

# Per project (install as needed)
# Java 21 + Maven 3.9+
# .NET 9 SDK
# Python 3.11+ + uv/pip
# Go 1.23+
# OpenTofu 1.9+ + Helm 3.13+ + kind 0.23+ + kubectl
```

### Run All Projects Locally

```bash
# P1: Order Orchestration
cd order-orchestration && docker compose up -d
# → API: http://localhost:8080 | Swagger: http://localhost:8080/swagger-ui.html | Zipkin: http://localhost:9411

# P2: API Gateway
cd api-gateway-platform && docker compose up -d
# → API: http://localhost:5000 | Swagger: http://localhost:5000/swagger | Jaeger: http://localhost:16686

# P3: RAG Assistant
cd rag-assistant && docker compose --profile mock up -d
# → API: http://localhost:8000 | Swagger: http://localhost:8000/docs | Grafana: http://localhost:3000

# P4: Telemetry Pipeline
cd telemetry-pipeline && docker compose up -d
# → API: http://localhost:8080 | Metrics: http://localhost:8080/metrics | Prometheus: http://localhost:9090

# P5: Delivery Platform (requires kind)
cd delivery-platform && ./tests/e2e/deploy-stack.sh dev
# → Sample App: kubectl port-forward -n dev svc/sample-app 8080:80
# → Grafana: kubectl port-forward -n monitoring svc/grafana 3000:80
```

---

## 📚 Documentation

### Architecture Decision Records (ADRs)

Each project documents significant decisions:

```
order-orchestration/docs/adr/
├── ADR-001-saga-vs-distributed-transaction.md
├── ADR-002-outbox-pattern.md
└── ADR-003-circuit-breaker-config.md

api-gateway-platform/docs/adr/
├── ADR-001-jwt-vs-api-key.md
├── ADR-002-opaque-vs-signed-jwt.md
└── ADR-003-rate-limiting-strategy.md

rag-assistant/docs/adr/
├── ADR-001-rag-architecture.md
├── ADR-002-guardrails-design.md
├── ADR-003-frontier-vs-local-model.md
└── ADR-004-eval-thresholds.md

telemetry-pipeline/docs/adr/
├── ADR-001-ingestion-protocol.md
├── ADR-002-buffer-strategy.md
├── ADR-003-consumer-semantics.md
├── ADR-004-at-least-once-vs-exactly-once.md
└── ADR-005-anomaly-detection-method.md

delivery-platform/docs/adr/
├── ADR-001-cluster-provisioning.md
├── ADR-002-observability-stack.md
├── ADR-003-gitops-strategy.md
├── ADR-004-policy-engine.md
└── ADR-005-self-managed-vs-managed-observability.md
```

### Project-Level READMEs

Each project has comprehensive documentation:
- **Architecture overview** with C4-style diagrams
- **API reference** (OpenAPI/Swagger)
- **Runbook** (deploy, monitor, troubleshoot)
- **Security considerations**
- **Limitations & Roadmap**

---

## 🧪 Quality Gates

All projects enforce these quality gates in CI:

| Gate | Tool | Threshold |
|------|------|-----------|
| **Formatting** | spotless / dotnet format / ruff / gofmt / tofu fmt | Zero warnings |
| **Static Analysis** | ArchUnit / Roslyn Analyzers / mypy / golangci-lint / conftest | Zero errors |
| **Unit Tests** | JUnit / xUnit / pytest / testify | 100% pass |
| **Integration Tests** | Testcontainers | 100% pass |
| **Contract Tests** | Spring Cloud Contract / custom / pytest | 100% pass |
| **Security Scan** | OWASP Dependency Check / dotnet list --vulnerable / pip-audit / govulncheck / trivy | No HIGH/CRITICAL |
| **Build** | Maven / dotnet / pip / go / helm | Success |
| **Coverage** | JaCoCo / coverlet / coverage.py / go tool cover | ≥ 80% (new code) |

---

## 🔒 Security

- **No secrets** in any commit (verified by `trufflehog` / `detect-secrets`)
- **Dependency scanning** on every PR (Dependabot weekly + CI on PR)
- **SBOM generation** ready (Syft/CycloneDX)
- **Security headers** and input validation on all APIs
- **Threat models** documented per project (STRIDE)

See [SECURITY.md](SECURITY.md) for vulnerability reporting.

---

## 🤝 Contributing

We welcome contributions! Please see:

- [Contributing Guide](CONTRIBUTING.md)
- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Security Policy](SECURITY.md)
- [Issue Templates](.github/ISSUE_TEMPLATE/)
- [PR Template](.github/PULL_REQUEST_TEMPLATE.md)

---

## 📄 License

This portfolio is licensed under the **MIT License** - see [LICENSE](LICENSE) for details.

---

## 👤 Author

**Getsuga01** - Senior Software Engineer

- GitHub: [@Getsuga01](https://github.com/Getsuga01)
- Portfolio: [github.com/Getsuga01/portfolio-senior-2026](https://github.com/Getsuga01/portfolio-senior-2026)

---

## 🙏 Acknowledgments

- OpenTelemetry community for instrumentation standards
- CNCF projects (Prometheus, Grafana, Loki, Tempo, ArgoCD, OPA)
- Spring, .NET, FastAPI, Go ecosystems
- All open-source maintainers whose work made this possible

---

<div align="center">

**Built with ❤️ to demonstrate senior-level backend engineering**

[![GitHub Stars](https://img.shields.io/github/stars/Getsuga01/portfolio-senior-2026?style=social)](https://github.com/Getsuga01/portfolio-senior-2026/stargazers)
[![GitHub Forks](https://img.shields.io/github/forks/Getsuga01/portfolio-senior-2026?style=social)](https://github.com/Getsuga01/portfolio-senior-2026/network/members)
[![GitHub Issues](https://img.shields.io/github/issues/Getsuga01/portfolio-senior-2026)](https://github.com/Getsuga01/portfolio-senior-2026/issues)

</div>