# Tasks — Chave de NF-e e NFC-e

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md), [quickstart](quickstart.md).

**Status** Roteiro de implementação futura. O desenho foi aprovado na rodada 2 do Claude.

## Phase 1 — Setup

- [ ] T001 Conferir `feature/021-chave-nfe` sobre o `develop` vigente. Registrar os SHAs do candidato e da tag final `v0.3.0` em `specs/021-chave-nfe/analysis.md`. Abrir checkout de execução apenas com arquivos versionados. Conferir a lista e os hashes dos protótipos locais em `fiscal/nfe` antes e depois do trabalho. Confirmar que estão fora do índice e do checkout. Consultá-los apenas como registro do estado anterior, com implementação produzida pelos ciclos TDD (III.1, VII.1).
- [ ] T002 Confirmar o Design Quality Gate em `specs/021-chave-nfe/plan.md`. Caracterizar a API de CNPJ publicada e registrar a linha de base de `clean verify` em JDK 8 e 21. Conferir Failsafe e padrões de exemplos em `pom.xml`, `brasil4j-core/pom.xml`, `brasil4j-kotlin/pom.xml` e `brasil4j-exemplos/pom.xml` (VI, TQ-2).

## Phase 2 — Foundational

- [ ] T003 Congelar em `brasil4j-core/src/test/resources/021-chave-nfe/vetores.csv` os vetores, somas, restos e resultados da pesquisa, com identificação da edição, incluindo os dois vetores sintéticos de origem CPF e os resultados dos três fragmentos C100. Preparar sondas Java/Kotlin da v0.3.0 final para T017. Usar os dados esperados do CSV nas asserções, independentes do algoritmo de produção (V.2, TQ-2).
- [ ] T004 Preparar em `specs/021-chave-nfe/analysis.md` o registro de RED → GREEN → REFACTOR por invariante. Para cada API ou comportamento novo, partir do último GREEN pertinente no checkout de T001. Conferir a falha esperada pelo teste isolado, separando ausência inicial da API dos REDs comportamentais subsequentes. Registrar comando, JDK, falha observada e o GREEN antes da história seguinte. Testes de equivalência da API publicada são caracterização (III.1, TQ-1–TQ-2).

## Phase 3 — US1 · Conferir chave numérica (P1)

**Teste independente** Interpretar chave numérica de modelo 55, obter os campos exatos e rejeitar as variantes de DV por etapa.

### Ciclos de T005/T006 (numérico)

Para cada linha, escrever a asserção em T005 contra o último GREEN e registrar o RED isolado em `analysis.md`. Passar imediatamente ao GREEN correspondente de T006 e repetir os casos anteriores antes da próxima linha. Terminar a história com as linhas comprovadas. Aplicar a mesma cadência aos ciclos T008/T009.

| Invariante | Asserção e falha esperada no RED |
| --- | --- |
| Existência da API | Contrato inicial compila e expõe somente o perfil NUMERICO nesse checkpoint. O RED inicial é ausência da API. |
| Ausência da entrada | Nulo e vazio retornam MISSING, sem avançar para gramática. |
| Perfil obrigatório | Fábrica Java com perfil nulo produz NPE e mensagem fixa. |
| Gramática e largura | 43/45, prefixo XML, máscara, espaços, minúsculas, letras fora da base, dígito árabe-índico, letra de largura cheia e par substituto em 44 unidades UTF-16 retornam INVALID_FORMAT. Variante com 44 pontos de código e 45 unidades UTF-16 também é rejeitada. |
| Modelo | 55 e 65 aceitos em vetores válidos. Modelo 57, mesmo com DV global coerente, retorna INVALID_FORMAT. |
| Campos e zeros | As nove parcelas e o canônico têm seus valores esperados, com zeros, UF e AAMM em texto mesmo fora do catálogo. O objeto de emitente é Cnpj. |
| Compatibilidade da gramática do emitente | Caracterizar os vetores numéricos aceitos e com DVs alterados usando o parser NUMERIC publicado. Segmentos conformes dão aceite ou INVALID_CHECK_DIGITS, sem rejeição de apresentação ou base. Incluir explicitamente o CNPJ de 14 zeros e caracterizar sua rejeição INVALID_CHECK_DIGITS publicada. |
| DV do emitente | Caso de DV global correto e CNPJ divergente resulta em DV_EMITENTE. Repetir com CNPJ de 14 zeros. |
| DV da chave | Restos 0, 1 e ≥2, pesos 2–9 com reinício e mudança de um algarismo no DV global. O último caso fornece DV_CHAVE. |
| Precedência | Forma ou modelo incorretos vencem os DVs. Entre os dois DVs incorretos, DV_EMITENTE decide. |
| Fronteira de origem | Dois vetores sintéticos de origem CPF, um com rejeição e outro com coincidência. A série 920 é preservada sem inferir o tipo de emitente. |
| Sigilo e apresentação | Resultados nativos, rejeições, exceções e apresentação da chave omitem chave, entrada e emitente. Objeto `Cnpj` obtido explicitamente conserva seu `toString()` canônico. |
| Regra do consumidor | O contador permanece zerado na rejeição nativa e é chamado uma vez após aceitação, com a rejeição da regra mantida. |
| Contrato compartilhado | `DocumentParserContractTest` valida as operações comuns e a composição das regras no perfil numérico. |

