# Pesquisa · chave de NF-e e NFC-e

**Consulta** 2026-12-04. O MOC, a NT NF-e/NFC-e e a NT Conjunta foram conferidos nas cópias oficiais. A EFD fornece a posição do campo do exemplo. Os vetores sintéticos foram calculados separadamente da implementação, pela soma ponderada.

| Evidência | Autoridade e revisão | Alcance verificável |
| --- | --- | --- |
| E021-1 | ENCAT, [MOC 7.0 — Visão Geral](https://dfe-portal.svrs.rs.gov.br/NFe/DownloadArquivoEstatico/?sistema=NFE&tipoArquivo=1&nomeArquivo=moc7-visao-geral.pdf#page=19), §§ 2.2.6.1 e 2.2.6.2, tabela 2-1 | Chave do leiaute 4.00 com 44 posições e nove parcelas. Define o módulo 11 da chave numérica, com pesos 2 a 9 da direita para a esquerda, reinício e DV 0 para restos 0 e 1. O leiaute prevê perfis com CPF do emitente, fora do recorte. |
| E021-2 | ENCAT, [NT NF-e/NFC-e 2026.004 v1.01 no catálogo SVRS](https://dfe-portal.svrs.rs.gov.br/NFe/Documentos), [PDF v1.01](https://dfe-portal.svrs.rs.gov.br/NFCE/DownloadArquivoEstatico/?sistema=NFCE&tipoArquivo=3&nomeArquivo=NT_2026.004_v1.01_AlteraSchemaNFCeNFeCNPJAlfa.pdf), seções 1–2 | A revisão adequa os tipos de CNPJ e chave ao alfabeto e preserva as 44 posições. A v1.01 inclui ajustes de homologação e do leiaute de inutilização. |
| E021-3 | ENCAT, [NT Conjunta DF-e 2025.001 v1.00](https://portalsped.fazenda.mg.gov.br/spedmg/export/sites/spedmg/nfeabi/downloads/DFe-NTCJ-2025.001_CNPJ-Alfa_v1.00-1.pdf#page=8), §§ 2, 4 e 5, Anexo II p. 15 | A base do CNPJ admite letras maiúsculas ASCII e algarismos, com os dois DVs em algarismos. A seção da chave mantém o módulo 11 e explicita a conversão ASCII menos 48. O Anexo II elimina ambiguidade sobre a extensão do cálculo: utiliza as primeiras 43 posições e só compara com a posição 44. |
| E021-4 | Receita Federal/Confaz, [Guia Prático EFD ICMS/IPI 3.2.2](https://sped.rfb.gov.br/estatico/74/D84DAAF7A4229EE5EFB705CCD7E7BA4D323CBE/Guia%20Pr%C3%A1tico%20EFD%20-%20Vers%C3%A3o%203.2.2.pdf#page=50), registro C100, campo 09 | Localiza `CHV_NFE` no C100 e exemplifica validações da escrituração além do dígito. O exemplo desta spec congela a posição do campo nessa revisão e usa chave numérica. |
| E021-5 | Receita Federal, [Anexo XV da IN RFB 2.119/2022, redação de 2024](https://normas.receita.fazenda.gov.br/sijut2consulta/anexoOutros.action?idArquivoBinario=76204) e [documentos técnicos do CNPJ](https://www.gov.br/receitafederal/pt-br/centrais-de-conteudo/publicacoes/documentos-tecnicos/cnpj) | O CNPJ tem dois DVs próprios. O vetor de referência 12ABC34501DE35 fornece a parcela alfanumérica do exemplo. |

## Posições da chave do perfil

| Posições | Componente | Entrada |
| --- | --- | --- |
| 1–2 | UF | Dois dígitos ASCII |
| 3–6 | Ano e mês de emissão | AAMM de quatro dígitos ASCII |
| 7–18 | Base CNPJ do emitente | Doze dígitos ASCII no perfil numérico; letras ASCII maiúsculas e dígitos ASCII no perfil alfanumérico |
| 19–20 | DVs do CNPJ | Dois dígitos ASCII |
| 21–22 | Modelo | 55 ou 65 |
| 23–25 | Série | Três dígitos ASCII |
| 26–34 | Número | Nove dígitos ASCII |
| 35 | Tipo de emissão | Um dígito ASCII |
| 36–43 | Código numérico | Oito dígitos ASCII |
| 44 | DV da chave | Um dígito ASCII |

A entrada alfanumérica segue a gramática de CNPJ da NT Conjunta. O parser aplica os DVs do emitente conforme seu contrato publicado, incluindo a política dos 14 zeros registrada em F-05. O recorte mantém UF, AAMM e forma de emissão em texto e deixa as validações cadastrais e de autorização para a aplicação.

## Vetores e exemplo

| Vetor | Soma | Resto por 11 | DV |
| --- | ---: | ---: | ---: |
| `35261100012345678978550010000001231000001233`, modelo 55 e CNPJ numérico sintético `00012345678978` | 536 | 8 | 3 |
| `35261112ABC34501DE35650010000001231000001238`, modelo 65 com CNPJ alfanumérico de referência | 696 | 3 | 8 |
| `35261100012345678978650010000001231000001236`, modelo 65 numérico | 544 | 5 | 6 |
| `35261112ABC34501DE35550010000001231000001235`, modelo 55 alfanumérico | 688 | 6 | 5 |
| `35261100012345678978550010000001231000000040`, resto 0 | 528 | 0 | 0 |
| `35261100012345678978550010000001231000000130`, resto 1 | 529 | 1 | 0 |
| `35261100000000000000550010000001231000001231`, CNPJ de 14 zeros | 219 | 10 | 1 |
| `352611Z2ABC34501DA40550010000001231000001231`, letras nos limites da base CNPJ | 879 | 10 | 1 |
| `00269900012345678978550010000001230000001230`, parcelas sintéticas sem semântica de catálogo | 627 | 0 | 0 |

Calcular sobre as 43 primeiras posições e conferir a última. Variantes de teste trocam unicamente o último DV, trocam o modelo para `57`, usam minúscula na base CNPJ ou deslocam uma letra para código numérico. Para isolar as duas verificações de DV, usar `35261100012345678979550010000001231000001235`, cujo DV de chave é 5 (soma 545), mas cujo CNPJ interno termina em `79` em vez de `78`.

### Fragmentos C100

Os três fragmentos sintéticos seguem o guia EFD 3.2.2 até o campo 09. O modelo do registro fica em 55. A alteração de modelo, quando usada, ocorre na chave extraída.

~~~text
|C100|1|0|P01|55|00|001|123|35261100012345678978550010000001231000001233|
|C100|1|0|P01|55|00|001|123|35261100012345678978570010000001231000001230|
|C100|1|0|P01|55|00|001|123|35261100012345678978550010000001231000001234|
~~~

O extrator do exemplo usa as posições até o campo 09 e aceita os fragmentos truncados após esse campo. A primeira chave é aceita. Na segunda, a soma 550 produz DV 0 e o modelo 57 provoca `INVALID_FORMAT`. Na terceira, a soma 536 produz DV 3 e o último algarismo informado é 4, o que provoca `DV_CHAVE`.

### Limite do recorte de emitente

Os vetores abaixo simulam a parcela de CPF com zeros à esquerda e a série 920 do MOC 7.0, tabela 2-4. A biblioteca não consulta a origem e aplica o perfil explícito de CNPJ.

| Vetor sintético | Soma | Resto | DV global | Resultado no perfil numérico |
| --- | ---: | ---: | ---: | --- |
| `35261100012345678909559200000001231000001233` | 591 | 8 | 3 | `DV_EMITENTE` |
| `35261100000000000191559200000001231000001230` | 309 | 1 | 0 | Aceite por coincidência de DVs no segmento do emitente |

## Contraprova do DV do emitente

O vetor sintético `35261100012345678979550010000001231000001235` tem CNPJ com sufixo `79`, cujo cálculo para a base `000123456789` resulta em `78`. As primeiras 43 posições da chave somam 545 com os pesos publicados. O DV da chave é `5`, portanto a rejeição é consequência do CNPJ. Alterar apenas o último algarismo exercita a divergência nos dois níveis.
