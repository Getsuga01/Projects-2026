.PHONY: help build test test-race lint fmt vet tidy docker-build docker-up docker-down docker-logs k6-run clean

# Default target
help:
	@echo "Telemetry Pipeline - Development Commands"
	@echo ""
	@echo "Build & Test:"
	@echo "  make build        - Build the binary"
	@echo "  make test         - Run unit tests"
	@echo "  make test-race    - Run tests with race detector"
	@echo "  make lint         - Run golangci-lint"
	@echo "  make fmt          - Format code with gofmt"
	@echo "  make vet          - Run go vet"
	@echo "  make tidy         - Run go mod tidy"
	@echo ""
	@echo "Docker:"
	@echo "  make docker-build - Build Docker image"
	@echo "  make docker-up    - Start all services with docker-compose"
	@echo "  make docker-down  - Stop all services and remove volumes"
	@echo "  make docker-logs  - Follow logs from all services"
	@echo ""
	@echo "Load Testing:"
	@echo "  make k6-run       - Run k6 load test against local services"
	@echo ""
	@echo "Cleanup:"
	@echo "  make clean        - Remove build artifacts"

# Build
build:
	CGO_ENABLED=0 go build -ldflags="-w -s -X main.buildVersion=$(shell git describe --tags --always --dirty 2>/dev/null || echo dev) -X main.buildCommit=$(shell git rev-parse --short HEAD 2>/dev/null || echo unknown) -X main.buildDate=$(shell date -u +%Y-%m-%dT%H:%M:%SZ)" -o bin/telemetry-pipeline ./cmd/server

# Testing
test:
	go test -v ./...

test-race:
	go test -v -race -coverprofile=coverage.out ./...

# Linting & Formatting
lint:
	golangci-lint run --timeout=5m

fmt:
	gofmt -w .

vet:
	go vet ./...

tidy:
	go mod tidy

# Docker
docker-build:
	docker build -t telemetry-pipeline:latest .

docker-up:
	docker compose up -d --wait

docker-down:
	docker compose down -v

docker-logs:
	docker compose logs -f

# Load Testing
k6-run:
	docker run --rm -i --network host grafana/k6 run - < tests/load/loadtest.js

# Cleanup
clean:
	rm -rf bin/ coverage.out
	docker compose down -v --remove-orphans 2>/dev/null || true

# Development
run:
	go run ./cmd/server

dev: docker-up run