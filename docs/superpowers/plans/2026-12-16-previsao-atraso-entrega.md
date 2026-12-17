# Previsão de Atraso de Entrega: ML Pipeline Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a production ML pipeline predicting delivery delay risk at purchase time using Brazilian e-commerce data (Olist), with API, monitoring, and retraining.

**Architecture:** Modular ML pipeline with data validation, feature engineering, LightGBM training, MLflow tracking, FastAPI serving, Evidently monitoring, scheduled retraining. Temporal train/test split (no data leakage).

**Tech Stack:** Python 3.11+, pandas, scikit-learn, LightGBM, MLflow, FastAPI, Evidently, prefect/APScheduler for scheduling, PostgreSQL for feature store, Docker Compose.

**Spec:** docs/superpowers/specs/2026-12-12-portfolio-senior-design.md (section P6) + attached portfolio markdown

## Global Constraints

- Python 3.11 minimum.
- Olist Brazilian e-commerce dataset (public, non-commercial license confirmed).
- **Temporal split:** train on orders before 2018-06-01, test on after (no future leakage).
- Features only from information available at purchase moment: customer location, product category, price, freight, payment type, seller metrics (historical up to purchase date).
- Target: binary (delayed > 3 days past estimated) or regression (days delayed).
- Model: LightGBM with early stopping; MLflow for experiment tracking.
- API: `POST /predict` (single order features) → `{"risk_score": 0.73, "delay_days": 5.2, "confidence": "high"}`.
- Monitoring: Evidently data drift + model performance reports daily.
- Retraining: monthly scheduled; champion/challenger; promote if test AUC improves > 0.01.
- Docker Compose: app, postgres, mlflow, minio (artifacts), prefect (scheduler).
- License: Olist dataset allows research/educational; confirm non-commercial only.

## Review Focus

1. **No data leakage** — temporal split strictly enforced; no target-derived features; seller metrics computed only from pre-purchase history.
2. **Feature availability at purchase** — every feature computable at order placement time.
3. **Model beats baseline** — LightGBM AUC > logistic regression AUC + 0.05.
4. **Monitoring detects drift** — Evidently reports flag feature distribution shift > 0.1 PSI.
5. **Retraining promotes safely** — challenger only promoted if test AUC improves > 0.01.

---

### Task 1: Scaffold Project, Data Download, Docker Compose, CI

**Files:**
- Create: `previsao-atraso/pyproject.toml`
- Create: `previsao-atraso/src/previsao_atraso/__init__.py`
- Create: `previsao-atraso/src/previsao_atraso/config.py`
- Create: `previsao-atraso/src/previsao_atraso/main.py`
- Create: `previsao-atraso/docker-compose.yml`
- Create: `previsao-atraso/.github/workflows/ci.yml`
- Create: `previsao-atraso/.env.example`
- Create: `previsao-atraso/README.md`
- Create: `previsao-atraso/scripts/download_data.py`
- Create: `previsao-atraso/tests/test_health.py`

**Interfaces:**
- Consumes: nothing.
- Produces: `GET /health`; `docker compose up` starts app, postgres, mlflow, minio, prefect; data downloaded to `data/raw/`.

- [ ] **Step 1: Write failing test** — `/health` returns 200; Olist CSVs present in `data/raw/`.
- [ ] **Step 2: Create `pyproject.toml`** — pandas, numpy, scikit-learn, lightgbm, mlflow, fastapi, uvicorn, evidently, prefect, psycopg2, pydantic, pytest, ruff, mypy.
- [ ] **Step 3: Create `download_data.py`** — downloads Olist dataset from Kaggle (or mirror) to `data/raw/`: olist_orders, olist_order_items, olist_products, olist_customers, olist_sellers, olist_geolocation, olist_order_payments, olist_order_reviews.
- [ ] **Step 4: Create `config.py`** — BaseSettings: data paths, MLflow URI, model registry, feature store DB, retrain schedule.
- [ ] **Step 5: Create `main.py`** — FastAPI app, lifespan, health endpoint.
- [ ] **Step 6: Create `docker-compose.yml`** — app, postgres, mlflow (with minio backend), prefect.
- [ ] **Step 7: Create CI workflow** — ruff, mypy, pytest; data validation test.
- [ ] **Step 8: Verify data download** — all 8 CSVs present, non-empty.
- [ ] **Step 9: Commit** `feat: scaffold Previsão Atraso ML pipeline`

---

### Task 2: Feature Engineering + Temporal Split

**Files:**
- Create: `previsao-atraso/src/previsao_atraso/features/engineering.py`
- Create: `previsao-atraso/src/previsao_atraso/features/validation.py`
- Create: `previsao-atraso/src/previsao_atraso/features/store.py`
- Create: `previsao-atraso/tests/test_features.py`
- Create: `previsao-atraso/data/processed/` (parquet output)

