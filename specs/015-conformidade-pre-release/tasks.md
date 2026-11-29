---

description: "Task list for Spec 015 — Conformidade de contratos antes da v0.3.0"
---

# Tasks: Conformidade de contratos antes da v0.3.0

**Input**: `specs/015-conformidade-pre-release/` (plan.md, spec.md, research.md, data-model.md, contracts/api.md, quickstart.md)

**Tests**: OBRIGATÓRIOS (constituição, princípio III). Cada invariante: teste escrito primeiro, visto falhar pelo motivo esperado, mudança mínima, refactor com a suíte verde; registrar red/green/refactor no commit. Caracterização antes de cada refactor (`TQ-2`).

## Format: `[ID] [P?] [Story] Descrição`

- **[P]**: arquivos disjuntos e sem dependência entre si; tarefas que editam o mesmo arquivo são sequenciais.
- Caminhos: `CORE` = `brasil4j-core/src/main/java/io/github/brasil4j`, `TCORE` = `brasil4j-core/src/test/java/io/github/brasil4j`, `KT` = `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/financas`, `TKT` = `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/financas`, `EX` = `brasil4j-exemplos/src/test`.

## Phase 1: Setup

- [ ] T001 Confirmar `feature/015-conformidade-pre-release` a partir de `develop` em `6dd2aef` e registrar a base (`VII.1`).
- [ ] T002 Baseline `./mvnw -B clean verify` em JDK 8 e JDK 21; registrar contagem de testes e JaCoCo por módulo.
- [ ] T003 Baseline PIT (`-Pmutation`) por pacote; registrar `financas` em `research.md` R11 (`TQ-10`).
- [ ] T004 Revisar o Design Decisions de `plan.md` contra `.context/standards/review-checklist.md`; corrigir o plano antes de qualquer código.

## Phase 2: Caracterização (rede de segurança, antes de qualquer mudança; `TQ-2`)

- [ ] T005 [P] `TCORE/financas/FormatadorMonetarioCaracterizacaoTest.java`: vetores congelados de `formatar` e `lerMoeda` em `PT_BR`, `CONTABIL_PT_BR`, `NUMERO_PT_BR`, `SPED`, `DECIMAL_PONTO` e `Builder`, incluindo exceções exatas e mensagens (base da extração `AnalisadorMonetario`).
- [ ] T006 Reproduzir a divergência JDK 8/21: sonda temporária (fora do repositório) que imprime `Currency.getInstance("USD").getSymbol(Locale.ROOT)` e `Character.getType` de `U+20BF` e `U+20C0` nos dois JDKs; gravar o resultado em `research.md` R1 e remover o marcador "a reproduzir".
- [ ] T007 Inventariar os símbolos usados nos testes existentes (`grep` em `TCORE/financas`, `TKT`, `EX`) e conferir cada um contra o repertório M2 de `data-model.md`; registrar em `research.md` R9 qualquer símbolo que passe a ser rejeitado e decidir (ajustar teste para regra injetada ou ampliar M2).
- [ ] T008 [P] `TCORE/financas/ArredondamentoCaracterizacaoTest.java`: política padrão e customizada (vizinho `FLOOR`/`CEILING`) pelos cinco caminhos de `AritmeticaMonetaria.java:133,146,237,315,337` via API pública (`Dinheiro.de`, `multiplicar`, `Percentual.aplicarSobre`, `converter` direto e invertido, `dividir`, `apurar NO_TOTAL`), zero normalizado e divisão não terminante.
- [ ] T009 [P] `TCORE/financas/ResiduoCaracterizacaoTest.java`: `ratear` com `PRIMEIRAS_PARCELAS`/`ULTIMAS_PARCELAS` (restos `0..n-1`, total negativo), `alocar` com empates e pesos de escalas distintas, reconciliação `NO_TOTAL` com empates.
- [ ] T010 [P] `TCORE/financas/MoedaIgualdadeCaracterizacaoTest.java`: igualdade e `hashCode` atuais de `MoedaPadrao` (por código e casas), captura de instantâneo de implementação do consumidor, `mesmaMoeda`, e compatibilidade aritmética entre `QuantiaMonetaria` com símbolos diferentes (soma, comparação, `Dinheiro.equals`); congelar para provar que só a igualdade de `Moeda` muda.
- [ ] T011 [P] `TCORE/financas/TaxaCambioConversaoCaracterizacaoTest.java`: conversão direta, invertida, `inverter()`, `converterParBidirecional`, arredondamento retido.
- [ ] T012 [P] `TCORE/financas/ExtensoSubunidadeCaracterizacaoTest.java`: saídas de `ExtensoMonetario` com e sem subunidade, moedas de `0`/`2`/`3` casas.
- [ ] T013 [P] `TKT/FinancasChamadasCaracterizacaoTest.kt`: toda chamada Kotlin que usa argumento padrão (cada função de `contracts/api.md` §9) com resultado congelado.
- [ ] T014 `TCORE/trabalhista/ctps/CtpsProfileTest.java`: conferir cobertura de UF válida, inválida, minúscula, com espaço, vazia; acrescentar os casos ausentes.
- [ ] T015 Rodar T005–T014 em JDK 8 e 21 (todos verdes contra o código atual) e fazer commit `test(015): caracteriza ...`.

