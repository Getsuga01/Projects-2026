---
tags: [skills, backend, arquitetura]
---

# 🏗️ Backend e Arquitetura

Voltar para [[00-Home|Home]] · [[01-Skills/Categorias|Categorias]]

## Fundamentos de arquitetura

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| architecture | 🔴 | Framework de decisões: requisitos, trade-offs, ADRs | Decisões de design |
| architecture-patterns | 🔴 | Clean, Hexagonal, DDD aplicados | Estruturar sistema |
| backend-architect | 🔴 | APIs escaláveis, microsserviços, sistemas distribuídos | Design de backend |
| architect-review | 🟡 | Revisão por arquiteto sênior | Review de arquitetura |
| monopoly | 🟡 | System design sênior: banco, escala, infra | Escala e resiliência |
| codebase-design | 🟡 | Vocabulário de deep modules, seams, testabilidade | Interfaces de módulos |
| tool-design | 🟡 | Ferramentas usáveis por agentes, reduction patterns | Criar tools/MCPs |
| server-management | 🟡 | Gestão de processos, monitoramento, scaling | Ops de servidor |

## APIs e contratos

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| api-designer | 🔴 | Especifica endpoints REST completos por domínio | Definir APIs |
| api-design-principles | 🟡 | Princípios REST/GraphQL: versionamento, paginação | Repassar design de API |
| api-patterns | 🟡 | REST vs GraphQL vs tRPC, formats | Escolha de estilo de API |
| api-and-interface-design | 🟡 | Contratos de tipos entre módulos | Front/back boundary |
| api-endpoint-builder | 🟡 | Endpoint production: validação, erro, auth | Implementar endpoint |
| api-analyzer | ⚪ | Valida se uma request (curl/headers) está correta | Debug de chamadas |
| api-documentation | 🟡 | OpenAPI specs, guias de dev | Documentar API |
| api-integration | 🔴 | Webhooks, event streaming, ETL, Pub/Sub | Integração entre serviços |
| openapi-spec-generation | 🟡 | Gerar/manter OpenAPI 3.1 a partir do código | Specs de API |
| graphql | 🟡 | (também em Frameworks) GraphQL seguro | API GraphQL |

## DDD e modelagem

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| domain-driven-design | 🔴 | Roteia DDD estratégico → tático → eventado | Projeto DDD |
| ddd-strategic-design | 🟡 | Subdomínios, bounded contexts, ubiquitous language | Modelagem estratégica |
| ddd-tactical-patterns | 🟡 | Entidades, VOs, aggregates, repositórios, eventos | Implementação tática |
| ddd-context-mapping | ⚪ | Mapear contexts e contratos de integração | Vários contexts |
| domain-modeling | 🟡 | Terminologia do domínio, ADRs de domínio | Pin down domínio |

## Microsserviços, filas e workflows

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| microservices-patterns | 🟡 | Boundaries, comunicação, resiliência distribuída | Quebrar monolito |
| service-mesh-expert | ⚪ | Istio, Linkerd, cloud-native networking | Mesh de serviços |
| workflow-orchestration-patterns | 🟡 | Temporal: design resiliente e durável | Workflows críticos |
| temporal-golang-pro | ⚪ | Temporal SDK Go: regras de determinismo | Workflow em Go |
| bullmq-specialist | 🟡 | Filas Redis para jobs assíncronos em Node | Background jobs Node |
| inngest | 🟡 | Jobs serverless-first, event-driven, durable | Background jobs serverless |
| projection-patterns | ⚪ | Read models e materialized views (CQRS) | Lado de leitura CQRS |

## Legado e refatoração

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| legacy-modernization ✅ | 🔴 | Strangler fig, branch by abstraction, characterization tests | Modernizar sistema legado |
| legacy-modernizer | 🟡 | Refatorar base antiga, migrar frameworks | Modernização geral |
| spec-mining ✅ | 🟡 | Arqueologia de código: specs EARS de sistemas sem doc | Onboarding/reverse engineering |
| codebase-cleanup-refactor-clean | 🟡 | Refatoração SOLID e clean code | Limpar código |
| code-refactoring-tech-debt | 🟡 | Identificar, quantificar e priorizar debt | Debt assessment |
| simplify-code | 🟡 | Revisar diff e simplificar com segurança | Pós-implementação |
| refactor (max) | ⚪ | Limpar código sem mudar comportamento | Cleanup comportamental |
| orchestrate-batch-refactor | 🟡 | Refactors grandes com packets e análise paralela | Refactor em escala |
| monorepo-architect | 🟡 | Nx, Turborepo, Bazel, Lerna | Monorepo |
| monorepo-management | 🟡 | Monorepos escaláveis com code sharing | Organizar monorepo |

## Qualidade de código e disciplina

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| clean-code | 🔴 | Princípios de Robert Martin aplicados | Sempre que codar |
| super-code | 🔴 | House style: código denso, correto, idiomático | Todas as tarefas de código |
| sharp-coder | 🟡 | Camada THINK cirúrgica + SPEAK compresso | Pedidos de brevidade/disciplina |
| uncle-bob-craft | 🟡 | Craft do Uncle Bob em review/refator | Review e arquitetura |
| invariant-guard | 🟡 | Contrato + invariante + edge cases ANTES do código | Algoritmos críticos |
| lemmaly | 🟡 | Declarar Big-O e estrutura ANTES de escrever loop | Queries e loops |
| mathguard | ⚪ | Escalada math-heavy para n ≥ 10⁶ (Bloom, HLL, FFT) | Volume massivo |
| complexity-cuts | 🟡 | Reduzir Big-O com verify-revert-stop | Otimizar complexidade |
| error-handling-patterns | 🟡 | Estratégias robustas de erro | Resiliência |
| memory-safety-patterns | ⚪ | RAII, ownership, smart pointers | C++/Rust seguro |
| zod-validation-expert | 🟡 | Zod: schemas, erros custom, integração | Validação TS |
| fp-ts-pragmatic | ⚪ | fp-ts pragmático 80/20 | FP em TS |
| fp-ts-errors / fp-ts-react / fp-types-ref / fp-option-ref / fp-either-ref / fp-pipe-ref | ⚪ | Referência rápida da família fp-ts | Uso de fp-ts |

## Papéis de pipeline de entrega

Skills que encarnam papéis de um time de engenharia (úteis em flows multi-agente):

| Skill | Class. | Papel |
|---|---|---|
| rex | 🟡 | Especifica requisitos sem ambiguidade |
| aria | 🟡 | Modela dados, contratos API e fundação |
| alex | 🟡 | Plano de implementação com dependências |
| mason | 🟡 | Escreve código alinhado à arquitetura |
| quinn | 🟡 | Escreve e executa suítes de teste |
| luna | 🟡 | Revisa correção, segurança e confiabilidade |
| max | ⚪ | Limpa código sem mudar comportamento |
