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

- [X] T001 Confirmar `feature/015-conformidade-pre-release` a partir de `develop` em `6dd2aef` e registrar a base (`VII.1`).
- [X] T002 Baseline `./mvnw -B clean verify` em JDK 8 e JDK 21; registrar contagem de testes e JaCoCo por módulo.
- [X] T003 Baseline PIT (`-Pmutation`) por pacote; registrar `financas` em `research.md` R11 (`TQ-10`).
- [X] T004 Revisar o Design Decisions de `plan.md` contra `.context/standards/review-checklist.md`; corrigir o plano antes de qualquer código.

## Phase 2: Caracterização (rede de segurança, antes de qualquer mudança; `TQ-2`)

- [X] T005 [P] `TCORE/financas/FormatadorMonetarioCaracterizacaoTest.java`: vetores congelados de `formatar` e `lerMoeda` em `PT_BR`, `CONTABIL_PT_BR`, `NUMERO_PT_BR`, `SPED`, `DECIMAL_PONTO` e `Builder`, incluindo exceções exatas e mensagens (base da extração `AnalisadorMonetario`).
- [X] T006 Reproduzir a divergência JDK 8/21: sonda temporária (fora do repositório) que imprime `Currency.getInstance("USD").getSymbol(Locale.ROOT)` e `Character.getType` de `U+20BF` e `U+20C0` nos dois JDKs; gravar o resultado em `research.md` R1 e remover o marcador "a reproduzir".
- [X] T007 Inventariar os símbolos usados nos testes existentes (`grep` em `TCORE/financas`, `TKT`, `EX`) e conferir cada um contra o repertório M2 de `data-model.md`; os vetores de espaço Unicode de `TCORE/financas/FormatadorMonetarioTest.java:100,240` (NBSP, `U+1680`, `U+2000..`, bordas) passam a ser criados com `RegraDominio.aceitarTudo()` para continuar testando a rejeição **no formatador**; registrar em `research.md` R9 qualquer outro símbolo que passe a ser rejeitado e decidir.
- [X] T008 [P] `TCORE/financas/ArredondamentoCaracterizacaoTest.java`: política padrão e customizada (vizinho `FLOOR`/`CEILING`) pelos cinco caminhos de `AritmeticaMonetaria.java:133,146,237,315,337` via API pública (`Dinheiro.de`, `multiplicar`, `Percentual.aplicarSobre`, `converter` direto e invertido, `dividir`, `apurar NO_TOTAL`), zero normalizado e divisão não terminante.
- [X] T009 [P] `TCORE/financas/ResiduoCaracterizacaoTest.java`: `ratear` com `PRIMEIRAS_PARCELAS`/`ULTIMAS_PARCELAS` (restos `0..n-1`, total negativo), `alocar` com empates e pesos de escalas distintas, reconciliação `NO_TOTAL` com empates.
- [X] T010 [P] `TCORE/financas/MoedaCompatibilidadeCaracterizacaoTest.java`: congelar **só o que se preserva**: compatibilidade aritmética entre `QuantiaMonetaria` de símbolos diferentes (soma, comparação, conversão), captura de instantâneo de implementação do consumidor e `mesmaMoeda`. A expectativa antiga de igualdade de `MoedaPadrao` (sem símbolo) **não** é congelada: a nova expectativa entra como RED em T054/T056.
- [X] T011 [P] `TCORE/financas/TaxaCambioConversaoCaracterizacaoTest.java`: conversão direta, invertida, `inverter()`, `converterParBidirecional`, arredondamento retido.
- [X] T012 [P] `TCORE/financas/ExtensoSubunidadeCaracterizacaoTest.java`: saídas de `ExtensoMonetario` com e sem subunidade, moedas de `0`/`2`/`3` casas.
- [X] T013 [P] `TKT/FinancasChamadasCaracterizacaoTest.kt`: toda chamada Kotlin que usa argumento padrão (cada função de `contracts/api.md` §9) com resultado congelado.
- [X] T014 `TCORE/trabalhista/ctps/CtpsProfileTest.java`: conferir cobertura de UF válida, inválida, minúscula, com espaço, vazia; acrescentar os casos ausentes.
- [X] T015 Rodar T005–T014 em JDK 8 e 21 (todos verdes contra o código atual) e fazer commit `test(015): caracteriza ...`.

