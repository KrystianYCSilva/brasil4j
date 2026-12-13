# Tasks — Município e CEP

**Entradas** [spec](spec.md), [plan](plan.md), [pesquisa](research.md), [modelo](data-model.md), [contrato](contracts/api.md) e [quickstart](quickstart.md).

**Formato** `[ID] [P?] [US?] Descrição`. Atividades de implementação futura.

## Phase 1 — Setup

- [ ] T001 Confirmar que o checkout limpo usa `origin/develop` com a 030 documental aprovada. Preservar os protótipos da 015 antiga em sua worktree. Validar wrapper, JDK 8/21 e histórico da tag `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, ancestral da base. Registrar no [relatório](analysis.md).
- [ ] T002 Em cada invariante, obter RED no último GREEN pertinente, registrar a falha esperada e observada, obter GREEN e refatorar com a suíte verde. Falha de compilação identifica símbolo novo. Assim que a API mínima compilar, obter a falha do comportamento. Para reuso que já atende ao caso, demonstrar sensibilidade a alteração controlada em checkout isolado.

## Phase 2 — Foundational

- [ ] T003 Confirmar os vetores do IBGE e dos Correios e o blob Unicode 15.1 em [pesquisa](research.md). Preparar os dados sintéticos dos consumidores em `brasil4j-exemplos/src/test/resources/030-municipio-cep`. Habilitar, se necessário, Failsafe herdado em `brasil4j-exemplos/pom.xml` antes dos ciclos dos exemplos.
- [ ] T004 Empacotar a tag v0.3.0 em checkout isolado, nos dois JDKs. Caracterizar `CodigoMunicipio`, `Uf` e máscara com `Compat030Java.java` e `Compat030Kotlin.kt`, em `work/030-evidence/compatibilidade`. Registrar hashes e classpaths da base.

## Phase 3 — US1 · Compor município (P1)

**Teste independente** Compor e inspecionar dois municípios, um com UF conhecida e outro com UF ausente. FR-001, FR-002, FR-003. SC-001, SC-004.

- [ ] T005 [US1] Construção · Em `brasil4j-core/src/test/java/io/github/brasil4j/geografia/MunicipioTest.java` e `LocalidadePostalJarIT.java` no mesmo pacote, cobrir código nulo, nome nulo, vazio e branco. Conferir todos os pontos de White_Space 15.1, incluindo NBSP, NEL e controles definidos pelo conjunto. U+001C, U+180E, U+200B e U+FEFF ficam fora do conjunto e são aceitos como nomes literais. Testar nome aceito com espaços, acento e caixa preservados. Obter os ciclos em `brasil4j-core/src/main/java/io/github/brasil4j/geografia/Municipio.java` por grupo de invariante.
- [ ] T006 [US1] Projeção e identidade · Nos mesmos testes, verificar UF derivada conhecida e ausente, preservação do código e nome e erros fixos. Cobrir igualdade/hash de classes base e subtipos de consumidor, inclusive simetria e transitividade entre dois subtipos diferentes. Comprovar que getters, igualdade, hash e apresentação padrão são finais e que o construtor protegido aplica as mesmas regras da fábrica.
- [ ] T007 [US1] Kotlin · Escrever casos em `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/geografia/LocalidadePostalJarIT.kt` antes de criar `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/geografia/Municipio.kt`. Conferir extensão, `typealias`, subtipo Kotlin construído com o código Java, conversão explícita do código Kotlin com `toJava()`, composição pela extensão e recuperação do mesmo tipo Java via `municipio.codigo`, preservação, igualdade, UF ausente/nula e `codeSource` de `MunicipioKt` e do tipo Java.

**Checkpoint US1** T005–T007 e os JarITs Java/Kotlin verdes com ordem e evidência registradas.

## Phase 4 — US2 · Ler e apresentar CEP (P1)

**Teste independente** Aceitar CEP compacto e com o hífen exato, preservar zeros e rejeitar apresentações fora do perfil. FR-004, FR-005, FR-006. SC-002, SC-003, SC-004.

- [ ] T008 [US2] Arquitetura · Registrar a ligação `geografia.Cep → mascara.DocumentMask` em `.context/patterns/architecture.md`, `docs/arquitetura.md` e `brasil4j-core/src/test/java/io/github/brasil4j/ArchitectureTest.java` antes de criar a dependência. Verificar em isolamento que outra classe de geografia ou outro tipo de máscara é rejeitado e que as demais regras de fronteira seguem válidas.
- [ ] T009 [US2] Leitura · Em `brasil4j-core/src/test/java/io/github/brasil4j/geografia/CepTest.java` e no `LocalidadePostalJarIT.java`, escrever os REDs de `tryParse` e `parse` antes do GREEN em `brasil4j-core/src/main/java/io/github/brasil4j/geografia/Cep.java`. Cobrir dois formatos aceitos, extremos de dígitos, largura, Unicode, sinal, espaços, controles, quebra final, separadores e ausência. Verificar resultado vazio ou exceção fixa sem eco da entrada.
- [ ] T010 [US2] Valor e apresentação · Executar ciclos distintos para canônico, preservação de zeros, igualdade/hash entre as duas formas, máscara por `format()` e `toString()` canônico no unitário e no JarIT Java. Abrir o JAR pelo `codeSource`.
- [ ] T011 [US2] Kotlin · Em `LocalidadePostalJarIT.kt`, escrever testes das extensões de leitura antes de criar `Cep.kt` no pacote de T007. Conferir `toCep`, `toCepOrNull`, `toJava`, `toString`, `format`, igualdade e diagnóstico. `fromJava` é `internal` e o construtor é privado. Verificar `codeSource` de `CepKt`, do wrapper `Cep` Kotlin e do valor Java.

**Checkpoint US2** T008–T011 e a US1 verdes nos JarITs.

## Phase 5 — Consumo e rastreabilidade

- [ ] T012 [P] Em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/LocalidadePostalJavaJarIT.java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/LocalidadePostalKotlinJarIT.kt`, exercitar os mesmos cenários do [quickstart](quickstart.md). Conferir `codeSource`, UF conhecida e ausente, subtipos, CEP e seus limites. Rejeitar falso GREEN quando Failsafe não descobrir ou não executar os casos.
- [ ] T013 Atualizar Javadoc/KDoc, `CHANGELOG.md`, `docs/fontes.md` com os próximos IDs livres e os dois arquivos arquiteturais de T008. Registrar alcance estrutural e proveniência de IBGE, Correios e Unicode. Para White_Space, registrar a URL estável Unicode 15.1 e o blob efetivamente conferido.
- [ ] T014 Preservar atribuição cumulativa em `brasil4j-core/src/main/resources/META-INF/NOTICE` e incluir os termos da Unicode em `brasil4j-core/src/main/resources/META-INF/licenses/Unicode-3.0.txt`. Conferir os dois recursos no JAR aberto pelo teste Java e sua referência a White_Space 15.1.

