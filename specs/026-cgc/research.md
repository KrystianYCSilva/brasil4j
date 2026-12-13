# Pesquisa — CGC histórico

**Fontes conferidas em** 2026-12-13

| Evidência | Autoridade, edição e localizador | Alcance |
|---|---|---|
| E026-1 | Banco Central, [Circular 2.756 de 22/05/1997, versão original, p. 4–5](https://normativos.bcb.gov.br/Lists/Normativos/Attachments/45605/Circ_2756_v1_O.pdf#page=4) | O registro de identificação contém CGC da instituição nas posições 08–21, com 14 dígitos. O registro de dados distingue o campo de cliente, que pode conter oito dígitos de CGC. A biblioteca cobre o número completo. |
| E026-2 | Governo de São Paulo, [Decreto 22.734/1984, instruções do Relatório de Acompanhamento](https://www.al.sp.gov.br/repositorio/legislacao/decreto/1984/decreto-22734-27.09.1984.html) | O CGC do estabelecimento informante tem 14 dígitos, abrangendo número básico, ordem e DV. A etiqueta usa separadores na identificação dos campos. |
| E026-3 | Presidência da República, [Decreto 3.000/1999, art. 214, §§ 1º–3º](https://legis.senado.gov.br/norma/399022/publicacao/15653585#:~:text=Art.%20214.), redação histórica | Registra a exigência do CNPJ e a extinção do CGC a partir de 01/07/1998. Determina a substituição dos cartões e a manutenção do número de inscrição em relação à pessoa jurídica. |
| E026-4 | Secretaria da Receita Federal, [IN SRF 1/2000, art. 33, DOU de 20/01/2000, seção 1, p. 39](https://pesquisa.in.gov.br/imprensa/servlet/INPDFViewer?captchafield=firstAccess&data=20%2F01%2F2000&jornal=1&pagina=39#page=1), texto histórico | O art. 33 registra 30/06/1999 como prazo de validade do Cartão CGC no contexto da substituição. Essa evidência de aceitação histórica do modelo é separada da extinção do cadastro e dos campos declarados no documento individual. |
| E026-5 | Receita Federal, [Anexo XV da IN RFB 2.119/2022, redação da IN RFB 2.229/2024](https://normas.receita.fazenda.gov.br/sijut2consulta/anexoOutros.action?idArquivoBinario=76204) e [documentos técnicos do CNPJ](https://www.gov.br/receitafederal/pt-br/centrais-de-conteudo/publicacoes/documentos-tecnicos/cnpj) | Referência de cálculo para o CNPJ. A conversão reaproveita a implementação numérica publicada e sua política de rejeitar 14 zeros, catalogada como F-05 em `docs/fontes.md`. |

## Decisões de alcance

O perfil de importação usa somente o campo completo já extraído, em 14 dígitos ASCII contínuos. A Circular do Banco Central comprova um campo real com essa largura e também explica por que o comprimento não pode ser generalizado a qualquer ocorrência histórica de CGC. A consulta às fontes delimitou o formato e a transição. Um algoritmo de DV nativo exigiria evidência de pesos, tratamento dos restos, exceções e vetores do perfil histórico.

O exemplo usa um fragmento sintético inspirado apenas no campo CGC da instituição da Circular, sem copiar um arquivo real. Quando há informações do documento, o acervo pode guardar origem, emissão e vencimento declarados. A norma histórica do cartão serve de contexto para o consumidor. Nenhuma data legal é preenchida pela API.

## Vetores sintéticos

| Entrada | Leitura de CGC | Conversão numérica de CNPJ |
|---|---|---|
| `00012345678978` | Aceita e preserva os 14 dígitos. | Aceita a mesma inscrição. |
| `00012345678979` | Aceita e preserva os 14 dígitos. | Rejeita por DV. |
| `00000000000000` | Aceita o texto completo de 14 posições. | Rejeita pela política publicada do parser numérico, com `INVALID_CHECK_DIGITS`. |
| `12ABC34501DE35` | Rejeita por formato. | Fora do fluxo de conversão de CGC. |
| Vetor com final `78` apresentado com a máscara de CNPJ | Rejeita por formato. | Fora do fluxo de conversão de CGC. |

Para a base sintética `000123456789`, as somas ponderadas do CNPJ são 202 e 245, os restos são 4 e 3, e os verificadores são 7 e 8. Para o registro, exercitar datas ausentes, emissão isolada, vencimento isolado, datas iguais, intervalo crescente e invertido. Incluir um registro com vencimento sintético de 02/07/1999, após a transição cadastral e o prazo histórico do cartão e confirmar sua preservação literal.
