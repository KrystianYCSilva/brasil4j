# Quickstart — Número de processo CNJ

## Consumo de fragmentos

Usar fragmentos sintéticos de `infoProcesso` do S-2500. Os quatro casos abaixo compartilham os vetores da [pesquisa](research.md).

| Origem | Campo de referência | Esperado |
|---|---|---|
| `1` | Processo compacto com `J=5` e DV `08`. | Interpretar pelo núcleo CNJ. |
| `3` | Processo compacto com `J=8`, `TR=16` e DV `66`. | Interpretar pelo núcleo CNJ. |
| `2` | Referência sintética `000000000000001`. | Manter os 15 caracteres no fluxo de conciliação. Conferir que o parser CNJ a rejeita por largura numa chamada de controle. |
| `9` | Referência literal de controle. | Encaminhar para tratamento da aplicação e preservar código e referência. |

Para as origens judiciais 1 e 3, comparar os seis campos e a máscara completa em ambos os exemplos. A escolha do fluxo vem antes do parsing. Uma referência judicial ausente retorna ausência no exemplo. Uma referência pontuada ou com largura incorreta recebe rejeição de apresentação pelo exemplo antes do parser, e um DV incorreto em 20 dígitos compactos recebe rejeição do parser. Origem ausente e desconhecida ficam para tratamento da aplicação. Na origem 2, testar ausência do campo, 14 ou 16 dígitos e dígitos Unicode. Esses casos não chegam ao parser CNJ. Nenhum desses controles troca a origem do registro.

Os dois fragmentos judiciais trazem `dtSent=2026-05-20` para demonstrar a seleção de campos da edição. Os testes verificam a gramática, os DVs calculados, os seis campos e a apresentação explícita. O exemplo não valida o evento inteiro.

## Executar após a implementação

1. Em JDK 8 e 21, rodar `./mvnw -B clean verify`, `NumeroProcessoCnjJarIT`, `NumeroProcessoCnjKotlinJarIT` e os exemplos `S2500CnjJavaJarIT` e `S2500CnjKotlinJarIT` em `brasil4j-exemplos`. Os exemplos e fixtures ficam nesse módulo, sob Failsafe. Compilar e executar os consumidores dos JarITs com os JARs em lugar de `target/classes`. Confirmar `codeSource` do valor e da fachada Kotlin.
2. Conferir bytecode 52 em ambos os artefatos com `python scripts/check-bytecode.py`. Registrar JaCoCo por módulo (90% de linhas e 85% de branches), ArchUnit, DocLint nos dois JDKs e PIT (piso de 90%) e Dokka em JDK 21.
3. Confirmar tag `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, ancestral de `origin/develop`. Empacotar em checkout isolado nos dois JDKs e guardar SHA-256 dos JARs da base e do candidato. No JDK 21 usar `python scripts/check-api-compatibility.py <base> . <japicmp-0.26.1.jar> <repositorio-maven>` para core e Kotlin. Se houver release estável posterior no gate de integração, repetir a comparação também contra ela.
4. Em cada JDK, usar `Compat027Java.java` e `Compat027Kotlin.kt` em `work/027-evidence/compatibilidade` para CPF, CNPJ, NIS e composição documental. Compilar contra a base, executar com os JARs da base, trocar pelo par candidato e executar o binário antigo, recompilar com o candidato e executar novamente. Comparar decisões, categorias, códigos, formato e privacidade nos mesmos vetores. Gravar em `specs/027-processo-cnj/analysis.md` o código integral das sondas, os hashes, comandos, classpaths com a stdlib e resultados.
