# Modelo de dados — CNAE e CBO

| Campo | Tipo | Invariante |
|---|---|---|
| <a id="codigocnae-valorcanonico"></a>`CodigoCnae.valorCanonico` | Texto obrigatório | Exatamente sete dígitos ASCII, preservando zeros. As duas apresentações convergem ao mesmo canônico. |
| <a id="codigocbo-valorcanonico"></a>`CodigoCbo.valorCanonico` | Texto obrigatório | Exatamente seis dígitos ASCII, em forma contínua. |
| <a id="cnae-codigo"></a>`Cnae.codigo` | `CodigoCnae` obrigatório | Valor de subclasse interpretado. Compõe o registro descritivo. |
| <a id="cnae-descricao"></a>`Cnae.descricao` | Texto opcional | Ausente quando nulo, vazio ou só U+0020. Preserva o texto presente. |
| <a id="cnae-secao"></a>`Cnae.secao` | Texto opcional | Ausente quando nulo, vazio ou só U+0020. O consumidor fornece o texto. |
| <a id="cnae-edicao"></a>`Cnae.edicao` | Texto opcional | Ausente quando nulo, vazio ou só U+0020. Quando informado, identifica literalmente a edição do registro do consumidor. |

Os códigos têm identidade por classe e canônico. A igualdade descritiva de `Cnae` usa código, descrição, seção e edição. Os getters oferecem acesso explícito. Consulte o [contrato](contracts/api.md) para as falhas e a apresentação.
