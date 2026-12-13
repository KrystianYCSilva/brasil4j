# Modelo de dados — Processo CNJ

`NumeroProcessoCnj` armazena um único texto canônico de 20 dígitos ASCII, com DV já conferido. Os seis campos são derivados como trechos textuais.

| Campo | Posições inclusivas, base 1 | Largura | Significado |
|---|---:|---:|---|
| Sequencial | 1–7 | 7 | Identificador sequencial do processo |
| DV | 8–9 | 2 | Verificadores na posição documental |
| Ano | 10–13 | 4 | Ano de ajuizamento informado |
| Segmento | 14 | 1 | Segmento do Judiciário informado |
| Tribunal | 15–16 | 2 | Código informado do tribunal ou da circunscrição |
| Unidade de origem | 17–20 | 4 | Código informado da unidade |

O valor é imutável. Igualdade por classe e canônico. A representação mascarada e a compacta de um mesmo número produzem o mesmo valor. Os códigos permanecem texto e conservam zeros. O fragmento de evento é insumo do exemplo, e sua origem nunca é inferida a partir dos dígitos do processo.
