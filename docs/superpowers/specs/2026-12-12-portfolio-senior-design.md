# Design do portfólio sênior — cinco projetos de destaque

**Data:** 2026-12-12  
**Autor:** você (assistente)  
**Status:** Proposto — aguardando sua aprovação antes de qualquer construção/scaffolding  
**Público-alvo do portfólio:** vagas de backend sênior, plataforma, arquitetura distribuída e IA aplicada  

---

## 1. Intenção e por quê

Linguagem sozinha não diferencia um desenvolvedor sênior. O que diferencia, segundo as fontes consultadas, é **tomar decisão de arquitetura, operar com segurança, observar o sistema em produção-like e mitigar riscos de IA/agentes** antes de entregar código.

O portfólio deve conter cinco projetos independentes, cada um com um escopo que uma pessoa consegue entregar, mas com evidências de nível sênior: ADRs, testes de contrato, resiliência, observabilidade OpenTelemetry, segurança por design, CI/CD e documentação de trade-offs. Nada será um CRUD genérico ou “todo list”.

## 2. Evidências de mercado usadas

| Fonte | Data | Achado relevante para o portfólio |
|---|---|---|
| Stack Overflow Developer Survey 2026 — Technology | 2026 | Python 58,0%, Java 27,6%, C# 27,1%; Postgres 57,9%; uso de LLM 71,8%; apenas 23,1% usaram ferramentas de segurança; 23,5% perderam tempo com problemas de segurança/privacidade. Linguagens tipadas estão subindo porque dão guardrails para código gerado por IA. Habilidade sênior mudou de “escrever linhas” para validar, arquitetar e depurar. |
| GitHub Octoverse 2025 | nov/2025 | Python continua dominante em IA/ML/dados; TypeScript subiu 66% por compatibilidade com ferramentas de IA. Escolha de linguagem agora é também decisão de compatibilidade com agentes. |
| Thoughtworks Technology Radar vol. 35 | nov/2026 | O “harness” do agente (memória, guardrails, feedback, avaliação, controle de acesso) é um produto próprio. Controles como sandboxing e threat modeling estão no ring Adopt. |
| CNCF + SlashData Q1 2026 | mar/2026 | 35% das organizações usam plataforma híbrida para cargas de IA; 28% têm time dedicado de plataforma; Helm, Backstage, kro, cert-manager, Keycloak e OPA estão em Adopt. |
| Temporal — State of Development 2026 | ago/2026 | Uso diário de agentes saltou 70,8%. Principais bloqueios: rastrear estado, depurar e custo. Segurança é o maior bloqueio para agentes autônomos (39,5%). Equipes de sucesso usam mais IA para design técnico e segurança. |
| OWASP Top 10 para LLMs 2025 / Agente 2026 | 2025–2026 | Injeção de prompt, vazamento de dados sensíveis, supply chain, envenenamento de dados/modelo, saída imprópria, agência excessiva, vazamento de system prompt, fraquezas de vetores/embedding, desinformação e consumo ilimitado. |
| PwC 2026 AI Jobs Barometer — Brasil | 2025/2026 | Postagens com IA no Brasil quase triplicaram (1,1% → 3,6% em 2025). Prêmio salarial médio de IA +62% global; TMT +84%, serviços financeiros +53%. Salários de referência BR 2026: back-end sênior médio R$ 12,4k–16,25k; cloud especialista ~R$ 21k; IA ~R$ 17,5k médio. |

**Implicação prática:** os projetos devem evidenciar Java Spring, .NET e Python, mas o diferencial será a camada ao redor: arquitetura distribuída, segurança de LLM/agente, plataforma/observabilidade e IA aplicada com guardrails.

## 3. Objetivos, não-objetivos e anti-objetivos

### Objetivos
- Cinco repositórios públicos, cada um com um problema de negócio claro e limitado.
- Pelo menos um projeto em Java Spring Boot, um em .NET e um em Python.
- Cada projeto conter: README executável, diagrama C4 simples, ADRs, Docker Compose para rodar localmente, pipeline CI, testes automatizados e observabilidade básica.
- Documentar decisões e trade-offs, não apenas o que foi feito.

### Não-objetivos
- Interface frontend polida (Swagger/fastapi docs ou API-first é suficiente).
- Escala de produção real com milhares de usuários concorrentes.
- Uso de dados reais de clientes ou PII real.
- Multirregião, multi-cloud ou licenças pagas de infraestrutura.

