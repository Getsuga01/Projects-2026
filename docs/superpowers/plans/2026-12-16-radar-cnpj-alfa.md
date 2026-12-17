# Radar CNPJ Alfa Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a CLI tool that scans Python code, SQL schemas, and CSV files to detect where CNPJ is treated as numeric (int/float/BigInteger/Numeric) instead of alphanumeric string, per Receita Federal's July 2026 change.

**Architecture:** Hybrid approach — Python `ast` module for Python files (stdlib, zero deps), tree-sitter for SQL (proper parsing of DDL), pandas for CSV (column type inference). Outputs JSON/Markdown report with file, line, column, severity, and fix suggestion. Publishes to PyPI via GitHub Action.

**Tech Stack:** Python 3.11+, `ast` (stdlib), `tree-sitter` + `tree-sitter-sql`, `pandas`, `click` for CLI, `rich` for pretty output, `pytest` for tests, GitHub Actions for CI/PyPI publish.

**Spec:** docs/superpowers/specs/2026-12-12-portfolio-senior-design.md (section P2 Radar CNPJ Alfa) + attached portfolio markdown

## Global Constraints

- Python 3.11 minimum; no external services required for core functionality.
- CLI-only; no frontend, no database, no web server.
- Single `pip install radar-cnpj-alfa` works; entry point `radar-cnpj`.
- Detects: Python type annotations (`int`, `float`, `BigInteger`, `Numeric`, `Decimal`), variable assignments, SQL column types (`BIGINT`, `NUMERIC`, `DECIMAL`, `INTEGER`), CSV column dtype inference.
- CNPJ validator follows Receita Federal algorithm (supports both 14-digit numeric and new alphanumeric formats).
- Output formats: human-readable (rich table), JSON, Markdown, SARIF (for GitHub Actions).
- False-positive suppression via `# radar-cnpj: ignore` comment on same line or preceding line.
- Tests: unit tests for each detector, integration test with sample repo, precision/recall metrics on fixtures.
- CI: lint (ruff), type-check (mypy), tests, build, PyPI publish on tag.
- No secrets in git; PyPI token via GitHub Environments.

## Review Focus

1. **Python `BigInteger`/`Numeric` from SQLAlchemy** — must detect `Column(BigInteger)` and `Column(Numeric)` as CNPJ-risk, not just bare `int`/`float`.
2. **SQL `NUMERIC(14)` vs `NUMERIC(14,2)`** — both are risky for CNPJ; the latter allows decimals which is also wrong.
3. **CSV with leading zeros** — a column like `00123456000199` inferred as integer loses leading zeros; must flag.
4. **False-positive suppression** — `# radar-cnpj: ignore` on same line or line before must silence that finding.
5. **Alphanumeric CNPJ validation** — validator must accept new format (letters in positions 9-12 per Receita spec) and reject invalid check digits.

---

### Task 1: Scaffold project, CI, and CLI entry point

**Files:**
- Create: `radar-cnpj-alfa/pyproject.toml`
- Create: `radar-cnpj-alfa/src/radar_cnpj/__init__.py`
- Create: `radar-cnpj-alfa/src/radar_cnpj/cli.py`
- Create: `radar-cnpj-alfa/src/radar_cnpj/models.py`
- Create: `radar-cnpj-alfa/tests/test_cli.py`
- Create: `radar-cnpj-alfa/.github/workflows/ci.yml`
- Create: `radar-cnpj-alfa/.github/workflows/publish.yml`
- Create: `radar-cnpj-alfa/README.md`
- Create: `radar-cnpj-alfa/.env.example`

**Interfaces:**
- Consumes: nothing (project root).
- Produces: runnable `radar-cnpj --help`; `pip install -e .` works; CI runs lint/type-check/tests on push/PR.

- [ ] **Step 1: Write failing test** — `test_cli.py` imports `cli` and asserts `cli.main(["--help"])` exits 0.

```python
def test_cli_help():
    from radar_cnpj.cli import main
    import sys
    try:
        main(["--help"])
    except SystemExit as e:
        assert e.code == 0
```

