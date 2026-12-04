# Pesquisa de países, territórios e códigos por leiaute

**Consulta** 2026-11-28 · **Requisitos** [Spec 016](spec.md)

## Identificadores e nomenclatura

| Requisito | Referência e revisão | Alcance e decisão |
| --- | --- | --- |
| FR-001, FR-002 | [ISO 3166-1:2020](https://www.iso.org/standard/72482.html) e [glossário ISO 3166](https://www.iso.org/glossary-for-iso-3166.html). | Define os sistemas de códigos. Os dados redistribuíveis deste recorte vêm do Unicode CLDR, com campos rastreáveis a seguir. |
| FR-001, FR-002 | [ONU, UNSD M49, tabela e perguntas frequentes](https://unstats.un.org/unsd/methodology/m49/). | M49 distingue países/áreas de agrupamentos estatísticos. Taiwan aparece sob China (156) na tabela da ONU. A FAQ admite 158 para finalidade estritamente estatística. O valor devolvido junto a TW/TWN vem do numérico ISO no CLDR e coincide com esse uso de 158. |
| FR-001, FR-002, FR-007 | Unicode CLDR 48, [mapeamento de códigos](https://github.com/unicode-org/cldr/blob/release-48/common/supplemental/supplementalData.xml), [validade das regiões](https://github.com/unicode-org/cldr/blob/release-48/common/validity/region.xml), [nomes pt](https://github.com/unicode-org/cldr/blob/release-48/common/main/pt.xml) e [pt_BR](https://github.com/unicode-org/cldr/blob/release-48/common/main/pt_BR.xml). | Nomes padrão de `pt_BR` com herança de `pt`. Excluem-se territórios sem par ISO corrente, códigos reservados, extintos e agrupamentos. `XK` é um identificador CLDR de uso particular sem atribuição ISO 3166-1 oficial. |
| FR-003 | [Manual de Revisão da FUNAG, Topônimos e gentílicos](https://funag.gov.br/manual/index.php?title=Top%C3%B4nimos_e_gent%C3%ADlicos), observado em 2026-11-28. [Manual de redação e estilo do Itamaraty, lista de nomes e gentílicos](https://legis.senado.leg.br/sdleg-getter/documento?t=182257) para comparação de usos. | Referências linguísticas para checagem pontual. A FUNAG registra formas alternativas e ambiguidades, a exemplo das três Guinés. A consulta não confirmou licença para redistribuir integralmente uma tabela de gentílicos. A cobertura exige seleção própria de formas conferidas ou dados explicitamente licenciados para reuso. Sem termo respaldado, retorna-se ausência. |
| Contexto brasileiro | [Registro de Referência de Países](https://www.gov.br/conecta/catalogo/apis/registro-referencia-paises), criado pela Resolução CCGD/ME nº 6, de 25/08/2021, sob gestão do IBGE. | A resolução tem escopo administrativo próprio. A plataforma identifica o conjunto de dados governamental, mas a documentação da API respondeu 403 na consulta automatizada. A pesquisa não constatou licença específica para reaproveitar a base integral. |

O [Wikidata, propriedade P1549](https://www.wikidata.org/wiki/Property:P1549), oferece gentílicos estruturados sob [CC0](https://www.wikidata.org/wiki/Wikidata:Licensing). [Brasil Q155](https://www.wikidata.org/wiki/Q155) e [Portugal Q45](https://www.wikidata.org/wiki/Q45) dão os vetores `brasileiro` e `português`. Para `AR`, a forma isolada `argentino` foi conferida na linha de Argentina do [Manual da FUNAG](https://funag.gov.br/manual/index.php?title=Top%C3%B4nimos_e_gent%C3%ADlicos). A pesquisa seleciona a palavra como fato linguístico e registra sua fonte, sem reproduzir a compilação. A consulta agregada a Wikidata ficou inacessível. O conjunto mínimo tem três exemplos verificados. A Antártida (`AQ`) fica sem gentílico na primeira edição.

### Reprodutibilidade e licenças

A sondagem leu os arquivos da tag `release-48` do Unicode CLDR. Os identificadores Git abaixo distinguem os arquivos consultados.

| Arquivo | Blob Git |
| --- | --- |
| `common/supplemental/supplementalData.xml` | `25684d36c6e1433dff425ead7431e7e9342e298b` |
| `common/validity/region.xml` | `ecb4a5bfdcf6232ad67c152ae51bc84bd5df1953` |
| `common/main/pt.xml` | `c768ca559faf92f3fdb9c117de4cf43ebcb137d4` |
| `common/main/pt_BR.xml` | `a875ed83c37153fe7ee32e2654f018828a0fae99` |
| `LICENSE` | `861b74f3c812088755fd185d964e82a244503bbd` |

A extração de sondagem intersectou regiões `regular` com entradas que contêm alfa-3 e código numérico de três dígitos. Excluído `XK` pela falta de designação ISO, resultaram 249 entradas com nome e 249 identificadores distintos em cada um dos três sistemas de códigos. Os arquivos têm [Unicode License v3](https://github.com/unicode-org/cldr/blob/release-48/LICENSE), que permite redistribuição com os avisos de copyright e permissão anexos aos dados ou à documentação associada. A verificação de cobertura prova o recorte da fonte, e as referências ISO e ONU fundamentam a interpretação dos campos.

O manifesto de manutenção registra o inventário das constantes e dos identificadores em sua ordem de publicação, os vínculos DDI e os dados descritivos necessários para preservar uma entrada retirada. A entrega registra o SHA-256 dessa projeção em `brasil4j-core/src/test/resources/io/github/brasil4j/geografia/paises/catalogo-edicao-1.sha256`. Para o digest, codificar em UTF-8 uma linha por entrada na ordem das constantes, com as colunas alfa-2, alfa-3, numérico, nome, gentílico ou vazio e DDIs em ordem numérica separados por vírgula. Separar colunas com TAB e terminar cada linha com LF. O teste JVM reconstitui a projeção pelos getters públicos. A manutenção valida digest e manifesto novamente a partir dos insumos.

## Discagem internacional

| Requisito | Referência e revisão | Alcance e decisão |
| --- | --- | --- |
| FR-004, FR-007 | [ITU-T E.164, revisão 02/2026](https://www.itu.int/rec/T-REC-E.164-202602-I/en), [ITU-T National Numbering Plans](https://www.itu.int/oth/t0202/en) e [Boletim Operacional ITU nº 1341, 2026](https://www.itu.int/dms_pub/itu-t/opb/sp/T-SP-OB.1341-2026-OAS-PDF-E.pdf). | Códigos geográficos são diferentes dos dígitos nacionais. O boletim distingue Ascensão `247` e Santa Helena/Tristão da Cunha `290`. As duas áreas compõem a entrada ISO `SH`/M49 `654`. |
| FR-004, FR-007 | [libphonenumber 9.0.20, PhoneNumberMetadata.xml](https://github.com/google/libphonenumber/blob/v9.0.20/resources/PhoneNumberMetadata.xml), blob `2be38aa0011c074feec168e2322302d0d0b2dc9e`, cabeçalho e [Apache License 2.0 na mesma tag](https://raw.githubusercontent.com/google/libphonenumber/v9.0.20/LICENSE), blob `d9a10c0d8e868ebf8da0b3dc95bb0be634c34bfe`. | Fonte redistribuível da associação entre código geográfico e área, com o aviso aplicável. Leitura de `territory/@id` e `@countryCode`, excluindo serviços globais. Agrupa-se AC e TA em SH conforme a referência. Ausência na fonte declara ausência no recorte. |

Na sondagem, `US`, `CA` e `DO` têm código de país `1`; a forma `1 809` de uma área dominicana não é um segundo DDI. `SH` tem `247` e `290` após a agregação descrita. O dado de telefonia não identifica nacionalidade, soberania ou a existência de um número de assinante.

O insumo de curadoria `scripts/dados/paises/territorios-ddi-v1.tsv` registra por identificador a transformação, o motivo e a evidência. Os quatro identificadores de telefonia sem entrada própria no catálogo fixado são `AC` e `TA` (agregados em `SH`), `001` (serviços globais) e `XK` (sem entrada ISO no recorte). A geração interrompe diante de outro identificador sem classificação. A edição registra o hash desse insumo.

## Leiautes e códigos de origem

| Origem | Edição verificada e fonte | Consequência |
| --- | --- | --- |
| eSocial | [S-1.3 consolidada até NT 07/2026, Anexo I, Tabela 06](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-07-2026/tabelas.html). A tabela publica código, nome, data de criação e data de extinção. As linhas `013` para Afeganistão, `105` para Brasil e `008` para Abu Dhabi, extinto em 13/12/1996, são observáveis nessa edição. | `013` nessa origem difere do numérico `004` de Afeganistão no padrão internacional. Uma linha histórica sem país atual continua representável. A permissão de reaproveitar a tabela integral não foi confirmada. |
| Inep / CenSup | [Censo da Educação Superior 2020, seção Migração, Tabela de Países](https://www.gov.br/inep/pt-br/areas-de-atuacao/pesquisas-estatisticas-e-indicadores/censo-da-educacao-superior/outros-documentos/sistemas-e-materiais-de-apoio/2020), página atualizada em 13/11/2024, e [Leiautes de Migração](https://www.gov.br/inep/pt-br/areas-de-atuacao/pesquisas-estatisticas-e-indicadores/censo-da-educacao-superior/orientacoes/leiautes-de-migracao). | A página da edição 2020 confirma a tabela separada e aponta [Tabela_Pais_2020.xlsx](https://download.inep.gov.br/educacao_superior/censo_superior/migracao/2020/Tabela_Pais_2020.xlsx), cuja leitura recebeu HTTP 502 na consulta. O arquivo do módulo Aluno alcançado pelo índice corrente é identificado como leiaute de 2026 e a leitura automatizada do XLSX expirou. O contrato não presume os valores de uma edição a partir de outra, e a permissão de reaproveitar a tabela integral não foi confirmada. |

A associação por origem e edição, a independência entre tabelas e a preservação do texto quando inexiste correspondência são decisões de contrato (FR-005–FR-008). A evidência são as classificações mantidas separadamente pelos órgãos. A ausência no mapa do consumidor não é um diagnóstico de obrigatoriedade, invalidade ou vigência.

### Fixação da edição CLDR

O projeto fixa `release-48` por ser a edição dos blobs conferidos, com licença e cobertura verificadas nesta pesquisa. A edição 49 já estava publicada em 22/10/2026. Uma alteração de edição requer comparar os dados para preservar o contrato e registrar as diferenças. Os nomes apresentados seguem os dados localizados do CLDR. [Histórico de versões Unicode CLDR](https://cldr.unicode.org/index/downloads)

### DDI 212 como entrada canônica

O mapa gerado de códigos e regiões da edição 9.0.20 associa `212` a `MA` e `EH`. A consulta da biblioteca ordena os dois destinos pelo alfa-2 e retorna `EH`, `MA`. A operação tem DDI como entrada, então `212` é interpretado nesse espaço de códigos. [Mapa gerado de libphonenumber 9.0.20](https://github.com/google/libphonenumber/blob/v9.0.20/java/libphonenumber/src/com/google/i18n/phonenumbers/CountryCodeToRegionCodeMap.java)


## Fase 0 — decisões para o plano

- **Decisão.** Produzir os campos do enum a partir da lista regular CLDR e dos vínculos DDI das fontes pinadas acima. Calcular índices no JDK, sem acesso à rede. Preservar os avisos Unicode License v3 e Apache-2.0.
- **Fundamento.** Os blobs conferidos permitem repetir a geração com arquivos UTF-8 locais. Afeganistão `004`, TW/TWN/158, SH e 212 demonstram regras que um cruzamento simples de números perderia.
- **Alternativa avaliada.** Distribuir os arquivos completos ou as bibliotecas de origem acrescentaria dados e dependências além do contrato.

- **Decisão.** Um gerador de manutenção recebe arquivos locais de fonte, confere IDs dos blobs, lê os TSV de gentílicos e curadoria, e gera os dados Java com ordem determinística. A entrada de compatibilidade é o manifesto da edição anterior. Conservar os identificadores e a ordem antiga, acrescentar entradas novas ao final e emitir diferenças dos pares DDI e dos gentílicos. Mudanças dos dados exigem repetir a geração com os insumos pinados e comparar a saída revisada. O `verify` comum roda offline com vetores independentes e recursos de teste versionados. A conferência dos blobs externos acontece no gate de manutenção, com cópias locais desses arquivos.
- **Fundamento.** Os dados e a política de compatibilidade ficam auditáveis. A primeira entrega verifica a preservação de identificadores com fixture de retirada ISO.
- **Alternativa avaliada.** Uma lista ordenada novamente em toda atualização poderia alterar ordinal publicado. Um download no build impediria verificação offline.

- **Decisão.** As tabelas eSocial e Inep são criadas dos vínculos do consumidor por origem e edição. Não incorporar as compilações cuja permissão de redistribuição segue pendente.
- **Fundamento.** Os códigos declarativos são específicos de sua edição. O retorno mantém o texto bruto inclusive sem equivalência.
- **Alternativa avaliada.** Catálogo de autoridade único ou inferência automática dos códigos tornaria o resultado dependente de uma tabela e sua época.

### Fonte versionada dos gentílicos

A edição inicial `gentilicos-1` usa somente os três rótulos abaixo. O arquivo previsto é `brasil4j-core/src/test/resources/io/github/brasil4j/geografia/paises/gentilicos-v1.tsv`, UTF-8, com colunas `isoAlfa2`, `gentilico`, `fonte`, `revisaoOuData` e `fundamentoReuso`. É o insumo canônico do gerador e da verificação independente do enum. Os demais valores têm gentílico ausente.

| ISO alfa-2 | Forma | Ed. ou consulta | Fundamento de reuso e fonte |
| --- | --- | --- | --- |
| BR | brasileiro | Consultado em 2026-11-28 | Dado estruturado P1549 sob CC0. [Wikidata Q155](https://www.wikidata.org/wiki/Q155#P1549) · [Licença](https://www.wikidata.org/wiki/Wikidata:Licensing) |
| PT | português | Consultado em 2026-11-28 | Dado estruturado P1549 sob CC0. [Wikidata Q45](https://www.wikidata.org/wiki/Q45#P1549) · [Licença](https://www.wikidata.org/wiki/Wikidata:Licensing) |
| AR | argentino | Conferido em 2026-11-29 | Fato linguístico isolado, selecionado para o catálogo sem reproduzir a compilação. [Manual da FUNAG](https://funag.gov.br/manual/index.php?title=Top%C3%B4nimos_e_gent%C3%ADlicos) |

Registrar no manifesto a revisão `gentilicos-1`, o SHA-256 do insumo e seus pares ISO–forma. A revisão seguinte gera diferenças por ISO nas formas e nas evidências. A validação falha para chave duplicada ou não incluída no catálogo, campo ausente de evidência, divergência do manifesto ou gentílico publicado sem linha correspondente no TSV. O teste de dados empacotados compara o resultado com o TSV pelos recursos do teste e cobre a ausência de AQ. Nenhuma consulta de rede integra o teste.
