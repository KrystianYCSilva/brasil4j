---

description: "Task list for Spec 013 — Juros, equivalência de taxas e amortização (Price e SAC)"
---

# Tasks: Juros, equivalência de taxas e amortização (Price e SAC)

**Input**: Design documents from `specs/013-juros-amortizacao/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/api.md, quickstart.md, analysis.md

**Tests**: MANDATORY (constitution, principle III — TDD).
- **Ciclo**: cada comportamento recebe um teste escrito antes, executado em vermelho pelo motivo esperado (assertiva de comportamento, nunca erro de compilação). Depois vai a verde com a menor mudança e é refatorado com a suíte verde.
- **Esqueleto**: para tipos ainda inexistentes, a tarefa RED cria primeiro o esqueleto mínimo que compila e falha (`UnsupportedOperationException`).
- **Evidência**: registrar red/green/refactor em `analysis.md` §5.
- **Extensões**: cada ponto de extensão tem testes do **padrão** e de ao menos uma **customização de consumidor** (`SC-004`).

**Organization**: Tarefas agrupadas por user story; `[P]` só entre tarefas de arquivos distintos e sem dependência.

**Gate de início**: a implementação (T005 em diante) só começa depois que as Specs 012 e **015** estiverem integradas em `develop` (cumprido: `develop` `ab25b44`). A 015 mudou a política de nulos de `financas` para `NullPointerException`, tornou as mensagens estáticas, tornou `Moeda` determinística (`Moeda.de`/`deIso`/`deJdk`, `MetodoArredondamento.deModoJdk`) e publicou `RegraDominio`, `AplicacaoRegra` e `LimitesMonetarios`, que a 013 **reusa sem redefinir**. A proveniência da 013 é `F-25`/`F-26` (`F-24` pertence à 015, seguimento T080 da 015).

## Format: `[ID] [P?] [Story] Description`

## Path Conventions

- Core: `brasil4j-core/src/main/java/io/github/brasil4j/financas/`; testes em `brasil4j-core/src/test/java/io/github/brasil4j/financas/`
- Kotlin: `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/financas/`; testes em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/financas/`
- Exemplos: `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/`

## Phase 0: Especificação e plano (concluída em 2026-11-28)

- [X] T001 Verificar de forma independente os vetores do rascunho Antigravity e registrar divergências em `research.md` D12
- [X] T002 Produzir `plan.md`, `research.md`, `data-model.md`, `contracts/api.md` e `quickstart.md`
- [X] T003 Gerar `tasks.md` e a análise pré-código v1
- [X] T004 Resolver a revisão independente do plano (Codex, REPROVA) e as decisões do mantenedor:
  - Price degenerado rejeitado por padrão; domínio estreitado; rota monetária `Percentual`; fator simples `<= 0` rejeitado; limites e rejeições como padrões substituíveis.
  - Recalcular os contraexemplos e os vetores (protótipo, JDK 8 e 21) e revisar todos os artefatos.
  - Reexecutar a análise pré-código v2 (`analysis.md`).

## Phase 1: Setup

- [ ] T005 Aguardar a integração das Specs 012 e 015 em `develop`, alinhar os artefatos aos nomes da API pós-015 (`Moeda`, `Dinheiro`, mensagens de `CalculadoraFinanceira`, `RegraDominio`/`LimitesMonetarios` existentes, `F-25`/`F-26`), rebasear `feature/013-juros-amortizacao` e registrar o commit base (`ab25b44`) e a **última tag de release** (`v0.2.0`, base do japicmp) (`VII.1`, `IV.4`)
- [ ] T006 Baseline: `./mvnw -B clean verify` em JDK 8 e 21 e PIT (`-Pmutation`) antes de qualquer código; anotar a pontuação base (`TQ-2`, `TQ-10`)
- [ ] T007 Repetir o gate pré-código após o rebase: Design Decisions contra `.context/standards/review-checklist.md`, conflitos com a 012 (numeração `F-25`/`F-26`, documentos) e a análise `analysis.md` §2. **Só então** os vetores ficam congelados (`I.1`, `VI`)
- [ ] T008 Congelar os vetores de `research.md` (D3–D9, D17) em `brasil4j-core/src/test/java/io/github/brasil4j/financas/VetoresJuros.java`, como constantes nomeadas e rastreáveis a `F-25`/`F-26` (`TQ-5`). Depende de T007

