---
tags: [agente, revisao]
arquivo: .opencode/agents/code-reviewer.md
---

# 🔍 code-reviewer

Voltar para [[02-Agentes/Indice de Agentes|Índice de Agentes]]

**O que faz**: revisa código, diffs e PRs — bugs, regressões, segurança e qualidade.
**Modo**: `subagent` · **Escrita**: 🔒 `edit: deny` (shell liberado só p/ git leitura)

## Fluxo
1. Entende escopo via `git diff/log/show`
2. Carrega: `testing`, `clean-code`, `super-code`, skill da stack, `security-audit` se tocar auth/dados
3. Quatro passes: correção → regressão → segurança → qualidade
4. Saída: achados 🔴→⚪ com `arquivo:linha` + sugestão em código + veredito

## Quando usar
"revise este código", "review do meu diff", "checa essa PR". Para PRs grandes, combine com a skill `review-swarm` (paralela).

## Manutenção
Se `clean-code`/`super-code`/`testing` mudarem de nome, atualize o prompt em `.opencode/agents/code-reviewer.md`.
