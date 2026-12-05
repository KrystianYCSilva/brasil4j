# Tasks — Chave de NF-e e NFC-e

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md), [quickstart](quickstart.md).

**Status** Roteiro de implementação futura. O checkpoint de design exige o parecer independente.

## Phase 1 — Setup

- [ ] T001 Conferir `feature/021-chave-nfe` sobre o `develop` vigente. Registrar os SHAs do candidato e da tag final `v0.3.0` em `specs/021-chave-nfe/analysis.md`. Abrir checkout de execução apenas com arquivos versionados. Conferir a lista e os hashes dos protótipos locais em `fiscal/nfe` antes e depois do trabalho (III.1, VII.1).
- [ ] T002 Confirmar o Design Quality Gate em `specs/021-chave-nfe/plan.md`. Caracterizar a API de CNPJ publicada e registrar a linha de base de `clean verify` em JDK 8 e 21. Conferir Failsafe e padrões de exemplos em `pom.xml`, `brasil4j-core/pom.xml`, `brasil4j-kotlin/pom.xml` e `brasil4j-exemplos/pom.xml` (VI, TQ-2).

## Phase 2 — Foundational

- [ ] T003 Congelar em `brasil4j-core/src/test/resources/021-chave-nfe/vetores.csv` os vetores, somas, restos e resultados da pesquisa, com identificação da edição. Preparar sondas Java/Kotlin da v0.3.0 final para T017. Usar os dados esperados do CSV nas asserções, independentes do algoritmo de produção (V.2, TQ-2).
- [ ] T004 Preparar em `specs/021-chave-nfe/analysis.md` o registro de RED → GREEN → REFACTOR por invariante. Para cada API ou comportamento novo, partir do último GREEN pertinente no checkout de T001. Conferir a falha esperada pelo teste isolado, separando ausência inicial da API dos REDs comportamentais subsequentes. Registrar comando, JDK, falha observada e o GREEN antes da história seguinte. Testes de equivalência da API publicada são caracterização (III.1, TQ-1–TQ-2).

## Phase 3 — US1 · Conferir chave numérica (P1)

**Teste independente** Interpretar chave numérica de modelo 55, obter os campos exatos e rejeitar as variantes de DV por etapa.