- [ ] **Step 2: Run test to verify it fails** — `pytest tests/test_cli.py::test_cli_help -v` → import error.

- [ ] **Step 3: Create `pyproject.toml`** with `[project]` (name, version, description, readme, requires-python, dependencies: click, rich, pandas, tree-sitter, tree-sitter-sql), `[project.optional-dependencies]` (dev: pytest, ruff, mypy, build, twine), `[project.entry-points]` (console_scripts: radar-cnpj = radar_cnpj.cli:main), `[tool.ruff]`, `[tool.mypy]`, `[tool.pytest.ini_options]`.

- [ ] **Step 4: Create `src/radar_cnpj/__init__.py`** with `__version__ = "0.1.0"`.

- [ ] **Step 5: Create `src/radar_cnpj/models.py`** with `Finding` dataclass (file, line, column, severity, message, rule_id, suggestion, suppressed: bool) and `OutputFormat` enum (RICH, JSON, MARKDOWN, SARIF).

- [ ] **Step 6: Create `src/radar_cnpj/cli.py`** with Click group, `scan` command (path, --format, --output, --exclude), `validate` command (cnpj string), `main()` entry point.

- [ ] **Step 7: Create `.github/workflows/ci.yml`** — on push/PR: checkout, setup-python, install deps (with dev extras), run `ruff check`, `mypy`, `pytest -q`.

- [ ] **Step 8: Create `.github/workflows/publish.yml`** — on tag `v*`: checkout, setup-python, install build/twine, `python -m build`, `twine upload` with PyPI token from env.

- [ ] **Step 9: Create `README.md`** with problem, install, usage examples, output formats, suppression, CI badge.

- [ ] **Step 10: Run test to verify it passes** — `pytest tests/test_cli.py::test_cli_help -v` → PASS.

- [ ] **Step 11: Commit** `feat: scaffold radar-cnpj-alfa project with CLI and CI`

---

### Task 2: CNPJ validator (Receita Federal algorithm)

**Files:**
- Create: `radar-cnpj-alfa/src/radar_cnpj/validator.py`
- Create: `radar-cnpj-alfa/tests/test_validator.py`

**Interfaces:**
- Consumes: nothing.
- Produces: `validate_cnpj(cnpj: str) -> bool` — returns True for valid CNPJ (both old 14-digit numeric and new alphanumeric formats), False otherwise.

- [ ] **Step 1: Write failing tests** — `test_validator.py` with parametrized cases:
  - Valid old: `"11222333000181"` → True
  - Valid new (alphanumeric): `"11222333A00181"` → True (example; real alphanumeric per Receita spec)
  - Invalid check digit: `"11222333000182"` → False
  - Wrong length: `"123"` → False
  - Non-alphanumeric: `"11.222.333/0001-81"` → False (raw only)

```python
@pytest.mark.parametrize("cnpj,expected", [
    ("11222333000181", True),
    ("11222333A00181", True),
    ("11222333000182", False),
    ("123", False),
    ("11.222.333/0001-81", False),
])
def test_validate_cnpj(cnpj, expected):
    from radar_cnpj.validator import validate_cnpj
    assert validate_cnpj(cnpj) == expected
```

- [ ] **Step 2: Run test to verify it fails** — `pytest tests/test_validator.py -v` → import error.

- [ ] **Step 3: Implement `validate_cnpj` in `validator.py`** — implement Receita Federal algorithm:
  1. Strip non-alphanumeric (if we want to accept formatted input, but spec says raw only — keep strict).
  2. For 14-char all-numeric: classic weight arrays [5,4,3,2,9,8,7,6,5,4,3,2] and [6,5,4,3,2,9,8,7,6,5,4,3,2].
  3. For alphanumeric: map A-Z to 10-35 per Receita spec, then same weights.
  4. Compute both check digits, compare.

- [ ] **Step 4: Run tests to verify they pass** — `pytest tests/test_validator.py -v` → PASS.

- [ ] **Step 5: Commit** `feat: add CNPJ validator with Receita Federal algorithm`

---

