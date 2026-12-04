# Contrato público — Datas e competências

## Java

Pacote `io.github.brasil4j.tempo`.

| Tipo | Assinaturas públicas | Resultado |
| --- | --- | --- |
| `enum DataBrasileira` | `ANO_MES_DIA`, `DIA_MES_ANO_COMPACTO`, `Optional<LocalDate> parse(String campo)`, `String format(LocalDate data)` | `AAAA-MM-DD` e `DDMMAAAA` em calendário ISO estrito. |
| `enum Competencia` | `ANO_MES`, `ANO_MES_COMPACTO`, `Optional<YearMonth> parse(String campo)`, `String format(YearMonth mes)` | `AAAA-MM` e `AAAAMM` textual. |
| Conversão inteira de `Competencia` | `static Optional<YearMonth> parseInteiro(int campo)`, `static int paraInteiro(YearMonth mes)` | Seis dígitos e mês 01–12. A saída requer ano 1000–9999. |
| `final class AnoReferencia` | `static Optional<Year> parse(String campo)`, `static String format(Year ano)` | `AAAA` de quatro posições. Construtor privado. |
| `final class PeriodoMit` | `static PeriodoMit de(YearMonth mes)`, `int getMesApuracao()`, `int getAnoApuracao()` | Ano 1000–9999 e mês numérico 1–12. Igualdade/hash pelo par. `toString()` é somente diagnóstico e não inclui os campos de apuração. |

- As cinco apresentações aceitam somente dígitos ASCII, na largura exata e com os separadores do perfil. Datas e meses inexistentes, anos zero e formatos diferentes resultam em `Optional.empty()`. Ausência inclui entrada textual nula ou vazia.
- A saída textual aceita ano de 1 a 9999 e completa zeros dentro da largura. Os perfis mantêm seus separadores. Datas inválidas na entrada não são corrigidas.
- `parseInteiro` retorna vazio se o valor não tiver seis dígitos ou contiver mês inválido. `paraInteiro` e `PeriodoMit.de` exigem ano de 1000 a 9999. Janeiro do ano 1 conserva `000101` em texto e não possui apresentação inteira de seis dígitos.
- `format`, `paraInteiro` e `PeriodoMit.de` lançam `NullPointerException("Valor temporal obrigatório.")` para argumento nulo. Ano fora da faixa do perfil lança `IllegalArgumentException("Ano fora da faixa da apresentação.")`. O diagnóstico omite entradas e valores formatados. Erros de leitura do JDK são convertidos em ausência sem propagar exceções de parse.
- A ordem é a dos valores `LocalDate`, `YearMonth` e `Year`. O chamador compara valores interpretados mesmo quando as apresentações de origem diferem.

## Kotlin

Pacote `io.github.brasil4j.kotlin.tempo` e fachada `DatasCompetenciasKt`.

```kotlin
public typealias DataBrasileira = io.github.brasil4j.tempo.DataBrasileira
public typealias Competencia = io.github.brasil4j.tempo.Competencia
public typealias AnoReferencia = io.github.brasil4j.tempo.AnoReferencia
public typealias PeriodoMit = io.github.brasil4j.tempo.PeriodoMit

public fun String?.toDataBrasileiraOrNull(formato: DataBrasileira): LocalDate?
public fun String?.toCompetenciaOrNull(formato: Competencia): YearMonth?
public fun Int.toCompetenciaOrNull(): YearMonth?
public fun String?.toAnoReferenciaOrNull(): Year?
public fun YearMonth.toPeriodoMit(): PeriodoMit
```

Usar as operações de saída do próprio perfil para formatar em Kotlin. As extensões de leitura traduzem ausência em nulo e usam o mesmo valor de `java.time`. O perfil é obrigatório. A extensão `toPeriodoMit()` chama a fábrica do core para a projeção dos dois campos. Para a representação inteira, Kotlin usa explicitamente `Competencia.paraInteiro(mes)`, com a mesma faixa e as mesmas rejeições do núcleo.
