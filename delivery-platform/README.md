# Delivery Platform — Infrastructure as Code

Infrastructure-as-code and GitOps platform for deploying and operating applications on Kubernetes. Designed for local development with **kind** (no cloud account required), with optional cloud provider support gated behind environment variables.

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                      GitHub Actions CI                          │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌────────────────┐  │
│  │ tofu fmt │  │ tofu     │  │ trivy    │  │ detect-secrets │  │
│  │ validate │  │ plan     │  │ config   │  │ scan           │  │
│  └──────────┘  └──────────┘  └──────────┘  └────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      Terraform (OpenTofu)                       │
│  ┌─────────────────────┐    ┌─────────────────────────────┐   │
│  │ environments/dev    │    │ environments/staging        │   │
│  │  - 1 worker node    │    │  - 2 worker nodes           │   │
│  │  - t3.small         │    │  - t3.medium                │   │
│  └─────────────────────┘    └─────────────────────────────┘   │
│                              │                                 │
│                              ▼                                 │
│  ┌─────────────────────────────────────────────────────────┐  │
│  │ modules/k8s-cluster                                     │  │
│  │  - kind cluster (local) OR cloud cluster stub (EKS/GKE) │  │
│  │  - Namespaces: platform-system, monitoring, argocd      │  │
│  │  - Outputs: kubeconfig, cluster endpoint                │  │
│  └─────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      Kubernetes (kind)                          │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │
│  │ sample-app  │  │observability│  │   ArgoCD    │             │
│  │ (Helm)      │  │   stack     │  │ (GitOps)    │             │
│  └─────────────┘  └─────────────┘  └─────────────┘             │
└─────────────────────────────────────────────────────────────────┘
```

## Quick Start (Local Development)

### Prerequisites

- [OpenTofu](https://opentofu.org/docs/intro/install/) >= 1.9.0
- [Docker](https://docs.docker.com/get-docker/) (for kind)
- [kind](https://kind.sigs.k8s.io/docs/user/quick-start/) >= 0.24.0
- [kubectl](https://kubernetes.io/docs/tasks/tools/) >= 1.29
- [Helm](https://helm.sh/docs/intro/install/) >= 3.15

### 1. Create Local Cluster

```bash
cd delivery-platform/environments/dev
cp terraform.tfvars.example terraform.tfvars
# Edit terraform.tfvars if needed (defaults work for local kind)

tofu init
tofu plan
tofu apply
```

This creates a kind cluster named `delivery-platform-dev` with:
- 1 control-plane node + 1 worker node
- Port mappings for ingress (80, 443)
- Namespaces: `platform-system`, `monitoring`, `argocd`
- Kubeconfig at `~/.kube/config.delivery-platform-dev`

### 2. Verify Cluster

```bash
export KUBECONFIG=~/.kube/config.delivery-platform-dev
kubectl cluster-info
kubectl get nodes
kubectl get namespaces
```

### 3. Deploy Sample Application (Task 2+)

```bash
# After Task 2 (Helm charts) is complete
cd delivery-platform/charts/sample-app
helm install sample-app . -n default --create-namespace \
  -f values-dev.yaml
```

### 4. Deploy Observability Stack (Task 3+)

```bash
# After Task 3 (Observability) is complete
cd delivery-platform/charts/observability
helm install observability . -n monitoring --create-namespace
```

### 5. Access Grafana

```bash
kubectl port-forward -n monitoring svc/grafana 3000:80
# Open http://localhost:3000 (admin/admin)
```

## Environment Configuration

### Development (`environments/dev`)

| Setting | Value |
|---------|-------|
| Cluster Name | `delivery-platform-dev` |
| Worker Nodes | 1 |
| Instance Type | `t3.small` (cloud) |
| Kubernetes | 1.29 |

### Staging (`environments/staging`)

| Setting | Value |
|---------|-------|
| Cluster Name | `delivery-platform-staging` |
| Worker Nodes | 2 |
| Instance Type | `t3.medium` (cloud) |
| Kubernetes | 1.29 |

### Cloud Provider (Optional)

Set `ENABLE_CLOUD_CLUSTER=true` and configure:

```bash
# AWS EKS
export CLOUD_PROVIDER=aws
export AWS_REGION=us-east-1

