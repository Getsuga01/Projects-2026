---
tags: [agente, implementacao]
arquivo: .opencode/agents/coder.md
---

# ⌨️ coder

Voltar para [[02-Agentes/Indice de Agentes|Índice de Agentes]]

**O que faz**: implementa features e corrige bugs com disciplina — lê antes, segue padrões do repo, testa, prova.
**Modo**: `all` (usa direto ou como subagent) · **Escrita**: ✅

## Fluxo
1. Lê o código existente na área (sem reinventar)
2. Carrega skills da stack + `test-driven-development`/`systematic-debugging` + `verification-before-completion`
3. Mudanças cirúrgicas — nada de refator adjacente ou abstração especulativa
4. Teste novo para feature; teste que falhava antes para bug fix; roda e prova
5. Reporta: diff resumido + como verificar + assunções explícitas

## Quando usar
"implemente X", "conserta esse bug", execução direta com disciplina. Ambiguidade que muda o build → ele pergunta antes (uma pergunta específica).

## Manutenção
Lista de skills da stack no prompt: `typescript`, `javascript`, `python`, `csharp`, `react`, `nextjs`, `nestjs`. Se a stack do repo mudar, atualize.
