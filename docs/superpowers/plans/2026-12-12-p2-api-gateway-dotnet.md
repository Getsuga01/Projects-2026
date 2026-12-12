# API Gateway Platform (.NET) — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a secure API management gateway in .NET that proves API-as-product decisions: authentication/authorization by contract, rate limiting, OpenAPI contract publishing, retry/circuit breaker, structured logging + OpenTelemetry, and health checks.

**Architecture:** ASP.NET Core Minimal APIs as gateway facade; MediatR for CQRS-light command/query separation; OIDC/OpenID Connect for auth; Polly for resilience; Serilog + OpenTelemetry; contract tests verify OpenAPI shape; API versioning via route prefix.

**Tech Stack:** .NET 9/10, ASP.NET Core Minimal APIs, MediatR, OpenAPI/Swagger (Swashbuckle or Microsoft.OpenApi), ASP.NET Core Identity / OpenID Connect, Polly, Serilog, OpenTelemetry .NET, xUnit, Testcontainers (or Testcontainers.NET), Docker Compose, GitHub Actions.

**Spec:** docs/superpowers/specs/2026-12-12-portfolio-senior-design.md (section P2)

## Global Constraints
- .NET 9 LTS minimum (or .NET 10 if available).
- No frontend; API-first with OpenAPI published at `/openapi.json` and Swagger UI.
- Docker Compose brings up gateway + mock identity server + Redis (rate limiting) + Jaeger/Zipkin.
- No secrets in git; `appsettings.Development.json` and `.env.example` only.
- One ADR per significant decision; ADR-002 covers opaque JWT vs signed JWT.
- CI: dotnet format, build, unit + contract tests, dependency scan (dotnet list package --vulnerable), image build.

## Review Focus
1. Same API key/client must be rate-limited independently per client ID.
2. Expired or tampered JWT must return 401 without calling downstream.
3. Downstream service failure triggers Polly fallback, not 500 cascade.
4. OpenAPI contract published must match actual endpoints (contract test fails on drift).
5. Every request carries a trace ID propagated to downstream calls.

---

### Task 1: Scaffold .NET solution, Docker Compose, and CI

**Files:**
- Create: `api-gateway-platform/api-gateway.sln`
- Create: `api-gateway-platform/src/ApiGateway/ApiGateway.csproj`
- Create: `api-gateway-platform/src/ApiGateway/Program.cs`
- Create: `api-gateway-platform/src/ApiGateway/appsettings.json`
- Create: `api-gateway-platform/docker-compose.yml`
- Create: `api-gateway-platform/.github/workflows/ci.yml`
- Create: `api-gateway-platform/.env.example`
- Create: `api-gateway-platform/README.md`

**Interfaces:**
- Consumes: nothing (solution root).
- Produces: `dotnet run` starts gateway on port 5000; `docker compose up` starts gateway, mock identity, Redis, Jaeger.

- [ ] **Step 1: Create .NET solution** with `ApiGateway` project referencing `Swashbuckle.AspNetCore`, `MediatR`, `Polly`, `Serilog.AspNetCore`, `OpenTelemetry.Extensions.Hosting`, `OpenTelemetry.Instrumentation.AspNetCore`, `Microsoft.AspNetCore.Authentication.JwtBearer`, `Microsoft.AspNetCore.OpenApi`.
- [ ] **Step 2: Create `docker-compose.yml`** with gateway, mock identity server (Keycloak-lite or stub), Redis, Jaeger.
- [ ] **Step 3: Create CI workflow** on push/PR: `dotnet format --verify`, `dotnet build`, `dotnet test`, `dotnet list package --vulnerable`, `docker compose up --abort-on-container-exit`.
- [ ] **Step 4: Verify `docker compose up`** and `GET /health` returns healthy.
- [ ] **Step 5: Commit** `feat: scaffold .NET API gateway solution`

---

### Task 2: Authentication and authorization middleware