### Task 3: Python detector (ast-based)

**Files:**
- Create: `radar-cnpj-alfa/src/radar_cnpj/detectors/python_detector.py`
- Create: `radar-cnpj-alfa/tests/test_python_detector.py`
- Create: `radar-cnpj-alfa/tests/fixtures/python_samples/` (directory with sample files)

**Interfaces:**
- Consumes: `validator.validate_cnpj` (for variable value validation), `models.Finding`.
- Produces: `scan_python_file(path: Path) -> list[Finding]` — detects:
  - Type annotations: `cnpj: int`, `cnpj: float`, `cnpj: BigInteger`, `cnpj: Numeric`, `cnpj: Decimal`
  - Variable assignments: `cnpj = 12345678000199`, `cnpj = 12345678000199.0`
  - SQLAlchemy columns: `Column(BigInteger)`, `Column(Numeric)`, `Column(DECIMAL)`
  - Function signatures: `def process(cnpj: int)`
  - Class attributes: `cnpj: int = 0`
  - Respects `# radar-cnpj: ignore` on same line or previous line.

- [ ] **Step 1: Write failing tests** — `test_python_detector.py` with fixtures:
  - `fixtures/python_samples/basic_types.py` — annotations with int, float
  - `fixtures/python_samples/sqlalchemy_columns.py` — Column(BigInteger), Column(Numeric(14))
  - `fixtures/python_samples/suppressed.py` — line with `# radar-cnpj: ignore`
  - `fixtures/python_samples/valid_cnpj.py` — `cnpj = "11222333000181"` (string, should NOT flag)
  - Parametrized test asserting finding count, rule_id, line numbers.

```python
def test_detects_int_annotation(tmp_path):
    code = "cnpj: int = 0"
    f = tmp_path / "test.py"
    f.write_text(code)
    findings = scan_python_file(f)
    assert len(findings) == 1
    assert findings[0].rule_id == "PY-CNPJ-INT-ANNOTATION"
    assert findings[0].line == 1
```

- [ ] **Step 2: Run test to verify it fails** — `pytest tests/test_python_detector.py -v` → import error.

- [ ] **Step 3: Create fixture files** in `tests/fixtures/python_samples/`.

- [ ] **Step 4: Implement `scan_python_file` in `python_detector.py`** — use `ast.parse`, walk tree with `ast.NodeVisitor`:
  - Visit `AnnAssign` (annotations), `Assign` (assignments), `FunctionDef` (params), `ClassDef` (class attrs).
  - Check if target name matches CNPJ patterns (`cnpj`, `cpf_cnpj`, `doc`, `documento`).
  - For annotations: check if type is `int`, `float`, `BigInteger`, `Numeric`, `Decimal` (handle `ast.Name`, `ast.Attribute`, `ast.Subscript`).
  - For SQLAlchemy: detect `Call` to `Column` with `BigInteger`/`Numeric`/`DECIMAL` args.
  - For assignments: if value is `ast.Constant` with int/float, validate as potential CNPJ.
  - Check suppression comment on same line or previous line via `ast.get_source_segment` or linecache.

- [ ] **Step 5: Run tests to verify they pass** — `pytest tests/test_python_detector.py -v` → PASS.

- [ ] **Step 6: Commit** `feat: add Python detector with ast-based scanning`

---

### Task 4: SQL detector (tree-sitter-based)

**Files:**
- Create: `radar-cnpj-alfa/src/radar_cnpj/detectors/sql_detector.py`
- Create: `radar-cnpj-alfa/tests/test_sql_detector.py`
- Create: `radar-cnpj-alfa/tests/fixtures/sql_samples/` (directory with sample files)

**Interfaces:**
- Consumes: `models.Finding`, tree-sitter SQL parser.
- Produces: `scan_sql_file(path: Path) -> list[Finding]` — detects:
  - `CREATE TABLE` / `ALTER TABLE` column definitions with types: `BIGINT`, `BIGSERIAL`, `INTEGER`, `INT`, `SMALLINT`, `NUMERIC`, `DECIMAL`, `NUMBER`
  - Column names matching CNPJ patterns (`cnpj`, `cpf_cnpj`, `doc`, `documento`, `cnpj_cpf`)
  - `NUMERIC(14)` and `NUMERIC(14,2)` both flagged
  - Respects `-- radar-cnpj: ignore` SQL comment on same line or previous line.

