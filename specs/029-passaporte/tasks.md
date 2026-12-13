# Tasks — Passaporte brasileiro comum

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md) e [quickstart](quickstart.md).

**Formato** `[ID] [P?] [US?] Descrição`. Atividades reservadas à implementação autorizada.

## Phase 1 — Setup

- [ ] T001 Confirmar a entrega de `VigenciaData` da [022](../022-vigencias/contracts/api.md) em `origin/develop` antes de começar a implementação. Confirmar a API de `Pais` da [016](../016-paises/contracts/api.md) para a US3. Abrir checkout limpo, afastado do protótipo, e registrar o SHA-256 preservado em `analysis.md`.
- [ ] T002 Conferir JDK 8 e 21, Maven Wrapper, Failsafe, japicmp 0.26.1 e a tag v0.3.0 em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, ancestral de `origin/develop`. Registrar RED, falha esperada e observada, GREEN mínimo e refatoração por invariante. Para API inexistente, registrar erro de compilação e obter RED comportamental com o mínimo compilável. Quando já satisfeito pelo reuso, comprovar sensibilidade a uma violação em isolamento.

## Phase 2 — Foundational

- [ ] T003 Fixar vetores sintéticos em `brasil4j-core/src/test/resources/029-passaporte` e os dados de consumo em `brasil4j-exemplos/src/test/resources/029-passaporte`. Rastrear E029-1 a E029-4 em `docs/fontes.md` com edição, escopo e localizador. Manter o campo do Censo separado dos metadados suplementares.
- [ ] T004 Empacotar a tag nos dois JDKs em checkout isolado e preparar `Compat029Java.java` e `Compat029Kotlin.kt` em `work/029-evidence/compatibilidade` para caracterizar CPF, CNPJ, NIS e composição publicada. Guardar hashes e classpath da base. Habilitar nesta fase o Failsafe herdado em `brasil4j-exemplos/pom.xml` caso ainda não esteja ativo.

## Phase 3 — US1 · Interpretar o número (P1)

**Teste independente** Ler o número completo, preservar zeros e distinguir falha de apresentação e ausência. FR-001, FR-004, FR-005, FR-006. SC-001, SC-004, SC-005.

- [ ] T005 [US1] Gramática · Em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/passaporte/NumeroPassaporteTest.java` e `PassaporteJarIT.java` no mesmo pacote, executar RED/GREEN por grupo para `AB001234`, `AA000000`, nulo/vazio, larguras 7/9, `12001234` no slot de letras, `ABC01234` no slot de dígitos, oito espaços, quebra final, sinal, minúsculas, acentos, separador, letra cirílica visualmente igual a A e dígitos Unicode. Conferir `MISSING` e `INVALID_FORMAT` sem código. Aplicar `DocumentParserContractTest<NumeroPassaporte>` em `NumeroPassaporteParserContractTest.java`. Implementação futura em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/passaporte/NumeroPassaporte.java`.
- [ ] T006 [US1] Valor e composição · Nos mesmos testes, obter RED/GREEN por grupo para canônico, série, seis algarismos, igualdade/hash e formatação explícita. Testar privacidade de `toString`, resultado e `parseOrThrow`. Compor critério sintético por `withRule` após aceite. Conferir propagação de rejeição e código, sem invocação sobre entrada ausente ou inválida.
- [ ] T007 [US1] Kotlin · Em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/passaporte/PassaporteKotlinJarIT.kt`, obter RED para a extensão antes de criá-la em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/passaporte/NumerosPassaporte.kt`. Conferir paridade de decisão, partes, apresentação e diagnóstico e `codeSource` do tipo e da fachada.

**Checkpoint US1** T005–T007 comprovadas pelos JarITs das duas linguagens.

## Phase 4 — US2 · Conservar a validade declarada (P2)

**Teste independente** Comparar validade desconhecida e período fechado, incluindo os dias de fronteira. FR-002, FR-005, FR-006. SC-002, SC-004, SC-005.

