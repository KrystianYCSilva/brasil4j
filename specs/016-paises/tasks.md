# Tasks: Países e códigos por leiaute

**Input** [Spec](spec.md), [plano](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md) e [roteiro](quickstart.md).

## Formato e caminhos

O prefixo RED indica a execução do teste antes da mudança. GREEN autoriza a menor mudança que atende ao contrato, seguida de refatoração com a suíte verde. Os caminhos partem da raiz da worktree 016.

## Phase 1: Setup (Shared Infrastructure)

- [ ] T001 Conferir `feature/016-paises` sobre `develop` vigente e preservar rascunhos. Registrar em `specs/016-paises/analysis.md` a base, os JDKs e `v0.3.0` final em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. Confirmar ancestralidade da tag, o piso do PIT e os pareceres (IV.4, IV.5, VI.9, VII.1).

## Phase 2: Foundational (Blocking Prerequisites)

- [ ] T002 Preparar a prova de RED isolado em `specs/016-paises/analysis.md`. Para cada comportamento novo, inclusive no gerador e na fachada Kotlin, executar apenas o teste novo sobre o último GREEN aplicável, sem protótipos nem código do comportamento sob teste. Registrar commit, comando, motivo esperado e falha observada. Caracterizar regressões da API publicada com as sondas do [roteiro](quickstart.md) (III.1–III.3).
- [ ] T003 Preparar `brasil4j-core/src/test/resources/io/github/brasil4j/geografia/paises/gentilicos-v1.tsv` com os três pares BR/PT/AR, fonte, revisão e reuso e preparar `scripts/dados/paises/territorios-ddi-v1.tsv` com AC, TA, 001 e XK. Baixar apenas para a área local de evidências os insumos pinados em [research.md](research.md) e registrar os hashes (FR-003/007, SC-004/005).

## Phase 3: User Story 1 — Países e identificadores (P1)

**Teste independente** Conferir 249 entradas, BR/BRA/076, AF/AFG/004, PT/AR, ausência de AQ e TW/TWN/158.

