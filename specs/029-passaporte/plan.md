# Implementation Plan — Passaporte brasileiro comum

**Branch** `feature/029-passaporte` · **Spec** [spec.md](spec.md)

**Etapa** Design Quality Gate aprovado pelo Claude. O [relatório](analysis.md) registra o parecer e a análise de consistência.

## Summary

Interpretar o campo do passaporte brasileiro comum, compor a credencial com validade declarada e mostrar em Java e Kotlin como conservar o campo genérico do Censo. A [pesquisa](research.md) delimita a fonte oficial e as evidências da UEM.

## Technical Context

| Área | Decisão |
|---|---|
| Plataforma | Core Java 8, bytecode 52, Kotlin com API explícita e alvo JVM 1.8, Maven Wrapper |
| Runtime | Core com JDK. Kotlin com core e stdlib. |
| Testes | JUnit 5, Surefire, Failsafe, JaCoCo, PIT, ArchUnit, japicmp, DocLint e Dokka |
| Consumo | Java/Kotlin por JARs em JDK 8 e 21, inclusive o exemplo institucional |
| Base necessária | `VigenciaData` da [022](../022-vigencias/contracts/api.md) no core. `Pais` da [016](../016-paises/contracts/api.md) somente no módulo de exemplos. A documentação pode integrar antes das duas implementações. |

## Constitution Check

- **I.1–I.3, II.1–II.3** · Um valor representa o número e outro a credencial. Período e contexto do consumidor seguem contratos separados.
- **III.1–III.3, VI.8** · RED/GREEN isolado por invariante. Reutilizar `DocumentParserContractTest<NumeroPassaporte>`. JarITs Java/Kotlin verificam a origem dos tipos e a execução.
- **IV.1–IV.6, VI.5–VI.6** · API aditiva. Conferir compatibilidade binária, fonte e comportamento contra v0.3.0 e eventual release estável posterior.
- **V.2–V.6, VI.3** · As fontes têm localizador e escopo. A catalogação entra em `docs/fontes.md` durante a implementação. Entrada, datas e diagnósticos ficam protegidos.
- **VI.7, VI.9, VII.1–VII.4** · ArchUnit fixa as dependências, o Claude revisa os artefatos e a entrega segue PR de worktree própria para `develop`.

### Design Quality Gate

| Regra | Aplicação |
|---|---|
| VI.1–VI.2 | `NumeroPassaporte` usa `AbstractDocument` e `DocumentParsers` com `DocumentMask.of("AA999999")`. Slots `A` e `9` aceitam ASCII estrito. A máscara sem literais valida a entrada inteira e mantém o canônico. |
| VI.3–VI.4 | Fábrica nomeada explicita o perfil. Decorator permite regras locais após aceite. `Passaporte` compõe número e período. Um único valor com datas no parser misturaria erros de apresentação e de validade documental. Inferência por conteúdo, catálogo de séries e cálculo de prazo ampliariam o recorte. |
| VI.5–VI.6 | Dois valores finais e APIs aditivas. Kotlin adapta o parser e a composição em fachadas separadas e delega todas as regras Java. |
| VI.7 | Em Java, permitir próprio pacote, JDK, raiz exata de `identidade` e `mascara`. Só `Passaporte` depende de `VigenciaData`, e só `PassaportesKt` no pacote Kotlin de passaporte. Registrar a aresta antes de introduzi-la e testar ausência de dependência de retorno. `Pais` fica exclusivamente no exemplo. |
| VI.8–VI.9 | Cobrir bordas ASCII, origem literal e metadados, inclusive um estrangeiro com texto idêntico ao do perfil. Exercitar consulta antes, no início, no fim e após o fim, além de período desconhecido e rejeição de dados incoerentes. A gramática tem casos para números no prefixo, letras no bloco de seis dígitos e caracteres visualmente semelhantes fora do ASCII. |

## Design Decisions

- **US1 · Número de caderneta.** O parser é estrutural e preserva os oito caracteres. Reter as partes por derivação. O consumidor aplica `DocumentFormatter.canonical()` quando precisa do valor aberto.
- **US2 · Validade declarada.** Usar `VigenciaData.fechada` como fonte única de coerência dos limites. Preservar prazo finito, inclusive quando o vencimento é `LocalDate.MAX`. Rejeitar um `semFim` já tipado na fábrica de passaporte e recusar parcial, inversão, data inválida ou sem termo no exemplo antes de compor. O consumidor separa erro de origem de ausência total. Sem relógio ou política de viagem.
- **US3 · Recorte do Censo.** Usar literal acompanhado de metadados sintéticos externos ao registro 41. Para o país emissor, `Pais.fromIsoAlfa2` resolve um campo explicitamente declarado em ISO alfa-2. Os rótulos sintéticos de tipo e categoria são textos exatos, com a ordem de decisão do [quickstart](quickstart.md). Só o emissor Brasil (`getIsoAlfa2()` igual a `BR`), junto de tipo passaporte e categoria comum declarados, seleciona o parser. Nacionalidade e país de origem do aluno permanecem independentes. Um resultado rejeitado não descarta o literal e não prepara envio de declaração.

## Project Structure

- Documentação · `specs/029-passaporte/`. Na implementação, registrar `docs/fontes.md`, as arestas em `.context/patterns/architecture.md` e `docs/arquitetura.md`, e a entrega em `CHANGELOG.md`.
- Java · `brasil4j-core/src/main/java/io/github/brasil4j/identidade/passaporte/{NumeroPassaporte,Passaporte}.java`.
- Kotlin · `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/passaporte/{NumerosPassaporte,Passaportes}.kt`.
- Consumo · `PassaporteJarIT.java` no core, `PassaporteKotlinJarIT.kt` no adaptador e `PassaporteCensoJavaJarIT.java` e `PassaporteCensoKotlinJarIT.kt` em `brasil4j-exemplos`. Associar o Failsafe de exemplos na preparação, antes dos ciclos e sem dependência de retorno do core.
- Compatibilidade · comparador existente e sondas Java/Kotlin descritas no [quickstart](quickstart.md).

## Complexity Tracking

A única aresta de domínio adicional no núcleo é `Passaporte → VigenciaData`, conforme II.3 e AR-10. A 016 é dependência de consumo do exemplo, fora da API de documentos.
