---
tags: [skills, linguagens, frameworks]
---

# 💻 Linguagens e Frameworks

Voltar para [[00-Home|Home]] · [[01-Skills/Categorias|Categorias]]

Convenções opinionadas e guides por linguagem/framework. A maioria se ativa sozinha ao escrever/rever código naquela stack.

## TypeScript / JavaScript

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| typescript ✅ | 🔴 | Convenções TS: branded types, discriminated unions, `satisfies`, tsconfig estrito | Escrever/rever qualquer TS |
| javascript ✅ | 🔴 | Convenções JS/Node: ESM-first, error handling, AbortController, event loop | Escrever/rever JS ou Node |
| typescript-pro | 🟡 | TS avançado: generics, conditional types, mapped types, template literals | Tipos complexos de biblioteca |
| typescript-advanced-types | 🟡 | Guia aprofundado do type system do TS | Sistema de tipos elaborado |
| javascript-pro | 🟡 | JS moderno ES6+, async, APIs de browser/Node | Código JS avançado |
| modern-javascript-patterns | 🟡 | Programação funcional e padrões modernos em JS | Refatoração funcional |

## React & ecossistema

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| react ✅ | 🔴 | Convenções React 18/19: hooks, RSC, Suspense, memoização | Qualquer componente React |
| react-patterns | 🔴 | Padrões modernos: composição, performance, TS | Arquitetura de componentes |
| react-best-practices | 🟡 | Guia de performance da Vercel | Otimização React/Next |
| react-component-performance | 🟡 | Diagnóstico de componentes lentos | Performance fixes |
| react-modernization | ⚪ | Upgrade de versões, class→hooks, codemods | Migração de base legada |
| nextjs ✅ | 🔴 | Convenções App Router 14+: RSC, caching, Server Actions | Projeto Next.js |
| nextjs-app-router-patterns | 🟡 | Padrões completos do App Router | Estruturar apps Next |

## Outros frameworks web

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| angular | 🟡 | Angular 20+: signals, standalone, zoneless, SSR | Projeto Angular |
| angular-best-practices | 🟡 | Performance e boas práticas Angular | Otimizar Angular |
| angular-state-management | 🟡 | Signals, NgRx, RxJS | Estado em Angular |
| angular-ui-patterns | 🟡 | Loading states, erro, assíncrono | UI Angular |
| sveltekit | 🟡 | SvelteKit full-stack: rotas, SSR, form actions | Projeto Svelte |
| astro | 🟡 | Astro: zero JS, islands, MDX | Sites de conteúdo |
| hono | 🟡 | APIs ultrarrápidas em Workers/Deno/Bun/Node | Edge API |
| trpc-fullstack | 🟡 | tRPC end-to-end type-safe | API TypeScript interna |
| graphql | 🟡 | GraphQL com controles de segurança | API GraphQL |
| convex | 🟡 | Backend reativo: schema, subscriptions, auth | App realtime serverless |
| drizzle-orm-expert | 🟡 | Drizzle ORM: schema, queries, migrations | Camada de dados TS |
| nodejs-backend-patterns | 🔴 | Backend Node escalável e production-ready | API Node.js |

## Python

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| python ✅ | 🔴 | Python 3.11+: type hints, mypy, pytest, dataclasses, Poetry | Qualquer Python |
| python-fastapi-development | 🔴 | FastAPI: async, SQLAlchemy, Pydantic, auth | API Python |
| python-testing-patterns | 🟡 | pytest, fixtures, mocking, TDD | Testes Python |
| python-performance-optimization | 🟡 | cProfile, profilers, gargalos | Código Python lento |
| python-packaging | 🟡 | pyproject.toml, PyPI, empacotamento | Publicar pacote |
| async-python-patterns | 🟡 | asyncio, concorrência, async/await | Sistemas não-bloqueantes |
| uv-package-manager | 🟡 | uv: instalador/resolver rápido de pacotes | Gestão de deps Python |

## .NET / C#

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| csharp ✅ | 🔴 | C# 12/.NET 8+: nullable, records, Result pattern, CancellationToken | Qualquer C# |
| dotnet-core | 🟡 | Arquitetura .NET 8: clean architecture, CQRS, minimal APIs | Backend .NET |
| dotnet-backend | 🟡 | ASP.NET Core 8+: EF Core, auth, background jobs | Serviço ASP.NET |
| dotnet-backend-patterns | 🟡 | Padrões production-grade 2024/2025 | APIs .NET maduras |

## Go / Rust / JVM / Funcionais

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| go-concurrency-patterns | 🟡 | Goroutines, channels, sync, context | Concorrência Go |
| go-in-depth | ⚪ | Harness de pesquisa profunda sobre Go | Pesquisa técnica Go |
| grpc-golang | ⚪ | gRPC em Go: mTLS, streaming, Buf | Serviço gRPC |
| dbos-golang | ⚪ | DBOS: workflows duráveis em Go | Durability em Go |
| rust-async-patterns | ⚪ | Tokio, async traits, error handling | Async Rust |
| scala-pro | ⚪ | Scala enterprise: Pekko, Spark, ZIO | Scala |
| haskell-pro | ⚪ | Haskell: types puros, funcionais | Haskell |

## Mobile

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| android-dev | 🟡 | Android production: Kotlin, Flutter, RN, híbrido | App Android |
| android-jetpack-compose-expert | 🟡 | Jetpack Compose, estado, Material 3 | UI Android nativa |
| kotlin-coroutines-expert | ⚪ | Coroutines e Flow, concorrência estruturada | Kotlin assíncrono |
| flutter-expert | 🟡 | Flutter/Dart 3, widgets, multiplataforma | App Flutter |
| react-native-architecture | 🟡 | RN production: Expo, navegação, offline | App RN |
| react-native-skills | ⚪ | Skills/workflows RN | Tarefas RN específicas |
| swiftui-ui-patterns | 🟡 | Padrões SwiftUI: nav, sheets, estado async | App iOS/macOS |
| swiftui-view-refactor | 🟡 | Refatorar views em componentes menores | Reorganizar SwiftUI |
| swiftui-performance-audit | 🟡 | Auditoria de performance SwiftUI | iOS lento |
| swiftui-liquid-glass | ⚪ | APIs Liquid Glass com fallbacks | iOS 26 visual |
| swift-concurrency-expert | ⚪ | Actor isolation, violações Sendable | Concorrência Swift |
| macos-spm-app-packaging | ⚪ | Empacotar app macOS sem Xcode | Distribuição SPM |
| macos-menubar-tuist-app | ⚪ | App menubar SwiftUI com Tuist | App de barra macOS |

## Outras linguagens

| Skill | Class. | Descrição | Quando usar |
|---|---|---|---|
| laravel-expert | 🟡 | Laravel 10/11+ production-grade, clean architecture | Projeto PHP Laravel |
| skill-rails-upgrade | ⚪ | Avaliação de upgrade de apps Rails | Migrar Rails |
| dbos-typescript | ⚪ | DBOS: workflows duráveis em TS | Durability em Node |
| dbos-python | ⚪ | DBOS: workflows duráveis em Python | Durability em Python |
