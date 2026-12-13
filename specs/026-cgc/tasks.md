# Tasks — CGC histórico

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md) e [quickstart](quickstart.md).

**Formato** `[ID] [P?] [US?] Descrição`. Atividades reservadas à fase de implementação.

## Phase 1 — Setup

- [ ] T001 Preparar um checkout de implementação sobre `origin/develop` com os documentos aprovados, isolado dos três protótipos. Registrar base e hashes em `analysis.md`. Cada invariante nova segue RED → GREEN → refatoração. Registrar a falha esperada e observada antes da mudança. Se o símbolo ainda não existir, registrar a falha de compilação e obter o RED comportamental com o mínimo compilável.
- [ ] T002 Localizar os JDKs 8/21, o Maven Wrapper, os perfis do build e o japicmp 0.26.1. Confirmar em `analysis.md` que a tag `v0.3.0` aponta a `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, ancestral de `origin/develop`.

## Phase 2 — Foundational

- [ ] T003 Registrar vetores sintéticos de E026-1 a E026-5 em `brasil4j-core/src/test/resources/026-cgc`. Vincular a fonte do campo completo e o exemplo, a norma de sucessão, o prazo histórico do cartão e a referência de CNPJ. Reservar os próximos IDs disponíveis em `docs/fontes.md` durante a implementação, respeitando a política F-05 já publicada.
- [ ] T004 Empacotar a tag em checkout isolado nos dois JDKs e preparar `Compat026Java.java` e `Compat026Kotlin.kt` em `work/026-evidence/compatibilidade`. Criar a caracterização com os modos publicados de CNPJ e com CPF, NIS e composição de documentos, registrando hashes e classpath da base.

## Phase 3 — US1 · Preservar a inscrição histórica (P1)

**Teste independente** Ler o CGC completo de um fragmento sintético e preservar os zeros. FR-001, FR-002, FR-005. SC-001, SC-003, SC-004.

### Ciclos TDD por invariante

- [ ] T005 [US1] Gramática · Em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cgc/CgcTest.java` e `CgcJarIT.java` no mesmo pacote, obter RED → GREEN → refatoração para 14 dígitos ASCII, incluindo zeros iniciais e 14 zeros. Conferir explicitamente que entrada só com espaços e dígitos Unicode gera `INVALID_FORMAT`. Conferir larguras 8, 13 e 15, forma pontuada do vetor final 78, separadores, sinal, espaços, caracteres Unicode e quebra de linha final. Aplicar `DocumentParserContractTest<Cgc>` em `CgcParserContractTest.java`. Implementação futura em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cgc/Cgc.java`.
- [ ] T006 [US1] Resultado e exposição · Após T005, executar ciclos separados para ausência versus formato inválido, igualdade/hash e privacidade. Testar `MISSING` e `INVALID_FORMAT` sem código, `parseOrThrow`, `toString` do valor e do resultado e exposição explícita por `DocumentFormatter.canonical()`. Completar o JarIT Java com `codeSource`. Para contrato herdado que já passa, demonstrar sensibilidade a uma violação em isolamento.
- [ ] T007 [US1] Kotlin · Após T006, escrever `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/cgc/CgcKotlinJarIT.kt` antes da extensão `String?.toCgcResult()` em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/cgc/Cgcs.kt`. Conferir em RED → GREEN → refatoração os aceites e rejeições anteriores, inclusive nulo, vazio e resultado genérico. Verificar `codeSource` da fachada.

**Checkpoint US1** T005–T007 em ordem com evidência por grupo e ambos os JarITs verdes no JDK de desenvolvimento.

## Phase 4 — US2 · Tentar conversão numérica (P2)

**Teste independente** Comparar um aceite e duas recusas com o parser numérico existente. FR-003, FR-005. SC-001, SC-003.

### Ciclos TDD por invariante

