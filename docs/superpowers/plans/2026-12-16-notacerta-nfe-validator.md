# NotaCerta: NF-e Validator Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a FastAPI service to validate NF-e XML against official schemas and Nota Técnica 2025.002 rules for IBS/CBS, producing Portuguese reports.

**Architecture:** FastAPI app with lxml for XML validation, Pydantic for request/response, PostgreSQL for rule versioning, background task queue for batch processing, Docker Compose for local dev.

**Tech Stack:** Python 3.11+, FastAPI, lxml, Pydantic v2, PostgreSQL, SQLAlchemy 2.0, Redis/RQ for queue, pytest, httpx, Docker Compose.

**Spec:** docs/superpowers/specs/2026-12-12-portfolio-senior-design.md (section P1) + attached portfolio markdown

## Global Constraints

- Python 3.11 minimum; FastAPI 0.100+; Pydantic v2.
- Validate against official NF-e schema (v4.00) + Nota Técnica 2025.002 v1.60 (Dec 2026).
- IBS/CBS mandatory since Aug 3 2026 (regular regime); Simples Nacional from Mar 1 2027.
- CNPJ alphanumeric since Jul 2026 — treat as string, not numeric.
- API: `POST /validate` (single XML), `POST /validate/batch` (multiple), `GET /rules/versions`.
- Batch processing via Redis queue; webhook callback on completion.
- Report in plain Portuguese: field, rule, expected, found, severity.
- Tests: each rule has valid + invalid XML fixture; CI runs full suite.
- No real certificates/PII; only synthetic NF-e XML.
- Docker Compose: app, postgres, redis, minio (XML storage).
- OpenTelemetry traces + Prometheus metrics.

## Review Focus

1. **Schema validation rejects malformed XML** — must return 422 with line/column.
2. **IBS/CBS fields present and match totals** — vNF = sum(vProd) + vFrete + vSeg + vDesc + vOutro - vDescSubtot.
3. **CNPJ alphanumeric accepted** — both 14-digit and new format with letters in positions 9-12.
4. **Rule versioning** — NT 2025.002 v1.60 vs future versions selectable via header.
5. **Batch idempotency** — same XML submitted twice returns same report ID.

---

### Task 1: Scaffold FastAPI project, Docker Compose, CI

**Files:**
- Create: `notacerta/pyproject.toml`
- Create: `notacerta/src/notacerta/__init__.py`
- Create: `notacerta/src/notacerta/main.py`
- Create: `notacerta/src/notacerta/config.py`
- Create: `notacerta/docker-compose.yml`
- Create: `notacerta/.github/workflows/ci.yml`
- Create: `notacerta/.env.example`
- Create: `notacerta/README.md`
- Create: `notacerta/tests/test_health.py`

**Interfaces:**
- Consumes: nothing.
- Produces: `GET /health` returns 200; `docker compose up` starts app, postgres, redis, minio.

- [ ] **Step 1: Write failing test** — `tests/test_health.py` checks `/health` returns `{"status": "ok"}`.
- [ ] **Step 2: Create `pyproject.toml`** with FastAPI, uvicorn, pydantic, pydantic-settings, sqlalchemy, asyncpg, redis, rq, lxml, python-multipart, pytest, httpx, pytest-asyncio, ruff, mypy.
- [ ] **Step 3: Create `config.py`** with BaseSettings: database_url, redis_url, minio_endpoint, schema_path, rule_version.
- [ ] **Step 4: Create `main.py`** with FastAPI app, lifespan (DB pool, Redis), health endpoint, CORS.
- [ ] **Step 5: Create `docker-compose.yml`** with services: app, postgres:16, redis:7, minio. App waits for pg/redis.
- [ ] **Step 6: Create CI workflow** — ruff, mypy, pytest, build image.
- [ ] **Step 7: Verify `docker compose up`** starts and `/health` returns 200.
- [ ] **Step 8: Commit** `feat: scaffold NotaCerta FastAPI project`

---

### Task 2: NF-e Schema Validator (lxml)

**Files:**
- Create: `notacerta/src/notacerta/validators/schema_validator.py`
- Create: `notacerta/src/notacerta/validators/__init__.py`
- Create: `notacerta/tests/test_schema_validator.py`
- Create: `notacerta/schemas/nfe_v4.00.xsd` (download official)

