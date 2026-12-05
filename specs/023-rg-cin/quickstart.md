# Validação de consumo — RG legado e CIN

| Caso | Evidência esperada |
| --- | --- |
| RG histórico | Os limites Unicode e o literal do fragmento batem com o [perfil documentado](research.md#formato-histórico-e-identificação). Ausência e formato retornam categorias distintas. A regra posterior vê metadados somente após aceitação estrutural. Conferir códigos por órgão e UF e o resultado de U+180E em ambos os JDKs. |
| CIN | Configurar o CPF no modo numérico e compor a forma desconhecida, finita ou sem termo. Consultar ambas as pontas, dia único e fim máximo finito. |
| Origem e transição | Recusar declaração parcial e preservar os modelos. Consultar 28 e 29 de fevereiro e 1º de março de 2032, e os dois aniversários em torno do corte etário. O consumidor fornece datas e edição. |
| Privacidade | Saídas padrão e erros nativos convivem com leitura explícita de número, CPF, expedição e validade. |

## Gates de implementação

Confirmar a 022 funcional em `develop` e guardar o SHA escolhido em T001. Configurar `JAVA_HOME` e `PATH` em cada JVM e preservar os relatórios de cada rodada.

```powershell
java -version
.\mvnw.cmd -B -ntp clean verify
py -3 scripts/check-bytecode.py
```

Os JarITs afirmam `CodeSource` de `NumeroRgLegado`, `RgLegado`, `Cin`, `Cpf` e `VigenciaData` no JAR core conforme a história. Kotlin verifica `RgsLegadosKt` e `CinsKt` no adaptador. Os exemplos novos rodam em Surefire e seus equivalentes em Failsafe provam o consumo empacotado. Rodar PIT ≥90% no 21, JaCoCo ≥90% linhas e ≥85% ramos em core/adaptador, ArchUnit, DocLint nos dois JDKs e Dokka no 21.

## Compatibilidade

O SHA `ce84367ebafb22d0b75b4d76978d3bb16efb791a` da tag final `v0.3.0` rege compatibilidade pública. Empacotar em checkout isolado e rodar `scripts/check-api-compatibility.py` com japicmp 0.26.1 no JDK 21. Nos JDKs 8/21, compilar sondas Java e Kotlin contra os JARs da tag, trocar pelo par candidato para comparar as saídas e recompilar o fonte. Exercitar CPF nos modos publicados, canônico, máscara, rejeição e ocultação.

A `v0.3.0` antecede `VigenciaData`. Comparar também a 022 funcional do SHA de `develop` escolhido em T001 com o candidato, incluindo pertencimento inclusivo e fim máximo finito versus sem termo.
