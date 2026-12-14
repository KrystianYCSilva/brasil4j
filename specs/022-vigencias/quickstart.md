# Validação de consumo — Vigência e histórico de revisões

| Caso | Evidência esperada em Java e Kotlin |
| --- | --- |
| Período | Pertencimento, interseção e recorte nas duas unidades. Bissexto, virada de ano, igualdade entre limites, fim finito máximo e fim sem termo observáveis no retorno e na ordem. |
| Precedência | Regra geral e exceção produzem três trechos. Conferir ordem, origem e lacuna; comparar janela pequena com oráculo pontual e janela extrema com a lista esperada. |
| Correção | Na [rubrica sintética](research.md#rubrica-e-competência), consultar 201602 antes e depois da correção. Conferir laterais, identidade, origem da ocorrência e origem da revisão. Retirar, testar revelação e lacuna e consultar a revisão antiga. |
| Fronteira documental | Demonstrar validade declarada fechada, sem termo e desconhecida. Consultar aceitação sintética em duas datas explícitas, preservando o dado registrado. |

## Gates da implementação

Confirmar que a 017 está funcional em `develop`. Usar seu `Competencia.parseInteiro(int)` em Java e `Int.toCompetenciaOrNull()` em Kotlin, com o caso AAAAMM inválido registrado antes da consulta.

Configurar `JAVA_HOME` e `PATH` de cada JVM e preservar os relatórios de cada rodada antes do próximo `clean`.

```powershell
java -version
.\mvnw.cmd -B -ntp clean verify
py -3 scripts/check-bytecode.py
```

Os JarITs assertam `CodeSource` de `VigenciaData`, `VigenciaCompetencia`, `HistoricoVigencias`, `OcorrenciaVigencia`, `TrechoEfetivo` e `Competencia` no JAR core. O Kotlin verifica também as fachadas `VigenciasKt` e `DatasCompetenciasKt` no JAR Kotlin. A suíte de exemplos reaplica os mesmos casos pelo Failsafe. Os exemplos didáticos também rodam com `.\mvnw.cmd test -pl brasil4j-exemplos -am`.

Registrar Surefire, Failsafe, exemplos, Enforcer, ArchUnit, DocLint e JaCoCo ≥90% linhas/≥85% ramos em core e Kotlin. Verificar bytecode 52 dos dois JARs, Dokka e PIT ≥90% no JDK 21.

## Compatibilidade

Empacotar a tag ancestral `v0.3.0` no SHA `ce84367ebafb22d0b75b4d76978d3bb16efb791a` em checkout isolado. Rodar `scripts/check-api-compatibility.py` com japicmp 0.26.1 no JDK 21, sobre core e adaptador. Em JDK 8 e 21, compilar sondas Java e Kotlin com os JARs da tag, executar com o par da tag, trocar para os JARs candidatos, comparar os resultados e recompilar as fontes com os candidatos.

A sonda Java usa `Cnpj.parser` com perfil estrito explícito. A Kotlin usa `toCnpj` e `toJava`. Comparar CNPJs sintéticos numérico e alfanumérico, apresentação canônica/mascarada e categorias de rejeição. Caracterizar separadamente os formatos públicos da 017 nos JARs do SHA de `develop` registrado em T001, com a 017 implementada, e nos JARs candidatos. A v0.3.0 antecede a API temporal.
