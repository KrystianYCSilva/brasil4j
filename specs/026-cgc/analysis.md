# Análise — CGC

## Origem do escopo

A 026 parte do PRD e da arquitetura da v0.4.0. Reutiliza o CNPJ publicado e conserva a evidência documental em um valor separado. A revisão de requisitos anterior apontou ausência e vazio no campo CGC e origem em branco. Os desfechos foram explicitados na spec e no contrato atuais. A [pesquisa](research.md) confere fontes de períodos e escopos distintos.

## Gate de design

Na primeira rodada, o Claude Sonnet examinou `27ef610dd6bef3c3df13844a1bf9d008c2ef883a` em 13/12/2026 com as lentes de crítica adversarial, casos de fronteira e estrutura e as regras do Design Quality Gate. O parecer foi **APROVAR COM AJUSTES**, sem achado de severidade alta.

| Área | Resolução dos achados |
|---|---|
| Padrões e reuso | O plano justifica as alternativas descartadas e o teste de máscara/ASCII. |
| Gate de compatibilidade | A v0.3.0 permanece fixa. Uma versão estável posterior aciona uma segunda comparação para cumprir IV.4. As sondas ficam reproduzíveis no relatório. |
| Entregas e dependências | A documentação de fontes, changelog e o teste de arquitetura constam no plano e nas tarefas. O pacote CGC depende apenas de `Cnpj` e `CnpjValidationMode` de CNPJ. |
| Datas e metadados | A condição de ordem é obrigatória. Um vencimento sintético de 02/07/1999 testa que a API conserva o campo após a data de transição e o prazo histórico do cartão. |
| Falhas e privacidade | O contrato fixa a ordem de validação do registro, exemplifica o limite U+0020 e cobre a ocultação do resultado da conversão aceita. |
| Registro da revisão | O parecer identifica modelo, commit e data. A aplicação dos ajustes e a matriz de tarefas seguem para a rodada de confirmação. |

Na segunda rodada, o Claude Sonnet examinou `0730749302c431580adb192b5d1f333f6acbce2b` em 13/12/2026 e registrou **APROVAR**, sem bloqueadores. A revisão usou os anexos documentais. Aceitei a sugestão de antecipar a restrição ArchUnit para T008, quando a primeira dependência do CGC em CNPJ for introduzida. T015 mantém o registro em documentação.

## Speckit Analyze

A conferência confirmou cinco requisitos, quatro critérios mensuráveis e 18 tarefas. O [contrato](contracts/api.md) mantém o perfil estrutural, a delegação ao CNPJ numérico e o registro documental como comportamentos observáveis distintos.

| Requisito ou critério | Tarefas | Evidência planejada |
|---|---|---|
| FR-001, FR-002, SC-001, SC-004 | T003, T005–T009 | Campo completo, preservação dos zeros, ausências e rejeições, com equivalência ao parser numérico na conversão. |
| FR-003, SC-001, SC-003 | T008–T010, T012 | Modo numérico explícito, resultado equivalente e preservação do registro sem consulta externa. |
| FR-004, SC-002, SC-003, SC-004 | T011–T014 | Origem literal, datas independentes e ordem inclusiva, metadados sem inferência. |
| FR-005 | T006–T009, T011, T013 | Diagnósticos sem inscrição, origem ou datas e diferença entre o resultado oculto e a extração explícita do valor. |

A sequência conserva o RED/GREEN por invariante e cobre consumo Java e Kotlin em JDK 8 e 21 (T016). A política F-05, as somas ponderadas dos vetores, o slot ASCII de `DocumentMask` e o resultado do modo numérico publicado foram conferidos. A tag v0.3.0 e sua ancestralidade foram confirmadas. T017 prevê as três dimensões de compatibilidade e reconfirma a última versão estável aplicável.

O `check-prerequisites.ps1` encontrou os nove artefatos. Foram conferidos links relativos, IDs e o diff exclusivamente documental. Os três protótipos foram comparados ao backup por SHA-256. Sem bloqueadores documentais. As tarefas de implementação e execução permanecem abertas.

## Evidências futuras

Implementação, TDD, testes pelos JARs em JDK 8 e 21 e a comparação com v0.3.0 estão programados. Os protótipos locais ficam separados do conjunto de artefatos documentais.
