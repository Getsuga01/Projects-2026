#!/usr/bin/env bash
# verify-env.sh - Verify development environment for Portfolio Senior 2026

set -euo pipefail

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

check_command() {
    local cmd=$1
    local min_version=$2
    local version_flag=${3:---version}
    local project=$4

    if command -v "$cmd" &> /dev/null; then
        local version=$($cmd $version_flag 2>&1 | head -n1)
        echo -e "${GREEN}✓${NC} $cmd: $version ${BLUE}($project)${NC}"
        return 0
    else
        echo -e "${RED}✗${NC} $cmd: NOT FOUND ${YELLOW}(required for $project)${NC}"
        return 1
    fi
}

check_docker() {
    if command -v docker &> /dev/null; then
        local version=$(docker --version)
        if docker info &> /dev/null; then
            echo -e "${GREEN}✓${NC} docker: $version (daemon running)"
            return 0
        else
            echo -e "${YELLOW}⚠${NC} docker: $version (daemon NOT running)"
            return 1
        fi
    else
        echo -e "${RED}✗${NC} docker: NOT FOUND"
        return 1
    fi
}

check_docker_compose() {
    if docker compose version &> /dev/null; then
        local version=$(docker compose version)
        echo -e "${GREEN}✓${NC} docker compose: $version"
        return 0
    elif command -v docker-compose &> /dev/null; then
        local version=$(docker-compose --version)
        echo -e "${GREEN}✓${NC} docker-compose: $version (legacy)"
        return 0
    else
        echo -e "${RED}✗${NC} docker compose: NOT FOUND"
        return 1
    fi
}

main() {
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}  Portfolio Senior 2026 - Env Check     ${NC}"
    echo -e "${BLUE}========================================${NC}"
    echo

    local failed=0

    echo -e "${BLUE}--- Core Tools ---${NC}"
    check_docker || ((failed++))
    check_docker_compose || ((failed++))
    check_command "git" "" "--version" "all" || ((failed++))
    check_command "curl" "" "--version" "all" || ((failed++))

    echo
    echo -e "${BLUE}--- P1: Java Spring Boot ---${NC}"
    check_command "java" "21" "--version" "order-orchestration" || ((failed++))
    check_command "mvn" "3.9" "--version" "order-orchestration" || ((failed++))

    echo
    echo -e "${BLUE}--- P2: .NET 9 ---${NC}"
    check_command "dotnet" "9.0" "--version" "api-gateway-platform" || ((failed++))

    echo
    echo -e "${BLUE}--- P3: Python 3.11+ ---${NC}"
    check_command "python3" "3.11" "--version" "rag-assistant" || ((failed++))
    check_command "pip" "" "--version" "rag-assistant" || ((failed++))

    echo
    echo -e "${BLUE}--- P4: Go 1.26+ ---${NC}"
    check_command "go" "1.26" "version" "telemetry-pipeline" || ((failed++))

    echo
    echo -e "${BLUE}--- P5: IaC (Terraform/Helm/K8s) ---${NC}"
    check_command "tofu" "1.9" "version" "delivery-platform" || check_command "terraform" "1.9" "version" "delivery-platform" || ((failed++))
    check_command "helm" "3.13" "version" "delivery-platform" || ((failed++))
    check_command "kind" "0.23" "version" "delivery-platform" || ((failed++))
    check_command "kubectl" "1.28" "version --client" "delivery-platform" || ((failed++))
    check_command "conftest" "0.52" "version" "delivery-platform" || ((failed++))

    echo
    echo -e "${BLUE}--- Optional but Recommended ---${NC}"
    check_command "golangci-lint" "" "version" "telemetry-pipeline" || true
    check_command "trivy" "" "version" "all" || true
    check_command "ruff" "" "version" "rag-assistant" || true
    check_command "mypy" "" "version" "rag-assistant" || true
    check_command "k6" "" "version" "telemetry-pipeline" || true

    echo
    echo -e "${BLUE}========================================${NC}"
    if [ $failed -eq 0 ]; then
        echo -e "${GREEN}✓ All required tools are available!${NC}"
        exit 0
    else
        echo -e "${RED}✗ $failed required tool(s) missing${NC}"
        echo -e "${YELLOW}Install missing tools and re-run.${NC}"
        exit 1
    fi
}

main "$@"