**Interfaces:**
- Consumes: raw CSVs from `data/raw/`.
- Produces: `features.parquet` (train), `features_test.parquet` (test); feature store tables in PostgreSQL.

- [ ] **Step 1: Write failing tests** — temporal split at 2018-06-01; no test row has order_purchase_timestamp before split; seller metrics only from pre-purchase history.
- [ ] **Step 2: Implement `load_raw_data()`** — reads 8 CSVs, parses timestamps, handles missing.
- [ ] **Step 3: Implement `compute_seller_metrics(history_cutoff)`** — for each seller at cutoff: total_orders, avg_delivery_days, delay_rate, cancellation_rate (only orders before cutoff).
- [ ] **Step 4: Implement `compute_customer_features()`** — customer state, city, order_count, avg_ticket.
- [ ] **Step 5: Implement `compute_product_features()`** — category, weight, dimensions, price_percentile.
- [ ] **Step 6: Implement `create_target()`** — `delayed = (actual_delivery - estimated_delivery) > 3 days`; `delay_days = max(0, actual - estimated)`.
- [ ] **Step 7: Implement temporal split** — `train = orders[purchase < '2018-06-01']`, `test = orders[purchase >= '2018-06-01']`.
- [ ] **Step 8: Implement feature store** — PostgreSQL tables: `features_train`, `features_test` with `order_id` PK.
- [ ] **Step 9: Run tests** — leakage test passes; features match expected schema.
- [ ] **Step 10: Commit** `feat: feature engineering with temporal split and no leakage`

---

### Task 3: Model Training + MLflow Tracking

**Files:**
- Create: `previsao-atraso/src/previsao_atraso/training/trainer.py`
- Create: `previsao-atraso/src/previsao_atraso/training/registry.py`
- Create: `previsao-atraso/src/previsao_atraso/training/baseline.py`
- Create: `previsao-atraso/tests/test_training.py`

**Interfaces:**
- Consumes: `features_train.parquet`, MLflow tracking URI.
- Produces: MLflow run with model artifact, metrics (AUC, PR-AUC, RMSE), params; model registered in MLflow Model Registry.

- [ ] **Step 1: Write failing tests** — LightGBM trains, logs to MLflow, AUC > baseline + 0.05; model loadable from registry.
- [ ] **Step 2: Implement `BaselineTrainer`** — LogisticRegression + StandardScaler; logs AUC, PR-AUC.
- [ ] **Step 3: Implement `LightGBMTrainer`** — `LGBMClassifier` with early_stopping_rounds=50; categorical features handling; logs params, metrics, feature importance.
- [ ] **Step 4: Implement MLflow integration** — `mlflow.start_run()`, log params/metrics/artifacts; `mlflow.sklearn.log_model` / `mlflow.lightgbm.log_model`.
- [ ] **Step 5: Implement Model Registry** — register best model as `previsao-atraso-champion`; stage transitions (Staging → Production).
- [ ] **Step 5: Implement comparison** — challenger vs champion on test set; promote if AUC improvement > 0.01.
- [ ] **Step 6: Run training** — `python -m previsao_atraso.training.trainer` produces MLflow run.
- [ ] **Step 7: Commit** `feat: LightGBM training with MLflow tracking and model registry`

---

### Task 4: FastAPI Serving + Inference

**Files:**
- Create: `previsao-atraso/src/previsao_atraso/serving/predictor.py`
- Create: `previsao-atraso/src/previsao_atraso/serving/api.py`
- Create: `previsao-atraso/src/previsao_atraso/serving/schemas.py`
- Create: `previsao-atraso/tests/test_serving.py`

**Interfaces:**
- Consumes: MLflow model (Production stage), feature store for seller/customer lookup.
- Produces: `POST /predict` → `{"order_id": "...", "risk_score": 0.73, "predicted_delay_days": 5.2, "confidence": "high", "model_version": "v3"}`.

- [ ] **Step 1: Write failing test** — `/predict` returns risk_score [0,1], delay_days ≥ 0, confidence in {low, medium, high}.
- [ ] **Step 2: Implement `ModelPredictor`** — loads model from MLflow (`models:/previsao-atraso-champion/Production`); caches in memory.
- [ ] **Step 3: Implement feature lookup** — given order features, enriches with seller/customer historical metrics from feature store.
- [ ] **Step 4: Implement confidence calibration** — Platt scaling or isotonic regression on validation set; maps probability to {low, medium, high}.
- [ ] **Step 5: Implement FastAPI routes** — `POST /predict` (single), `POST /predict/batch` (multiple); input validation with Pydantic.
- [ ] **Step 6: Run tests** — API responds < 100ms; predictions deterministic for same input.
- [ ] **Step 7: Commit** `feat: FastAPI serving with model loading and confidence calibration`

