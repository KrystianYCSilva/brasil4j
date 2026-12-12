# Validação de consumo — CNH

| Caso | Evidência em Java e Kotlin |
| --- | --- |
| Registro | Ler a forma literal e conferir ausência e formato. Reutilizar a regra explícita do consumidor e conservar os campos de espelho e formulário na origem. |
| Via | O mesmo registro admite duas vias com datas distintas. Validar pontas, dia único, máximo finito e emissão com ausência de vencimento. |
| Janela externa | Reproduzir a [matriz histórica](research.md#vetores-de-consumo) com edição, revisão, referência e estado explícitos. Comparar a validade declarada da via antes e depois da avaliação externa. |
| Sigilo | Conferir marcadores fixos, rejeições sem eco e valores disponíveis por getters e formatter explícitos. |

## Gates de implementação

Confirmar a 022 funcional em `develop` e registrar o SHA completo em T001 antes de qualquer RED. O `develop` atual contém os documentos da 022. O SHA funcional será definido e registrado antes da primeira execução. Em cada JDK, configurar `JAVA_HOME` e `PATH` e preservar os relatórios antes de outro `clean`.

```powershell
java -version
.\mvnw.cmd -B -ntp clean verify
py -3 scripts/check-bytecode.py
```

Os JarITs verificam `RegistroCnh`, `Cnh` e `VigenciaData` no JAR core e `CnhsKt` no JAR Kotlin. Os exemplos didáticos rodam em Surefire e os casos empacotados em Failsafe. Confirmar Enforcer, ArchUnit, JaCoCo ≥90% linhas/≥85% ramos em core e Kotlin, DocLint em JDK 8/21, Dokka e PIT ≥90% no JDK 21.

## Compatibilidade

Empacotar a tag ancestral `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. Aplicar japicmp 0.26.1 nos dois artefatos em JDK 21. Em JDK 8/21, compilar e executar sondas Java/Kotlin da API publicada com os JARs da tag, trocar pelo par candidato, comparar resultados e recompilar. Sondas de CPF e NIS exercitam parsing, rejeições e formatação explícita.

A `v0.3.0` antecede `VigenciaData`. Repetir as sondas de fechamento, bordas e fim máximo finito contra o candidato e o SHA de `develop` com a implementação da 022 escolhido em T001.
