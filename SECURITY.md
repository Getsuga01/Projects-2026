# Security Policy

## Supported Versions

This portfolio demonstrates architectural patterns and is not a production service. Security issues in the demonstrated patterns should be reported for educational purposes.

| Project | Version | Supported |
|---------|---------|-----------|
| order-orchestration (Java) | main | ✅ |
| api-gateway-platform (.NET) | main | ✅ |
| rag-assistant (Python) | main | ✅ |
| telemetry-pipeline (Go) | main | ✅ |
| delivery-platform (Terraform) | main | ✅ |

## Reporting a Vulnerability

**Please do not report security vulnerabilities through public GitHub issues.**

Instead, please report them via:

1. **GitHub Security Advisories** (preferred): Use the "Security" tab → "Report a vulnerability"
2. **Email**: security@portfolio.example.com (replace with actual contact)

### What to Include

- Project name and component affected
- Description of the vulnerability
- Steps to reproduce
- Potential impact
- Suggested fix (if any)
- Your contact information

### Response Timeline

- **Acknowledgment**: Within 48 hours
- **Initial Assessment**: Within 5 business days
- **Fix Timeline**: Depends on severity (Critical: 7 days, High: 14 days, Medium: 30 days, Low: 90 days)
- **Disclosure**: Coordinated disclosure after fix is deployed

## Security Best Practices Demonstrated

### Authentication & Authorization
- JWT with short expiry + refresh token rotation (P2)
- API Key authentication with scope-based authorization (P2)
- OAuth2/OIDC integration ready (P2)

### Input Validation & Sanitization
- Prompt injection detection (P3)
- PII detection and redaction (P3)
- Schema validation on all API endpoints (all projects)
- SQL injection prevention via parameterized queries/ORMs

### Secrets Management
- No secrets in source code
- `.env.example` files only
- SOPS/age for encrypted secrets in IaC (P5)
- External secret stores recommended for production

### Supply Chain Security
- Dependency scanning in CI (OWASP Dependency Check, `dotnet list package --vulnerable`, `pip-audit`, `govulncheck`, `trivy`)
- SBOM generation ready
- Signed commits recommended
- Dependabot automated updates

### Network Security
- TLS termination at ingress (P5)
- mTLS between services ready (P5)
- Network policies for Kubernetes (P5)
- Rate limiting and circuit breakers (P2, P4)

### Observability & Auditing
- Distributed tracing with W3C TraceContext (all projects)
- Structured JSON logging with correlation IDs
- Audit trails for state-changing operations
- Security event alerting

## Threat Models

Each project includes a STRIDE-based threat model in `/docs/threat-model.md` (where applicable):
- **P1**: Saga compensation failures, event replay attacks
- **P2**: Token theft, rate limit bypass, downstream SSRF
- **P3**: Prompt injection, data exfiltration, model poisoning
- **P4**: Event injection, buffer exhaustion, alert fatigue
- **P5**: Cluster compromise, supply chain attacks, secret leakage

## Compliance References

- OWASP Top 10 2021
- OWASP Top 10 for LLMs 2025 (P3)
- NIST Cybersecurity Framework
- CIS Kubernetes Benchmarks (P5)
- GDPR/LGPD data protection principles

## Contact

For security questions or responsible disclosure coordination:
- GitHub Security Advisories (preferred)
- Repository owner: @Getsuga01