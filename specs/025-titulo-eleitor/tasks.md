# Tasks — Título de eleitor

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md) e [quickstart](quickstart.md).

**Formato** `[ID] [P?] [US?] Descrição`. As atividades abaixo estão programadas para a fase de implementação.

## Phase 1 — Setup

- [ ] T001 Criar o checkout de implementação sobre `origin/develop` com a documentação aprovada. Registrar a origem e os hashes dos protótipos preservados fora dele em `specs/025-titulo-eleitor/analysis.md`. Antes de cada mudança observável, obter RED no último GREEN pertinente, sem protótipos no classpath. Registrar o teste, a falha esperada e o erro observado. Quando o símbolo ainda não existe, registrar o erro de compilação do consumidor, depois confirmar falha do comportamento com o contrato mínimo compilável.
- [ ] T002 Conferir Maven Wrapper, JDK 8 e 21, configurações de Surefire, Failsafe e JaCoCo nos POMs e localização do japicmp 0.26.1. Confirmar em `analysis.md` que a tag v0.3.0 resolve para `ce84367ebafb22d0b75b4d76978d3bb16efb791a` e é ancestral de `origin/develop`.

## Phase 2 — Foundational

- [ ] T003 Fixar os vetores sintéticos e suas referências em `brasil4j-core/src/test/resources/025-titulo-eleitor`. Incluir vetores de aceitação estrutural, dados malformados e o caso de política. Reservar os próximos identificadores livres de `docs/fontes.md` na base efetiva. Registrar TSE, UEM e Sisen com edição e alcance e registrar a redação compilada e a vigência da norma eleitoral, distinguindo a norma do perfil da biblioteca.
- [ ] T004 Preparar `Compat025Java.java` e `Compat025Kotlin.kt` em `work/025-evidence/compatibilidade` e documentar comandos em `specs/025-titulo-eleitor/analysis.md`. Caracterizar CPF, CNPJ, NIS e composição de documentos pelos JARs publicados antes de usar o candidato para comparação.

## Phase 3 — US1 · Interpretar a inscrição (P1)

**Teste independente** Ler as partes do título sintético, incluindo Exterior, e conferir gramática, ausência e privacidade. FR-001, FR-002, FR-005 e FR-006. SC-001, SC-003 e SC-004.

### Testes TDD

