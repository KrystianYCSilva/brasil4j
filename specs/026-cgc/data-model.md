# Modelo de dados — CGC

| Tipo | Estado imutável | Invariantes |
|---|---|---|
| `Cgc` | Texto canônico | Exatamente 14 dígitos ASCII. Todos os zeros são preservados. O formato aceita qualquer combinação de dígitos nessa largura. |
| `RegistroCgc` | `Cgc`, origem textual, emissão opcional, vencimento opcional | Origem obrigatória, literal e com pelo menos um caractere acima de U+0020. Cada data tem presença independente. Com ambas presentes, a emissão deve ser igual ou anterior ao vencimento. |
| `Cnpj` | Tipo já publicado | Quando solicitado, o modo numérico decide se o mesmo canônico pode produzir um CNPJ. |

A identidade de um `Cgc` vem da classe concreta e do canônico. A igualdade de registros leva em conta também origem e datas. O mesmo CGC pode constar em mais de uma fonte. Converter o número cria um resultado independente e conserva a referência documental. Duas datas de um mesmo dia são possíveis. Um vencimento ausente continua desconhecido, e a sucessão cadastral é uma informação histórica separada.
