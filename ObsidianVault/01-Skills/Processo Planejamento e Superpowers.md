---
tags: [skills, processo, superpowers, planejamento]
---

# 🔄 Processo, Planejamento e Superpowers

Voltar para [[00-Home|Home]] · [[01-Skills/Categorias|Categorias]]

Skills de **como trabalhar** — processo antes de implementação.

## Fluxo principal (Superpowers)

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| using-superpowers | 🔴 | Como encontrar e usar skills | Início de conversa |
| brainstorming | 🔴 | Descobrir o que o usuário QUER antes de build | Trabalho criativo |
| writing-plans | 🔴 | Plano multi-step a partir de spec | Antes de codar |
| executing-plans | 🔴 | Executar plano inline na sessão | Implementar |
| subagent-driven-development | 🟡 | Executar plano com tasks independentes via subagentes | Parallelizar |
| dispatching-parallel-agents | 🟡 | 2+ tarefas independentes sem shared state | Paralelismo |
| test-driven-development | 🔴 | TDD antes de implementar código | Feature/bugfix |
| systematic-debugging | 🔴 | Root cause antes de fix | Qualquer bug |
| verification-before-completion | 🔴 | Evidência antes de claim de conclusão | Antes de "pronto" |
| requesting-code-review | 🟡 | Verificar trabalho antes de merge | Fim de feature |
| receiving-code-review | 🟡 | Rigor técnico ao receber review feedback | Review recebido |
| using-git-worktrees | 🟡 | Workspace isolado p/ feature work | Isolamento |
| finishing-a-development-branch | 🟡 | Integrar trabalho completo e testado | Fim de branch |
| writing-skills | 🔴 | Criar/verificar skills | Skill authoring |

## Debugging e diagnóstico

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| diagnosing-bugs | 🟡 | Loop de diagnóstico para bugs difíceis | "Diagnose isso" |
| debugger | 🟡 | Especialista em erros e test failures | Erros |
| debugging-strategies | 🟡 | Estratégias sistemáticas de debugging | Aprender debug |
| debugging-toolkit | ⚪ | Smart debug toolkit | Debug |
| phase-gated-debugging | 🟡 | 5 fases: bloqueia edits até root cause | Bugs graves |
| error-detective | 🟡 | Logs e stack traces correlacionados | Investigar erro |
| error-debugging-* (5 skills) | ⚪ | Família: error analysis, trace, multi-agent review | Observabilidade |
| bug-hunter | 🟡 | Finds e fixes sistemáticos de bugs | Caçar bugs |
| bug-hunt-swarm | 🟡 | Investigação paralela read-only multi-agente | Root cause em massa |
| diagnosing-superpowers | ⚪ | Por que a sessão superpowers foi mal | Meta-debug |

## Loops e governança de agentes

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| ai-loop | 🟡 | Loop spec-build-review com gates humanos | Trabalho arriscado |
| loop-library | 🟡 | Find/compare/design de loops bounded | Desenhar loop |
| goal-loop | ⚪ | Prompts de goal-loop com stop conditions | Long-running |
| wgm | 🟡 | Build loop governado com backpressure | Delivery guiado |
| acceptance-orchestrator | 🟡 | Issue→impl→review→deploy→aceitação | Entrega end-to-end |
| closed-loop-delivery | 🟡 | Critérios de aceitação com mínima re-intervenção | Entrega fechada |
| multi-agent-brainstorming | 🟡 | Peer review multi-agente de designs | Validar design |
| multi-agent-task-orchestrator | 🟡 | Roteamento com quality gates e heartbeat | Orquestrar |
| orchestrate | 🟡 | Coordena subagents com ownership limpo | Tarefas grandes |
| agent-smith ✅ | 🟡 | Decomposição paralela recursiva | Tarefas complexas |
| yes-md | ⚪ | Governança 6 camadas: safety gates, hooks | Segurança de agente |
| runaway-guard | 🟡 | Caps de custo $-time-space antes de call sites | APIs pagas |
| anti-sycophancy | 🟡 | Elimina agreement sycophantic | Honestidade |
| moyu | ⚪ | Anti-over-engineering guardrail | Scope discipline |
| ask-questions-if-underspecified | 🟡 | Clarificar requisitos com dúvida séria | Ambiguidade |
| rich-elicitation | 🟡 | Rodadas de perguntas antes de task ambígua | Ambiguidade |
| grilling | 🟡 | Entrevista implacável de plano/design | Stress test |
| the-honoured-one | ⚪ | Força load de contexto antes de task complexa | Tasks grandes |
| full-output-enforcement | ⚪ | Output exaustivo sem placeholders | Saída completa |

## Planejamento e execução

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| concise-planning | 🟡 | Checklist atômico claro e acionável | Pedidos de plano |
| planning-and-task-breakdown | 🟡 | Tasks ordenadas e estimativas | Quebrar trabalho |
| progressive-estimation | ⚪ | Estimativa PERT de trabalho híbrido | Estimar |
| spec-mining ✅ | 🟡 | Reverse engineering de sistemas legados | Arqueologia |
| code-review-excellence | 🟡 | Reviews como knowledge sharing | Cultura de review |
| pr-merge-champion | ⚪ | Otimiza PRs para aprovação rápida | PRs |
| pre-release-review | 🟡 | Review read-only de deploy readiness | Pré-release |
| vibe-code-auditor | 🟡 | Audita código vibe-coded por flaws estruturais | validar IA-code |
| vibe-code-cleanup | 🟡 | Cleanup seguro de apps vibe-coded | Limpar IA-code |
| lovable-cleanup | ⚪ | Remove scaffolding Lovable de projetos | Projetos Lovable |

## Ferramentas do harness

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| OpenCode | 🔴 | Como funciona/configurar OpenCode V2 | Dúvidas do harness |
| report | 🟡 | Reportar issue do OpenCode via gh | Bugs do harness |
| markdown-rendering | ⚪ | Abrir markdown em panes cmux | Renderização |
| avalonia-zafiro-development | ⚪ | convenções obrigatórias Avalonia + Zafiro | UI .NET desktop |
| avalonia-viewmodels-zafiro | ⚪ | ViewModels e Wizards com Zafiro/ReactiveUI | ViewModels Avalonia |
