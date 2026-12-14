# Validação de consumo — Município e CEP

## Cenário sintético

1. Compor `4115200` e `" Maringá "`. Esperar UF PR, acento e espaços preservados. Usar também `0012345` com o nome `Exemplo` e esperar UF ausente. Confrontar base Java e subtipos Java/Kotlin que acrescentam metadados, com igualdade e hash pelo par código–nome.
2. Interpretar `01311000` e `01311-000`. Esperar canônico `01311000`, igualdade entre as duas entradas e saída explícita `01311-000`. O vetor dos Correios testa apresentação. A seleção de um CEP para um endereço fica com o consumidor.
3. Exercitar código municipal ausente, nome vazio, nome somente com NBSP ou U+0085 e nome com conteúdo literal. Para o CEP, cobrir nulo, vazio, forma parcial, espaços e Unicode. Conferir diagnósticos fixos. `Cep.toString()` retorna publicamente o canônico. O teste de privacidade se aplica à exceção de leitura.

## Executar após a implementação

1. Em JDK 8 e 21, rodar `./mvnw -B clean verify`. Registrar Surefire e Failsafe, inclusive contagem positiva por classe para os consumidores Java/Kotlin e os exemplos do módulo `brasil4j-exemplos`. Compilar e executar os consumidores com os JARs em lugar de `target/classes`. Conferir por `codeSource` o core e a fachada ou wrapper Kotlin.
2. Em ambos os JDKs, conferir bytecode 52 com `python scripts/check-bytecode.py`, JaCoCo por módulo publicado (90% linhas, 85% branches), DocLint e ArchUnit. Em JDK 21, rodar PIT (piso de 90%) e Dokka. O JarIT Java abre o JAR do core carregado e observa a licença e o aviso de White_Space Unicode 15.1.
3. Confirmar `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, ancestral de `origin/develop`. Empacotar a tag em checkout isolado nos dois JDKs e registrar SHA-256 da base e do candidato. No JDK 21, usar `python scripts/check-api-compatibility.py <base> . <japicmp-0.26.1.jar> <repositorio-maven>` em core e Kotlin.
4. Em ambos os JDKs, executar `Compat030Java.java` e `Compat030Kotlin.kt`. Compilar com a base, executar na base, rodar o mesmo binário com o par candidato e só então recompilar e rodar com o candidato. Caracterizar `CodigoMunicipio`, `Uf`, máscara e os resultados da API publicada. Guardar em `analysis.md` o código integral das sondas, hashes, classpaths, comandos e resultados. Se a tag estável mais recente diferir da v0.3.0, repetir japicmp e sondas nos mesmos JDKs com a nova base.
