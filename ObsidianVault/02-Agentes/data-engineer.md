---
tags: [agente, dados]
arquivo: .opencode/agents/data-engineer.md
---

# 🗄️ data-engineer

Voltar para [[02-Agentes/Indice de Agentes|Índice de Agentes]]

**O que faz**: bancos, SQL, pipelines, ingestão, RAG e busca vetorial — cobre `telemetry-pipeline`, `rag-assistant` e camadas de dados do repo.
**Modo**: `all` · **Escrita**: ✅

## Fluxo
1. Carrega conforme tarefa: `database-design`/`database-architect` (schema), `postgres-best-practices`/`sql-optimization-patterns` (SQL), `dbt-transformation-patterns`/`airflow-dag-patterns` (pipelines), `rag-implementation`/`hybrid-search-implementation`/`vector-index-tuning` (RAG)
2. Antes de escrever: declara entidade, ciclo de vida do dado e volume — a restrição escolhe a arquitetura
3. Regras duras: migrations reversíveis/idempotentes, índices com EXPLAIN, pipelines com dead-letter + métricas, RAG medido (recall@k) antes de "melhorar", PII fora de logs
4. Prova com saída real de dev

## Quando usar
"modele esse schema", "otimize essa query", "monte o pipeline", "melhore o RAG".

## Manutenção
Skills em [[01-Skills/Dados e Bancos]] e [[01-Skills/IA ML e Agentes]]; se instalar as sugeridas em [[03-Melhorias/Diagnostico das Skills]], reflita no prompt.
