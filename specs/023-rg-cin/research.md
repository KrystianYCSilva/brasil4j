# Pesquisa — RG legado e Carteira de Identidade Nacional

**Conferência** 2026-12-05.

## Formato histórico e identificação

| Evidência | Autoridade, edição e alcance |
| --- | --- |
| E023-1 · S-2200 | O [leiaute eSocial 2.5 consolidado até NT 19/2020, S-2200](https://www.gov.br/esocial/pt-br/documentacao-tecnica/manuais/leiautes-do-esocial-v2-5-nt-19-2020.pdf/%40%40download/file#page=124) lista largura 14 no campo `nrRg` e `orgaoEmissor` como campo combinado. A [publicação da NT 19/2020](https://www.gov.br/esocial/pt-br/noticias/publicada-nota-tecnica-no-19-2020-com-ajustes-diversos-nos-leiautes-do-esocial) informa que os XSDs existentes permaneceram. |
| E023-2 · XSD primário | No [ZIP oficial 2.5 NT 18/2020](https://www.gov.br/esocial/pt-br/documentacao-tecnica/manuais/esquemas_xsd_v02-05-00_nt18.zip), `Esquemas XSD v02.05.00/evtAdmissao.xsd`, `TRg/nrRg` restringe `xs:string` de 2 a 14 e preserva espaços. `orgaoEmissor` é combinado e obrigatório no grupo, de 2 a 20 com espaços preservados. `dtExped` é opcional. SHA-256 do ZIP `64329d891a2d072ba4731724d03089b7d74809a9007ad52650628f1a175dbb19`. |
| E023-3 · Unicode | [W3C XSD 1.0, §4.3.1](https://www.w3.org/TR/xmlschema-2/#rf-length) mede comprimento de string por caracteres do XML. [XML 1.0, §2.2](https://www.w3.org/TR/xml/#charsets) fixa os caracteres legais. São bases para testar suplemento Unicode e UTF-16 malformado. |
| E023-6 · categorias Unicode | [UCD 15.0.0, UnicodeData](https://www.unicode.org/Public/15.0.0/ucd/UnicodeData.txt). Os JDKs 8 e 21 usam versões Unicode distintas, como registra a [documentação de Character](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Character.html). O [Unicode Consortium](https://www.unicode.org/consortium/utc-minutes/UTC-134-201301.html) reclassificou U+180E de Zs para Cf na edição 6.3. |
| E023-4 · CIN | O [Decreto 10.977/2022, arts. 3º e 15](https://www.planalto.gov.br/ccivil_03/_ato2019-2022/2022/decreto/d10977.htm) usa CPF como identificador nacional e prevê prazos de validade por idade na expedição, incluindo validade indeterminada a partir dos 60 anos. A biblioteca lê a validade declarada pela origem. |

O perfil documenta limites do **número** histórico. A extração entrega à biblioteca o texto do campo já lido do XML. Rejeitar controles Cc e número integralmente Zs é escolha desta spec. O XSD com espaços preservados pode aceitar tabulação onde o perfil rejeita. Na recusa, a aplicação conserva o campo original em sua origem. A definição de branco da 022 trata chaves técnicas por `trim()`, e a 023 preserva texto histórico conforme seu conjunto Zs. Cf, Zl e Zp em si ficam fora da rejeição por categoria. No XSD, órgão e UF formam outro campo; a opção de guardar os dois separadamente e admitir ausência independente atende importação parcial. Uma regra estadual só é executada se escolhida pelo consumidor.

Para manter a política igual nas JVMs, Zs corresponde a U+0020, U+00A0, U+1680, U+2000–U+200A, U+202F, U+205F e U+3000. Cc corresponde a U+0000–U+001F e U+007F–U+009F. Um campo sintético de dois pontos de código, U+180E e U+0020, passa pela verificação de conteúdo em ambos os JDKs. Dois U+00A0 devolvem formato inválido.

## Consumo na UEM

- O [Edital de matrícula nº 001/2025 do PDE/UEM](https://portal.nead.uem.br/site/web/images/_459eF3d/20250701_191730-editaln001_2025_pde_uem_uvr_seed_seti_matriculas.pdf#page=2) relaciona RG, CIN e CNH como alternativas no item 1.6.2(d).
- O [Manual da CVU/UEM do Vestibular de Inverno 2026](https://www.vestibular.uem.br/manuais/manual_candidato_62.pdf#page=20) exige documento oficial na prova e condiciona RG ou CIN digital à apresentação em aplicativo oficial. As condições do edital e do manual valem para os respectivos processos.
- Em fontes locais de consumo, o cadastro preserva número, órgão, UF e data de emissão em campos próprios conforme a origem. Essa evidência dá suporte à composição textual. Há também campos destinados a representações de RG alfanumérico mais longas, fora do perfil histórico da 023. A referência local fica na área ignorada da worktree, separada dos exemplos sintéticos e do material enviado a revisores.

## Aceitação e transição

O [Decreto 10.977/2022, arts. 25 e 28](https://www.planalto.gov.br/ccivil_03/_ato2019-2022/2022/decreto/d10977.htm) prevê dez anos desde 01/03/2022 para o modelo anterior e validade indeterminada para quem já tinha 60 anos nessa data. O [MGI informa 28/02/2032 como último dia geral](https://www.gov.br/gestao/pt-br/assuntos/editoria-2013-defeso-eleitoral/carteira-de-identidade-nacional-veja-como-emitir-o-novo-documento). O dia 28/02 é a orientação administrativa adotada para o exemplo, enquanto o art. 25 expressa o prazo em anos. O ensaio parametrizado de 01/03 testa a fronteira do consumidor. O art. 26 regula expedição da CIN em papel e trata de outra situação. A regra demonstra a transição de modelo sem declarar autenticidade nem o aceite de um processo institucional.

| Nascimento sintético | Último dia geral inclusivo | Consulta | Resultado no exemplo |
| --- | --- | --- | --- |
| 02/03/1962 | 28/02/2032 | 15/01/2032 e 28/02/2032 | Dentro do prazo geral |
| 02/03/1962 | 28/02/2032 | 29/02/2032, 01/03/2032 e 15/04/2032 | Fora do prazo geral |
| 01/03/1962 | 28/02/2032 | 15/04/2032 | Indeterminado pela idade na entrada em vigor |
| 02/03/1962 | 01/03/2032, apenas vetor sintético | 29/02/2032 e 01/03/2032 | Dentro do limite ilustrativo |
| 02/03/1962 | 28/02/2032 | 28/02/2022 | NAO_AVALIADO |

O vetor de origem usa ` 00.123-X ` no campo `nrRg` e `SSP/PR` em `orgaoEmissor`. O consumidor conhece a proveniência desse fragmento e fornece `SSP` e `PR` ao parser como metadados separados. Data de expedição, se presente, permanece no arquivo de origem. Os exemplos também usam a mesma instância sintética de `Cpf` em três vias com validade desconhecida, finita ou sem termo.