- [ ] T005 [US1] RED em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/nfe/ChaveNfeUs1Test.java`. Executar uma linha por vez, alternando com seu GREEN de T006. Usar as amostras de `DocumentParserContractTest` para NUMERICO (FR-001–FR-005, SC-001/002).
- [ ] T006 [US1] GREEN/REFACTOR mínimo em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/nfe` com `ChaveNfe`, `PerfilChaveNfe` e `package-info.java`. Implementar [canônico](data-model.md#chave-canonico), [UF](data-model.md#chave-uf), [AAMM](data-model.md#chave-anomes), [emitente](data-model.md#chave-emitente), [modelo](data-model.md#chave-modelo), [série](data-model.md#chave-serie), [número](data-model.md#chave-numero), [tipo](data-model.md#chave-tipoemissao), [código](data-model.md#chave-codigonumerico) e [DV](data-model.md#chave-dv). Reutilizar o resultado de um parser CNPJ estrito e configurar o módulo 11 global. No início de T006, documentar em `.context/patterns/architecture.md` a regra específica e a decisão de implementar diretamente `Document` quando o valor composto conserva o emitente tipado (DQ-13) e planejar as duas asserções em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`. Verificar as regras com o pacote presente, incluindo contraprova de dependência proibida por classe e no sentido inverso (AR-4–AR-8).
- [ ] T007 [US1] Escrever primeiro o teste Kotlin em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChavesNfeTest.kt`, inclusive receptor nulo, DVs e getter do emitente. Criar `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChavesNfe.kt`. Acrescentar `brasil4j-core/src/test/java/io/github/brasil4j/identidade/nfe/ChaveNfeJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChaveNfeKotlinJarIT.kt` com vetores numéricos e prova da origem das classes conforme o [quickstart](quickstart.md) (III.2–III.3).

**Checkpoint interno** T005–T007 concluídas, com consumo Java e Kotlin pelos JARs em JDK 8 e 21.

## Phase 4 — US2 · Conferir chave com CNPJ alfanumérico (P2)

**Teste independente** Interpretar modelo 65 com letras na base do CNPJ e obter rejeição de formato para a mesma entrada no perfil numérico.

### Ciclos de T008/T009 (alfanumérico)

| Invariante | Asserção e falha esperada no RED |
| --- | --- |
| Novo perfil | Introduzir ALFANUMERICO nesta história em ciclo próprio, com teste do perfil explícito. |
| Gramática da base | Modelos 55 e 65 com letras, limites 7 e 18, rejeição das mesmas chaves em NUMERICO, rejeição posicional fora dos limites e variantes de caixa/Unicode. |
| Compatibilidade da gramática do emitente | Caracterizar as formas sintéticas com letras na raiz e ordem, nos limites e com DVs alterados pelo parser ALPHANUMERIC publicado. O segmento conforme dá aceite ou INVALID_CHECK_DIGITS. Caracterizar também a rejeição do CNPJ de 14 zeros em ALPHANUMERIC. |
| DV do emitente | Alterar um DV interno e recalcular o global. Exigir DV_EMITENTE, também com erro duplo. |
| DV da chave | Vetores ASCII menos 48, com CNPJ válido e troca isolada do DV global. Exigir DV_CHAVE nessa troca. |
| Paridade de perfis | Vetor de CNPJ numérico funciona nos dois perfis, com igualdade e hash canônicos. |
| Contrato compartilhado | `DocumentParserContractTest` valida as operações comuns e a composição das regras no perfil alfanumérico. |

- [ ] T008 [US2] RED em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/nfe/ChaveNfeUs2Test.java`. Executar uma linha por vez, alternando com o GREEN de T009. Na cobertura posicional, conferir os DVs internos em 19 e 20 e o global em 44 (FR-001–FR-005, SC-001/002).
- [ ] T009 [US2] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/nfe`. Completar perfil ALFANUMERICO com o mesmo núcleo de validação e conversão ASCII menos 48. Executar novamente US1 e confirmar o isolamento arquitetural.
- [ ] T010 [US2] Estender `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChavesNfeTest.kt`, `brasil4j-core/src/test/java/io/github/brasil4j/identidade/nfe/ChaveNfeJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChaveNfeKotlinJarIT.kt` aos dois alfabetos. Provar que os JARs devolvem o CNPJ e o DV global esperados, o formato inválido para perfil incorreto e os códigos DV_EMITENTE/DV_CHAVE. Aplicar T004 a qualquer adaptação de comportamento.

**Checkpoint interno** T008–T010 concluídas, com as duas histórias verificadas pelos JARs em JDK 8 e 21.

## Phase 5 — US3 · Conferir fragmento C100 da EFD (P3)

**Teste independente** Extrair o campo 09 dos fragmentos numéricos EFD 3.2.2 e conferir a chave.

- [ ] T011 [US3] RED em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/ChaveNfeExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/ChaveNfeKotlinExemplosTest.kt`. Fixar os fragmentos em `brasil4j-exemplos/src/test/resources/021-chave-nfe/c100.txt`. Exigir extração do campo 09 mesmo sem os campos posteriores e resultados distintos para chave válida, modelo rejeitado e DV divergente (FR-006, SC-003).
- [ ] T012 [US3] GREEN/REFACTOR nos próprios exemplos Java e Kotlin de T011. Demonstrar o uso da API do perfil numérico, com a leitura de C100 restrita ao módulo de exemplos.
- [ ] T013 [US3] Configurar o plugin Failsafe já gerenciado em `brasil4j-exemplos/pom.xml`. Usar `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/ChaveNfeExemplosJarIT.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/ChaveNfeKotlinExemplosJarIT.kt` para repetir os mesmos três casos de T011, com asserção de `CodeSource` de `ChaveNfe`, `Cnpj` e da fachada Kotlin conforme o [quickstart](quickstart.md). Rodar em JDK 8 e 21, com as verificações de empacotamento no Failsafe e os exemplos didáticos no Surefire.

**Checkpoint interno** T011–T013 concluídas nos dois JDKs.

## Phase 6 — Polish e validação transversal

- [ ] T014 Conferir que os dois exemplos e seus JarITs usam o mesmo recurso fixado em T011. Registrar no `brasil4j-exemplos/README.md` os exemplos executáveis e suas fronteiras de uso.
- [ ] T015 Conferir os testes de arquitetura em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`. Conferir a tabela de pacotes, o Javadoc sobre o escopo de emitente CNPJ, os KDocs e a proveniência em `docs/fontes.md`, com novo identificador F- sobre o develop vigente. Registrar a entrada da release no `CHANGELOG.md`.
- [ ] T016 Rodar a matriz de `specs/021-chave-nfe/quickstart.md` em JDK 8 e 21. Preservar os relatórios de Surefire, Failsafe, exemplos, ArchUnit, DocLint e JaCoCo ≥90% linhas/≥85% ramos em core e Kotlin. Conferir bytecode 52 nos dois JARs, Dokka e PIT no JDK 21 (piso de 90%). Registrar SHA, JVMs, comandos e resultados em `specs/021-chave-nfe/analysis.md`.
- [ ] T017 Aplicar as sondas de `specs/021-chave-nfe/quickstart.md`. Confirmar `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a` e ancestralidade. Rodar japicmp no JDK 21 sobre os dois artefatos. Provar compatibilidade binária, de fonte e de comportamento para Java e Kotlin com JDK 8 e 21, incluindo a API preexistente `FORMAT_ONLY` do CNPJ.
- [ ] T018 Registrar em `specs/021-chave-nfe/analysis.md` a matriz requisito–teste, a execução dos gates e o parecer independente sobre o diff. Abrir o futuro PR de implementação com as evidências rastreáveis (VI.8–VI.9, VII.1–VII.4).

## Dependencies & Execution Order

Setup → Foundation → US1 → US2 → US3 → Polish. O núcleo depende do `Cnpj` publicado na v0.3.0. O fluxo fiscal completo da release cruza outras specs no módulo de exemplos.

## Parallel Example

Após o contrato da história estabilizar, Java e Kotlin podem preparar testes em seus próprios arquivos. O autor do GREEN da história espera os REDs aplicáveis antes de editar a implementação.

## Implementation Strategy

Entregar US1 como primeiro incremento, acumular os testes de US2 e depois demonstrar C100 em US3. O gate documental precede T001. O gate de execução fica associado ao commit candidato.
