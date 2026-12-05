# Validação de consumo — Calendário brasileiro

| Caso | Asserção Java e Kotlin |
|---|---|
| Nacional fixo | 20/11/2023 ordinário e 20/11/2024 feriado. Domingo de 15/11/2026 preserva o feriado. O limite inferior e o superior são inclusivos. |
| Federal 2026 | Outubro tem ponto facultativo em 28 na edição original e em 30 na edição alterada. Conferir 04 e 05/06 integrais e os três expedientes parciais, inclusive 31/12. |
| Operações financeiras 2026 | As 13 datas da edição são não úteis. Conferir `FERIADO` nas nove datas fixas e `DIA_NAO_UTIL_FINANCEIRO` em 16–17/02, 03/04 e 04/06. 05/06 e 31/12 são úteis nessa classificação. |
| Ajuste por perfil | 07/09/2026 volta a 04/09 ou avança a 08/09. Partindo de 17/02 no federal, avançar com parcial elegível chega a 18/02, com parcial inelegível chega a 19/02 e sem política retorna necessidade de escolha. |
| Fonte fornecida | Janeiro de 2027 com 11/01 facultativo. Conferir rótulo, origem, edição e ausência em 01/02/2027. Os limites do período e os estados sem data são verificados por cenários próprios. |

Os vetores de atos e edições ficam descritos na [pesquisa](research.md). O roteiro parte de `develop` contendo a 022 funcional.

## Matriz após a implementação

Configurar `JAVA_HOME` e `PATH` em cada JDK, guardar os relatórios antes do próximo `clean` e repetir em 8 e 21.

```powershell
java -version
.\mvnw.cmd -B -ntp clean verify
py -3 scripts/check-bytecode.py
```

Conferir Surefire, Failsafe, JaCoCo ≥90% de linhas e ≥85% de ramos por módulo, ArchUnit, DocLint 8/21 e Dokka no 21. O JarIT Java em `brasil4j-core` e o JarIT Kotlin em `brasil4j-kotlin` afirmam o `codeSource` dos tipos e de `VigenciaData` no `brasil4j-core-*.jar`. O segundo confirma `CalendariosKt` no `brasil4j-kotlin-*.jar`. Nos dois JDKs, cada JarIT cobre feriado nacional antes/depois da lei, as duas edições federais com marco parcial, divergência federal/financeira, ajuste com e sem política e fonte sintética com ausência. O Kotlin verifica `classificarOuNulo` e a equivalência do parâmetro omitido com `INDEFINIDA`. Os exemplos Java/Kotlin usam asserções em `brasil4j-exemplos`.

Em JDK 21, reproduzir o gate PIT com piso de 90% conforme o POM do core.

```powershell
.\mvnw.cmd -B -ntp -pl brasil4j-core -Pmutation '-Djacoco.skip=true' test-compile org.pitest:pitest-maven:mutationCoverage
```

## Compatibilidade com a v0.3.0 final

Fixar a tag `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, confirmar ancestralidade e empacotar a tag em checkout isolado. Comparar os dois módulos com japicmp 0.26.1 no JDK 21 pelo `scripts/check-api-compatibility.py`.

Em JDK 8 e 21, a sonda Java usa `Real.de(BigDecimal)` e `somarMesmaMoeda`. A Kotlin também exerce `BigDecimal.reais()` e a soma da fachada. Conferir moeda e valor da soma de `1.25` e `2.50`. Compilar e executar com a tag, executar os mesmos binários trocando apenas pelos dois JARs candidatos e recompilar as fontes contra os candidatos. Registrar comando, JVM efetiva, hashes e resultados equivalentes em [analysis.md](analysis.md).
