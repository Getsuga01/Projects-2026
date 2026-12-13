# Contributing Guide

Thank you for considering contributing to this portfolio! This guide will help you get started.

## Quick Links

- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Security Policy](SECURITY.md)
- [Issue Templates](.github/ISSUE_TEMPLATE/)
- [Pull Request Template](.github/PULL_REQUEST_TEMPLATE.md)

## Getting Started

### Prerequisites

| Tool | Version | Projects |
|------|---------|----------|
| Git | 2.40+ | All |
| Docker | 24+ | All |
| Docker Compose | v2+ | All |
| Java | 21 (Temurin) | order-orchestration |
| Maven | 3.9+ | order-orchestration |
| .NET SDK | 9.0 | api-gateway-platform |
| Python | 3.11+ | rag-assistant |
| Go | 1.23+ | telemetry-pipeline |
| Terraform/OpenTofu | 1.9+ | delivery-platform |
| Helm | 3.13+ | delivery-platform |
| kind | 0.23+ | delivery-platform |
| kubectl | 1.28+ | delivery-platform |

### Environment Setup

```bash
# Clone the repository
git clone https://github.com/Getsuga01/portfolio-senior-2026.git
cd portfolio-senior-2026

# Verify all tools
./scripts/verify-env.sh  # if available
```

## Development Workflow

### 1. Create a Branch

```bash
git checkout main
git pull origin main
git checkout -b feat/your-feature-name
# or
git checkout -b fix/your-bug-fix
```

Branch naming convention:
- `feat/<short-description>` - New features
- `fix/<short-description>` - Bug fixes
- `docs/<short-description>` - Documentation only
- `refactor/<short-description>` - Refactoring
- `test/<short-description>` - Tests only
- `chore/<short-description>` - Maintenance

### 2. Make Changes

Follow the project-specific guidelines:

#### Java (order-orchestration)
```bash
cd order-orchestration
mvn spotless:apply       # Format code
mvn test                 # Run tests
mvn verify               # Full build + tests + checks
```

#### .NET (api-gateway-platform)
```bash
cd api-gateway-platform
dotnet format            # Format code
dotnet build             # Build
dotnet test              # Run tests
```

#### Python (rag-assistant)
```bash
cd rag-assistant
ruff check --fix .       # Lint + fix
ruff format .            # Format
mypy .                   # Type check
pytest                   # Run tests
```

#### Go (telemetry-pipeline)
```bash
cd telemetry-pipeline
go fmt ./...             # Format
go vet ./...             # Vet
go test ./...            # Run tests
golangci-lint run        # Lint (if installed)
```

#### Terraform/Helm (delivery-platform)
```bash
cd delivery-platform
tofu fmt -recursive      # Format
tofu validate            # Validate
helm lint charts/*       # Lint charts
conftest test .          # Policy check
```

### 3. Commit Guidelines

