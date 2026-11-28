---

description: "Task list for Spec 013 — Juros, equivalência de taxas e amortização (Price e SAC)"
---

# Tasks: Juros, equivalência de taxas e amortização (Price e SAC)

**Input**: Design documents from `specs/013-juros-amortizacao/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/api.md, quickstart.md, analysis.md

**Tests**: MANDATORY (constitution, principle III — TDD). Cada invariante recebe um teste escrito antes, executado em vermelho pelo motivo esperado (assertiva de comportamento, nunca erro de compilação), depois verde com a menor mudança e refatoração com a suíte verde. Registrar red/green/refactor em `analysis.md` (T044). Para tipos ainda inexistentes, a tarefa RED cria primeiro o esqueleto mínimo que compila e falha (`UnsupportedOperationException`).

**Organization**: Tarefas agrupadas por user story; `[P]` só entre tarefas de arquivos distintos e sem dependência.

**Gate de início**: a implementação (T004 em diante) só começa depois que a Spec 012 estiver integrada em `develop` (numeração `F-22`/`F-23` e documentos compartilhados).

## Format: `[ID] [P?] [Story] Description`

## Path Conventions

- Core: `brasil4j-core/src/main/java/io/github/brasil4j/financas/`; testes em `brasil4j-core/src/test/java/io/github/brasil4j/financas/`
- Kotlin: `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/financas/`; testes em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/financas/`
- Exemplos: `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/`

## Phase 0: Especificação e plano (concluída em 2026-11-28)

- [X] T001 Verificar de forma independente os vetores do rascunho Antigravity (`BigDecimal` de 100 dígitos, JDK 8 e 21) e registrar divergências em `research.md` D12; consolidar `spec.md` e `checklists/requirements.md`
- [X] T002 Produzir `plan.md`, `research.md`, `data-model.md`, `contracts/api.md` e `quickstart.md` com Constitution Check, Design Quality Gate e Design Decisions
- [X] T003 Gerar `tasks.md` e executar a análise de consistência pré-código registrando `analysis.md` (`I.1`)

## Phase 1: Setup

- [ ] T004 Aguardar a integração da Spec 012 em `develop`, rebasear `feature/013-juros-amortizacao` e registrar o commit base (`VII.1`)
- [ ] T005 Baseline: `./mvnw -B clean verify` em JDK 8 e 21 e PIT (`-Pmutation`) antes de qualquer código; anotar a pontuação base (`TQ-2`, `TQ-10`)
- [ ] T006 Revisar as Design Decisions do `plan.md` contra `.context/standards/review-checklist.md`; ajustar o plano antes do código (`VI`)
- [ ] T007 [P] Congelar os vetores de `research.md` (D3 a D9) em `brasil4j-core/src/test/java/io/github/brasil4j/financas/VetoresJuros.java` como constantes nomeadas e rastreáveis a `F-24`/`F-25` (`TQ-5`)

## Phase 2: Foundational (bloqueia as user stories)

**Purpose**: tempo e matemática de potência/raiz, compartilhados por `Juros` e Price.

- [ ] T008 TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/PrazoTest.java` e `ConvencaoDiasTest.java`: limites `0..100000` e `1..100000`, MDC (`45/30 == 3/2`), `ZERO`/`UM_PERIODO`, `isInteiro`, `compareTo`, `emPeriodos`, `toString`, `emDias` nas quatro bases e mensagens exatas (`assertThrowsExactly`, `TQ-6`)
- [ ] T009 GREEN/refatorar `Prazo.java` e `ConvencaoDias.java` em `brasil4j-core/src/main/java/io/github/brasil4j/financas/` com Javadoc completo (`JA-15`)
- [ ] T010 TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/PotenciaFracionariaTest.java`: potência inteira, raiz `q` com resíduo `x^q ≈ z` para `q` em `2, 12, 252, 100000`, estimativa inicial para `z` muito grande e muito pequeno, guarda `±180`, vetores `1.01^(3/2)`, `1.12^(1/12)`, `1.1365^(1/252)` idênticos em JDK 8 e 21, propriedade com bases e índices variados (`6` iterações bastam)
- [ ] T011 GREEN/refatorar `brasil4j-core/src/main/java/io/github/brasil4j/financas/PotenciaFracionaria.java` (pacote-privada, sem `BigDecimal.sqrt`, estimativa por `StrictMath`, complexidade `<= 10`)