### Anti-objetivos
- Aplicativos “todo list”, CRUD puro ou tutoriais copiados.
- Microserviços prematuros sem fronteiras de domínio claras.
- IA apenas como “converse com um PDF” sem avaliação, guardrails ou custo controlado.

## 4. Restrições

- Desenvolvedor solo, tempo parcial para o portfólio.
- Infraestrutura local (Docker Compose/kind/minikube) e camadas gratuitas de nuvem apenas se houver deploy opcional.
- Nenhuma dependência de cartão de crédito ou SaaS pago obrigatório.
- Stacks definidas: Java Spring Boot, .NET, Python; os dois restantes podem ser Go e plataforma/IaC.
- Cada projeto deve ser concluível em aproximadamente 2–4 semanas de trabalho parcial, isoladamente.

## 5. Abordagens consideradas

| Abordagem | Descrição | Trade-off | Decisão |
|---|---|---|---|
| A. Um ecossistema único com cinco serviços integrados | Demonstra integração, mas aumenta acoplamento e risco de não terminar nada. | Alto esforço de integração, difícil isolar evidências por stack. | Rejeitada |
| B. Cinco produtos completos com frontend | Mais visual, mas repete autenticação/CRUD e tira tempo do backend sênior. | Baixa densidade de decisão de arquitetura por projeto. | Rejeitada |
| C. Dois projetos principais + três de apoio | Flagships com profundidade; apoio aprofunda IA, streaming e plataforma. | Exige escolher prioridade de entrega, mas é viável solo. | **Escolhida** |

## 6. Princípios arquitetônicos (skill: architecture)

1. Começar simples; adicionar complexidade somente quando provada necessária.
2. Microserviços somente com fronteiras de domínio claras e necessidade independente de escala; senão, monólito modular.
3. Event-driven somente se eventual consistência for aceitável.
4. Padrão Repository somente se a fonte de dados mudar com frequência; senão, ORM direto.
5. Cada decisão significativa deve ter um ADR com contexto, opções, trade-offs e gatilho de revisão.

## 7. Cinco projetos do portfólio

### P1 — Orquestração distribuída de pedidos e pagamentos (Java Spring Boot)

- **Stack:** Java 17/21, Spring Boot 3, Spring Cloud Stream + Kafka, PostgreSQL, Resilience4j, Micrometer + OpenTelemetry, ArchUnit, Testcontainers, GitHub Actions.
- **Domínio:** pedidos, pagamentos, estoque e notificações como contextos delimitados em monólito modular.
- **Padrões principais:** Saga (coreografada ou orquestrada), Outbox, idempotência, circuit breaker, versionamento de API, testes de contrato.
- **Por que se destaca:** mostra consistência vs disponibilidade, compensação de transações distribuídas, rastreamento distribuído e testes de integração com containers reais.
- **Entregáveis mínimos:** API de criação/pagamento de pedido, fila de eventos, replay de falhas, CI com testes, README com diagrama e ADR-001 (Saga vs transação distribuída).

### P2 — Plataforma de APIs segura e gerenciada (.NET)

- **Stack:** .NET 9/10, ASP.NET Core Minimal APIs, MediatR (CQRS leve), OpenAPI/Swagger, ASP.NET Core Identity/OpenID Connect, Polly (retry/circuit breaker), Serilog + OpenTelemetry, xUnit, Testcontainers, GitHub Actions.
- **Domínio:** gateway de APIs, autenticação/autorização, rate limiting, registro de contratos e health checks.
- **Padrões principais:** API como produto, autenticação por contrato, middleware de segurança, observabilidade estruturada, documentação de contrato.
- **Por que se destaca:** evidência de design de API, segurança por camadas, tratamento de falhas e métricas de operação, comuns em vagas .NET sênior/plataforma.
- **Entregáveis mínimos:** gateway com autenticação, rate limiting por cliente, OpenAPI publicado, CI com contrato de API, ADR-002 (JWT opaco vs JWT assinado).

### P3 — Assistente RAG de documentos com controles de segurança LLM (Python)

