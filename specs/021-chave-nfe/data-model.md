# Modelo de dados — Chave de NF-e e NFC-e

Cada campo mantém a posição e a precisão textual do [perfil](research.md#posições-da-chave-do-perfil).

| Campo | Tipo | Invariante |
|---|---|---|
| <a id="chave-canonico"></a>`ChaveNfe.valorCanonico` | Texto | 44 posições ASCII, validadas no perfil explícito. Define igualdade e hash. |
| <a id="chave-uf"></a>`ChaveNfe.codigoUf` | Texto | Posições 1–2, dígitos ASCII. |
| <a id="chave-anomes"></a>`ChaveNfe.anoMes` | Texto | Posições 3–6, AAMM literal sem inferência de século. |
| <a id="chave-emitente"></a>`ChaveNfe.cnpjEmitente` | `Cnpj` | Posições 7–20, o valor completo interpretado e conferido pelo parser de CNPJ publicado. As letras ficam na base 7–18. |
| <a id="chave-modelo"></a>`ChaveNfe.modelo` | Texto | Posições 21–22, exatamente 55 ou 65. |
| <a id="chave-serie"></a>`ChaveNfe.serie` | Texto | Posições 23–25, dígitos ASCII. |
| <a id="chave-numero"></a>`ChaveNfe.numero` | Texto | Posições 26–34, dígitos ASCII. |
| <a id="chave-tipoemissao"></a>`ChaveNfe.tipoEmissao` | Texto | Posição 35, dígito ASCII. |
| <a id="chave-codigonumerico"></a>`ChaveNfe.codigoNumerico` | Texto | Posições 36–43, dígitos ASCII. |
| <a id="chave-dv"></a>`ChaveNfe.digitoVerificador` | Texto | Posição 44, dígito ASCII conforme o módulo 11 global. |

O perfil é parâmetro de interpretação e admite somente os dois modos de conferência previstos. O `Cnpj` é uma projeção do mesmo canônico, reutilizada pelo getter. O [contrato](contracts/api.md) especifica as categorias, a ordem e o sigilo.
