# Pesquisa da Spec 017

| Campo e uso | Evidência | Limite |
|---|---|---|
| Data em `AAAA-MM-DD` | eSocial S-1.3 NT 07/2026, campo `dtAdm` do S-2200. [Leiaute oficial](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-07-2026/index.html) | Data civil. Regras próprias de admissão são da aplicação. |
| Data em `DDMMAAAA` | Leiaute de Folha de Pagamento GRRF 2.0.4, registro 40, campo 14, página 16, Data de Nascimento. [Manual da Caixa](https://www.caixa.gov.br/Downloads/fgts-grrf-aplicativo-arquivos/Leiaute_Folha_Pgto_GRRF_v204.pdf#page=16) | O importador de docentes da UEM também usa esse formato, observação local sem acesso externo. A biblioteca adota a resolução estrita. |
| Competência `AAAA-MM` | eSocial S-1.3 NT 07/2026, campos `iniValid` e `fimValid`. [Leiaute oficial](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-07-2026/index.html) | A Spec 022 vai interpretar o par como vigência. |
| Competência `AAAAMM` | Convenção observada nos conversores de competência e no modelo de apuração numérico de Declarações da UEM, em código local sem acesso externo. | Texto com zeros e inteiro de seis dígitos são apresentações distintas do mesmo mês. O eSocial usa sua forma própria `AAAA-MM`. |
| Ano `AAAA` | eSocial S-1.3, campo `perApur` para apuração anual. [Leiaute oficial](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-07-2026/index.html) | A forma anual representa somente o ano. |
| Mês e ano numéricos | MIT leiaute JSON 1.0, retificado em 20/02/2025, pág. 2. [Leiaute oficial da RFB](https://www.gov.br/receitafederal/pt-br/assuntos/orientacao-tributaria/declaracoes-e-demonstrativos/DCTFWeb/arquivos/mit_leiaute_json_importacao_20-02-2025.pdf) | Mês com um ou dois dígitos e ano numérico em AAAA. A escrita do JSON completo fica no consumidor. |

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
