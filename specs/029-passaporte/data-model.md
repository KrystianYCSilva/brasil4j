# Modelo de dados — Passaporte brasileiro comum

| Tipo | Estado | Invariante |
|---|---|---|
| `NumeroPassaporte` | Texto canônico | Oito posições no perfil brasileiro comum. Série e seis algarismos são derivados do canônico. |
| `Passaporte` | Número interpretado e vigência declarada opcional | Período desconhecido ou fechado da 022. A igualdade distingue números, presença do período e limites. Não guarda nacionalidade, outros dados pessoais ou política de aceitação. |
| Registro de origem | Texto literal, tipo, categoria, código do emissor, início, fim e indicação sem termo informados | Dado do exemplo. A escolha do parser usa a combinação de metadados explícitos, sem extrair emissor ou categoria do texto. |

A apresentação padrão dos dois novos tipos e das linhas e resultados do exemplo oculta identificador, datas e literal. O período obtido explicitamente pelo getter segue o contrato da 022. A linha permanece disponível ao consumidor quando a interpretação ou a montagem das datas falha. A hipótese de viagem, autenticidade e situação do documento não decorre do tipo.
