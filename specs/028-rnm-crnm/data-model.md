# Modelo de dados — RNM e CRNM

| Tipo | Estado | Identidade e fronteira |
|---|---|---|
| `Rnm` | Oito caracteres ASCII canônicos | Classe e texto compacto. A forma impressa do mesmo valor usa hífen antes do sufixo. |
| `Crnm` | `Rnm` e `Optional<VigenciaData>` | Igualdade pelo registro e a vigência. Emissão, documento físico específico e situação migratória não integram o estado. |
| Linha de origem | Tipo, texto literal e campos documentais informados | Pertence ao consumidor do exemplo. Conservar RNE, DPRNM, tipo desconhecido e tipo ausente sem inferir o tipo pelo texto. |

A validade da CRNM pertence ao valor composto. Período ausente, fechado e sem termo conservam significados distintos. Um fim máximo finito ainda está presente. A validade da residência ou a aceitação legal do documento pode ter evidência própria no sistema consumidor, sem alterar esse estado.
