# Tira-dúvidas Reforma Tributária: RAG Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a RAG-based assistant answering questions about Brazilian tax reform (IBS/CBS) with citations, hallucination guard, and evaluation framework (RAGAS + Langfuse).

**Architecture:** FastAPI service with PostgreSQL + pgvector for embeddings, hybrid search (vector + BM25), cross-encoder reranker, citation extraction, Langfuse for observability, RAGAS for evaluation. Golden set of 100 Q&A pairs.

**Tech Stack:** Python 3.11+, FastAPI, pgvector, sentence-transformers, rank-bm25, cross-encoder (bge-reranker), Langfuse SDK, RAGAS, pytest, Docker Compose.

**Spec:** docs/superpowers/specs/2026-12-12-portfolio-senior-design.md (section P4) + attached portfolio markdown

## Global Constraints

- Python 3.11 minimum; FastAPI 0.100+.
- PostgreSQL 16 + pgvector 0.7+; HNSW index for embeddings.
- Hybrid search: dense (sentence-transformers) + sparse (BM25 via rank-bm25).
- Reranker: cross-encoder (e.g., BAAI/bge-reranker-v2-m3) top-50 → top-5.
- Sources: Lei 14.934/2024, LC 214/2025, Ato Conjunto RFB/CGIBS 7/2026, NT 2025.002 v1.60.
- Chunking: 512 tokens, 50 overlap; metadata: source, article, section, date.
- Answer format: `{"answer": "...", "citations": [{"source": "...", "article": "...", "text": "..."}], "confidence": 0.95, "refused": false}`.
- Refusal when no relevant chunks (similarity < 0.3) → `"refused": true, "answer": "Não tenho informação suficiente..."`.
- Langfuse: trace each query, log latency, cost, retrieval quality.
- RAGAS evaluation: faithfulness, answer_relevancy, context_precision, context_recall.
- Golden set: 100 questions with expected answers + citations (JSONL).
- Target metrics: faithfulness ≥ 0.85, answer_relevancy ≥ 0.80, context_precision ≥ 0.75.
- Docker Compose: app, postgres+pgvector, langfuse (postgres+clickhouse), minio.

## Review Focus

1. **Citation accuracy** — every claim in answer maps to a retrieved chunk; no hallucinated citations.
2. **Refusal correctness** — out-of-domain questions refused; in-domain with low similarity refused.
3. **Reranker effectiveness** — reranked top-5 improves faithfulness vs raw top-10.
4. **Langfuse tracing** — each query shows retrieval → rerank → generate spans with latency.
5. **RAGAS metrics** — CI fails if faithfulness < 0.85 or answer_relevancy < 0.80.

---

### Task 1: Scaffold FastAPI, pgvector, Docker Compose, CI

**Files:**
- Create: `tira-duvidas/pyproject.toml`
- Create: `tira-duvidas/src/tira_duvidas/__init__.py`
- Create: `tira-duvidas/src/tira_duvidas/main.py`
- Create: `tira-duvidas/src/tira_duvidas/config.py`
- Create: `tira-duvidas/docker-compose.yml`
- Create: `tira-duvidas/.github/workflows/ci.yml`
- Create: `tira-duvidas/.env.example`
- Create: `tira-duvidas/README.md`
- Create: `tira-duvidas/tests/test_health.py`

**Interfaces:**
- Consumes: nothing.
- Produces: `GET /health`; `docker compose up` starts app, postgres+pgvector, langfuse, minio.

- [ ] **Step 1: Write failing test** — `/health` returns 200.
- [ ] **Step 2: Create `pyproject.toml`** — fastapi, uvicorn, pgvector, sqlalchemy, asyncpg, sentence-transformers, rank-bm25, cross-encoder, langfuse, ragas, pydantic, pytest, httpx, ruff, mypy.
- [ ] **Step 3: Create `config.py`** — BaseSettings: database_url, langfuse_public/secret_key, embedding_model, reranker_model, chunk_size, similarity_threshold.
- [ ] **Step 4: Create `main.py`** — FastAPI app, lifespan (DB pool, embedding model, reranker, Langfuse), health endpoint.
- [ ] **Step 5: Create `docker-compose.yml`** — app, postgres:16-pgvector, langfuse (requires clickhouse+postgres), minio.
- [ ] **Step 6: Create CI workflow** — ruff, mypy, pytest; RAGAS eval as separate job.
- [ ] **Step 7: Verify all services start** — pgvector extension loaded.
- [ ] **Step 8: Commit** `feat: scaffold Tira-dúvidas RAG service`

