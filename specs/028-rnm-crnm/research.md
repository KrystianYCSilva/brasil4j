# Pesquisa — RNM e CRNM

**Fontes conferidas em** 2026-12-13

## Fontes de estrutura e validade

| Evidência | Autoridade, edição e localizador | Alcance |
|---|---|---|
| E028-1 | Polícia Federal, [diferença entre RNM e CRNM](https://www.gov.br/pf/pt-br/assuntos/imigracao/organizar/duvidas-frequentes2/qual-a-diferenca-de-crnm-e-rnm), atualização de 15/10/2024 | O RNM é o número alfanumérico do registro. A CRNM é a credencial. A [FAQ de imigração](https://www.gov.br/pf/pt-br/assuntos/imigracao/duvidas-frequentes) registra os nomes históricos RNE para o registro e CIE para a cédula. A integração conserva o rótulo efetivamente recebido. |
| E028-2 | Polícia Federal, [Portaria 11.264/2020, arts. 1º, 5º e 6º](https://portaldeimigracao.mj.gov.br/images/portarias/PORTARIA_N%C2%BA_11.264_DE_24_DE_JANEIRO_DE_2020.pdf#page=2), DOU de 03/02/2020, e [modelos do Anexo I](https://portaldeimigracao.mj.gov.br/images/portarias/PORTARIA_N%C2%BA_11.264_DE_24_DE_JANEIRO_DE_2020.pdf#page=3) | Os modelos de CRNM e DPRNM mostram a apresentação de uma letra, seis dígitos, hífen e a letra final ilustrativa. A validade consta na frente. A emissão e o prazo de residência aparecem em campos separados quando aplicáveis. O art. 5º prevê regimes finito e indeterminado no seu escopo. O DPRNM tem condições próprias no art. 6º. |
| E028-3 | MJSP, [folheto CRNM, seção 1, frente e verso](https://www.gov.br/mj/pt-br/assuntos/seus-direitos/refugio/integracao-local/anexos/220224_folder_crnm_web_paginas_simples.pdf#page=3), edição de fevereiro de 2022 | Ilustra o número com dígito final. Separa a validade do cartão e a residência indeterminada. |
| E028-4 | Polícia Federal, [Portaria DG/PF 16.362/2022, art. 1º](https://www.gov.br/mj/pt-br/assuntos/seus-direitos/refugio/legislacao/PORTARIADG_PFN16.362DE15DEJUNHODE2022PORTARIADG_PFN16.362DE15DEJUNHODE2022DOU.pdf#page=1), DOU de 22/06/2022 | A Carteira Digital do Migrante abrange a emissão digital de CRNM e DPRNM. A spec interpreta campos já extraídos. A conferência do meio digital, QR Code, assinatura e status cadastral fica com o consumidor. |

O perfil aceita duas representações, com alfabeto ASCII em caixa alta, um bloco de seis dígitos e sufixo ASCII alfanumérico. É uma decisão de interoperabilidade que acomoda os modelos ilustrativos e o exemplo com dígito final. As fontes consultadas não estabelecem a gramática universal de todas as emissões nem fornecem algoritmo, exceções e vetores para implementar DV nativo. O perfil só confere a apresentação.

A portaria contextualiza a distinção entre prazo da residência e validade da credencial. A API guarda somente a vigência documental informada, com início declarado pelo consumidor. A fonte define como extrair esse início quando a informação existe. Uma data de vencimento isolada continua um dado parcial da origem. Prazo da residência, idade, deficiência, data de emissão e duração em anos não são usados para preencher limites automaticamente.

## Consumo na UEM

O Manual do Vestibular de Inverno 2026 lista RNE, CRNM, documento provisório e passaporte como alternativas distintas para candidatos estrangeiros. A DAA também prevê RNM e passaporte na matrícula de estudantes estrangeiros pelo Sisu. São evidências públicas dos tipos no processo de identificação e matrícula. Os exemplos são sintéticos e pedem à origem o tipo antes de interpretar o texto. [Manual do Candidato da CVU/UEM, p. 5](https://www.vestibular.uem.br/manuais/manual_candidato_62.pdf#page=5) · [Matrícula Sisu/DAA](https://daa.uem.br/estude-na-uem/graduacao/sistema-de-selecao-unificada-sisu)