- **Stack:** Python 3.11+, FastAPI, LangGraph/Pydantic AI, PostgreSQL + pgvector, modelo de embeddings local ou provedor gratuito, OWASP Top 10 LLM 2025, avaliação (evals), Docker Compose.
- **Domínio:** consulta sobre documentos privados com citações, validação de entrada/saída, redação de PII, controle de custo e aprovação humana para ações do agente.
- **Padrões principais:** RAG, human-in-the-loop, guardrails de injeção de prompt, sanitização de saída, rate limiting por usuário, avaliação com golden set.
- **Por que se destaca:** alinha com OWASP, Thoughtworks e Temporal: segurança e governança de agente são escassos e valorizados. Mostra que você não apenas chama um LLM, mas opera o harness com avaliação.
- **Entregáveis mínimos:** ingestão de documentos, busca semântica, resposta com fontes, guarda contra injeção/PII, dashboard simples de custos/eval, ADR-003 (modelo frontier vs modelo local/open-weight).

### P4 — Pipeline de telemetria e detecção de anomalias em tempo real (Go)

- **Stack:** Go, HTTP/gRPC para ingestão, Redis Streams ou Kafka, PostgreSQL/TimescaleDB, Prometheus + OpenTelemetry, k6 para teste de carga, Docker Compose.
- **Domínio:** ingestão de eventos de dispositivos/serviços, buffer com backpressure, agregação por janela, detecção de anomalias estatística simples (z-score/EWMA), alerta.
- **Padrões principais:** backpressure, fila durável, eventual consistência, observabilidade, teste de carga, capacidade.
- **Por que se destaca:** complementa Java/.NET/Python com cloud-native e engenharia de plataforma; mostra operação de streaming sem complexidade desnecessária.
- **Entregáveis mínimos:** ingestor, consumidor, API de métricas, teste de carga documentado, alerta simulado, ADR-004 (at-least-once vs exactly-once).

### P5 — Plataforma de entrega e observabilidade como código (infraestrutura/IaC)

- **Stack:** Terraform/OpenTofu, Kubernetes manifests + Helm, GitHub Actions, ArgoCD opcional em kind/minikube, OpenTelemetry Collector, Prometheus, Grafana, Loki/Tempo, OPA para policy as code.
- **Domínio:** provisionamento de ambientes dev/staging, deploy canary, SLIs/SLOs, rastreamento, logs e métricas centralizados.
- **Padrões principais:** infraestrutura como código, policy as code, observabilidade como produto, separação de ambientes, segredos fora do repositório.
- **Por que se destaca:** alinha com CNCF e Thoughtworks: plataforma e observabilidade são tratadas como produto. Útil para vagas de DevOps/platform/backend sênior.
- **Entregáveis mínimos:** repositório com módulos Terraform, charts Helm, pipeline CI/CD, dashboards de exemplo, ADR-005 (self-managed vs serviço gerenciado de observabilidade).

## 8. Padrões comuns do portfólio

- Um repositório por projeto, com o mesmo modelo de README: problema, stack, decisões, como rodar, como testar, observabilidade, segurança, limitações e roadmap.
- Pasta `docs/adr/` com ADR-001 em diante por projeto.
- Docker Compose obrigatório para subir dependências localmente.
- Pipeline GitHub Actions: lint, build, testes, varredura de dependências e build de imagem.
- Nenhum segredo no git; variáveis de ambiente por exemplo (`.env.example`).
- Instrumentação OpenTelemetry mínima (traces e métricas) em todos os projetos de aplicação.
- Documentar pelo menos uma decisão de “não fizemos X por causa de Y” por projeto.

## 9. O que está deixado ao construtor

- Provedor de nuvem para deploy opcional (proposta: começar apenas local; deploy somente se você pedir).
- Provedor de modelo de IA para P3 (proposta: Ollama local ou camada gratuita, evitando custo; você pode trocar por OpenAI/Azure/AWS).
- Escopo de UI (proposta: API-first, sem frontend customizado).
- Orçamento de horas/semana por projeto.

Peço sua aprovação deste documento antes de qualquer scaffolding, código ou plano de implementação. Se aprovado, o próximo passo é gerar o plano de execução com a skill de planos.

---

**Fontes principais**  
https://survey.stackoverflow.co/2026/technology  
https://github.blog/news-insights/octoverse/typescript-python-and-the-ai-feedback-loop-changing-software-development  
https://www.thoughtworks.com/about-us/news/2026/thoughtworks-technology-radar-highlights-stronger-controls  
https://www.cncf.io/announcements/2026/03/24/cncf-and-slashdata-report-finds-platform-engineering-tools-maturing-as-organizations-prepare-for-ai-driven-infrastructure/  
https://cpfc.temporal.io/reports/state-of-development-2026.md  
https://genai.owasp.org/llm-top-10/  
https://pwc.com/gx/en/issues/artificial-intelligence/job-barometer/aijb-2026-brazil.pdf  
