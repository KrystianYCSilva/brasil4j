# Pesquisa da Spec 017

| Campo e uso | Evidência | Limite |
|---|---|---|
| Data em `AAAA-MM-DD` | eSocial S-1.3 NT 08/2026, campo `dtAdm` do S-2200. [Leiaute oficial](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-08-2026) | Data civil. Regras próprias de admissão são da aplicação. |
| Data em `DDMMAAAA` | Leiaute de Folha de Pagamento GRRF 2.0.4, registro 40, campo 14, página 16, Data de Nascimento. [Manual da Caixa](https://www.caixa.gov.br/Downloads/fgts-grrf-aplicativo-arquivos/Leiaute_Folha_Pgto_GRRF_v204.pdf#page=16) | O importador de docentes da UEM também usa esse formato, observação local sem acesso externo. A biblioteca adota a resolução estrita. |
| Competência `AAAA-MM` | S-1000 `iniValid` e `fimValid` em `evtInfoEmpregador.xsd`, v2.5 NT 18. A forma mês e ano também consta no [leiaute S-1.3 NT 08/2026](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-08-2026). | Ler cada campo como `YearMonth`. O fim opcional, a ordem e as demais condições de aceitação pertencem à aplicação. A Spec 022 interpreta o par como período. |
| Competência `AAAAMM` | Convenção observada nos conversores de competência e no modelo de apuração numérico de Declarações da UEM, em código local sem acesso externo. | Texto com zeros e inteiro de seis dígitos são apresentações distintas do mesmo mês. O eSocial usa sua forma própria `AAAA-MM`. |
| Apuração mensal `AAAA-MM` e anual `AAAA` | S-1200 e S-1299, `ideEvento/perApur`. Os XSDs v2.5 NT 18 delimitam o comprimento de 4 a 7. A escolha pelo indicador consta no [leiaute v2.5 NT 19, seções dos eventos](https://www.gov.br/esocial/pt-br/documentacao-tecnica/manuais/leiautes-do-esocial-v2-5-nt-19-2020.pdf/%40%40download/file/Leiautes%20do%20eSocial%20v2.5%20%28cons.%20at%C3%A9%20NT%2019.2020%29.pdf) e no [leiaute S-1.3 NT 08/2026](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-08-2026). | Para `indApuracao=1`, ler `2020-12` como mês. Para `indApuracao=2`, ler `2020` como ano do 13º. O consumidor escolhe o perfil. `2020-13` e `202012` não atendem ao campo mensal. |
| Mês e ano numéricos | MIT leiaute JSON 1.0, retificado em 20/02/2025, pág. 2. [Leiaute oficial da RFB](https://www.gov.br/receitafederal/pt-br/assuntos/orientacao-tributaria/declaracoes-e-demonstrativos/DCTFWeb/arquivos/mit_leiaute_json_importacao_20-02-2025.pdf) | Mês com um ou dois dígitos e ano numérico em AAAA. A escrita do JSON completo fica no consumidor. |

O [pacote oficial do eSocial v2.5 NT 18](https://www.gov.br/esocial/pt-br/documentacao-tecnica/manuais/esquemas_xsd_v02-05-00_nt18.zip) tem SHA-256 `64329D891A2D072BA4731724D03089B7D74809A9007AD52650628F1A175DBB19`. Foram conferidos `evtInfoEmpregador.xsd` (`iniValid` obrigatório, `fimValid` opcional, forma com ano iniciado em 2 e mês de 01 a 12) e `evtRemun.xsd`/`evtFechaEvPer.xsd` (`perApur` com comprimento 4 a 7). A validação de campos e a regra que seleciona sua apresentação têm evidências distintas.

A edição do MIT retificada em 20/02/2025 foi conferida na p. 2. O PDF tem SHA-256 `4E840B311CCACFAB72A4B44AAF0F2E49443A210B5E1CA445D9000E07D87BF314`. No GRRF, a evidência da edição 2.0.4 é o trecho indexado do PDF oficial. O download direto redirecionou e o arquivo não pôde ser conferido por hash nesta rodada.

As edições do eSocial são fotografias dos respectivos leiautes. A [agenda oficial](https://www.gov.br/esocial/pt-br/centrais-de-conteudo/agenda/agenda-1) informa implantação por item e ambiente. A aplicação seleciona o perfil a partir do campo e da edição histórica ou da janela aplicável. Os marcos de recepção e as datas do fato são referências de negócio distintas da gramática civil. Conferência em 14/12/2026. Ver [catálogo de fontes](../../docs/fontes.md).

O catálogo registra os recortes em F-30 a F-33. Os exemplos usam valores sintéticos de calendário e não usam o PDF GRRF como fixture.

A biblioteca usa dígitos ASCII de largura fixa e rejeita correção automática de datas. São decisões explícitas para a conferência dos arquivos. Ano 0001 a 9999 decorre da largura e da adoção do calendário civil.


## Fase 0 — decisões para o plano

- **Decisão.** Usar formatadores imutáveis de largura fixa sobre `java.time`, com resolução ISO estrita, `Locale.ROOT` e caracteres definidos por `DecimalStyle.STANDARD`.
- **Fundamento.** As cinco formas já estão identificadas na pesquisa. A entrada preserva o significado civil e é independente do locale em ambas as JVMs.
- **Alternativa avaliada.** Formatação permissiva e autodetecção mudariam o resultado para campos de largura incorreta ou dias inexistentes.

- **Decisão.** Tratar o inteiro AAAAMM como forma de entrada e saída da competência. A checagem de seis dígitos antecede a conversão no parser compacto. Já a emissão textual comporta zeros iniciais do ano.
- **Fundamento.** Um inteiro não registra zeros iniciais. O resultado da comparação é sempre o `YearMonth`, inclusive para a futura Spec 022.
- **Alternativa avaliada.** Transformar todo mês diretamente em inteiro encerraria o caso válido de anos textuais anteriores a 1000.

- **Decisão.** Projetar `YearMonth` em `PeriodoMit` com mês e ano numéricos em JDK puro.
- **Fundamento.** A edição do leiaute confirma os dois campos. A aplicação decide como associá-los ao restante da declaração.
- **Alternativa avaliada.** Um serializer específico para todo o MIT exigiria tipos e regras fora do recorte aprovado.
