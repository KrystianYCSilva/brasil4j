# Quickstart — RNM e CRNM

## Cenário institucional sintético

Ler uma linha com tipo declarado e um identificador. Para RNM e CRNM, usar `A001234-Z` ou `A001234Z` como vetores sintéticos, e `B000005-7` para o sufixo numérico. Para RNE, conservar tipo e `A001234-Z` como literal, mesmo se os dígitos coincidirem com o RNM de outra linha. Preservar integralmente dados com rótulo DPRNM, desconhecido ou ausente no fluxo da aplicação. Nenhuma classificação decorre da aparência.

| Limites informados | Declaração sem termo | Resultado esperado |
|---|---|---|
| Nenhum | Ausente | Validade desconhecida. |
| 20/05/2024 a 20/05/2027 | Ausente | Período fechado, inclusive nas duas datas. A residência `indeterminada` continua um campo externo. |
| 20/05/2024 a 20/05/2024 | Ausente | Apenas esse dia pertence ao período. |
| Início em 20/05/2024 sem fim | Explícita | Período sem termo. |
| Só início ou só fim | Ausente | Dados parciais rejeitados. |
| Nenhum ou só fim | Explícita | Declaração sem início rejeitada. |
| 21/05/2027 a 20/05/2027 | Ausente | Inversão rejeitada. |
| Início e fim | Explícita | Declaração contraditória rejeitada. |

Usar datas civis explícitas no teste. Conferir antes e no início, no vencimento e no dia posterior. Comparar `LocalDate.MAX` como fim presente e como referência consultada em uma declaração sem termo. A falta de validade devolve ausência, independentemente da data consultada. No exemplo, avaliar a indicação sem termo antes de montar o período. Inconsistência ou data textual inválida preserva a linha e o RNM disponível para correção. O exemplo devolve falha genérica, sem criar uma CRNM e sem expor número ou datas no diagnóstico ou na apresentação da linha.

## Executar após a implementação

1. Confirmar que a API `VigenciaData` da 022 está em `origin/develop`. Rodar `./mvnw -B clean verify` em JDK 8 e 21 e executar `RnmCrnmJarIT`, `RnmCrnmKotlinJarIT` e os exemplos `MigracaoJavaJarIT` e `MigracaoKotlinJarIT`. Compilar e executar os consumidores com os JARs em lugar de `target/classes`. Conferir `codeSource` de RNM, CRNM, `VigenciaData` e fachadas Kotlin, com contagens de execução por classe.
2. Conferir bytecode 52 com `python scripts/check-bytecode.py`, JaCoCo (90% de linhas e 85% de branches por módulo publicado), ArchUnit, DocLint nos dois JDKs e PIT (piso de 90%) e Dokka em JDK 21.
3. Confirmar `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, ancestral de `origin/develop`. Empacotar a base em checkout isolado nos dois JDKs e registrar SHA-256 de base e candidato. Rodar `python scripts/check-api-compatibility.py <base> . <japicmp-0.26.1.jar> <repositorio-maven>` em JDK 21 para core e Kotlin. Repetir a comparação com release estável posterior se aplicável no gate (IV.4).
4. Em JDK 8 e 21, compilar `Compat028Java.java` e `Compat028Kotlin.kt` contra a base, executar com a base e depois o mesmo binário com os JARs candidatos. Só então recompilar e rodar no candidato. As sondas usam CPF, CNPJ, NIS e composição da API existente. Registrar em `analysis.md` os códigos integrais das sondas, hashes, comandos, classpaths com stdlib e resultados de parsing, categorias, códigos, apresentações e privacidade.
