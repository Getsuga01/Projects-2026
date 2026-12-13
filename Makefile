# Makefile for Portfolio Senior 2026 (Root)
# Usage: make <target>

.PHONY: help verify all test lint fmt security docker-up docker-down clean ci-local

# Project directories
PROJECTS := order-orchestration api-gateway-platform rag-assistant telemetry-pipeline delivery-platform

help:
	@echo "Portfolio Senior 2026 - Root Makefile"
	@echo ""
	@echo "Global targets:"
	@echo "  help           - Show this help"
	@echo "  verify         - Run all CI checks for all projects"
	@echo "  test           - Run tests for all projects"
	@echo "  lint           - Lint all projects"
	@echo "  fmt            - Format all projects"
	@echo "  security       - Security scan all projects"
	@echo "  docker-up      - Start all services (where applicable)"
	@echo "  docker-down    - Stop all services"
	@echo "  clean          - Clean all build artifacts"
	@echo "  ci-local       - Run full CI pipeline locally"
	@echo ""
	@echo "Per-project targets (run from project directory):"
	@echo "  make -C order-orchestration <target>"
	@echo "  make -C api-gateway-platform <target>"
	@echo "  make -C rag-assistant <target>"
	@echo "  make -C telemetry-pipeline <target>"
	@echo "  make -C delivery-platform <target>"
	@echo ""
	@echo "Common per-project targets:"
	@echo "  build, test, lint, fmt, security, docker-up, docker-down, clean, verify"

verify:
	@for proj in $(PROJECTS); do \
		echo "=== Verifying $$proj ==="; \
		$(MAKE) -C $$proj verify || exit 1; \
	done
	@echo "All projects verified!"

test:
	@for proj in $(PROJECTS); do \
		echo "=== Testing $$proj ==="; \
		$(MAKE) -C $$proj test || exit 1; \
	done

lint:
	@for proj in $(PROJECTS); do \
		echo "=== Linting $$proj ==="; \
		$(MAKE) -C $$proj lint || exit 1; \
	done

fmt:
	@for proj in $(PROJECTS); do \
		echo "=== Formatting $$proj ==="; \
		$(MAKE) -C $$proj fmt || exit 1; \
	done

security:
	@for proj in $(PROJECTS); do \
		echo "=== Security scanning $$proj ==="; \
		$(MAKE) -C $$proj security || exit 1; \
	done

docker-up:
	@for proj in order-orchestration api-gateway-platform rag-assistant telemetry-pipeline; do \
		echo "=== Starting $$proj ==="; \
		$(MAKE) -C $$proj docker-up || exit 1; \
	done
	@echo "Note: delivery-platform uses 'make kind-up' instead"

docker-down:
	@for proj in order-orchestration api-gateway-platform rag-assistant telemetry-pipeline; do \
		echo "=== Stopping $$proj ==="; \
		$(MAKE) -C $$proj docker-down || true; \
	done

clean:
	@for proj in $(PROJECTS); do \
		echo "=== Cleaning $$proj ==="; \
		$(MAKE) -C $$proj clean || true; \
	done

ci-local: fmt lint test security
	@echo "Full local CI pipeline completed!"