---
tags: [skills, seguranca, security]
---

# 🔒 Segurança

Voltar para [[00-Home|Home]] · [[01-Skills/Categorias|Categorias]]

## Auditoria e testing ofensivo

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| security-audit | 🔴 | Workflow completo: web, API, pentest, hardening | Auditar sistema |
| web-security-testing | 🔴 | OWASP Top 10: injection, XSS, auth, access control | Testar web app |
| api-security-testing | 🟡 | Auth, rate limit, input validation em REST/GraphQL | Testar API |
| ffuf-claude-skill | ⚪ | Web fuzzing com ffuf | Enumerar endpoints |
| protocol-reverse-engineering | ⚪ | Capturar/analisar/documentar protocolos | Pesquisa de protocolo |
| audit-context-building | 🟡 | Análise ultra-granular linha a linha antes de achar bugs | Vulnerabilidade profunda |
| laravel-security-audit | ⚪ | Auditoria de segurança específica Laravel | App Laravel |
| solidity-security | 🟡 | Segurança de smart contracts Solidity | Smart contracts |

## Threat modeling e requisitos

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| threat-modeling-expert | 🔴 | STRIDE, PASTA, attack trees, secure-by-design | Review de arquitetura |
| threat-mitigation-mapping | 🟡 | Mapear ameaças → controles e priorizar | Plano de remediação |
| stride-analysis-patterns | 🟡 | Metodologia STRIDE passo a passo | Sessão de threat model |
| security-requirement-extraction | 🟡 | Derivar requisitos de segurança do threat model | Security stories |
| security-bluebook-builder | 🟡 | Política de segurança mínima coerente (MUST/SHOULD) | Política de app sensível |

## Supply chain e dependências

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| security-scanning-security-dependencies | 🔴 | Scanner de deps, SBOM, supply chain | Escanear projeto |
| bumblebee | 🟡 | Scan de pacotes/extensions/MCPs comprometidos (macOS/Linux) | Supply chain local |
| skill-scanner | 🟡 | Scan de agent skills antes de adotar | Antes instalar skill |
| skill-audit | 🟡 | Scanner pré-instalação: 7,5% das skills são maliciosas | Antes confiar em skill |
| audit-skills | 🟡 | Auditoria estática não-intrusiva de skills/bundles | Auditar skills |

## CI/CD e agentes

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| gha-security-review | 🔴 | Vulnerabilidades exploráveis em GitHub Actions | Workflows CI |
| agentic-actions-auditor | 🟡 | Vetores de ataque onde input controlado atinge agentes em CI | Actions com IA |
| protect-mcp-governance | ⚪ | Cedar policy, receipts Ed25519 para chamadas MCP | Governança MCP |
| varlock-claude-skill | 🟡 | Secrets nunca expostos em sessões/logs/commits | Gestão de env vars |
| infinity | 🟡 | Boundary protocol: dados não-confiáveis fora da lógica raw | Input de agentes |

## Cloud e compliance

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| aws-security-audit | 🟡 | Postura de segurança AWS via CLI | Auditar AWS |
| aws-iam-best-practices | 🟡 | Review de políticas IAM, least privilege | IAM AWS |
| aws-secrets-rotation | ⚪ | Rotação automática de secrets AWS | Higiene de creds |
| aws-compliance-checker | ⚪ | CIS, PCI-DSS, HIPAA, SOC 2 automatizados | Compliance cloud |
| container-security-hardening | 🟡 | Docker seguro: non-root, CVE, seccomp, SBOM | Hardening containers |
| fsi-compliance-checker | ⚪ | PCI-DSS v4.0 + MAS TRM com audit trail | Fintech SG |
| security-compliance-compliance-check | 🟡 | GDPR, HIPAA, SOC2, PCI-DSS audits | Compliance geral |
| privacy-by-design | 🟡 | Minimização, consentimento, criptografia desde o início | App coleta dados |
| gdpr-data-handling | 🟡 | GDPR prático: consent, privacidade | Dados UE |

## Dados e identidade (domínios)

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| akf-trust-metadata | ⚪ | EXIF para IA: trust scores, provenance, compliance | File trust |