## Phase 3: US2 — Diagnósticos estáticos e política de nulos (P1)

**Independent Test**: `PoliticaNuloTest` e `EcoDiagnosticoTest` verdes em JDK 8 e 21.

- [X] T016 [P] [US2] `TCORE/financas/PoliticaNuloTest.java` (red): `@ParameterizedTest` com um caso nomeado por parâmetro de referência público de `financas` (inclui `compareTo`, texto de `lerMoeda`, `Moeda.deIso(null, 2)`, critério nulo em `apurar` com `POR_FAIXA`), `assertThrowsExactly(NullPointerException.class, ...)` e mensagem exata; `Moeda.mesmaMoeda(null, x)` devolve `false`; casos separados que **permanecem** `IllegalArgumentException` (divisor zero, alíquota negativa, largura inválida, elemento de tipo errado em lista bruta, retorno nulo de callback).
- [X] T017 [P] [US2] `TCORE/financas/EcoDiagnosticoTest.java` (red): um caso por local de `research.md` R2 com sentinelas (`"ZZZ/7"`, casas `19`) e mensagem exata estática de `contracts/api.md` §5; assertiva negativa de que a sentinela não aparece.
- [X] T018 [US2] Fechar o inventário de nulos em `research.md` R2 com os pontos adicionais da revisão (`FormatadorMonetario.lerMoeda:182`, `ValidacaoMoeda:23,120,140`, `compareTo`), retirando `Dinheiro.equals:494-499`; separar nulo de divisor zero, alíquota negativa (`TabelaProgressiva.java:361-363`), largura inválida e tipo errado em lista bruta; listar os Javadocs de `ApresentacaoMonetaria`, `LeitorMonetario`, `MetodoArredondamento` e demais a atualizar com `@throws NullPointerException`.
- [X] T019 [US2] `CORE/financas/AritmeticaMonetaria.java`, `ValidacaoMoeda.java`, `Moeda.java`, `MetodoArredondamento.java`: `Objects.requireNonNull` com mensagem estática para **argumentos**; separar em helper próprio a validação de **retorno** de callback (`CalculoFinanceiro`, política de arredondamento, `LeitorMonetario`), que continua `IAE` estática (`exigirBigDecimalPadrao` hoje serve aos dois, `:51-59`); `IAE` para o restante.
- [X] T020 [US2] `CORE/financas/Dinheiro.java`, `Real.java`, `Dolar.java`, `Euro.java`, `QuantiaMonetaria.java`: nulos e mensagens estáticas (inclui `Dinheiro.java:484`, `QuantiaMonetaria.java:25`).
- [X] T021 [US2] `CORE/financas/TaxaCambio.java`, `Percentual.java`, `CalculadoraFinanceira.java`: nulos e mensagens estáticas (`TaxaCambio.java:212,237`).
- [X] T022 [US2] `CORE/financas/TabelaProgressiva.java`, `ApuracaoProgressiva.java`: nulos e mensagens estáticas (`TabelaProgressiva.java:221,307`, `ApuracaoProgressiva.java:114`).
- [X] T023 [US2] `CORE/financas/FormatadorMonetario.java` (`lerMoeda:182`: nulo separado de vazio e `> 128`), `FormatadorPosicionalMonetario.java`, `ExtensoMonetario.java`, `VocabularioMoedaExtenso.java`, `LeitorMonetario.java`: nulos e Javadoc `@throws`.
- [X] T024 [US2] Migrar testes de `TCORE/financas/*` (expectativas `IAE` de nulo para `NPE`): `DinheiroNucleoTest`, `MoedaArredondamentoTest`, `PercentualTest`, `RateioAlocacaoTest`, `TabelaProgressivaTest`, `TaxaCambioTest`, `CalculadoraFinanceiraTest`, `FormatadorMonetarioTest`, `FormatadorPosicionalMonetarioTest`, `ExtensoMonetarioTest`, `VocabularioMoedaExtensoTest`, `LeitorMonetarioPadroesTest` e os contratos abstratos `ApresentacaoMonetariaContractTest`, `LeitorMonetarioContractTest`, `CalculoFinanceiroContractTest` (com as subclasses de consumidor).
- [X] T025 [US2] Migrar `TKT/FinancasTest.kt`, `TKT/FinancasJarIT.kt`, `TCORE/financas/FinancasJarIT.java` e `EX` (Java e Kotlin) para as novas exceções e mensagens.
- [X] T026 [US2] Green: T016, T017 e a suíte de `financas` em JDK 8 e 21; refactor sem alterar comportamento; commit.