- [ ] **Step 1: Write failing tests** — `test_sql_detector.py` with fixtures:
  - `fixtures/sql_samples/create_table.sql` — `cnpj BIGINT`, `cnpj NUMERIC(14)`
  - `fixtures/sql_samples/alter_table.sql` — `ALTER TABLE ADD COLUMN cnpj DECIMAL(14,2)`
  - `fixtures/sql_samples/suppressed.sql` -- `-- radar-cnpj: ignore`
  - `fixtures/sql_samples/valid_string.sql` — `cnpj VARCHAR(18)` (should NOT flag)

```python
def test_detects_bigint_column(tmp_path):
    code = "CREATE TABLE t (cnpj BIGINT);"
    f = tmp_path / "test.sql"
    f.write_text(code)
    findings = scan_sql_file(f)
    assert len(findings) == 1
    assert findings[0].rule_id == "SQL-CNPJ-BIGINT"
    assert findings[0].line == 1
```

- [ ] **Step 2: Run test to verify it fails** — `pytest tests/test_sql_detector.py -v` → import error.

- [ ] **Step 3: Create fixture files** in `tests/fixtures/sql_samples/`.

- [ ] **Step 4: Implement `scan_sql_file` in `sql_detector.py`** — use `tree_sitter` with `tree_sitter_sql`:
  - Parse file to tree.
  - Query for `column_definition` nodes, extract type and name.
  - Match type against risky types (case-insensitive).
  - Match column name against CNPJ patterns.
  - Check for `-- radar-cnpj: ignore` comment on same/previous line using tree-sitter comments or linecache.

- [ ] **Step 5: Run tests to verify they pass** — `pytest tests/test_sql_detector.py -v` → PASS.

- [ ] **Step 6: Commit** `feat: add SQL detector with tree-sitter parsing`

---

### Task 5: CSV detector (pandas-based)

**Files:**
- Create: `radar-cnpj-alfa/src/radar_cnpj/detectors/csv_detector.py`
- Create: `radar-cnpj-alfa/tests/test_csv_detector.py`
- Create: `radar-cnpj-alfa/tests/fixtures/csv_samples/` (directory with sample files)

**Interfaces:**
- Consumes: `models.Finding`, `pandas`.
- Produces: `scan_csv_file(path: Path) -> list[Finding]` — detects:
  - Columns with dtype `int64`, `float64`, `Int64`, `Float64` where column name matches CNPJ patterns.
  - Columns with object dtype but all values parse as integer (leading zeros lost).
  - Sample first 1000 rows for performance.
  - Does NOT flag string columns (even if they look like CNPJ).

- [ ] **Step 1: Write failing tests** — `test_csv_detector.py` with fixtures:
  - `fixtures/csv_samples/numeric_cnpj.csv` — column `cnpj` with int values
  - `fixtures/csv_samples/leading_zeros.csv` — column `cnpj` with `00123456000199` (reads as int)
  - `fixtures/csv_samples/string_cnpj.csv` — column `cnpj` with `"00123456000199"` (string, NOT flagged)
  - `fixtures/csv_samples/mixed.csv` — multiple columns, only CNPJ-named numeric flagged

```python
def test_detects_int_column(tmp_path):
    code = "cnpj\n11222333000181\n11222333000182"
    f = tmp_path / "test.csv"
    f.write_text(code)
    findings = scan_csv_file(f)
    assert len(findings) == 1
    assert findings[0].rule_id == "CSV-CNPJ-NUMERIC-COLUMN"
    assert findings[0].line == 0  # header line
```

- [ ] **Step 2: Run test to verify it fails** — `pytest tests/test_csv_detector.py -v` → import error.

- [ ] **Step 3: Create fixture files** in `tests/fixtures/csv_samples/`.

