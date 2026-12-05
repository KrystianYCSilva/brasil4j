# Tasks — Vigência e histórico de revisões

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md), [quickstart](quickstart.md).

**Status** Tarefas de implementação futura. O Claude confirmou o desenho na segunda rodada. T001 exige a 017 funcional em `develop`. [Resultado da revisão](analysis.md).

## Phase 1 — Setup

- [ ] T001 Confirmar `feature/022-vigencias` sobre `develop` e a implementação da 017 integrada, com `Competencia.parseInteiro(int)` e `Int.toCompetenciaOrNull()` cobertos em JDK 8/21. Conferir a tag final em `ce84367ebafb22d0b75b4d76978d3bb16efb791a` e sua ancestralidade. Registrar os SHAs em `specs/022-vigencias/analysis.md`. Preservar o protótipo local por hash e executar num checkout isolado apenas com arquivos versionados (VII.1, III.1).
- [ ] T002 Confirmar o Design Quality Gate e registrar a caracterização da 017 e `clean verify` da base em JDK 8 e 21. Conferir no `pom.xml` e nos POMs dos três módulos execuções do Failsafe, JaCoCo, Enforcer e o perfil PIT (III.2, IV).

## Phase 2 — Foundational

- [ ] T003 Congelar os vetores independentes de limite, procedência, referência, revisão e casos de rubrica em `brasil4j-core/src/test/resources/022-vigencias/vetores.csv`, com edição e oráculos da [pesquisa](research.md). Preparar as sondas de T020. As expectativas ficam no teste, separadas do cálculo da biblioteca (V.2, VI.8).
- [ ] T004 Registrar em `specs/022-vigencias/analysis.md` o último GREEN, comando, JDK, falha esperada, observada e GREEN por invariante. Separar o RED de superfície ausente dos REDs de comportamento. Usar as linhas de US1–US3 como índice dos casos. Para cada comportamento novo em uma linha, executar o RED isolado e imediatamente o GREEN correspondente antes do próximo caso. Se uma operação já passar por herdar o comportamento anterior, registrar como regressão, com contraexemplo para provar sua parte nova quando houver (III.1).

## Phase 3 — US1 · Representar períodos inclusivos (P1)

**Teste independente** Verificar 29/02/2024, dezembro de 2024 a janeiro de 2025 e um recorte de unidade única.

| Ciclo | Asserção que orienta o RED e o GREEN |
| --- | --- |
| Fábricas | Início obrigatório, fim finito obrigatório, sem termo explícito, igualdade de limites válida, inversão rejeitada. |
| Pertencimento | Bissexto, virada de ano e bordas inclusivas. Fim máximo declarado versus ausente nas duas unidades. |
| Ordem e identidade | Início, fim finito e sem termo no empate. CompareTo coerente com igualdade estrutural e hash nos dois tipos. |
| Interseção | Disjunta, pontual, interna, sem termo com finito máximo e dois períodos sem termo. No empate entre sem termo e máximo finito, o resultado é finito. |
| Subtração | Zero, um ou dois recortes, ambos os lados, sem termo preservado quando sobra a lateral direita. Na borda mínima não criar antecessor; na máxima não criar sucessor. Recortar o máximo isolado de período sem termo deixa somente a lateral esquerda ou ausência se o início for o máximo. |
| Integração 017 | Caracterizar 202412, 202501, inteiro inválido e ano <1000. O adaptador do consumidor aborta após rejeição de AAAAMM, e o período aceita `YearMonth` diretamente. |

- [ ] T005 [US1] Executar REDs em `brasil4j-core/src/test/java/io/github/brasil4j/tempo/VigenciaDataTest.java` e `VigenciaCompetenciaTest.java`, alternados com T006. Conferir cada linha em ambas as unidades e as mensagens nativas do contrato para nulo e inversão (FR-001/002/008, SC-001).
- [ ] T006 [US1] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/tempo`. Materializar [início civil](data-model.md#data-inicio), [fim civil](data-model.md#data-fim), [início mensal](data-model.md#competencia-inicio) e [fim mensal](data-model.md#competencia-fim). Reusar a lógica interna de limites.
- [ ] T007 [US1] RED de fábricas Kotlin explícitas e extensões `fimOuNulo` e `intersecaoOuNulo`, incluindo presença e ausência, em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/tempo/VigenciasTest.kt` antes de criar `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/tempo/Vigencias.kt`. Criar `brasil4j-core/src/test/java/io/github/brasil4j/tempo/VigenciasJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/tempo/VigenciasKotlinJarIT.kt` com asserções de `CodeSource` e casos da história (III.3).

**Checkpoint interno** T005–T007 com ambas as unidades e consumo empacotado nos JDKs 8/21.