Follow [Conventional Commits](https://www.conventionalcommits.org/):

```
<type>(<scope>): <subject>

<body>

<footer>
```

Types:
- `feat` - New feature
- `fix` - Bug fix
- `docs` - Documentation
- `refactor` - Refactoring
- `test` - Tests
- `chore` - Maintenance
- `perf` - Performance
- `security` - Security fix

Examples:
```
feat(order): add idempotency key validation
fix(api): handle expired JWT gracefully
docs(rag): update evaluation API docs
refactor(telemetry): simplify window manager
test(delivery): add OPA policy test fixtures
chore(deps): update spring-boot to 3.4.1
```

### 4. Push and Create PR

```bash
git push origin your-branch-name
# Then create PR on GitHub using the PR template
```

## Code Quality Standards

### General
- **No warnings** in CI builds
- **All tests pass** before merge
- **Coverage** maintained or improved
- **No secrets** in code (use `.env.example`)

### Java
- Google Java Format (via Spotless)
- ArchUnit architecture tests
- Nullability annotations
- No raw types

### .NET
- `dotnet format` style
- Nullable reference types enabled
- Analyzers: `Microsoft.CodeAnalysis.NetAnalyzers`, `SonarAnalyzer.CSharp`

### Python
- Ruff (lint + format)
- MyPy strict mode
- Type hints on all public APIs
- Google-style docstrings

### Go
- `gofmt` / `goimports`
- `golangci-lint` with recommended rules
- Errors as values, no panic in library code
- Context propagation

### Terraform/Helm
- `tofu fmt` / `helm lint`
- OPA policies pass (`conftest test`)
- Module composition over copy-paste
- Outputs for all consumed values

## Testing Requirements

| Test Type | Required | Notes |
|-----------|----------|-------|
| Unit | ✅ | All new code |
| Integration | ✅ | API contracts, database |
| Contract | ✅ | OpenAPI, gRPC, async APIs |
| E2E | ⚠️ | Critical paths only |
| Performance | ⚠️ | k6 for P4, load tests for P1/P2 |
| Security | ✅ | SAST/DAST in CI |

### Test Commands

```bash
# Java
mvn test                    # Unit
mvn verify -Pintegration    # Integration

# .NET
dotnet test                 # All

# Python
pytest                      # All
pytest -m integration       # Integration only

# Go
go test ./...               # All
go test -tags=integration ./...  # Integration

# Terraform/Helm
tofu test                   # If using terraform test
helm unittest charts/*      # If using helm-unittest
conftest test .             # Policy
```

## Pull Request Process

1. **Fill the PR template completely**
2. **All CI checks must pass**
3. **At least 1 approval required** (CODEOWNERS)
4. **No unresolved conversations**
4. **Branch up to date with main**
5. **Squash and merge** (preferred) or rebase merge

### PR Size Guidelines

- **Small**: < 200 lines changed (ideal)
- **Medium**: 200-500 lines (needs careful review)
- **Large**: > 500 lines (split into multiple PRs)

## Release Process

This portfolio uses [GitHub Releases](https://github.com/Getsuga01/portfolio-senior-2026/releases) with semantic versioning per project.

### Versioning

Each project has independent versioning:
- `order-orchestration/v1.x.x`
- `api-gateway-platform/v1.x.x`
- `rag-assistant/v1.x.x`
- `telemetry-pipeline/v1.x.x`
- `delivery-platform/v1.x.x`

### Release Steps

1. Update version in project files
2. Update CHANGELOG.md
3. Create Git tag: `project/v1.2.3`
4. GitHub Actions builds and publishes artifacts
5. Release notes generated from PRs

## Architecture Decisions

Significant architectural decisions are documented as **ADRs** (Architecture Decision Records) in each project's `docs/adr/` directory.

### ADR Template

```markdown
# ADR-XXX: Title

## Status
Proposed | Accepted | Deprecated | Superseded by ADR-YYY

## Context
What problem are we solving? What constraints exist?

## Decision
What we chose - be specific.

## Rationale
Why - tie to requirements and constraints.

## Trade-offs
What we're giving up - be honest.

## Consequences
- Positive: Benefits we gain
- Negative: Costs/risks we accept
- Mitigation: How to address negatives

## Revisit Trigger
When to reconsider this decision.
```

## Getting Help

- **Questions**: Open a [Discussion](https://github.com/Getsuga01/portfolio-senior-2026/discussions)
- **Bugs**: Use the [Bug Report template](.github/ISSUE_TEMPLATE/bug_report.yml)
- **Features**: Use the [Feature Request template](.github/ISSUE_TEMPLATE/feature_request.yml)
- **Security**: See [SECURITY.md](SECURITY.md)

## Recognition

Contributors will be recognized in:
- GitHub Contributors graph
- Release notes
- Project README acknowledgments

---

**Welcome to the portfolio!** Your contributions help demonstrate senior-level engineering practices across multiple technology stacks.