- [ ] T008 [US2] Arquitetura · Registrar a aresta permitida em `.context/patterns/architecture.md` e `docs/arquitetura.md` antes de introduzir a dependência. Em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`, restringir `identidade.passaporte` a si, JDK, raiz exata de identidade e máscara. Permitir apenas `Passaporte` → tipo exato `VigenciaData`. Proibir acoplamento com geografia e dependências de retorno. Provar que uma aresta indevida falha em isolamento.
- [ ] T009 [US2] Credencial · Em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/passaporte/PassaporteTest.java` e `PassaporteJarIT.java`, executar ciclos para as duas fábricas, preservação do mesmo período, igualdade/hash e marcador padrão sem datas ou número. Testar argumentos Java nulos, período sem termo rejeitado e ausência expressa pela fábrica de um argumento. Implementação futura em `Passaporte.java` ao lado de `NumeroPassaporte.java`.
- [ ] T010 [US2] Consulta · Nos testes Java, verificar consulta ausente com dados totalmente desconhecidos em todas as referências e, quando houver período, antes/no/depois das fronteiras, início e fim inclusivos, dia único e `LocalDate.MAX` finito. Exercitar a rejeição de inversão pela 022. Aplicar um vencimento declarado inferior a dez anos sem calcular um prazo.
- [ ] T011 [US2] Kotlin · Em `PassaporteKotlinJarIT.kt`, escrever testes das extensões antes de criar `Passaportes.kt` no pacote de T007. Cobrir argumento omitido/nulo, período presente e sem termo rejeitado, consulta e ocultação. Conferir `codeSource` da fachada e de `VigenciaData`. Em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/passaporte/PassaporteKotlinArchitectureTest.kt`, usar ArchUnit de escopo teste para restringir, nesse pacote, a dependência de `tempo` à aresta `PassaportesKt` → `VigenciaData` e vedar `Pais`. Confirmar sensibilidade com uma aresta indevida em isolamento.

**Checkpoint US2** T008–T011 comprovadas e cumulativas com a US1.

## Phase 5 — US3 · Interpretar pela procedência (P3)

**Teste independente** O número idêntico pode seguir fluxos diferentes conforme tipo, categoria e emissor declarados. FR-002, FR-003, FR-004, FR-005, FR-006. SC-002, SC-003, SC-004, SC-005.

- [ ] T012 [US3] Java · Confirmar a entrega de `Pais` em `origin/develop`. Com o Failsafe de T004, executar `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/PassaporteCensoJavaJarIT.java`. Testar os seis casos de T003. Conferir `Pais.fromIsoAlfa2` somente sobre o emissor declarado. Parametrizar ausência individual de tipo, categoria e emissor, emissor desconhecido ou malformado e país de origem da pessoa diferente do emissor. Verificar os cinco desfechos e a precedência dos rótulos do quickstart, incluindo identidade sem categoria e rótulos em caixa diferente. Para número BR comum ausente ou inválido, manter a categoria do parser e conservar o literal sem exposição.
- [ ] T013 [US3] Kotlin e montagem · Repetir os mesmos casos em `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/PassaporteCensoKotlinJarIT.kt`. Nos dois exemplos, exercitar ausência completa, limite isolado, intervalo invertido, sem termo declarado com e sem limites e erro de data textual. Testar número e datas inválidos simultaneamente, com precedência da falha do número e nenhuma avaliação das datas. Testar datas inválidas fora do perfil, sem avaliação ou mudança no encaminhamento. Preservar a linha e o número tipado quando disponível sem criar credencial para datas inválidas. Testar `toString()` da linha e dos resultados do exemplo para origens aceitas, fora do perfil e rejeitadas. A causa de parsing textual fica fora do diagnóstico. Confirmar por relatório Failsafe a execução efetiva antes do GREEN de T012/T013.

**Checkpoint US3** Mesmos cenários em Java e Kotlin, com regra de encaminhamento apenas no exemplo.

## Phase 6 — Polish e validação transversal

- [ ] T014 Conferir a documentação de T008, Javadoc/KDoc, rastreio em `docs/fontes.md` e `CHANGELOG.md`. Confirmar que o exemplo usa somente as APIs públicas e que nenhuma dependência para `Pais` entrou no core.
- [ ] T015 Em JDK 8 e 21, compilar e executar os consumidores contra os JARs do reator, sem usar `target/classes` da biblioteca. Exigir contagens positivas por classe nos relatórios Failsafe de core, Kotlin e exemplos. Conferir `codeSource` de números, credencial, vigência, fachadas e `Pais` no exemplo.
- [ ] T016 Rodar a matriz do [quickstart](quickstart.md) com `clean verify`, bytecode 52, JaCoCo, ArchUnit e DocLint em JDK 8 e 21, além de PIT e Dokka em JDK 21. Registrar versão real do JDK, wrapper e saídas.
- [ ] T017 Usar `scripts/check-api-compatibility.py` com japicmp em JDK 21. Em cada JDK, compilar e executar as sondas com a base, executar os mesmos binários com os JARs candidatos e só então recompilar e executar com o candidato. Registrar código integral, comandos, hashes, classpaths e resultados. Se a última tag de release estável for diferente da v0.3.0, empacotá-la nos dois JDKs, compará-la também por japicmp no JDK 21 e repetir as sondas binárias, de fonte e comportamento em ambos os JDKs.
- [ ] T018 Rastrear FR/SC e registrar RED/GREEN, resultados da matriz, proveniência e revisão independente do diff em `specs/029-passaporte/analysis.md`.

## Dependencies & Execution Order

Entrega da 022 → T001–T004 → US1 → US2. A US3 depende também da 016. Concluir T012/T013 antes das verificações T014–T018. Os exemplos podem avançar em paralelo com a mesma matriz de testes e descoberta confirmada.

## Implementation Strategy

Conferir o formato do número e sua composição com regras. Depois compor a credencial usando o contrato temporal. Os exemplos demonstram como escolher um parser, preservar o literal e manter a decisão de aceitação com o consumidor.
