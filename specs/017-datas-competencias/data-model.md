# Modelo de dados · Datas e competências

| Campo canônico | Tipo e domínio | Apresentação |
|---|---|---|
| <a id="data-civil"></a>`DataBrasileira.data` | `LocalDate` no ISO gregoriano proléptico, ano 1–9999 | `AAAA-MM-DD` ou `DDMMAAAA` |
| <a id="competencia"></a>`Competencia.mes` | `YearMonth`, mês 1–12 e ano 1–9999 | `AAAA-MM` ou `AAAAMM` textual |
| <a id="competencia-inteira"></a>`Competencia.mesInteiro` | Mesmo `YearMonth`, ano 1000–9999 | Inteiro `AAAAMM` com seis posições |
| <a id="ano-de-referencia"></a>`AnoReferencia.ano` | `Year`, ano 1–9999 | `AAAA` |
| <a id="mes-apuracao"></a>`PeriodoMit.mesApuracao` | Inteiro 1–12, parte do par imutável | `MesApuracao` numérico |
| <a id="ano-apuracao"></a>`PeriodoMit.anoApuracao` | Inteiro 1000–9999, parte do par imutável | `AnoApuracao` numérico |

Os nomes identificam os campos de rastreio, inclusive entradas e saídas validadas, sem impor campos internos aos tipos. O perfil escolhido controla a leitura. Textos ausentes ou inválidos resultam em vazio. A emissão conserva o valor e exige a faixa da apresentação. O consumidor escreve os campos do MIT.