## Phase 4: US1 — Determinismo JDK 8/21 (P1)

**Independent Test**: `MoedaDeterminismoTest` produz os mesmos resultados em JDK 8 e 21.

- [X] T027 [P] [US1] `TCORE/financas/MoedaDeterminismoTest.java` (**RED confirmado antes de T029–T031**): `>= 30` vetores nomeados com resultado esperado fixo e idêntico nos dois JDKs (cada limite de faixa de M2 em `N`/`N+1`, `U+20BF`, `U+20C0`, `U+200B`, `U+2028`, `U+FEFF`, substituto isolado, par UTF-16 válido e inválido, emoji rejeitado no padrão, `deJdk` de `BRL/2`, `USD/2`, `EUR/2`, `USD/0` e `BRL/3` (fallback: símbolo = código), `JPY`, `KWD`, `XXX`), sem depender de `Locale`; a promessa de paridade vale para `Currency` já construída e casas explícitas (`Currency.getInstance` depende do catálogo do JDK do chamador).
- [X] T028 [P] [US1] `TCORE/financas/RegraDominioContractTest.java` (abstrato: `verificar` nunca nulo e determinístico, `de`, `aceitarTudo`, `e` com primeira rejeição vencendo e curto-circuito, mensagens exatas de `NullPointerException` da Spec 013), `RegraDominioPadraoTest.java` e `RegraDominioConsumidorContractTest.java` (`TQ-3`).
- [X] T029 [US1] Criar `CORE/financas/RegraDominio.java` (contrato idêntico à Spec 013, seção 1) e `CORE/financas/LimitesMonetarios.java` (as `6` constantes `INV`, o teto absoluto e as três regras padrão de `data-model.md` M4); Javadoc completo (`JA-15`); avisar a Spec 013 de que o tipo já existe (nota no PR).
- [X] T030 [US1] Criar `CORE/financas/RepertorioSimbolo.java` (faixas M2) e trocar a validação de `ValidacaoMoeda.java:139-163` (sem `Character.getType`); invariantes fixas antes da regra.
- [X] T031 [US1] `CORE/financas/Moeda.java`: `de` (3 e 4 parâmetros), `deIso`, `deJdk` determinístico; `ValidacaoMoeda.criarGeral` com regra; manter `Moeda.BRL/USD/EUR`; as renomeações quebram os chamadores, então T035 entra no mesmo commit (build verde).
- [X] T032 [US1] `TCORE/financas/MoedaSimboloInjetavelTest.java` (**antecipado: escrever antes de T030**): moeda com emoji criada por regra do consumidor circula por `Dinheiro` e `FormatadorMonetario`; para o `ExtensoMonetario`, `XCN` é registrada com `comVocabulario` antes de chamar o extenso (que rejeita moedas sem vocabulário, `ExtensoMonetario.java:202`); regra que lança propaga; regra com mensagem própria devolve exatamente essa mensagem; invariantes `1..16` aplicam à regra injetada; vetores de espaço Unicode migrados de `FormatadorMonetarioTest:100,240`.
- [X] T033 [US1] Executar T027 em Corretto 8 e 21 e comparar a saída vetor a vetor; registrar em `research.md` R1.
- [X] T034 [US1] Green, refactor, commit (`feat(financas): símbolo determinístico e regra injetável`).

## Phase 5: US3 — Fechar assinaturas (P1)

**Independent Test**: tudo compila com os nomes novos; suíte da Spec 012 e T005 verdes.

