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

Na confirmação final em 13/12/2026, o Claude Sonnet examinou `8e3b3f3854e681b2c4589068a362bd53e5112568` e registrou **APROVAR**. O parecer confirmou as três correções da segunda rodada. As rodadas revisaram a documentação anexada. Código atualizado, POMs e resultados de execução ficam para a fase de implementação.

## Speckit Analyze

A conferência confirmou seis requisitos, cinco critérios e 18 tarefas. O contrato distingue o perfil estrutural do RNM, a validade declarada de CRNM e a identificação da fonte histórica.

| Requisito ou critério | Tarefas | Evidência prevista |
|---|---|---|
| FR-001, FR-002, SC-001, SC-002 | T003, T005–T007 | Duas apresentações, zeros, sufixos distintos, gramática ASCII, categorias e formatação. |
| FR-003, SC-003 | T008–T011, T013 | Dependência da 022, vencimento inclusivo, dia único, fim máximo finito, sem termo explícito e rejeição de dados parciais. |
| FR-004, SC-003 | T012, T013 | Rótulos preservados em ambos os consumidores e residência indeterminada sem alterar vencimento finito. |
| FR-005, SC-004 | T006, T009, T011, T013 | Ocultação de número e datas e exposição apenas por operação explícita. |
| FR-006, SC-005 | T007, T011–T017 | Paridade de Java/Kotlin, testes pelos JARs em JDK 8/21 e compatibilidade com v0.3.0. |

Foram conferidos os nove artefatos, links relativos, os 11 IDs de requisitos e critérios e a ordem das 18 tarefas. A comparação encontrou somente Markdown no diff. O protótipo foi verificado por SHA-256 contra o backup. A API publicada de máscara confere a largura completa e os slots ASCII. A Spec 022 está documentada em `develop`, mas a classe `VigenciaData` ainda não está no código integrado. T001 preserva esse pré-requisito de implementação. A tag v0.3.0 e sua ancestralidade foram confirmadas. Nenhum bloqueador documental permanece.

## Evidências futuras

A 028 depende da entrega da 022. A fase documental valida o contrato e o planejamento. A implementação, os JarITs, a compatibilidade e os gates de execução são posteriores. O protótipo preexistente fica preservado localmente.
