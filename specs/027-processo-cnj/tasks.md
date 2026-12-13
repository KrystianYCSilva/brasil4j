# Tasks — Número de processo CNJ

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md) e [quickstart](quickstart.md).

**Formato** `[ID] [P?] [US?] Descrição`. Tarefas da implementação futura.

## Phase 1 — Setup

- [ ] T001 Preparar checkout limpo sobre `origin/develop` com a documentação aprovada, sem fontes ou classes dos protótipos preservados. Registrar base e hashes em `analysis.md`. Para cada invariante, registrar RED → GREEN → refatoração e o motivo exato do RED. Se a API não existir, registrar primeiro a falha de compilação e obter a falha comportamental com o contrato mínimo compilável.
- [ ] T002 Confirmar JDK 8 e 21, Maven Wrapper, Failsafe, PIT e japicmp 0.26.1. Fixar o SHA da tag `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a` e verificar sua ancestralidade em `origin/develop`.

## Phase 2 — Foundational

- [ ] T003 Fixar os vetores da pesquisa em `brasil4j-core/src/test/resources/027-processo-cnj`. Criar os quatro fragmentos de controle em `brasil4j-exemplos/src/test/resources/027-processo-cnj`, com as origens 1, 2, 3 e 9 e as referências sintéticas documentadas. Incluir a data declarada nos trechos judiciais e parâmetros sintéticos de controle para máscara, DV inválido, ausência de referência e ausência de origem. Cobrir 19/21 posições na via judicial e, na origem 2, campo ausente, 14/16 posições e dígitos Unicode. Registrar edição, localização e fronteiras das fontes E027-1 a E027-4, ocupando os próximos identificadores livres em `docs/fontes.md`.
- [ ] T004 Empacotar a tag isolada nos dois JDKs e caracterizar a API existente por `Compat027Java.java` e `Compat027Kotlin.kt` em `work/027-evidence/compatibilidade`. Registrar hashes e classpath da base.

## Phase 3 — US1 · Interpretar com DV (P1)

**Teste independente** A leitura de dois números em forma compacta e mascarada conserva os DVs de larguras fixas. FR-001, FR-002, FR-004. SC-001, SC-002, SC-005.

### Ciclos TDD

- [ ] T005 [US1] Ausência e gramática · Escrever RED em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cnj/NumeroProcessoCnjTest.java` e `NumeroProcessoCnjJarIT.java` no mesmo pacote antes de `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cnj/NumeroProcessoCnj.java`. Executar ciclos separados para nulo/vazio e formato. Cobrir 19 e 21 dígitos, pontuação parcial ou deslocada, sinais, supressão de zeros, dígitos Unicode, espaços e quebra final. Reusar `DocumentParserContractTest<NumeroProcessoCnj>` em `NumeroProcessoCnjParserContractTest.java`. Verificar a rejeição de formato antes do DV.
- [ ] T006 [US1] DV exato · Nos mesmos testes, obter RED → GREEN → refatoração para canônico aceito com DVs `08` e `90`, DV divergente, posições originais e o bloco de cálculo maior que `Long.MAX_VALUE`. Cobrir `98/01`, `02/99` e `97/00` como combinações de mesma classe de resto, com só o primeiro DV de cada par aceito. Usar um oráculo independente dos detalhes da regra do core e registrar sensibilidade a troca por uma verificação só de resto 1. Reexecutar ambas as apresentações válidas e conferir a categoria `INVALID_CHECK_DIGITS` sem código.
- [ ] T007 [US1] Kotlin · Escrever os testes de consumo em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/cnj/NumeroProcessoCnjKotlinJarIT.kt` em RED antes de adicionar a extensão em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/cnj/NumerosProcessoCnj.kt`. Conferir a paridade de decisões e a origem dos tipos via `codeSource` nos dois JarITs.
- [ ] T008 [US1] Arquitetura · Acrescentar a restrição em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java` junto do pacote. Permitir próprio pacote, JDK, raiz exata de identidade e máscara. Bloquear dependência de retorno e demonstrar em isolamento que uma aresta proibida acusa falha.

**Checkpoint US1** T005–T008 verdes, com RED/GREEN por grupo e JarITs de ambas as linguagens.

## Phase 4 — US2 · Expor campos e apresentação (P2)

**Teste independente** Conferir os seis campos, a apresentação explícita e os diagnósticos sem o identificador. FR-003, FR-004. SC-004, SC-005.

### Ciclos TDD

