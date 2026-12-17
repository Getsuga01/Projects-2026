---
tags: [skills, dados, bancos, pipelines]
---

# 🗄️ Dados e Bancos

Voltar para [[00-Home|Home]] · [[01-Skills/Categorias|Categorias]]

## Bancos relacionais e SQL

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| database | 🔴 | Workflow SQL/NoSQL, design, migrations, otimização | Qualquer dado |
| database-design | 🔴 | Schema design, indexação, ORM, serverless | Modelar dados |
| database-architect | 🔴 | Data layer do zero, seleção de tech, escala | Arquitetura de dados |
| postgres-best-practices | 🔴 | Performance e best practices Postgres/Supabase | Escrever SQL Postgres |
| supabase-postgres-best-practices | 🟡 | (mesma fonte) práticas Supabase | Projeto Supabase |
| postgresql-optimization | 🟡 | Query tuning, índices, gestão production | Postgres lento |
| postgres-readonly-queries | 🟡 | SQL read-only seguro multi-conexão | Queries seguras |
| sql-optimization-patterns | 🔴 | Transformar queries lentas em rápidas | Otimizar SQL |
| nosql-expert | 🟡 | Cassandra/DynamoDB: query-first, single-table | NoSQL escalável |
| using-neon | 🟡 | Neon serverless Postgres: branching, autoscaling | Postgres serverless |
| snowflake-development | 🟡 | Snowflake: SQL, Dynamic Tables, Cortex, dbt | DW Snowflake |

## Pipelines e transformação

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| dbt-transformation-patterns | 🔴 | dbt production: models, tests, docs, incremental | Transformação |
| airflow-dag-patterns | 🟡 | DAGs Airflow: operators, sensors, testing | Orquestração batch |
| data-storytelling | 🟡 | Dados crus → narrativa que decision | Apresentar dados |

## Busca vetorial (também relevantes em IA)

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| weaviate-cookbooks | 🟡 | Weaviate: RAG, agentic RAG, multimodal PDF | Vector DB |
| vector-index-tuning | 🟡 | HNSW, quantização, latência/recall/memória | Tunar índice vetorial |
| similarity-search-patterns | 🟡 | Busca eficiente com vector DBs | Semantic search |
| hybrid-search-implementation | 🔴 | Vector + keyword para retrieval melhorado | RAG/search engine |
| arrowspace | ⚪ | Busca espectral com Laplacian do grafo | Similaridade cos/L2 falha |

## Observabilidade de dados (Monte Carlo)

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| monte-carlo-prevent | 🟡 | Contexto de observabilidade antes de SQL/dbt edits | Pré-edited |
| monte-carlo-monitor-creation | ⚪ | Monitores-as-code YAML via MCP | Criar monitor |
| monte-carlo-push-ingestion | ⚪ | Push de metadata/lineage/query logs | Ingestão metadata |
| monte-carlo-validation-notebook | ⚪ | Notebooks de validação SQL para PRs dbt | Validar PR |

## Estatística e matemática

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| statsmodels | 🟡 | Modelagem estatística: estimativa, inferência | Análise Python |
| sympy | ⚪ | Matemática simbólica exata | Álgebra/cálculo |
| matematico-tao | ⚪ | Análise rigorosa com teoria matemática profunda | Revisão matemática |