- [ ] T008 [US2] Conversão aceita · Em `CgcTest.java` e nos dois JarITs de T005 e T007, obter RED para `paraCnpj()` e para a preservação dos 14 dígitos do vetor final 78. Fazer o GREEN mínimo delegando a `CnpjValidationMode.NUMERIC`. Verificar o tipo numérico, a desigualdade entre CGC e CNPJ, ocultação em `ValidationResult<Cnpj>.toString()` e o comportamento esperado do tipo CNPJ publicado acessado explicitamente. Ao introduzir a dependência, acrescentar em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java` a restrição a JDK, contratos raiz, máscara, pacote próprio e aos tipos `Cnpj` e `CnpjValidationMode`. Proibir a aresta de retorno a partir da raiz de identidade e do CNPJ. Em isolamento, demonstrar que o teste falha para uma dependência proibida.
- [ ] T009 [US2] Conversão rejeitada · Nos mesmos testes, obter RED para divergência de DV e política dos 14 zeros sempre que houver comportamento novo, isolando as alterações por invariante. Conferir `INVALID_CHECK_DIGITS`, a ausência de código, a equivalência do resultado completo ao parser numérico e a preservação do CGC original. Se a delegação já cobrir o caso, registrar a sensibilidade dos testes a um resultado diferente em isolamento.
- [ ] T010 [US2] Conferir os JarITs cumulativos em Java/Kotlin e registrar o checkpoint em `analysis.md`. Comparar categorias, códigos, valores e representações do resultado. Confirmar que a conversão pede o modo numérico explicitamente e que a implementação não incorpora outro algoritmo de DV.

**Checkpoint US2** T008–T010 concluídas e histórias cumulativas verdes.

## Phase 5 — US3 · Preservar proveniência e datas (P3)

**Teste independente** Criar registros com datas conhecidas ou ausentes e conferir a rejeição de inversão. FR-004, FR-005. SC-002, SC-003, SC-004.

### Ciclos TDD por invariante

- [ ] T011 [US3] Origem e identidade do registro · Escrever testes em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cgc/RegistroCgcTest.java` e no JarIT Java antes de criar `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cgc/RegistroCgc.java`. Ciclos separados para argumentos obrigatórios, preservação literal da origem, aceite de origem U+00A0, ordem de validação diante de argumentos inválidos concorrentes, igualdade/hash por quatro campos e ausência de número, origem e datas nos diagnósticos e na apresentação padrão. Conferir que o identificador já aceito permanece disponível após falha da fábrica.
- [ ] T012 [US3] Datas · Ampliar os mesmos testes com ciclos para os quatro estados de presença, datas iguais, intervalo crescente e inversão. Conferir nulo onde o Java espera `Optional`, preservar uma data isolada, usar vencimento em 02/07/1999 após ambos os marcos históricos e comprovar que o registro continua disponível após conversão aceita ou rejeitada.
- [ ] T013 [US3] Kotlin · Escrever casos em `CgcKotlinJarIT.kt` antes de implementar `Cgc.toRegistroCgc` em `Cgcs.kt`. Obter RED e GREEN para delegação, argumentos padrão, nulabilidade das datas, origem literal, ordem e mensagens. Confirmar as quatro combinações de presença e completar os JarITs cumulativos.

**Checkpoint US3** T011–T013 registradas com Java e Kotlin verdes.

## Phase 6 — Polish e validação transversal

- [ ] T014 [P] Entregar exemplos em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/CgcExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/CgcKotlinExemplosTest.kt`, com a remessa sintética, tentativa explícita e preservação da origem.
- [ ] T015 Registrar dependências em `.context/patterns/architecture.md` e `docs/arquitetura.md`. Reconciliar a documentação de arquitetura com a restrição verificada em T008. Conferir Javadoc, KDoc, fontes e entrada de `CHANGELOG.md`.
- [ ] T016 Executar a matriz do [quickstart](quickstart.md). Rodar `clean verify`, exemplos e JarITs em JDK 8 e 21. Registrar ArchUnit, bytecode 52, JaCoCo, DocLint e, no JDK 21, Dokka e PIT.
- [ ] T017 Conferir compatibilidade com a tag de T002 pelos JARs empacotados e repetir contra a última tag estável aplicável se for posterior. Rodar `scripts/check-api-compatibility.py` no JDK 21. Nos dois JDKs, recompilar, trocar JARs, executar os binários antigos contra ambos os pares de artefatos e comparar o comportamento. Anexar conteúdo, hashes, comandos e classpath das sondas em `analysis.md`.
- [ ] T018 Consolidar a cobertura de FR/SC, evidências dos dois JDKs e revisão independente do diff em `specs/026-cgc/analysis.md`.

## Dependencies & Execution Order

T001–T004 → US1 → US2 → US3 → T014–T018. A implementação segue um ciclo por invariante e confirma os checkpoints na ordem. Os exemplos podem avançar em paralelo com a documentação de arquitetura após a US3. A estratégia de consumo depende dos dois exemplos e da fronteira em ArchUnit.

## Implementation Strategy

O primeiro incremento verificável lê o campo inteiro. Depois entram a conversão e o registro de procedência. As evidências de consumo e os gates finais ficam vinculados ao mesmo commit candidato.
