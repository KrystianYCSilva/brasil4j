# Pesquisa — Passaporte brasileiro comum

**Fontes conferidas em** 2026-12-13.

## Fontes de estrutura e validade

| Evidência | Autoridade e edição | Alcance |
|---|---|---|
| E029-1 | Polícia Federal, [Número do passaporte](https://www.gov.br/pf/pt-br/assuntos/passaporte/ajuda/duvidas_/caderneta/caderneta-numero-onde-fica-e), atualização de 29/01/2024 | O campo da página de identificação tem série de duas letras seguida de seis dígitos. A PF descreve o número da caderneta. O parser trabalha com esse campo extraído e exige ASCII em caixa alta como decisão do perfil. |
| E029-2 | Polícia Federal, [IN DG/PF 173/2020, texto na página oficial](https://www.gov.br/pf/pt-br/assuntos/passaporte/legislacao/instrucao-normativa-173), art. 61 e §§ 1º a 4º, e [PDF consolidado](https://www.gov.br/pf/pt-br/assuntos/passaporte/legislacao/in_173_de_2020.pdf#page=19) | O prazo geral tem hipóteses de redução e tratamentos específicos, inclusive para menores e naturalização provisória. Isso fundamenta preservar o período informado pela caderneta e rejeitar declaração sem termo. Nenhum prazo normativo vira cálculo no parser. |

O perfil estrutural aceita `AA000000` e outras combinações que satisfaçam a apresentação, mesmo quando não se sabe se a série ou o número foi emitido. As fontes sustentam a composição do número e não estabelecem um catálogo de séries para o parser. País emissor e categoria vêm da fonte. O campo visual da caderneta é a entrada coberta. Leitura de MRZ, dígitos da MRZ, autenticidade, situação cadastral e autorização de viagem ficam fora do recorte.

## Consumo na UEM e no Censo

| Evidência | Fonte | Alcance |
|---|---|---|
| E029-3 | Inep, [FAQ do Módulo Aluno](https://www.gov.br/inep/pt-br/acesso-a-informacao/perguntas-frequentes/censo-da-educacao-superior/modulo-aluno/como-informar-alunos-estrangeiros-no-censo) e [Manual do Módulo Migração 2024, Tabela 8](https://download.inep.gov.br/pesquisas_estatisticas_indicadores_educacionais/censo_da_educacao_superior/orientacoes/manuais/modulo_migracao_2024.pdf#page=26) | O campo geral do aluno estrangeiro admite, entre outros, passaporte, identidade e registro de refugiado. Na edição 2024, é a quinta posição do registro 41. O campo não carrega os metadados que identificariam a categoria da caderneta e seu emissor. País de origem do aluno não é país de emissão. |
| E029-4 | UEM, [Manual do Vestibular de Inverno 2026, p. 5](https://www.vestibular.uem.br/manuais/manual_candidato_62.pdf#page=5) e [DAA, matrícula Sisu](https://daa.uem.br/estude-na-uem/graduacao/sistema-de-selecao-unificada-sisu) | A CVU admite passaporte na identificação de candidatos brasileiros e estrangeiros. A DAA o lista na documentação da matrícula de estudante estrangeiro. Esses documentos públicos evidenciam o uso institucional, sem determinar o validador interno. |

O exemplo conserva o valor do campo geral tal como veio da origem, inclusive se houver rejeição. Para demonstrar o parser em um fluxo institucional, usa três campos adicionais sintéticos de uma origem separada, que declara tipo de documento, categoria e país emissor. O exemplo não atribui esses campos ao registro 41 nem afirma que os vetores sejam registros completos ou transmissíveis ao Inep.
