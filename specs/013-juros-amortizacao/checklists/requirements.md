# Specification Quality Checklist: Juros, equivalência de taxas e amortização (Price e SAC)

**Purpose**: Validar completude e qualidade da especificação antes do planejamento
**Created**: 2026-11-28
**Feature**: [spec.md](../spec.md)

## Content Quality

- [x] Focada no valor para o consumidor e nas garantias matemáticas do domínio
- [x] Escrita para mantenedores e consumidores da biblioteca
- [x] Todas as seções obrigatórias completas (histórias, requisitos, critérios, premissas)

## Requirement Completeness

- [x] Nenhum marcador [NEEDS CLARIFICATION] restante (quatro decisões resolvidas em `## Clarifications`)
- [x] Requisitos testáveis e sem ambiguidade (`FR-001`–`FR-009`)
- [x] Critérios de sucesso mensuráveis (`SC-001`–`SC-004`)
- [x] Cenários de aceitação definidos para P1 e P2 com vetores numéricos verificados
- [x] Casos de borda identificados (prazo `0`, taxa `0%`, principal mínimo, prestação `<=` juros, políticas direcionais, limites de magnitude, escala de taxa)
- [x] Escopo delimitado (sem calendário de feriados, Selic/IPCA/CDI, IOF, TAC ou CET)
- [x] Dependências e premissas identificadas (independente da Spec 012; depende de `Dinheiro`, `Percentual` e `MetodoArredondamento`)

## Feature Readiness

- [x] Todos os requisitos funcionais têm critério de aceitação claro
- [x] Cenários cobrem os fluxos primários em Java e Kotlin
- [x] A feature atende os resultados mensuráveis dos critérios de sucesso
- [x] Proveniência (`V.2`, `V.5`, `V.6`): `F-24` e `F-25` como `CONVENCAO_TECNICA`, sem rótulo "oficial"
- [x] Nenhum detalhe de implementação vaza para as histórias de usuário (o algoritmo fica em `plan.md` e `research.md`)

## Notes

- Questão em aberto para o mantenedor (não bloqueia a spec): aceitar ou rejeitar cronogramas Price degenerados em que a prestação arredondada não excede os juros (ver `research.md` D7). Default adotado: aceitar e documentar.
