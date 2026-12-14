# Implementation Plan — Número de processo CNJ

**Branch** `feature/027-processo-cnj` · **Spec** [spec.md](spec.md)

**Etapa** Design Quality Gate aprovado pelo Claude. O [relatório](analysis.md) registra o parecer e a análise de consistência.

## Summary

Interpretar o número CNJ completo, conferir o DV na posição normativa e compor a apresentação pelo contrato existente. O exemplo trabalhista mostra a seleção da referência por origem no S-2500. A [pesquisa](research.md) separa a norma CNJ do leiaute do evento.

## Technical Context

| Área | Decisão |
|---|---|
| Plataforma | Java 8, bytecode 52, Kotlin com API explícita e alvo 1.8, Maven Wrapper |
| Dependências | JDK no core e stdlib no adaptador. |
| Testes | JUnit 5, Surefire, Failsafe, JaCoCo, PIT, ArchUnit, japicmp, DocLint e Dokka |
| Consumo | JARs e exemplos Java/Kotlin em JDK 8 e 21. |
| Dependência entre specs | Nenhuma. O incremento usa contratos de documento publicados. |

## Constitution Check

- **I.1–I.3, II.1–II.3** · O tipo representa a identidade documental e suas invariantes locais. A integração escolhe fonte, interpretação e política.
- **III.1–III.3, VI.8** · TDD por invariante, sem protótipos no checkout. Reuso de `DocumentParserContractTest<NumeroProcessoCnj>`, vetores sintéticos e JARs.
- **IV.1–IV.6, VI.5–VI.6** · API aditiva, com comparação binária, de fonte e de comportamento com v0.3.0. O adaptador só encaminha ao Java.
- **V.2–V.6, VI.3** · Anexo VIII, localizador do leiaute do S-2500 e alcance da constatação registrados na pesquisa e levados a `docs/fontes.md` na implementação.
- **VI.7, VI.9, VII.1–VII.4** · Limites de pacote sob teste, revisão independente, worktree própria e PR para `develop` em etapa autorizada.

### Design Quality Gate

| Regra | Desenho |
|---|---|
| VI.1–VI.2 | Estado único no `AbstractDocument`. `DocumentMask.of("9999999-99.9999.9.99.9999")` confere a forma inteira antes da regra de DV. |
| VI.3–VI.4 | `DocumentParsers.builder` monta o parser e a `canonicalRule` específica do CNJ. O Strategy publicado `CheckDigitAlgorithm` pressupõe DV no sufixo e não serve ao canônico que armazena DV no meio. A regra do CNJ compara os dois dígitos calculados com as posições originais, e `withRule` é o Decorator para políticas externas. |
| VI.5–VI.6 | Fábrica e getters Java conservam os contratos compartilhados. Extensão Kotlin para entrada anulável retorna o mesmo tipo e o mesmo resultado. |
| VI.7 | `identidade.cnj` depende de si, do JDK, da raiz exata de identidade, e dos contratos reutilizados em `mascara`. O pacote raiz e os outros pacotes do core não se apoiam no tipo CNJ. O adaptador usa a raiz de identidade e `identidade.cnj`. |
| VI.8–VI.9 | Testes distinguem forma, resto divergente, resto congruente com DV diferente, valor acima de `Long.MAX_VALUE` e encaminhamento por origem. Claude revisa a documentação e as tarefas. |

## Design Decisions

- **US1 · Estrutura e DV.** O builder confere ausência e apresentação, depois calcula o DV em uma regra canônica. Usar `BigInteger` para calcular o resto de `NNNNNNN+AAAA+J+TR+OOOO+00`, sem conversão para tipo de capacidade insuficiente. Comparar o DV exato com os dois dígitos da posição 8–9. Uma regra baseada somente no resto 1 não detectaria os pares congruentes. A alternativa de reposicionar o DV no estado alteraria a apresentação canônica.
- **US2 · Valor e apresentação.** Guardar apenas o canônico e reutilizar `MaskedDocument` e `DocumentFormatter`. A leitura dos seis campos usa fatias fixas. Fábricas por parte, enums jurisdicionais, calendário e consulta externa não integram o perfil.
- **US3 · Exemplo de encaminhamento.** O núcleo não depende de eSocial. Fixar a visão por edição na [pesquisa](research.md). Os fragmentos representam somente `infoProcesso` e os campos pertinentes de contexto. O exemplo confere `origem` antes de `nrProcTrab`. Para 1 e 3, classifica ausência do campo, exige os 20 dígitos ASCII compactos e só então chama o parser, que pode rejeitar o DV. Para 2, verifica a largura de 15 dígitos ASCII no fluxo da conciliação. Um código desconhecido conserva a dupla origem e referência literal, e uma origem ausente fica pendente de classificação. Nenhuma referência judicial rejeitada cai no fluxo de conciliação.

## Project Structure

### Documentação

Artefatos em `specs/027-processo-cnj/`. Na implementação, atualizar `docs/fontes.md`, `.context/patterns/architecture.md`, `docs/arquitetura.md` e `CHANGELOG.md`.

### Código e testes previstos

- Java · `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cnj/NumeroProcessoCnj.java`. A regra de DV tem visibilidade privada ou de pacote.
- Kotlin · `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/cnj/NumerosProcessoCnj.kt`.
- JARs · `NumeroProcessoCnjJarIT.java` e `NumeroProcessoCnjKotlinJarIT.kt` testam o contrato documental em seus módulos. `S2500CnjJavaJarIT.java` e `S2500CnjKotlinJarIT.kt` ficam em `brasil4j-exemplos`, com o código consumidor e os recursos do S-2500. Associar o Failsafe herdado no POM do módulo de exemplos e conferir `codeSource` no core e na fachada Kotlin em ambos os JDKs. `ArchitectureTest` verifica as duas direções das dependências.
- Compatibilidade · `scripts/check-api-compatibility.py` e as sondas do [quickstart](quickstart.md).

## Complexity Tracking

A decisão é publicar em `identidade.cnj`, porque o produto é um identificador documental com parser, formato e DV. Um contexto `judiciario` acrescentaria uma fronteira para regras de processo ou tramitação que não fazem parte do incremento. Os três protótipos em `judiciario` ficam na worktree documental, com backup em `work/027-evidence/antes-da-atualizacao/`. O checkout futuro de TDD começa isolado deles. O exemplo consome o tipo sem introduzir regras de eSocial no core.
