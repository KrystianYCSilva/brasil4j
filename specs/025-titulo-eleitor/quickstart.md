# Quickstart — Título de eleitor

## Cenário de consumo

O cadastro sintético recebe `10100`, `120600`, `0072891`, `000000072891` e uma entrada malformada. Conferir em Java e Kotlin a leitura das partes, incluindo a origem Exterior em `28`, e a conservação literal. Quando o destino exige 12 posições, as duas últimas inscrições aceitas geram `000000072891` sem se tornarem valores iguais. A regra sintética veta o sufixo `00`, mantém o caso de Exterior e não roda para entrada rejeitada pelo parser.

| História | Critérios | Verificação |
|---|---|---|
| US1 | SC-001, SC-003, SC-004 | 100 códigos de origem, extremos, ausências, ASCII e ocultação. Conferir campos e categoria em ambas as linguagens. |
| US2 | SC-002, SC-004 | Todas as larguras válidas, 4 e 13 inválidas, saída fixa estável e duas entradas distintas com a mesma saída. |
| US3 | SC-003, SC-004 | Política aceita, rejeição com motivo e código, contagem de chamadas e mensagem genérica. |

## Executar após a implementação

1. Executar `./mvnw -B clean verify` em JDK 8 e 21. Registrar a versão real, os resumos de Surefire e Failsafe, JaCoCo (pisos de 90% de linhas e 85% de branches), ArchUnit e DocLint. Conferir Dokka em JDK 21.
2. Em ambos os JDKs, executar `TituloEleitorJarIT` e `TituloEleitorKotlinJarIT` com os consumidores compilados sem `target/classes`. Confirmar `codeSource` do valor e do adaptador. Executar os exemplos Java e Kotlin em `brasil4j-exemplos`. Conferir bytecode 52 dos dois artefatos com `python scripts/check-bytecode.py`.
3. Em JDK 21, executar `./mvnw -B -pl brasil4j-core -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage` e conferir o resultado contra o piso configurado de 90%.
4. Fixar `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. Conferir o SHA da tag e o back-merge que já torna esse commit ancestral de `origin/develop`, empacotar a tag em checkout isolado em cada JDK na matriz de consumo e registrar SHA-256 dos JARs da base e do candidato e comparar core e Kotlin contra o candidato com `python scripts/check-api-compatibility.py <base> . <japicmp-0.26.1.jar> <repositorio-maven>` no JDK 21. Em JDK 8 e 21, recompilar consumidores Java/Kotlin antigos e executar os binários compilados contra a v0.3.0 com os dois pares de JARs. Comparar nos mesmos vetores de CPF, CNPJ, NIS e composição as decisões, categorias de rejeição e apresentações antigas. Registrar as versões, comandos, contagens e evidências no relatório.

As sondas `Compat025Java.java` e `Compat025Kotlin.kt` ficam em `work/025-evidence/compatibilidade/`, fora do produto. Cada uma emite a mesma sequência de resultados ao rodar com a base e com o candidato. Compilar a sonda contra a base, executar com a base, trocar os JARs e executar o mesmo binário, depois recompilar e executar contra o candidato. Fornecer a stdlib esperada ao consumidor Kotlin e anexar ao relatório de análise o conteúdo, os SHA-256 e os comandos das duas sondas e registrar o classpath efetivo das três execuções por linguagem e JDK.
