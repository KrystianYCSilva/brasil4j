# Análise — Passaporte brasileiro comum

## Origem do escopo

A 029 segue o PRD da v0.4.0. O formato da PF, os limites da validade declarada e a fronteira do campo do Censo foram conferidos por fontes independentes em [pesquisa](research.md). A documentação define período fechado ou desconhecido e rejeita a inversão e a declaração sem termo, conforme as lacunas identificadas na rodada anterior de requisitos.

## Gate de design

O Claude Sonnet revisou `55c37b8a68d3276aa9f772db4dbf12b35f1998a6` em 13/12/2026, em somente leitura, com as lentes BMAD adversarial, casos de fronteira e estrutura. O parecer foi **APROVAR COM AJUSTES**, sem achado de severidade alta.

| Achado | Resolução |
|---|---|
| Perfis de caracteres | A spec e as tarefas incluem letras e dígitos trocados de posição, caracteres não ASCII visualmente semelhantes e campo só com espaços. |
| Decisão no exemplo | O quickstart fixa rótulos exatos, precedência e desfechos comuns a Java/Kotlin. |
| Privacidade | A garantia cobre os novos valores, as linhas e os resultados do exemplo. O período exposto deliberadamente segue a 022. |
| Estado de origem | O modelo inclui início, fim e indicação sem termo. Declaração sem termo é rejeitada mesmo sem limites. |
| Compatibilidade | O gate sempre compara com a última release estável e mantém a v0.3.0 como referência fixa. |

Na segunda rodada, o Claude Sonnet revisou `08a50df982f3bbf8af4ba67258118914e6ccf10b` e confirmou as cinco correções com três ajustes de consistência. A comparação contra release posterior agora inclui japicmp e sondas Java/Kotlin em JDK 8/21. Os dois exemplos exigem seleção, número e datas nessa ordem e testam falhas concorrentes. O quickstart fixa cinco desfechos compartilhados.

## Evidências futuras

A Spec 022 fornece a vigência no core. A Spec 016 fornece o país apenas nos exemplos. As entregas de código e os resultados de testes são tarefas posteriores. O protótipo local fica preservado fora do diff.