**Checkpoint**: `Prazo` e a matemática de raiz verdes em JDK 8 e 21.

## Phase 3: User Story 1 — Juros simples e compostos sobre `Dinheiro` (P1)

**Independent Test**: vetores de `research.md` D3, D5 e D6 e a propriedade `montante - capital == juros`.

- [ ] T012 [US1] TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/JurosTest.java`: `PADRAO`, `Juros.com` (precisão `1..90`, `UNNECESSARY` e `null` rejeitados), `getPrecisaoIntermediaria`, `equals`/`hashCode`/`toString`
- [ ] T013 [US1] TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/JurosFatoresTest.java`: `fatorSimples`/`fatorComposto` com `1.01^12`, `1.01^(3/2)`, simples `1.015`, prazo `0`, taxa `0%`, taxas negativas, taxa `<= -100%`, fator fora de `10^±180`, argumentos nulos
- [ ] T014 [US1] TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/JurosMonetarioTest.java`: `jurosSimples`/`montanteSimples`/`jurosCompostos`/`montanteComposto` em `Real`, `Dolar`, `Euro`, `QuantiaMonetaria` e moedas de `0` e `3` casas; sete modos padrão e política customizada; política explícita retida; capital negativo; reconciliação exata; resultado acima de `38` dígitos; `R$ 1126.83`/`126.83`/`1015.04`/`1015.00`
- [ ] T015 [US1] GREEN `brasil4j-core/src/main/java/io/github/brasil4j/financas/Juros.java` (configuração, taxa efetiva única, fatores, operações monetárias) e `OperacoesTipadas.java` (pacote-privada); reuso de `AritmeticaMonetaria` e `Percentual`
- [ ] T016 [US1] Refatorar US1 com a suíte verde: complexidade `<= 10`, Javadoc DocLint, sem duplicação de `taxaEfetiva` (`DQ-2`, `DQ-12`); registrar red/green/refactor

**Checkpoint**: US1 funcional e testável sozinha.

## Phase 4: User Story 2 — Taxas equivalentes e séries (P1)

**Independent Test**: `12%` a.a. → a.m.; `13.65%` a.a. base `252` ida e volta; `1%` a.m. → `12.6825030131969720661201%`; série `[1%, 2%, 3%]`.

- [ ] T017 [US2] TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/JurosEquivalenciaTest.java`: `taxaEquivalente` (vetores de D3/D4/D9, `0%`, negativas, escala `> 40` reduzida, precisão limitada a `38`, `Juros.com` de `60` dígitos), `fatorAcumulado`, `taxaAcumulada`, `aplicarSerie` (`1061.11`/`61.11`, `1..10000` itens, lista vazia, nulos, taxa `<= -100%`)
- [ ] T018 [US2] GREEN em `Juros.java`: `taxaEquivalente`, `fatorAcumulado`, `taxaAcumulada`, `aplicarSerie` reaproveitando a taxa efetiva (`DQ-12`)
- [ ] T019 [P] [US2] `brasil4j-core/src/test/java/io/github/brasil4j/financas/JurosVetoresEquivalenceTest.java`: tabela de vetores congelados `34` dígitos (SC-001) e ida e volta por periodicidade; excluir `*EquivalenceTest` do PIT (`TQ-10`)

**Checkpoint**: US1 e US2 verdes em JDK 8 e 21.

## Phase 5: User Story 3 — Cronogramas Price e SAC (P1)

**Independent Test**: Price e SAC `R$ 1000.00`/`1%`/`12`; tabela de casos limites de `research.md` D7; contrato do consumidor.

