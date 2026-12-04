# Tasks: Datas e competências

**Input** [Spec](spec.md), [plano](plan.md), [contratos](contracts/api.md), [modelo](data-model.md), [pesquisa](research.md) e [roteiro](quickstart.md).

## Phase 1: Setup

- [ ] T001 Conferir a branch feature/017-datas-competencias, o plano aprovado e o diff local. Registrar baselines JDK 8/21 e confirmar que v0.3.0 resolve para `ce84367ebafb22d0b75b4d76978d3bb16efb791a` e é ancestral da candidata. Interromper o RED e o gate em caso de divergência. Registrar a base final, e separar rascunhos anteriores da prova de TDD em `specs/017-datas-competencias/analysis.md`. Antes das tarefas de comportamento, preservar protótipos e confirmar a base sobre develop vigente (VII.1). Para cada comportamento ou API nova, obter RED no último GREEN pertinente em checkout isolado dos protótipos, registrar falha esperada e observada e só então aplicar o GREEN. Caracterização serve às regressões da API publicada.

## Phase 2: Foundational

- [ ] T002 Confirmar a constituição 0.7.0 e AR-10 na base efetiva da candidata antes de qualquer RED, conforme a [decisão de arquitetura](decisao-arquitetura.md). Preparar sessão de verificação a partir da base da feature e caracterizar contratos já publicados em `specs/017-datas-competencias/analysis.md`, conforme III.1–III.3. Onde um rascunho já passa no primeiro teste, observar RED em base isolada sem esse rascunho. Preservar o material local.

## Phase 3: User Story 1 — Datas civis (P1)

**Independent Test** Os dois formatos representam o mesmo dia bissexto válido e rejeitam 29/02/2025.

