# Modelo de dados — Vigência e histórico de revisões

| Campo | Tipo | Invariante |
| --- | --- | --- |
| <a id="data-inicio"></a>`VigenciaData.inicio` | `LocalDate` | Obrigatório e inclusivo. |
| <a id="data-fim"></a>`VigenciaData.fim` | `Optional<LocalDate>` | Fim inclusivo ≥ início ou sem termo. `LocalDate.MAX` explícito é finito. |
| <a id="competencia-inicio"></a>`VigenciaCompetencia.inicio` | `YearMonth` | Obrigatório e inclusivo. |
| <a id="competencia-fim"></a>`VigenciaCompetencia.fim` | `Optional<YearMonth>` | Fim inclusivo ≥ início ou sem termo, distinguível do máximo finito. |
| <a id="historico-chave"></a>`HistoricoVigencias.chave` | `String` | Referência opaca do consumidor preservada por toda a linhagem. |
| <a id="revisao-numero"></a>`Revisao.numero` | `long` | Zero para estado inicial, incremento unitário por mudança aceita. Revisão é metadado interno. |
| <a id="revisao-origem"></a>`Revisao.origem` | `Optional<String>` | Vazia em zero. Nas mudanças é referência obrigatória, inclusive na retirada. |
| <a id="ocorrencia-revisao"></a>`OcorrenciaVigencia.revisaoDeOrigem` | `long` | Identidade local à linhagem, igual ao número de revisão que incluiu ou substituiu. Preservada nas sobras. |
| <a id="ocorrencia-periodo"></a>`OcorrenciaVigencia.periodo` | `P` | Período registrado na revisão consultada. Sobras usam os mesmos dados da ocorrência. |
| <a id="ocorrencia-prioridade"></a>`OcorrenciaVigencia.prioridade` | `int` | Valor explícito, maior número vence. Mesma prioridade pode ser adjacente e rejeita sobreposição. |
| <a id="ocorrencia-valor"></a>`OcorrenciaVigencia.valor` | `T` | Obrigatório. Referência fornecida pelo consumidor, que responde pela imutabilidade do conteúdo. |
| <a id="ocorrencia-origem"></a>`OcorrenciaVigencia.origem` | `String` | Referência opaca da criação. Preservada nos recortes, separada da origem da revisão consultada. |
| <a id="trecho-periodo"></a>`TrechoEfetivo.periodo` | `P` | Contíguo, cronológico e contido no registro da ocorrência que vence. Sem trechos para lacunas. |
| <a id="trecho-ocorrencia"></a>`TrechoEfetivo.ocorrencia` | `OcorrenciaVigencia<P,T>` | Fonte vencedora com identidade, prioridade, valor e origem. Consolidação exige a mesma `revisaoDeOrigem` na linhagem consultada. |
| <a id="exemplo-declarada"></a>`CarteiraExemplo.validadeDeclarada` | `Optional<VigenciaData>` / `VigenciaData?` | Ausência de informação ou período civil declarado, com fim finito ou sem termo. Tipo só dos exemplos. |
| <a id="exemplo-aceitacao"></a>`CarteiraExemplo.aceitacao` | Histórico civil independente | Chave opaca de modelo e edição, referência civil e revisão explícitas. O consumo preserva o dado declarado. |

`R` e `P` são associados por fábrica fechada: `LocalDate` com `VigenciaData`, `YearMonth` com `VigenciaCompetencia`. A aplicação conserva a cópia corrente se precisar de uma sequência única por chave. As instâncias publicadas e as coleções são imutáveis quanto à estrutura. A estrutura interna da revisão, o índice de precedência e o algoritmo de fronteiras são detalhes do [plano](plan.md).