## Phase 3: US2 — Diagnósticos estáticos e política de nulos (P1)

**Independent Test**: `PoliticaNuloTest` e `EcoDiagnosticoTest` verdes em JDK 8 e 21.

- [ ] T016 [P] [US2] `TCORE/financas/PoliticaNuloTest.java` (red): `@ParameterizedTest` com um caso nomeado por parâmetro de referência público de `financas`, `assertThrowsExactly(NullPointerException.class, ...)` e mensagem exata; `Moeda.mesmaMoeda(null, x)` devolve `false`.
- [ ] T017 [P] [US2] `TCORE/financas/EcoDiagnosticoTest.java` (red): um caso por local de `research.md` R2 com sentinelas (`"ZZZ/7"`, casas `19`) e mensagem exata estática de `contracts/api.md` §5; assertiva negativa de que a sentinela não aparece.
- [ ] T018 [US2] Revisar os pontos de nulo implícitos (`Dinheiro.java:494-499`, `FormatadorPosicionalMonetario.java:81-83`, `VocabularioMoedaExtenso.java:107`, `AritmeticaMonetaria.java:68`, listas de pesos) e fechar a lista final em `research.md` R2.
- [ ] T019 [US2] `CORE/financas/AritmeticaMonetaria.java`, `ValidacaoMoeda.java`, `Moeda.java`, `MetodoArredondamento.java`: `Objects.requireNonNull` com mensagem estática; preservar `IAE` para o resto.
- [ ] T020 [US2] `CORE/financas/Dinheiro.java`, `Real.java`, `Dolar.java`, `Euro.java`, `QuantiaMonetaria.java`: nulos e mensagens estáticas (inclui `Dinheiro.java:484`, `QuantiaMonetaria.java:25`).
- [ ] T021 [US2] `CORE/financas/TaxaCambio.java`, `Percentual.java`, `CalculadoraFinanceira.java`: nulos e mensagens estáticas (`TaxaCambio.java:212,237`).
- [ ] T022 [US2] `CORE/financas/TabelaProgressiva.java`, `ApuracaoProgressiva.java`: nulos e mensagens estáticas (`TabelaProgressiva.java:221,307`, `ApuracaoProgressiva.java:114`).
- [ ] T023 [US2] `CORE/financas/FormatadorMonetario.java`, `FormatadorPosicionalMonetario.java`, `ExtensoMonetario.java`, `VocabularioMoedaExtenso.java`, `LeitorMonetario.java`: nulos (`lerMoeda(null, ...)` separado da largura).
- [ ] T024 [US2] Migrar testes de `TCORE/financas/*` (expectativas `IAE` de nulo para `NPE`): `DinheiroNucleoTest`, `MoedaArredondamentoTest`, `PercentualTest`, `RateioAlocacaoTest`, `TabelaProgressivaTest`, `TaxaCambioTest`, `CalculadoraFinanceiraTest`, `FormatadorMonetarioTest`, `FormatadorPosicionalMonetarioTest`, `ExtensoMonetarioTest`, `VocabularioMoedaExtensoTest`, `LeitorMonetarioPadroesTest` e os contratos abstratos `ApresentacaoMonetariaContractTest`, `LeitorMonetarioContractTest`, `CalculoFinanceiroContractTest` (com as subclasses de consumidor).
- [ ] T025 [US2] Migrar `TKT/FinancasTest.kt`, `TKT/FinancasJarIT.kt`, `TCORE/financas/FinancasJarIT.java` e `EX` (Java e Kotlin) para as novas exceções e mensagens.
- [ ] T026 [US2] Green: T016, T017 e a suíte de `financas` em JDK 8 e 21; refactor sem alterar comportamento; commit.