**Interfaces:**
- Consumes: `config.schema_path` (Path to XSD).
- Produces: `validate_xml(xml_bytes: bytes) -> SchemaValidationResult` with `valid: bool`, `errors: list[SchemaError]`.

- [ ] **Step 1: Write failing test** — valid NF-e XML passes; malformed XML returns errors with line/col.
- [ ] **Step 2: Download official NF-e v4.00 XSD** to `schemas/`.
- [ ] **Step 3: Implement `SchemaValidator`** — `lxml.etree.XMLSchema` compile once at startup; `validate_xml` returns structured errors.
- [ ] **Step 4: Run tests** — valid fixture passes, invalid returns line/col.
- [ ] **Step 5: Commit** `feat: add NF-e schema validator with lxml`

---

### Task 3: Business Rule Engine (Nota Técnica 2025.002)

**Files:**
- Create: `notacerta/src/notacerta/rules/engine.py`
- Create: `notacerta/src/notacerta/rules/registry.py`
- Create: `notacerta/src/notacerta/rules/ibs_cbs.py`
- Create: `notacerta/src/notacerta/rules/totals.py`
- Create: `notacerta/src/notacerta/rules/cnpj.py`
- Create: `notacerta/src/notacerta/models/rules.py`
- Create: `notacerta/tests/test_rules_engine.py`
- Create: `notacerta/tests/fixtures/valid_nfe.xml`
- Create: `notacerta/tests/fixtures/invalid_ibs.xml`
- Create: `notacerta/tests/fixtures/invalid_cbs.xml`
- Create: `notacerta/tests/fixtures/invalid_totals.xml`
- Create: `notacerta/tests/fixtures/invalid_cnpj.xml`

**Interfaces:**
- Consumes: parsed `lxml.etree._Element` from schema validator.
- Produces: `RuleResult(rule_id: str, passed: bool, message: str, severity: Severity, xpath: str)`.

- [ ] **Step 1: Write failing tests** — each rule has valid+invalid fixture; parametrized test asserts `passed` matches expectation.
- [ ] **Step 2: Implement `RuleRegistry`** — discovers `@rule` decorated functions; versioned by NT (default v1.60).
- [ ] **Step 3: Implement IBS/CBS rules** — check `vIBS`, `vCBS`, `pIBS`, `pCBS` present; `vIBS = vBC_IBS * pIBS / 100`.
- [ ] **Step 4: Implement totals rules** — `vNF = vProd + vFrete + vSeg + vDesc + vOutro - vDescSubtot`; item `vProd = qCom * vUnCom`.
- [ ] **Step 5: Implement CNPJ alphanumeric rule** — emit/emit fields accept letters in pos 9-12; validate check digits.
- [ ] **Step 6: Implement `RuleEngine.run_all(xml_element)`** — returns list of `RuleResult`.
- [ ] **Step 7: Run tests** — all fixtures pass.
- [ ] **Step 8: Commit** `feat: add business rule engine for NT 2025.002 v1.60`

---

### Task 4: API Endpoints & Report Generator

**Files:**
- Create: `notacerta/src/notacerta/api/routes.py`
- Create: `notacerta/src/notacerta/api/schemas.py`
- Create: `notacerta/src/notacerta/report/generator.py`
- Create: `notacerta/tests/test_api.py`
- Create: `notacerta/tests/test_report_generator.py`

**Interfaces:**
- Consumes: `SchemaValidator`, `RuleEngine`.
- Produces: `POST /validate` → `ValidationResponse(report_id, status, summary, details[])`; `POST /validate/batch` → `BatchResponse(batch_id, status_url)`.

- [ ] **Step 1: Write failing tests** — single validate returns report; batch returns batch_id; webhook called on completion.
- [ ] **Step 2: Implement `ValidationRequest`** — `xml: str` (base64 or raw), `rule_version: str = "1.60"`.
- [ ] **Step 3: Implement `ValidationResponse`** — `report_id`, `overall_status`, `summary`, `details: list[Finding]`.
- [ ] **Step 4: Implement `ReportGenerator`** — Portuguese messages: "Campo vIBS ausente", "Total vNF diverge da soma dos itens (esperado: X, encontrado: Y)".
- [ ] **Step 5: Implement routes** — sync single, async batch with RQ queue.
- [ ] **Step 6: Run tests** — API contracts pass.
- [ ] **Step 7: Commit** `feat: add validation API and Portuguese report generator`