- [X] T035 [US3] Migrar chamadas `Moeda.of` → `Moeda.de`, `Moeda.iso` → `Moeda.deIso`, `fromJdkCurrency` → `deJdk` e `fromRoundingMode` → `deModoJdk` em `TCORE/financas/*` (11 arquivos), `TKT/*`, `EX/**` (4 arquivos), `brasil4j-exemplos/README.md`, `docs/planejamento/v0.3.0/descoberta/financeiro/recorte.md`, **`CHANGELOG.md:16`** e a referência da API sucessora no contrato histórico da Spec 009; **no mesmo commit verde de T031** (renomeação com todos os consumidores).
- [X] T036 [US3] `TCORE/financas/VocabularioMoedaExtensoTest.java` e `ExtensoMonetarioTest.java:269-271` (red): getters de subunidade devolvem `Optional`.
- [X] T037 [US3] `CORE/financas/VocabularioMoedaExtenso.java` e `ExtensoMonetario.java`: `Optional`; Javadoc sem "ou `null`" (T036, T012 e `ExtensoMonetarioTest:269-271` verdes); commit atômico com T036.
- [X] T038 [US3] `TCORE/financas/FormatadorMonetarioTest.java` (red, inclui as asserções `toString` de `:147-148` que citam `semSinal`): `Builder` com `REJEITADO` igual a `SPED`, rejeição de negativo e de sinal **na parte numérica** da leitura, ida e volta com símbolos literais `X-` e `(X)`, combinações com símbolo e agrupamento.
- [X] T039 [US3] `CORE/financas/FormatoNegativoMonetario.java` e `FormatadorMonetario.java`: `REJEITADO`, remover `semSinal`, atualizar `SPED`, `build()`, `equals`, `hashCode`, `toString`, Javadoc (T005 e T038 verdes); commit atômico com T038.
- [X] T040 [US3] Extrair `CORE/financas/AnalisadorMonetario.java` (gramática de leitura, `data-model.md` M8) com T005 verde a cada passo; `FormatadorMonetario` com complexidade por método `<= 10` e menos de `330` linhas.
- [X] T041 [US3] `TKT/FinancasSobrecargasTest.kt` (red) e `KT/Financas.kt`: sobrecargas no lugar de argumentos padrão (`contracts/api.md` §9), chamadas Java às sobrecargas, argumentos nomeados migrados; KDoc em cada sobrecarga e nota de que `null` vindo de Java gera o `NullPointerException` do núcleo; T013 verde (resultados idênticos).
- [X] T042 [US3] Green, Dokka sem avisos, commit.

## Phase 6: US4 — Extensibilidade e limites (P1)

**Independent Test**: contratos de `ConversaoMonetaria` e `CriterioResiduo` verdes com implementação de consumidor; limites `N/N+1`.

