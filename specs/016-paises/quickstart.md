# Validação de consumo — Países e códigos por leiaute

Usar este roteiro após a implementação, a partir da raiz da worktree, com `JAVA_HOME` e o `PATH` ajustados ao JDK avaliado. Executar primeiro em JDK 8 e repetir em JDK 21, preservando os relatórios de cada rodada antes do próximo `clean`.

```powershell
java -version
.\mvnw.cmd -B -ntp clean verify
py -3 scripts/check-bytecode.py
```

Registrar relatórios Surefire e Failsafe da feature e a presença de testes de ambas as linguagens em `brasil4j-exemplos`. Asserções `codeSource` dos JarITs distinguem o JAR core e a fachada ou wrapper Kotlin do JAR Kotlin. DocLint roda nos dois JDKs e Dokka no JDK 21.

### Consultas esperadas

- Consultar BR, BRA e 076 no catálogo e recuperar o mesmo país, com o gentílico brasileiro. Conferir BR, PT e AR no TSV com fonte, data e reuso, e ausência de AQ. O verificador de catálogo deve falhar em vetor de gentílico sem evidência. Consultar 004 e recuperar AF. Conferir o caso estatístico TW/TWN/158.
- Consultar `1` e encontrar múltiplos destinos. Ler `SH` e obter 247 e 290. Consultar `212` e obter EH e MA em ordem.
- Montar a edição eSocial S-1.3 NT 07/2026 com um vínculo informado pelo consumidor, `105` → BR. Fazer em paralelo um exemplo de edição sintética do Inep. Consultar `000X` e conferir texto original e ausência nos dois fluxos.

### Gates adicionais em JDK 21

```powershell
.\mvnw.cmd -B -ntp -pl brasil4j-core -Pmutation '-Djacoco.skip=true' test-compile org.pitest:pitest-maven:mutationCoverage
```

Conferir a comparação binária e de fonte executada pelo job `api-compatibility`. Para reproduzir localmente, empacotar a tag v0.3.0 final em pasta temporária e usar `scripts/check-api-compatibility.py` com a pasta da baseline, a worktree candidata, o JAR japicmp 0.26.1 com dependências e o repositório Maven local. Guardar também a evidência da v0.3.0 final conforme o plano. Consultar [o contrato](contracts/api.md) para as saídas e os casos-limite.

## Gate da release v0.4.0

Fixar a compatibilidade em v0.3.0 (ce84367ebafb22d0b75b4d76978d3bb16efb791a), alcançável em develop. Empacotar a tag em diretório isolado e interromper se o SHA ou a ancestralidade divergirem. Usar japicmp no JDK 21 nos dois artefatos, e nos JDKs 8 e 21 recompilar consumidores Java e Kotlin, executar os binários antigos com ambos os pares de JARs e comparar o comportamento.

- Sonda Java da baseline. Conferir `CodigoMunicipio.parse("4115200")`, canônico `4115200`, código de UF `41`, `Uf.PR` e ausência em `Uf.fromIbgeCode("00")`.
- Sonda Kotlin da baseline. Conferir `"4115200".toCodigoMunicipio()`, as propriedades `canonicalValue`, `ufCode` e `uf`, e `matchesUf(Uf.PR)`. Conferir rejeição de um código curto e preservar o tipo de exceção observado na release.
- Gate de manutenção. Rodar `py -3 -m unittest discover -s scripts/tests -p test_generate_pais_catalog.py`. Na revisão dos dados, validar separadamente os blobs pinados já baixados, repetir a geração com os mesmos insumos e comparar manifesto, curadoria e saída versionada. O `verify` normal roda com os dados e recursos do repositório.
