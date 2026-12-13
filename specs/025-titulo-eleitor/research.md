# Pesquisa — Título de eleitor

**Fontes conferidas em** 2026-12-13

## Estrutura e origem

A referência é a redação compilada do art. 36, consultada em 13/12/2026. O art. 140 prevê vigência a partir da publicação. O TSE registra a publicação no DJe de 05/11/2021 e a republicação em 10/12/2021. [Registro de publicação e art. 140](https://www.tse.jus.br/legislacao/codigo-eleitoral/normas-editadas-pelo-tse/resolucao-no-23-659-de-26-de-outubro-de-2021)

O art. 36, parágrafo único, alíneas a–c, descreve a sequência de até oito posições, o código de origem de duas posições e os dois verificadores. A emissão despreza os zeros à esquerda da sequência. A tabela do TSE atribui `06` ao Paraná e `28` ao Exterior (ZZ). A origem da inscrição é um dado distinto do domicílio eleitoral atual. [Resolução TSE 23.659/2021, texto compilado](https://www.tse.jus.br/legislacao/compilada/res/2021/resolucao-no-23-659-de-26-de-outubro-de-2021)

O perfil da biblioteca usa 5 a 12 dígitos ASCII e exige sequência não vazia. O mínimo de cinco e a exigência de ASCII são escolhas do perfil de interoperabilidade. Os quatro últimos dígitos determinam a divisão. A sequência pode conter zeros, inclusive uma sequência formada somente por zeros. Os códigos 01 a 28 seguem a tabela eleitoral e permanecem textuais.

## Dígitos verificadores

A resolução identifica o Módulo 11 e as parcelas do cálculo de cada verificador. As fontes oficiais consultadas não confirmaram em conjunto os pesos, o tratamento dos restos, as exceções e os vetores necessários para reproduzir o algoritmo. O perfil conserva os dois algarismos recebidos. O consumidor pode acrescentar critérios com proveniência própria por `ValidationRule`. A política usada nos testes é sintética. [Resolução TSE 23.659/2021, art. 36](https://www.tse.jus.br/legislacao/codigo-eleitoral/normas-editadas-pelo-tse/resolucao-no-23-659-de-26-de-outubro-de-2021)

## Uso e interoperabilidade

O manual de matrícula de cotas arquivado pela UEM em Ingresso 2024 solicita cadastrar os dados do título no Menu de Matrícula. O exemplo reproduz a leitura de inscrições sintéticas. O manual comprova a coleta do dado nessa edição e não especifica o algoritmo ou a largura usada pelo sistema. [Manual de matrícula da UEM, item 4.11](https://daa.uem.br/estude-na-uem/graduacao/ingressos-anteriores/ingresso-2024/manual-de-matricula-cotas-para-negros-1.pdf#page=9)

A pergunta 8 do Sisen v4.0 orienta preencher o campo com zeros à esquerda até 12 posições. Ela fundamenta a apresentação opcional de largura fixa do exemplo de exportação. [Receita Federal, Perguntas e Respostas Sisen v4.0, p. 6](https://www.gov.br/receitafederal/pt-br/assuntos/orientacao-tributaria/beneficios-fiscais/documentos/perguntas-e-respostas-sisen.pdf/@@download/file#page=6)

## Vetores sintéticos

| Entrada | Sequência | Origem | DVs informados | Saída fixa |
|---|---|---|---|---|
| `10100` | `1` | `01` | `00` | `000000010100` |
| `120600` | `12` | `06` | `00` | `000000120600` |
| `0072891` | `007` | `28` | `91` | `000000072891` |
| `000000072891` | `00000007` | `28` | `91` | `000000072891` |
| `02891` | `0` | `28` | `91` | `000000002891` |

`10000` e `12900` têm origem inválida. `2891` e `0000000012891` têm 4 e 13 posições. A regra sintética veta sufixo `00`, aceita `91` e só recebe objetos estruturalmente aceitos. Dígito Unicode (`00728９1`), separador (`007-2891`) e espaço também ficam fora da gramática. Os vetores de aceitação não pressupõem verificação de DV ou inscrição existente.
