# Implementation Plan — CGC histórico

**Branch** `feature/026-cgc` · **Spec** [spec.md](spec.md)

**Etapa** Design Quality Gate aprovado pelo Claude. O [relatório](analysis.md) registra o parecer e a análise de consistência.

## Summary

Importar o campo completo do CGC de um arquivo fiscal histórico, guardar o registro de origem e tentar a interpretação como CNPJ numérico quando o consumidor pedir. A [pesquisa](research.md) separa o formato do campo, a sucessão cadastral e as datas do cartão.

## Technical Context

| Área | Decisão |
|---|---|
| Plataforma | Java 8, Kotlin com API explícita e alvo JVM 1.8, Maven Wrapper |
| Build | JUnit 5, Surefire, Failsafe, JaCoCo, PIT, ArchUnit, japicmp, DocLint e Dokka |
| Runtime | Core usa o JDK. Adaptador usa core e stdlib. |
| Consumo | JARs Java/Kotlin testados em JDK 8 e 21. |
| Dependências funcionais | CNPJ numérico já publicado. A spec independe dos incrementos da v0.4.0. |

## Constitution Check

- **I.1–I.3, II.1–II.3** · O plano deriva as APIs da spec. Identificador e registro são valores de identidade. A aplicação associa registros à sua origem e decide como reconciliá-los.
- **III.1–III.3, VI.8** · Ciclo RED/GREEN/refatoração por invariante, separado dos protótipos. Usar `DocumentParserContractTest<Cgc>` e casos de Java/Kotlin pelos JARs.
- **IV.1–IV.6, VI.5–VI.6** · As APIs são aditivas. Conferir compatibilidade binária, compilação de fonte e comportamento com v0.3.0, conforme [quickstart](quickstart.md).
- **V.2–V.6, VI.3** · Preparar a catalogação das fontes por autoridade, edição, localizador e alcance. Proteger número, datas e origem em diagnósticos.
- **VI.7, VI.9, VII.1–VII.4** · Revisão independente por Claude registrada em `analysis.md`, dependências explícitas, worktree própria e PR para `develop` com gates obrigatórios quando autorizado.

### Design Quality Gate

| Regra | Desenho |
|---|---|
| VI.1–VI.2 | `Cgc` concentra a representação estrutural. `RegistroCgc` compõe o identificador com metadados. Java reaproveita `AbstractDocument`, `DocumentParsers.builder` e `DocumentMask.of` com 14 slots `9` sem separadores, como nas inscrições estruturais. |
| VI.3–VI.4 | Fábrica nomeada seleciona o perfil. Decorator `withRule` permite regras específicas de acervo. `DocumentFormatter.canonical()` serve à exportação explícita. A conversão delega ao Strategy numérico do CNPJ, sem reimplementar DV ou herdar de outro documento. |
| VI.5–VI.6 | O contrato expõe duas entradas aditivas em Kotlin que chamam as fábricas Java. `Optional` modela presença independente no núcleo. A fachada recebe datas anuláveis e centraliza a adaptação na fronteira. |
| VI.7 | `identidade.cgc` depende apenas de si, do JDK, da raiz de identidade, de `mascara` e dos tipos públicos `Cnpj` e `CnpjValidationMode`. Nenhuma aresta de retorno do pacote `cnpj` ou da raiz de identidade. O adaptador depende de JDK, stdlib, CGC e contratos raiz. Registrar e proteger o limite Java em ArchUnit. |
| VI.8–VI.9 | Testar os dois desfechos de DV e a política de 14 zeros, todas as combinações de presença das datas, a privacidade e a composição nos JARs das duas linguagens. |

## Design Decisions

A herança de `Cnpj` misturaria o contrato histórico estrutural com as invariantes atuais. Um algoritmo próprio duplicaria a verificação contemporânea e exigiria outra fonte para o DV histórico. Um valor de intervalo imporia uma interpretação às datas parciais que os metadados não fazem. A composição resolve os três casos sem essas dependências.

- **US1 · Importação estrutural.** Preservar os 14 dígitos sem qualquer limpeza implícita. A pontuação pode existir na imagem ou etiqueta de origem. O consumidor extrai o campo aplicável antes do parser. O formato completo foi escolhido em vez de inferir números truncados de oito posições. Confirmar em RED a rejeição de espaços, Unicode e quebra final. Se o bloco de máscara não satisfizer o contrato, usar normalizador que valide largura e ASCII do texto inteiro.
- **US2 · Reconciliação explícita.** Usar `Cnpj.parser(CnpjValidationMode.NUMERIC)` sobre o canônico. A entrada de 14 zeros diferencia perfil estrutural e política do CNPJ, mesmo com DV aritmeticamente possível. Projetar equivalência contra o parser e congelar também vetores com desfechos esperados.
- **US3 · Proveniência e datas.** Compor `RegistroCgc` com duas datas declaradas. A data isolada permanece informação parcial e não exige `tempo` ou a Spec 022. Um intervalo fechado só faz sentido quando há dois limites informados. Datas e validade legal pertencem a evidências diferentes e a API não infere uma da outra.

## Project Structure

### Documentação

Especificação, pesquisa, contrato, modelo, quickstart, análise e tarefas em `specs/026-cgc/`. Durante a implementação, registrar dependências em `.context/patterns/architecture.md` e `docs/arquitetura.md`, fontes em `docs/fontes.md` e a entrega em `CHANGELOG.md`.

### Código e testes previstos

- Java · `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cgc/{Cgc,RegistroCgc}.java`.
- Kotlin · `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/cgc/Cgcs.kt`.
- JARs · `CgcJarIT.java`, `CgcKotlinJarIT.kt` e exemplos Java/Kotlin em `brasil4j-exemplos`.
- Arquitetura · `ArchitectureTest` permite do pacote CNPJ exclusivamente `Cnpj` e `CnpjValidationMode`, e proíbe retorno ao CGC a partir da raiz de identidade ou do pacote CNPJ.
- Compatibilidade · `scripts/check-api-compatibility.py` e sondas `Compat026Java.java` e `Compat026Kotlin.kt`, nos termos do quickstart.

## Complexity Tracking

A dependência CGC → CNPJ é interna a identidade e unidirecional. AR-6 mantém o isolamento entre CPF, CNPJ e NIS. O desenho não exige exceção à constituição.
