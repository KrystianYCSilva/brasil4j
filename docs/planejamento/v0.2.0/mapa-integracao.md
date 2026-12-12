---
title: "Mapa de integração da v0.2.0"
template: po-initiative-map
status: final
updated: 2026-12-12
---

# Mapa de integração da v0.2.0

> Registro retrospectivo. As specs foram integradas de `1a0d045` a `8e94704` e publicadas na tag `v0.2.0` em 2026-11-26.

## Base, estado e pré-requisitos

A base é a [v0.1.0](../v0.1.0/mapa-integracao.md), em `8a6780d`. A [retomada da C1](descoberta/c1/retomada.md) escolheu o código municipal como próxima spec e o [roteiro de expansão](descoberta/c1/roteiro-expansao.md) ordenou as ondas seguintes. O [fechamento da C1](descoberta/c1/fechamento-expansao.md) registra os pareceres de Claude e Antigravity sobre a Spec 005 e o aceite do mantenedor em 2026-11-26.

| Spec | Entrega | Precisa de | Estado na tag |
|---|---|---|---|
| 004 | Bundle para Maven Central | v0.1.0 publicada | Aprovada; bundle local validado, envio manual |
| 005 | Código IBGE de município e UF | — | Aprovada e publicada |

```mermaid
flowchart LR
  V010["v0.1.0 · tag 8a6780d"]
  S004["004 · Bundle para Maven Central"]
  S005["005 · Código IBGE de município e UF"]
  V010 --> S004
  S004 -.->|JARs da v0.1.0 como baseline do japicmp| S005
```

## Sequência e pontos de decisão

- A 004 empacota a v0.1.0 já marcada, sem mover a tag. O envio ao Portal fica com o mantenedor.
- A 005 seguiu descoberta, pareceres independentes e aceite antes do código. A conferência local do japicmp usou os JARs da v0.1.0 do bundle da 004, conferidos por SHA-256. No CI (T010), a referência é reconstruída do commit `8a6780d` da tag v0.1.0.
- A [matriz NIS](descoberta/c1/nis-matriz.md) e o [inventário de expansão](descoberta/c1/inventario-expansao.csv) ficaram como descoberta, sem spec nesta release. Eles alimentam a [v0.3.0](../v0.3.0/mapa-integracao.md).

## Aceite e corte da release

A release reuniu as duas entregas do [PRD](prd.md). A evidência do corte são os critérios das specs, o `clean verify` em Corretto 8 e 21 com 345 testes por JDK depois da T011 da 005, o bytecode 52 e o japicmp sem quebras contra a v0.1.0. A confirmação da release dependia do workflow hospedado.