- [ ] T005 [US1] RED · Em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/eleitoral/TituloEleitorTest.java`, testar cada largura de 5 a 12, rejeitar 4 e 13, percorrer os códigos de 00 a 99 com exatamente 28 aceites, conservar sequência com zeros, inclusive apenas zeros, e preservar os verificadores informados. Aplicar `DocumentParserContractTest<TituloEleitor>` em `TituloEleitorParserContractTest.java`, no mesmo pacote. Testar nulo, vazio, entrada só com espaços, quebra de linha ao fim de inscrição válida, sinais, separador, letra, dígitos árabe-índicos e caracteres suplementares. Verificar categorias sem código, igualdade/hash e ocultação no valor, no resultado e em `parseOrThrow`.
- [ ] T006 [US1] RED · Criar os casos equivalentes pelos JARs em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/eleitoral/TituloEleitorJarIT.java` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade/eleitoral/TituloEleitorKotlinJarIT.kt`. Conferir o parser Java e a extensão nullable Kotlin com aceites e rejeições. Confirmar origem real dos tipos com `codeSource`.

### Implementação planejada

- [ ] T007 [US1] GREEN/REFACTOR · Entregar `brasil4j-core/src/main/java/io/github/brasil4j/identidade/eleitoral/TituloEleitor.java` e `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/eleitoral/TitulosEleitorais.kt` para satisfazer T005 e T006. Registrar os ciclos menores por grupo de invariantes, com o teste focal e o retorno a GREEN para cada grupo.

**Checkpoint US1** T005–T007 e JarITs da história no JDK de desenvolvimento verdes. Continuar depois de registrar os RED/GREEN de cada grupo.

## Phase 4 — US2 · Apresentar largura fixa (P2)

**Teste independente** Formatar uma entrada curta e outra de largura máxima e conferir colisão da saída fixa. FR-002, FR-003 e FR-006. SC-002 e SC-004.

### Testes TDD

- [ ] T008 [US2] RED · Acrescentar ao `TituloEleitorTest.java` casos de apresentação para todas as larguras de 5 a 12. Verificar zeros à esquerda da sequência, sufixo intacto, objeto imutável, preservação do literal, campo de 12 posições estável e a diferença de igualdade entre `0072891` e `000000072891`.
- [ ] T009 [US2] RED · Ampliar os dois JarITs de T006 com formato literal, formato fixo pela referência de método Java e pela chamada Kotlin e com o caso de igualdade. Conferir a composição da referência Java com `DocumentFormatter<TituloEleitor>`.

### Implementação planejada

- [ ] T010 [US2] GREEN/REFACTOR · Acrescentar `formatar12()` ao valor de T007. Executar os testes de T008 e T009 e as regressões da US1. Registrar se o resultado fixo permanece o mesmo ao reinterpretar a saída de 12 posições.

**Checkpoint US2** T008–T010 e JarITs cumulativos verdes. Registrar o RED e o GREEN do comportamento.

## Phase 5 — US3 · Compor regra do consumidor (P3)

**Teste independente** Decorar o parser com a regra sintética, conferir aceitação e recusa e contar invocações em entradas ausentes e malformadas. FR-004, FR-005 e FR-006. SC-003 e SC-004.

### Testes TDD e confirmação de reuso

- [ ] T011 [US3] Em `TituloEleitorTest.java`, acrescentar um teste de integração com `ValidationRule`. Contar uma execução por parse aceito, zero para ausência e formato inválido, preservar `POLICY` e `REGRA_EXEMPLO`, testar ordem e curto-circuito com duas regras, manter o parser original e confirmar que o diagnóstico genérico não contém o número.
- [ ] T012 [US3] Cobrir a mesma composição e categorias nos JarITs de T006. Se a regra existente já satisfaz o teste, registrar como evidência de reuso e demonstrar sensibilidade do teste com alteração controlada do arranjo, em isolamento. Havendo lacuna no comportamento novo, registrar RED e aplicar apenas o GREEN necessário no ponto de extensão do título.

**Checkpoint US3** T011–T012 verdes com evidência de reuso ou RED/GREEN. Executar os JarITs cumulativos.

## Phase 6 — Polish e validação transversal

- [ ] T013 [P] Criar `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/TituloEleitorExemplosTest.java` com a leitura, a política e o campo fixo do quickstart.
- [ ] T014 [P] Criar `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/TituloEleitorKotlinExemplosTest.kt` com o mesmo cenário.
- [ ] T015 Acrescentar a restrição do pacote eleitoral em `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java`, incluindo a ausência de dependência inversa do pacote raiz de identidade. Registrar a regra em `.context/patterns/architecture.md` e `docs/arquitetura.md`. Conferir Javadoc/KDoc e atualizar `CHANGELOG.md` e `docs/fontes.md`.
- [ ] T016 Executar a matriz do [quickstart](quickstart.md) em JDK 8 e 21 com `clean verify`, exemplos, JarITs, ArchUnit, bytecode 52, JaCoCo e DocLint. Executar PIT e Dokka em JDK 21. Registrar comandos, contagens e artefatos.
- [ ] T017 Executar a comparação com a v0.3.0 fixada em T002. Comparar os dois artefatos por japicmp no JDK 21 com `scripts/check-api-compatibility.py`. Nos JDKs 8 e 21, recompilar os consumidores, executar os binários antigos com ambos os pares de JARs e comparar os resultados das sondas de T004.
- [ ] T018 Atualizar `specs/025-titulo-eleitor/analysis.md` com a matriz de requisitos, evidências de execução e revisão independente do diff candidato.

## Dependencies & Execution Order

- **Fases** · T001–T004 → US1 → US2 → US3 → T013–T018. Não há dependência funcional de outra spec.
- **Dentro de uma história** · Cada teste RED precede a atualização necessária em seu ciclo. O teste de consumo é escrito antes do adaptador que ele cobre. Encerrar checkpoints na ordem indicada.
- **Paralelismo** · T013 e T014 podem prosseguir em paralelo após a US3. A validação da release depende dos dois exemplos e do ArchUnit.

## Implementation Strategy

A US1 é o primeiro recorte entregável. Acrescentar apresentação fixa e composição de regra com a validação cumulativa de cada contrato. Associar as evidências finais dos três casos e dos gates ao mesmo commit candidato.
