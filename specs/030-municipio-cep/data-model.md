# Data model — Município e CEP

| Valor | Estado | Invariante e relacionamento |
| --- | --- | --- |
| `Municipio` | `CodigoMunicipio codigo` e `String nome`, privados e finais | Código obrigatório conforme Spec 005. Nome obrigatório, com ao menos um ponto fora da lista White_Space fixada. Igualdade e hash usam código e texto literal. |
| UF derivada | `Optional<Uf>` obtido do código | O prefixo determina a presença. UF desconhecida não invalida o objeto. Nenhuma UF fica armazenada. |
| `Cep` | Canônico textual, oito posições | Dígitos ASCII em sequência. Igualdade e hash usam o canônico. A máscara é uma apresentação derivada. |

A fábrica e o construtor protegido do município passam pela mesma validação. Um objeto aceito permanece imutável quanto a código, nome e projeção. Um subtipo pode acrescentar dados do consumidor. A leitura de CEP converte o texto para canônico somente após a conferência da apresentação.