---

### Task 2: Document Ingestion & Embedding Pipeline

**Files:**
- Create: `tira-duvidas/src/tira_duvidas/ingestion/parser.py`
- Create: `tira-duvidas/src/tira_duvidas/ingestion/chunker.py`
- Create: `tira-duvidas/src/tira_duvidas/ingestion/embedder.py`
- Create: `tira-duvidas/src/tira_duvidas/ingestion/pipeline.py`
- Create: `tira-duvidas/src/tira_duvidas/db/models.py`
- Create: `tira-duvidas/src/tira_duvidas/db/repository.py`
- Create: `tira-duvidas/tests/test_ingestion.py`
- Create: `tira-duvidas/data/sources/` (PDFs of laws)

**Interfaces:**
- Consumes: PDF/text files in `data/sources/`.
- Produces: `DocumentChunk` rows in pgvector (id, content, embedding, metadata: source, article, section, page).

- [ ] **Step 1: Write failing test** — PDF parsed → chunks with metadata → embeddings stored → similarity search returns relevant chunks.
- [ ] **Step 2: Download source documents** — Lei 14.934/2024, LC 214/2025, Ato Conjunto 7/2026, NT 2025.002 v1.60 (save to `data/sources/`).
- [ ] **Step 3: Implement `PDFParser`** — `pymupdf` extracts text + structure (articles, sections).
- [ ] **Step 4: Implement `SemanticChunker`** — 512 tokens, 50 overlap; preserves article boundaries.
- [ ] **Step 5: Implement `Embedder`** — sentence-transformers (e.g., `sentence-transformers/paraphrase-multilingual-mpnet-base-v2`); batch embed.
- [ ] **Step 6: Implement `IngestionPipeline`** — parse → chunk → embed → upsert to pgvector (HNSW index).
- [ ] **Step 7: Run ingestion** — `python -m tira_duvidas.ingestion.pipeline` populates DB.
- [ ] **Step 8: Commit** `feat: document ingestion and embedding pipeline`

---

### Task 3: Hybrid Search + Reranker

**Files:**
- Create: `tira-duvidas/src/tira_duvidas/retrieval/hybrid_search.py`
- Create: `tira-duvidas/src/tira_duvidas/retrieval/reranker.py`
- Create: `tira-duvidas/src/tira_duvidas/retrieval/service.py`
- Create: `tira-duvidas/tests/test_retrieval.py`

**Interfaces:**
- Consumes: query string, `k=50` (vector), `k=50` (BM25), reranker top-5.
- Produces: `RetrievalResult(chunks: list[Chunk], scores: list[float])`.

- [ ] **Step 1: Write failing test** — hybrid search returns relevant chunks; reranker improves order vs vector-only.
- [ ] **Step 2: Implement `HybridSearch`** — pgvector `embedding <=> query_embedding` (cosine) + BM25 via `rank_bm25.BM25Okapi` on chunk texts; reciprocal rank fusion (RRF) to merge.
- [ ] **Step 3: Implement `CrossEncoderReranker`** — `sentence-transformers.CrossEncoder` (BAAI/bge-reranker-v2-m3); scores query+chunk pairs; returns top-5.
- [ ] **Step 4: Implement `RetrievalService`** — `search(query, k=50) → rerank(top_k=5)`.
- [ ] **Step 5: Run tests** — known queries return expected chunks in top-5.
- [ ] **Step 6: Commit** `feat: hybrid search with cross-encoder reranker`

---

### Task 4: Answer Generation + Citations + Refusal

**Files:**
- Create: `tira-duvidas/src/tira_duvidas/generation/prompt.py`
- Create: `tira-duvidas/src/tira_duvidas/generation/generator.py`
- Create: `tira-duvidas/src/tira_duvidas/api/routes.py`
- Create: `tira-duvidas/src/tira_duvidas/api/schemas.py`
- Create: `tira-duvidas/tests/test_generation.py`
- Create: `tira-duvidas/tests/test_api.py`

**Interfaces:**
- Consumes: `RetrievalResult`, user question.
- Produces: `AnswerResponse(answer, citations, confidence, refused)`.