- [ ] T005 [US1] RED em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/nfe/ChaveNfeUs1Test.java`. Cobrir os dois modelos, todos os campos e zeros, AAMM e UF literais fora de catálogo, nulo, vazio, perfil nulo, largura 43/45, separadores, prefixo XML, espaços, Unicode de largura exata, modelo 57 e precedência sobre DVs. Cobrir restos 0, 1 e ≥2, DV global divergente, CNPJ divergente com DV global correto, falha dupla e emitente com 14 zeros e DV global correto. Conferir sigilo nativo e `withRule` com contador, zero chamadas na rejeição nativa e uma após aceite, preservando a rejeição da regra. Exercitar `DocumentParserContractTest` para NUMERICO (FR-001–FR-005, SC-001/002).
- [ ] T006 [US1] GREEN/REFACTOR mínimo em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/nfe` com `ChaveNfe`, `PerfilChaveNfe` e `package-info.java`. Implementar [canônico](data-model.md#chave-canonico), [UF](data-model.md#chave-uf), [AAMM](data-model.md#chave-anomes), [emitente](data-model.md#chave-emitente), [modelo](data-model.md#chave-modelo), [série](data-model.md#chave-serie), [número](data-model.md#chave-numero), [tipo](data-model.md#chave-tipoemissao), [código](data-model.md#chave-codigonumerico) e [DV](data-model.md#chave-dv). Reutilizar o resultado de um parser CNPJ estrito e configurar o módulo 11 global. Confirmar RED de arquitetura antes de fixar as duas direções da regra em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java` e registrar a allowlist no documento de arquitetura (AR-4–AR-8).
- [ ] T007 [US1] Escrever primeiro o teste Kotlin em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChavesNfeTest.kt`, inclusive receptor nulo, DVs e getter do emitente. Criar `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChavesNfe.kt`. Acrescentar `brasil4j-core/src/test/java/io/github/brasil4j/identidade/nfe/ChaveNfeJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChaveNfeKotlinJarIT.kt` com vetores numéricos e prova da origem das classes conforme o [quickstart](quickstart.md) (III.2–III.3).

**Checkpoint interno** T005–T007 concluídas, com consumo Java e Kotlin pelos JARs em JDK 8 e 21.

## Phase 4 — US2 · Conferir chave com CNPJ alfanumérico (P2)

**Teste independente** Interpretar modelo 65 com letras na base do CNPJ e obter rejeição de formato para a mesma entrada no perfil numérico.

- [ ] T008 [US2] RED em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/nfe/ChaveNfeUs2Test.java`. Cobrir modelos 55 e 65, letras nos limites 7 e 18, minúscula, rejeição posicional de letras nos campos numéricos incluindo 19, 20 e 44, DV de cada nível, erro duplo, CNPJ numérico válido no perfil alfanumérico, igualdade e hash pelo canônico e contrato de `DocumentParser` nesse perfil (FR-001–FR-005, SC-001/002).
- [ ] T009 [US2] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/nfe`. Completar perfil ALFANUMERICO com o mesmo núcleo de validação e conversão ASCII menos 48. Executar novamente US1 e confirmar o isolamento arquitetural.
- [ ] T010 [US2] Estender `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChavesNfeTest.kt`, `brasil4j-core/src/test/java/io/github/brasil4j/identidade/nfe/ChaveNfeJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChaveNfeKotlinJarIT.kt` aos dois alfabetos. Provar que os JARs devolvem o CNPJ e o DV global esperados, o formato inválido para perfil incorreto e os códigos DV_EMITENTE/DV_CHAVE. Aplicar T004 a qualquer adaptação de comportamento.

**Checkpoint interno** T008–T010 concluídas, com as duas histórias verificadas pelos JARs em JDK 8 e 21.

## Phase 5 — US3 · Conferir fragmento C100 da EFD (P3)

**Teste independente** Extrair o campo 09 dos fragmentos numéricos EFD 3.2.2 e conferir a chave.

- [ ] T011 [US3] RED em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/ChaveNfeExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/ChaveNfeKotlinExemplosTest.kt`. Exigir extração do campo 09 e resultados distintos para chave válida, modelo rejeitado e DV divergente (FR-006, SC-003).
- [ ] T012 [US3] GREEN/REFACTOR nos próprios exemplos Java e Kotlin de T011. Demonstrar o uso da API do perfil numérico, com a leitura de C100 restrita ao módulo de exemplos.
- [ ] T013 [US3] Confirmar em T011 a origem de `ChaveNfe`, `Cnpj` e `ChavesNfeKt` pelos JARs do reactor. Executar ambos os exemplos em JDK 8 e 21 e demonstrar o resultado com os três fragmentos.

**Checkpoint interno** T011–T013 concluídas nos dois JDKs.

## Phase 6 — Polish e validação transversal

- [ ] T014 Usar um recurso sintético compartilhado entre os exemplos em `brasil4j-exemplos/src/test/resources/021-chave-nfe/c100.txt`. Registrar no `brasil4j-exemplos/README.md` os exemplos executáveis e suas fronteiras de uso.
- [ ] T015 Conferir os testes de arquitetura em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`. Documentar os pacotes em `.context/patterns/architecture.md`, Javadocs/KDocs e proveniência em `docs/fontes.md`, com novo identificador F- sobre o develop vigente. Registrar a entrada da release no `CHANGELOG.md`.
- [ ] T016 Rodar a matriz de `specs/021-chave-nfe/quickstart.md` em JDK 8 e 21. Preservar os relatórios de Surefire, Failsafe, exemplos, ArchUnit, DocLint e JaCoCo ≥90% linhas/≥85% ramos por módulo. Conferir bytecode 52 nos dois JARs, Dokka e PIT no JDK 21 (piso de 90%). Registrar SHA, JVMs, comandos e resultados em `specs/021-chave-nfe/analysis.md`.
- [ ] T017 Aplicar as sondas de `specs/021-chave-nfe/quickstart.md`. Confirmar `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a` e ancestralidade. Rodar japicmp no JDK 21 sobre os dois artefatos. Provar compatibilidade binária, de fonte e de comportamento para Java e Kotlin com JDK 8 e 21, incluindo a API preexistente `FORMAT_ONLY` do CNPJ.
- [ ] T018 Registrar em `specs/021-chave-nfe/analysis.md` a matriz requisito–teste, a execução dos gates e o parecer independente sobre o diff. Abrir o futuro PR de implementação com as evidências rastreáveis (VI.8–VI.9, VII.1–VII.4).

## Dependencies & Execution Order

Setup → Foundation → US1 → US2 → US3 → Polish. O núcleo depende do `Cnpj` publicado na v0.3.0. O fluxo fiscal completo da release cruza outras specs no módulo de exemplos.

## Parallel Example

Após o contrato da história estabilizar, Java e Kotlin podem preparar testes em seus próprios arquivos. O autor do GREEN da história espera os REDs aplicáveis antes de editar a implementação.

## Implementation Strategy

Entregar US1 como primeiro incremento, acumular os testes de US2 e depois demonstrar C100 em US3. O gate documental precede T001. O gate de execução fica associado ao commit candidato.
