# Implementation Plan — CNAE e CBO

**Branch** `feature/019-cnae-cbo` · **Spec** [spec.md](spec.md) · **Revisão** 2026-12-04

**Entrada** [PRD v0.4.0](../../docs/planejamento/v0.4.0/prd.md) (R3), [arquitetura transversal](../../docs/planejamento/v0.4.0/arquitetura.md), [mapa de integração](../../docs/planejamento/v0.4.0/mapa-integracao.md) e [pesquisa](research.md).

## Summary

Interpretar o código de subclasse CNAE no cadastro econômico, o CBO numérico de ocupação na APS e os metadados opcionais de uma entrada CNAE por edição. A 019 comprova o CNAE contínuo com um fragmento de S-1005 e a máscara impressa da edição 2.3. O exemplo fiscal integrado R3 pertence à validação de consumo da release após 017, 018, 019 e 021. Ele lê o CNAE do cadastro sintético do estabelecimento e mantém os campos próprios do MIT e do C100 em seus recortes. A extração e as regras dos leiautes pertencem ao consumidor.

A worktree usa a base `6beb8f0`, com o planejamento da 016 integrado por `develop`. A 019 é independente das APIs da 016, 017 e 022. Os protótipos existentes têm cópia local e os ciclos de TDD partem de um checkout isolado.

## Technical Context

| Área | Decisão |
|---|---|
| Plataforma | Java 8 no core, Kotlin com JVM target 1.8 e API explícita, Maven Wrapper. Bytecode 52 nos dois JARs. |
| Runtime | JDK no núcleo. O adaptador depende do núcleo e da stdlib e reaproveita os tipos Java. |
| Testes | JUnit 5, Surefire, Failsafe, ArchUnit, JaCoCo ≥90% linhas e ≥85% ramos por módulo publicado, PIT 90%, japicmp, DocLint e Dokka. |
| Consumo | Java e Kotlin pelos JARs nos JDKs 8 e 21. Exemplos no módulo de testes, com campos extraídos de fragmentos sintéticos. |
| Escopo | Validação estrutural local e determinística. Fábricas com contratos existentes, sem dependências de runtime novas. |

## Constitution Check

- [x] **I.1–I.3.** [Spec](spec.md), [contrato](contracts/api.md), [modelo](data-model.md) e [roteiro](quickstart.md) identificam o comportamento e as evidências. O desenho é revisado antes de fechar as tarefas.
- [x] **II.1–II.3.** Cada tipo é imutável e mantém seu próprio valor. A classificação entra como pacote interno ao contexto de Identidade, sobre seus contratos existentes. A aplicação escolhe o perfil e a edição.
- [x] **III.1–III.3.** TDD em checkout isolado por invariante. Registrar separadamente a falha de compilação por API ausente e o RED de uma asserção comportamental quando a API já compila. O checkpoint exige evidência do motivo esperado, GREEN e consumo empacotado nas duas linguagens e JVMs.
- [x] **IV.1–IV.6.** Matriz de gates no roteiro. Comparação binária, de fonte e de comportamento com a `v0.3.0` final, `ce84367ebafb22d0b75b4d76978d3bb16efb791a`.
- [x] **V.1–V.6.** Autoridade, edição, exemplos isolados e alcance ficam na pesquisa e serão registrados em `docs/fontes.md`. As gramáticas preservam zeros. Diagnósticos fixos omitem entradas.
- [x] **VII.1–VII.4.** Worktree própria, PR para `develop` e registro futuro no changelog conforme o fluxo da release.

### Design Quality Gate

- [x] **VI.1–VI.2.** Valores finais, responsabilidades distintas e reutilização de gramática e contrato no núcleo. Uma única regra por perfil.
- [x] **VI.3–VI.4.** `DocumentParser`, `ValidationRule` e `DocumentFormatter` permitem composição pelo consumidor. Padrões e alternativas constam das decisões.
- [x] **VI.5–VI.6.** API aditiva de Java/Kotlin, visibilidade mínima e nulabilidade explícita no [contrato](contracts/api.md).
- [x] **VI.7–VI.8.** Fronteiras verificáveis por ArchUnit, testes de comportamento e contrato compartilhado e JarITs.
- [x] **VI.9.** Claude e Agy revisaram o design e a matriz de tarefas em duas rodadas. A [análise](analysis.md) registra as decisões. T018 prevê a revisão do diff de implementação.