## Phase 4: US1 — Determinismo JDK 8/21 (P1)

**Independent Test**: `MoedaDeterminismoTest` produz os mesmos resultados em JDK 8 e 21.

- [ ] T027 [P] [US1] `TCORE/financas/MoedaDeterminismoTest.java` (red): `>= 30` vetores nomeados (cada limite de faixa de M2 em `N`/`N+1`, `U+20BF`, `U+20C0`, `U+200B`, `U+2028`, `U+FEFF`, substituto isolado, emoji rejeitado no padrão, `deJdk` de `BRL/USD/EUR/JPY/KWD/XXX`), sem depender de `Locale`.
- [ ] T028 [P] [US1] `TCORE/financas/RegraDominioContractTest.java` (abstrato: `verificar` nunca nulo e determinístico, `de`, `aceitarTudo`, `e` com primeira rejeição vencendo e curto-circuito, mensagens exatas de `NullPointerException` da Spec 013), `RegraDominioPadraoTest.java` e `RegraDominioConsumidorContractTest.java` (`TQ-3`).
- [ ] T029 [US1] Criar `CORE/financas/RegraDominio.java` (contrato idêntico à Spec 013, seção 1) e `CORE/financas/LimitesMonetarios.java` (constantes INV, teto absoluto e as três regras padrão de `data-model.md` M4); Javadoc completo (`JA-15`); avisar a Spec 013 de que o tipo já existe (T-nota no PR).
- [ ] T030 [US1] Criar `CORE/financas/RepertorioSimbolo.java` (faixas M2) e trocar a validação de `ValidacaoMoeda.java:139-163` (sem `Character.getType`); invariantes fixas antes da regra.
- [ ] T031 [US1] `CORE/financas/Moeda.java`: `de` (3 e 4 parâmetros), `deIso`, `deJdk` determinístico; `ValidacaoMoeda.criarGeral` com regra; manter `Moeda.BRL/USD/EUR`; as renomeações quebram os chamadores, então T035 entra no mesmo commit (build verde).
- [ ] T032 [US1] `TCORE/financas/MoedaSimboloInjetavelTest.java`: moeda com emoji criada por regra do consumidor circula por `Dinheiro`, `FormatadorMonetario` e `ExtensoMonetario`; regra que lança propaga; invariantes `1..16` aplicam à regra injetada.
- [ ] T033 [US1] Executar T027 em Corretto 8 e 21 e comparar a saída vetor a vetor; registrar em `research.md` R1.
- [ ] T034 [US1] Green, refactor, commit (`feat(financas): símbolo determinístico e regra injetável`).

## Phase 5: US3 — Fechar assinaturas (P1)

**Independent Test**: tudo compila com os nomes novos; suíte da Spec 012 e T005 verdes.

