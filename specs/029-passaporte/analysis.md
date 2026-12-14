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

Na confirmação final em 13/12/2026, o Claude Sonnet examinou `d2e5ab8f730348e3cb1cb7f61ba270b852c7fe61` e registrou **APROVAR**. A aprovação cobre a consistência documental. A implementação e a execução futura dos gates dependem dos pré-requisitos de cada módulo.

## Speckit Analyze

A análise confirmou seis requisitos, cinco critérios e 18 tarefas. A matriz liga os comportamentos ao código e aos testes que serão produzidos na fase autorizada.

| Requisito ou critério | Tarefas | Evidência prevista |
|---|---|---|
| FR-001, SC-001 | T003, T005–T007 | Série, seis dígitos, zeros, ASCII estrito, ausência e preservação do número. |
| FR-002, SC-002 | T008–T011, T013 | Período desconhecido ou finito, datas inclusivas, dia único e dados incoerentes rejeitados. |
| FR-003, FR-004, SC-003 | T003, T012–T015 | Tipo, categoria e emissor determinam o fluxo. O campo geral permanece literal em todos os resultados. |
| FR-005, SC-004 | T006, T009, T011–T013 | Número e datas ocultos no valor, resultado e diagnósticos. Apresentação integral via operações explícitas. |
| FR-006, SC-005 | T007, T011–T017 | Paridade de Java e Kotlin, JARs em JDK 8/21 e compatibilidade com a v0.3.0. |

O `check-prerequisites.ps1` encontrou os nove artefatos. Foram verificados os 11 IDs de FR/SC, ordem das tarefas, links relativos, escopo do diff e SHA-256 do protótipo preservado. Os slots ASCII do componente reaproveitado foram conferidos no código publicado. A tag v0.3.0 resolve para a base planejada e é ancestral de `develop`. As APIs `VigenciaData` e `Pais` ainda não estão implementadas na base integrada. T001 e T012 mantêm o pré-requisito da 022 para o núcleo e da 016 para o exemplo. Sem bloqueadores documentais.

## Evidências futuras

A Spec 022 fornece a vigência no core. A Spec 016 fornece o país apenas nos exemplos. As entregas de código e os resultados de testes são tarefas posteriores. O protótipo local fica preservado fora do diff.