- [ ] T020 [US3] TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/ParcelaAmortizacaoTest.java`: derivados `prestacao` e `saldoFinal`, rejeições (`numero < 1`, moedas diferentes, `saldoInicial < 0`, `juros < 0`, amortização `< 0` ou `> saldoInicial`, nulos), `equals`/`hashCode`/`toString`
- [ ] T021 [US3] GREEN `brasil4j-core/src/main/java/io/github/brasil4j/financas/ParcelaAmortizacao.java`
- [ ] T022 [US3] TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/CronogramaAmortizacaoTest.java`: encadeamento de saldos, numeração contígua, saldo final zero, principal `> 0`, taxa `>= 0%`, `1..1200` parcelas, cópia defensiva e lista imutável, totais, quitação antecipada com parcelas zeradas, `equals`/`hashCode`/`toString`
- [ ] T023 [US3] GREEN `brasil4j-core/src/main/java/io/github/brasil4j/financas/CronogramaAmortizacao.java`
- [ ] T024 [US3] TDD RED contrato (`TQ-3`, `DQ-9`): criar o esqueleto `MotorAmortizacao.java` e `SistemaAmortizacao.java` (corpos `UnsupportedOperationException`) e o teste abstrato `brasil4j-core/src/test/java/io/github/brasil4j/financas/MotorAmortizacaoContractTest.java` (invariantes: `Σ amortização == principal`, saldos encadeados, saldo final zero, juros e amortizações `>= 0`, rejeição de principal `<= 0`, taxa negativa e `n` fora de `1..1200`), estendido por `PriceMotorContractTest`, `SacMotorContractTest` e `AmortizacaoAmericanaConsumidorContractTest` (sistema americano de consumidor com `ParcelaAmortizacao.de`)
- [ ] T025 [P] [US3] TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/PriceTest.java`: vetor `88.85`/`88.84`/`66.19`, tabela de casos limites (`0.02`, `0.01`, `1.00/1200`, `0` e `3` casas, `0%`, `n = 1`), políticas direcionais e `PARA_CIMA` com quitação antecipada, `clamp` da amortização
- [ ] T026 [P] [US3] TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/SacTest.java`: vetor `83.34 ×4`/`83.33 ×8`, juros `10.00 … 0.83`, total `65.00`, `R$ 0.01` em `3` parcelas, `0` e `3` casas, `0%`, `n = 1`
- [ ] T027 [US3] TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/CronogramaPropriedadesTest.java`: invariantes para `n` em `1..1200`, taxas `0%..10%`, principais `0.01..10^9`, moedas `0/2/3` casas e os sete modos padrão, com sementes fixas e determinismo (sem relógio); `SistemaAmortizacao.motor()` equivalente a `gerar`
- [ ] T028 [US3] GREEN `ConstrutorCronograma.java`, `MotorSac.java` e `SistemaAmortizacao.SAC` (rateio `PRIMEIRAS_PARCELAS`, juros `round(saldo·i)`) em `brasil4j-core/src/main/java/io/github/brasil4j/financas/`
- [ ] T029 [US3] GREEN `MotorPrice.java` e `SistemaAmortizacao.PRICE` (prestação única, `clamp`, última parcela absorve o resíduo, `i = 0` por rateio), usando `PotenciaFracionaria.potencia` para `(1 + i)^-n`
- [ ] T030 [US3] Refatorar US3: esqueleto único sem duplicação entre Price e SAC, complexidade `<= 10`, Javadoc, coverage do pacote; registrar red/green/refactor

**Checkpoint**: contrato abstrato verde para `PRICE`, `SAC` e o consumidor.

## Phase 6: User Story 4 — Kotlin, JARs e exemplos (P2)

- [ ] T031 [US4] TDD RED `brasil4j-core/src/test/java/io/github/brasil4j/financas/JurosAmortizacaoJarIT.java`: consumidor Java contra o JAR empacotado, `codeSource` do JAR e vetores principais (`TQ-7`, `III.3`)
- [ ] T032 [US4] TDD RED `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/financas/JurosAmortizacaoTest.kt`: extensões `jurosSimples`, `montanteSimples`, `jurosCompostos`, `montanteComposto`, `aplicarSerie`, `equivalente`, `acumulada`, `amortizar`, `Int.periodos`, `Long.diasEm`, delegação ao núcleo e rejeições
- [ ] T033 [US4] GREEN `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/financas/JurosAmortizacao.kt` (explicit API, sem `data class`, KDoc, nomes que não sombreiam membros Java)
- [ ] T034 [P] [US4] `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/financas/JurosAmortizacaoJarIT.kt`: consumidor Kotlin contra os JARs (`codeSource`)
- [ ] T035 [P] [US4] `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/JurosAmortizacaoExemplosTest.java`: juros pró-rata, equivalência `252`, Price e SAC, sistema americano do consumidor (`TQ-8`)
- [ ] T036 [P] [US4] `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/JurosAmortizacaoKotlinExemplosTest.kt`: os mesmos cenários em Kotlin

## Phase 7: Documentação e proveniência

- [ ] T037 [P] `docs/fontes.md`: linhas `F-24` (juros simples/compostos, taxa equivalente, fator e taxa acumulados, bases `30/360/365/252`) e `F-25` (Price e SAC), ambas `CONVENCAO_TECNICA`, evidência em `research.md` e `quickstart.md`, sem rótulo "oficial" (`V.2`, `V.5`)
- [ ] T038 [P] `README.md` e `brasil4j-exemplos/README.md`: seção de juros e amortização (PT-BR) e tabela de suítes de exemplos
- [ ] T039 [P] `CHANGELOG.md`: entrada "Juros, equivalência de taxas e amortização (Spec 013)" em "Não lançado"
- [ ] T040 [P] `docs/arquitetura.md`: acrescentar `Prazo`, `ConvencaoDias`, `Juros`, `MotorAmortizacao`, `SistemaAmortizacao`, `ParcelaAmortizacao`, `CronogramaAmortizacao` à linha de `financas` e as extensões à de `kotlin.financas`

## Phase 8: Gates finais e entrega

- [ ] T041 `ArchitectureTest` sem alteração e verde; `python3 scripts/check-api-compatibility.py` (japicmp) contra `v0.2.0` sem incompatibilidade (`IV.4`, `AR-5`); confirmar por busca que nenhum arquivo novo importa tipos da Spec 012 (`FR-009`)
- [ ] T042 `./mvnw -B clean verify` em JDK 8 e em JDK 21 (JaCoCo `>= 90/85`, DocLint, Dokka) e `python3 scripts/check-bytecode.py` (bytecode 52); vetores idênticos nos dois JDKs (`SC-001`)
- [ ] T043 PIT: `./mvnw -B -pl brasil4j-core -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage` com pontuação `>= 89` (`IV.5`); não reduzir o limiar
- [ ] T044 Atualizar `analysis.md` com a evidência de execução (red/green/refactor por tarefa, comandos, datas ISO 8601, pontuações) e reexecutar a análise de consistência
- [ ] T045 Revisão independente por outro modelo com a checklist de 12 lentes (`.context/workflows/llm-review.md`, `VI.9`); registrar achados em `analysis.md`
- [ ] T046 Resolver os achados MUST FIX e SHOULD FIX (primeiro como teste RED); reexecutar T042 e T043
- [ ] T047 Abrir PR `feature/013-juros-amortizacao` → `develop` com todos os checks verdes e a questão do Price degenerado (`research.md` D7) respondida pelo mantenedor (`VII.2`, `VII.3`)

## Dependencies & Execution Order

- Phase 0 concluída. Phase 1: T004 bloqueia tudo (gate da Spec 012); T005 e T006 antes do código; T007 `[P]`.
- Phase 2 bloqueia as histórias: T008 → T009; T010 → T011 (`Prazo` e `PotenciaFracionaria` independentes entre si).
- US1: T012–T014 (RED) → T015 → T016. US2 depende de T015 (T018 estende `Juros`); T019 `[P]` depois de T018.
- US3 depende de T011 (potência para Price) e de `Dinheiro`/`Percentual`; T020 → T021 → T022 → T023 → T024; T025 e T026 `[P]` depois de T024; T027 antes de T028; T028 → T029 → T030.
- US4: T031 e T032 dependem do núcleo completo (T030); T033 após T032; T034, T035 e T036 `[P]` após T033.
- Documentação T037–T040 `[P]` após T030. Gates T041–T043 após todas; T044 → T045 → T046 → T047.
- Arquivos compartilhados que impedem `[P]`: `Juros.java` (T015, T018) e `SistemaAmortizacao.java` (T024, T028, T029).