- [ ] T035 [US3] Migrar chamadas `Moeda.of` → `Moeda.de`, `Moeda.iso` → `Moeda.deIso`, `fromJdkCurrency` → `deJdk` e `fromRoundingMode` → `deModoJdk` (renomear em `MetodoArredondamento.java`) em `TCORE/financas/*` (11 arquivos), `TKT/*`, `EX/**` (4 arquivos), `brasil4j-exemplos/README.md` e `docs/descoberta/financeiro/recorte.md`; build verde.
- [ ] T036 [US3] `TCORE/financas/VocabularioMoedaExtensoTest.java` (red): getters de subunidade devolvem `Optional`.
- [ ] T037 [US3] `CORE/financas/VocabularioMoedaExtenso.java` e `ExtensoMonetario.java`: `Optional`; Javadoc sem "ou `null`" (T036 e T012 verdes).
- [ ] T038 [US3] `TCORE/financas/FormatadorMonetarioTest.java` (red): `Builder` com `REJEITADO` igual a `SPED`, rejeição de negativo e de sinal na leitura, combinações com símbolo e agrupamento.
- [ ] T039 [US3] `CORE/financas/FormatoNegativoMonetario.java` e `FormatadorMonetario.java`: `REJEITADO`, remover `semSinal`, atualizar `SPED`, `build()`, `equals`, `hashCode`, `toString`, Javadoc (T005 e T038 verdes).
- [ ] T040 [US3] Extrair `CORE/financas/AnalisadorMonetario.java` (gramática de leitura, `data-model.md` M8) com T005 verde a cada passo; `FormatadorMonetario` com complexidade por método `<= 10` e menos de `330` linhas.
- [ ] T041 [US3] `TKT/FinancasSobrecargasTest.kt` (red) e `KT/Financas.kt`: sobrecargas no lugar de argumentos padrão (`contracts/api.md` §9); KDoc em cada sobrecarga; T013 verde (resultados idênticos).
- [ ] T042 [US3] Green, Dokka sem avisos, commit.

## Phase 6: US4 — Extensibilidade e limites (P1)

**Independent Test**: contratos de `ConversaoMonetaria` e `CriterioResiduo` verdes com implementação de consumidor; limites `N/N+1`.

- [ ] T043 [P] [US4] `TCORE/financas/ConversaoMonetariaContractTest.java` (abstrato), `TaxaCambioConversaoContractTest.java`, `ConversaoMonetariaConsumidorContractTest.java` (red).
- [ ] T044 [P] [US4] `TCORE/financas/CriterioResiduoContractTest.java` (abstrato), `PoliticaResiduoContractTest.java`, `CriterioResiduoConsumidorContractTest.java` (red): índices distintos, quantidade exata, rejeição de retorno inválido, soma preservada.
- [ ] T045 [US4] Criar `CORE/financas/ConversaoMonetaria.java`; `TaxaCambio implements ConversaoMonetaria`; `Dinheiro.converter(ConversaoMonetaria...)` com validação de retorno; T011 e T043 verdes.
- [ ] T046 [US4] Criar `CORE/financas/CriterioResiduo.java`; `PoliticaResiduo implements CriterioResiduo`; `AritmeticaMonetaria.distribuirUnidadesMaioresRestos` recebe o critério; `ratear`/`alocar` com sobrecargas `(…, CriterioResiduo)` e `(…, CriterioResiduo, RegraDominio<Integer>)` (regra avaliada, depois teto absoluto) em `Dinheiro.java`, `Real.java`, `Dolar.java`, `Euro.java`, `QuantiaMonetaria.java`.
- [ ] T047 [US4] Equivalência: T009 verde contra a nova implementação (vetores congelados); só então remover o ramo antigo por identidade de enum (`AritmeticaMonetaria.java:384-386`).
- [ ] T048 [US4] `TCORE/financas/TabelaProgressivaTest.java` (red) e `CORE/financas/TabelaProgressiva.java`: `apurar(..., CriterioResiduo)` e `Builder.regraFaixas(RegraDominio<Integer>)`; `POR_FAIXA` ignora o critério; `ModoApuracaoProgressiva` intacto (`D-06`).
- [ ] T049 [US4] `AritmeticaMonetaria.java`: `arredondarParaMoeda` e `modoPadrao` unificam os cinco ramos (T008 verde antes e depois); Javadoc de `MetodoArredondamento` com a restrição de política customizada.
- [ ] T050 [US4] `TCORE/financas/LimitesFronteiraTest.java`: `N/N+1` para precisão `38/39`, casas `18/19`, código `16/17`, símbolo `16/17`, largura `1/64/65`, leitura `128/129`, itens `10_000/10_001` (regra padrão) e regra do consumidor com mensagem própria, faixas `999/1000` (padrão) e regra do consumidor, teto absoluto `1_000_000/1_000_001` mesmo com regra permissiva, `MathContext` `90/91`.
- [ ] T051 [US4] Substituir constantes privadas duplicadas por `LimitesMonetarios` onde são INV; documentar os DER em Javadoc; `ArchitectureTest` continua verde.
- [ ] T052 [US4] `TKT/FinancasTest.kt`: lambdas SAM de `ConversaoMonetaria` e `CriterioResiduo` a partir de Kotlin (`KF-3`).
- [ ] T053 [US4] `EX/java/.../ExtensibilidadeExemplosTest.java` e `EX/kotlin/.../ExtensibilidadeKotlinExemplosTest.kt`: exemplos de `quickstart.md` como testes (`TQ-8`).

