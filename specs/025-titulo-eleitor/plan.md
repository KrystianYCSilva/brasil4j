# Implementation Plan — Título de eleitor

**Branch** `feature/025-titulo-eleitor` · **Spec** [spec.md](spec.md)

**Etapa** Design Quality Gate aprovado pelo Claude. O resultado está no [relatório](analysis.md). A implementação aguarda autorização.

## Summary

Ler inscrições de comprimentos diferentes em um cadastro inspirado no formulário de matrícula da UEM. Preservar a representação recebida, permitir exportação fixa e compor um critério do consumidor. O contexto da norma, da matrícula e do campo fixo consta na [pesquisa](research.md).

## Technical Context

| Área | Decisão |
|---|---|
| JVM | Core Java 8 e adaptador Kotlin com API explícita, alvo JVM 1.8 e bytecode 52 |
| Dependências | JDK no core, core e stdlib no Kotlin |
| Testes | JUnit 5, Surefire, Failsafe, ArchUnit, JaCoCo e PIT |
| Consumo | Exemplos e testes contra artefatos empacotados em JDK 8 e 21 |
| Compatibilidade | Binária, fonte e comportamento contra a v0.3.0 final |
| Dependência entre specs | Nenhuma |

## Constitution Check

| Princípios | Evidência no desenho |
|---|---|
| I.1–I.2, II.1–II.3 | Fluxo Spec Kit. O canônico é o único estado do valor imutável. |
| III.1–III.3, VI.8 | TDD isolado dos protótipos. Vetores sintéticos e testes por história nos JARs. |
| IV.1–IV.6, VI.5–VI.6 | Aditivo em Java e Kotlin. Gates, linha de base e execução definidos no [quickstart](quickstart.md). |
| V.2–V.6, VI.3 | Fonte e edição registradas na [pesquisa](research.md). Durante a implementação, registrar no catálogo de fontes os limites normativos e o uso documentado. |
| VI.7 | O pacote eleitoral depende de JDK e dos contratos em `io.github.brasil4j.identidade`. O adaptador depende do valor e dos contratos de resultado. |
| VI.9, VII.1–VII.4 | Revisão independente, worktree própria e PR para `develop` com checks obrigatórios. Registrar a entrega no changelog durante a implementação. |

### Design Quality Gate

- **VI.1–VI.2** · Reusar `AbstractDocument` e o builder de `DocumentParsers`. Seu normalizador devolve o literal aceito para a gramática ASCII de largura variável ou vazio em caso inválido. O código eleitoral inválido também sai como `INVALID_FORMAT`. A verificação ocorre antes de criar o valor.
- **VI.3–VI.4** · Usar o `toString()` herdado e a mensagem genérica do parser. Acionar `formatar12()` só para a saída solicitada. Decorar o parser com `withRule` e compor apresentações pela interface existente de formatação.
- **VI.5–VI.7** · Uma extensão Kotlin encaminha a entrada nula ao mesmo parser. Em ArchUnit, exigir que o pacote eleitoral Java dependa apenas de si, do JDK e do pacote raiz de identidade, sem dependência inversa do pacote raiz. A origem fica textual e independe de `Uf`.
- **VI.8–VI.9** · Cobrir as três histórias, a distinção entre igualdade literal e saída fixa, a ocultação e a delegação Kotlin. Consolidar o parecer no relatório antes de iniciar a implementação.

## Design Decisions

| Decisão | Aplicação e limites | Princípios |
|---|---|---|
| Fábrica nomeada e valor imutável | `parser()` constrói um `TituloEleitor` somente após o aceite. Campos derivados vêm do canônico literal. | VI.1–VI.2, VI.5 |
| Decorator e composição de formatação | `withRule` compõe critérios após o aceite. `DocumentFormatter.canonical()` e `TituloEleitor::formatar12` dão as duas apresentações explícitas. | VI.3–VI.4 |
| Strategy de DV nativo | O ponto de extensão existente aceita uma regra do consumidor. Adotar um algoritmo nativo exigiria parâmetros oficiais reproduzíveis. | V.5–V.6, VI.2–VI.4 |
| Compatibilidade | O desenho acrescenta um tipo Java e uma extensão Kotlin. As assinaturas publicadas e o comportamento esperado são verificados nas dimensões binária, de compilação de fonte e de execução. | I.2, IV.4, VI.5–VI.6 |

### Pesquisa e alternativas

A [pesquisa](research.md) resolve proveniência, edição, largura e limites do DV. Foram consideradas uma máscara fixa para entrada, normalização automática para 12 posições e uma regra nativa de DV. A entrada de largura variável conserva melhor o dado de origem. A regra nativa exigiria fonte reproduzível com todos os parâmetros. O caso de largura fixa usa uma operação explícita.

### Desenho e contratos

- **US1** · Construir o valor a partir da largura e origem aceitas. Expor as partes como texto e conservar zeros. Distinguir ausência e entrada inválida sem expor dados.
- **US2** · Usar `formatar12()` para completar a sequência. Preservar a origem e os verificadores. A igualdade segue o literal de entrada, inclusive quando duas entradas diferentes geram a mesma apresentação fixa.
- **US3** · Encadear a regra sintética do consumidor aos resultados originalmente aceitos e propagar seu motivo e código. Reutilizar o mesmo contrato em Java e Kotlin.

A [matriz de consumo e compatibilidade](quickstart.md) usa o comparador versionado `scripts/check-api-compatibility.py` e duas sondas identificadas, executadas com o mesmo classpath externo de cada par de JARs.

A API está definida no [contrato](contracts/api.md) e no [modelo de dados](data-model.md). O [quickstart](quickstart.md) descreve a execução pelos JARs.

## Project Structure

### Documentação

A especificação, a pesquisa, o modelo, o contrato e o quickstart ficam em `specs/025-titulo-eleitor/`. O `tasks.md` é produzido depois da revisão deste plano.

### Código e testes previstos

- Java · `brasil4j-core/src/main/java/io/github/brasil4j/identidade/eleitoral/TituloEleitor.java`.
- Kotlin · `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/eleitoral/TitulosEleitorais.kt`.
- Testes · Suíte do valor, especialização de `DocumentParserContractTest<TituloEleitor>`, contrato de igualdade e apresentação herdado de `AbstractDocument`, composição pelos formatadores existentes, `TituloEleitorJarIT` e `TituloEleitorKotlinJarIT`, com cenários equivalentes nas duas linguagens. Confirmar em execução o carregamento pelos JARs.
- Arquitetura · Registrar o pacote e a allowlist em `.context/patterns/architecture.md` e `docs/arquitetura.md`, com cobertura no `ArchitectureTest`.
- Exemplos · Cadastro sintético e apresentação explícita de largura fixa em `brasil4j-exemplos`. A integração com sistemas de matrícula e do Sisen permanece a cargo das aplicações.

## Complexity Tracking

Nenhuma exceção à constituição necessária. O pacote novo usa o contrato de composição existente.