- [ ] T009 [US2] Campos · Em `NumeroProcessoCnjTest.java` e nos JarITs de T005 e T007, obter RED e GREEN para os seis getters, com posições, larguras e zeros preservados. Testar igualdade/hash entre as representações compacta e mascarada.
- [ ] T010 [US2] Formatação · Executar RED → GREEN → refatoração para `applyMask()`, ida e volta, `DocumentFormatter.masked()` e `canonical()`. Em `NumeroProcessoCnjTest.java` e nos dois JarITs, conferir ocultação no valor e no resultado, inclusive resultado inválido, e a mensagem de `parseOrThrow`. Em contratos herdados que já passam, registrar sensibilidade a uma alteração controlada em isolamento.
- [ ] T011 [US2] Composição · Em `NumeroProcessoCnjTest.java` exercitar `withRule` com uma política sintética de segmento. Confirmar sucesso e rejeição com código simbólico, ausência de chamada para erro gramatical ou DV e preservação do resultado nativo. Registrar prova de sensibilidade caso o contrato compartilhado já satisfaça a invariante. Executar JarITs cumulativos Java e Kotlin.

**Checkpoint US2** T009–T011 e as histórias anteriores verdes.

## Phase 5 — US3 · Diferenciar as origens do S-2500 (P3)

**Teste independente** Usar os quatro trechos para encaminhar referências judiciais, de conciliação e de origem desconhecida. FR-005. SC-003.

### Ciclos TDD dos exemplos

- [ ] T012 [US3] Java · Primeiro, ativar o Failsafe herdado em `brasil4j-exemplos/pom.xml` e confirmar a descoberta da classe no relatório antes de aceitar qualquer RED/GREEN de T012/T013. Escrever e validar por ciclos os exemplos em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/S2500CnjJavaJarIT.java`. Ler os quatro fragmentos de T003. Testar as origens 1 e 3 com entrada compacta e segmento pertinente. Conferir individualmente os seis campos e a máscara completa para ambas. Para ambas, exercitar máscara e larguras inválidas rejeitadas antes do parser, referência ausente e DV inválido em 20 dígitos. Preservar os zeros no fluxo de origem 2. Testar ausência, larguras 14/16 e Unicode sem chamar o parser CNJ. Exercitar origem ausente e desconhecida sem chamar o parser. Testar em controle a rejeição CNJ da referência de 15 dígitos.
- [ ] T013 [US3] Kotlin · Repetir as decisões em `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/S2500CnjKotlinJarIT.kt`, usando os mesmos recursos. Reutilizar os quatro fragmentos de T003 e executar todos os controles negativos em ambas as linguagens. Conferir os seis campos e a máscara para 1 e 3. Os JarITs carregam as fixtures como recursos do módulo de exemplos. Manter o roteamento de S-2500 no código de teste dos consumidores.

**Checkpoint US3** T012 e T013 verdes com quatro referências e nenhum domínio eSocial na biblioteca.

## Phase 6 — Polish e validação transversal

- [ ] T014 Em JDK 8 e 21, usar o Failsafe ativado em T012 para executar `S2500CnjJavaJarIT` e `S2500CnjKotlinJarIT` com os quatro fragmentos e todos os controles. A origem de `NumeroProcessoCnj` e da fachada Kotlin, por `codeSource`, deve apontar para os JARs do reator. Registrar encaminhamento, DV, campos e preservação. Em cada JDK, guardar a contagem efetiva de testes por classe nos relatórios do Failsafe. Uma classe ausente, ignorada ou sem testes executados deixa o gate pendente.
- [ ] T015 Atualizar `docs/fontes.md`, `.context/patterns/architecture.md`, `docs/arquitetura.md`, `CHANGELOG.md` e Javadoc/KDoc dos contratos. Conferir a regra de arquitetura de T008.
- [ ] T016 Rodar a matriz do [quickstart](quickstart.md) com `clean verify`, exemplos e JarITs em JDK 8 e 21. Registrar bytecode 52, JaCoCo, ArchUnit, DocLint nos dois JDKs e PIT e Dokka em JDK 21.
- [ ] T017 Reexecutar as sondas e comparar os dois artefatos com a tag fixa através de `scripts/check-api-compatibility.py` no JDK 21. Em JDK 8 e 21, compilar as sondas com a base, executar na base, executar o mesmo binário com o par candidato e só depois recompilar e executar com o candidato. Registrar em `analysis.md` o código integral das sondas, seus hashes, comandos para cada JDK, classpaths e resultados equivalentes. Se aplicável, repetir também contra a release estável mais recente.
- [ ] T018 Registrar FR/SC, ciclos RED/GREEN, evidências de consumo e revisão independente do diff candidato em `specs/027-processo-cnj/analysis.md`.

## Dependencies & Execution Order

T001–T004 → US1 → US2 → US3 → T014–T018. Obter GREEN por invariante antes de abrir o RED do grupo seguinte. Os dois exemplos podem avançar em paralelo após US2. A matriz de release aguarda exemplos e arquitetura.

## Implementation Strategy

Entregar primeiro a identidade documental com o DV correto. Acrescentar saídas explícitas e, só então, exercitar a aplicação pelos exemplos Java e Kotlin.