- [ ] T004 [US1] RED em `brasil4j-core/src/test/java/io/github/brasil4j/geografia/PaisTest.java`. Testar 249 entradas com nome, edição exata, unicidade e round-trip dos três índices, zeros, TW/158, BR/AF e ausência para AN, XK, código de agrupamento, minúsculas, largura incorreta, espaços laterais, dígitos e letras Unicode na largura exata e nulo (FR-001/002, SC-001).
- [ ] T005 [US1] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/geografia/Pais.java` e `scripts/generate-pais-catalog.py`. Gerar as constantes iniciais em ordem alfa-2 e implementar as consultas. Implementar [Pais.isoAlfa2](data-model.md#pais-isoalfa2), [Pais.isoAlfa3](data-model.md#pais-isoalfa3), [Pais.numeroEstatistico](data-model.md#pais-numeroestatistico) e [Pais.nome](data-model.md#pais-nome).
- [ ] T006 [US1] RED em `brasil4j-core/src/test/java/io/github/brasil4j/geografia/PaisProvenienciaTest.java` e `scripts/tests/test_generate_pais_catalog.py`. Verificar completude das colunas de proveniência no TSV real, comparar todos os gentílicos publicados, testar a ausência em AQ e conferir o digest SHA-256 da projeção do catálogo pelos getters públicos conforme [research.md](research.md). Em fixtures locais, recusar chave repetida, AN/XK, linha incompleta, gentílico emitido sem evidência e hash divergente. Exercitar retirada ISO, adição ao final com ordinais preservados, reatribuições de alfa-2, alfa-3 e número estatístico rejeitadas independentemente, além de geração determinística (FR-003/007/009, SC-004–006).
- [ ] T007 [US1] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/geografia/Pais.java`, `scripts/generate-pais-catalog.py` e `scripts/dados/paises/manifesto-edicao-1.tsv`. Implementar [Pais.gentilico](data-model.md#pais-gentilico), a validação de proveniência e a política ISO de evolução conforme T006. Registrar a edição e os hashes verificados no manifesto e fixar `brasil4j-core/src/test/resources/io/github/brasil4j/geografia/paises/catalogo-edicao-1.sha256`.
- [ ] T008 [US1] Conferir `brasil4j-core/src/test/java/io/github/brasil4j/geografia/PaisesJarIT.java` pelo Failsafe. Asserir origem do JAR core, identidade de BR/BRA/076 e AF/004, edição, BR/PT/AR e ausência de AQ (FR-001–003/008, SC-001/004/005).
- [ ] T009 [US1] RED unitário em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/geografia/PaisesKotlinTest.kt` para as três extensões de identificação, receptor nulo e `gentilicoOrNull` com presença/ausência. GREEN em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/geografia/Paises.kt`. Cobrir os casos da história em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/geografia/PaisesJarIT.kt` e verificar o `codeSource` de `Pais` e `PaisesKt` (FR-008, SC-004).
- [ ] T010 [US1] Adicionar exemplos em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/PaisesExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/PaisesExemplosTest.kt`. Demonstrar identidade por códigos canônicos e gentílico opcional com asserções Surefire.

**Checkpoint** T004–T010 verdes, com ciclos e consumo da US1 registrados antes da US2.

## Phase 4: User Story 2 — DDIs (P2)

**Teste independente** Conferir compartilhamento de 1, SH com 247/290 e 212 em ordem EH/MA.

- [ ] T011 [US2] RED em `brasil4j-core/src/test/java/io/github/brasil4j/geografia/PaisTest.java` e `scripts/tests/test_generate_pais_catalog.py`. Testar vínculos nos dois sentidos, ausência e idempotência de pares, ordem dos países por alfa-2, listas imutáveis e entradas inválidas (`+1`, `01`, `0`, `1234`, vazio, espaços, Unicode e nulo). Conferir 809/999 e AQ. Usar fixture de saída com `10`, `2`, `100` para distinguir ordem numérica de textual. Em fixture de evolução com sequência de declaração distinta da ordem alfa-2, exercitar a ordenação realmente usada na consulta inversa. A geração deve rejeitar território não classificado e registrar um par adicionado e um retirado entre edições (FR-004/007/009, SC-002/004/006).
- [ ] T012 [US2] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/geografia/Pais.java`, `scripts/generate-pais-catalog.py` e `scripts/dados/paises/manifesto-edicao-1.tsv`. Implementar [Pais.ddis](data-model.md#pais-ddis) com a ordenação numérica no gerador e a ordenação alfa-2 dos destinos no núcleo. Aplicar os códigos de curadoria de T003 e registrar a diferença de vínculos entre edições. Atualizar o digest da projeção com os DDIs de T012.
- [ ] T013 [US2] Ampliar `brasil4j-core/src/test/java/io/github/brasil4j/geografia/PaisesJarIT.java` com consultas reversas, compartilhamento, ordenação, multiplicidade e ausências a partir do JAR core (FR-004/008, SC-002/004).
- [ ] T014 [US2] RED em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/geografia/PaisesKotlinTest.kt` para `paisesDoDdi`, receptor nulo, lista vazia e proteção contra mutação em ambas as direções. GREEN em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/geografia/Paises.kt` delegando ao core. Repetir a história em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/geografia/PaisesJarIT.kt` (FR-004/008, SC-002/004).
- [ ] T015 [US2] Ampliar os `PaisesExemplosTest` Java e Kotlin de T010 com a consulta compartilhada e a obtenção de todos os DDIs de SH a partir do catálogo.

**Checkpoint** T011–T015 verdes, com ciclos e consumo da US2 registrados antes da US3.

## Phase 5: User Story 3 — Vínculos declarativos (P2)

**Teste independente** Conferir eSocial 105 → BR e duas edições sintéticas do Inep com resultados distintos para o mesmo código.

- [ ] T016 [US3] RED em `brasil4j-core/src/test/java/io/github/brasil4j/geografia/EdicaoTabelaPaisesTest.java`. Conferir duplicata, conflito nas duas ordens, N:1, caixa, espaços, zeros, vazio, código sem vínculo, tabela vazia, cópia defensiva e `Iterable` de passo único. Usar `assertThrowsExactly` e mensagens do contrato para nulos (inclusive elemento e `interpretar(null)`), branco ASCII e conflito. Cobrir vazio, U+0020 e U+0009–U+000D como inválidos em metadados. Preservar espaços laterais e aceitar U+0000, U+0008, U+000E, U+001C, U+0085, U+00A0 e U+2003 como valores literais. Testar igualdade/hash dos três tipos, desigualdade ao mudar cada campo e equivalência do mapa após reordenação e duplicata idêntica. Verificar privacidade de código, origem, edição e mapa nos diagnósticos e `toString()` (FR-005/006, SC-003).
- [ ] T017 [US3] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/geografia/VinculoPais.java`, `brasil4j-core/src/main/java/io/github/brasil4j/geografia/EdicaoTabelaPaises.java` e `brasil4j-core/src/main/java/io/github/brasil4j/geografia/CodigoPaisInterpretado.java`. Implementar [VinculoPais.codigo](data-model.md#vinculopais-codigo), [VinculoPais.pais](data-model.md#vinculopais-pais), [EdicaoTabelaPaises.origem](data-model.md#edicaotabelapaises-origem), [EdicaoTabelaPaises.edicao](data-model.md#edicaotabelapaises-edicao), [EdicaoTabelaPaises.vinculos](data-model.md#edicaotabelapaises-vinculos), [CodigoPaisInterpretado.origem](data-model.md#codigopaisinterpretado-origem), [CodigoPaisInterpretado.edicao](data-model.md#codigopaisinterpretado-edicao), [CodigoPaisInterpretado.codigoOriginal](data-model.md#codigopaisinterpretado-codigooriginal) e [CodigoPaisInterpretado.pais](data-model.md#codigopaisinterpretado-pais).
- [ ] T018 [US3] Ampliar `brasil4j-core/src/test/java/io/github/brasil4j/geografia/PaisesJarIT.java` com eSocial 105/BR, as duas edições sintéticas do Inep, conflito e preservação de código sem vínculo. Conferir `codeSource` das classes de edição e resultado (FR-005–008, SC-003/004).
- [ ] T019 [US3] RED em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/geografia/PaisesKotlinTest.kt` para `paisOrNull` com e sem vínculo. GREEN em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/geografia/Paises.kt` completando a fachada. Ampliar `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/geografia/PaisesJarIT.kt` com o mesmo fluxo do T018, preservando origem, edição e código. Declarar no unitário e no JarIT os quatro tipos pelo `typealias` Kotlin, sem depender de imports dos tipos Java para essas declarações (FR-005–008, SC-003/004).
- [ ] T020 [US3] Ampliar os `PaisesExemplosTest` Java e Kotlin de T010 com eSocial 105/BR, duas edições sintéticas do Inep para a mesma entrada e um código bruto preservado sem vínculo.

**Checkpoint** T016–T020 verdes, com ciclos e consumo da US3 registrados.

## Phase 6: Polish & Cross-Cutting Concerns

- [ ] T021 Verificar em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java` que os novos tipos de Geografia dependem apenas do JDK e do próprio pacote. Registrar a regra em `.context/patterns/architecture.md` e `docs/arquitetura.md`, com a política de evolução para constantes, identificadores e DDIs por edição. Conferir POMs e fronteira do exemplo da futura 029 (II.3, IV.2, VI.7).
- [ ] T022 Registrar as fontes e vetores em `docs/fontes.md`, atribuindo IDs com base no catálogo vigente, e atualizar `CHANGELOG.md`. Incluir atribuições e aviso de transformação em `brasil4j-core/src/main/resources/META-INF/NOTICE` e anexar `META-INF/licenses/Unicode-3.0.txt` e `META-INF/licenses/Apache-2.0.txt`. Abrir o `JarFile` do `codeSource` de `Pais` e conferir nele os três recursos, com CLDR, libphonenumber, transformação, Unicode v3 e Apache-2.0, em `brasil4j-core/src/test/java/io/github/brasil4j/geografia/PaisesJarIT.java`. Executar os testes do gerador e o gate de manutenção do [roteiro](quickstart.md) antes de fechar o manifesto. Incluir a suíte de manutenção offline no job `verify (21)` de `.github/workflows/verify.yml` (FR-007/009, SC-004/006).
- [ ] T023 Rodar `mvnw.cmd -B -ntp clean verify` e `scripts/check-bytecode.py` em JDK 8. Guardar JVM efetiva, relatórios Failsafe Java/Kotlin com `codeSource`, Surefire dos exemplos, JaCoCo ≥90/85, ArchUnit, DocLint e bytecode 52 em `specs/016-paises/analysis.md` antes de outro clean (III.3, IV.1–IV.3, IV.6).
- [ ] T024 Repetir a matriz em JDK 21, incluir Dokka e rodar PIT Java com piso de 90% conforme `brasil4j-core/pom.xml`. Registrar os resultados em `specs/016-paises/analysis.md` (IV.1–IV.6).
- [ ] T025 Empacotar a tag final `v0.3.0` em diretório isolado. Comparar os dois artefatos por japicmp no JDK 21 com `scripts/check-api-compatibility.py`. Em JDK 8 e 21, executar as sondas Java/Kotlin publicadas no [roteiro](quickstart.md) com os JARs da baseline, trocar pelos candidatos e comparar a saída. Recompilar as sondas contra os candidatos. Registrar comandos, hashes, JVMs e resultados em `specs/016-paises/analysis.md` (I.2, IV.4).
- [ ] T026 Consolidar rastreabilidade, RED/GREEN e resultados em `specs/016-paises/analysis.md`. Submeter o diff de implementação a revisão independente antes do PR futuro e conferir os checks de `.github/workflows/verify.yml` para `develop` (VI.9, VII.1).

## Dependencies & Execution Order

T001–T003 → US1 → US2 → US3 → T021–T026. US2 depende da estrutura do catálogo da US1. US3 usa `Pais` nos seus vínculos. Nenhum código desta spec depende da 017, 022 ou 029. A 029 usa `Pais` no exemplo institucional. Fechar sempre o RED de cada comportamento antes do GREEN correspondente.

## Parallel Example: User Story 1

Com os insumos fixados no T003 e o contrato Java definido, a revisão dos vetores do `PaisTest` e a dos dados de proveniência podem avançar em paralelo. A execução concorrente dos JDKs 8 e 21 usa diretórios de build isolados.

## Implementation Strategy

Entregar US1 como primeiro incremento verificável e incorporar US2 e US3 com checkpoints cumulativos. Fechar os testes pelos JARs e a comparação com a `v0.3.0` antes do futuro PR de implementação.
