---
tags: [skills, ia, ml, agentes, llm]
---

# 🤖 IA, ML e Agentes

Voltar para [[00-Home|Home]] · [[01-Skills/Categorias|Categorias]]

## Construção de agentes

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| ai-agent-development | 🔴 | Agentes autônomos, multi-agente, CrewAI/LangGraph | Construir agentes |
| ai-agents-architect | 🔴 | Tool use, memória, planning, orquestração | Design de agentes |
| multi-agent-architect | 🟡 | LangGraph/LangChain/DeepAgents production | Sistemas multi-agente |
| multi-agent-task-orchestrator | 🟡 | Roteamento com anti-duplicação e heartbeat | Orquestrar agentes |
| subagent-orchestrator | ⚪ | Subagentes paralelos quota-aware | Paralelismo Antigravity |
| agent-smith ✅ | 🟡 | Decompor tarefa em subtasks paralelas | Tarefas complexas |
| agent-orchestrator | 🟡 | Meta-skill: orquestra agentes do ecossistema PT-BR | Ecossistema Andru.ia |
| pydantic-ai | 🟡 | Agentes type-safe, structured output, DI | Agentes Python |
| vercel-ai-sdk-expert | 🟡 | AI SDK: generateText, streamText, tool calling | Agentes TS/Vercel |
| voice-agents | 🟡 | Agentes de voz: frontier da interação | Voz |
| pipecat-friday-agent | ⚪ | Assistente tático de voz com Pipecat/Gemini | Voz low-latency |
| ai-ml | 🔴 | Workflow IA: LLM apps, RAG, agentes, pipelines | Tarefas de ML |
| ai-product | 🟡 | Produto IA que não desmorona em produção | Feature de IA |

## Memória e contexto

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| agent-memory-systems | 🔴 | Curto prazo, vector stores, arquiteturas cognitivas | Memória de agentes |
| memory-systems | 🟡 | Short/long-term, grafos, consistência entre sessões | Persistência |
| hierarchical-agent-memory | ⚪ | CLAUDE.md por diretório, roteamento de contexto | Reduzir tokens |
| tree-ring-memory | ⚪ | Memória local-first: recall, evidência, audit | Memory lifecycle |
| mesh-memory | ⚪ | Memória semântica self-hosted via MCP | Memória entre sessões |
| recallmax | ⚪ | Long-context: injeta 500K-1M tokens limpos | Sessões gigantes |
| context-fundamentals | 🟡 | O que é contexto em inference time | Entender contexto |
| context-compression | 🟡 | Compressão mandatória em milhões de tokens | Histórico enorme |
| context-degradation | 🟡 | Patterns de degradação com contexto longo | Diagnóstico |
| context-optimization | 🟡 | Compressão, masking, caching, partitioning | Janela limitada |
| context-manager | ⚪ | Vector DBs, knowledge graphs, memória inteligente | Elite context eng |

## Prompts e LLMs

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| prompt-engineer | 🔴 | Transforma prompts via RTF, RISEN, CoT, RODES… | Otimizar prompt |
| prompt-engineering | 🟡 | Patterns, best practices, debug de comportamento | Aprender prompting |
| llm-prompt-optimizer | 🟡 | Reduz hallucinação e tokens | Melhorar prompts |
| llm-structured-output | 🔴 | JSON/enum confiável: response_format, tool_use | Output estruturado |
| prompt-caching | 🟡 | Anthropic caching, response caching, CAG | Custo/latência |
| llm-council | ⚪ | Conselho de modelos comparando respostas | Síntese multi-modelo |
| llm-ops | 🟡 | RAG, embeddings, fine-tuning, custos, evals | Ops de LLM |
| llm-application-dev-ai-assistant | 🟡 | Chatbots e interfaces conversacionais | Assistente IA |
| llm-application-dev-prompt-optimize | 🟡 | Constitutional AI, CoT, otimização por modelo | Prompt avançado |
| gemini-api-integration | 🟡 | Gemini API: multimodal, streaming, function calling | Usar Gemini |
| local-llm-expert | 🟡 | Ollama, llama.cpp, vLLM, quantização GGUF/EXL2 | LLM local |
| bdistill-behavioral-xray | ⚪ | X-ray de padrões comportamentais de modelos | Análise de modelo |
| bdistill-knowledge-extraction | ⚪ | Extrai conhecimento de modelos em sessão | Destilar modelo |

## RAG e retrieval

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| rag-implementation | 🔴 | Embeddings, vector DB, chunking, retrieval | Sistema RAG |

> [!tip] Vector search, tuning de índices e busca híbrida estão catalogados em [[01-Skills/Dados e Bancos]].

## Skills de agentes e ecossistema

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| mcp-tool-developer | 🟡 | Construir MCP servers/tools do zero | Servidor MCP |
| claude-code-expert | 🟡 | Claude Code CLI: hooks, MCPs, permisos, workflows | Usar Claude Code |
| claude-monitor | ⚪ | Monitor de performance Claude Code/sistema | Diagnóstico local |
| superpowers-lab | ⚪ | Lab environment para superpowers | Experiments |
| effective-agent-skills | 🟡 | Author/review de skills com triggers e disclosure | Criar skills |
| writing-skills | 🔴 | Criar/editar skills e verificar antes de deploy | Skill authoring |
| skill-creator | 🟡 | Criar skills CLI com best practices Anthropic | Automatizar criação |
| yao-meta-skill | 🟡 | Criar/refatorar skills a partir de workflows | Empacotar know-how |
| skill-check | ⚪ | Valida skills contra spec agentskills | QA de skill |
| skill-optimizer | 🟡 | Diagnóstico com dados reais de sessão | Otimizar skill |
| skill-issue | ⚪ | Por que a skill não dispara? Colisões de shadowing | Debug de trigger |
| skill-router | ⚪ | Entrevista e recomenda skills da lib | Não sabe qual usar |
| skill-seekers | ⚪ | Converte docs/repos/PDFs em skills | Ingerir docs |
| project-skill-audit | ⚪ | Audita projeto e recomenda skills | Onboarding de projeto |
| agentfolio | ⚪ | Descobre agentes/Tools ecossistemas | Descoberta |
| global-chat-agent-discovery | ⚪ | Directory cross-protocol 18K+ MCPs/agentes | Descoberta |
| not-human-search-mcp | ⚪ | Busca sites AI-ready e endpoints MCP | Descoberta |
| lambda-lang | ⚪ | Linguagem nativa agente-a-agente compacta | Messaging multi-agente |
| tool-use-guardian | ⚪ | Wrapper confiável de tool calls c/ retry | Resiliência de tools |
| optim-agent | ⚪ | Otimização de parâmetros guiada por agente | HPO/tuning |
| ai-dev-jobs-mcp | ⚪ | Busca 8.400+ vagas AI/ML via MCP | Carreira |