## Phase 2: Foundational (bloqueia as user stories)

- [ ] T009 **Reuso** (sem RED/GREEN próprio): `RegraDominio`, o contrato abstrato `RegraDominioContractTest` e `RegraDominioPadraoTest`/`RegraDominioConsumidorContractTest` já existem (Spec 015) e não são recriados nem alterados. As regras padrão da 013 estendem o contrato existente quando suas constantes nascem: `REGRA_PRAZO_PADRAO` (T024), `REGRA_FATOR_SIMPLES_PADRAO` (T028) e `PRIMEIRA_PARCELA_AMORTIZA` (T046).
- [ ] T010 **Reuso**: aplicar as regras pelo auxiliar existente `AplicacaoRegra.exigir` (rejeição → `IllegalArgumentException` com a mensagem da regra; `Optional` nulo → `IllegalArgumentException` estática) e usar `LimitesMonetarios.PRECISAO_MAXIMA`/`ESCALA_MAXIMA_PERCENTUAL` no formato `Percentual`; nenhuma constante nova em `LimitesMonetarios`
- [ ] T011 TDD RED `PrazoTest.java` e `ConvencaoDiasTest.java`:
  - teto estrutural `0..1000000`/`1..100000` (fronteiras e mensagem exata), MDC (`45/30 == 3/2`);
  - `ZERO`/`UM_PERIODO`, `isInteiro`, `compareTo`, `toString`;
  - `emDias` nas quatro bases, incluindo `366/365`; ausência de `emPeriodos`.
- [ ] T012 GREEN `Prazo.java` e `ConvencaoDias.java` com Javadoc (`JA-15`)
- [ ] T013 Caracterizar (`TQ-2`) a validação de `MathContext` de `CalculadoraFinanceira` na forma pós-015 (nulo → `NullPointerException`, `0`, `91`, `UNNECESSARY`, mensagens exatas); extrair `ValidacaoContexto.java` (pacote-privada) com a suíte verde
- [ ] T014 TDD RED `PotenciaFracionariaTest` (a) potência dirigida: `FLOOR <= exato <= CEILING` e igualdade quando `w` cobre o valor exato (`1.01^12`), expoentes `0`, `1`, `36600`
- [ ] T015 GREEN potência dirigida
- [ ] T016 TDD RED `PotenciaFracionariaTest` (b) raiz:
  - candidato de Newton com semente `strictfp` e `n = ⌈log2(w/10)⌉ + 1`;
  - envoltória verificada para `q` em `2, 12, 252, 365, 1000` e sementes de `1E-40` a `1E+38`;
  - semente degradada força a falha de verificação e a dobra de `w` (ramo coberto).
- [ ] T017 GREEN raiz verificada
- [ ] T018 TDD RED `PotenciaFracionariaTest` (c) decisão:
  - vetores exatos e empates em sete modos: `56.25%`/`½` com precisão `1`; fator `125%`/`½`; `21%` e `-19%`; `1.01^12` com `P = 24/25`;
  - incremento minúsculo `10^-40`, `1/1000`;
  - comparação exata alcançando a igualdade (`c` no ponto crítico).
- [ ] T019 GREEN decisão por monotonicidade e comparação exata
- [ ] T020 TDD RED `PotenciaFracionariaTest` (d) guarda `10^±180` inclusiva: `900%^180` e `-90%^180` aceitos, `9900%^(181/2)` rejeitado, faixa `179 < |t| <= 181` decidida em decimal, `|t| > 181` rejeitado sem calcular
- [ ] T021 GREEN guarda; refatorar `PotenciaFracionaria` (complexidade `<= 10`)

**Checkpoint**: blocos fundamentais verdes em JDK 8 e 21.

## Phase 3: User Story 1 — Juros simples e compostos (P1)

- [ ] T022 [US1] TDD RED `JurosConfiguracaoTest.java`:
  - `PADRAO`, `com`, `comPrecisaoIntermediaria` (mensagens de `ValidacaoContexto`), `comRegraPrazo`, `comRegraFatorSimples` (nulo → `NullPointerException`), imutabilidade dos *withers*;
  - `equals`/`hashCode`/`toString`.