# GCP GKE
export CLOUD_PROVIDER=gcp
export GCP_PROJECT_ID=my-project

# Azure AKS
export CLOUD_PROVIDER=azure
export AZURE_SUBSCRIPTION_ID=xxxx
```

> **Note:** Cloud cluster creation is a stub. Implement actual provider modules (EKS/GKE/AKS) in `modules/k8s-cluster/main.tf`.

## CI/CD Pipeline

The GitHub Actions workflow (`.github/workflows/ci.yml`) runs on every push/PR:

1. **Lint & Validate** — `tofu fmt -check`, `tofu validate`, `helm lint`, `conftest test`
2. **Terraform Plan** — Generates plans for dev and staging environments
3. **Security Scan** — `trivy config` scan, `detect-secrets` baseline check
4. **Kind E2E** — Creates kind cluster, deploys test workload, verifies connectivity
5. **Notify** — Aggregates results, fails if any job failed

### Running CI Locally

```bash
# Format check
tofu fmt -check -recursive

# Validate all environments
for env in dev staging; do
  cd environments/$env
  tofu init -backend=false
  tofu validate
  cd ../..
done

# Security scan
trivy config --severity HIGH,CRITICAL .
detect-secrets scan --baseline .secrets.baseline .
```

## Project Structure

```
delivery-platform/
├── .terraform-version          # OpenTofu version pin
├── main.tf                     # Root module, providers, common variables
├── .env.example                # Environment variables template
├── .github/workflows/ci.yml    # CI pipeline
├── modules/
│   └── k8s-cluster/           # Reusable cluster module
│       ├── main.tf            # kind/cloud cluster + namespaces
│       ├── variables.tf       # Module inputs with validation
│       └── outputs.tf         # Module outputs
├── environments/
│   ├── dev/                   # Development environment
│   │   ├── main.tf            # Module invocation
│   │   └── terraform.tfvars.example
│   └── staging/               # Staging environment
│       ├── main.tf
│       └── terraform.tfvars.example
├── charts/                    # Helm charts (Task 2+)
│   ├── sample-app/
│   └── observability/
├── policies/                  # OPA policies (Task 4+)
├── argocd/                    # ArgoCD Applications (Task 4+)
├── tests/                     # E2E and policy tests
└── docs/adr/                  # Architecture Decision Records
```

## Security

- **No secrets in git** — Only `.example` files committed
- **Secrets management** — Use SOPS/age or external secret manager (Vault, AWS Secrets Manager)
- **Pipeline gates** — `detect-secrets` and `trivy` fail CI on real credentials
- **Image policy** — OPA policy denies `latest` tag (Task 4)
- **Resource limits** — OPA policy requires requests/limits on all containers (Task 4)

## Testing

```bash
# Terraform idempotency (run twice, second should show no changes)
cd environments/dev
tofu plan
tofu apply
tofu plan  # Should show: "No changes. Infrastructure is up-to-date."

# Kind cluster
kind create cluster --name test-cluster
kind delete cluster --name test-cluster

# Helm chart rendering
helm template test charts/sample-app -f charts/sample-app/values-dev.yaml
```

## Cleanup

```bash
# Destroy Terraform resources
cd environments/dev
tofu destroy

# Delete kind cluster
kind delete cluster --name delivery-platform-dev

# Remove kubeconfig
rm ~/.kube/config.delivery-platform-dev
```

## Roadmap

- [ ] Task 2: Helm charts for sample applications
- [ ] Task 3: Observability stack (OTel, Prometheus, Grafana, Loki, Tempo)
- [ ] Task 4: ArgoCD GitOps + OPA policies
- [ ] Task 5: E2E deployment script, ADR-005, complete README

## References

- [OpenTofu Documentation](https://opentofu.org/docs/)
- [kind User Guide](https://kind.sigs.k8s.io/docs/user/)
- [Kubernetes Provider](https://registry.terraform.io/providers/hashicorp/kubernetes/latest/docs)
- [Helm Provider](https://registry.terraform.io/providers/hashicorp/helm/latest/docs)
- [OPA Policy Language](https://www.openpolicyagent.org/docs/latest/policy-language/)

## License

MIT License — see LICENSE file for details.