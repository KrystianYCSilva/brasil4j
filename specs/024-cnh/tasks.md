# Tasks — Registro nacional e validade declarada da CNH

**Entradas** [spec](spec.md), [plano](plan.md), [pesquisa](research.md), [modelo](data-model.md), [API](contracts/api.md), [roteiro](quickstart.md).

**Status** Design e tarefas aprovados. T001 exige a 022 funcional em `develop`. [Análise](analysis.md).

## Phase 1 — Setup

- [ ] T001 Conferir `feature/024-cnh` sobre `develop` e exigir 022 funcional. Fixar o SHA com `VigenciaData.fechada`, `getFim` e `contem` cobertos em JDK 8 e 21. Confirmar tag ancestral `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. Preservar o protótipo por hash, fora do índice, e iniciar RED em checkout de arquivos versionados (III.1, IV.4, VII.1).
- [ ] T002 Confirmar Design Quality Gate e registrar o SHA temporal completo em quickstart antes do primeiro RED. Caracterizar a 022 e `clean verify` da base nas duas JVMs. Registrar em `.context/patterns/architecture.md` a allowlist exata e a aresta `Cnh` → `tempo.VigenciaData` antes do RED. Preparar o teste de direção inversa (II.3, AR-10, VI.7).

## Phase 2 — Foundational

- [ ] T003 Congelar casos sintéticos em `brasil4j-exemplos/src/test/resources/024-cnh/`. Registrar as edições de E024-1–5, as três espécies de campos e as datas do ato. Incluir oráculos da matriz histórica com vetores separados de suspensão e cassação e preparar sondas de T017 (V.2, VI.8).
- [ ] T004 Separar RED de ausência de API de RED comportamental. Para cada comportamento novo, obter falha isolada no último GREEN antes de mudar código. Registrar comando, JDK, falha esperada e observada, GREEN e refatoração em `specs/024-cnh/analysis.md` (III.1).

## Phase 3 — US1 · Interpretar o número de registro (P1)

**Teste independente** Preservar um registro com zeros iniciais e rejeitar o formulário com letras no início.

| Grupo | Casos para RED e GREEN por invariante |
| --- | --- |
| Ausência | Nulo/vazio resultam em MISSING sem código; texto com espaço é INVALID_FORMAT. |
| Estrutura | Onze dígitos em ASCII, zeros iniciais, onze zeros, repetição, tamanhos 10/12, prefixo UF, espaços, máscara, sinais, controles, árabe-índico, largura cheia e par substituto. |
| Contrato | Regra `withRule` tem zero chamadas quando a estrutura falha, uma chamada após aceite e conserva a rejeição fornecida. O parser original continua aceitável. |
| Identidade e sigilo | Canônico, igualdade estrutural, hash, marcador padrão e formatação explícita. `parseOrThrow` usa mensagem segura. |

- [ ] T005 [US1] RED em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cnh/RegistroCnhParserTest.java`, alternado com T006. Usar `DocumentParserContractTest` para operações compartilhadas (FR-001/004/005, SC-001/004).
- [ ] T006 [US1] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cnh/RegistroCnh.java` e `package-info.java`. Materializar [forma canônica](data-model.md#registro-canonico) com os contratos publicados e os 11 slots ASCII de `DocumentMask`.
- [ ] T007 [US1] RED de leitura Kotlin em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/cnh/CnhsTest.kt`, seguido de GREEN da extensão em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/cnh/Cnhs.kt`. Criar JarITs `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cnh/RegistroCnhJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/cnh/RegistroCnhKotlinJarIT.kt`. Conferir origens, estrutura, regra posterior e sigilo nos dois JDKs.

**Checkpoint interno** T005–T007 fecham o registro em Java/Kotlin pelos JARs.

## Phase 4 — US2 · Compor via e validade declarada (P2)

**Teste independente** Comparar duas vias do mesmo registro e consultar o intervalo em ambas as pontas.

- [ ] T008 [US2] RED por invariante em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cnh/CnhTest.java`, alternado com T009. Cobrir emissão obrigatória e nulo de registro/emissão e vencimento nulo na sobrecarga Java de três argumentos, mesmo registro com emissões/vencimentos distintos, consulta antes da emissão da segunda via, igualdade/hash, ausência declarada, quatro consultas de fronteira, dia único, inversão e fim máximo finito. Conferir ausência de vazamento em erro e marcador (FR-002/003/005, SC-002/003/004).
- [ ] T009 [US2] GREEN/REFACTOR em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cnh/Cnh.java`, compondo [registro](data-model.md#cnh-registro), [emissão](data-model.md#cnh-emissao), [vencimento](data-model.md#cnh-vencimento) e [vigência declarada](data-model.md#cnh-vigencia). Delegar intervalo e erro de inversão à 022. Repetir testes da US1.
- [ ] T010 [US2] RED e GREEN no par Kotlin de T007 para `toCnh`, `vencimentoOuNulo` e `validadeDeclaradaOuNula`, com as duas sobrecargas explícitas, completo, inversão e equivalência. Criar `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cnh/CnhJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/cnh/CnhKotlinJarIT.kt`. Provar origens e resultados em JDK 8 e 21.

**Checkpoint interno** T008–T010 provam ausência e fim finito nos JARs das duas linguagens.

## Phase 5 — US3 · Demonstrar seleção da origem e prorrogação externa (P3)

**Teste independente** Avaliar a prorrogação de uma via vencida no campo declarado e conservar a validade informada.

- [ ] T011 [US3] RED por caso em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/CnhExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/CnhKotlinExemplosTest.kt`. Selecionar o [campo de origem](data-model.md#origem-campo) explicitamente, inclusive conteúdo numérico ambíguo. Provar [referência](data-model.md#origem-referencia), [revisão](data-model.md#origem-revisao) e [estado externo](data-model.md#origem-estado), os limites de publicação e vencimento, revisão zero e um na mesma data, suspensão, cassação, dado ausente e ordem de avaliação da matriz histórica. Conferir que a via e o vencimento continuam iguais (FR-004/006/007, SC-005/006).
- [ ] T012 [US3] GREEN/REFACTOR nos próprios exemplos de T011 com o arquivo de vetores de T003. Criar o histórico civil do ato com chave de edição e revisão explícitas apenas no exemplo. Usar verificação determinística com referência explícita.
- [ ] T013 [US3] Repetir as asserções de T011 no Failsafe, em `CnhExemplosJarIT.java` e `CnhKotlinExemplosJarIT.kt`, nos mesmos pacotes de exemplos. Habilitar o plugin Failsafe já gerenciado pelo POM pai em `brasil4j-exemplos/pom.xml` se necessário. Afirmar `CodeSource` dos JARs Java/Kotlin em JDK 8 e 21.

**Checkpoint interno** T011–T013 confirmam a avaliação do consumidor pelas duas JVMs.

## Phase 6 — Polish e validação transversal

- [ ] T014 Documentar os exemplos e a edição do caso em `brasil4j-exemplos/README.md`. Preservar o comando de Surefire e compartilhar os vetores com os JarITs.
- [ ] T015 Asserir allowlist e contraprova de ambas as direções em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`, com `RegistroCnh` sem qualquer dependência temporal. Conferir `dependency:tree` do adaptador para AR-2 e os imports da fachada no diff. Atualizar `docs/arquitetura.md`, `docs/fontes.md` com IDs vigentes, CHANGELOG, Javadocs e KDocs, incluindo escopo estrutural, projeção de validade da via e o contrato de nulos das fábricas Java e extensões Kotlin (II.3, V.2, VI.7).
- [ ] T016 Rodar a matriz de [quickstart](quickstart.md) em Java 8 e 21. Preservar Surefire, Failsafe, Enforcer, JaCoCo ≥90% linhas/≥85% ramos em core/adaptador, ArchUnit, DocLint e bytecode 52. Rodar Dokka e PIT ≥90% no 21.
- [ ] T017 Comparar os dois JARs com a v0.3.0 final via japicmp 0.26.1 em JDK 21. Comparar sondas binárias, recompilar fontes e conferir comportamento em Java/Kotlin nos JDKs 8/21. Repetir a caracterização da 022 no SHA de T001 e no candidato (IV.4).
- [ ] T018 Registrar resultados, revisão independente do diff e rastreio requisito–teste em `specs/024-cnh/analysis.md` após a implementação. Associar evidências ao SHA candidato antes do PR para `develop`.

## Dependencies & Execution Order

`022 funcional → T001–T004 → US1 → US2 → US3 → T014–T018`. Fechar o checkpoint de cada história antes de abrir a seguinte.

## Parallel Example

Uma história com assinaturas estáveis permite preparar os testes Java e Kotlin em arquivos próprios. Cada adaptação segue seu ciclo RED/GREEN.

## Implementation Strategy

Entregar registro isolado, via com datas declaradas e exemplos de seleção de origem e prorrogação, nessa ordem. Associar resultados ao commit candidato.
