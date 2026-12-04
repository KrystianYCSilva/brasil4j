# Tasks — CNAE e CBO

**Entradas** [spec](spec.md), [plano](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md) e [roteiro](quickstart.md).

## Formato e caminhos

Cada invariante percorre RED, GREEN e refatoração com evidência registrada. Os caminhos das tarefas partem da raiz da worktree da 019.

## Phase 1: Setup (Shared Infrastructure)

- [ ] T001 Conferir `feature/019-cnae-cbo`, o plano revisado e a base vigente de `develop`. Registrar o commit, o conjunto de protótipos arquivado e a tag ancestral `v0.3.0` final em `ce84367ebafb22d0b75b4d76978d3bb16efb791a` em `specs/019-cnae-cbo/analysis.md` (IV.4, VII.1).
- [ ] T002 Conferir a JVM real, a configuração Failsafe e os pisos efetivos de JaCoCo e PIT em `pom.xml`, `brasil4j-core/pom.xml` e `brasil4j-kotlin/pom.xml`. Usar diretórios separados ou guardar os relatórios de cada JDK antes de outro clean.

## Phase 2: Foundational (Blocking Prerequisites)

- [ ] T003 Fixar o CSV de vetores em `brasil4j-core/src/test/resources/019-cnae-cbo/vetores.csv`, consumido nos testes Java T005 e T008. Incluir máscara CNAE com hífen U+2011, barra U+FF0F, dígito Unicode e separadores trocados (`0111/3-01`). Preparar `esocial-s1005-cnaePrep.xml`, `cnae-subclasse-2_3.tsv` e `esus-aps-profissional-cbo.txt` em `brasil4j-exemplos/src/test/resources/019-cnae-cbo/`, consumidos em T014. Rastrear vetores e escopos pela [pesquisa](research.md) (V.2).
- [ ] T004 Preparar RED isolado em `specs/019-cnae-cbo/analysis.md` antes de T005 e de cada comportamento Java/Kotlin das US1–US3. Partir do último GREEN, sem os protótipos arquivados nem a implementação sob teste. Aplicar só o teste novo, registrar commit, comando, motivo esperado e falha. Distinguir o RED de compilação por API ausente do RED comportamental de uma asserção sobre API que compila. Fechar o RED correspondente antes de cada GREEN. Em Java, executar os testes de comportamento sobre a superfície mínima que compila antes de dar corpo à invariante. Na delegação Kotlin pura, registrar a API ausente no RED e a paridade comportamental no GREEN. Caracterizar a API publicada pelas sondas do [roteiro](quickstart.md) (III.1–III.3).

## Phase 3: User Story 1 — Conferir a subclasse CNAE (P1)

**Teste independente** Obter `0111301` das duas apresentações, exibir `0111-3/01` explicitamente e recusar máscara parcial.