---

### Task 5: Evidently Monitoring + Drift Detection

**Files:**
- Create: `previsao-atraso/src/previsao_atraso/monitoring/drift.py`
- Create: `previsao-atraso/src/previsao_atraso/monitoring/reports.py`
- Create: `previsao-atraso/src/previsao_atraso/monitoring/scheduler.py`
- Create: `previsao-atraso/tests/test_monitoring.py`

**Interfaces:**
- Consumes: reference (train) data, current (production) predictions/features.
- Produces: Evidently HTML reports (data drift, target drift, model performance); saved to Minio; alerts if PSI > 0.1.

- [ ] **Step 1: Write failing test** — drift report generated; PSI > 0.1 flagged; report saved to Minio.
- [ ] **Step 2: Implement `DriftDetector`** — `evidently.report.Report([DataDriftPreset(), TargetDriftPreset()])` on feature columns; PSI per feature.
- [ ] **Step 3: Implement `PerformanceMonitor`** — `RegressionPerformanceReport` / `ClassificationPerformanceReport` when ground truth available (delayed).
- [ ] **Step 4: Implement scheduler** — Prefect flow runs daily: fetch last 24h predictions, generate reports, upload to Minio, alert if drift.
- [ ] **Step 5: Add monitoring endpoints** — `GET /monitoring/drift`, `GET /monitoring/performance`.
- [ ] **Step 6: Run tests** — reports generated, accessible via Minio.
- [ ] **Step 7: Commit** `feat: Evidently monitoring with drift detection and daily reports`

---

### Task 6: Retraining Pipeline + Orchestration

**Files:**
- Create: `previsao-atraso/src/previsao_atraso/retraining/pipeline.py`
- Create: `previsao-atraso/src/previsao_atraso/retraining/scheduler.py`
- Create: `previsao-atraso/prefect/flows/` (retrain flow)
- Create: `previsao-atraso/tests/test_retraining.py`

**Interfaces:**
- Consumes: production data (features + ground truth when available), MLflow registry.
- Produces: Challenger model trained; if AUC improvement > 0.01 → promote to Production.

- [ ] **Step 1: Write failing test** — monthly flow runs; challenger evaluated; promotion logic works.
- [ ] **Step 2: Implement `RetrainFlow`** (Prefect) — monthly trigger: fetch new labeled data → feature engineering → train challenger → evaluate on holdout → compare vs champion → promote if AUC_delta > 0.01.
- [ ] **Step 3: Implement data freshness check** — only retrain if > 1000 new labeled orders since last train.
- [ ] **Step 4: Implement rollback** — if promoted model degrades in production (monitored via Evidently), auto-rollback to previous champion.
- [ ] **Step 5: Run test flow** — manual trigger produces challenger, evaluates, promotes.
- [ ] **Step 6: Commit** `feat: monthly retraining pipeline with champion/challenger`

---

### Task 7: E2E Test, Docs, Demo

**Files:**
- Create: `previsao-atraso/src/previsao_atraso/e2e/test_e2e.py`
- Create: `previsao-atraso/README.md` (complete)
- Create: `previsao-atraso/CHANGELOG.md`
- Create: `previsao-atraso/scripts/demo.py`
- Create: `previsao-atraso/scripts/generate_sample_predictions.py`

**Interfaces:**
- Consumes: full pipeline.
- Produces: E2E test passing; demo script; documentation.

- [ ] **Step 1: E2E test** — raw data → features → train → serve → predict → monitor → drift → retrain.
- [ ] **Step 2: Complete README** — architecture, data, features, model, API, monitoring, retraining, run.
- [ ] **Step 3: Demo script** — loads sample orders, calls `/predict`, prints risk scores.
- [ ] **Step 4: Run full test suite** — `pytest -q` all pass.
- [ ] **Step 5: Commit** `feat: E2E validation, docs, and demo`

---

## Checkpoint: After Task 2 (Features)

- [ ] Temporal split at 2018-06-01 verified (no leakage)
- [ ] Seller metrics only from pre-purchase history
- [ ] Feature store populated

## Checkpoint: After Task 3 (Training)

- [ ] LightGBM AUC > LogisticRegression AUC + 0.05
- [ ] Model registered in MLflow, loadable
- [ ] Feature importance saved

## Checkpoint: After Task 5 (Monitoring)

- [ ] Daily drift reports generated
- [ ] PSI > 0.1 triggers alert
- [ ] Reports accessible via Minio

## Checkpoint: After Task 6 (Retraining)

- [ ] Monthly flow runs end-to-end
- [ ] Challenger promoted only if AUC_delta > 0.01
- [ ] Rollback works on degradation