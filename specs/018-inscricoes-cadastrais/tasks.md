# Tasks — Inscrições cadastrais

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md), [quickstart](quickstart.md).

**Status** implementação e gates locais concluídos. Dependência funcional · Nenhuma.

## Phase 1 — Setup

- [X] T001 Antes do primeiro RED, preservar os protótipos locais e preparar a branch candidata sobre `origin/develop` com `v0.3.0` alcançável. Interromper antes do primeiro RED se a tag divergir do SHA fixado ou não for ancestral da branch candidata. Registrar em `specs/018-inscricoes-cadastrais/analysis.md` a base da branch, o estado inicial dos protótipos e a resolução de `v0.3.0^{commit}` para `ce84367ebafb22d0b75b4d76978d3bb16efb791a`.
- [X] T002 Conferir versões do wrapper, dos JDKs e as rotinas Failsafe e de cobertura existentes em `pom.xml`, `brasil4j-core/pom.xml` e `brasil4j-kotlin/pom.xml`.

## Phase 2 — Foundational

- [X] T003 Fixar em `brasil4j-core/src/test/resources/018-inscricoes-cadastrais/` os vetores da matriz do [quickstart](quickstart.md). Atualizar `docs/fontes.md` com edição, escopo e proveniência e atribuir novos IDs F- na integração após conferir o catálogo em develop.
- [X] T004 Preparar em `specs/018-inscricoes-cadastrais/analysis.md` o protocolo RED isolado e a evidência de compatibilidade de T017. Para cada comportamento novo das US1–US3, inclusive a API Kotlin, aplicar apenas o teste em checkout isolado do último GREEN que antecede a mudança, partindo da base preparada em T001. Manter os pré-requisitos que já passaram e excluir os protótipos e a implementação do comportamento sob teste. Registrar commit, comando, falha esperada e falha observada antes do GREEN em cada checkpoint. Verificar que a falha está ligada à API ou invariante sob teste. Caracterização fica reservada a regressões do comportamento publicado.

## Phase 3 — US1 · Interpretar inscrições cadastrais (P1)

**Objetivo e teste independente** Cno, Cei e Caepf expõem parser() no contrato DocumentParser e valor canônico textual. Cno e Cei têm 12 dígitos ASCII e Caepf tem 14. Os zeros e as sequências de dígitos permanecem intactos. Cobrir comprimentos 11–15 conforme o tipo, zeros iniciais, sequência repetida, vazio, nulo, máscara, espaços e Unicode. Exercitar ValidationResult e composição com regra do consumidor. Rastreio FR-001, FR-002, FR-005, FR-006.

