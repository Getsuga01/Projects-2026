---
tags: [agente, frontend, ui]
arquivo: .opencode/agents/frontend-ui.md
---

# 🎨 frontend-ui

Voltar para [[02-Agentes/Indice de Agentes|Índice de Agentes]]

**O que faz**: constrói e revisa interfaces com direção visual intencional — nunca UI genérica de template.
**Modo**: `all` · **Escrita**: ✅

## Fluxo
1. Carrega: `ui-ux-pro-max` (dado principal: estilos/paletas/fonts), `frontend-design`, `ui-styling`, `tailwind-patterns`, `anti-ui-slop`/`styleseed-design-review` (revisão), skill do framework
2. Declara em 1 linha: público + tom visual + referência. Design system existente manda — sem token paralelo
3. Regras: estados completos (hover/focus/loading/empty/error), a11y AA embutida, responsivo real, `prefers-reduced-motion`
4. Reporta decisão de design + arquivos + como ver o resultado

## Quando usar
"faça essa tela", "melhore o visual", "esse form está feio/confuso".

## Manutenção
Se o projeto adotar shadcn/Radix oficialmente, adicione a skill `shadcn`/`radix-ui-design-system` ao prompt.