- [ ] **Step 4: Implement `scan_csv_file` in `csv_detector.py`** — use `pandas.read_csv` with `nrows=1000`, `dtype_backend="numpy_nullable"`:
  - Iterate columns; if name matches CNPJ pattern and dtype is numeric (int/float), flag.
  - If dtype is object, check if all non-null values are numeric strings (leading zeros case).
  - Return findings with line=0 (header), column=column_index.

- [ ] **Step 5: Run tests to verify they pass** — `pytest tests/test_csv_detector.py -v` → PASS.

- [ ] **Step 6: Commit** `feat: add CSV detector with pandas dtype inference`

---

### Task 6: Orchestrator, output formatters, and CLI integration

**Files:**
- Create: `radar-cnpj-alfa/src/radar_cnpj/orchestrator.py`
- Create: `radar-cnpj-alfa/src/radar_cnpj/formatters.py`
- Modify: `radar-cnpj-alfa/src/radar_cnpj/cli.py` (wire scan command)
- Create: `radar-cnpj-alfa/tests/test_orchestrator.py`
- Create: `radar-cnpj-alfa/tests/test_formatters.py`
- Create: `radar-cnpj-alfa/tests/fixtures/repo_sample/` (mixed Python/SQL/CSV)

**Interfaces:**
- Consumes: all three detectors, `models.Finding`, `models.OutputFormat`.
- Produces: `scan_path(path: Path, exclude_patterns: list[str]) -> list[Finding]` — walks directory, dispatches by extension (.py, .sql, .csv), aggregates findings, applies exclusion globs.
- Formatters: `format_findings(findings: list[Finding], format: OutputFormat) -> str` — RICH table, JSON, Markdown, SARIF.

- [ ] **Step 1: Write failing tests** — `test_orchestrator.py` scans `fixtures/repo_sample/`, asserts total findings per detector; `test_formatters.py` asserts each format produces valid output.

```python
def test_orchestrator_scans_mixed_repo(tmp_path):
    # fixture has 2 .py, 1 .sql, 1 .csv with known findings
    findings = scan_path(tmp_path / "repo_sample")
    assert len([f for f in findings if f.rule_id.startswith("PY-")]) == 3
    assert len([f for f in findings if f.rule_id.startswith("SQL-")]) == 2
    assert len([f for f in findings if f.rule_id.startswith("CSV-")]) == 1
```

- [ ] **Step 2: Run test to verify it fails** — `pytest tests/test_orchestrator.py tests/test_formatters.py -v` → import error.

- [ ] **Step 3: Implement `orchestrator.py`** — `scan_path` uses `pathlib.Path.rglob`, matches extensions, calls appropriate detector, collects findings, filters by exclude globs (fnmatch).

- [ ] **Step 4: Implement `formatters.py`** — four functions:
  - `format_rich(findings)` — rich Table with columns: File, Line, Col, Severity, Rule, Message.
  - `format_json(findings)` — list of dicts with all Finding fields.
  - `format_markdown(findings)` — markdown table grouped by file.
  - `format_sarif(findings)` — SARIF 2.1.0 schema for GitHub Actions.

- [ ] **Step 5: Wire `cli.py` scan command** — call `scan_path`, then `format_findings`, print or write to `--output` file.

- [ ] **Step 6: Create mixed fixture repo** in `tests/fixtures/repo_sample/` with Python, SQL, CSV files.

- [ ] **Step 7: Run tests to verify they pass** — `pytest tests/test_orchestrator.py tests/test_formatters.py -v` → PASS.

- [ ] **Step 8: Commit** `feat: add orchestrator, formatters, and CLI integration`

---

### Task 7: Metrics, precision/recall evaluation, and documentation

**Files:**
- Create: `radar-cnpj-alfa/src/radar_cnpj/metrics.py`
- Create: `radar-cnpj-alfa/tests/test_metrics.py`
- Create: `radar-cnpj-alfa/tests/fixtures/evaluation/` (ground truth dataset)
- Modify: `radar-cnpj-alfa/README.md` (add evaluation section, badges)
- Create: `radar-cnpj-alfa/CHANGELOG.md`