## Phase 4 — US2 · Resolver precedência em cada revisão (P2)

**Teste independente** Uma exceção em março, dentro da regra geral de janeiro a abril, produz três trechos e deixa lacuna em maio.

| Ciclo | Asserção que orienta o RED e o GREEN |
| --- | --- |
| Estado inicial e entradas | Revisão zero vazia e sem origem. Revisão futura/negativa rejeitada. Nulos obrigatórios, chave/origem vazias após `String.trim()`, incluindo tabulação e U+0000, NBSP aceito e preservação literal das bordas. Conferir as mensagens nativas do contrato. |
| Inclusão | Uma mudança aceita cria uma revisão e uma ocorrência de origem consultável. Adjacência aceita e interseção inclusiva rejeitada na mesma prioridade, inclusive fim máximo finito versus sem termo no máximo. Preservar a origem comum da nova revisão e ocorrência em inclusão e a revisão anterior em caso de falha. |
| Precedência e ordem | Aceitar prioridades distintas, inclusive mínimo e máximo de `int`. Empate de início, fim finito e sem termo, ordem por prioridade decrescente sob limites iguais. |
| Sequência | Três trechos do exemplo, lacunas, eventos simultâneos de início e saída, trechos contíguos da mesma ocorrência e distinção entre inserções iguais. |
| Extremos e integridade | Comparar janela pequena com oráculo pontual e janela de mínimo a máximo com lista esperada, em ambas as unidades. Exercitar máximo finito versus sem termo e proibir mutação das listas. Asserir os marcadores de apresentação e paridade por campos, incluindo identidade local e origem. Cobrir incremento em `Long.MAX_VALUE - 1` e falha em `Long.MAX_VALUE` pela operação interna `proximaRevisao(long)`. |

