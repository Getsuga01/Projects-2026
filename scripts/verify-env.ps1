<#
.SYNOPSIS
    Verify development environment for Portfolio Senior 2026

.DESCRIPTION
    Checks all required tools for the 5 projects in this portfolio.
    Exits with code 0 if all required tools are available, 1 otherwise.

.EXAMPLE
    .\scripts\verify-env.ps1
#>

param()

$ErrorActionPreference = "Stop"

$Green = [ConsoleColor]::Green
$Red = [ConsoleColor]::Red
$Yellow = [ConsoleColor]::Yellow
$Blue = [ConsoleColor]::Blue
$Default = [ConsoleColor]::Gray

function Write-Color {
    param([string]$Message, [ConsoleColor]$Color = $Default)
    $original = $Host.UI.RawUI.ForegroundColor
    $Host.UI.RawUI.ForegroundColor = $Color
    Write-Host $Message
    $Host.UI.RawUI.ForegroundColor = $original
}

function Check-Command {
    param(
        [string]$Command,
        [string]$MinVersion = "",
        [string]$VersionFlag = "--version",
        [string]$Project = ""
    )

    try {
        $result = & $Command $VersionFlag 2>&1 | Select-Object -First 1
        if ($LASTEXITCODE -eq 0) {
            Write-Color "  ✓ $Command: $result $([string]::IsNullOrWhiteSpace($Project) ? "" : " ($Project)")" -Color $Green
            return $true
        }
    } catch { }

    Write-Color "  ✗ $Command: NOT FOUND $([string]::IsNullOrWhiteSpace($Project) ? "" : "(required for $Project)")" -Color $Red
    return $false
}

function Check-Docker {
    try {
        $result = docker --version 2>&1 | Select-Object -First 1
        if ($LASTEXITCODE -eq 0) {
            if (docker info 2>&1 | Out-Null) {
                Write-Color "  ✓ docker: $result (daemon running)" -Color $Green
                return $true
            } else {
                Write-Color "  ⚠ docker: $result (daemon NOT running)" -Color $Yellow
                return $false
            }
        }
    } catch { }
    Write-Color "  ✗ docker: NOT FOUND" -Color $Red
    return $false
}

function Check-DockerCompose {
    try {
        $result = docker compose version 2>&1 | Select-Object -First 1
        if ($LASTEXITCODE -eq 0) {
            Write-Color "  ✓ docker compose: $result" -Color $Green
            return $true
        }
    } catch { }

    try {
        $result = docker-compose --version 2>&1 | Select-Object -First 1
        if ($LASTEXITCODE -eq 0) {
            Write-Color "  ✓ docker-compose: $result (legacy)" -Color $Green
            return $true
        }
    } catch { }

    Write-Color "  ✗ docker compose: NOT FOUND" -Color $Red
    return $false
}

$failed = 0

Write-Color "========================================" -Color $Blue
Write-Color "  Portfolio Senior 2026 - Env Check     " -Color $Blue
Write-Color "========================================" -Color $Blue
Write-Host ""

Write-Color "--- Core Tools ---" -Color $Blue
Check-Docker; if (-not $?) { $failed++ }
Check-Command "git" "" "--version" "all"; if (-not $?) { $failed++ }
Check-Command "curl" "" "--version" "all"; if (-not $?) { $failed++ }

Write-Host ""
Write-Color "--- P1: Java Spring Boot ---" -Color $Blue
Check-Command "java" "" "--version" "order-orchestration"; if (-not $?) { $failed++ }
Check-Command "mvn" "" "--version" "order-orchestration"; if (-not $?) { $failed++ }

Write-Host ""
Write-Color "--- P2: .NET 9 ---" -Color $Blue
Check-Command "dotnet" "" "--version" "api-gateway-platform"; if (-not $?) { $failed++ }

Write-Host ""
Write-Color "--- P3: Python 3.11+ ---" -Color $Blue
Check-Command "python" "" "--version" "rag-assistant"; if (-not $?) { $failed++ }
Check-Command "pip" "" "--version" "rag-assistant"; if (-not $?) { $failed++ }

Write-Host ""
Write-Color "--- P4: Go 1.23+ ---" -Color $Blue
Check-Command "go" "" "version" "telemetry-pipeline"; if (-not $?) { $failed++ }

Write-Host ""
Write-Color "--- P5: IaC (Terraform/Helm/K8s) ---" -Color $Blue
$tfOk = (Check-Command "tofu" "" "version" "delivery-platform") -or (Check-Command "terraform" "" "version" "delivery-platform")
if (-not $tfOk) { $failed++ }
Check-Command "helm" "" "version" "delivery-platform"; if (-not $?) { $failed++ }
Check-Command "kind" "" "version" "delivery-platform"; if (-not $?) { $failed++ }
Check-Command "kubectl" "" "version --client" "delivery-platform"; if (-not $?) { $failed++ }
Check-Command "conftest" "" "version" "delivery-platform"; if (-not $?) { $failed++ }

Write-Host ""
Write-Color "--- Optional but Recommended ---" -Color $Blue
Check-Command "golangci-lint" "" "version" "telemetry-pipeline" # optional
Check-Command "trivy" "" "version" "all" # optional
Check-Command "ruff" "" "version" "rag-assistant" # optional
Check-Command "mypy" "" "version" "rag-assistant" # optional
Check-Command "k6" "" "version" "telemetry-pipeline" # optional

Write-Host ""
Write-Color "========================================" -Color $Blue
if ($failed -eq 0) {
    Write-Color "✓ All required tools are available!" -Color $Green
    exit 0
} else {
    Write-Color "✗ $failed required tool(s) missing" -Color $Red
    Write-Color "Install missing tools and re-run." -Color $Yellow
    exit 1
}