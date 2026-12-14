# Verificação da v0.3.2

## Atualizações isoladas

A árvore de cada sonda foi extraída da candidata da v0.3.1 (commit `12558db`). A comparação com a tag v0.3.1 (`422f8a3`) confirmou árvores idênticas antes da combinação.

| Mudança | Prova isolada |
| --- | --- |
| Enforcer 3.7.0 | `validate` de todo o reator em JDK 8. |
| Javadoc 3.12.0 | `clean verify` do core em JDK 8 com `doclint=all` no POM. |
| Failsafe 3.6.1 | `clean verify` de core e Kotlin em JDK 8, incluindo os JarITs. |
| Kotlin 2.4.21 | `clean verify` de todo o reator em JDK 21, incluindo Dokka. |
| JUnit BOM 5.14.5 | `clean verify` de todo o reator em JDK 8. O [JUnit 6.1.3 exige Java 17](https://docs.junit.org/6.1.3/overview.html#supported-java-versions). |

## Candidata combinada

`mvnw -B -ntp clean verify` passou com Corretto 8 e 21. Foram 22.561 casos em cada JDK, zero falhas, erros ou ignorados. A descoberta manteve a contagem da v0.3.1.

| Suíte | Casos por JDK |
| --- | ---: |
| Core, Surefire 3.5.3 | 22.167 |
| Core, Failsafe 3.6.1 | 119 |
| Kotlin, Surefire 3.5.3 | 83 |
| Kotlin, Failsafe 3.6.1 | 115 |
| Exemplos Java e Kotlin, Surefire 3.5.3 | 77 |

Surefire executa os testes unitários e os exemplos. Failsafe executa os testes de integração durante `verify` contra os JARs. A atualização do Failsafe preservou essas execuções e as asserções de origem de classe. O Surefire 3.5.3 foi mantido porque a atualização proposta no PR #33 é específica do Failsafe e a suíte unitária continuou compatível com o novo BOM do JUnit. JaCoCo, ArchUnit, DocLint e Dokka passaram no escopo de cada JDK. O PIT local com JUnit BOM 5.14.5 passou com 91% (1.897 de 2.076 mutações). O job de mutação é um check obrigatório de main e develop.

## Compatibilidade dos JARs

- Os JARs do core e do adaptador têm bytecode 52, conferido por `scripts/check-bytecode.py`.
- `scripts/check-api-compatibility.py` e japicmp 0.26.1, em JDK 21, passaram contra v0.3.0 (`ce84367`) e v0.3.1 (`422f8a3`). A atualização altera os metadados Kotlin de 2.3 para 2.4.
- Em JDKs 8 e 21, consumidores Java e Kotlin foram compilados contra as duas tags e a candidata. O compilador da sonda Kotlin foi fixado em **2.3.10**, com alvo JVM 1.8 e verificações de metadados ativas. Cada consumidor compilado com uma tag foi executado com os JARs da própria tag e depois com os JARs candidatos, preservando as saídas de CPF, CNPJ e NIS.
- Em execução, a dependência transitiva do adaptador passa a ser a stdlib 2.4.21. A sonda usou a stdlib correspondente a cada JAR Kotlin. A evidência de compatibilidade de fonte cobre Kotlin 2.3.10.

O Claude aprovou a revisão documental com ajustes após receber a matriz das sondas. A justificativa das versões dos plugins e o resultado do PIT respondem aos dois achados finais.
