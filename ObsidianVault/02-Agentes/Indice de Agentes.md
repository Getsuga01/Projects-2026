---
tags: [agentes, indice]
---

# 🤖 Índice de Agentes

Voltar para [[00-Home|Home]]

Agentes definidos em `.opencode/agents/` (formato OpenCode V2: markdown + frontmatter com `permissions`). São descobertos automaticamente pelo OpenCode — use com Tab no TUI ou peça ao agente primário: *"use o subagente code-reviewer para revisar meu diff"*.

| Agente | Nota | Modo | Escrita | Skills-chave que carrega |
|---|---|---|---|---|
| code-reviewer | [[02-Agentes/code-reviewer]] | subagent | 🔒 negada | testing, clean-code, super-code, security-audit |
| coder | [[02-Agentes/coder]] | all | ✅ | skills da stack, tdd, systematic-debugging, verification |
| security-auditor | [[02-Agentes/security-auditor]] | subagent | 🔒 negada | security-audit, threat-modeling-expert, gha-security-review |
| frontend-ui | [[02-Agentes/frontend-ui]] | all | ✅ | ui-ux-pro-max, frontend-design, tailwind, anti-ui-slop |
| data-engineer | [[02-Agentes/data-engineer]] | all | ✅ | database-design, postgres, dbt, rag-implementation |
| qa-tester | [[02-Agentes/qa-tester]] | all | ✅ | testing, tdd, test-fixing, e2e-testing |
| architect | [[02-Agentes/architect]] | subagent | 🔒 negada | architecture, ddd-*, api-designer, monopoly |
| docs-writer | [[02-Agentes/docs-writer]] | subagent | só `docs/` + `*.md` | documentation, readme, simple-english |

## Convenções de design dos agentes

- **Read-only de verdade**: revisores/auditores/arquiteto têm `edit: deny` no frontmatter (garantia dura do harness), não só instrução no prompt.
- **Shell permitido nos read-only**, com instrução de uso somente-leitura (`git diff`, `git log`) — review de diff precisa de git. Se quiser garantia absoluta, troque por `shell: deny` (o agente então depende do diff colado pelo chamador).
- **Skills por nome no prompt**: cada agente lista as skills que DEVE carregar via ferramenta `skill`. Quando uma skill for renomeada/removida do ecossistema, atualize o prompt do agente (checklist em [[03-Melhorias/Lacunas e Novas Skills]]).
- **Modelo herdado**: nenhum agente fixa `model` — herdam o modelo da sessão (evita custo surpresa e lock-in de provider).
- **Saída estruturada**: todos terminam com formato de saída definido (achados por severidade, veredito, evidence colada).

## Como criar mais agentes

1. Copie a estrutura de um existente em `.opencode/agents/`
2. Frontmatter: `description` (gatilhos de quando usar — é o que o modelo lê para escolher), `mode` (`subagent` para especialistas invocáveis, `all` para uso direto), `permissions`
3. Corpo = system prompt em português com: processo numerado, skills a carregar, regras duras, formato de saída
4. Documente aqui e em [[00-Home]]