- [ ] T023 [US1] GREEN configuração de `Juros.java`
- [ ] T024 [US1] TDD RED `JurosRegraPrazoTest.java`:
  - **padrão**: `36600` e `1/1000` aceitos; `36601` e `1/1001` rejeitados com mensagem exata em todos os métodos que recebem `Prazo`, antes de calcular;
  - **customização**: regra ampliada aceita `1/100000` (taxa `10^-40` → fator `CEILING` `1.000…001`, taxa `PADRAO` `0`); regra restritiva do consumidor rejeita com a mensagem dele.
- [ ] T025 [US1] GREEN aplicação da regra de prazo
- [ ] T026 [US1] TDD RED `JurosFatoresTest.java`:
  - `fatorSimples` racional (precisão `1`, `56%` → `2`; `45/30` → `1.015`);
  - `fatorComposto` (`1.01^12`, `1.01^(3/2)`, `FLOOR`/`CEILING`);
  - prazo `0`, taxa `0%`, taxa `<= -100%`, nulos (`NullPointerException`).
- [ ] T027 [US1] GREEN fatores
- [ ] T028 [US1] TDD RED `JurosRegraFatorSimplesTest.java`:
  - **padrão**: `-50%` com `p = 1` → `0.5`; `p = 2` e `p = 3` rejeitados com mensagem exata em `fatorSimples`, `taxaProporcional`, `jurosSimples` e `montanteSimples`;
  - **customização**: `aceitarTudo()` → fator `-0.5` e montante `-R$ 500.00`; regra do consumidor (por exemplo, fator `>= 0.5`).
- [ ] T029 [US1] GREEN regra de fator simples
- [ ] T030 [US1] TDD RED `JurosMonetarioTest.java`:
  - identidade `juros ≡ taxa.aplicarSobre(capital)` e `montante ≡ taxa.acrescentarEm(capital)` para simples e compostos;
  - `Real`, `Dolar`, `Euro`, `QuantiaMonetaria`, `0` e `3` casas; sete modos e política customizada; política explícita retida;
  - capital negativo; montante `>= 0` para capital `> 0`;
  - limite `10^-40` (`PADRAO` → `0.00` com `TETO`; contexto `CEILING` → `0.01`); resultado acima de `38` dígitos;
  - vetores `1126.83`/`126.83`/`1015.04`/`1015.00` e bases `360`/`365`.
- [ ] T031 [US1] GREEN operações monetárias e `OperacoesTipadas.java` (moeda com mensagem estática, recriação pelo receptor)
- [ ] T032 [US1] Refatorar US1 com a suíte verde (complexidade `<= 10`, DocLint, sem duplicação); registrar red/green/refactor

## Phase 4: User Story 2 — Taxas equivalentes e séries (P1)

- [ ] T033 [US2] TDD RED `JurosEquivalenciaTest.java`:
  - `taxaEquivalente` e `taxaProporcional` (vetores D4/D5/D9, arredondamento único no formato `Percentual`);
  - escala `> 40`, precisão `> 38` (`Juros.com` de `60` dígitos), `|taxa| >= 10^38` com a mensagem de `Percentual`, taxas negativas.
- [ ] T034 [US2] GREEN taxas
- [ ] T035 [US2] TDD RED `JurosSerieTest.java`:
  - `fatorAcumulado`, `taxaAcumulada` e `aplicarSerie` (`1.061106`, `61.11`, `1061.11`);
  - `1..10000` itens, lista vazia (`IllegalArgumentException`), lista ou item nulo (`NullPointerException`), taxa `<= -100%`;
  - caminho exato por árvore de produtos (empate construído).
- [ ] T036 [US2] GREEN série
- [ ] T037 [P] [US2] `JurosVetoresEquivalenceTest.java`: tabela congelada (SC-001) em sete modos, ida e volta por periodicidade e bases `252/360/365`; excluída do PIT (`TQ-10`)

## Phase 5: User Story 3 — Cronogramas Price e SAC (P1)

- [ ] T038 [US3] TDD RED `ParcelaAmortizacaoTest.java`:
  - derivados calculados na fábrica, com a política de `saldoInicial`;
  - rejeições exatas: `numero < 1`, moedas diferentes com mensagem estática antes de somar, `saldoInicial < 0`, `juros < 0`, amortização fora de `0..saldo`, nulos (`NullPointerException`), `prestacao` acima de `38` dígitos;
  - `equals`/`hashCode`/`toString`.
