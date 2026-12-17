---
tags: [melhorias, testes, skills]
---

# 🧪 Novas Skills — Registro de Testes

Voltar para [[00-Home|Home]] · Metodologia: skill `writing-skills` (TDD aplicado a skills — skills de referência são testadas por retrieval).

## portfolio-conventions — 2026-12-15

**Local**: `.opencode/skills/portfolio-conventions/SKILL.md` (skill de projeto, versionada no repo)
**Tipo**: Reference (mapa de convenções do mono-repo)
**Fonte dos fatos**: relatório do agente de exploração (mapeamento com evidência arquivo:linha) + leitura própria do `Makefile` raiz e `.tool-versions`

### Teste GREEN (retrieval com subagent fresh)

Protocolo: subagent leu **apenas** o SKILL.md e respondeu 6 perguntas; respostas conferidas contra o relatório de mapeamento.

| # | Pergunta | Resposta do subagent | Veredito |
|---|---|---|---|
| 1 | Comando de testes unitários do Go (P4) | `go test -v -race ./internal/...` | ✅ |
| 2 | Versões asdf de Java e Python | 21.0.2-temurin / 3.11.7 | ✅ |
| 3 | Onde adicionar endpoint no gateway .NET + testes | `src/ApiGateway/Endpoints` + `test/ApiGateway.Tests/` | ✅ |
| 4 | Tamanho de PR e merge | <200 ideal, >500 dividir, squash and merge | ✅ |
| 5 | Confiar na lista de ADRs do README raiz | Não — só existe 1 ADR por projeto | ✅ |
| 6 | Como subir o delivery-platform | `make kind-up` (não docker-up) | ✅ |

**6/6 corretas.** Bônus: o subagent notou por conta própria que o layout de testes do P2 não tem subpasta `Endpoints/` (só o código tem) — observação real do repo, não falha da skill.

### Observações para a próxima revisão

- A skill lista 9 inconsistências do repo como "gotchas" — quando alguma for corrigida, atualizá-la (a skill é a fonte viva dessas correções)
- Se novos subprojetos forem adicionados ao mono-repo, atualizar: Mapa, Comandos por stack, Layout, Toolchain
- Agentes integrados: `coder` e `qa-tester` carregam esta skill como primeiro passo (prompt atualizado em 2026-12-15)
