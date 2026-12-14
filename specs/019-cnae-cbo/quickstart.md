# Validação de consumo — CNAE e CBO

## Preparar os cenários

| História | Vetor e resultado esperado |
|---|---|
| US1 · Subclasse CNAE | Extrair `cnaePrep` de um fragmento sintético de S-1005 e preservar `0111301`. Ler `0111-3/01` de um recorte de catálogo CNAE 2.3 e comparar valores iguais. Exibir `0111-3/01` com a operação explícita. |
| US2 · Ocupação do profissional | Extrair `225142` de fragmento sintético de identificação do profissional na Ficha de Atendimento Individual do e-SUS APS. Preservar a forma contínua e recusar `2251-42`. |
| US3 · Registro por edição | Usar `0111301` em registros com metadados presentes e ausentes. Conferir descrição, seção e edição informadas e distinguir dois registros descritivos do mesmo código. |

Os recortes representam campos para consumo da biblioteca. Na validação integrada R3 da release, o exemplo fiscal reúne o CNAE vindo do cadastro sintético do estabelecimento e os campos das Specs 017, 018 e 021. Os exemplos individuais desta spec conferem seus resultados com asserções Surefire em Java e Kotlin. [Proveniência dos recortes](research.md)

## Executar após implementar

Em JDK 8 e JDK 21, ajustar `JAVA_HOME` e `PATH` e conferir a JVM efetiva.

```powershell
java -version
.\mvnw.cmd -B -ntp clean verify
py -3 scripts/check-bytecode.py
```

Guardar Surefire, Failsafe, JaCoCo (≥90% linhas e ≥85% ramos por módulo publicado), ArchUnit, DocLint nos dois JDKs e Dokka no JDK 21. Em cada JDK, o `ClassificacoesJarIT.java` roda em `brasil4j-core` e o `ClassificacoesJarIT.kt` roda em `brasil4j-kotlin`. Ambos verificam que o `codeSource` dos tipos usados aponta para `brasil4j-core-*.jar`. O teste Kotlin exige também o JAR `brasil4j-kotlin-*.jar` para a fachada `ClassificacoesKt`. Os exemplos Java/Kotlin executam em `brasil4j-exemplos`. Preservar os relatórios de uma JVM antes do próximo `clean`.

No JDK 21, executar PIT sobre o core no piso de 90% da base de integração.

```powershell
.\mvnw.cmd -B -ntp -pl brasil4j-core -Pmutation '-Djacoco.skip=true' test-compile org.pitest:pitest-maven:mutationCoverage
```

## Compatibilidade com a v0.3.0 final

Conferir que a tag `v0.3.0` resolve para `ce84367ebafb22d0b75b4d76978d3bb16efb791a` e é ancestral do candidato. Empacotar a tag em checkout isolado. Rodar `scripts/check-api-compatibility.py` no JDK 21 com japicmp 0.26.1 nos dois artefatos, conforme `verify.yml`.

Nos dois JDKs, compilar uma sonda Java e uma sonda Kotlin sobre a API publicada. A Java usa `Cnpj.parser(ALPHANUMERIC)` e a Kotlin exercita `toCnpj(CnpjValidationMode.ALPHANUMERIC)` e `toJava()`. Ambas usam o vetor público `12ABC34501DE35`, comparam as saídas de `DocumentFormatter.canonical()` e `DocumentFormatter.masked()` e conferem `INVALID_FORMAT` com uma entrada curta pelo `DocumentParser`. Registrar os resultados com os JARs da tag, executar os mesmos binários trocando apenas os JARs da biblioteca e recompilar as fontes contra os candidatos. Registrar JVMs, hashes, comandos e resultados em [analysis.md](analysis.md).
