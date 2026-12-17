---
tags: [moc, indice]
criado: 2026-12-15
---

# 🏠 Catálogo de Skills & Agentes do OpenCode

Vault de conhecimento mapeando **todas as skills disponíveis no OpenCode** (~700), classificadas, descritas e organizadas por categoria — além dos **agentes reais** criados para este projeto.

## 📚 Estrutura do Vault

| Pasta | Conteúdo |
|---|---|
| [[01-Skills/Categorias]] | Catálogo completo classificado por categoria |
| [[02-Agentes/Indice de Agentes]] | Agentes criados em `.opencode/agents/` |
| [[03-Melhorias/Diagnostico das Skills]] | Avaliação e melhorias das 29 skills instaladas |
| [[03-Melhorias/Lacunas e Novas Skills]] | Lacunas do portfólio e sugestões |

## 🗂️ Categorias de Skills

### Engenharia
- [[01-Skills/Linguagens e Frameworks]] — TS, React, Python, .NET, Go, Rust, mobile…
- [[01-Skills/Backend e Arquitetura]] — APIs, DDD, microsserviços, filas, legados
- [[01-Skills/Frontend Design e UI]] — design systems, UI/UX, acessibilidade visual
- [[01-Skills/Testes e QA]] — TDD, e2e, carga, acessibilidade, avaliação de agentes
- [[01-Skills/Seguranca]] — auditoria, threat modeling, compliance, hardening
- [[01-Skills/DevOps Cloud e Infra]] — K8s, Terraform, CI/CD, clouds, shells
- [[01-Skills/Dados e Bancos]] — SQL, NoSQL, vetores, dbt, observabilidade de dados

### Inteligência Artificial
- [[01-Skills/IA ML e Agentes]] — LLMs, RAG, memória, prompts, orquestração multi-agente

### Conhecimento e Conteúdo
- [[01-Skills/Pesquisa e Conhecimento]] — deep research, papers, wikis, CrossFrame
- [[01-Skills/Escrita e Documentacao]] — docs técnicas, copy, humanização, READMEs
- [[01-Skills/Midia Imagem Video Audio]] — geração de imagem/vídeo/áudio, mídia social

### Negócio
- [[01-Skills/Produto Negocio Marketing e Financeiro]] — produto, pricing, SEO, growth, finanças
- [[01-Skills/Integracoes Plataformas e Dominios]] — GitHub, Jira, Odoo, WordPress, logística…

### Especial
- [[01-Skills/Games 3D e Motores]] — Unity, Unreal, Godot, Three.js, Makepad
- [[01-Skills/Processo Planejamento e Superpowers]] — fluxos de trabalho, loops, papéis de entrega
- [[01-Skills/Ecossistema PT-BR]] — skills em português (Andru.ia, leilões, direito, growth)
- [[01-Skills/Personas Simulacoes e Cotidiano]] — Bill Gates, Steve Jobs, saúde, viagens…
- [[01-Skills/Skills Instaladas - Analise Detalhada]] — as 29 instaladas em `~/.config/opencode/skills/`

## 🤖 Agentes criados (`.opencode/agents/`)

| Agente | Função | Modo |
|---|---|---|
| [[02-Agentes/code-reviewer]] | Revisão de código e diffs | subagent (read-only) |
| [[02-Agentes/coder]] | Implementação de features | all |
| [[02-Agentes/security-auditor]] | Auditoria de segurança | subagent (read-only) |
| [[02-Agentes/frontend-ui]] | Interfaces e design | all |
| [[02-Agentes/data-engineer]] | Dados, bancos, pipelines, RAG | all |
| [[02-Agentes/qa-tester]] | Testes e qualidade | all |
| [[02-Agentes/architect]] | Arquitetura e decisões técnicas | subagent (read-only) |
| [[02-Agentes/docs-writer]] | Documentação técnica | subagent (read-only) |

## 📡 Fontes de skills

| Fonte | Qtd | Como carrega |
|---|---|---|
| `~/.agents/skills/` | 832 | catálogo completo, sob demanda via ferramenta `skill` |
| `~/.config/opencode/skills/` | 29 | cópia local curada (análise em [[01-Skills/Skills Instaladas - Analise Detalhada]]) |
| Plugin `superpowers` | 15 | processo (brainstorming, TDD, debugging...), toda sessão |

## 🏷️ Legenda de classificação

- 🔴 **Essencial** — usar em praticamente qualquer tarefa da categoria
- 🟡 **Útil** — valor claro em contexto específico
- ⚪ **Nicho** — especializado; usar só quando o cenário bater

> [!info] Como usar
> As skills são carregadas automaticamente pelo OpenCode quando a tarefa combina com a descrição. Nos prompts dos agentes, as skills relevantes são citadas explicitamente para forçar o carregamento.
