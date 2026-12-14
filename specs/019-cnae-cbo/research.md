# Pesquisa · CNAE, CBO e e-SUS APS

**Consulta** 2026-11-28. Foram lidas a tabela de subclasses do IBGE, a orientação do MTE e as fontes do Ministério da Saúde para localizar o campo CBO e confirmar um vetor da APS. Catálogos de códigos e os contratos estruturais de entrada têm propósitos distintos.

| Evidência | Autoridade e revisão | Alcance verificável |
| --- | --- | --- |
| E019-1 | IBGE/CONCLA, [CNAE-Subclasses 2.3, estrutura detalhada e notas explicativas](https://www.ibge.gov.br/biblioteca/visualizacao/livros/liv101721.pdf#page=43), seções 2.1 e 2.2 | A tabela imprime subclasses como `0111-3/01` (“Cultivo de arroz”, seção A), com sete dígitos em três grupos. O perfil da biblioteca aceita a forma compacta ou a máscara completa e recusa máscara parcial. |
| E019-2 | MTE, [CBO 2002 — Informações Gerais](https://www.gov.br/trabalho-e-emprego/pt-br/assuntos/cbo/informacoes-gerais) e [Portaria MTP 671/2021, versão compilada de 08/07/2025](https://www.gov.br/trabalho-e-emprego/pt-br/assuntos/legislacao/portarias/portarias-vigentes-3/PDFPortarian671de8denovembrode2021compilada08.07.2025.pdf) | Fundamenta a classificação de ocupações. A classificação separa grandes grupos, subgrupos, famílias e ocupações. A especificação cobre apenas o perfil numérico de seis dígitos da ocupação. |
| E019-3 | SAPS/MS, [Manual e-SUS APS, CDS, capítulo 3](https://sisaps.saude.gov.br/sistemas/esusaps/docs/manual/CDS/CDS_03/#32-identifica%C3%A7%C3%A3o-dos-profissionais-e-lota%C3%A7%C3%B5es), § 3.2, Quadro 3.2 | O campo CBO descreve a ocupação do profissional que realizou o atendimento, separado do CNS do profissional e dos identificadores do cidadão. A função desse campo não implica que a estrutura, sozinha, valide o preenchimento da ficha. |
| E019-4 | Ministério da Saúde, [Portaria GM/MS 6.374/2024, anexo](https://bvsms.saude.gov.br/bvs/saudelegis/gm/2024/prt6374_28_12_2024.html) e [RNDS RIA v1.0.0, CodeSystem BRCBO](https://fhir.saude.gov.br/ria/pt-BR/CodeSystem-BRCBO.html) | Confirmam `225142` para a ocupação Médico da Estratégia de Saúde da Família, usado como exemplo além de RH. |
| E019-5 | INCA/Ministério da Saúde, [Sistema de Informação do Câncer (Siscan), módulo 1, edição de 2021](https://ninho.inca.gov.br/jspui/bitstream/123456789/11992/1/Sistema%20de%20Informa%C3%A7%C3%A3o%20do%20c%C3%A2ncer%20%28Siscan%29%20M%C3%B3dulo%20%202021..pdf#page=28) | O manual lista `2231F8` em seu contexto próprio. O vetor isolado exercita a rejeição do perfil numérico. A referência documenta o Siscan. A ficha da APS tem escopo próprio. |
| E019-6 | eSocial, [S-1005, leiaute S-1.3 consolidado até a NT 07/2026](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-07-2026/index.html#1005_infoEstab_inclusao_dadosEstab_cnaePrep), `inclusao/dadosEstab/cnaePrep` | O campo tem sete algarismos e representa a atividade preponderante. O leiaute também exige existência na tabela. O recorte da biblioteca confere a forma e deixa a consulta cadastral com a aplicação. |

## Vetores e alcance

- CNAE: `0111-3/01` ↔ `0111301`. Preservar o zero inicial. `0111-301` e entradas com espaço interno falham.
- CNAE contínuo em dado de estabelecimento: `<cnaePrep>0111301</cnaePrep>`. O fragmento sintético exercita o campo e sustenta o uso de CNAE vindo do cadastro no fluxo fiscal R3.
- CBO em ficha sintética: `{"ocupacaoProfissional": "225142"}`. O nome do campo e o fragmento são didáticos. A fonte do e-SUS descreve o significado do campo, sem impor esse formato de intercâmbio.
- `012345` é um vetor sintético criado para testar o zero inicial e a aceitação estrutural. `2251-42`, `2231F8` e `２25142` ficam fora do perfil.
- Seção, descrição e edição são metadados informados pelo consumidor. A única edição usada como referência de apresentação é 2.3. A aceitação do código não objetiva atestar cadastro na tabela, associação a metadados, vigência ou requisitos profissionais.

### Revalidação de 2026-12-04

A tabela da CNAE-Subclasses 2.3 confirma a máscara e o vetor E019-1. O Quadro 3.2 do CDS associa o CBO ao profissional que realizou o atendimento individual. A RNDS associa `225142` à ocupação usada no exemplo, e S-1005 confirma `cnaePrep` com sete algarismos. A entrega usa campos isolados e metadados fornecidos pelo consumidor. A inclusão de compilações integrais exigiria confirmação específica de edição e reuso (V.1–V.6).