- [ ] **Step 1: Write failing tests** — in-domain question → answer with citations; out-of-domain → refused; low similarity → refused.
- [ ] **Step 2: Implement prompt template** — system: "Responda apenas com base nos trechos fornecidos. Cite cada afirmação com [doc_id]. Se não houver informação, diga 'Não tenho informação suficiente'."
- [ ] **Step 3: Implement `AnswerGenerator`** — calls LLM (local Ollama or OpenAI-compatible); parses citations from `[doc_id]`; maps to retrieved chunks.
- [ ] **Step 4: Implement refusal logic** — if max similarity < 0.3 or no chunks → `refused: true`, standard message.
- [ ] **Step 5: Implement API routes** — `POST /ask` (question, session_id), `GET /sessions/{id}/history`.
- [ ] **Step 6: Run tests** — citations accurate, refusal works.
- [ ] **Step 7: Commit** `feat: answer generation with citations and refusal guard`

---

### Task 5: Langfuse Observability + RAGAS Evaluation

**Files:**
- Create: `tira-duvidas/src/tira_duvidas/observability/langfuse_client.py`
- Create: `tira-duvidas/src/tira_duvidas/evaluation/ragas_eval.py`
- Create: `tira-duvidas/golden_set.jsonl` (100 Q&A)
- Create: `tira-duvidas/tests/test_evaluation.py`
- Create: `tira-duvidas/scripts/run_eval.py`

**Interfaces:**
- Consumes: Langfuse SDK, RAGAS, golden set.
- Produces: Traces in Langfuse; RAGAS metrics report (CI gate).

- [ ] **Step 1: Write failing test** — query traced in Langfuse with retrieval/generation spans; RAGAS computes faithfulness, answer_relevancy.
- [ ] **Step 2: Implement `LangfuseClient`** — `trace_query(question, retrieval_result, answer, latency)`; flush on shutdown.
- [ ] **Step 3: Instrument generation** — `@observe` on `AnswerGenerator.generate`; log retrieval chunks, prompt, response.
- [ ] **Step 4: Create golden set** — 100 questions covering: IBS/CBS rates, transition rules, Simples Nacional, CNPJ alphanumeric, NT 2025.002, credit rules. Format: `{"question": "...", "expected_answer": "...", "expected_citations": ["source:article"]}`.
- [ ] **Step 5: Implement RAGAS evaluation** — `ragas.evaluate(dataset, metrics=[faithfulness, answer_relevancy, context_precision, context_recall])`; assert thresholds.
- [ ] **Step 6: CI integration** — `pytest -k evaluation` runs RAGAS; fails if faithfulness < 0.85 or answer_relevancy < 0.80.
- [ ] **Step 7: Commit** `feat: Langfuse observability and RAGAS evaluation gate`

---

### Task 6: Frontend Demo, Docs, Polish

**Files:**
- Create: `tira-duvidas/src/tira_duvidas/frontend/` (simple HTML/JS)
- Create: `tira-duvidas/README.md` (complete)
- Create: `tira-duvidas/CHANGELOG.md`
- Create: `tira-duvidas/scripts/demo.py`
- Modify: `tira-duvidas/docker-compose.yml` (add langfuse UI)

**Interfaces:**
- Consumes: API endpoints.
- Produces: Web UI at `/`; demo script.

- [ ] **Step 1: Simple web UI** — textarea for question, displays answer + citations + confidence badge; refusal state.
- [ ] **Step 2: Complete README** — architecture, ingestion, retrieval, generation, evaluation, run, API, metrics.
- [ ] **Step 3: Create demo script** — loads golden set, runs 10 queries, prints answers + citations.
- [ ] **Step 4: Run full test suite** — `pytest -q` + RAGAS eval pass.
- [ ] **Step 5: Commit** `feat: demo UI, docs, and polish`

---

## Checkpoint: After Task 3 (Retrieval)

- [ ] Hybrid search returns relevant chunks for known queries
- [ ] Reranker improves top-5 precision vs vector-only
- [ ] pgvector HNSW index performs < 100ms/query

## Checkpoint: After Task 4 (Generation)

- [ ] Answers cite retrieved chunks accurately
- [ ] Refusal triggers on out-of-domain / low similarity
- [ ] API `/ask` returns structured response

## Checkpoint: After Task 5 (Evaluation)

- [ ] Langfuse traces show retrieval → rerank → generate
- [ ] RAGAS: faithfulness ≥ 0.85, answer_relevancy ≥ 0.80
- [ ] CI fails if metrics below threshold