**Files:**
- Create: `api-gateway-platform/src/ApiGateway/Auth/JwtBearerConfig.cs`
- Create: `api-gateway-platform/src/ApiGateway/Auth/ClientIdentity.cs`
- Create: `api-gateway-platform/src/ApiGateway/Auth/RequireClientPolicy.cs`
- Create: `api-gateway-platform/src/ApiGateway/Auth/ApiKeyAuthHandler.cs`
- Create: `api-gateway-platform/test/ApiGateway.Tests/Auth/JwtBearerConfigTest.cs`
- Create: `api-gateway-platform/test/ApiGateway.Tests/Auth/ApiKeyAuthHandlerTest.cs`

**Interfaces:**
- Consumes: JWT Bearer token or `X-Api-Key` header.
- Produces: authenticated `ClaimsPrincipal` with `client_id`; 401 for invalid/expired tokens.

- [ ] **Step 1: Write failing test** — request with expired JWT returns 401; request with valid JWT and `X-Api-Key` returns 200.

```csharp
[Fact]
async Task ExpiredToken_returns401() {
    var client = factory.CreateClient();
    client.DefaultRequestHeaders.Authorization = new("Bearer", expiredToken);
    var res = await client.GetAsync("/api/v1/products");
    Assert.Equal(HttpStatusCode.Unauthorized, res.StatusCode);
}
```

- [ ] **Step 2: Run test to verify it fails.**
- [ ] **Step 3: Implement `JwtBearerConfig`** — validate issuer, audience, signing key, lifetime; require `scope` claim for write endpoints.
- [ ] **Step 4: Implement `ApiKeyAuthHandler`** — scheme `ApiKey`, validates `X-Api-Key` against in-memory/Redis store, maps to client identity.
- [ ] **Step 5: Implement `RequireClientPolicy`** — policy ensuring `client_id` claim present.
- [ ] **Step 6: Run tests to verify they pass.**
- [ ] **Step 7: Commit** `feat: JWT and API key authentication`

---

### Task 3: Rate limiting per client and Polly resilience

**Files:**
- Create: `api-gateway-platform/src/ApiGateway/Middleware/RateLimitingMiddleware.cs`
- Create: `api-gateway-platform/src/ApiGateway/Polly/ResiliencePipelines.cs`
- Create: `api-gateway-platform/src/ApiGateway/Services/DownstreamClient.cs`
- Create: `api-gateway-platform/test/ApiGateway.Tests/Middleware/RateLimitingMiddlewareTest.cs`
- Create: `api-gateway-platform/test/ApiGateway.Tests/Polly/ResiliencePipelinesTest.cs`

**Interfaces:**
- Consumes: `client_id` from auth; downstream `HttpClient`.
- Produces: 429 when client exceeds limit; fallback response when downstream fails after retries.

- [ ] **Step 1: Write failing test** — same client makes N+1 requests within window, expects 429 on N+1; different client unaffected.

```csharp
[Fact]
async Task RateLimit_isPerClient() {
    // client A: limit requests
    // client B: still allowed
}
```

- [ ] **Step 2: Run test to verify it fails.**
- [ ] **Step 3: Implement `RateLimitingMiddleware`** — sliding-window counter in Redis keyed by `client_id` + endpoint; `Retry-After` header on 429.
- [ ] **Step 4: Implement `ResiliencePipelines`** — Polly retry (3x with jitter) + circuit breaker (open after 5 failures, 30s timeout) + fallback static response.
- [ ] **Step 5: Implement `DownstreamClient`** — typed `HttpClient` with resilience pipeline and trace-id propagation.
- [ ] **Step 6: Run tests to verify they pass.**
- [ ] **Step 7: Commit** `feat: per-client rate limiting and Polly resilience`

---

### Task 4: OpenAPI contract publishing and versioned endpoints

