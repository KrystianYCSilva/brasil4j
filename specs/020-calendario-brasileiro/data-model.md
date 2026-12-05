# Modelo de dados — Calendário brasileiro

| Campo | Tipo | Invariante |
|---|---|---|
| <a id="edicao-perfil"></a>`EdicaoCalendario.perfil` | `PerfilCalendario` | Obrigatório, delimita as naturezas admissíveis. |
| <a id="edicao-id"></a>`EdicaoCalendario.id` | Texto | Identificador informado e preservado. Ao menos um caractere além de branco ASCII. |
| <a id="edicao-fonte"></a>`EdicaoCalendario.fonte` | Texto | Referência de proveniência informada e preservada. Ao menos um caractere além de branco ASCII. |
| <a id="edicao-cobertura"></a>`EdicaoCalendario.cobertura` | `VigenciaData` | Início e fim obrigatórios e inclusivos, conforme Spec 022. |
| <a id="edicao-ocorrencias"></a>`EdicaoCalendario.ocorrencias` | Mapa interno imutável | Uma ocorrência por data, dentro da cobertura e do perfil. Deriva de uma passagem pelos registros do consumidor. |
| <a id="ocorrencia-data"></a>`OcorrenciaCalendario.data` | `LocalDate` | Obrigatória. |
| <a id="ocorrencia-natureza"></a>`OcorrenciaCalendario.natureza` | `NaturezaDia` | Tipo de ocorrência de dia inteiro ou de expediente parcial. |
| <a id="ocorrencia-rotulo"></a>`OcorrenciaCalendario.rotulo` | Texto | Preserva o rótulo informado, com ao menos um caractere além de branco ASCII. |
| <a id="ocorrencia-hora"></a>`OcorrenciaCalendario.horaLimite` | `LocalTime` opcional | Presente somente no expediente parcial. |
| <a id="ocorrencia-sentido"></a>`OcorrenciaCalendario.sentidoLimite` | `SentidoLimite` opcional | Presente juntamente com a hora, apenas no expediente parcial. |
| <a id="classificacao-data"></a>`ClassificacaoDia.data` | `LocalDate` | Dia consultado, coberto pela edição. O dia da semana é derivado. |
| <a id="classificacao-natureza"></a>`ClassificacaoDia.natureza` | `NaturezaDia` | Natureza da ocorrência ou, na sua ausência, derivada do dia da semana. No nacional fixo, dia ordinário indica ausência de feriado fixo numa data coberta de segunda a sexta. |
| <a id="classificacao-edicao"></a>`ClassificacaoDia.edicao` | `EdicaoCalendario` | Referência da edição consultada. |
| <a id="classificacao-ocorrencia"></a>`ClassificacaoDia.ocorrencia` | `OcorrenciaCalendario` opcional | Presente para a ocorrência da mesma data e edição. |
| <a id="ajuste-estado"></a>`AjusteDiaUtil.estado` | `EstadoAjusteDiaUtil` | Exatamente um dos três estados do contrato, sempre obrigatório. |
| <a id="ajuste-data"></a>`AjusteDiaUtil.data` | `LocalDate` opcional | Presente somente em `ENCONTRADO`, elegível na edição e direção informadas. |

`CalendarioBrasileiro` faz as consultas sobre uma edição imutável. A aplicação declara a edição e a janela, inclusive para cenários locais. A cobertura da edição é independente da data de publicação ou da data em que um consumidor faz a consulta.
