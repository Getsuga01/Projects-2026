---
tags: [melhorias, diagnostico]
status: correções aplicadas em 2026-12-15
---

# 🩺 Diagnóstico das Skills Instaladas

Voltar para [[00-Home|Home]] · Análise detalhada: [[01-Skills/Skills Instaladas - Analise Detalhada]]

> [!success] Status: todas as correções aplicadas em 2026-12-15
> Incluindo uma **retração**: o achado #1 original estava errado (ver abaixo).

## Fontes reais de skills (descoberta durante a aplicação)

| Fonte | Quantidade | Como funciona |
|---|---|---|
| `~/.agents/skills/` | **832 skills** | Catálogo completo — carregadas sob demanda pela ferramenta `skill` (ex.: `postgres-best-practices`, `rag-implementation`, `k6-load-testing`...) |
| `~/.config/opencode/skills/` | 29 skills | Cópia local curada (as que analisamos em detalhe) |
| Plugin `superpowers` (git) | 15 skills | Disponíveis em toda sessão (brainstorming, TDD, systematic-debugging, verification-before-completion...) |

**Conclusão**: não há nada a "instalar" — as 10 skills recomendadas já estavam disponíveis (9 no catálogo de 832 + `verification-before-completion` e `systematic-debugging` via plugin superpowers). O que faltava era **corrigir os problemas reais** das 29 locais.

## Achados e correções

### 1. ~~`jira-report-comment` com description quebrada~~ — RETRATADO ✅
A leitura inicial mostrou apenas as primeiras 8 linhas e o conteúdo pareceu vazio. Na verdade a description é um **escalar YAML folded (`>-`)** completo e válido na linha 4. **Nenhuma correção necessária.** Lição registrada: nunca diagnosticar frontmatter YAML com leitura truncada.

### 2. Overlap de design não-roteirizado — CORRIGIDO ✅
Cinco skills de design com gatilhos sobrepostos. Adicionadas cláusulas de escopo exclusivo nas descriptions:
- `design` → "brand and marketing assets ONLY" (removidos "UI styling" e "design system" do escopo)
- `design-system` → "token architecture and component specs ONLY"
- `ui-styling` → "UI implementation with shadcn/ui + Tailwind" (removidos "implementing design systems" e "generating visual designs and posters")
- `frontend-design` → "aesthetic direction and typography ONLY"
- `ui-ux-pro-max` → mantido como está (já específico: designing/building/reviewing interfaces)

Cada description agora aponta para a skill irmã quando o pedido está fora do seu escopo (roteamento explícito anti-shadowing).

### 3. `banner-design` referenciava skills inexistentes — CORRIGIDO ✅
Referências a `ai-artist` e `ai-multimodal` (não existem em nenhuma fonte) substituídas por:
- Description: agora cita `image-generator`, `stability-ai`, `ai-studio-image`
- Corpo (passo 2): nota explícita + tabela de roteamento entre `stability-ai` (rápido) e `image-generator` (qualidade)
- Scripts `.claude/skills/...` (inexistentes neste ambiente) removidos do fluxo
- Prompt tips e preview de PNG adaptados

### 4. `research-deep` com jargão de outro harness — CORRIGIDO ✅
- Description: "Disable task output" → instrução clara de usar a ferramenta `subagent` do OpenCode, com saída em arquivo
- Passo 3 e seção de output: mesma adaptação

### 5. Cobertura do portfólio deste repo — RESOLVIDO (já existia) 🟡
O repo tem `api-gateway-platform`, `delivery-platform`, `order-orchestration`, `rag-assistant`, `telemetry-pipeline` — e o catálogo de 832 já cobre tudo (`rag-implementation`, `postgres-best-practices`, `k6-load-testing`, `security-audit`, `github-actions-advanced`, `container-security-hardening`, `threat-modeling-expert`...). Os agentes em `.opencode/agents/` já referenciam essas skills por nome.

Ainda vale criar as **novas skills do portfólio** (padrões de telemetria, eval do RAG) — ver [[03-Melhorias/Lacunas e Novas Skills]]. A primeira (`portfolio-conventions`) foi criada em 2026-12-15 em `.opencode/skills/`.

## Verificação

- [x] `banner-design`, `research-deep`, `design`, `design-system`, `ui-styling`, `frontend-design` editados em `~/.config/opencode/skills/`
- [x] Catálogo do OpenCode refletiu as mudanças (system-update confirmado para banner-design e research-deep)
- [ ] (opcional) Rodar `npx @misha_misha/skill-issue ~/.config/opencode/skills --collisions` para validação independente dos gatilhos