- [ ] T039 [US3] GREEN `ParcelaAmortizacao.java`
- [ ] T040 [US3] TDD RED `CronogramaAmortizacaoTest.java`:
  - encadeamento, numeração, saldo final zero, principal `> 0`, taxa `>= 0%`, `1..1200`;
  - totais calculados na construção com a política do principal; estouro de `38` dígitos na fábrica;
  - cópia defensiva, quitação antecipada, `equals`/`hashCode`/`toString`.
- [ ] T041 [US3] GREEN `CronogramaAmortizacao.java`
- [ ] T042 [US3] TDD RED contrato (`TQ-3`, `DQ-9`):
  - esqueletos de `MotorAmortizacao.java`/`SistemaAmortizacao.java` e o abstrato `MotorAmortizacaoContractTest`;
  - o contrato abstrato cobre: nulos com `NullPointerException` e entradas inválidas (principal `<= 0`, taxa negativa, `n` fora de `1..1200`) com `IllegalArgumentException`, tipos exatos e validação antes de alocar; `Σ amortização == principal`; encadeamento; saldo final zero; juros e amortizações `>= 0`; totais; preservação de subtipo e moeda; determinismo;
  - o contrato **não** impõe a regra do Price ao SAC nem ao motor americano;
  - é estendido por `PriceMotorContractTest` (padrão), `PriceToleranteMotorContractTest` (`price(aceitarTudo())`), `SacMotorContractTest` e `AmortizacaoAmericanaConsumidorContractTest`.
- [ ] T043 [P] [US3] TDD RED `SacTest.java`: vetores D8 (`83.34 ×4`, juros `10.00 … 0.83`, `65.00`, última `84.16`), `R$ 0.01` em `3`, `0`/`3` casas (`2000`/`33666`, `20.000`/`336.666`), `0%`, `n = 1`, amortizações repetidas e zeradas
- [ ] T044 [US3] GREEN `ConstrutorCronograma.java`, `MotorSac.java` e `SistemaAmortizacao.SAC`
- [ ] T045 [P] [US3] TDD RED `PriceTest.java`:
  - prestação racional exata (`88.85`/`88.84`/`66.19`; `TETO` `88.90`/`66.25`; `PISO` `88.84`/`88.90`/`66.14`);
  - `10^30` (`…000.75`); última = saldo residual + juros; `0`/`3` casas (`34003`, `340.023`);
  - `0%` por rateio (`R$ 0.01/3` aceito); `n = 1`; quitação antecipada `R$ 0.02/3` e `R$ 1.00/100`.
- [ ] T046 [US3] TDD RED `PriceRegraPrimeiraParcelaTest.java`:
  - **padrão**: rejeição exata, antes de gerar as demais, de `R$ 0.01/3` (`HALF_EVEN` e `TETO`), `R$ 1.00/1200` e `R$ 1000.00/1200`;
  - **customização**: `price(aceitarTudo())` gera `R$ 1.00/1200` (amortizações `0` até a `1200`, última prestação `1.01`, `Σ juros = 12.00`) e `R$ 0.01/3` (`0.00, 0.00, 0.01`); uma regra de consumidor com mensagem própria; `PRICE` equivale a `price(PRIMEIRA_PARCELA_AMORTIZA)`.
- [ ] T047 [US3] GREEN `MotorPrice.java`, `SistemaAmortizacao.PRICE` e `price(regra)` (`dividirExato`, `clamp`, regra antes da geração)
- [ ] T048 [US3] TDD RED `CronogramaPropriedadesTest.java`:
  - `n` em `1..1200`, taxas `0..10%`, principais `0.01..10^9`, `0/2/3` casas, sete modos, sementes fixas;
  - `PRICE` rejeita exatamente quando o oráculo racional independente indica degeneração; `price(aceitarTudo())` aceita todos;
  - monotonicidade dos juros só para os modos padrão; `motor()` equivale a `gerar`.
- [ ] T049 [US3] Refatorar US3 (laço único, complexidade `<= 10`, Javadoc com regras padrão e invariantes universais); registrar red/green/refactor

## Phase 6: User Story 4 — Kotlin, JARs e exemplos (P2)

