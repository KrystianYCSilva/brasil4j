# Modelo de dados — Registro nacional e CNH

| Campo | Tipo | Invariante |
| --- | --- | --- |
| <a id="registro-canonico"></a>`RegistroCnh.valorCanonico` | `String` | Exatamente 11 dígitos ASCII, forma contínua, zeros preservados. |
| <a id="cnh-registro"></a>`Cnh.registro` | `RegistroCnh` | Obrigatório. Mesmo registro pode compor vias distintas. |
| <a id="cnh-emissao"></a>`Cnh.emissao` | `LocalDate` | Obrigatória, preservada com ou sem vencimento. |
| <a id="cnh-vencimento"></a>`Cnh.vencimento` | `Optional<LocalDate>` | Derivado do fim declarado. Presente quando há vencimento explícito ≥ emissão. |
| <a id="cnh-vigencia"></a>`Cnh.validadeDeclarada` | `Optional<VigenciaData>` | Fechada e inclusiva quando há vencimento, inclusive no maior valor representável. Vazia quando há só emissão. |
| <a id="origem-campo"></a>`ExemploCnh.campoDeOrigem` | Campo identificado pelo consumidor | Registro nacional, espelho ou formulário Renach permanecem distintos na origem. |
| <a id="origem-referencia"></a>`ExemploCnh.referencia` | `LocalDate` | Explícita para avaliar a janela e o vencimento no exemplo histórico. |
| <a id="origem-estado"></a>`ExemploCnh.estadoExterno` | Estado do exemplo | Sem suspensão/cassação, suspenso, cassado ou ausente. Entrada da política histórica, externa ao valor. |

A igualdade do registro é canônica. A igualdade da via usa registro e datas declaradas. A origem e o ato são dados do exemplo consumidor.
