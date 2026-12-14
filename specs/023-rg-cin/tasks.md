# Tasks — RG legado e CIN

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md), [quickstart](quickstart.md).

**Status** Design aprovado pelo Claude na segunda rodada. T001 exige a Spec 022 funcional em `develop`. [Revisão](analysis.md).

## Phase 1 — Setup

- [ ] T001 Confirmar `feature/023-rg-cin` sobre `develop` e a 022 funcional. Fixar no relatório o SHA com `VigenciaData.fechada`, `semFim`, `getFim` e `contem` cobertos em JDK 8/21. Confirmar a tag ancestral `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. Preservar o protótipo por SHA-256 fora do índice e iniciar os REDs em checkout só com arquivos versionados (III.1, IV.4, VII.1).
- [ ] T002 Confirmar o Design Quality Gate e registrar `clean verify` da base em JDK 8 e 21. Caracterizar o CPF publicado e a 022 antes das mudanças. Registrar as assinaturas publicadas de ValidationRule, ValidationResult, Rejection e DocumentParser.withRule na linha de base. Registrar antes do primeiro RED as duas entradas exatas em `.context/patterns/architecture.md`, inclusive `cin` → `VigenciaData`, e preparar as duas allowlists e a ausência de dependência inversa no teste `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`.

## Phase 2 — Foundational

- [ ] T003 Congelar os vetores sintéticos de fonte, comprimento, expedição, validade e transição em `brasil4j-exemplos/src/test/resources/023-rg-cin/`. Registrar a edição histórica do XSD, o SHA do ZIP, caminhos e facetas relevantes. Testes locais de consumo usam fragmentos sintéticos e oráculos explícitos. Preparar as sondas de T017 (V.2, VI.8).
- [ ] T004 Separar o RED de API ausente dos REDs comportamentais. Cada comportamento novo, mesmo quando listado na mesma linha abaixo, tem RED isolado sobre o último GREEN, seguido do menor GREEN e refatoração com testes verdes. Registrar comando, falha esperada e observada, JDK e GREEN em `specs/023-rg-cin/analysis.md` (III.1).

## Phase 3 — US1 · Preservar RG do arquivo histórico (P1)

**Teste independente** Interpretar o número ` 00.123-X ` e ler o órgão e a UF declarados. Uma regra opcional vê a origem e pode devolver a sua rejeição.

| Ciclo | Comportamento a provar |
| --- | --- |
| Ausência e unidade | Nulo/vazio retornam MISSING. 1/2/14/15 caracteres, inclusive suplementares nos limites, distinguem largura de unidades UTF-16. Marcas combinantes mantêm cada ponto de código. O parser de número usa o perfil nomeado `parserS2200V25()`. |
| Gramática e literal | Conseguir recuperar zeros, pontuação, caixa e espaços, inclusive `AB`. Rejeitar só Zs com ASCII e NBSP, Cc como tabulação e DEL, ambos substitutos isolados e U+FFFE/U+FFFF. Fixar a paridade da UCD 15.0.0 em U+180E com U+0020 e nos casos Cf U+200B/U+FEFF, Zl U+2028 e Zp U+2029. |
| Expedição | Ausência total e cada campo sozinho. Órgão literal inclusive com uma letra, `pr` e `ZZ` preservados. Órgão vazio recebe código específico de formato e nulo conserva a ausência. Metadados inválidos são rejeições ordinárias com códigos distintos de órgão/UF. Provar precedência número → órgão → UF, inclusive linha com mais de uma falha e ausência de vazamento. |
| Regra posterior | Em rejeição estrutural, contador fica zerado. RG completo chama a regra uma vez, preserva o `Rejection` da regra e fica aceito na sobrecarga padrão. Provar regra nula como erro de argumento e `withRule` do parser isolado para regras só sobre o número. |
| Igualdade e privacidade | Document usa igualdade pelo literal no número isolado. Registros com mesmo número e expedição distinta sobrevivem como duas entradas em conjunto, inclusive PR/pr, SSP com espaço e campo combinado versus separado. Mesmo trio tem hash coerente. A apresentação padrão e os erros nativos omitem valores. `DocumentFormatter.canonical()` entrega os caracteres sob chamada explícita. |

- [ ] T005 [US1] Executar REDs em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/rg/RgLegadoParserTest.java`, alternados com T006, e reutilizar `DocumentParserContractTest` no parser de `NumeroRgLegado` (FR-001/002/005, SC-001/002/005).
- [ ] T006 [US1] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/rg/RgLegado.java`, `NumeroRgLegado.java` e `package-info.java`.  Implementar [número](data-model.md#rg-numero), [órgão](data-model.md#rg-orgao), [UF declarada](data-model.md#rg-uf) e o parser com composição (VI.2–VI.5).
- [ ] T007 [US1] RED no teste `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/rg/RgsLegadosTest.kt` antes da fachada `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/rg/RgsLegados.kt`. Cobrir as duas extensões de leitura, receptor nulo, dados opcionais, falha de número, órgão e UF como resultados e o vetor U+180E. Criar JarIT em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/rg/RgLegadoJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/rg/RgLegadoKotlinJarIT.kt` com prova de `CodeSource` e rota de extensão em JDK 8 e 21.