- [X] T043 [P] [US4] `TCORE/financas/ConversaoMonetariaContractTest.java` (abstrato), `TaxaCambioConversaoContractTest.java`, `ConversaoMonetariaConsumidorContractTest.java` (lambda) (red): moeda e escala do resultado, política retida, nulos, destino divergente, origem não suportada, retorno nulo e de outra moeda.
- [X] T044 [P] [US4] `TCORE/financas/CriterioResiduoContractTest.java` (abstrato), `PoliticaResiduoContractTest.java`, `CriterioResiduoConsumidorContractTest.java` (red; o consumidor usa desempate **diferente** do padrão): índices distintos, quantidade exata, rejeição de retorno inválido, soma preservada, peso zero e faixa de valor exato zero nunca creditados, total negativo, resíduo zero (critério não invocado), `POR_FAIXA`, critério nulo (NPE), cópia defensiva do array.
- [X] T045 [US4] Criar `CORE/financas/ConversaoMonetaria.java` (SAM com `Moeda destino`); `TaxaCambio implements ConversaoMonetaria` (valida origem e destino) mantendo `converter(Dinheiro[, MetodoArredondamento])`; novas `Dinheiro.converter(ConversaoMonetaria, Moeda[, MetodoArredondamento])` com validação genérica e política retida; T011 e T043 verdes.
- [X] T046 [US4] Criar `CORE/financas/CriterioResiduo.java`; `PoliticaResiduo implements CriterioResiduo`; `AritmeticaMonetaria.distribuirUnidadesMaioresRestos` passa a montar só os itens elegíveis (fração positiva), copiar o array e validar/mapear o retorno; `ratear`/`alocar` com sobrecargas `(…, CriterioResiduo)` e `(…, CriterioResiduo, RegraDominio<Integer>)` (regra avaliada, depois teto absoluto; `alocar` valida `pesos.size()` antes de `toArray()` e confere o tamanho depois) em `Dinheiro.java`, `Real.java`, `Dolar.java`, `Euro.java`, `QuantiaMonetaria.java`.
- [X] T047 [US4] Equivalência: T009 verde contra a nova implementação (vetores congelados); só então remover o ramo antigo por identidade de enum (`AritmeticaMonetaria.java:384-386`).
- [X] T048 [US4] `TCORE/financas/TabelaProgressivaTest.java` (red) e `CORE/financas/TabelaProgressiva.java`: `apurar(..., CriterioResiduo)` (NPE para critério nulo mesmo com `POR_FAIXA`) e `Builder.regraFaixas(RegraDominio<Integer>)` (conta só faixas limitadas, recebe a quantidade proposta, avaliada antes de mutar, rejeição deixa o `Builder` reutilizável); `ModoApuracaoProgressiva` intacto (`D-06`).
- [X] T049 [US4] `AritmeticaMonetaria.java`: `arredondarParaMoeda` e `modoPadrao` unificam os cinco ramos (T008 verde antes e depois); Javadoc de `MetodoArredondamento` com a restrição de política customizada.
- [X] T050 [US4] `TCORE/financas/LimitesFronteiraTest.java` (**RED executado antes de T046, T048 e T049**): `N/N+1` para precisão `38/39`, casas `18/19`, código `16/17`, símbolo `16/17`, nome em extenso `48/49`, escala de `Percentual` `40/41`, texto decimal `64/65`, largura `1/64/65`, leitura `128/129`, itens `10_000/10_001` (regra padrão) e regra do consumidor com mensagem própria, faixas `999/1000` (a aberta não conta) e regra do consumidor, teto absoluto `1_000_000/1_000_001` mesmo com regra permissiva, `MathContext` `90/91`.
- [X] T051 [US4] Substituir constantes privadas duplicadas por `LimitesMonetarios` onde são INV; documentar os DER em Javadoc; `ArchitectureTest` continua verde.
- [X] T052 [US4] `TKT/FinancasTest.kt` e `TKT/FinancasJarIT.kt`: lambdas SAM de `ConversaoMonetaria` e `CriterioResiduo` e compartilhamento de `RegraDominio` a partir de Kotlin (`KF-3`), contra os JARs com asserção de `codeSource` (`TQ-7`).
- [X] T053 [US4] `EX/java/.../ExtensibilidadeExemplosTest.java`, `EX/kotlin/.../ExtensibilidadeKotlinExemplosTest.kt` e `TCORE/financas/FinancasJarIT.java`: exemplos de `quickstart.md` como testes (`TQ-8`) e as extensões novas (conversão, critério, regras) em Java contra o JAR empacotado com `codeSource` (`TQ-7`).

## Phase 7: US5 — Contratos de teste (P2)

