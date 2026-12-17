---
name: Portfolio Conventions
description: Use when working in the PortifolioCapeão mono-repo (Portfolio Senior 2026) — order-orchestration (Java/Spring), api-gateway-platform (.NET 9), rag-assistant (Python/FastAPI), telemetry-pipeline (Go), delivery-platform (IaC/OpenTofu+Helm). Maps stacks, canonical make/test/lint commands, toolchain versions, ports, CI workflows, and known repo inconsistencies. Load before building, testing, or adding code in any subproject.
---

# Portfolio Conventions — Portfolio Senior 2026

Mono-repo com 5 sistemas backend production-grade + camada IaC. Autor: Getsuga01 (MIT).

**Regra de ouro**: quando docs e código discordarem, o código vence — a seção "Inconsistências conhecidas" lista as divergências mapeadas em 2026-12-15.

## Mapa

| Subprojeto | Stack | Porta app | Foco |
|---|---|---|---|
| order-orchestration | Java 21 + Spring Boot 3.4 + Spring Cloud + Kafka KRaft + Postgres 15 | 8080 | Saga, Outbox, idempotency-key, circuit breaker |
| api-gateway-platform | .NET 9 + MediatR + Polly + Redis 7 + Keycloak 24 | 5000→8080 | API-as-product: auth JWT, rate limiting, OpenAPI |
| rag-assistant | Python 3.11 + FastAPI + pgvector + LangGraph + Ollama | 8000 (mock: 8001) | RAG: guardrails, quotas/billing, HITL, golden-set eval |
| telemetry-pipeline | Go + Redis Streams + Postgres 16 + OTel Collector | 8080 | Ingestão, backpressure 429, janela tumbling, anomalia Z-score/EWMA |
| delivery-platform | OpenTofu 1.9 + Helm 3.13 + ArgoCD + OPA/conftest (kind) | port-forward | IaC + GitOps local-first (sem cloud) |

Evidência: `pom.xml`, `src/ApiGateway/ApiGateway.csproj`, `pyproject.toml`, `go.mod`, `main.tf` de cada subprojeto.

## Comandos canônicos

**Raiz** (delega via `make -C`): `make verify` · `make test` · `make lint` · `make fmt` · `make security` · `make ci-local` (= fmt+lint+test+security). `docker-up`/`docker-down` excluem delivery-platform (ele usa `kind-up`).

**Por projeto** (alvo comum): `build`, `test` (= `test-unit` + `test-integration`), `lint`, `fmt`, `security`, `docker-up`, `docker-down`, `clean`, `verify`.

### Por stack

| Stack | Teste unitário | Teste integração | Lint | Format | Security |
|---|---|---|---|---|---|
| Java (P1) | `mvn -B test -Dtest=!*IntegrationTest` | `-Dtest=*IntegrationTest` | `mvn -B spotless:check` | `mvn -B spotless:apply` | OWASP dep-check, falha em CVSS≥7 |
| .NET (P2) | `dotnet test --filter "FullyQualifiedName!~Integration"` | `--filter "...~Integration"` | `dotnet format --verify` | `dotnet format` | `dotnet list package --vulnerable` |
| Python (P3) | `pytest -v -m "not integration" --cov=src/rag_assistant` | `docker compose --profile mock up -d` + `pytest -v -m integration` | `ruff check .` | `ruff format .` | `pip-audit` + `bandit -r src/rag_assistant` |
| Go (P4) | `go test -v -race ./internal/...` | compose up + `go test -tags=integration ./...` | `golangci-lint run` | `gofmt -w .` + `goimports -w .` | `govulncheck` + `trivy fs` |
| IaC (P5) | — | `./tests/e2e/deploy-stack.sh dev` | `helm lint charts/*` + `tofu validate` | `tofu fmt -recursive` | conftest + detect-secrets |

Extras: P3 `make typecheck` (mypy) e `make eval` (golden set) · P4 `make vet`, `make k6` (load test via compose), `make k6-local` · P5 `make plan|apply-dev|apply-staging|policy-test|deploy-dev`.

## Toolchain (asdf — `.tool-versions`)

java 21.0.2-temurin · maven 3.9.6 · dotnet 9.0.100 · python 3.11.7 · go 1.26.0 · nodejs 20.10.0 · terraform 1.9.0 · helm 3.13.0 · kind 0.23.0 · kubectl 1.28.4 · golangci-lint 1.57.0 · trivy 0.50.0 · ruff 0.1.14 · mypy 1.7.1 · pip-audit 2.7.0 · bandit 1.7.5 · detect-secrets 1.4.0 · conftest 0.52.0 · k6 0.49.0

Checklist de ambiente: `./scripts/verify-env.ps1` (Windows) ou `./scripts/verify-env.sh` (bash).

## Layout por projeto

