# Delivery and Observability Platform (IaC) — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build infrastructure-as-code and GitOps for platform delivery that proves platform-engineering thinking: Terraform/OpenTofu modules for dev/staging environments, Kubernetes manifests + Helm charts, ArgoCD-ready sync (kind/minikube local), OpenTelemetry Collector + Prometheus + Grafana + Loki/Tempo stack, OPA policy-as-code, and CI/CD pipeline with policy checks. No real cloud spend required — local cluster with kind/minikube.

**Architecture:** Terraform modules (VPC-equivalent namespace, Kubernetes cluster via kind, Postgres Helm release, observability Helm stack). Helm charts for sample apps (P1/P2/P3/P4 stubs). ArgoCD Application manifests (or kubectl apply CI). OPA policies for resource limits, image restrictions, namespace labels. GitHub Actions workflow: plan → apply (staging) → policy check → destroy.

**Tech Stack:** Terraform/OpenTofu, Kubernetes, Helm, kind (or minikube), ArgoCD (manifests), OpenTelemetry Collector, Prometheus, Grafana, Loki, Tempo, OPA (Conftest), kubeconftest, GitHub Actions, bash.

**Spec:** docs/superpowers/specs/2026-12-12-portfolio-senior-design.md (section P5)

## Global Constraints
- No cloud provider account required by default — kind/minikube local cluster only; optional cloud module gated behind env var.
- No secrets in git; `terraform.tfvars.example` and `.env.example` only; secrets via SOPS/age or env.
- One ADR per significant decision; ADR-005 covers self-managed observability stack vs managed service.
- CI: `tofu fmt -check`, `tofu validate`, `helm lint`, `conftest test` (OPA policies), `kubeconftest`, `kind create cluster` + `helm install` e2e, `trivy` config scan.
- All infrastructure defined as code; no manual console clicks documented as procedure.

## Review Focus
1. `tofu plan` must produce zero unplanned changes on second run (idempotent).
2. OPA policy must reject a Deployment without resource limits and without `app.kubernetes.io/name` label.
3. Observability stack (OTel collector → Prometheus/Grafana/Loki/Tempo) must scrape a sample app and show traces.
4. Helm chart must support dev/staging value overrides (replica count, image tag, resources).
5. Secrets never committed; pipeline fails if `*.tfvars` or `.env` contains real values (detect-secrets/trivy).

---

### Task 1: Scaffold repository, Terraform modules, and CI

**Files:**
- Create: `delivery-platform/.terraform-version`
- Create: `delivery-platform/main.tf`
- Create: `delivery-platform/modules/k8s-cluster/main.tf`
- Create: `delivery-platform/modules/k8s-cluster/variables.tf`
- Create: `delivery-platform/modules/k8s-cluster/outputs.tf`
- Create: `delivery-platform/environments/dev/main.tf`
- Create: `delivery-platform/environments/dev/terraform.tfvars.example`
- Create: `delivery-platform/environments/staging/main.tf`
- Create: `delivery-platform/environments/staging/terraform.tfvars.example`
- Create: `delivery-platform/.github/workflows/ci.yml`
- Create: `delivery-platform/.env.example`
- Create: `delivery-platform/README.md`

**Interfaces:**
- Consumes: nothing (repo root).
- Produces: `tofu init && tofu plan` in env/dev and env/staging succeeds; `kind create cluster` works locally.

- [ ] **Step 1: Create Terraform structure** — `required_providers` (kubernetes, helm, null, random); backend local.
- [ ] **Step 2: Implement `modules/k8s-cluster`** — creates kind cluster config (local) or cloud cluster stub; outputs kubeconfig path, cluster endpoint.
- [ ] **Step 3: Implement `environments/dev` and `environments/staging`** — module calls with different instance sizes/replicas; `terraform.tfvars.example` only.
- [ ] **Step 4: Create CI workflow** — `tofu fmt -check`, `tofu init`, `tofu validate`, `tofu plan -out=tfplan` for dev and staging, `trivy config`, `detect-secrets`.
- [ ] **Step 5: Verify `tofu plan`** is idempotent (second run: no changes).
- [ ] **Step 6: Commit** `feat: scaffold Terraform platform repo and CI`

---

### Task 2: Helm charts for sample applications

**Files:**
- Create: `delivery-platform/charts/sample-app/Chart.yaml`
- Create: `delivery-platform/charts/sample-app/values.yaml`
- Create: `delivery-platform/charts/sample-app/values-dev.yaml`
- Create: `delivery-platform/charts/sample-app/values-staging.yaml`
- Create: `delivery-platform/charts/sample-app/templates/deployment.yaml`
- Create: `delivery-platform/charts/sample-app/templates/service.yaml`
- Create: `delivery-platform/charts/sample-app/templates/ingress.yaml`
- Create: `delivery-platform/charts/sample-app/templates/hpa.yaml`
- Create: `delivery-platform/charts/sample-app/tests/chart-test.sh`

**Interfaces:**
- Consumes: values overrides per environment.
- Produces: renderable Helm chart for a sample app; `helm install --dry-run` succeeds for dev and staging values.

