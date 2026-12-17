---
tags: [agente, arquitetura]
arquivo: .opencode/agents/architect.md
---

# 📐 architect

Voltar para [[02-Agentes/Indice de Agentes|Índice de Agentes]]

**O que faz**: desenha sistemas, avalia trade-offs, escreve ADRs-lite. Nunca diz "depende" sem dar as opções.
**Modo**: `subagent` · **Escrita**: 🔒 `edit: deny` (shell só leitura)

## Fluxo
1. Carrega: `architecture`, `architecture-patterns`, `ddd-strategic-design`/`domain-modeling`, `api-designer`, `microservices-patterns`/`monopoly`, `legacy-modernization` (se legado)
2. Identifica a **restrição dominante** (time, prazo, custo, compliance) — é ela que escolhe a arquitetura
3. Sempre 2-3 approaches reais com trade-offs + recomendação explícita + o que exclude e por quê
4. Saída em ADR-lite: Contexto → Opções → Decisão → Consequências → Non-goals

## Quando usar
"como devo estruturar X", "qual approach?", "desenha a arquitetura de Y". Se a decisão mudar código, entrega o design e aponta quais arquivos o [[02-Agentes/coder|coder]] deve tocar.

## Manutenção
Skills em [[01-Skills/Backend e Arquitetura]].