- [ ] T003 [US1] Escrever os testes de Largura exata AAAA-MM-DD e DDMMAAAA, ASCII, nulo, vazio, separadores, bissexto (2024, 2025, 1900 e 2000), 31/04, zeros na emissão de 0001, ano 9999, ano zero, negativo e 10000. Conferir NPE/IAE com mensagens fixas e sem eco em format em `brasil4j-core/src/test/java/io/github/brasil4j/tempo/DataBrasileiraTest.java`. Executá-los e registrar o RED específico em `specs/017-datas-competencias/analysis.md`.
- [ ] T004 [US1] Após o RED, atuar em `brasil4j-core/src/main/java/io/github/brasil4j/tempo/DataBrasileira.java`. Implementar perfis estritos de largura fixa sobre java.time, com locale e estilo decimal do contrato. Implementar [DataBrasileira.data](data-model.md#data-civil) com ChronoField.YEAR, largura de quatro posições, consumo integral e validação de faixa. Rodar GREEN e anotar refatoração em `specs/017-datas-competencias/analysis.md`.
- [ ] T005 [US1] Preparar o checkpoint Java de consumo da história em `brasil4j-core/src/test/java/io/github/brasil4j/tempo/DatasCompetenciasJarIT.java`. Consumir datas ISO de admissão e compacta institucional. Conferir paridade de nulo, formato rejeitado, bissexto e falha de emissão. FR-001/004/005, SC-001/002. Verificar codeSource do core em JAR e rodar a história pelo Failsafe quando empacotada.
- [ ] T006 [US1] Escrever primeiro a verificação Kotlin em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/tempo/DatasCompetenciasJarIT.kt` e observar RED para o contrato ainda ausente. Em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/tempo/DatasCompetencias.kt`, adicionar ou completar a delegação necessária conforme o contrato. No GREEN, verificar codeSource do core e de DatasCompetenciasKt nos JARs efetivamente carregados. Registrar o ciclo em `specs/017-datas-competencias/analysis.md`. Testar em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/tempo/DatasCompetenciasTest.kt` o receptor nulo, a falha do formato escolhido e o round-trip bissexto. No JarIT, repetir ausências e rejeição de ano zero.
- [ ] T007 [US1] Adicionar o exemplo desta história em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/DatasCompetenciasExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/DatasCompetenciasExemplosTest.kt` e conferir suas asserções Surefire.

## Phase 4: User Story 2 — Competências e ano (P2)

**Independent Test** Ordenar dezembro de 2024 antes de janeiro de 2025 e conferir a saída anual.

- [ ] T008 [US2] Escrever os testes de AAAA-MM, AAAAMM textual e inteiro: round-trip, 000101 textual, 2025-1, mês 00/13, 100001/999912, rejeições 99912/1000000/202513, negativos, sinais e Unicode. Em paraInteiro, cobrir null, 0001-01, 0999-12, 10000-01 e mensagens fixas sem valores. Testar o mesmo em format para nulo e ano fora da faixa em `brasil4j-core/src/test/java/io/github/brasil4j/tempo/CompetenciaTest.java`. Executá-los e registrar o RED específico em `specs/017-datas-competencias/analysis.md`.
- [ ] T009 [US2] Após o RED, atuar em `brasil4j-core/src/main/java/io/github/brasil4j/tempo/Competencia.java`. Implementar perfis e conversão inteira delegada ao parser compacto, com ano 1000–9999 e política de nulos do contrato. Implementar os limites de [Competencia.mes](data-model.md#competencia) e [Competencia.mesInteiro](data-model.md#competencia-inteira). Rodar GREEN e anotar refatoração em `specs/017-datas-competencias/analysis.md`.
- [ ] T010 [US2] Escrever os testes de AAAA com quatro dígitos ASCII, 0001, 9999, 2025, zero e formas inválidas; limites de saída, nulo em format e mensagens fixas sem valores em `brasil4j-core/src/test/java/io/github/brasil4j/tempo/AnoReferenciaTest.java`. Executá-los e registrar o RED específico em `specs/017-datas-competencias/analysis.md`.
- [ ] T011 [US2] Após o RED, atuar em `brasil4j-core/src/main/java/io/github/brasil4j/tempo/AnoReferencia.java`. Implementar leitura e formatação estritas com Year. Implementar [AnoReferencia.ano](data-model.md#ano-de-referencia). Rodar GREEN e anotar refatoração em `specs/017-datas-competencias/analysis.md`.
- [ ] T012 [US2] Preparar o checkpoint Java de consumo da história em `brasil4j-core/src/test/java/io/github/brasil4j/tempo/DatasCompetenciasJarIT.java`. Conferir ordem Dez/Jan, forma anual com nulo/inválido, int válido/inválido e limites de paraInteiro ao usar o JAR. FR-002–005, SC-002/003. Verificar codeSource do core em JAR e rodar a história pelo Failsafe quando empacotada.
- [ ] T013 [US2] Escrever primeiro a verificação Kotlin em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/tempo/DatasCompetenciasJarIT.kt` e observar RED para o contrato ainda ausente. Em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/tempo/DatasCompetencias.kt`, adicionar ou completar a delegação necessária conforme o contrato. No GREEN, verificar codeSource do core e de DatasCompetenciasKt nos JARs efetivamente carregados. Registrar o ciclo em `specs/017-datas-competencias/analysis.md`. Testar em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/tempo/DatasCompetenciasTest.kt` o ano e mês nos casos válidos, inválidos e nulos. No JarIT Kotlin, incluir AnoReferencia, competência inteira e chamada explícita a Competencia.paraInteiro com as mesmas mensagens fixas.
- [ ] T014 [US2] Adicionar o exemplo desta história em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/DatasCompetenciasExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/DatasCompetenciasExemplosTest.kt` e conferir suas asserções Surefire.

## Phase 5: User Story 3 — Projeção do MIT (P3)

**Independent Test** Abril de 2025 produz mês 4 e ano 2025.

- [ ] T015 [US3] Escrever os testes de Projeção do par, igualdade por par, diferença quando muda mês ou ano, hash igual para pares iguais e toString sem os campos, faixas 1000–9999 e mensagens fixas para nulo e ano fora da faixa em `brasil4j-core/src/test/java/io/github/brasil4j/tempo/PeriodoMitTest.java`. Executá-los e registrar o RED específico em `specs/017-datas-competencias/analysis.md`.
- [ ] T016 [US3] Após o RED, atuar em `brasil4j-core/src/main/java/io/github/brasil4j/tempo/PeriodoMit.java`. Implementar a projeção numérica imutável de YearMonth, com getters do contrato. Implementar [PeriodoMit.mesApuracao](data-model.md#mes-apuracao) e [PeriodoMit.anoApuracao](data-model.md#ano-apuracao). Rodar GREEN e anotar refatoração em `specs/017-datas-competencias/analysis.md`.
- [ ] T017 [US3] Preparar o checkpoint Java de consumo da história em `brasil4j-core/src/test/java/io/github/brasil4j/tempo/DatasCompetenciasJarIT.java`. Conferir projeção pelo JAR core em Java, com nulo e ano fora da faixa. O consumo das extensões Kotlin está na T018. FR-003/005, SC-004. Verificar codeSource do core em JAR e rodar a história pelo Failsafe quando empacotada.
- [ ] T018 [US3] Escrever primeiro a verificação Kotlin em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/tempo/DatasCompetenciasJarIT.kt` e observar RED para o contrato ainda ausente. Em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/tempo/DatasCompetencias.kt`, adicionar ou completar a delegação necessária conforme o contrato. No GREEN, verificar codeSource do core e de DatasCompetenciasKt nos JARs efetivamente carregados. Registrar o ciclo em `specs/017-datas-competencias/analysis.md`. Testar em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/tempo/DatasCompetenciasTest.kt` a projeção MIT e a faixa. No JarIT Kotlin, confirmar diagnóstico seguro fora da faixa e o mesmo par numérico do núcleo.
- [ ] T019 [US3] Adicionar o exemplo desta história em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/DatasCompetenciasExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/DatasCompetenciasExemplosTest.kt` e conferir suas asserções Surefire.

## Phase 6: Polish & Cross-Cutting Concerns

- [ ] T020 Conferir arquitetura em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`, `.context/patterns/architecture.md` e `docs/arquitetura.md`. Adicionar ao `ArchitectureTest` a verificação do bloco compartilhado `tempo` segundo AR-10. Provar saída só ao JDK e ao próprio pacote, ausência de dependência de qualquer outro pacote do core em `tempo` no recorte 017, incluindo `verificacao` e `mascara`, ausência de ciclo e preservação das regras AR-4 a AR-9. A 022 planeja o reuso de parseInteiro e paraInteiro no seu próprio plano.
- [ ] T021 Registrar regras e vetores em `docs/fontes.md` e a entrega no `CHANGELOG.md`. Registrar AAAAMM como convenção observada. Documentar PeriodoMit como projeção dos dois campos numéricos da edição verificada, preservando a evidência do MIT e o alcance V.5.
- [ ] T022 Rodar `mvnw.cmd -B -ntp clean verify` e `scripts/check-bytecode.py` em JDK 8. Guardar relatórios Failsafe Java/Kotlin, Surefire dos exemplos, JaCoCo ≥90/85, ArchUnit, DocLint e bytecode 52 em `specs/017-datas-competencias/analysis.md` antes de outro clean.
- [ ] T023 Repetir o checkpoint completo em JDK 21 e conferir Dokka em `specs/017-datas-competencias/analysis.md`. Rodar PIT Java no JDK 21 com o piso de 90% da base de integração conforme `brasil4j-core/pom.xml`.
- [ ] T024 Em JDK 21, rodar japicmp via `scripts/check-api-compatibility.py` para core e Kotlin, contra a tag v0.3.0 final. Em ambos os JDKs compilar sondas Java/Kotlin na baseline v0.3.0, trocar pelos candidatos para execução e recompilar contra os candidatos. Registrar comandos, identidades e resultados em `specs/017-datas-competencias/analysis.md`. Empacotar os artefatos da tag em diretório isolado antes da comparação.
- [ ] T025 Consolidar RED/GREEN, rastreabilidade e resultados em `specs/017-datas-competencias/analysis.md`. Revisar a implementação antes da integração e usar os checks de `.github/workflows/verify.yml` no futuro PR para develop.

## Dependencies & Execution Order

Setup → fundação → US1 → US2 → US3 → gates de release. As histórias preservam critérios independentes. A ordem evita dois escritores nos testes de consumo compartilhados. Cada implementação depende do RED correspondente. A implementação começa depois da aprovação da emenda 0.7.0 e da análise dos artefatos na base candidata.

## Parallel Example

Em cada história, após estabilizar o contrato Java, a leitura de proveniência/fixture pode ocorrer em paralelo com a revisão dos vetores de `brasil4j-core/src/test/java/io/github/brasil4j/tempo/DatasCompetenciasJarIT.java`; edições em um mesmo arquivo ficam sequenciais. Verificações JDK 8/21 só podem rodar em paralelo com diretórios de build isolados.

## Implementation Strategy

Entregar a US1 como primeiro incremento testável. Acrescentar as demais histórias com RED → GREEN → refatoração e fechar a matriz completa após o último checkpoint. O aceite da v0.3.0 exige evidência própria.

## Gate da release v0.4.0

Fixar a compatibilidade em v0.3.0 (ce84367ebafb22d0b75b4d76978d3bb16efb791a), alcançável em develop. Empacotar a tag em diretório isolado e interromper se o SHA ou a ancestralidade divergirem. Usar japicmp no JDK 21 nos dois artefatos, e nos JDKs 8 e 21 recompilar consumidores Java e Kotlin, executar os binários antigos com ambos os pares de JARs e comparar o comportamento.