- [X] T054 [P] [US5] `TCORE/financas/MoedaContractTest.java` (abstrato), `MoedaPadraoContractTest.java`, `MoedaConsumidorContractTest.java`: (a) igualdade da própria implementação (reflexiva, simétrica, `hashCode`; biblioteca por código, casas e símbolo — **RED** contra a igualdade antiga; consumidor pode usar outra noção); (b) `Moeda.mesmaMoeda` por `(código, casas)`; (c) instantâneo em `Dinheiro` e soma entre símbolos diferentes; mais `MoedaCompatibilidadeAritmeticaTest.java` com **moeda não canônica**: soma, subtração, `compareTo == 0`, conversão, tabela, `TaxaCambio.de` rejeitando `BRX/2→BRX/2` com símbolos diferentes, e `HashMap`/`HashSet`/`TreeSet` com quantias da mesma moeda contábil.
- [X] T055 [P] [US5] `TCORE/financas/MetodoArredondamentoContractTest.java` (abstrato), `MetodoArredondamentoPadraoContractTest.java` (as 7 políticas), `MetodoArredondamentoConsumidorContractTest.java`.
- [X] T056 [US5] `CORE/financas/MoedaPadrao.java`: `equals`/`hashCode` incluem o símbolo (Q3); `CORE/financas/ValidacaoMoeda.java`: `mesmaMoeda(MoedaPadrao, MoedaPadrao)`; trocar `moeda.equals` por essa comparação em **todas** as guardas e `hashCode`: `Dinheiro.java:482,501,507`, `TabelaProgressiva.java:219,237,242,305`, `TaxaCambio.java:65,210,230,233` e nos `equals`/`hashCode` de `TaxaCambio`; os `hashCode` de `Dinheiro`, `TaxaCambio` e `TabelaProgressiva` usam o mesmo par `(código, casas)` do `equals`; Javadoc de `Moeda`; T010 e T054 verdes; **commit atômico** com T054.
- [X] T057 [US5] Confirmar que os contratos entram no escopo do PIT (não excluídos) e rodam em `surefire`.

## Phase 8: US6 — Proveniência e governança (P2)

- [X] T058 [US6] Reescrever o Javadoc de `MetodoArredondamento.ABNT_NBR_5891` ("desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14)"; identificador mantido) e de `Moeda.deIso`/`deJdk` (`research.md` R7); revisar `F-14` em `docs/fontes.md` e **`docs/planejamento/v0.3.0/descoberta/financeiro/recorte.md:25`**, que classifica a NBR 5891 como `OFICIAL`/`NORMA_TECNICA` (reescrever como convenção técnica com citação pendente).
- [X] T059 [US6] Busca textual `grep -rniE "conforme a norma|ISO 4217 validada|oficial|norma" brasil4j-core/src/main brasil4j-kotlin/src/main docs README.md specs/008-nucleo-monetario` (inclui `Uf.getNome`/`getCapital`); classificar cada ocorrência (aceita com fonte, reescrita, fora de escopo) e registrar o resultado no commit (`V.5`).
- [X] T060 [US6] `docs/fontes.md` `F-13` e `F-08`: cada alegação vinculada a escopo, edição/emenda ou vigência e evidência confirmada na fonte; se a edição não for confirmável, registrar "edição não identificada" e a data de consulta.
- [X] T061 [US6] `docs/fontes.md`: `F-09` apenas IBGE (BC250 2023, edição, escopo e evidência); nova **`F-24`** `CONVENCAO_TECNICA` descrevendo a relação UF→DDD (Anatel, consulta de 2026-11-26) com escopo "não é partição; `61` consta em `GO` e `DF`"; só citar plano de numeração e resolução após confirmação em fonte oficial; atualizar o Javadoc de `Uf.getDdds`.
- [X] T062 [US6] Acrescentar a `specs/008-nucleo-monetario/plan.md` o adendo de `research.md` R12.

## Phase 9: US7 — `geografia` aditivo (P2)

- [X] T063 [P] [US7] `TCORE/geografia/UfTest.java` (red): `fromSigla` parametrizado com as `27` siglas e os negativos (`"sp"`, `" SP"`, `"SP "`, espaços dos dois lados, `""`, `"XX"`, `null`).
- [X] T064 [P] [US7] `TCORE/geografia/UfTurcoTest.java`: `Locale` turco com `@ResourceLock(Resources.LOCALE)` e restauração em `finally`; `fromName("Piauí")`, `"pará"`, `"SÃO PAULO"`.
- [X] T065 [US7] `CORE/geografia/Uf.java`: `POR_SIGLA` e `fromSigla` com Javadoc (T063 verde).
- [X] T066 [US7] `CORE/trabalhista/ctps/CtpsProfile.java`: remover `UFS_BY_SIGLA`, usar `Uf.fromSigla(...).orElse(null)`; `CtpsProfileTest`, `CtpsFacetsTest`, `CtpsPrivacyTest`, `CtpsProvenanceTest` inalterados e verdes.
- [X] T067 [US7] `TCORE/geografia/CodigoMunicipioJarIT.java` ou novo `UfJarIT.java`: `Uf.fromSigla` contra o JAR empacotado.