## Phase 7: US5 — Contratos de teste (P2)

- [ ] T054 [P] [US5] `TCORE/financas/MoedaContractTest.java` (abstrato), `MoedaPadraoContractTest.java`, `MoedaConsumidorContractTest.java`: (a) igualdade da própria implementação (reflexiva, simétrica, `hashCode`; biblioteca por código, casas e símbolo, consumidor pode usar outra noção); (b) `Moeda.mesmaMoeda` por `(código, casas)` (símbolos diferentes compatíveis, casas diferentes não, nulo `false`); (c) instantâneo em `Dinheiro` e soma entre símbolos diferentes; mais `MoedaCompatibilidadeAritmeticaTest.java` (soma, subtração, comparação, conversão e tabela).
- [ ] T055 [P] [US5] `TCORE/financas/MetodoArredondamentoContractTest.java` (abstrato), `MetodoArredondamentoPadraoContractTest.java` (as 7 políticas), `MetodoArredondamentoConsumidorContractTest.java`.
- [ ] T056 [US5] `CORE/financas/MoedaPadrao.java`: `equals`/`hashCode` incluem o símbolo (Q3); `CORE/financas/ValidacaoMoeda.java`: `mesmaMoeda(MoedaPadrao, MoedaPadrao)`; trocar `moeda.equals` por essa comparação em `Dinheiro.java:482,501,507`, `TabelaProgressiva.java:219,237,305` e `TaxaCambio.java:210,230,233` (e nos `equals`/`hashCode` de `TaxaCambio`); Javadoc de `Moeda` ("igualdade definida pela implementação"); T010 e T054 verdes.
- [ ] T057 [US5] Confirmar que os contratos entram no escopo do PIT (não excluídos) e rodam em `surefire`.

## Phase 8: US6 — Proveniência e governança (P2)

- [ ] T058 [US6] Reescrever o Javadoc de `MetodoArredondamento.ABNT_NBR_5891` ("desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14)"; identificador mantido) e de `Moeda.deIso`/`deJdk` (`research.md` R7).
- [ ] T059 [US6] Busca textual `grep -rniE "conforme a norma|ISO 4217 validada|oficial" brasil4j-core/src/main brasil4j-kotlin/src/main` e registrar o resultado limpo no commit (`V.5`).
- [ ] T060 [US6] `docs/fontes.md` `F-13` (edição/emenda ISO 4217 e escopo) e `F-08` (edição e escopo): confirmar a edição na fonte antes de escrever; se não confirmável, registrar "edição não identificada" e a data de consulta.
- [ ] T061 [US6] `docs/fontes.md`: `F-09` apenas IBGE (BC250 2023, edição e escopo); nova `F-24` `CONVENCAO_TECNICA` para DDD com escopo "UF→DDD, não partição"; só citar plano de numeração e resolução após confirmação em fonte oficial; atualizar `Uf.java` Javadoc de `getDdds`.
- [ ] T062 [US6] Acrescentar a `specs/008-nucleo-monetario/plan.md` o adendo de `research.md` R12.

