# Quickstart — Passaporte brasileiro comum

## Fluxo sintético

As linhas abaixo exercitam apenas o campo de identificação e metadados complementares. O literal e os metadados são armazenados em campos distintos da linha do consumidor.

| Tipo, categoria, emissor declarado | Literal sintético | Esperado |
|---|---|---|
| Passaporte, comum, BR | `AB001234` | Número tipado. Série `AB` e algarismos `001234`. |
| Passaporte, comum, BR | `AB-001234` | `INVALID_FORMAT`. Conservar o literal na origem. |
| Passaporte, comum, PT | `AB001234` | Conservar o literal em outro fluxo. |
| Identidade, categoria ausente, BR | `  Doc-001/XY  ` | Conservar inclusive espaços e pontuação. |
| Passaporte, emergência, BR | `AB001234` | Conservar o literal em outro fluxo. |
| Metadados desconhecidos ou ausentes | `AB001234` | Conservar o literal e sinalizar perfil não determinado. |

Parametrizar a última linha com tipo, categoria ou emissor ausentes individualmente e com emissor desconhecido ou fora do ISO alfa-2 declarado, incluindo `br` e `BRA`. Uma indicação de país de origem Brasil com emissor ausente não seleciona o parser. Em passaporte comum BR, número ausente cai em `MISSING`, e número fora do perfil em `INVALID_FORMAT`. Nos outros fluxos, nenhum parser de passaporte roda.

## Validade declarada

A referência de consulta é explícita. Para um intervalo com emissão em 29/02/2024 e vencimento informado em 28/02/2026, conferir dia anterior, início, vencimento e dia seguinte. Repetir com intervalo de um dia e fim em `LocalDate.MAX`. Ausência dos dois limites devolve validade desconhecida. Rejeitar limite isolado, inversão, data inválida ou indicação sem termo sem criar credencial nem divulgar número, datas ou a causa de parsing no diagnóstico. A referência da origem continua disponível para correção.

## Executar após a implementação

1. Confirmar as entregas das Specs 022 e 016 na base. Rodar `./mvnw -B clean verify` em JDK 8 e 21, incluindo os JarITs do core, do Kotlin e os dois do módulo de exemplos sob Failsafe. Compilar e executar contra os JARs empacotados. Conferir `codeSource` de número, credencial, vigência, fachadas Kotlin e `Pais` no exemplo. Registrar execução efetiva por classe e JDK.
2. Conferir bytecode 52 com `python scripts/check-bytecode.py`, JaCoCo por módulo publicado (90% linhas, 85% branches), ArchUnit, DocLint em ambos os JDKs e PIT (piso de 90%) e Dokka em JDK 21.
3. Confirmar `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, ancestral de `origin/develop`. Empacotar a tag em checkout isolado nos dois JDKs e registrar SHA-256 dos JARs da base e do candidato. No JDK 21 usar `python scripts/check-api-compatibility.py <base> . <japicmp-0.26.1.jar> <repositorio-maven>` em core e Kotlin. Repetir contra release estável posterior quando aplicável.
4. Em ambos os JDKs, compilar e rodar `Compat029Java.java` e `Compat029Kotlin.kt` contra a base, executar os mesmos binários no candidato e só então recompilar e executar contra o candidato. Sondar CPF, CNPJ, NIS e composição. Guardar em `analysis.md` código integral, hashes, comandos, classpaths com stdlib e os resultados de parsing, rejeição, apresentação e privacidade.