## Design Decisions

| Tópico | Decisão | Alternativa avaliada | Regras |
|---|---|---|---|
| Tipos e fronteira | `CodigoCnae` e `CodigoCbo` usam `AbstractDocument`; `CodigoCnae` implementa `MaskedDocument`. `Cnae` compõe `CodigoCnae` com os metadados e tem igualdade descritiva. | Uma classe genérica para todo tipo de classificação perderia a separação semântica entre códigos e metadados. | II.1, VI.1–VI.3, JA-1–JA-3 |
| Apresentação | `DocumentParsers` com um `DocumentMask` por código. O padrão `9999-9/99` serve para interpretar e aplicar a máscara CNAE. O padrão `999999` serve à leitura CBO. | Remover pontuação em toda entrada aceitaria apresentações parciais; implementar dois validadores duplicaria a gramática. | V.3, VI.2, DQ-12 |
| Preservação dos blocos compartilhados | A implementação usa o suporte já publicado a dígitos ASCII, literais e formas completas. Uma mudança futura em bloco compartilhado exige caracterização e regressão prévias de seus consumidores. | Alterar o mecanismo de máscara por causa de um padrão já suportado ampliaria o risco aos documentos publicados. | III.2, I.2, IV.4, VI.2 |
| Perfil CBO | `CodigoCbo.parser()` designa um perfil numérico contínuo estável, documentado no Javadoc e nas fontes. Extensões de leiaute que venham a ser sustentadas exigem contrato explícito próprio. | Um enum de perfis com um único modo acrescentaria API antes de existir uma segunda variante no recorte. | V.6, VI.1–VI.2, JA-8 |
| Representação padrão | Os dois códigos herdam a ocultação de `AbstractDocument`. O registro descritivo usa texto fixo porque contém metadados arbitrários de fontes do consumidor. Métodos explícitos oferecem o acesso integral. | Incluir metadados em diagnósticos e logs poderia expor texto fornecido pela aplicação. | V.4, JA-2, AD-3 |
| Composição | Fábrica estática seleciona o contrato do tipo. Decorator em `withRule` aplica a regra do consumidor após o parser. Presets de `DocumentFormatter` usam canônico ou máscara completa segundo o tipo e a chamada. | Hierarquia de validadores, modos sem variação real e catálogo embutido ampliariam a API e dificultariam distinguir regras externas. | VI.3–VI.4, DQ-16–DQ-18 |
| Edição | Os metadados de `Cnae` guardam informações literais fornecidas e a ausência por campo. Edição 2.3 fundamenta a apresentação e um vetor de fonte. | Consultar automaticamente tabelas ou inferir seção e vigência do código atribuiria regras de catálogo ao identificador. | II.2, V.2, V.5–V.6 |
| Kotlin | Extensões com receptor anulável para interpretar e extensão de composição sobre `CodigoCnae`, delegando a lógica ao core. | Wrappers Kotlin próprios acrescentariam representações paralelas. | VI.6, KA-1, KA-3–KA-4 |
| Pacotes | Java em `io.github.brasil4j.identidade.classificacao` como pacote de códigos tipados. A localização indica o reuso dos contratos de valor, parsing e apresentação da biblioteca. As classificações são referências econômicas ou ocupacionais. | Um contexto top-level chamado `classificacao` dependeria de Identidade para implementar seus contratos. | II.3, AR-4–AR-8 |
| Regra de arquitetura | No core, permitir saída de `identidade.classificacao` somente para o JDK, o próprio pacote, o pacote raiz exato `identidade` e `mascara`. Bloquear entrada a partir de qualquer outro pacote de produção do núcleo, inclusive irmãos de Identidade e demais contextos. Adaptadores e exemplos usam o contrato público. A implementação registra a decisão na arquitetura e acrescenta as duas asserções ArchUnit. | Dependências entre classificações e outros domínios no núcleo exigiriam exceção sem uso no recorte. | II.3, VI.7, AR-5, AR-6, AR-7, AR-10 |
| Licenças e fontes | Registrar os vetores isolados e versões em `docs/fontes.md`. Catálogos e edição vêm da aplicação. Os exemplos usam somente os campos relevantes. | Distribuir tabelas integrais exigiria escopo e procedência de reuso próprios. | V.1–V.6, AD-5 |

