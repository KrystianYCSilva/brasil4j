# Pesquisa — Vigência e histórico de revisões

**Conferência** 2026-12-05.

| Evidência | Autoridade, edição e recorte | Uso na 022 |
| --- | --- | --- |
| E022-1 | eSocial, [MOS S-1.3 consolidado até NO 13/2026, §14.3](https://www.gov.br/esocial/pt-br/documentacao-tecnica/manuais/mos-s-1-3-consolidada-ate-a-no-s-1-3-13-2026.pdf/%40%40download/file#page=40). As tabelas guardam períodos por chave e rejeitam período conflitante para a mesma chave. A rubrica 001 tem uma ocorrência encerrada em 2015-12 e outra iniciada em 2016-01. | Fronteira mensal, adjacência e um caso de histórico. A prioridade explícita é uma política da biblioteca. O exemplo de rubrica usa uma única prioridade. |
| E022-2 | eSocial, [leiaute S-1.3 até NT 08/2026, S-1010](https://www.gov.br/esocial/pt-br/documentacao-tecnica/leiautes-esocial-versao-s-1-3-nt-08-2026/index.html). A identificação de rubrica tem início obrigatório, fim opcional e representação AAAA-MM. Fim informado deve ser igual ou posterior ao início. | Fim sem termo e mês único. O exemplo adapta a entrada inteira do consumidor pela 017 e demonstra uma conferência local do período. |
| E022-3 | Uso observado em código de consumo da UEM. Um modelo de período de apuração usa início e fim como inteiros de competência, fim ausente para intervalo sem termo e consulta a partir de `YearMonth`. | Justifica a entrada AAAAMM no exemplo e o uso da conversão da 017. As referências locais ficam na evidência da worktree. Os exemplos usam dados sintéticos. |
| E022-4 | Presidência da República, [Decreto 10.977/2022, arts. 15 e 25](https://www.planalto.gov.br/ccivil_03/_ato2019-2022/2022/decreto/d10977.htm). O art. 15 inclui validade indeterminada em um perfil da carteira. O art. 25 trata a aceitação transitória dos modelos anteriores com exceção etária. | Confirma que o período declarado e a aceitação do modelo são dimensões distintas. A 023 trata o caso concreto da CIN e do RG. |
| E022-5 | MGI, [Portaria MGI 8.821/2026](https://legis.sigepe.gov.br/legis/detalhar/25014). A edição altera um ponto facultativo do calendário federal dentro da mesma janela anual. | Contexto de consumo da 020. Uma data pode ter classificação diferente conforme a edição aplicada. |

A política da biblioteca usa revisão ordinal local, origem textual, prioridades explícitas e recortes imutáveis. Inclusão, alteração de validade e exclusão no eSocial têm suas próprias regras de aceitação e transmissão. O histórico da biblioteca serve à preparação e à reprodução de uma conferência local.

## Vetores independentes

### Rubrica e competência

A chave sintética R001 segue as fronteiras do exemplo do MOS. Em R1, incluir 201510–201512 com valor A e origem E1. Em R2, incluir uma ocorrência sem termo desde 201601 com valor B e origem E2. Em R3, substituir apenas 201602 por valor C e origem E3, todos na prioridade zero.

| Revisão | Consulta AAAAMM | Seleção esperada | Origem da seleção |
| --- | --- | --- | --- |
| 0 | 201512 | Ausente | Ausente |
| 1 | 201512 | A | E1 |
| 1 | 201601 | Ausente | Ausente |
| 2 | 201601 | B | E2 |
| 2 | 201602 | B | E2 |
| 3 | 201602 | C | E3 |
| 3 | 201603 | B | E2 |

Na revisão 3, os períodos registrados são 201510–201512 (A), 201601–201601 (B), 201602–201602 (C) e 201603 sem termo (B). Os dois recortes de B têm a identidade da inclusão na revisão 2. O mês 201613 é rejeitado pelo parser da 017 antes de qualquer consulta ao histórico.

### Precedência e extremos

- Regra de janeiro a abril com prioridade 0 e exceção de março com prioridade 2. Resultado janeiro–fevereiro, março, abril. Maio é lacuna. Retirar março da prioridade 2 revela a geral e registra a origem da retirada.
- Em cada unidade, usar mínimo como início de uma regra sem termo e o máximo isolado como exceção finita. A sequência efetiva tem duas partes. A primeira termina no antecessor do máximo; a segunda contém só o máximo e é finita. Sem exceção, o mesmo mínimo e fim sem termo geram um único trecho sem termo. Um único período fechado no máximo gera um único trecho finito. Em cada unidade, `semFim(a)` intersectado com `fechada(a, maximo)` devolve esta última. Subtrair ou retirar `fechada(maximo, maximo)` deixa só a lateral anterior quando `a < maximo`; com `a == maximo`, a subtração fica vazia e a retirada gera lacuna. Incluir `semFim(maximo)` na prioridade de um período fechado que contém o máximo gera conflito. Substituir o mesmo ponto final por um período finito cria um vencedor finito no máximo e preserva a origem da lateral anterior.
- Uma regra de 01 a 03/03/2024 menos 02/03/2024 resulta em 01 e 03. O vetor mensal análogo usa janeiro a março e retira fevereiro. 29/02/2024 isolado inclui somente o próprio dia.

### Carteira sintética

A origem da carteira informa um período fechado, um início com declaração sem termo ou nenhuma validade. O exemplo consulta uma regra sintética de aceitação do modelo vigente até 31/12/2025, usando a mesma revisão em 31/12/2025 e 01/01/2026. Os dados declarados permanecem iguais nos dois resultados. A data do exemplo é ilustrativa.

## Alternativas

[Guava Range](https://guava.dev/releases/33.4.8-jre/api/docs/com/google/common/collect/Range.html) e [Apache Commons Range](https://commons.apache.org/proper/commons-lang/apidocs/org/apache/commons/lang3/Range.html) cobrem intervalos genéricos. Aqui, os tipos expressam duas granularidades civis, e o histórico determina a ocorrência efetiva por prioridade e revisão. O núcleo usa `java.time` e coleções JDK.
