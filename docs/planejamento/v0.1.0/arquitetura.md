---
title: "Arquitetura transversal da v0.1.0"
template: arch-spine
status: final
updated: 2026-12-12
---

# Arquitetura transversal da v0.1.0

> Reconstrução retrospectiva do desenho em vigor na tag `v0.1.0` (`8a6780d`), sob a constituição 0.4.0 da época. A [arquitetura vigente](../../arquitetura.md) e a [constituição atual](../../../.specify/memory/constitution.md) prevalecem para trabalho novo.

## Contexto e invariantes

É a primeira release: não há base anterior a preservar. A constituição 0.4.0 fixou cinco princípios: SDD (contrato antes do código), DDD (invariantes e fronteiras), TDD (uma invariante por ciclo), plataforma e qualidade, e proveniência e escopo. CNPJ e CPF são valores imutáveis de Identidade Brasileira. Cadastro, titularidade e situação pertencem aos consumidores.

## Acoplamentos e fronteiras

| Decisão | Alcance | Risco coberto e critério |
|---|---|---|
| AD-1 · Dois artefatos | `brasil4j-core` depende só do JDK em runtime. `brasil4j-kotlin` depende do núcleo e da biblioteca padrão Kotlin. O consumidor escolhe o artefato pela linguagem. | Evita que Kotlin vire dependência de quem usa Java. Conferido pelas dependências dos POMs e pela execução dos JARs como consumidores. |
| AD-2 · Um pacote por documento | `identidade.cnpj` e `identidade.cpf` no núcleo. `kotlin.identidade` no adaptador. | A regra fica no tipo que detém a invariante. Novos contextos exigem demanda e contrato próprios. |
| AD-3 · Apresentação antes do canônico | A apresentação é validada antes de extrair o valor canônico. O modo define a conferência de DV. | Pontuação deslocada e máscara parcial são rejeitadas, como na [matriz](descoberta/c1/matriz-cnpj.md). Formato e DV não se misturam. |
| AD-4 · Kotlin como adaptador | Value classes e extensões delegam ao núcleo. | Uma só fonte para cada regra. Os testes de paridade Java/Kotlin cobrem modo padrão, modo explícito, canônico e representação segura. |
| AD-5 · Privacidade no texto padrão | O `toString()` do CPF oculta todos os dígitos. | Evita vazamento em logs. O acesso integral fica nas operações explícitas. |

## Contratos, stack e operações

Maven Wrapper, Java 8 (`release 8`, bytecode 52) e execução verificada em JDK 8 e 21 pelo workflow `verify.yml`, que roda `clean verify` e `scripts/check-bytecode.py`. JaCoCo por módulo e JavaDoc com DocLint. Os testes de integração exercitam os JARs como consumidores Java e Kotlin. As APIs detalhadas vivem nos contratos das [Specs 001](../../../specs/001-fundacao/spec.md), [002](../../../specs/002-cnpj/spec.md) e [003](../../../specs/003-cpf/spec.md). Fontes e vetores ficam em [fontes](../../fontes.md).

## Decisões em aberto na época

- Compatibilidade de API entre versões ainda sem gate: o japicmp entra a partir da v0.2.0.
- Publicação no Central sem perfil próprio: a [Spec 004](../../../specs/004-publicacao-central/spec.md) prepara o bundle da v0.1.0 na [v0.2.0](../v0.2.0/arquitetura.md).

Os desdobramentos por incremento seguem no [PRD](prd.md) e no [mapa](mapa-integracao.md).
