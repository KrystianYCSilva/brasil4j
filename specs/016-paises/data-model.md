# Data model — Países e edições

| Campo | Tipo | Invariantes |
| --- | --- | --- |
| <a id="pais-isoalfa2"></a>`Pais.isoAlfa2` | Texto e nome da constante | Exatamente duas letras ASCII maiúsculas. Chave única, associada à mesma constante durante a versão principal. |
| <a id="pais-isoalfa3"></a>`Pais.isoAlfa3` | Texto | Exatamente três letras ASCII maiúsculas. Chave única e estável durante a versão principal. |
| <a id="pais-numeroestatistico"></a>`Pais.numeroEstatistico` | Texto | Campo numérico ISO da fonte CLDR. Exatamente três dígitos ASCII, com zeros iniciais preservados. Chave única e estável durante a versão principal. |
| <a id="pais-nome"></a>`Pais.nome` | Texto | Nome curto pt-BR conforme os insumos CLDR fixados. |
| <a id="pais-gentilico"></a>`Pais.gentilico` | Texto opcional | Somente forma documentada no TSV com edição e fundamento de reuso. A edição inicial publica BR, PT e AR. |
| <a id="pais-ddis"></a>`Pais.ddis` | Lista de textos | Imutável, sem duplicatas e em ordem numérica. Cada DDI tem de um a três dígitos ASCII e inicia com 1–9. Pertence à edição do catálogo do JAR. |
| <a id="vinculopais-codigo"></a>`VinculoPais.codigo` | Texto | Obrigatório e literal, inclusive vazio e espaços. |
| <a id="vinculopais-pais"></a>`VinculoPais.pais` | `Pais` | Obrigatório. Completa o par de associação. |
| <a id="edicaotabelapaises-origem"></a>`EdicaoTabelaPaises.origem` | Texto | Obrigatório, diferente de vazio e de branco ASCII. O texto é preservado. |
| <a id="edicaotabelapaises-edicao"></a>`EdicaoTabelaPaises.edicao` | Texto | Obrigatório, diferente de vazio e de branco ASCII. Identificação literal escolhida pelo consumidor. |
| <a id="edicaotabelapaises-vinculos"></a>`EdicaoTabelaPaises.vinculos` | Mapa imutável | Cópia defensiva por chave literal. Pares iguais são idempotentes e destinos distintos para a mesma chave rejeitam toda a criação. |
| <a id="codigopaisinterpretado-origem"></a>`CodigoPaisInterpretado.origem` | Texto | Identificação literal da origem declarada pela tabela selecionada. |
| <a id="codigopaisinterpretado-edicao"></a>`CodigoPaisInterpretado.edicao` | Texto | Identificação literal da edição da tabela selecionada. |
| <a id="codigopaisinterpretado-codigooriginal"></a>`CodigoPaisInterpretado.codigoOriginal` | Texto | Recuperável exatamente como recebido, inclusive zeros, vazio e espaços. |
| <a id="codigopaisinterpretado-pais"></a>`CodigoPaisInterpretado.pais` | `Pais` opcional | Presente somente quando existe vínculo exato para a chave na edição selecionada. |

A edição declarativa e a edição de dados do enum têm ciclos independentes. O manifesto de manutenção associa à edição de dados seu insumo de gentílicos, com SHA-256, e os hashes dos insumos responsáveis pelos demais campos. Os vínculos de DDI são armazenados somente na edição de catálogo do artefato. O consumidor que arquiva uma consulta de DDI registra essa edição junto com seu resultado.
