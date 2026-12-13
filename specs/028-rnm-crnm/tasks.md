# Tasks — RNM e CRNM

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md) e [quickstart](quickstart.md).

**Formato** `[ID] [P?] [US?] Descrição`. As atividades ficam para a implementação autorizada.

## Phase 1 — Setup

- [ ] T001 Confirmar a entrega de `VigenciaData` da [Spec 022](../022-vigencias/contracts/api.md) em `origin/develop` antes de começar a implementação da 028. Conferir `fechada`, `semFim`, `contem`, limites e mensagens acordados. Abrir checkout limpo sobre essa base, sem classes ou fontes do protótipo. Registrar base e SHA-256 do protótipo em `analysis.md`.
- [ ] T002 Conferir JDK 8 e 21, Maven Wrapper, Failsafe, japicmp 0.26.1 e a tag v0.3.0 em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, ancestral de `origin/develop`. Em cada invariante, registrar RED, a causa esperada, o GREEN mínimo e a refatoração. Falha de compilação documenta símbolo novo, seguida pelo RED de comportamento com o mínimo compilável. Se um contrato já satisfizer o comportamento, demonstrar que o teste detecta uma violação em checkout isolado.

## Phase 2 — Foundational

- [ ] T003 Registrar vetores sintéticos em `brasil4j-core/src/test/resources/028-rnm-crnm` e os dados da simulação institucional em `brasil4j-exemplos/src/test/resources/028-rnm-crnm`. Vincular E028-1 a E028-4 e os usos públicos da UEM em `docs/fontes.md` com os próximos IDs livres, edição, localizador e alcance.
- [ ] T004 Montar a v0.3.0 em checkout isolado nos dois JDKs. Caracterizar CPF, CNPJ, NIS e composição usando `Compat028Java.java` e `Compat028Kotlin.kt` em `work/028-evidence/compatibilidade`. Registrar classpaths e hashes da base. Ativar nesta fase o Failsafe herdado em `brasil4j-exemplos/pom.xml` caso ainda não esteja ativo. Os JarITs de contrato permanecem no core e no adaptador.

## Phase 3 — US1 · Interpretar o RNM (P1)

**Teste independente** Formas impressa e compacta dão o mesmo valor com zeros e sufixo preservados. FR-001, FR-002, FR-005, FR-006. SC-001, SC-002, SC-004, SC-005.

- [ ] T005 [US1] Gramática · Em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/rnm/RnmTest.java` e `RnmCrnmJarIT.java` no mesmo pacote, executar RED/GREEN por grupo. Cobrir sufixo letra e dígito, nulo/vazio, tamanho incorreto, hífen extra, fora da posição ou Unicode, outro separador, caixa baixa em cada letra, prefixo ou sufixo acentuados, dígitos Unicode no bloco e no sufixo, travessão, espaço e quebra de linha final. Cobrir os casos aplicáveis nas formas compacta e impressa. Conferir `INVALID_FORMAT` e `MISSING` sem código. Aplicar `DocumentParserContractTest<Rnm>` em `RnmParserContractTest.java`. Implementação futura em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/rnm/Rnm.java`.
- [ ] T006 [US1] Apresentação e política · Em `RnmTest.java` e no JarIT Java, testar em ciclos distintos igualdade e hash entre formas, zeros e formatação explícita por `applyMask()`, `DocumentFormatter.masked()` e `canonical()`. Verificar `toString` do valor e dos resultados, `parseOrThrow` e política local após aceite, preservando a rejeição fornecida e sem chamadas para entrada ausente ou inválida.
- [ ] T007 [US1] Kotlin · Obter RED em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/rnm/RnmCrnmKotlinJarIT.kt` antes de adicionar `String?.toRnmResult()` em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/rnm/Rnms.kt`. Conferir paridade das duas formas, casos de diagnóstico e `codeSource` do tipo e da fachada.

**Checkpoint US1** T005–T007 verdes em Java e Kotlin.

## Phase 4 — US2 · Compor a validade declarada (P2)

**Teste independente** Consultar o mesmo RNM com períodos ausente, finito e sem termo, sem derivar validade da residência. FR-003, FR-004, FR-005, FR-006. SC-003, SC-004, SC-005.