- [ ] **Step 1: Create `Chart.yaml`** — apiVersion v2, name sample-app, version 0.1.0.
- [ ] **Step 2: Implement `values.yaml`** — defaults: replicaCount 1, image, resources (requests/limits), service port, ingress enabled false.
- [ ] **Step 3: Implement `values-dev.yaml` / `values-staging.yaml`** — dev: 1 replica, small resources; staging: 2 replicas, larger resources, ingress enabled.
- [ ] **Step 4: Implement templates** — Deployment with `app.kubernetes.io/name` label and resource limits (required by OPA policy later); Service; optional Ingress; HPA.
- [ ] **Step 5: Add `helm lint` and `helm install --dry-run`** for both value sets.
- [ ] **Step 6: Commit** `feat: Helm sample-app chart with dev/staging values`

---

### Task 3: Observability stack (OpenTelemetry Collector + Prometheus + Grafana + Loki/Tempo)

**Files:**
- Create: `delivery-platform/charts/observability/Chart.yaml`
- Create: `delivery-platform/charts/observability/values.yaml`
- Create: `delivery-platform/charts/observability/templates/opentelemetry-collector.yaml`
- Create: `delivery-platform/charts/observability/templates/prometheus.yaml`
- Create: `delivery-platform/charts/observability/templates/grafana.yaml`
- Create: `delivery-platform/charts/observability/templates/loki.yaml`
- Create: `delivery-platform/charts/observability/templates/tempo.yaml`
- Create: `delivery-platform/conf/otel-collector-config.yaml`
- Create: `delivery-platform/tests/observability/smoke-test.sh`

**Interfaces:**
- Consumes: sample app metrics/traces.
- Produces: Grafana dashboards (provisioned), Prometheus targets, Tempo traces, Loki logs; smoke test asserts `/metrics` and trace export.

- [ ] **Step 1: Create observability umbrella chart** — subcharts or standalone templates for OTel collector, Prometheus, Grafana, Loki, Tempo.
- [ ] **Step 2: Implement `otel-collector-config.yaml`** — receivers (otlp, prometheus), processors (batch, memory_limiter), exporters (otlp to tempo, prometheus remote write, loki).
- [ ] **Step 3: Implement manifests** — Deployments + Services + ServiceMonitors + PodMonitors; Grafana dashboard provisioning with sample dashboard JSON.
- [ ] **Step 4: Implement smoke test** — deploy sample app + observability stack in kind, generate traffic, assert Prometheus target up and Tempo has traces.
- [ ] **Step 5: Commit** `feat: observability Helm stack with OTel collector`

---

### Task 4: ArgoCD GitOps manifests and OPA policy-as-code

**Files:**
- Create: `delivery-platform/argocd/applications/sample-app-dev.yaml`
- Create: `delivery-platform/argocd/applications/sample-app-staging.yaml`
- Create: `delivery-platform/argocd/applications/observability.yaml`
- Create: `delivery-platform/policies/require-limits.rego`
- Create: `delivery-platform/policies/require-labels.rego`
- Create: `delivery-platform/policies/deny-latest-tag.rego`
- Create: `delivery-platform/tests/policy/conftest-test.yaml`
- Create: `delivery-platform/tests/policy/policy-test.sh`

**Interfaces:**
- Consumes: Helm chart versions and values per environment.
- Produces: ArgoCD Application resources (or kubectl-apply equivalents); OPA policies evaluated in CI against rendered manifests.

- [ ] **Step 1: Create ArgoCD Application manifests** — sync sample-app and observability to dev/staging namespaces; sync policy automated, prune self.
- [ ] **Step 2: Implement OPA Rego policies** — `require-limits` (containers must have requests/limits), `require-labels` (must have `app.kubernetes.io/name` and `app.kubernetes.io/version`), `deny-latest-tag` (image tag cannot be `latest`).
- [ ] **Step 3: Implement CI policy check** — `conftest test` on rendered Helm manifests; fail on policy violation.
- [ ] **Step 4: Add `kubeconftest`** — validate against kind cluster (dry-run or real).
- [ ] **Step 5: Commit** `feat: ArgoCD GitOps and OPA policies`

---

### Task 5: E2E local cluster, ADR, and README completion

**Files:**
- Create: `delivery-platform/tests/e2e/deploy-stack.sh`
- Create: `delivery-platform/docs/adr/ADR-005-self-managed-vs-managed-observability.md`
- Modify: `delivery-platform/README.md` — run/tofu/helm/k8s commands, port-forward, dashboards URLs, cleanup.

**Interfaces:**
- Consumes: kind cluster + all charts.
- Produces: one-command `make up` (or script) that creates cluster, applies Terraform k8s config, installs Helm charts, deploys ArgoCD apps, and verifies health.

- [ ] **Step 1: Implement `deploy-stack.sh`** — `kind create cluster`, `helm install` observability + sample-app, `kubectl apply` ArgoCD apps, wait for rollout, smoke-test endpoints.
- [ ] **Step 2: Run e2e in kind** — verify sample-app reachable, Prometheus scraping, Grafana accessible, Tempo traces present.
- [ ] **Step 3: Write ADR-005** — self-managed observability (OTel/Prometheus/Grafana/Loki/Tempo in-cluster) vs managed service (Datadog/New Relic/Cloud Managed); chosen: self-managed for portfolio evidence of platform skills, note cost/ops trade-off.
- [ ] **Step 4: Complete README** — architecture diagram (text), how to bring up local cluster, how to add a new app, policy examples, cleanup (`kind delete cluster`), limitations, roadmap.
- [ ] **Step 5: Commit** `feat: e2e local cluster, ADR-005, and README`
