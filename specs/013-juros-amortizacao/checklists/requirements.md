# Specification Quality Checklist: Juros, equivalência de taxas e amortização (Price e SAC)

**Purpose**: Validar completude e qualidade da especificação antes do planejamento
**Created**: 2026-11-28 · **Revised**: 2026-11-28 (revisão Codex e decisões do mantenedor)
**Feature**: [spec.md](../spec.md)

## Content Quality

- [x] Focada no valor para o consumidor e nas garantias matemáticas do domínio
- [x] Escrita para mantenedores e consumidores da biblioteca
- [x] Todas as seções obrigatórias completas (histórias, requisitos, critérios, premissas)

## Requirement Completeness

- [x] Nenhum marcador [NEEDS CLARIFICATION] restante; as decisões ficam em `## Clarifications`:
  - arredondamento único;
  - rota monetária `Percentual`;
  - Price degenerado rejeitado por padrão;
  - domínio de prazo;
  - fator simples `<= 0` rejeitado;
  - padrões substituíveis;
  - `aplicarSerie`;
  - base `252`.
- [x] Requisitos testáveis e sem ambiguidade (`FR-001`–`FR-010`)
- [x] Critérios de sucesso mensuráveis (`SC-001`–`SC-004`), incluindo o oráculo independente do Price e as customizações de consumidor
- [x] Cenários de aceitação definidos para P1 e P2, com vetores verificados nos JDK 8 e 21, incluindo vetores de rejeição e de customização
- [x] Casos de borda identificados:
  - prazo `0`; taxa `0%`; principal mínimo;
  - Price degenerado, rejeitado por padrão e aceito por regra;
  - políticas direcionais; limites de magnitude e de `38` dígitos;
  - taxa abaixo da resolução de `Percentual`.
- [x] Escopo delimitado (sem calendário de feriados, ajustes de datas, Selic/IPCA/CDI, IOF, TAC ou CET)
- [x] Dependências e premissas identificadas (independente da Spec 012; implementação sobre a API pós-015 (`ab25b44`), com nulos como `NullPointerException`, `RegraDominio`/`LimitesMonetarios` reusados e proveniência `F-25`/`F-26`; sem dependência de `identidade`, `AR-5`)

## Feature Readiness

- [x] Todos os requisitos funcionais têm critério de aceitação claro
- [x] Cenários cobrem os fluxos primários e as customizações em Java e Kotlin
- [x] A feature atende os resultados mensuráveis dos critérios de sucesso
- [x] Proveniência (`V.2`, `V.5`, `V.6`): `F-25` e `F-26` como `CONVENCAO_TECNICA`; o localizador B3 será conferido antes de citar; nenhum rótulo "oficial"
- [x] Nenhum detalhe de implementação vaza para as histórias de usuário (o algoritmo fica em `research.md` e `plan.md`)

## Notes

- Questão do Price degenerado encerrada pelo mantenedor: rejeitado por padrão, com regra substituível (`research.md` D7, D17).
- Limites e rejeições são padrões seguros, não travas. As invariantes universais dos cronogramas e os tetos de representação não são substituíveis.
