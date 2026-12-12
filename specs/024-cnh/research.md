# Pesquisa — Registro nacional e validade declarada da CNH

**Conferência** 2026-12-12.

## Fontes de estrutura e validade

| Evidência | Autoridade, edição e alcance |
| --- | --- |
| E024-1 · identificadores | A [Resolução CONTRAN 1.020/2025, arts. 4º, 10 e 11](https://www.gov.br/transportes/pt-br/assuntos/transito/conteudo-contran/resolucoes/Resolucao10202025.pdf) distingue registro nacional (nove caracteres e dois DVs), espelho (nove caracteres e um DV, por documento) e formulário Renach (onze caracteres, começando pela sigla da UF, por serviço). O registro identifica o condutor; a via tem datas próprias. O acesso ao manual de impressão é restrito nos termos do art. 11. O recorte verifica a estrutura numérica e conserva os dois últimos dígitos, sem calcular DV. |
| E024-2 · alfabeto | A [STTU de Natal, consulta BOAT](https://natal.rn.gov.br/sttu/boat), solicita onze dígitos sem pontuação para o registro. A [Resolução nº 23/2025 da Câmara-Executiva Federal de Identificação do Cidadão (CEFIC)](https://www.gov.br/governodigital/pt-br/identidade/cin/arquivos/Resoluo23.pdf/%40%40download/file#page=9) descreve como numérico o campo de registro da CNH no modelo de dados de identificação. A biblioteca fixa o perfil em onze dígitos ASCII; essas fontes corroboram o alfabeto do caso. |
| E024-3 · intercâmbio histórico | O [eSocial S-2200 2.5](https://www.gov.br/esocial/pt-br/documentacao-tecnica/manuais/leiautes-do-esocial-v2-5-nt-19-2020.pdf/%40%40download/file) apresenta largura 12 para `nrRegCnh`. O [ZIP do XSD 2.5 NT 18/2020](https://www.gov.br/esocial/pt-br/documentacao-tecnica/manuais/esquemas_xsd_v02-05-00_nt18.zip), `Esquemas XSD v02.05.00/evtAdmissao.xsd`, restringe `TCnh/nrRegCnh` como `xs:string` de 3 a 12. O campo histórico pode conter dado fora do perfil de registro deste incremento. |
| E024-4 · exame e renovação | [CTB, art. 147](https://www.planalto.gov.br/ccivil_03/leis/l9503compilado.htm), [Lei 15.428/2026](https://www.planalto.gov.br/ccivil_03/_ato2023-2026/2026/lei/l15428.htm) e art. 4º, § 6º da Resolução 1.020 tratam de exame, periodicidade e renovação. O exemplo registra exatamente as datas declaradas e separa a vigência informada da avaliação de outros requisitos. |
| E024-5 · prorrogação histórica | A [Deliberação CONTRAN 279/2026, arts. 1º a 3º e 6º](https://www.gov.br/transportes/pt-br/assuntos/transito/conteudo-contran/deliberacoes/deliberacao2792026.pdf/%40%40display-file/file), aprovada pela [Resolução CONTRAN 1.033/2026](https://www.gov.br/transportes/pt-br/assuntos/transito/conteudo-contran/resolucoes/resolucao10332026.pdf/%40%40display-file/file), trata de vencimentos de 05/06/2026 a 08/12/2026, prorroga até 09/12/2026 e exclui direito de dirigir suspenso ou cassado. A deliberação vigora desde a publicação em 09/09/2026. O prazo de renovação posterior do art. 2º, § 1º tem finalidade própria. |

A fonte informa qual campo está sendo importado. Um token de onze dígitos em outro campo pode satisfazer a mesma forma. O exemplo seleciona o campo nomeado de registro e preserva espelho e formulário no dado de origem. A interpretação sintética também aceita onze zeros e repetições, conforme o recorte exclusivamente estrutural.

## Consumo na UEM

O [Manual da CVU do Vestibular de Inverno 2026](https://www.vestibular.uem.br/manuais/manual_candidato_62.pdf#page=20) inclui CNH com foto para identificação em prova e condiciona a apresentação digital ao aplicativo oficial. A [DAA](https://daa.uem.br/estude-na-uem/graduacao/sistema-de-selecao-unificada-sisu) lista a CNH como alternativa de identificação na matrícula Sisu. São usos públicos da carteira nos processos da instituição. As fontes não informam se número de registro, espelho ou vencimento são persistidos.

## Vetores de consumo

Uma via sintética emitida em 05/06/2025 e vencida em 04/06/2028 inclui ambas as bordas. A véspera da emissão e 05/06/2028 ficam fora. Uma segunda via do mesmo registro usa outro vencimento, preservado literalmente. Uma fonte com emissão e sem vencimento conserva apenas a emissão.

O exemplo histórico usa `HistoricoVigencias.porData` com chave de edição fornecida pelo consumidor. A revisão zero está vazia e a revisão um registra o ato e sua origem para a janela inclusiva de 09/09/2026 a 09/12/2026. Uma consulta recebe data e revisão separadamente. A reprodução conserva a janela escolhida no exemplo, sem projetar o ato sobre referências anteriores à sua publicação. A situação externa é a informada para a própria referência. O exemplo confere, em ordem, a janela do ato, a presença do vencimento, a faixa de vencimentos e se a consulta ocorre após o vencimento declarado. Dentro da validade declarada, a extensão ainda não é necessária. Ao avaliar uma extensão, estado ausente gera dados insuficientes. Direito suspenso ou cassado exclui o caso. Em qualquer cenário, o campo de vencimento declarado permanece igual.

| Vencimento declarado | Referência | Estado informado | Resultado na revisão 1 |
| --- | --- | --- | --- |
| 05/06/2026 | 08/09/2026 | Sem suspensão ou cassação | Fora da janela do ato |
| 05/06/2026 | 09/09/2026 | Sem suspensão ou cassação | Aplica-se ao recorte |
| 08/12/2026 | 08/12/2026 | Suspenso | Dentro da validade declarada, extensão desnecessária |
| 08/12/2026 | 09/12/2026 | Sem suspensão ou cassação | Aplica-se ao recorte |
| 08/12/2026 | 10/12/2026 | Ausente | Fora da janela do ato |
| 04/06/2026 | 09/09/2026 | Sem suspensão ou cassação | Fora da faixa de vencimentos |
| 09/12/2026 | 09/12/2026 | Sem suspensão ou cassação | Fora da faixa de vencimentos |
| 05/06/2026 | 09/12/2026 | Suspenso | Excluído do recorte |
| 05/06/2026 | 09/12/2026 | Cassado | Excluído do recorte |
| 05/06/2026 | 09/12/2026 | Ausente | Dados insuficientes |
| Ausente | 09/12/2026 | Sem suspensão ou cassação | Dados insuficientes |

A consulta de 09/12/2026 com vencimento em 08/12/2026 e estado elegível, repetida na revisão zero, retorna ausência de ato no histórico. A consulta de 08/09/2026 na revisão um permanece fora da janela. A projeção do período da via começa na emissão por decisão do modelo, preservando a diferença entre duas vias do mesmo registro.

O retorno do exemplo descreve o recorte histórico da prorrogação. Habilitação, prazo para renovar, aceitação pela UEM e permissão para dirigir são decisões contextualizadas pelo consumidor.