- [X] T005 [US1] RED · Criar testes de contrato em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/inscricoes/{Cno,Caepf,Cei}Test.java` para os três parsers. Cobrir igualdade e hash para valores iguais da mesma espécie e distinção de CNO e CEI com texto coincidente. Cobrir vetores distintos iniciados por zero, repetição aceita, comprimentos cruzados, nulo/vazio → MISSING, espaços/pontuação/Unicode → INVALID_FORMAT, ausência da entrada bruta e do valor canônico como substrings em toString, no texto de ValidationResult e nos diagnósticos. Conferir ausência de invocação de withRule sobre entrada inválida, chamada única sobre válida, e um aceite e uma rejeição POLICY sobre entrada estruturalmente válida.
- [X] T006 [US1] GREEN/REFACTOR · Construir os três valores imutáveis com igualdade por espécie e texto em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/inscricoes/` e aplicar as restrições de [Cno.valorCanonico](data-model.md#cno-valorcanonico), [Caepf.valorCanonico](data-model.md#caepf-valorcanonico) e [Cei.valorCanonico](data-model.md#cei-valorcanonico). Reusar DocumentParser.withRule, preservar o acesso explícito e ocultar o texto na apresentação padrão.
- [X] T007 [US1] Consumo · Adicionar primeiro os casos unitários RED em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/InscricoesTest.kt` (Surefire), incluindo receptores nulos e razões de rejeição. Depois delegar os três parsers em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/Inscricoes.kt`. Executar a matriz da US1 em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/inscricoes/InscricoesJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/InscricoesJarIT.kt`, com mesmas categorias, zeros, política e privacidade nos JARs em JDK 8 e 21.

**Checkpoint** T005–T007 com RED e GREEN registrados e história verificável de forma independente.

## Phase 4 — US2 · Distinguir inscrição de obra e matrícula legada (P2)

**Objetivo e teste independente** Cno e Cei têm igualdade por tipo, mesmo com dígitos idênticos. O exemplo escolhe o parser pelo campo de origem e mantém o tipo no resultado. Montar cadastro misto com mesmo texto nos dois campos e provar independência, ordem de entrada e privacidade dos diagnósticos. Rastreio FR-002, FR-005.

- [X] T008 [US2] RED · Em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/InscricoesExemplosTest.java`, testar a seleção pelo campo de origem sobre o GREEN da US1. CNO e CEI com texto igual chegam a tipos distintos, e entrada sem espécie fica disponível para tratamento posterior. Medir falha da seleção, com a identidade dos valores já coberta em T005.
- [X] T009 [US2] GREEN/REFACTOR · Completar a seleção explícita pelo metadado de origem no exemplo `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/InscricoesExemplosTest.java` e rodar a regressão de identidade de CNO e CEI. O campo sem espécie é preservado no fluxo de origem.
- [X] T010 [US2] Consumo · Ampliar `brasil4j-core/src/test/java/io/github/brasil4j/identidade/inscricoes/InscricoesJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/InscricoesJarIT.kt` para conferir igualdade, preservação de zeros e escolha explícita de espécie na US2, nos dois JDKs.

**Checkpoint** T008–T010 com RED e GREEN registrados e história verificável de forma independente.

## Phase 5 — US3 · Trabalhar com a raiz do CNPJ (P3)

**Objetivo e teste independente** RaizCnpj.parser(CnpjValidationMode) usa o alfabeto definido para cada modo em oito posições. RaizCnpj.from(Cnpj) deriva os oito caracteres do valor canônico validado. A raiz não atesta a existência de inscrição. Cobrir os dois modos, zeros iniciais, modo nulo, letra rejeitada no modo numérico, formato não canônico e derivação de CNPJ válido. Rastreio FR-003, FR-004, FR-005.

- [X] T011 [US3] RED · Criar `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cnpj/RaizCnpjTest.java` com o contrato reutilizável de DocumentParser nos dois modos, igualdade e hash da raiz numérica nos dois perfis, larguras 7/9/14, letras minúsculas, Unicode, pontuação, nulo/vazio → MISSING e branco ou espaços nas bordas → INVALID_FORMAT. Conferir withRule nos dois modos com zero chamadas sobre entrada inválida, chamada única sobre válida, aceite e POLICY. Comparar igualdade e hash de valor derivado e interpretado no mesmo perfil. Assegurar que entrada bruta e canônico ficam ausentes como substrings em toString, no texto de ValidationResult e nos diagnósticos. Cobrir modo nulo, modo FORMAT_ONLY rejeitado e from(null), além da raiz dos CNPJs numérico e alfanumérico já interpretados, incluindo o vetor de referência da spec.
- [X] T012 [US3] GREEN/REFACTOR · Construir `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cnpj/RaizCnpj.java` com [RaizCnpj.valorCanonico](data-model.md#raizcnpj-valorcanonico). Reusar CnpjValidationMode na seleção do alfabeto e o getter Cnpj.getRoot() na derivação, preservando os contratos do Cnpj existente.
- [X] T013 [US3] Consumo · Escrever primeiro o RED unitário do adaptador em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/RaizCnpjTest.kt` (Surefire), incluindo receptor nulo → MISSING, ambos os modos com argumento nomeado e derivação. Depois delegar em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/RaizCnpj.kt`. Exercitar `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cnpj/RaizCnpjJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/RaizCnpjJarIT.kt` nos dois JDKs para comparar a derivação, os dois modos explícitos, falhas, privacidade e regra externa.

**Checkpoint** T011–T013 com RED e GREEN registrados e história verificável de forma independente.

## Phase 6 — Polish e validação transversal

- [X] T014 Completar `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/InscricoesExemplosTest.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/InscricoesExemplosTest.kt` com seleção explícita de espécie, CNO/CEI com texto coincidente, CAEPF e derivação da raiz nos dois modos. Demonstrar `parser().withRule(...)` em Kotlin com a API Java. Executar o módulo e conferir os exemplos preexistentes.
- [X] T015 Verificar fronteiras em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`, regras AR-4–AR-8 e dependências de runtime dos POMs. Conferir Javadoc/KDoc e atualizar `docs/arquitetura.md`, `docs/fontes.md`, `README.md` e `CHANGELOG.md` conforme o incremento.
- [X] T016 Executar os passos 1–3 de `specs/018-inscricoes-cadastrais/quickstart.md`, incluindo verificação em JDKs 8/21, JARs e exemplos, JaCoCo ≥90% linhas e ≥85% branches por módulo publicado, DocLint 8/21, Dokka e PIT no JDK 21, ArchUnit e bytecode 52. Registrar java.version, codeSource e score PIT e conferir o piso efetivo do POM da base integrada.
- [X] T017 Executar o passo 4 de `specs/018-inscricoes-cadastrais/quickstart.md`. Usar somente a release `v0.3.0` (`ce84367ebafb22d0b75b4d76978d3bb16efb791a`) como base. Comparar os dois JARs por japicmp no JDK 21. Nos JDKs 8 e 21, recompilar consumidores Java/Kotlin antigos com os JARs candidatos e executar binários antigos contra a release e o candidato com equivalência observável.
- [X] T018 Completar o relatório `specs/018-inscricoes-cadastrais/analysis.md` com cobertura de requisitos, resultados reais, rastreio por JDK, versões, revisão independente e evidência da comparação.

## Dependencies & Execution Order

- Setup → Foundation → US1 → US2 → US3 → Polish.
- Dependência funcional · Nenhuma.
- Encerrar o ciclo RED/GREEN e confirmar testes cumulativos de uma história antes da próxima. Montar os JARs faz parte do checkpoint de aceitação; a matriz completa roda ao final.

## Parallel Example

O desenho dos fragmentos Java e Kotlin no módulo de exemplos pode ser dividido entre autores após estabilizar o contrato da história. Os arquivos e runners de cada linguagem são independentes.

## Implementation Strategy

Entregar primeiro US1 como recorte funcional e acrescentar histórias na ordem declarada. Validar a análise de consistência e os pareceres independentes antes de iniciar a implementação. Os gates executados ficam associados ao commit candidato.