**Checkpoint interno** T005–T007 mostram paridade Java/Kotlin pelos JARs.

## Phase 4 — US2 · Compor CIN e validade declarada (P2)

**Teste independente** Fazer uma leitura explícita do CPF e das diferenças entre validade ausente, finita inclusiva e sem termo.

- [ ] T008 [US2] RED por invariante em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cin/CinTest.java`, alternado com T009. Cobrir CPF por referência após interpretação pelo consumidor, nulos por sobrecarga, ausência, forma finita, sem termo, início/fim inclusivos, dia único, fim máximo finito, igualdade da dupla e marcador sem CPF nem período (FR-003/005, SC-003/005).
- [ ] T009 [US2] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cin/Cin.java` e `package-info.java`. Compor [CPF](data-model.md#cin-cpf) e [validade declarada](data-model.md#cin-validade), sem duplicar regra de `VigenciaData`. Confirmar a aresta de AR-10 registrada em T002.
- [ ] T010 [US2] RED no teste `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/cin/CinsTest.kt` para delegação Kotlin, CPF tipado e três estados, seguido de GREEN em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/cin/Cins.kt`. Criar `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cin/CinJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/cin/CinKotlinJarIT.kt`. Em JDKs 8/21, provar `Cin`, `Cpf` e `VigenciaData` no core e a fachada Kotlin no adaptador. Caracterizar a apresentação dos objetos obtidos por getters explícitos, incluindo `Cpf.toString()` e `VigenciaData.toString()` da linha de base.

**Checkpoint interno** T008–T010 comprovam composição e validade nas duas JVMs.

## Phase 5 — US3 · Demonstrar transição e importação (P3)

**Teste independente** Ler o fragmento de RG em contexto conhecido, montar a CIN conforme a declaração da origem e avaliar RG antigo sem alterar os valores.

- [ ] T011 [US3] RED de cada caso em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/RgCinExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/RgCinKotlinExemplosTest.kt`. Conferir o campo RG, preservar metadados parciais, recusar início/fim isolado, inversão, fim presente com declaração sem termo e indicação sem termo sem início. Afirmar a preservação do registro parcial na origem. Cobrir [nascimento na fronteira](data-model.md#transicao-nascimento), [referência](data-model.md#transicao-referencia), [último dia](data-model.md#transicao-fim) e os vetores de 2032, inclusive 29/02, o limite ilustrativo e `NAO_AVALIADO` para referência anterior à janela.
- [ ] T012 [US3] GREEN/REFACTOR nos exemplos de T011. Demonstrar decisão do consumidor para o XML histórico, regra de transição configurada e leitura das datas declaradas. Restringir a montagem parcial e a política de transição ao módulo de exemplos (FR-003/004/006, SC-003/004/006).
- [ ] T013 [US3] Reexecutar os casos de T011 em `RgCinExemplosJarIT.java` e `RgCinKotlinExemplosJarIT.kt` nos mesmos pacotes de exemplos. Declarar o plugin Failsafe gerenciado no POM de `brasil4j-exemplos` se ainda ausente. Confirmar as origens dos tipos/fachadas e resultados em JDK 8 e 21, mantendo os exemplos de Surefire disponíveis em `test`.

**Checkpoint interno** T011–T013 cobrem as três fronteiras de consumo.

## Phase 6 — Polish e validação transversal

- [ ] T014 Conferir que exemplos e JarITs consomem os mesmos vetores. Documentar o comando e o alcance em `brasil4j-exemplos/README.md`.
- [ ] T015 Conferir as dependências declaradas em T002 e atualizar a visão de `docs/arquitetura.md`. Provar allowlists exatas e direção inversa em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`, incluindo a proibição de `RgLegado` → `Uf`. Atualizar `docs/fontes.md` com edição/alcance e IDs vigentes, `CHANGELOG.md`, Javadocs e KDocs.
- [ ] T016 Rodar o [roteiro](quickstart.md) em Java 8 e 21. Preservar outputs de Surefire/Failsafe, Enforcer, JaCoCo ≥90/85 em core e Kotlin, ArchUnit, DocLint e bytecode 52. Rodar Dokka e PIT ≥90% no 21.
- [ ] T017 Usar japicmp 0.26.1 em JDK 21 com a `v0.3.0` final nos dois artefatos. Em JDK 8/21, comparar sondas Java/Kotlin binárias e recompiladas pelos dois pares de JARs. Repetir as sondas temporais do SHA de `develop` fixado em T001.
- [ ] T018 Registrar execução, rastreio requisito–teste, compatibilidade e parecer independente do diff em `specs/023-rg-cin/analysis.md` para o futuro PR de implementação (VI.9, VII.1–VII.3).

## Dependencies & Execution Order

`022 funcional em develop → T001–T004 → US1 → US2 → US3 → T014–T018`. Cada história fecha o checkpoint antes da seguinte.

## Parallel Example

Depois de estabilizar as assinaturas de uma história, testes de consumo Java e Kotlin usam arquivos distintos. Aplicar RED por comportamento em cada adaptador.

## Implementation Strategy

Entregar primeiro o RG literal, depois composição CIN e, por fim, os exemplos de leitura e transição. Associar os relatórios ao commit candidato.