- [ ] T005 [US1] RED em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/classificacao/CodigoCnaeTest.java`. Reusar `DocumentParserContractTest` e consumir T003. Cobrir igualdade/hash para valores iguais, desigualdade de código, `null` e outro tipo com o mesmo canônico. Conferir zeros, `0000-0/00`, round-trip e ambos os presets em `MaskedDocument`: `canonical()` → `0111301`, `masked()` → `0111-3/01`. Rejeitar máscara parcial, pontuação deslocada, separadores Unicode, letras, larguras 6/8, dígito Unicode na largura exata, espaço interno, espaço e quebra de linha nas bordas. Conferir `MISSING` para nulo/vazio e `INVALID_FORMAT` para um, três e sete espaços. Usar `assertThrowsExactly` e mensagem fixa em `parseOrThrow` e `withRule(null)` (NPE). Exercitar contagens 0/1 em entradas rejeitada/aceita, `POLICY` e omissão das formas de entrada em diagnóstico, rejeição e `toString()` (FR-001/002/005/006, SC-001/004).
- [ ] T006 [US1] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/classificacao/CodigoCnae.java`. Implementar [CodigoCnae.valorCanonico](data-model.md#codigocnae-valorcanonico) e a máscara explícita com `DocumentMask`, `AbstractDocument` e `MaskedDocument`. Usar o parser compartilhado e preservar o contrato já publicado.
- [ ] T007 [US1] RED das extensões em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/classificacao/ClassificacoesTest.kt` pela API ausente. Testar receptor `null`, vazio, branco, dígito Unicode, rejeições, as duas formas, canônico e `applyMask()` pela mesma fachada. GREEN em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/classificacao/Classificacoes.kt` delegando `toCodigoCnaeResult`. Conferir canônico, máscara explícita, ausência e formato inválido em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/classificacao/ClassificacoesJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/classificacao/ClassificacoesJarIT.kt`, com `codeSource` dos tipos apontando para `brasil4j-core-*.jar` e, no teste Kotlin, também `ClassificacoesKt` em `brasil4j-kotlin-*.jar`. Executar os dois casos em JDK 8 e 21.

**Checkpoint** T005–T007 verdes com RED/GREEN e consumo da história registrados antes da US2.

## Phase 4: User Story 2 — Conferir CBO no e-SUS APS (P2)

**Teste independente** Preservar `225142` do profissional e recusar `2251-42` no perfil de seis dígitos.

- [ ] T008 [US2] RED em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/classificacao/CodigoCboTest.java`. Reusar o contrato de parser e os vetores de T003. Conferir `225142`, `012345`, `000000`, `MISSING` para nulo/vazio e `INVALID_FORMAT` para branco, larguras 5/7, letra, Unicode de seis posições, hífen e `2231F8`. Incluir espaços e quebras de linha nas bordas, igualdade/hash para o mesmo canônico e desigualdade de código, `null` e outro tipo com o mesmo canônico. Testar `Document` com `DocumentFormatter.canonical()` e usar `assertThrowsExactly` e mensagens exatas para `parseOrThrow` e `withRule(null)` (NPE). Conferir 0/1 invocações em entrada rejeitada/aceita, aceite e rejeição `POLICY`. Conferir sigilo nos diagnósticos, rejeições e `toString()` (FR-003/005/006, SC-002/004).
- [ ] T009 [US2] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/classificacao/CodigoCbo.java`. Implementar [CodigoCbo.valorCanonico](data-model.md#codigocbo-valorcanonico) com `AbstractDocument` e gramática de seis posições.
- [ ] T010 [US2] RED unitário de `toCodigoCboResult` em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/classificacao/ClassificacoesTest.kt`. Conferir `225142`, zeros, receptor `null`, vazio, branco, Unicode, hífen e as categorias de rejeição. GREEN em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/classificacao/Classificacoes.kt`. Ampliar os dois JarITs de T007 com CBO da APS, hífen recusado, zero inicial, nulo/vazio e regra externa após a estrutura.

**Checkpoint** T008–T010 verdes com RED/GREEN e consumo registrado antes da US3.

## Phase 5: User Story 3 — Associar metadados à subclasse (P3)

**Teste independente** Conservar código e os oito arranjos possíveis de descrição, seção e edição, com igualdade descritiva.

- [ ] T011 [US3] RED em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/classificacao/CnaeTest.java`. Exercitar as oito combinações, `assertThrowsExactly` de NPE com mensagem fixa para código nulo, igualdade e hash entre ausências por nulo/vazio/U+0020 em cada campo e reconhecimento de TAB, LF e NBSP como valores presentes. Preservar texto e caixa em `" A "` e distinguir `"2.3"` de `"2.3 "`. Variar cada componente isoladamente para desigualdade e conferir `equals` para `null` e outro tipo. Asserir omissão dos três metadados, do canônico e da máscara no `toString()` (FR-004, SC-003).
- [ ] T012 [US3] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/classificacao/Cnae.java`. Implementar [Cnae.codigo](data-model.md#cnae-codigo), [Cnae.descricao](data-model.md#cnae-descricao), [Cnae.secao](data-model.md#cnae-secao) e [Cnae.edicao](data-model.md#cnae-edicao) conforme T011.
- [ ] T013 [US3] RED unitário de `comMetadados` em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/classificacao/ClassificacoesTest.kt`. Conferir valores presentes e ausência por nulo, vazio e espaços nos três campos. GREEN em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/classificacao/Classificacoes.kt`. Ampliar os JarITs de T007 com composição de `Cnae`, valores presentes, ausências e a identidade do código.

**Checkpoint** T011–T013 verdes com RED/GREEN e consumo registrado.

## Phase 6: Polish & Cross-Cutting Concerns

- [ ] T014 Em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/ClassificacoesExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/ClassificacoesExemplosTest.kt`, ler os fragmentos de T003, extrair os campos e conferir as saídas do [roteiro](quickstart.md). Asserir máscara CNAE, associação de metadados da fonte, preservação do CBO da APS e rejeição do CBO pontuado. Registrar a composição R3 como responsabilidade da validação de consumo da release após 017, 018, 019 e 021, conforme [dependências dos fluxos de aceitação](../../docs/planejamento/v0.4.0/mapa-integracao.md#dependências-dos-fluxos-de-aceitação).
- [ ] T015 Atualizar `.context/patterns/architecture.md`, `docs/arquitetura.md` e a referência da lente de arquitetura em `.context/standards/review-checklist.md`. Em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`, limitar `identidade.classificacao` ao JDK, ao próprio pacote, à raiz exata de `identidade` e a `mascara`. Impedir que qualquer pacote de produção do core fora de `identidade.classificacao` dependa dele. Conferir também AR-7 e aplicar a regra a classes de produção. Registrar fontes e escopos em `docs/fontes.md` com IDs do catálogo vigente e atualizar `CHANGELOG.md` (II.3, V.2, VI.7).
- [ ] T016 Executar `clean verify` e bytecode 52 em Java 8 e 21 conforme [roteiro](quickstart.md). Registrar JVM real, Surefire, Failsafe com origem das classes, exemplos, ArchUnit, JaCoCo ≥90/85, DocLint nos dois JDKs e Dokka no 21. Rodar PIT no 21 com piso de 90% conforme `brasil4j-core/pom.xml` (III.3, IV.1–IV.6).
- [ ] T017 Empacotar a `v0.3.0` final em checkout isolado. Comparar core e Kotlin usando japicmp 0.26.1 pelo `scripts/check-api-compatibility.py` no JDK 21. Em Java 8 e 21, compilar e rodar as sondas Java/Kotlin do [roteiro](quickstart.md) com os JARs da tag, executar os binários com os JARs candidatos e recompilar contra os candidatos. Comparar resultados e guardar os comandos, JVMs e hashes (I.2, IV.4).
- [ ] T018 Completar `specs/019-cnae-cbo/analysis.md` com evidências de RED/GREEN, Java/Kotlin pelos JARs, testes e compatibilidade, e colher revisão independente do diff antes do PR de implementação (VI.9, VII.1).

## Dependencies & Execution Order

T001–T004 → US1 → US2 → US3 → T014–T018. US3 compõe o tipo da US1. As histórias compartilham suítes de consumo e são fechadas em checkpoints cumulativos. O recorte da 019 independe das APIs da 016, 017 e 022.

## Parallel Example: User Story 1

Com o contrato fixado, a conferência dos vetores e a preparação dos recortes de consumo podem avançar em paralelo. As execuções em JDK 8 e 21 usam diretórios de build isolados ou rodam sequencialmente.

## Implementation Strategy

Entregar o código CNAE como primeiro incremento verificável, acrescentar o perfil CBO e completar com a composição dos metadados. Validar as evidências por história e fechar a matriz completa e a comparação com a v0.3.0 antes do PR de implementação.
