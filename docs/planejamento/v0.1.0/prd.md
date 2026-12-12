---
title: "PRD da brasil4j v0.1.0"
template: prd
status: final
updated: 2026-12-12
---

# PRD da brasil4j v0.1.0

> Planejamento retrospectivo. A v0.1.0 foi publicada em 2026-11-26 na tag `v0.1.0` (`8a6780d`). Este PRD reconstrói, com o template `prd` do BMAD Method 7.1.0, o que a descoberta C1 e as Specs 001–003 decidiram. Não acrescenta decisão nova. A [descoberta](descoberta/c1/README.md) e as specs prevalecem.

## Problema e usuários

Desenvolvedores Java e Kotlin que cadastram empresas e pessoas precisam interpretar CNPJ e CPF sem perder zeros, sem aceitar apresentações ambíguas e sem confundir formato com dígito verificador. O primeiro caso investigado foi o cadastro de empresas do Obrigações Core, que aceitava representações que uma entrada estrita rejeitaria ([C1](descoberta/c1/README.md), [inventário](descoberta/c1/inventario.md)).

## Resultados e medidas

| Resultado | Aceite verificável | Evidência |
|---|---|---|
| R1 · Fundação consumível | Dois JARs produzidos em JDK 8 e 21, núcleo só com o JDK em runtime e bytecode 52. | [Spec 001](../../../specs/001-fundacao/spec.md), SC-001 e SC-002 |
| R2 · CNPJ canônico | A matriz original de 27 casos é reproduzida no modo padrão. Java e Kotlin demonstram valor e modos em JDK 8 e 21. | [Spec 002](../../../specs/002-cnpj/spec.md), SC-001 e SC-002; [matriz](descoberta/c1/matriz-cnpj.md) |
| R3 · CPF com DV opcional | A conferência numérica reproduz o exemplo do manual da e-Financeira. Java e Kotlin concordam no modo padrão, no explícito, no canônico e na representação segura. | [Spec 003](../../../specs/003-cpf/spec.md), SC-001 e SC-002 |

## Escopo e limites

A release entrega valores imutáveis de CNPJ (numérico e alfanumérico, modos `ALPHANUMERIC` padrão, `NUMERIC` e `FORMAT_ONLY`) e de CPF (formato por padrão, DV por opção explícita), com forma canônica, máscara, igualdade pelo documento e adaptador Kotlin delegado ao núcleo.

Ficam com o consumidor: existência, titularidade e situação cadastral; a decisão de adotar a biblioteca em cada serviço e a migração das diferenças de apresentação. NIS, calendário, referências fiscais e publicação no Central são incrementos posteriores ([requisitos](../../requisitos.md)).

## Invariantes e conceitos compartilhados

- Valores são imutáveis. A apresentação é validada antes de extrair o canônico, e zeros iniciais são preservados.
- O modo escolhido define a conferência de DV. Formato e DV são decisões distintas.
- A representação textual padrão do CPF oculta todos os dígitos.
- A API Java fornece o comportamento. Kotlin delega às mesmas regras.
- Nenhuma regra é chamada de oficial sem fonte confirmada em [fontes](../../fontes.md).

## Mapa de épicos

| Incremento | Resultado |
|---|---|
| 001 · Fundação JVM | Reator Maven com `brasil4j-core` e `brasil4j-kotlin`, namespace neutro, verificação em JDK 8/21, JaCoCo e DocLint. |
| 002 · CNPJ | Interpretação numérica e alfanumérica, três modos, formatação e valor Java/Kotlin. |
| 003 · CPF | Valor com formato padrão, DV numérico opcional, formatação e representação segura. |

A ordem e as dependências estão no [mapa de integração](mapa-integracao.md). As fronteiras técnicas estão na [arquitetura](arquitetura.md).

## Decisões adiadas e riscos

| Questão | Destino |
|---|---|
| Adoção no Obrigações Core e em outros consumidores | Decisão de cada mantenedor, com as diferenças de apresentação da [matriz](descoberta/c1/matriz-cnpj.md) explícitas. |
| Publicação no Maven Central | Spec 004, na [v0.2.0](../v0.2.0/prd.md). |
| Calendário, NIS e município | Retomada pós-CPF e CNPJ, na [v0.2.0](../v0.2.0/prd.md). |

## Descobertas da release

- [C1: visão geral](descoberta/c1/README.md) e [inventário de candidatos](descoberta/c1/inventario.md)
- [Matriz CNPJ](descoberta/c1/matriz-cnpj.md) e [proposta de spec do CNPJ](descoberta/c1/spec-cnpj-proposta.md)
- [Revisão da C1](descoberta/c1/revisao.md)