## Phase 9: US7 — `geografia` aditivo (P2)

- [ ] T063 [P] [US7] `TCORE/geografia/UfTest.java` (red): `fromSigla` exato (`"SP"`, `"sp"`, `" SP"`, `""`, `"XX"`, `null`).
- [ ] T064 [P] [US7] `TCORE/geografia/UfTurcoTest.java`: `Locale` turco com `@ResourceLock(Resources.LOCALE)` e restauração em `finally`; `fromName("Piauí")`, `"pará"`, `"SÃO PAULO"`.
- [ ] T065 [US7] `CORE/geografia/Uf.java`: `POR_SIGLA` e `fromSigla` com Javadoc (T063 verde).
- [ ] T066 [US7] `CORE/trabalhista/ctps/CtpsProfile.java`: remover `UFS_BY_SIGLA`, usar `Uf.fromSigla(...).orElse(null)`; `CtpsProfileTest`, `CtpsFacetsTest`, `CtpsPrivacyTest`, `CtpsProvenanceTest` inalterados e verdes.
- [ ] T067 [US7] `TCORE/geografia/CodigoMunicipioJarIT.java` ou novo `UfJarIT.java`: `Uf.fromSigla` contra o JAR empacotado.

## Phase 10: Gates finais

- [ ] T068 Rodar `./mvnw -B test -pl brasil4j-exemplos -am`; atualizar `brasil4j-exemplos/README.md`; os exemplos mudam só por renomeação e nulos (quebra documentada, `TQ-8`).
- [ ] T069 `CHANGELOG.md`: entrada da `v0.3.0` para `financas` (superfície nova, nulos, nomes) e `geografia` (`Uf.fromSigla`).
- [ ] T070 `ArchitectureTest`: confirmar `AR-5`, `AR-8`, `AR-9`; `docs/arquitetura.md` sem mudança de pacote.
- [ ] T071 JaCoCo `>= 90%` linhas e `>= 85%` branches por módulo.
- [ ] T072 PIT (`-Pmutation`): global `>= 89%` (meta `financas >= 88%`); sobreviventes novos recebem teste; atualizar `.context/standards/testing.md` (TQ-10) e `pitest.mutationThreshold` somente se a medição final superar a linha de base (nunca baixar).
- [ ] T073 `./mvnw -B clean verify` em Corretto 8.
- [ ] T074 `./mvnw -B clean verify` em Corretto 21 (DocLint e Dokka limpos).
- [ ] T075 `python scripts/check-bytecode.py` (bytecode 52).
- [ ] T076 `python scripts/check-api-compatibility.py v0.2.0 . <japicmp.jar> ~/.m2/repository`: sem incompatibilidade.
- [ ] T077 Revisão independente por outro modelo com os 12 lenses (`.context/workflows/llm-review.md`, `VI.9`); tratar MUST FIX e registrar o veredito.
- [ ] T078 Reexecutar a análise de consistência (`spec` × `plan` × `tasks` × `contracts`) e registrar em `analysis.md` (a ser criado pela sessão principal).
- [ ] T079 Abrir PR `feature/015-conformidade-pre-release` → `develop` com todos os checks verdes (`VII.2`).

## Dependências e ordem

- Fase 2 antes de qualquer mudança de produção. Fase 3 (US2) antes das demais porque toca todos os arquivos de `financas` e fixa mensagens.
- US1 (T027–T034) antes de US3 T035 (os nomes novos de `Moeda` nascem em T031).
- US4 T046 depende de T009 e T044; T049 depende de T008; T040 depende de T005 e de T039.
- US5 T056 depende de T054; US6 e US7 são independentes das demais após a Fase 3.
- Paralelismo: apenas as tarefas `[P]` (arquivos de teste novos e disjuntos).
