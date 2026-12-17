---
tags: [agente, seguranca]
arquivo: .opencode/agents/security-auditor.md
---

# 🛡️ security-auditor

Voltar para [[02-Agentes/Indice de Agentes|Índice de Agentes]]

**O que faz**: auditoria de segurança com regra de ouro — **nenhum achado sem cenário de exploração concreto** (se não consegue construir o ataque, vira hardening, não vulnerabilidade).
**Modo**: `subagent` · **Escrita**: 🔒 `edit: deny`

## Fluxo
1. Carrega: `security-audit`, `threat-modeling-expert` (STRIDE), `web-security-testing` (OWASP), `gha-security-review` (CI), `security-scanning-security-dependencies` (deps)
2. Mapeia superfície: entradas não-confiáveis, auth, queries, secrets, deps, CI/CD
3. Saída: resumo executivo → achados por severidade com CWE + exploração + remediação específica → hardening separado → superfície não coberta

## Quando usar
"audite a segurança", "tem vulnerabilidade aqui?", "revise esse workflow de Actions". O repo tem `SECURITY.md` — este agente o mantém honesto.

## Manutenção
Skills citadas no prompt; alinhe com a categoria [[01-Skills/Seguranca]] ao instalar novas.