**Files:**
- Create: `api-gateway-platform/src/ApiGateway/Endpoints/ProductsEndpoints.cs`
- Create: `api-gateway-platform/src/ApiGateway/Endpoints/OrdersEndpoints.cs`
- Create: `api-gateway-platform/src/ApiGateway/OpenApi/ContractTestFixture.cs`
- Create: `api-gateway-platform/test/ApiGateway.Tests/Contract/OpenApiContractTest.cs`
- Create: `api-gateway-platform/docs/adr/ADR-002-opaque-vs-signed-jwt.md`
- Modify: `api-gateway-platform/README.md`

**Interfaces:**
- Consumes: nothing external.
- Produces: `GET /openapi.json`, `/swagger-ui`; versioned endpoints `/api/v1/products`, `/api/v2/products`.

- [ ] **Step 1: Write failing test** — `OpenApiContractTest` asserts `/openapi.json` contains `/api/v1/products` GET and POST with correct parameters and responses; fails if endpoint missing.

```csharp
[Fact]
void OpenApi_containsProductsEndpoint() {
    var doc = await FetchOpenApi();
    Assert.True(doc.Paths.ContainsKey("/api/v1/products"));
    Assert.True(doc.Paths["/api/v1/products"].Operations.ContainsKey(OperationType.Get));
}
```

- [ ] **Step 2: Run test to verify it fails.**
- [ ] **Step 3: Implement `ProductsEndpoints`** — minimal API GET/POST with validation, OpenAPI metadata (`WithOpenApi`), versioned route.
- [ ] **Step 4: Implement `OrdersEndpoints`** — same pattern.
- [ ] **Step 5: Configure Swagger/OpenAPI** in `Program.cs` with document name `v1`, `v2`.
- [ ] **Step 6: Write ADR-002** — opaque JWT (revocable, DB lookup) vs signed JWT (self-contained, stateless); chosen: signed JWT with short expiry + refresh token for gateway scale.
- [ ] **Step 7: Run tests to verify they pass.**
- [ ] **Step 8: Commit** `feat: versioned OpenAPI endpoints and ADR-002`

---

### Task 5: Structured logging, OpenTelemetry, health checks

**Files:**
- Create: `api-gateway-platform/src/ApiGateway/Observability/TelemetryConfig.cs`
- Create: `api-gateway-platform/src/ApiGateway/Observability/RequestEnricher.cs`
- Create: `api-gateway-platform/src/ApiGateway/Health/GatewayHealthCheck.cs`
- Create: `api-gateway-platform/test/ApiGateway.Tests/Observability/TelemetryTest.cs`
- Create: `api-gateway-platform/test/ApiGateway.Tests/Health/HealthCheckTest.cs`
- Modify: `api-gateway-platform/README.md` — run/test/observe instructions, Jaeger URL.

**Interfaces:**
- Consumes: incoming requests.
- Produces: structured JSON logs with traceId/spanId/clientId; traces to Jaeger; `/health` and `/health/ready` endpoints.

- [ ] **Step 1: Write failing test** — `TelemetryTest` posts a request and asserts a span with `http.route` and `client.id` exists in Jaeger; `HealthCheckTest` asserts `/health/ready` fails when Redis is down.

```csharp
[Fact]
async Task Request_emitsTraceWithClientId() {
    var client = factory.CreateClient();
    await client.GetAsync("/api/v1/products");
    var traces = await jaeger.QueryTraces(service: "api-gateway");
    Assert.NotEmpty(traces);
}
```

- [ ] **Step 2: Run test to verify it fails.**
- [ ] **Step 3: Implement `TelemetryConfig`** — OpenTelemetry ASP.NET Core + HttpClient instrumentation, exporter to Jaeger/OTLP, service name `api-gateway`.
- [ ] **Step 4: Implement `RequestEnricher`** — Serilog enricher adding `TraceId`, `SpanId`, `ClientId` to log context.
- [ ] **Step 5: Implement `GatewayHealthCheck`** — checks Redis connectivity and downstream mock identity; registers `/health` and `/health/ready`.
- [ ] **Step 6: Run tests to verify they pass.**
- [ ] **Step 7: Commit** `feat: observability and health checks`