## Phase 6 — Gates

- [ ] T015 Rodar `clean verify`, JarITs, exemplos, bytecode 52, JaCoCo 90/85, ArchUnit e DocLint em JDK 8. Relatórios Surefire e Failsafe devem registrar contagem positiva por classe de consumo.
- [ ] T016 Repetir T015 em JDK 21 e rodar PIT core com piso 90% e Dokka. Guardar os relatórios de cada JDK antes de outro `clean`.
- [ ] T017 Executar japicmp com `scripts/check-api-compatibility.py` no JDK 21. Em JDK 8 e 21 compilar as sondas com a base, executar na base, executar os mesmos binários com o candidato e só então recompilar e executar no candidato. Guardar em `specs/030-municipio-cep/analysis.md` o código integral das sondas, SHA-256 dos JARs, comandos, classpaths e resultados por JDK e por base. A prova final deve ser reproduzível sem depender dos arquivos locais em `work/030-evidence/compatibilidade`. Repetir também contra tag estável diferente da v0.3.0 quando ela for a mais recente.
- [ ] T018 Rastrear requisitos e critérios, documentar os ciclos e resultados e solicitar revisão independente do diff. O gate de integração usa `.github/workflows/verify.yml`.

## Dependencies & Execution Order

T001–T004 → US1 → US2 → T012–T014 → T015–T018. Os dois exemplos podem avançar em paralelo após US2. Concluir e conferir os checkpoints antes da etapa seguinte. Os testes de contrato nos JARs pertencem aos módulos Java e Kotlin. O cenário didático fica no módulo de exemplos.

## Implementation Strategy

Entregar Município com reuso da 005 e CEP por máscara. Validar o desenho no mesmo perfil publicado e fechar a matriz de compatibilidade e licenças no commit candidato.