- [ ] T008 [US2] Dependência temporal · Antes de introduzir o vínculo, registrar os pacotes e a classe permitida em `.context/patterns/architecture.md` e `docs/arquitetura.md`. Acrescentar a restrição em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`. Verificar só `Crnm` → `VigenciaData` no Java, dependências do pacote limitadas a si, JDK, raiz exata de identidade e máscara e ausência de retorno. Demonstrar que uma aresta não autorizada falha em isolamento.
- [ ] T009 [US2] Credencial e privacidade · Em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/rnm/CrnmTest.java` e no JarIT Java, obter RED/GREEN separadamente para fábrica ausente e com vigência, preservação da vigência, argumentos obrigatórios nulos, igualdade/hash e marcador sem número e datas. Implementação futura em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/rnm/Crnm.java`.
- [ ] T010 [US2] Consultas · Nos testes Java, exercer `VigenciaData.contem` em referência informada. Cobrir os três estados, dia único, anterior/primeiro/último/posterior e fim máximo finito contra sem termo. Reusar a validação e a mensagem de inversão da 022. Demonstrar sensibilidade à troca entre fim ausente e vigência desconhecida.
- [ ] T011 [US2] Kotlin · Escrever os testes de consumo em `RnmCrnmKotlinJarIT.kt` antes de criar `Crnms.kt` no pacote de T007. Testar extensão com argumento omitido e nulo, período fechado e sem termo, consulta, limites e privacidade. Confirmar `codeSource` das duas fachadas e de `VigenciaData` nos JARs. Criar `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/rnm/RnmKotlinArchitectureTest.kt` com ArchUnit em escopo de teste, sob a mesma versão do core quando uma dependência for necessária. Entre as classes desse pacote, só `CrnmsKt` pode depender do tipo exato `VigenciaData`. Proibir os demais tipos de `tempo` no pacote e demonstrar que uma aresta indevida é detectada em isolamento.

**Checkpoint US2** T008–T011 verdes e cumulativas. Comprovar a dependência temporal conforme AR-10.

## Phase 5 — US3 · Preservar o documento de origem (P3)

**Teste independente** RNM/RNE para o mesmo texto permanecem semanticamente distintos. FR-003, FR-004, FR-005, FR-006. SC-003, SC-004, SC-005.

- [ ] T012 [US3] Java · Usar o Failsafe de exemplos já ativado em T004. Exigir que o relatório descubra e execute os JarITs antes do aceite do GREEN de T012 ou T013. Em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/MigracaoJavaJarIT.java`, verificar decisão pelo rótulo recebido e retenção do literal de RNE, DPRNM, tipo ausente e desconhecido. Usar os recursos sintéticos de T003.
- [ ] T013 [US3] Fronteira do consumidor · Em `MigracaoJavaJarIT.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/MigracaoKotlinJarIT.kt`, executar ciclos por grupo nas mesmas linhas. Ambos verificam retenção do tipo e literal de RNE, DPRNM, tipo desconhecido e tipo ausente, e classificação RNM/CRNM apenas por origem declarada. Verificar início isolado, fim isolado, declaração sem termo sem início, conflito entre declaração sem termo e fim, inversão, consulta no vencimento e residência indeterminada com CRNM finita. Exigir seleção explícita de `VigenciaData.semFim(inicio)` só após ler a declaração correspondente, inclusive no Kotlin. Início sem fim e sem indicação produz falha nas duas linguagens. Exercitar data textual inválida e impedir que sua causa exponha a entrada. Na rejeição, preservar o RNM e a linha com apresentação padrão oculta, sem criar uma CRNM. Manter a escolha do tipo e a montagem dos campos no exemplo.

**Checkpoint US3** Os dois exemplos executam com `codeSource` nos JARs e casos de proveniência, ausência e incoerência comprovados.

## Phase 6 — Polish e validação transversal

- [ ] T014 Confirmar a allowlist e a documentação de T008. Conferir Javadoc, KDoc, fontes e `CHANGELOG.md`. Manter o contrato de aceite normativo fora da API.
- [ ] T015 Executar os exemplos e JarITs em JDK 8 e 21 pelos artefatos Maven, sem `target/classes` no classpath da biblioteca consumida. Guardar relatórios Failsafe com execução positiva por classe nos dois JDKs.
- [ ] T016 Rodar a [matriz](quickstart.md) de `clean verify` em JDK 8 e 21, bytecode 52, JaCoCo, ArchUnit e DocLint. Rodar PIT e Dokka em JDK 21. Registrar versão real do JDK e do wrapper.
- [ ] T017 Usar `scripts/check-api-compatibility.py` com japicmp no JDK 21. Para ambos os JDKs, compilar e rodar as sondas com a base, rodar o mesmo binário com o par candidato e só depois recompilar e executar com o candidato. Registrar código integral, comandos, hashes, classpaths e resultados. Reconfirmar a última release estável e repetir também contra ela se superior à v0.3.0.
- [ ] T018 Rastrear FR/SC e registrar RED/GREEN, resultados da matriz, evidência de proveniência e revisão independente do diff em `specs/028-rnm-crnm/analysis.md`.

## Dependencies & Execution Order

Entrega da 022 → T001–T004 → US1 → US2 → US3 → T014–T018. Fechar cada grupo RED/GREEN e seu checkpoint antes do grupo seguinte. Executar ambos os exemplos no gate final.

## Implementation Strategy

Entregar o RNM estrutural e sua composição de formato. Em seguida compor a CRNM pela 022. Os exemplos mostram como a aplicação trata cada rótulo, guarda a origem e consulta a validade declarada com referência explícita.
