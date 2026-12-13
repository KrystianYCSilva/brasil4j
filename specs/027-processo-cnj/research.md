# Pesquisa — Número único de processo CNJ

**Consulta** 2026-12-13.

| Evidência | Autoridade e edição | Alcance confirmado |
|---|---|---|
| E027-1 | CNJ, [Resolução 65/2008, cadastro do ato](https://atos.cnj.jus.br/atos/detalhar/atos-normativos?documento=119), art. 1º, §§ 1º a 6º, e [texto publicado](https://atos.cnj.jus.br/files/resolucao_65_16122008_04032013165912.pdf#page=2) | A numeração possui seis campos em `NNNNNNN-DD.AAAA.J.TR.OOOO`. O ano identifica o ajuizamento. O art. 1º admite ocultar zeros do sequencial em interfaces de consulta. O perfil de importação conserva todos os dígitos. |
| E027-2 | CNJ, [DJe 211 de 10/12/2009, Anexo VIII, pp. 48–49](https://www.cnj.jus.br/dje/jsp/dje/DownloadDeDiario.jsp?dj=DJ211_2009-ASSINADO.PDF&statusDoDiario=ASSINADO#page=48) | Os incisos I–V deslocam o DV ao final com valor `00`, calculam `98 − resto` no módulo 97 e retornam o resultado de dois dígitos à posição original. O teste de resto 1 do inciso VI é necessário, mas sozinho admite pares de DV distintos e congruentes. O perfil exige os dígitos calculados pelos incisos III–IV. |
| E027-3 | eSocial, [leiaute S-1.3 consolidado até NT 07/2026](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-07-2026/index.html#:~:text=Informar%20a%20origem%20do%20processo%2Fdemanda), S-2500, `infoProcesso/origem` e `nrProcTrab` | Origens `1` e `3` usam processo judicial de 20 algarismos; origem `2` usa referência de 15 algarismos de CCP/NINTER. Para `dtSent >= 2026-04-27`, o 14º dígito deve ser `5` na origem 1 e `4` ou `8` na origem 3. Essa condição pertence ao evento. |
| E027-4 | TJPR, [Sistema de Numeração Única, guia do campo Número do Processo](https://portal.tjpr.jus.br/snu-daemon/) | No TJPR, a combinação de segmento e tribunal é `8.16`. O guia da consulta distingue os zeros opcionais do sequencial dos zeros obrigatórios da unidade. O vetor de Justiça Comum usa `8.16` e dados sintéticos. |

## Vetores sintéticos recalculados

A tabela foi conferida por resto de divisão inteira com precisão arbitrária. Os exemplos usam combinações de campos sintéticas, sem consulta de existência do processo ou de unidade específica.

| Base na ordem do cálculo, terminada em `00` | Resto | DV | Apresentação |
|---|---:|---|---|
| `00001232026502000100` | 90 | `08` | `0000123-08.2026.5.02.0001` |
| `00001242026502000100` | 8 | `90` | `0000124-90.2026.5.02.0001` |
| `00002142026502000100` | 0 | `98` | `0000214-98.2026.5.02.0001` |
| `00001232026816000100` | 32 | `66` | `0000123-66.2026.8.16.0001` |
| `99999992026502000100` | 49 | `49` | `9999999-49.2026.5.02.0001` |
| `00001042026502000100` | 96 | `02` | `0000104-02.2026.5.02.0001` |
| `00001302026502000100` | 1 | `97` | `0000130-97.2026.5.02.0001` |

Substituir os DVs `98`, `02` e `97` pelos pares `01`, `99` e `00`, respectivamente, conserva o resto 1 da verificação do número rearranjado, mas o resultado difere do DV calculado e a interpretação rejeita o campo. A base que começa com `9999999` excede um `long` assinado mesmo sem retirar os zeros finais.

## Exemplo S-2500

Usar `00001230820265020001` para a origem 1, `00001236620268160001` para a origem 3 e `000000000000001` para a origem 2. Os fragmentos judiciais usam `dtSent=2026-05-20`, em que a condição do segmento já se aplica. Um fragmento de controle com origem desconhecida fica preservado para o aplicativo. O exemplo demonstra a escolha por origem e a leitura da referência no evento. Catálogos, validação completa do XML e consultas cadastrais ficam na aplicação.
