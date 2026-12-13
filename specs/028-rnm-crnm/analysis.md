# Análise — RNM e CRNM

## Origem do escopo

O PRD, a arquitetura e o mapa da v0.4.0 separam identificador, credencial, aceitação institucional e vigência. A [pesquisa](research.md) registra os modelos consultados e o uso público na UEM. A distinção entre falta de dados e fim sem termo e a rejeição de datas incoerentes incorporam os pontos da revisão de requisitos anterior.

## Gate de design

Na primeira rodada, o Claude Sonnet revisou `630865ebe942e65e221e34eab804aa65c8da3c8d` em 13/12/2026 com as lentes BMAD adversarial, casos de fronteira e estrutura. O parecer foi **APROVAR COM AJUSTES**.

| Achado | Tratamento |
|---|---|
| Nulidade no adaptador da 022 | O exemplo decide a indicação sem termo antes da fábrica. Um início isolado sem indicação produz falha em Java e Kotlin e nenhuma CRNM. |
| Fronteira do registro | Fábricas de `Crnm` recebem RNM e vigência tipada. Os dados brutos são rejeitados antes no consumidor e preservados na origem. |
| Slots ASCII da máscara | O desenho documenta `A`, `9` e `X` e as tarefas exigem vetores de Unicode e separadores nas duas apresentações. |
| Diagnósticos | Apresentação de linha oculta e erro de leitura de data sanitizado no exemplo. O contrato da credencial protege o acesso padrão. A vigência obtida explicitamente segue a 022. |
| Proveniência | O critério cobre RNE, DPRNM, rótulos desconhecidos e ausentes. |
| Padrões | O plano explica o papel do Decorator e as alternativas rejeitadas. |

A segunda rodada, no commit `78a6ef3066472290d59829ef293803b24e3f3f72`, confirmou as seis correções e pediu ajustes nas tarefas. O desenho agora distingue JarITs de contrato no core e no adaptador dos testes de consumo no módulo de exemplos. T004 antecipa a ativação de Failsafe, e T012 e T015 exigem execução efetiva. T011 testa a única aresta Kotlin permitida para `VigenciaData`. Os mesmos cenários de proveniência são obrigatórios para Java e Kotlin em T013.

## Evidências futuras

A 028 depende da entrega da 022. A fase documental valida o contrato e o planejamento. A implementação, os JarITs, a compatibilidade e os gates de execução são posteriores. O protótipo preexistente fica preservado localmente.
