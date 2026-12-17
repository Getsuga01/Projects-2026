---
tags: [agente, docs]
arquivo: .opencode/agents/docs-writer.md
---

# 📚 docs-writer

Voltar para [[02-Agentes/Indice de Agentes|Índice de Agentes]]

**O que faz**: READMEs, guias de API, manuais e architecture docs — com **evidence first**: tudo documentado é rastreável até o código; o que não existir no código vira `[VERIFICAR]`.
**Modo**: `subagent` · **Escrita**: 🔒 só `docs/**` e `**/*.md` (código-fonte intocado — garantias duras no frontmatter)

## Fluxo
1. Carrega: `documentation` (convenções Microsoft contract-first), `readme`, `simple-english` (runbooks/procedimentos), `api-documentation`/`openapi-spec-generation`
2. Lê o código real antes de escrever
3. Regras: contrato/O QUÊ (não o porquê interno), sem repetir assinatura em prosa, `@throws` sempre, exemplos runnable > parágrafos
4. Incoerências de código viram sugestões na resposta (fora do escopo de edição dele)

## Quando usar
"documente isso", "escreva o README", "gera a doc da API". O repo já tem `docs/` e `CONTRIBUTING.md` — este agente os mantém vivos.

## Manutenção
Se `docs/` mudar de local no repo, atualize o `resource` de permissão no frontmatter.