- [ ] T050 [US4] Teste de aceitação `JurosAmortizacaoJarIT.java`: consumidor Java contra o JAR empacotado, com `codeSource` do JAR, vetores principais, regra Price substituída e regra de prazo ampliada (`TQ-7`, `III.3`). Não é RED: o núcleo já está pronto.
- [ ] T051 [US4] TDD RED `JurosAmortizacaoTest.kt`: todas as extensões, incluindo as sobrecargas com `arredondamento`; `amortizar(motor, ...)` com SAM e `price(regra)`; delegação ao núcleo; rejeições
- [ ] T052 [US4] GREEN `JurosAmortizacao.kt` (explicit API, sem `data class`, KDoc, evolução por sobrecarga)
- [ ] T053 [P] [US4] `JurosAmortizacaoJarIT.kt`: consumidor Kotlin contra os dois JARs (`codeSource` do core e do kotlin) e delegação
- [ ] T054 [P] [US4] `JurosAmortizacaoExemplosTest.java`: juros pró-rata, equivalência `252/365/360`, Price e SAC, Price tolerante, regra de prazo ampliada e sistema americano do consumidor, com validação antes de alocar (`TQ-8`)
- [ ] T055 [P] [US4] `JurosAmortizacaoKotlinExemplosTest.kt`: os mesmos cenários em Kotlin

## Phase 7: Documentação e proveniência

- [ ] T056 [P] `docs/fontes.md`: linhas `F-25` e `F-26` como `CONVENCAO_TECNICA`, com evidência, revisão, escopo e vetores. Conferir o localizador B3 (*Caderno de Fórmulas — Notas Comerciais*, §3.3.1.1: título, versão, escopo) antes de citá-lo; se não for conferível, omiti-lo. Nunca usar "oficial" (`V.2`, `V.5`)
- [ ] T057 [P] `README.md`, `brasil4j-exemplos/README.md`, `CHANGELOG.md` ("Não lançado") e `docs/arquitetura.md` (sete tipos novos em `financas`, extensões em `kotlin.financas`), incluindo as regras padrão e como substituí-las

## Phase 8: Gates finais e entrega

- [ ] T058 Gates:
  - `ArchitectureTest` sem alteração e verde; japicmp contra a última tag (T005) sem incompatibilidade;
  - busca confirmando que nenhum arquivo novo importa tipos da Spec 012 nem de `identidade` (`FR-010`, `AR-5`);
  - `./mvnw -B clean verify` em JDK 8 e 21 (JaCoCo `>= 90/85`, DocLint, Dokka); `python3 scripts/check-bytecode.py`; PIT no limiar vigente (`90`) sem rebaixá-lo.
- [ ] T059 Revisão independente do código por outro modelo, com a checklist de 12 lentes (`VI.9`); registrar achados em `analysis.md`
- [ ] T060 Resolver os achados MUST FIX e SHOULD FIX, cada um primeiro como teste RED
- [ ] T061 Após T060: **repetir** os gates afetados de T058, reexecutar a análise de consistência e registrar a evidência final em `analysis.md` §5 (comandos, datas ISO 8601, pontuações)
- [ ] T062 Abrir PR `feature/013-juros-amortizacao` → `develop` com todos os checks verdes (`VII.2`, `VII.3`)

## Dependencies & Execution Order

- **Fases 0 e 1**: Phase 0 concluída. T005 bloqueia tudo; T006 → T007 → T008.
- **Phase 2**: T009 e T010 são reuso (sem código novo); T011 → T012; T013 independente; T014 → … → T021, em sequência.
- **US1**: depende de T012, T013 e T021. T022 → T023 → T024 → T025 → T026 → T027 → T028 → T029 → T030 → T031 → T032.
- **US2**: depende de T032 (estende `Juros.java`). T033 → T034 → T035 → T036; T037 `[P]` após T036.
- **US3**: depende de `RegraDominio` (existente) e de `Percentual`/`Dinheiro`.
  - T038 → T039 → T040 → T041 → T042.
  - T043 e T045 `[P]` após T042.
  - T044 após T043; T046 após T045; T047 após T046 e T044; T048 após T047; T049 por último.
- **US4**: T050 e T051 após T049; T052 após T051; T053, T054 e T055 `[P]` após T052.
- **Fases 7 e 8**: documentação T056–T057 após T049. T058 → T059 → T060 → T061 → T062.
- **Arquivos compartilhados que impedem `[P]`**: `Juros.java` (T023–T036), `PotenciaFracionaria.java` (T015–T021) e `SistemaAmortizacao.java` (T042, T044, T047).
