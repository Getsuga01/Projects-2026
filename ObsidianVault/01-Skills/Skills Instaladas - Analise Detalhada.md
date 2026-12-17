---
tags: [skills, instaladas, analise]
---

# 📦 Skills Instaladas — Análise Detalhada

Voltar para [[00-Home|Home]] · [[01-Skills/Categorias|Categorias]]

As **29 skills** instaladas globalmente em `~/.config/opencode/skills/` — as que ativamente carregam no seu OpenCode. Avaliação de cada uma + notas de melhoria em [[03-Melhorias/Diagnostico das Skills]].

## Convenções de código opinionadas (10)

| Skill | Avaliação |
|---|---|
| typescript | ✅ Excelente. Branded types, `satisfies`, tsconfig estrito. Cobertura completa do TS moderno. |
| javascript | ✅ Excelente. ESM-first, error handling honesto, AbortController. Complementa o TS. |
| react | ✅ Excelente. React 18/19, RSC, Suspense, memoização, form actions. |
| nextjs | ✅ Excelente. App Router 14+, caching do Next 15, Server Actions como endpoints públicos. |
| python | ✅ Excelente. 3.11+, mypy, pytest, dataclasses, Poetry. |
| csharp | ✅ Excelente. C# 12/.NET 8+: nullable+warnings-as-errors, Result pattern, CancellationToken. |
| nestjs | ✅ Excelente. Boundaries de módulos, sem forwardRef, DTOs com ValidationPipe. |
| dotnet-core | 🟡 Boa. Arquitetura .NET 8 limpa; sobreposição parcial com csharp (convenções vs arquitetura). |
| testing | ✅ Excelente. "Coverage theatre" como conceito central; 3 modos (funcional, perf, security). |
| documentation | 🟡 Boa. Convenção Microsoft contract-first; gatilho "ALWAYS invoke" pode ser agressivo. |

## Pesquisa (pipeline de 5)

| Skill | Avaliação |
|---|---|
| research | ✅ Gera outline preliminar — bom entry point. |
| research-add-items | 🟡 Utilitário simples; depende do outline do `research`. |
| research-add-fields | 🟡 Utilitário simples; idem. |
| research-deep | 🟡 Lança 1 agente por item; "Disable task output" é instrução harness-específica. |
| research-report | 🟡 Síntese final; "skip uncertain values" é boa disciplina anti-hallucination. |

> [!note] As 5 formam um pipeline coeso: research → add-items/add-fields → deep → report. Funcionam bem juntas; separadas, perdem contexto.

## Design e UI (4)

| Skill | Avaliação |
|---|---|
| ui-ux-pro-max | ✅ A skill mais rica do conjunto: 79 estilos, 192 paletas, 74 font pairings, 119 guidelines, dados locais buscáveis. |
| ui-styling | ✅ Boa. shadcn/ui + Tailwind + canvas + dark mode. |
| frontend-design | 🟡 Boa mas enxuta: direção estética sem dados de referência (diferente do ui-ux-pro-max). Sobreposição com ui-ux-pro-max — o gatilho deveria ser mais específico. |
| design | ✅ Ambiciosa: logo 55 estilos, CIP 50 deliverables, banner 22 estilos, ícones 15 estilos, social photos. Depende de Gemini AI. |

## Conteúdo e escrita (4)

| Skill | Avaliação |
|---|---|
| banner-design | 🟡 Boa, com multi-art-direction; declara dependência de ui-ux-pro-max/frontend-design/ai-artist/ai-multimodal (nem todas instaladas). |
| brand | 🟡 Genérica: brand voice, identidade, messaging. Sem dados/tabelas de apoio. |
| humanize-text | ✅ Boa. Baseada no guia Wikipedia "Signs of AI writing" — fonte sólida. |
| simple-english | ✅ Excelente. ASD-STE100 com limites duros (20/25 palavras). Rara e valiosa. |

## Fluxos e utilitários (6)

| Skill | Avaliação |
|---|---|
| agent-smith | 🟡 Decomposição paralela; complementar aos subagents nativos do harness. |
| slides | 🟡 Boas: HTML + Chart.js + design tokens. Alternativa a 2slides/frontend-slides. |
| spec-mining | ✅ Excelente. Workflow EARS para legado sem doc — raro e útil para o portfólio. |
| legacy-modernization | ✅ Excelente. Strangler fig, characterization tests, feature-flagged rollback. |
| jira-report-comment | ✅ Boa. Description é escalar YAML folded (`>-`) válido e completo — gatilhos ricos ("jira report", "summarize commits", "update the ticket"). Fluxo em 5 passos com confirmação de issue key. |
| design-system | 🟡 Boa: tokens 3 camadas + slide generation; sobreposição parcial com `design` e `ui-styling`. |

## Resumo

- **Fortes**: convenções de código (10), pipeline de pesquisa (5), simple-english, spec-mining, legacy-modernization, jira-report-comment.
- **Fraquezas (todas corrigidas em 2026-12-15)**: sobreposições entre `design`/`design-system`/`ui-styling`/`frontend-design`/`ui-ux-pro-max` → cláusulas de escopo exclusivo adicionadas; `banner-design` referenciava `ai-artist`/`ai-multimodal` inexistentes → reescrito para `image-generator`/`stability-ai`; `research-deep` com jargão de outro harness → adaptado ao OpenCode.
- **Detalhe**: ver [[03-Melhorias/Diagnostico das Skills]] (inclui a retratação do falso positivo do `jira-report-comment`).

> [!note] Fontes de skills
> Estas 29 são a cópia local curada em `~/.config/opencode/skills/`. O catálogo completo (832 skills) vive em `~/.agents/skills/` e é carregado sob demanda pela ferramenta `skill`; o plugin `superpowers` adiciona 15 skills de processo em toda sessão.