## Phase 10: Gates finais

- [X] T068 Rodar `./mvnw -B test -pl brasil4j-exemplos -am`; atualizar `brasil4j-exemplos/README.md`; os exemplos mudam só por renomeação e nulos (quebra documentada, `TQ-8`).
- [X] T069 `CHANGELOG.md`: entrada da `v0.3.0` para `financas` (superfície nova, nulos, nomes) e `geografia` (`Uf.fromSigla`).
- [X] T070 `ArchitectureTest`: confirmar `AR-5`, `AR-8`, `AR-9`; `docs/arquitetura.md` sem mudança de pacote.
- [X] T071 JaCoCo `>= 90%` linhas e `>= 85%` branches por módulo.
- [X] T072 PIT (`-Pmutation`): global `>= 89%`; publicar o resultado de `financas` frente à meta de `88%` com contagem de mutantes mortos/total e o tratamento de cada novo sobrevivente; atualizar `.context/standards/testing.md` (TQ-10) e `pitest.mutationThreshold` somente se a medição final superar a linha de base (nunca baixar).
- [X] T073 `./mvnw -B clean verify` em Corretto 8.
- [X] T074 `./mvnw -B clean verify` em Corretto 21 (DocLint e Dokka limpos).
- [X] T075 `python scripts/check-bytecode.py` (bytecode 52).
- [X] T076 japicmp como em `.github/workflows/verify.yml:58-75`: determinar a tag de baseline (`v0.2.0`), `git archive` para um diretório temporário, `sh ./mvnw -B -ntp -Dmaven.test.skip=true package` nesse diretório, baixar `japicmp-0.26.1` com conferência de `sha256`, e rodar `python scripts/check-api-compatibility.py <diretório-baseline> . <japicmp.jar> ~/.m2/repository` (compara os **dois** módulos); registrar o diff de API de `geografia` (só `Uf.fromSigla`).
- [X] T077 Revisão independente por outro modelo com os 12 lenses (`.context/workflows/llm-review.md`, `VI.9`); tratar MUST FIX e registrar o veredito.
- [X] T078 Reexecutar a análise de consistência (`spec` × `plan` × `tasks` × `contracts`) e registrar em `analysis.md` (a ser criado pela sessão principal).
- [X] T080 Seguimento entre specs (não bloqueia esta PR): a Spec 013 será renumerada para `F-25`/`F-26` depois da integração da 015 (que fica com `F-24`) e terá as tarefas duplicadas T009/T010 removidas; registrar no PR da 015; a branch `feature/013-juros-amortizacao` não é editada por esta spec.
- [X] T079 Abrir PR `feature/015-conformidade-pre-release` → `develop` com todos os checks verdes (`VII.2`).

## Dependências e ordem

- Fase 2 antes de qualquer mudança de produção. Fase 3 (US2) antes das demais porque toca todos os arquivos de `financas` e fixa mensagens.
- **RED antes do código**: T027 e T032 antes de T029–T031; T050 antes de T046, T048 e T049; T054 contra a igualdade antiga antes de T056.
- US1 (T027–T034) antes de US3 T035 (os nomes novos de `Moeda` nascem em T031).
- US4 T046 depende de T009 e T044; T049 depende de T008; T040 depende de T005 e de T039.
- US5 T056 depende de T054; US6 e US7 são independentes das demais após a Fase 3.
- **Commits verdes atômicos** (cada um passa `verify` em JDK 8 e 21): (1) T031+T035 (renomeação com todos os chamadores, `CHANGELOG.md` e exemplos); (2) T036+T037 (`Optional` com `ExtensoMonetarioTest:269-271`); (3) T038+T039 (enum com `FormatadorMonetarioTest:147-148`); (4) T054+T056 (igualdade com todas as guardas e hashes); demais por tarefa.
- Paralelismo: apenas as tarefas `[P]` (arquivos de teste novos e disjuntos).
- Os ciclos red/green/refactor são registrados no `analysis.md` pela sessão principal (este passo não o cria).
