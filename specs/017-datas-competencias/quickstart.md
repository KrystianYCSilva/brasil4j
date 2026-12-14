# Validação de consumo — Datas e competências

Usar este roteiro após a implementação, a partir da raiz da worktree, com `JAVA_HOME` e o `PATH` ajustados ao JDK avaliado. Executar primeiro em JDK 8 e repetir em JDK 21, preservando os relatórios de cada rodada antes do próximo `clean`.

```powershell
java -version
.\mvnw.cmd -B -ntp clean verify
py -3 scripts/check-bytecode.py
```

Registrar relatórios Surefire e Failsafe da feature e a presença de testes de ambas as linguagens em `brasil4j-exemplos`. Asserções `codeSource` dos JarITs distinguem o JAR core e a fachada ou wrapper Kotlin do JAR Kotlin. DocLint roda nos dois JDKs e Dokka no JDK 21.

### Consultas esperadas

- Ler 2024-02-29 e 29022024 pelo perfil indicado de cada campo e obter a mesma data. As alternativas de 2025 produzem ausência.
- Ler 2024-12 e 202501 e ordenar as duas competências pela ordem dos valores. Emitir janeiro de 0001 no texto compacto como 000101. A conversão desse valor para inteiro de seis dígitos é rejeitada.
- Ler e emitir o ano de referência 2025 pelo perfil `AAAA`. A entrada inteira `202513` produz ausência.
- Ler `iniValid=2020-01` e `fimValid=2020-12` dos campos mensais do S-1000. Quando o campo final estiver ausente, preservar essa ausência no consumidor. A leitura de `null` ou de texto vazio pelo parser mensal produz um resultado vazio.
- Ler `perApur=2020-12` com `indApuracao=1` e `perApur=2020` com `indApuracao=2` no S-1200/S-1299. Rejeitar `2020-13` e `202012` no perfil mensal. Rejeitar `2020-12` e `202012` no perfil anual. Ler `202012` com `Competencia.ANO_MES_COMPACTO` em um campo que declare essa apresentação.
- Projetar abril de 2025 nos valores numéricos 4 e 2025. Conferir que a aplicação controla a escrita do objeto MIT completo.

### Gates adicionais em JDK 21

```powershell
.\mvnw.cmd -B -ntp -pl brasil4j-core -Pmutation '-Djacoco.skip=true' test-compile org.pitest:pitest-maven:mutationCoverage
```

Conferir a comparação binária e de fonte executada pelo job `api-compatibility`. Para reproduzir localmente, empacotar a tag v0.3.2 final em pasta temporária e usar `scripts/check-api-compatibility.py` com a pasta da baseline, a worktree candidata, o JAR japicmp 0.26.1 com dependências e o repositório Maven local. Guardar também a evidência da v0.3.2 final conforme o plano. Consultar [o contrato](contracts/api.md) para as saídas e os casos-limite.

## Gate da release v0.4.0

Fixar a compatibilidade em v0.3.2 (d2fa03933378d378154d533b6849916729d8b84c), alcançável em develop. Empacotar a tag em diretório isolado e interromper se o SHA ou a ancestralidade divergirem. Usar japicmp no JDK 21 nos dois artefatos, e nos JDKs 8 e 21 recompilar consumidores Java e Kotlin, executar os binários antigos com ambos os pares de JARs e comparar o comportamento.
