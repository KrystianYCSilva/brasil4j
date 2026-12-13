# Tasks — Calendário brasileiro

**Entradas** [spec](spec.md), [plano](plan.md), [fontes](research.md), [modelo](data-model.md), [contrato](contracts/api.md) e [roteiro](quickstart.md).

## Phase 1: Setup (Shared Infrastructure)

- [ ] T001 Confirmar a branch `feature/020-calendario-brasileiro` sobre `develop` e exigir a implementação da 022 integrada e verificada, com `tempo.VigenciaData` público e fechado, fim finito distinguível e pertencimento inclusivo. Provar que `fechada(MAX − 1, MAX)` contém ambas as bordas e tem fim finito distinguível de `semFim(MAX − 1)`. Reabrir o desenho se a assinatura ou semântica divergir, antes de RED. Registrar base, API realmente disponível e ancestralidade de `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. Sem esse pré-requisito, manter as tarefas de implementação fechadas em `specs/020-calendario-brasileiro/analysis.md` (II.3, IV.4, AR-10).
- [ ] T002 Conferir a matriz, Java 8 e 21, bytecode e pisos nos POMs. Declarar na tabela de `.context/patterns/architecture.md` a aresta AR-10 `calendario → tempo.VigenciaData` e a fachada Kotlin antes de introduzir o pacote, com JDK e próprio pacote como demais dependências do calendário no core. Planejar a asserção de saída e a direção inversa em T015. Registrar o resultado em `specs/020-calendario-brasileiro/analysis.md`.

## Phase 2: Foundational (Blocking Prerequisites)

- [ ] T003 Preparar em `brasil4j-core/src/test/resources/020-calendario-brasileiro/` os vetores independentes `nacional-fixo.csv`, `federal-2026.csv` (19 datas por edição) e `financeiro-2026.csv` (13 datas). Fixar data, natureza e referência por edição, hora e sentido nos casos parciais, as diferenças 28/30 de outubro e o rótulo financeiro de 03/04 conforme o contrato. Consumir os arquivos em T005, T008 e T011, com a [pesquisa](research.md) como base.
- [ ] T004 Preservar os rascunhos e preparar RED isolado por invariante em `specs/020-calendario-brasileiro/analysis.md`. Partir de T001/T002 e do último GREEN aplicável. Executar somente o teste novo sobre a superfície anterior. Em Java, introduzir o mínimo que compila e observar RED sem a invariante, após registrar a falha de API quando ela ainda estiver ausente. Guardar commit, comando, resultado e falha esperada, distinguindo ausência de API de falha de comportamento sobre API compilável. Adaptadores de delegação pura têm RED pela API ausente e paridade no GREEN. Caracterizar a API publicada com a sonda do [roteiro](quickstart.md) (III.1–III.3).

## Phase 3: User Story 1 — Feriados nacionais fixos (P1)

**Teste independente** Conferir 20/11 antes e depois da lei, 15/11/2026 no domingo e limites do perfil.

- [ ] T005 [US1] RED em `brasil4j-core/src/test/java/io/github/brasil4j/calendario/CalendarioNacionalTest.java`. Consumir T003 e conferir as 8 datas fixas anteriores a 2024 e 9 de 2024 em diante, 20/11/2023 e 20/11/2024, o domingo de 15/11/2026, dia ordinário, sábado e domingo comuns e limites em 01/01/2003 e 31/12/2026. Asserir ausência em 31/12/2002 e 01/01/2027, dia da semana, natureza, edição e ausência de ocorrência em dia comum. Exigir `NullPointerException` exata e mensagem literal `Argumento obrigatório do calendário.` em `CalendarioBrasileiro.de(null)` e `calendario.classificar(null)` (FR-001/002, SC-001, V.4).
- [ ] T006 [US1] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/calendario/`. Criar `EdicaoCalendario.java`, `OcorrenciaCalendario.java`, `CalendarioBrasileiro.java`, `ClassificacaoDia.java`, enums necessários e tabelas internas da edição nacional. Implementar [EdicaoCalendario.perfil](data-model.md#edicao-perfil), [EdicaoCalendario.id](data-model.md#edicao-id), [EdicaoCalendario.fonte](data-model.md#edicao-fonte), [EdicaoCalendario.cobertura](data-model.md#edicao-cobertura), [EdicaoCalendario.ocorrencias](data-model.md#edicao-ocorrencias), [OcorrenciaCalendario.data](data-model.md#ocorrencia-data), [OcorrenciaCalendario.natureza](data-model.md#ocorrencia-natureza), [OcorrenciaCalendario.rotulo](data-model.md#ocorrencia-rotulo), [ClassificacaoDia.data](data-model.md#classificacao-data), [ClassificacaoDia.natureza](data-model.md#classificacao-natureza), [ClassificacaoDia.edicao](data-model.md#classificacao-edicao) e [ClassificacaoDia.ocorrencia](data-model.md#classificacao-ocorrencia). Reusar a cobertura da 022.
- [ ] T007 [US1] RED de `classificarOuNulo` em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/calendario/CalendariosTest.kt`, com casos coberto/ausente e GREEN em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/calendario/Calendarios.kt`. Criar `brasil4j-core/src/test/java/io/github/brasil4j/calendario/CalendarioBrasileiroJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/calendario/CalendarioBrasileiroJarIT.kt` com os vetores da história. Asserir tipos do core e `VigenciaData` em `brasil4j-core-*.jar` e fachada `CalendariosKt` em `brasil4j-kotlin-*.jar`, em JDKs 8 e 21 (FR-007, SC-001/004).

**Checkpoint** Fechar T005–T007 com RED/GREEN e Failsafe sobre o incremento.

## Phase 4: User Story 2 — Administração federal por edição (P2)

**Teste independente** Reproduzir as datas gerais do art. 1º de cada versão, incluindo a alteração de outubro e os três marcos parciais.

- [ ] T008 [US2] RED em `brasil4j-core/src/test/java/io/github/brasil4j/calendario/CalendarioFederal2026Test.java` e `brasil4j-core/src/test/java/io/github/brasil4j/calendario/EdicaoCalendarioTest.java`. Para as 19 datas por edição, comparar natureza, hora e sentido com T003, incluindo 18/02 14h ATÉ, 24/12 e 31/12 13h APÓS. Conferir os 365 dias da cobertura, os quatro resultados 28/30 de outubro e a independência das edições. Na fonte do consumidor, testar os tipos e mensagens exatas do contrato, ausência de eco de entrada, janela fechada e aberta, Iterable vazio e de passo único (segunda iteração falha), nulo e elemento nulo, texto em branco ASCII (incluindo TAB/LF), NBSP presente e preservação de espaços laterais, duplicata idêntica e divergente e fora da janela. Cobrir a matriz de naturezas por perfil, inclusive parcial recusado nos perfis não federais, hora/sentido nulos e naturezas indevidas em `diaInteiro`. Conferir cópia defensiva e igualdade/hash dos valores, inclusive a ordem do mapa (FR-003/005, SC-002/004).
- [ ] T009 [US2] GREEN/REFACTOR nos tipos do T006. Acrescentar as edições federais, fábricas e validação de ocorrência do consumidor. Implementar [OcorrenciaCalendario.horaLimite](data-model.md#ocorrencia-hora) e [OcorrenciaCalendario.sentidoLimite](data-model.md#ocorrencia-sentido), completar `EdicaoCalendario.of` e construir o mapa imutável. Onde a natureza é de dia inteiro, hora e sentido são ausentes (FR-003/005).
- [ ] T010 [US2] Ampliar `CalendariosTest.kt` e os dois JarITs de T007 com edições federais, rótulo e origem, diferença de outubro, 04–05/06 e os três marcos parciais. Conferir `getDiaDaSemana` e os tipos carregados dos JARs (FR-007, SC-002/004).

**Checkpoint** Fechar T008–T010 com RED/GREEN, snapshots e Failsafe.

## Phase 5: User Story 3 — Ajustar por perfil e política (P3)

**Teste independente** Reproduzir o recorte financeiro de 2026 e ajustar para a data elegível mais próxima na direção escolhida.

- [ ] T011 [US3] RED em `brasil4j-core/src/test/java/io/github/brasil4j/calendario/CalendarioFinanceiro2026Test.java` e `brasil4j-core/src/test/java/io/github/brasil4j/calendario/AjusteDiaUtilTest.java`. Comparar todos os 365 dias com os vetores independentes, exigindo os 9 `FERIADO` e os 4 `DIA_NAO_UTIL_FINANCEIRO` definidos na pesquisa e ausência de eventos extras. Conferir `getFonte()` da edição financeira e o rótulo de 03/04 conforme o contrato. Conferir 03/04 nos três perfis, 05/06 federal e financeiro, 18/02 e 31/12 no recorte financeiro, 07/09 em ambas as direções, base útil ou fora da janela, feriado fixo no fim de semana, base parcial e parcial alcançado nas duas direções com as três políticas, e a equivalência de omitir a política e usar `INDEFINIDA`. Em parcial de sábado e domingo, provar que a busca continua até a próxima data elegível sem devolver estado de escolha. Testar ausência de data nos dois estados, borda inferior e superior, janela unitária, bases úteis e inelegíveis em `LocalDate.MIN/MAX`, e igualdade/hash de resultado. Em cada sobrecarga de `ajustar`, testar `data` e `direcao` nulas isoladamente. Na sobrecarga de três argumentos, testar também `politica` nula isoladamente. Repetir com data-base fora da cobertura para `direcao` nula em ambas as sobrecargas e para `politica` nula na de três argumentos. Em cada caso exigir `NullPointerException` exata e mensagem literal `Argumento obrigatório do calendário.`. Os casos com data fora da cobertura devem lançar a exceção antes da verificação de cobertura e jamais retornar `FORA_DE_COBERTURA`. O consumo de janeiro de 2027 preserva edição/origem/rótulo e sinaliza 01/02 sem cobertura (FR-004–006, SC-003/004).
- [ ] T012 [US3] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/calendario/CalendarioBrasileiro.java`, `EdicaoCalendario.java`, `AjusteDiaUtil.java`, tabela interna e enums do ajuste. Acrescentar a edição financeira e implementar [AjusteDiaUtil.estado](data-model.md#ajuste-estado), [AjusteDiaUtil.data](data-model.md#ajuste-data) e a busca limitada à edição.
- [ ] T013 [US3] RED de `ajustarDiaUtil` em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/calendario/CalendariosTest.kt` e GREEN em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/calendario/Calendarios.kt`. Conferir estado e data no retorno, omissão de política e política explícita. Completar os dois JarITs de T007 com as asserções funcionais do roteiro: financeiro, duas direções, política parcial, omissão equivalente a `INDEFINIDA` no Kotlin e edição do consumidor com classificação fora da janela retornando nulo no Kotlin (FR-007, SC-003/004).

**Checkpoint** Fechar T011–T013 com RED/GREEN e Failsafe sobre a matriz cumulativa.

## Phase 6: Polish & Cross-Cutting Concerns

- [ ] T014 Adicionar `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/CalendarioExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/CalendarioExemplosTest.kt`. Asserir as saídas do [roteiro](quickstart.md), incluindo 07/09/2026, parcial com e sem política e fonte sintética fora da janela (FR-007).
- [ ] T015 Cobrir AR-10 em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`. Restringir calendário a JDK, pacote próprio e `tempo.VigenciaData` e vedar dependências dos demais pacotes de produção do core para calendário, inclusive `tempo`. Na saída, testar dependência permitida somente à classe exata `io.github.brasil4j.tempo.VigenciaData` além de JDK e pacote próprio. Documentar a fronteira em `docs/arquitetura.md`. Registrar autoridades, alcance/edição e vetores em `docs/fontes.md` com IDs do catálogo vigente e escrever a entrada do `CHANGELOG.md` (II.3, VI.7, V.2).
- [ ] T016 Executar `clean verify` e bytecode em JDK 8 e 21, registrar JVM efetiva, Surefire, Failsafe, `codeSource` dos JARs Java/Kotlin, exemplos, regressões da 022 integrada, JaCoCo ≥90/85, ArchUnit, DocLint e Dokka. No JDK 21, registrar PIT no piso de 90% conforme [roteiro](quickstart.md) e POM (III.3, IV.1–IV.6).
- [ ] T017 Empacotar `v0.3.0` final isoladamente. Comparar core e Kotlin com japicmp no 21. Em 8 e 21, compilar e executar sondas Java/Kotlin da API publicada, executar os binários com JARs candidatos e recompilar as fontes contra os candidatos. Conferir os resultados da sonda `Real` da v0.3.0 descrita no [roteiro](quickstart.md) (I.2, IV.4).
- [ ] T018 Completar `specs/020-calendario-brasileiro/analysis.md` com gates reais, RED/GREEN, versões, hashes, regressão e revisão independente do diff antes do PR de implementação (VI.9, VII.1).

## Dependencies & Execution Order

`017 → 022 funcional em develop → T001 → T002–T004 → US1 → US2 → US3 → T014–T018`. A janela civil fechada vem de `VigenciaData`. A construção da 020 começa após esse checkpoint e os gates documentais.

## Parallel Example

A preparação de vetores das três fontes pode avançar em paralelo após o contrato revisado. As suítes por JDK exigem diretórios de build independentes ou execução sequencial.

## Implementation Strategy

Entregar a primeira edição fixa, acrescentar versões federais e finalizar edição financeira, fonte do consumidor e ajuste. Cada história encerra seus testes de consumo empacotado antes da seguinte.
