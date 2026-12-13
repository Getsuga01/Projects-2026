## Description
<!-- Provide a clear and concise description of the changes -->

## Related Issue
<!-- Link to the issue this PR addresses -->
Closes #

## Type of Change
<!-- Check all that apply -->
- [ ] Bug fix (non-breaking change which fixes an issue)
- [ ] New feature (non-breaking change which adds functionality)
- [ ] Breaking change (fix or feature that would cause existing functionality to not work as expected)
- [ ] Documentation update
- [ ] Refactoring (no functional changes)
- [ ] Performance improvement
- [ ] Security fix
- [ ] Test improvement
- [ ] CI/CD improvement
- [ ] Dependency update

## Project(s) Affected
<!-- Check all that apply -->
- [ ] order-orchestration (Java Spring Boot)
- [ ] api-gateway-platform (.NET)
- [ ] rag-assistant (Python FastAPI)
- [ ] telemetry-pipeline (Go)
- [ ] delivery-platform (Terraform/Helm)
- [ ] Cross-project / Infrastructure

## Changes Made
<!-- List the specific changes made -->
- 
- 
- 

## Testing
<!-- Describe how you tested your changes -->
### Unit Tests
- [ ] All existing tests pass
- [ ] New tests added for new functionality

### Integration Tests
- [ ] Integration tests pass
- [ ] Manual testing performed

### Test Commands Run
```bash
# Example commands run
# mvn test (Java)
# dotnet test (C#)
# pytest (Python)
# go test ./... (Go)
# helm lint && helm template (Helm)
# tofu fmt && tofu validate (Terraform)
```

## Observability
<!-- If applicable, describe observability changes -->
- [ ] Metrics added/updated
- [ ] Traces added/updated
- [ ] Logs added/updated
- [ ] Dashboards updated
- [ ] Alerts configured

## Security
<!-- Security considerations -->
- [ ] No secrets committed
- [ ] Input validation implemented
- [ ] Authentication/authorization verified
- [ ] Dependency vulnerabilities checked (`mvn dependency:check`, `dotnet list package --vulnerable`, `pip-audit`, `govulncheck`, `trivy`)

## Documentation
<!-- Documentation updates -->
- [ ] README updated
- [ ] API docs updated (OpenAPI/Swagger)
- [ ] Architecture decision record (ADR) added/updated
- [ ] CHANGELOG updated
- [ ] Code comments added where necessary

## Deployment
<!-- Deployment considerations -->
- [ ] Docker image builds successfully
- [ ] Helm chart renders correctly
- [ ] Terraform plan shows expected changes
- [ ] Database migrations included (if applicable)
- [ ] Backward compatibility maintained
- [ ] Rollback plan documented

## Screenshots / Logs
<!-- If applicable, add screenshots or relevant logs -->
| Before | After |
|--------|-------|
|        |       |

## Checklist
<!-- Final checklist before requesting review -->
- [ ] Code follows project style guidelines (ruff, google-java-format, dotnet format, gofmt)
- [ ] Self-review completed
- [ ] Comments added for complex logic
- [ ] No commented-out code left
- [ ] No debug logging left in production code
- [ ] Commit messages follow conventional commits
- [ ] Branch is up to date with main
- [ ] CI passes locally (or will pass in GitHub Actions)

## Reviewer Notes
<!-- Any specific areas you want reviewers to focus on -->