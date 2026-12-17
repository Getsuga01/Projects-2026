# Portfolio Senior 2026

> **10 production-grade backend systems** demonstrating senior-level engineering across Java, .NET, Python, Go, and Infrastructure-as-Code.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Code of Conduct](https://img.shields.io/badge/Code%20of%20Conduct-Contributor%20Covenant-blue.svg)](CODE_OF_CONDUCT.md)
[![Security Policy](https://img.shields.io/badge/Security-Policy-green.svg)](SECURITY.md)

---

## 📋 Projects (Separate Repositories)

Each project is now an independent GitHub repository for better isolation, CI/CD, and collaboration.

| Project | Repository | Stack | Focus |
|---------|------------|-------|-------|
| **Order Orchestration** | [getsuga01/order-orchestration](https://github.com/Getsuga01/order-orchestration) | Java 21, Spring Boot 3, Kafka, PostgreSQL | Distributed saga, outbox pattern, idempotency, circuit breaker, distributed tracing |
| **API Gateway Platform** | [getsuga01/api-gateway-platform](https://github.com/Getsuga01/api-gateway-platform) | .NET 9, Minimal APIs, MediatR, Polly | JWT/API Key auth, rate limiting, OpenAPI v1/v2, resilience, observability |
| **RAG Document Assistant** | [getsuga01/rag-assistant](https://github.com/Getsuga01/rag-assistant) | Python 3.11, FastAPI, pgvector, Ollama | RAG with guardrails, golden-set eval, cost tracking, quotas, human-in-the-loop |
| **Telemetry Pipeline** | [getsuga01/telemetry-pipeline](https://github.com/Getsuga01/telemetry-pipeline) | Go 1.26, Redis Streams, Prometheus | High-throughput ingestion, backpressure, tumbling windows, Z-score/EWMA anomaly detection, k6 |
| **Delivery Platform** | [getsuga01/delivery-platform](https://github.com/Getsuga01/delivery-platform) | OpenTofu, Helm, ArgoCD, OPA | Kind clusters, GitOps, observability stack (OTel/Prom/Grafana/Loki/Tempo), policy-as-code |
| **Radar CNPJ Alfa** | [getsuga01/radar-cnpj-alfa](https://github.com/Getsuga01/radar-cnpj-alfa) | Python 3.11, FastAPI, ClickHouse | CNPJ detection in code/CSV/SQL, multi-detector, metrics, CLI |
| **Previsão de Atraso** | [getsuga01/previsao-atraso](https://github.com/Getsuga01/previsao-atraso) | Python 3.11, LightGBM, Prefect, SQLite | ML pipeline with temporal split, feature store, MLflow, serving API |
| **Tira Dúvidas** | [getsuga01/tira-duvidas](https://github.com/Getsuga01/tira-duvidas) | Python 3.11, FastAPI, LangGraph | QA agent with RAG, evaluation, MCP tools |
| **NotaCerta** | [getsuga01/notacerta](https://github.com/Getsuga01/notacerta) | Python 3.11, FastAPI | NF-e validation service, rule engine |
| **Ponte** | [getsuga01/ponte](https://github.com/Getsuga01/ponte) | Python 3.11, FastAPI | ERP/CRM sync service, event-driven |
| **Assistente Contas a Pagar** | [getsuga01/assistente-contas-pagar](https://github.com/Getsuga01/assistente-contas-pagar) | Python 3.11, LangGraph, MCP | NF-e/boleto processing, human approval, Langfuse, RAGAS |

---

## 🏗️ Architecture Highlights

### Cross-Cutting Concerns (All Projects)
- **Observability**: OpenTelemetry (traces + metrics), W3C TraceContext propagation, structured JSON logging
- **Security**: No secrets in code, dependency scanning, input validation, rate limiting
- **Testing**: Unit, integration, contract tests; CI gates on every PR
- **Documentation**: ADRs for every significant decision, OpenAPI specs, runbooks
- **CI/CD**: GitHub Actions with lint, test, build, security scan, deploy preview

### Technology Choices by Project

| Concern | Order Orch. | API Gateway | RAG Assistant | Telemetry | Delivery | Radar CNPJ | Previsão | Tira Dúvidas | NotaCerta | Ponte | Contas Pagar |
|---------|-------------|-------------|---------------|-----------|----------|------------|----------|--------------|-----------|-------|--------------|
| **Language** | Java 21 | .NET 9 | Python 3.11 | Go 1.26 | HCL/Terraform | Python 3.11 | Python 3.11 | Python 3.11 | Python 3.11 | Python 3.11 | Python 3.11 |
| **Framework** | Spring Boot 3 | ASP.NET Core | FastAPI | Go stdlib + Chi | OpenTofu/Helm | FastAPI | LightGBM/Prefect | LangGraph | FastAPI | FastAPI | LangGraph |
| **Messaging** | Kafka | MediatR | In-process | Redis Streams | GitOps/ArgoCD | N/A | Prefect | In-process | HTTP | HTTP | In-process |
| **Database** | PostgreSQL | EF Core ready | PostgreSQL + pgvector | TimescaleDB | N/A | ClickHouse | SQLite | PostgreSQL | PostgreSQL | PostgreSQL | PostgreSQL |
| **Tracing** | OTel Java | OTel .NET | OTel Python | OTel Go | OTel Collector | OTel Python | OTel Python | OTel Python | OTel Python | OTel Python | OTel Python |
| **Metrics** | Micrometer | OTel + Prometheus | Prometheus client | Prometheus client | Prometheus Operator | Prometheus client | Prometheus client | Prometheus client | Prometheus client | Prometheus client | Prometheus client |
| **Testing** | JUnit 5, ArchUnit | xUnit, Testcontainers | pytest, pytest-asyncio | testify, k6 | conftest, helm unittest | pytest | pytest | pytest | pytest | pytest | pytest |

---

## 🚀 Quick Start

### Prerequisites

```bash
# Core tools
git docker docker-compose

# Per project (install as needed)
# Java 21 + Maven 3.9+          → Order Orchestration
# .NET 9 SDK                     → API Gateway Platform
# Python 3.11+ + uv/pip          → All Python projects
# Go 1.26+                       → Telemetry Pipeline
# OpenTofu 1.9+ + Helm 3.13+ + kind 0.23+ + kubectl  → Delivery Platform
```

### Clone Individual Projects

```bash
# Clone any project directly from its repository
git clone https://github.com/Getsuga01/order-orchestration
git clone https://github.com/Getsuga01/api-gateway-platform
git clone https://github.com/Getsuga01/rag-assistant
git clone https://github.com/Getsuga01/telemetry-pipeline
git clone https://github.com/Getsuga01/delivery-platform
git clone https://github.com/Getsuga01/radar-cnpj-alfa
git clone https://github.com/Getsuga01/previsao-atraso
git clone https://github.com/Getsuga01/tira-duvidas
git clone https://github.com/Getsuga01/notacerta
git clone https://github.com/Getsuga01/ponte
git clone https://github.com/Getsuga01/assistente-contas-pagar
```

### Run Each Project

Each repository has its own `README.md` with detailed setup instructions. Generally:

```bash
# Most Python projects
cd project-name
cp .env.example .env
docker compose up -d

# Java project
cd order-orchestration
docker compose up -d

# .NET project
cd api-gateway-platform
docker compose up -d

# Go project
cd telemetry-pipeline
docker compose up -d

# Delivery Platform (requires kind cluster)
cd delivery-platform
./tests/e2e/deploy-stack.sh dev
```

---

## 📚 Documentation

### Architecture Decision Records (ADRs)

Each project documents significant decisions in their own `docs/adr/` folder:

| Project | ADRs |
|---------|------|
| Order Orchestration | Saga vs distributed transaction, Outbox pattern, Circuit breaker config |
| API Gateway | JWT vs API Key, Opaque vs signed JWT, Rate limiting strategy |
| RAG Assistant | RAG architecture, Guardrails design, Frontier vs local model, Eval thresholds |
| Telemetry Pipeline | Ingestion protocol, Buffer strategy, Consumer semantics, At-least-once vs exactly-once, Anomaly detection |
| Delivery Platform | Cluster provisioning, Observability stack, GitOps strategy, Policy engine, Self-managed vs managed observability |

### Project-Level Documentation

Each repository contains:
- **Architecture overview** with C4-style diagrams
- **API reference** (OpenAPI/Swagger)
- **Runbook** (deploy, monitor, troubleshoot)
- **Security considerations**
- **Limitations & Roadmap**

---

## 🧪 Quality Gates

All projects enforce these quality gates in CI:

| Gate | Tools | Threshold |
|------|-------|-----------|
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
- Portfolio: [github.com/Getsuga01](https://github.com/Getsuga01)

---

## 🙏 Acknowledgments

- OpenTelemetry community for instrumentation standards
- CNCF projects (Prometheus, Grafana, Loki, Tempo, ArgoCD, OPA)
- Spring, .NET, FastAPI, Go ecosystems
- All open-source maintainers whose work made this possible

---

<div align="center">

**Built with ❤️ to demonstrate senior-level backend engineering**

[![GitHub Stars](https://img.shields.io/github/stars/Getsuga01?style=social)](https://github.com/Getsuga01)
[![GitHub Followers](https://img.shields.io/github/followers/Getsuga01?style=social)](https://github.com/Getsuga01)

</div>