- **P1**: código em `src/main/java/com/portfolio/{config,order,payment,inventory,notification,observability}`; testes em `src/test/java/com/portfolio/{arch,contract,inventory,observability,order,payment}`; ADR-001 em `docs/adr/`; schema via JPA/compose (sem migrations formais)
- **P2**: código em `src/ApiGateway/{Auth,Endpoints,Health,Middleware,Observability,Polly,Services}`; testes em `test/ApiGateway.Tests/{Auth,Contract,Health,Middleware,Observability,Polly}`; ADR-002; realm Keycloak em `docker/keycloak/realm-export.json`; sem banco no compose (só Redis)
- **P3**: código em `src/rag_assistant/{api,approval,billing,core,db,eval,ingestion,observability,query}`; `tests/` com `fixtures/golden_set.json`; schema pgvector em `docker/init-db.sql` (create extension vector + `document_chunks` ivfflat); profiles compose: `mock`, `observability`; ADR-003
- **P4**: entry `cmd/server/main.go`; domínio em `internal/{aggregator,alert,anomaly,buffer,config,consumer,events,ingestion,observability}`; testes co-localizados `*_test.go`; DDL em `scripts/init-db.sql`; load test `tests/load/loadtest.js`; Redis Streams `telemetry:events` + consumer group; ADR-004
- **P5**: `main.tf` + `environments/{dev,staging}` + `modules/k8s-cluster` + `charts/{sample-app,observability}` + `policies/*.rego` (require-limits, require-labels, deny-latest-tag) + `argocd/applications/` + `tests/{e2e,policy,observability}`; cluster kind `delivery-platform` (kind-config.yaml: 30080 Grafana, 30081/30082 apps, 30083 ArgoCD, 30090-92 prom/tempo/loki); ADR-005

## Convenções do repo (CONTRIBUTING.md)

- **Branches**: `feat/` `fix/` `docs/` `refactor/` `test/` `chore/` + descrição curta
- **Commits**: Conventional Commits `tipo(escopo): assunto` — tipos: feat, fix, docs, refactor, test, chore, perf, security
- **PR**: template `.github/PULL_REQUEST_TEMPLATE.md` preenchido, CI verde, ≥1 aprovação (CODEOWNERS), **squash and merge**, ideal <200 linhas (>500 dividir)
- **Qualidade**: zero warnings no CI, testes passando, coverage ≥80% em código novo, nenhum secret (só `.env.example`)
- **ADRs**: template com Status/Context/Decision/Rationale/Trade-offs/Consequences/Revisit Trigger em `<projeto>/docs/adr/`
- **Release**: versionamento independente por projeto, tag `project/vX.Y.Z`, atualizar `CHANGELOG.md`
- **Segurança**: vulnerabilidade nunca por issue pública — GitHub Security Advisory (SECURITY.md)
- **EditorConfig**: utf-8, LF, espaço 4 (Go e Makefile: tab; YAML/JSON/TOML/HCL/Shell/Dockerfile/SQL/Rego: espaço 2); line-length só no Ruff (100)

## CI (`.github/workflows`)

`ci-main.yml` usa paths-filter e delega para `ci-java.yml`, `ci-dotnet.yml`, `ci-python.yml`, `ci-go.yml`, `ci-iac.yml`. Padrão por workflow: lint/format → test (com services) → security-scan (SARIF) → build-docker + Trivy. `ci-iac.yml` roda kind-e2e apenas em push para main. CODEOWNERS: `@Getsuga01` para tudo. Dependabot (semanal) + Renovate coexistem.

## Inconsistências conhecidas (verifique antes de confiar nos docs)

1. README raiz lista 3–5 ADRs por projeto; **existem só 1 por projeto** (ADR-001 a ADR-005)
2. ~~P4: go.mod 1.26 vs toolchain 1.23~~ **Corrigido 2026-12-15 (`113c700`)**: Dockerfile/CI/asdf/README/scripts alinhados para Go 1.26 (OTel SDK exige ≥1.26; build+vet verificados). Pendente: module path com typo `portifolio`
3. ~~P3: requirements.txt inexistente + extra `[test]`~~ **Corrigido 2026-12-15 (`665785f`, `25cfe06`)**: pip-audit agora audita o ambiente instalado (`make build` primeiro); installs usam só `[dev]`
4. **Conflito de portas** se todos os composes rodarem juntos: 8080 (P1/P2/P4), 4317/4318 (P2/P3/P4), 9411 (P1/P3), 9090 (P3/P4), 5432/6379 (todos)
5. ~~`helm.exe` trackado no git~~ **Corrigido 2026-12-15 (`e5d5a92`)**: untrackado via `git rm --cached`; o binário (53 MB, Helm 3.15-rc) permanece no disco, coberto por `*.exe` no `.gitignore`
6. `.github/workflows/ci.yml` dentro de cada subprojeto é **inativo** no mono-repo (GitHub só lê `.github/workflows` da raiz)
7. `SECURITY.md` cita `threat-model.md` por projeto — **não existem**
8. delivery-platform: README pede Helm ≥3.15/kind ≥0.24, mas Makefile/asdf pinam 3.13.0/0.23.0
9. `kind-config.yaml` do P5 está no `.gitignore` raiz mas é referenciado pelo `make kind-up`

## Apontadores

- Raiz: `README.md` (quick start + portas), `CONTRIBUTING.md`, `SECURITY.md`, `.tool-versions`, `Makefile`
- Design e planos: `docs/superpowers/specs/2026-12-12-portfolio-senior-design.md` + `docs/superpowers/plans/p1..p5-*.md`
- Por subprojeto: `README.md` próprio (detalhado), `docs/adr/`, `.env.example`, `VERSION`, `CHANGELOG.md`
- Vault de skills/agentes: `ObsidianVault/` (fora do escopo dos 5 subprojetos)
