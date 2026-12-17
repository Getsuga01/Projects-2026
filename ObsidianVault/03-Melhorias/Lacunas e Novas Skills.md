---
tags: [melhorias, lacunas, novas-skills]
---

# 🕳️ Lacunas e Novas Skills

Voltar para [[00-Home|Home]] · [[03-Melhorias/Diagnostico das Skills|Diagnóstico]]

## Lacunas do conjunto instalado vs. este portfólio

O repo `PortifolioCapeão` contém: `api-gateway-platform`, `delivery-platform`, `order-orchestration`, `rag-assistant`, `telemetry-pipeline`, `docs`, `scripts` + Helm/Makefile/SECURITY.md.

> [!success] Atualização 2026-12-15
> A coluna "Skill instalada?" refere-se às 29 locais, mas o catálogo de **832 skills** em `~/.agents/skills/` já cobre todos os domínios da tabela — carregáveis sob demanda pela ferramenta `skill` e já referenciadas pelos agentes em `.opencode/agents/`. Nada a instalar; a lacuna real são as **novas skills específicas do portfólio** abaixo.

| Domínio do repo | Skill local? | Cobertura no catálogo (832) |
|---|---|---|
| API gateway | ❌ | `api-designer`, `api-security-testing`, `k6-load-testing` |
| Delivery / order orchestration | ❌ | `ddd-*`, `workflow-orchestration-patterns`, `bullmq-specialist`, `inngest` |
| RAG assistant | ❌ | `rag-implementation`, `hybrid-search-implementation`, `vector-index-tuning` |
| Telemetry pipeline | ❌ | `airflow-dag-patterns`, `dbt-transformation-patterns`, `monte-carlo-*` |
| Helm/K8s deploy | ❌ | `kubernetes-deployment`, `terraform-infrastructure` |
| Segurança repo-wide | ❌ | `security-audit`, `threat-modeling-expert`, `gha-security-review` |

## Novas skills propostas (criar com `10-andruia-skill-smith` ou `writing-skills`)

### 1. `portfolio-conventions` 🔴 — CRIADA ✅ (2026-12-15)
Convenções do MONO-repo: estrutura de cada plataforma, Makefile targets, `.tool-versions`, layout de `docs/`. Um agente sem isso reinventa tudo a cada sessão.
**Entregue em**: `.opencode/skills/portfolio-conventions/SKILL.md` (skill de projeto, versionada no repo, detectada pelo OpenCode).
**Conteúdo**: mapa dos 5 subprojetos com evidência, comandos canônicos por stack, toolchain asdf, layout de diretórios, convenções (branches/commits/PR/ADRs/release), CI, **inconsistências conhecidas do repo** e apontadores. De 9 mapeadas, **3 foram corrigidas em 2026-12-15** (helm.exe untrackado, Go alinhado para 1.26, pip-audit sem requirements.txt — commits `e5d5a92`, `113c700`, `25cfe06`); a lista viva está na própria skill.
**Teste**: retrieval test via subagent fresh (6 perguntas) — ver [[03-Melhorias/Novas Skills - Registro de Testes]].

### 2. `telemetry-pipeline-standards` 🟡
Padrões do `telemetry-pipeline`: schema de eventos, convenções de nomenclatura de métricas, contratos de ingestão.
**Fonte**: `spec-mining` no diretório + decisão do dono.

### 3. `rag-eval-harness` 🟡
Avaliação do `rag-assistant`: golden sets, métricas de retrieval (recall@k), regressão de qualidade.
**Base catálogo**: `advanced-evaluation`, `evaluation`, `hybrid-search-implementation`.

### 4. `api-gateway-runbook` ⚪
Rotas, rate limits, auth e dashboards do gateway — operacional.

### 5. `helm-deploy-checklist` ⚪
Values por ambiente, ordem de deploy, rollback — dado que `helm.exe` e Makefile já existem no repo.

## Melhoria estrutural do ecossistema

1. **Registry local**: manter índice deste vault atualizado quando skills forem instaladas/removidas (o `skill-sentinel` do ecossistema PT-BR faz isso — adotar o padrão).
2. **Testar gatilhos**: usar `skill-issue` (catálogo) para checar colisão de descriptions após instalar novas skills.
3. **Agentes como camada estável**: skills mudam; os 8 agentes em `.opencode/agents/` referenciam skills por nome — quando uma skill for renomeada/removida, atualizar os prompts dos agentes (checklist em cada nota de [[02-Agentes/Indice de Agentes|Índice de Agentes]]).