**Interfaces:**
- Consumes: `orchestrator.scan_path`, ground truth JSON (file, line, expected_rule_id).
- Produces: `evaluate(ground_truth_path: Path, scan_root: Path) -> dict` — precision, recall, F1 per rule_id and overall; prints confusion matrix.

- [ ] **Step 1: Write failing test** — `test_metrics.py` with small ground truth fixture, asserts precision/recall calculation.

```python
def test_precision_recall_calculation():
    from radar_cnpj.metrics import evaluate
    # ground truth: 5 true positives, scanner finds 6 (5 TP, 1 FP), misses 2 (2 FN)
    result = evaluate(...)
    assert result["precision"] == 5/6
    assert result["recall"] == 5/7
    assert result["f1"] == 2*5/6*5/7 / (5/6 + 5/7)
```

- [ ] **Step 2: Run test to verify it fails** — `pytest tests/test_metrics.py -v` → import error.

- [ ] **Step 3: Create ground truth fixture** — `tests/fixtures/evaluation/ground_truth.json` with 50+ annotated findings across Python/SQL/CSV.

- [ ] **Step 4: Implement `metrics.py`** — load ground truth, run scanner, match by (file, line, rule_id), compute TP/FP/FN, precision/recall/F1.

- [ ] **Step 5: Add `evaluate` CLI command** to `cli.py` — takes ground truth file and scan root, prints metrics table.

- [ ] **Step 6: Run evaluation on fixture** — `radar-cnpj evaluate tests/fixtures/evaluation/ground_truth.json tests/fixtures/evaluation/` — capture baseline metrics in README.

- [ ] **Step 7: Update README** with evaluation results, badges (CI, PyPI version, coverage), usage docs.

- [ ] **Step 8: Create `CHANGELOG.md`** with 0.1.0 entry.

- [ ] **Step 9: Run full test suite** — `pytest -q` → all PASS.

- [ ] **Step 10: Commit** `feat: add evaluation metrics, docs, and changelog`

---

### Task 8: PyPI publish verification and final polish

**Files:**
- Modify: `radar-cnpj-alfa/pyproject.toml` (final version bump)
- Verify: `.github/workflows/publish.yml`

**Interfaces:**
- Consumes: built package from Task 1 CI.
- Produces: published package on PyPI installable via `pip install radar-cnpj-alfa`.

- [ ] **Step 1: Build locally** — `python -m build` → dist/*.whl, dist/*.tar.gz.

- [ ] **Step 2: Test install from local wheel** — `pip install dist/radar_cnpj_alfa-0.1.0-py3-none-any.whl` → `radar-cnpj --help` works.

- [ ] **Step 3: Test scan on temp directory** — `radar-cnpj scan /tmp/test_repo --format json` → valid JSON.

- [ ] **Step 4: Tag and push** — `git tag v0.1.0 && git push origin v0.1.0` → triggers publish workflow.

- [ ] **Step 5: Verify PyPI publish** — wait for GitHub Action, then `pip install radar-cnpj-alfa` from clean env works.

- [ ] **Step 6: Commit** `chore: release v0.1.0`

---

## Checkpoint: After Tasks 1-3 (Core detectors + CLI)

- [ ] All unit tests pass: `pytest -q`
- [ ] CLI runs: `radar-cnpj scan . --format rich`
- [ ] CI passes on push

## Checkpoint: After Tasks 4-6 (All detectors + orchestration)

- [ ] Integration test on mixed repo passes
- [ ] All four output formats produce valid output
- [ ] SARIF output loads in GitHub Actions security tab

## Checkpoint: After Task 7 (Evaluation + docs)

- [ ] Precision ≥ 85%, Recall ≥ 80% on ground truth fixture
- [ ] README complete with badges, examples, evaluation results
- [ ] CHANGELOG.md exists

## Checkpoint: After Task 8 (Release)

- [ ] Package on PyPI
- [ ] Installable from PyPI in clean environment
- [ ] All CI workflows green