- [ ] T008 [US2] Escrever REDs em `brasil4j-core/src/test/java/io/github/brasil4j/tempo/HistoricoVigenciasTest.java`, alternados com T009. Usar testes parametrizados ou fixtures equivalentes para os dois tipos (FR-003/004/006, SC-002/004/005).
- [ ] T009 [US2] GREEN/REFACTOR dos tipos de histórico, ocorrência e trecho efetivo sob `brasil4j-core/src/main/java/io/github/brasil4j/tempo`. Implementar [chave](data-model.md#historico-chave), [revisão](data-model.md#revisao-numero), [origem da revisão](data-model.md#revisao-origem), [identidade de ocorrência](data-model.md#ocorrencia-revisao), [período registrado](data-model.md#ocorrencia-periodo), [prioridade](data-model.md#ocorrencia-prioridade), [valor](data-model.md#ocorrencia-valor), [origem da ocorrência](data-model.md#ocorrencia-origem), [período efetivo](data-model.md#trecho-periodo) e [ocorrência efetiva](data-model.md#trecho-ocorrencia). Revisar custo por fronteira, sem enumeração do tempo.
- [ ] T010 [US2] RED de `selecionarOuNulo` e `origemDaRevisaoOuNulo` no teste Kotlin de T007, incluindo lacuna, revisão zero, revisão válida com origem e revisão inválida, seguido de GREEN na fachada. Estender ambos os JarITs de T007 com ordem, precedência, lacuna e origem, em JDK 8 e 21 (FR-006/008, SC-002/005).

**Checkpoint interno** T008–T010 com seleção, registro e sequência efetiva nas duas granularidades.

## Phase 5 — US3 · Registrar correções retroativas (P3)

**Teste independente** Alterar março de uma vigência sem termo e repetir a consulta pela revisão anterior.

| Ciclo | Asserção que orienta o RED e o GREEN |
| --- | --- |
| Substituição | Uma ocorrência aberta recortada em duas laterais. Período que cruza mais de uma ocorrência preenche também a lacuna. As sobras mantêm valor, origem e identidade de criação. |
| Retirada | Remover somente o trecho e a prioridade indicados. Aparece prioridade inferior ou lacuna. Origem da retirada consultável nos dois casos. |
| Falhas e bordas | Prioridade ausente ou recorte disjunto preservam revisão. Cobrir mínimo e máximo nas duas unidades, incluindo retirada/substituição do último ponto sobre período sem termo e conservação da lateral esquerda. Conferir a origem comum da revisão e nova ocorrência da substituição. Verificar as mensagens para faixa disjunta e prioridade ausente. |
| Histórico | Mesma referência reproduz respostas distintas em revisões anteriores e atuais. Duas alterações a partir do mesmo receptor têm snapshots independentes e revisão ordinal local. |

- [ ] T011 [US3] Escrever REDs em `brasil4j-core/src/test/java/io/github/brasil4j/tempo/HistoricoVigenciasCorrecoesTest.java`, alternados com T012 em cada caso (FR-003/005/006, SC-003/004).
- [ ] T012 [US3] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/tempo/HistoricoVigencias.java`, preservando [origem consultável](data-model.md#revisao-origem) e [identidade](data-model.md#ocorrencia-revisao) das sobras. Repetir os testes cumulativos.
- [ ] T013 [US3] Estender ambos os JarITs de T007 com substituição, retirada com revelação e lacuna, referência repetida em duas revisões e origem explícita. Conferir as duas JVMs e registrar o checkpoint no relatório (III.3, FR-008).

**Checkpoint interno** T011–T013 comprovam correções e reprodução da revisão anterior.

## Phase 6 — US4 · Demonstrar validade documental e aceitação (P4)

**Teste independente** Consultar 31/12/2025 e 01/01/2026 para regra sintética de aceitação. Preservar separadamente a validade declarada.

- [ ] T014 [US4] RED nos exemplos `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/VigenciaExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/VigenciaKotlinExemplosTest.kt`. Fixar o roteiro no recurso `brasil4j-exemplos/src/test/resources/022-vigencias/casos.csv`. Afirmar [validade declarada](data-model.md#exemplo-declarada) fechada, sem termo ou desconhecida, [aceitação](data-model.md#exemplo-aceitacao) consultada por data e revisão no histórico da chave opaca de modelo e edição, e leitura da rubrica antes e depois da correção (FR-007/008, SC-005/006).
- [ ] T015 [US4] GREEN/REFACTOR nos arquivos de T014. Compor os valores e o histórico do core na aplicação didática, com `Competencia.parseInteiro` e a extensão Kotlin da 017. Manter a exposição dos casos por Surefire.
- [ ] T016 [US4] Executar os mesmos casos pelos JARs com `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/VigenciaExemplosJarIT.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/VigenciaKotlinExemplosJarIT.kt`. Declarar em `brasil4j-exemplos/pom.xml` o plugin Failsafe gerenciado pelo POM pai, se ainda ausente, e conferir `CodeSource` em JDK 8 e 21 (III.3).

**Checkpoint interno** T014–T016 provam a fronteira do consumidor, inclusive por JAR.

## Phase 7 — Polish e validação transversal

- [ ] T017 Documentar os exemplos e o comando Maven no `brasil4j-exemplos/README.md`. Registrar autoridade, edição e limites em `docs/fontes.md` com IDs do catálogo vigente e atualizar `CHANGELOG.md` na seção de desenvolvimento.
- [ ] T018 Atualizar a descrição de `tempo` em `.context/patterns/architecture.md` com períodos e histórico e verificar `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java` para AR-10, sem novas arestas de saída. Se o teste integrado na 017 já cobrir o pacote inteiro, reutilizá-lo. Exercitar os tipos novos e a fronteira do adaptador segundo POM/AR-2. Conferir Javadocs/KDocs.
- [ ] T019 Rodar a matriz de `specs/022-vigencias/quickstart.md` em Java 8 e 21. Arquivar Surefire, Failsafe, exemplos, JaCoCo ≥90% linhas e ≥85% ramos em core e adaptador, ArchUnit, Enforcer, DocLint, bytecode 52 dos dois JARs, Dokka e PIT ≥90% no JDK 21.
- [ ] T020 Executar japicmp 0.26.1 em JDK 21 nos dois artefatos contra a `v0.3.0` final. Em JDK 8 e 21, recompilar sondas Java/Kotlin da API publicada e comparar a execução binária com troca de JARs e saídas fixas. Reexecutar a caracterização da conversão da 017 no candidato e comparar com o SHA de `develop` registrado em T001.
- [ ] T021 Consolidar `specs/022-vigencias/analysis.md` com rastreio requisito–teste, SHA, comandos, saídas e parecer independente do diff. O futuro PR de implementação vai para `develop` com os gates verdes (VI.9, VII.1–VII.3).

## Dependencies & Execution Order

`017 funcional em develop → T001–T004 → US1 → US2 → US3 → US4 → T017–T021`. Fechar o ciclo e o checkpoint de cada história antes de abrir a seguinte.

## Parallel Example

Depois de estabilizar a assinatura de uma história, os consumidores Java e Kotlin podem preparar seus próprios casos empacotados em arquivos distintos. Adaptadores e fixtures passam pelo RED correspondente antes da implementação.

## Implementation Strategy

Entregar valores de período primeiro, depois identificação e ordenação por revisão, correções e composição de credenciais nos exemplos. Os gates executados ficam associados ao commit candidato.
