# Modelo de dados — Título de eleitor

## TituloEleitor

| Atributo | Tipo | Invariante |
|---|---|---|
| Canônico | `String` | Texto aceito de 5 a 12 dígitos ASCII. Único estado do valor. |
| Sequência derivada | `String` | Prefixo de 1 a 8 posições, zeros preservados. |
| Origem derivada | `String` | Duas posições antes dos verificadores, em `01–28`, inclusive Exterior em `28`. |
| Verificadores informados | `String` | Últimas duas posições, preservadas. |

Igualdade por classe e texto canônico. `0072891` e `000000072891` são valores distintos com a mesma saída fixa. A apresentação não modifica o estado.

## Formato de interoperabilidade

A saída explícita de 12 dígitos tem uma sequência de oito posições preenchida à esquerda e o sufixo original de quatro posições. Um critério externo recebe o valor já aceito e pode produzir uma rejeição com código simbólico.
