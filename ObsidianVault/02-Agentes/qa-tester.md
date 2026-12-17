---
tags: [agente, qa, testes]
arquivo: .opencode/agents/qa-tester.md
---

# 🧪 qa-tester

Voltar para [[02-Agentes/Indice de Agentes|Índice de Agentes]]

**O que faz**: escreve/executa testes, finda suítes quebradas, valida qualidade. Meta: confiança verificável, não cobertura decorativa.
**Modo**: `all` · **Escrita**: ✅

## Fluxo
1. Carrega: `testing`, `test-driven-development`, `test-fixing` (suítes quebradas), `e2e-testing`, `k6-load-testing`, skill de testing da linguagem
2. **Diagnóstico primeiro**: roda a suíte, captura falhas reais, classifica produto vs teste vs ambiente — antes de mexer
3. Regras: testa comportamento público, mocks só na boundary, determinístico (sem sleep/rede real), nome `dado_cenario_resultado`, bug fix sempre ganha teste reprodutor
4. Prova: saída final colada (passed/failed). Nunca "testes OK" sem evidence

## Quando usar
"escreva testes pra isso", "faça os testes passarem", "isso está quebrado".

## Manutenção
Alinhar com [[01-Skills/Testes e QA]]; se ativar gates (`pre-ship-gate`), referenciar no prompt.
