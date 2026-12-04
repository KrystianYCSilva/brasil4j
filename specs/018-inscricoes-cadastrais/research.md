# Pesquisa · CNO, CAEPF, CEI e raiz do CNPJ

**Consulta** 2026-11-28. Foram comparados leiautes de declaração, a orientação cadastral da Receita Federal e o Anexo XV do CNPJ. O leiaute delimita campos operacionais. A especificação adota um subconjunto estrutural para cada tipo e mantém as verificações cadastrais no sistema consumidor.

| Evidência | Autoridade e revisão | Alcance verificável |
| --- | --- | --- |
| E018-1 | Ministério do Trabalho, [Manual RAIS, ano-base 2021](https://www.rais.gov.br/sitio/rais_ftp/ManualRAIS2021.pdf), instruções de preenchimento, seção C | Campo de matrícula CEI/CNO com 12 dígitos e CAEPF com 14, orientado pelo tipo declarado. Confirma o comprimento e o contexto da declaração. |
| E018-2 | RFB/MPS/MTE, [eSocial S-1.3 consolidado até NT 07/2026](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-07-2026/index.html), S-1005 `ideEstab`, e [Tabela 05](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-07-2026/tabelas.html) | Separa o tipo de inscrição do número de 12 ou 14 caracteres. As conferências de existência e vínculo no eSocial têm alcance próprio. |
| E018-3 | Receita Federal, [Cadastro Específico do INSS](https://www.gov.br/receitafederal/pt-br/assuntos/orientacao-tributaria/cadastros/cei/cadastro-especifico-do-inss-cei-1) e [manual de inscrição de obra a partir de matrícula CEI](https://www.gov.br/receitafederal/pt-br/assuntos/orientacao-tributaria/cadastros/cno/manual-cno/copy_of_inscrever-nova-obra-no-cno) | O CEI foi sucedido pelo CNO e pelo CAEPF conforme a natureza do cadastro. Ao inscrever obra a partir da matrícula, o CNO pode conservar o mesmo número. A coincidência explica por que o tipo deve vir da fonte, mesmo quando a matrícula foi aproveitada. |
| E018-4 | Receita Federal, [Anexo XV da IN RFB 2.119/2022 na redação dada pela IN RFB 2.229/2024](https://normas.receita.fazenda.gov.br/sijut2consulta/anexoOutros.action?idArquivoBinario=76204) e [FAQ CNPJ alfanumérico](https://www.gov.br/receitafederal/pt-br/centrais-de-conteudo/publicacoes/perguntas-e-respostas/cnpj/cnpj-alfanumerico.pdf) | A raiz ocupa as posições 1–8, seguida da ordem do estabelecimento e dos DVs. A publicação confirma coexistência de raízes numéricas e alfanuméricas. |

## Limites e vetores

O alfabeto estrito ASCII e a recusa de pontuação para essas entradas são escolhas de interoperabilidade (V.3). A pesquisa confirmou estrutura e contexto dos campos. O recorte não adota cálculo de DV para CEI, CNO ou CAEPF. Algoritmos encontrados em validações de aplicações exigiriam confirmação da versão e do tipo antes de uma eventual adoção (V.5–V.6). A raiz isolada não contém DV.

- `001234567890` é sintético e serve para aceitar CEI e CNO em tipos distintos. Uma versão com último caractere `０` deve falhar.
- `00012345678901` é sintético e serve para distinguir CAEPF dos perfis de 12 posições.
- `00012345` deve ser preservada nos dois perfis de raiz.
- `12ABC34501DE35` usa a base de referência publicada pela Receita para o CNPJ alfanumérico. A raiz `12ABC345` deve ser aceita só no perfil alfanumérico. `12aBC345` deve falhar.
