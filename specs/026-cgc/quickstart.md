# Quickstart — CGC

## Cenário de consumo

Um importador lê o campo extraído de uma remessa histórica com a inscrição completa. Exercitar os três CGCs sintéticos de [pesquisa](research.md), conservar origem exemplar `Acervo demonstrativo, ficha A` e datas informadas e pedir a conversão numérica. O vetor final `78` produz CNPJ de canônico idêntico. O vetor final `79` e os 14 zeros mantêm o CGC no acervo com o motivo de rejeição do parser de CNPJ. O cenário inclui vencimento desconhecido e um registro sintético com data declarada de vencimento em 02/07/1999, posterior tanto à transição cadastral como à data registrada pela norma histórica do cartão.

| História | Critérios | Evidência pelos JARs |
|---|---|---|
| US1 | SC-001, SC-003, SC-004 | Zeros preservados, campo ausente, vetores malformados, privacidade e composição de `DocumentFormatter`. |
| US2 | SC-001, SC-003 | CNPJ numérico aceito, rejeição para DV e 14 zeros e preservação da inscrição e do registro de origem. |
| US3 | SC-002, SC-003, SC-004 | Datas ausentes ou conhecidas, ordem inclusive, origem literal e ausência de datas inferidas. |

## Executar após a implementação

1. Rodar `./mvnw -B clean verify` em JDK 8 e 21 e registrar as versões reais. Rodar `CgcJarIT`, `CgcKotlinJarIT` e os exemplos Java/Kotlin da migração sintética. Nos JarITs, compilar consumidores sem `target/classes`, usar os artefatos empacotados e conferir `codeSource` dos tipos e da fachada Kotlin.
2. Conferir bytecode 52 dos JARs com `python scripts/check-bytecode.py`. Registrar ArchUnit, DocLint em ambos os JDKs, Dokka no JDK 21 e JaCoCo por módulo com pisos de 90% de linhas e 85% de branches. Rodar PIT no core em JDK 21 com o perfil `mutation` e o piso do POM de 90%.
3. Confirmar que a tag `v0.3.0` aponta para `ce84367ebafb22d0b75b4d76978d3bb16efb791a` e que esse commit é ancestral de `origin/develop`. Empacotar a tag em checkout isolado nos dois JDKs e registrar SHA-256 dos JARs da base e do candidato. Usar `python scripts/check-api-compatibility.py <base> . <japicmp-0.26.1.jar> <repositorio-maven>` no JDK 21 para core e Kotlin. Antes do gate de integração, reconfirmar a tag estável mais recente aplicável conforme IV.4. Se uma release posterior estiver vigente, repetir também contra ela, mantendo v0.3.0 como referência fixa desta spec.
4. Preparar `Compat026Java.java` e `Compat026Kotlin.kt` em `work/026-evidence/compatibilidade/`, com sondas de CNPJ numérico, alfanumérico e estrutural, CPF, NIS e composição. Em JDK 8 e 21, compilar contra a base, executar com a base, trocar o par de JARs para executar o mesmo binário, recompilar com o candidato e executar novamente. Comparar resultados de parsing, categorias, códigos, formatação e privacidade para os mesmos vetores. Registrar em `specs/026-cgc/analysis.md` o conteúdo reproduzível das sondas, os SHA-256, os comandos, o classpath das execuções incluindo a stdlib e os resultados. Os arquivos de execução em `work/` ficam fora do Git.