A fase 0 registra fontes e decisões em [research.md](research.md). A fase 1 fixa [modelo](data-model.md), [contrato](contracts/api.md) e [roteiro](quickstart.md). O desenho mantém a fronteira de Identidade prevista em II.3 e o alcance das fontes descrito em V.5.

### Estratégia de testes

| Requisitos e critérios | Unitários e RED planejados | Consumo pelos JARs/exemplos |
|---|---|---|
| FR-001/002/005/006, SC-001/004 | `CodigoCnaeTest` estende o contrato de `DocumentParser` e exerce o valor como `MaskedDocument`. Conferir igualdade e hash, as duas apresentações, round-trip, `0000-0/00` e zeros iniciais. Asserir nulo/vazio como `MISSING` e só espaços como `INVALID_FORMAT`. Recusar Unicode nos dígitos e nos literais, pontuação parcial ou deslocada e espaço ou quebra de linha nas bordas. Asserir `DocumentFormatter.canonical()`, `DocumentFormatter.masked()` e mensagem exata de `parseOrThrow`, com diagnósticos sem entrada. | Java e Kotlin extraem `cnaePrep`, comparam as duas formas e exibem a máscara explicitamente. |
| FR-003/005/006, SC-002/004 | `CodigoCboTest` estende o contrato de parser e exerce `Document` via `DocumentFormatter.canonical()`. Cobrir `225142`, `012345`, `000000`, larguras 5/7, Unicode na largura exata, `2231F8`, hífen, nulo/vazio/branco e espaço/quebra de linha nas bordas. Conferir mensagens exatas de `parseOrThrow`. Para ambos os códigos, testar regra nula e as contagens 1/0 em entrada válida/inválida, com categoria `POLICY` e sigilo. | Java e Kotlin leem o código do profissional na APS e recusam a forma pontuada com `INVALID_FORMAT`. |
| FR-004, SC-003 | `CnaeTest` cobre as oito combinações, equivalência de ausências por nulo/vazio/U+0020 em cada campo, preservação de TAB/LF/NBSP, `" A "` e distinção de `"2.3"` e `"2.3 "`. Asserir igualdade por valor, desigualdade ao mudar cada campo e contra outro tipo ou nulo, hash coerente para iguais, NPE com mensagem exata para código nulo e sigilo do canônico, máscara e metadados em `toString()`. | Java e Kotlin compõem o registro e observam as mesmas ausências e metadados da edição. |
| Gates de plataforma e API | Testes Kotlin em Surefire cobrem receptores nulos, vazio, branco, Unicode, categorias de rejeição, canônico e máscara, e metadados presentes e ausentes. Failsafe tem um JarIT Java no core e outro Kotlin no adaptador. Ambos verificam `codeSource` dos tipos em JAR e o JarIT Kotlin verifica também o da fachada. | `clean verify` e bytecode nos dois JDKs. Java e Kotlin recompilam e executam sondas de CNPJ, `DocumentParser` e `DocumentFormatter` da `v0.3.0`. japicmp e PIT no 21. |

## Project Structure

### Documentation (this feature)

Artefatos em `specs/019-cnae-cbo/` com spec, pesquisa, plano, modelo, contrato, roteiro, tarefas, checklist e análise.

### Source Code (repository root)

- Núcleo e testes em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/classificacao` e `brasil4j-core/src/test/java/io/github/brasil4j/identidade/classificacao`.
- Fachada Kotlin em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/classificacao/Classificacoes.kt` e testes no pacote correspondente.
- Exemplos Java/Kotlin em `brasil4j-exemplos`. Vetores sintéticos ou isolados de fonte ficam nos recursos de teste das suítes que os consomem.

## Complexity Tracking

O desenho segue as dependências já autorizadas do núcleo de Identidade. A implantação de novo pacote inclui a regra documentada e a asserção ArchUnit. A API dos dois artefatos cresce de forma aditiva.
