# Validação de consumo — Chave de NF-e e NFC-e

| Caso | Evidência esperada em Java e Kotlin |
|---|---|
| Numérico, modelo 55 | Interpretar o primeiro vetor da [pesquisa](research.md). Conferir as nove parcelas, zeros, modelo e emitente `Cnpj`. |
| Alfanumérico, modelo 65 | Interpretar o vetor com `12ABC34501DE35` e DV global 8. A entrada alfanumérica falha em NUMERICO. Uma chave só numérica com o mesmo modelo funciona no perfil ALFANUMERICO. |
| DVs distintos | Devolver a mesma categoria e códigos `DV_CHAVE` e `DV_EMITENTE` conforme os vetores, incluindo erro duplo e o bloqueio dos 14 zeros. |
| C100 | Ler o campo 09 da linha sintética EFD 3.2.2. Conferir a chave válida, a chave de modelo 57 com DV coerente e a chave de modelo 55 com DV divergente, mantendo o modelo 55 no campo 05 do registro. |

## Gates após a implementação

Configurar `JAVA_HOME` e `PATH` e repetir em JDK 8 e 21, preservando os relatórios antes de outro `clean`.

```powershell
java -version
.\mvnw.cmd -B -ntp clean verify
py -3 scripts/check-bytecode.py
```

Os JarITs nos módulos core e Kotlin verificam `ChaveNfe` e `Cnpj` no `brasil4j-core-*.jar` e, no consumo Kotlin, a fachada `ChavesNfeKt` no `brasil4j-kotlin-*.jar`. Os JarITs de C100 no módulo de exemplos repetem os três casos dos testes didáticos e conferem as mesmas origens do `CodeSource`. Os testes didáticos também executam com `.\mvnw.cmd test -pl brasil4j-exemplos -am`. A matriz cobre Surefire, Failsafe, exemplos, JaCoCo ≥90% linhas e ≥85% ramos em core e Kotlin, ArchUnit, DocLint 8/21 e Dokka no 21. Rodar PIT no JDK 21 com piso efetivo de 90% no POM.

## Compatibilidade com a v0.3.0 final

Confirmar a tag `v0.3.0`, `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, e sua ancestralidade. Empacotar a tag em checkout isolado. Rodar `scripts/check-api-compatibility.py` com japicmp 0.26.1 no JDK 21 sobre os dois artefatos.

Em Java e Kotlin, compilar sondas da API publicada que exercitam CNPJ numérico e alfanumérico, aceitação em `FORMAT_ONLY` e rejeição do mesmo DV em modo estrito. Incluir canônico, máscara e categoria da rejeição. As sondas Java usam `Cnpj.parser`; as Kotlin usam `toCnpj`, `toJava` e o parser publicado. Em ambos os JDKs, executar os binários da tag com seus JARs, trocar para os candidatos, comparar as saídas e recompilar as fontes. Registrar precisão da JVM, origem dos JARs, comandos e resultados em [analysis.md](analysis.md).
