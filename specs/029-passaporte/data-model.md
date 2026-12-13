# Modelo de dados — Passaporte brasileiro comum

| Tipo | Estado | Invariante |
|---|---|---|
| `NumeroPassaporte` | Texto canônico | Oito posições no perfil brasileiro comum. Série e seis algarismos são derivados do canônico. |
| `Passaporte` | Número interpretado e vigência declarada opcional | Período desconhecido ou fechado da 022. A igualdade distingue números, presença do período e limites. Não guarda nacionalidade, outros dados pessoais ou política de aceitação. |
| Registro de origem | Texto literal, tipo, categoria e código do emissor informados | Dado do exemplo. A escolha do parser usa a combinação de metadados explícitos, sem extrair emissor ou categoria do texto. |

Identificadores, datas e literais ficam ocultos na apresentação padrão. A linha permanece disponível ao consumidor quando a interpretação ou a montagem das datas falha. A hipótese de viagem, autenticidade e situação do documento não decorre do tipo.