---

### Task 5: Database Models & Rule Versioning

**Files:**
- Create: `notacerta/src/notacerta/db/models.py`
- Create: `notacerta/src/notacerta/db/repository.py`
- Create: `notacerta/alembic/` (migrations)
- Create: `notacerta/tests/test_db.py`

**Interfaces:**
- Consumes: SQLAlchemy async engine.
- Produces: `ValidationReport` (id, xml_hash, rule_version, status, findings_json, created_at), `RuleVersion` (version, xsd_hash, active).

- [ ] **Step 1: Write failing test** — report persisted; duplicate XML returns same report_id.
- [ ] **Step 2: Implement models** — `ValidationReport`, `RuleVersion`, `BatchJob`.
- [ ] **Step 3: Implement repository** — `save_report()`, `get_report()`, `get_by_hash()`.
- [ ] **Step 4: Create Alembic migration** — initial schema.
- [ ] **Step 5: Implement idempotency** — SHA256 of XML as unique key.
- [ ] **Step 6: Run tests** — persistence works.
- [ ] **Step 7: Commit** `feat: add database models and rule versioning`

---

### Task 6: Batch Processing & Webhooks

**Files:**
- Create: `notacerta/src/notacerta/workers/validator_worker.py`
- Create: `notacerta/src/notacerta/webhooks/dispatcher.py`
- Create: `notacerta/tests/test_batch.py`
- Create: `notacerta/tests/test_webhooks.py`

**Interfaces:**
- Consumes: RQ queue, `RuleEngine`, `ReportGenerator`, `Repository`.
- Produces: Background job processes batch; POST to webhook URL with `BatchCompletePayload`.

- [ ] **Step 1: Write failing test** — batch job processes 10 XMLs; webhook called with results.
- [ ] **Step 2: Implement `ValidatorWorker`** — RQ job `process_batch(batch_id, xml_list, webhook_url)`.
- [ ] **Step 3: Implement `WebhookDispatcher`** — retry with exponential backoff (3 attempts); signature header.
- [ ] **Step 4: Add batch status endpoint** — `GET /batch/{batch_id}` returns progress.
- [ ] **Step 5: Run tests** — batch + webhook work.
- [ ] **Step 6: Commit** `feat: add batch processing and webhook callbacks`

---

### Task 7: Observability, Docs, Demo

**Files:**
- Create: `notacerta/src/notacerta/observability.py`
- Create: `notacerta/README.md` (complete)
- Create: `notacerta/CHANGELOG.md`
- Create: `notacerta/scripts/demo.py`
- Modify: `notacerta/docker-compose.yml` (add prometheus, grafana, jaeger)

**Interfaces:**
- Consumes: OpenTelemetry, Prometheus client.
- Produces: `/metrics` endpoint; traces to Jaeger; dashboards.

- [ ] **Step 1: Add OpenTelemetry** — instrument FastAPI, SQLAlchemy, Redis; export to Jaeger.
- [ ] **Step 2: Add Prometheus metrics** — `validation_total`, `validation_duration_seconds`, `rule_failures_total`.
- [ ] **Step 3: Complete README** — problem, architecture, run, API docs, rule versions, limitations.
- [ ] **Step 4: Create demo script** — loads fixtures, calls API, prints reports.
- [ ] **Step 5: Run full test suite** — `pytest -q` all pass.
- [ ] **Step 6: Commit** `feat: add observability, docs, and demo`

---

## Checkpoint: After Task 3 (Core Validation)

- [ ] Schema validator rejects malformed XML
- [ ] All NT 2025.002 v1.60 rules have valid+invalid fixtures passing
- [ ] CI green

## Checkpoint: After Task 6 (Full API)

- [ ] `POST /validate` returns Portuguese report
- [ ] Batch + webhook works end-to-end
- [ ] Idempotency verified
- [ ] Docker compose up runs demo successfully