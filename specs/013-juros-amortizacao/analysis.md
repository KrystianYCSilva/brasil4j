# Análise de Consistência · Spec 013 (`013-juros-amortizacao`)

- **Data:** `2026-11-28`
- **Branch / Worktree:** `feature/013-juros-amortizacao` (`work/013-juros-amortizacao`, base `2e846b8`, `origin/develop`)
- **Escopo:** análise pré-código (estilo `speckit-analyze`, somente leitura) entre `spec.md`, `plan.md`, `tasks.md`, `contracts/api.md`, `research.md` e a constituição v0.6.0. Nenhum código de produção foi escrito.
- **Origem:** rascunho da sessão Antigravity `9afeb0a6`, verificado de forma independente.

## 00. Análise v3: implementação, revisão e evidência (2026-11-30)

Esta seção prevalece sobre as seções seguintes, que ficam como histórico.

**Ajustes depois da Spec 015** (`a821d91`):
- a branch foi rebaseada sobre `ab25b44`, que já contém as Specs 012 e 015;
- `RegraDominio`, `AplicacaoRegra` e `LimitesMonetarios` são reutilizados da 015, sem nova definição;
- as fontes foram renumeradas para **F-25** (juros e equivalência) e **F-26** (Price e SAC), porque a F-24 pertence à 015 (UF→DDD);
- os nomes seguem a convenção `deX` e a política de nulos é NPE;
- o gate de mutação é 90%.

**Ciclos TDD:** o RED de cada comportamento está no corpo dos commits.

| Comportamento | Commit | RED | GREEN |
| --- | --- | --- | --- |
| `Prazo` e `ConvencaoDias` | `e41b46e` | 11 falhas por UOE | 30 |
| `PotenciaFracionaria` | `e41b46e` | 85 falhas por UOE | 85 |
| Juros simples e compostos (US1) | `f276673` | 16 falhas e 319 erros | 341 |
| Séries | `3e62eb1` | 3 falhas e 13 erros | 16 |
| Parcela e cronograma | `dd4b5a6` | 7 falhas e 11 erros | 18 |
| Motores Price, SAC e motor americano do consumidor | `dd4b5a6` | 11 falhas e 36 erros | 57 |
| Kotlin | `f7a1394` | 1 falha e 4 erros | 6 |

A caracterização de `CalculadoraFinanceira` ficou verde antes e depois da extração de `ValidacaoContexto`.

**Vetores:**
- 91 linhas (13 casos × 7 modos, fator e taxa) congeladas em `JurosVetoresEquivalenceTest`, com valores esperados de um oráculo Python `decimal` de 250 dígitos, independente da implementação.
- A saída é idêntica em JDK 8 e 21.

**Revisão independente de código (T059).** O Codex estava sem créditos e o Antigravity sem cota (reinício em cerca de 86 h). Por isso as duas revisões foram feitas por modelos Claude, o que dá **independência menor que a de um fornecedor diferente**.
- **Claude Sonnet (12 lentes):** APROVA, sem MUST nem SHOULD FIX. Ele fez fuzz contra oráculos exatos, com 0 divergências: 3.000 casos de `fatorComposto` nos 6 modos e 20.000 cronogramas Price. Deixou quatro sugestões.
- **Claude Opus (revisão numérica adversarial):** REFUTADO por **término e desempenho**, sem nenhum valor errado. Foram comparados cerca de 96 mil casos com o oráculo exato, e a saída foi idêntica byte a byte em JDK 8 e 21. O defeito:
  - em `taxaAcumulada` com `UP`, quando ∏(1+i) = 1 exatamente, a envoltória cruzava o zero e o laço dobrava a precisão sem decidir;
  - com 10.000 itens isso levava 487 s.

**Correções (T060), com TDD:**
- **`a8f78e4`:** quando a envoltória cruza o zero, o sinal é decidido uma vez por comparação exata. O produto exato em árvore é calculado uma única vez e reaproveitado. `strictfp` em `exigirMagnitude`. D3 (passo 6) e D6 atualizados.
  - RED: `ArredondamentoTerminacaoTest`, 25 casos com limite de 2 s, estourou o tempo. Um dublê com envoltória que nunca fica exata não terminava em nenhum dos 7 modos.
  - Depois:

    | Série | Antes | Depois |
    | --- | --- | --- |
    | 10.000 itens em `UP` | 486.604 ms | 330 ms (JDK 21) e 403 ms (JDK 8) |
    | `casos7` | 59.127 ms | 181 ms (JDK 8) |

- **`f5aa581`:**
  - cópia tipada das parcelas, com IAE para lista crua poluída;
  - documentação de que a fábrica não confere os juros contra a taxa;
  - nulos verificados antes do número da parcela.
- **`55f1bd7`:** `Int.periodos` passa a `Int.prazoEmPeriodos`.

Nenhum achado foi rejeitado. A salvaguarda geral por bisseção não foi implementada: fora do zero a envoltória sempre termina, e um teste com um dublê demonstra isso.

**Gates (T061), em `55f1bd7`:**

| Gate | Resultado |
| --- | --- |
| `clean verify` | core 22.167 + 105 ITs, Kotlin 83 + 101 ITs, exemplos 73, iguais em JDK 21 e JDK 8 |
| JaCoCo | core 99,5% de linhas e 95,6% de branches; Kotlin 98,5% e 100% |
| Bytecode | 52 nos dois JARs |
| PIT, limiar 90 | global 91,38% (1.897 de 2.076); `financas` 90,3% (1.494 de 1.654) |
| japicmp contra v0.2.0 | exit 0, sem incompatibilidade |
| Desempenho no domínio padrão | pior caso do fallback exato em cerca de 1 s, dentro de D2; nenhuma classe de teste passa de 2 s |

**Veredito v3:** nenhum achado aberto. Pronto para o PR (T062).

## 0. Análise v2, depois da revisão do plano (2026-11-28, `d764ebc`)

A revisão de plano do Codex deu **REPROVA**. Todos os pontos foram recalculados de forma independente e aceitos. As decisões do mantenedor também foram aplicadas, e a revisão está no commit `d764ebc`. As seções 1 a 4 abaixo registram a análise v1 e valem como histórico. Onde houver conflito, esta seção prevalece.

**Veredito v2:** não restam achados CRÍTICOS, ALTOS nem MÉDIOS, nem perguntas abertas para o mantenedor.

| Situação | Achados | Resolução |
| --- | --- | --- |
| Resolvido | A3, A14 (Price degenerado) | Rejeitado por padrão com IAE estática (`SistemaAmortizacao.PRIMEIRA_PARCELA_AMORTIZA`). A regra é substituível por `SistemaAmortizacao.price(regra)`. |
| Resolvido | A6 (correção numérica, era crítico) | Arredondamento correto e único em todos os modos, com envoltórias de arredondamento dirigido. Newton serve só para o candidato, e a decisão final vem da comparação exata (research D3). |
| Resolvido | A7 (prestação Price) | Calculada como racional exato e arredondada uma única vez (`dividirExato`). |
| Resolvido | A8 (fator simples) | `round_ctx(1 + i·p)`. A regra padrão é fator > 0, substituível por `comRegraFatorSimples`. |
| Resolvido | A9 (reconciliação) | Moeda validada primeiro com mensagem própria, limites de 38 dígitos conferidos nas fábricas e juros zero sobre saldo zero. |
| Resolvido | A11 (nulos) | `NullPointerException` com mensagem estática, conforme JA-5. Os demais argumentos inválidos lançam IAE. |
| Resolvido | A15 (extensibilidade) | `RegraDominio<T>` público em `financas`, sem depender de `identidade` (AR-5). Todo limite e toda rejeição é um padrão substituível. |
| Resolvido | A17, A18, A19 | `ValidacaoContexto` compartilhado com `CalculadoraFinanceira` (mensagens preservadas). `emPeriodos` foi removido. O Kotlin ganhou sobrecargas. |
| Resolvido | A1, A2, A4, A5, A12, A13 | Vetores, ordem das tarefas e RED/GREEN separados por comportamento (T001–T062). |
| Mitigado | A10 (dependência das Specs 012 e 015) | A implementação só começa depois do merge da 012 (já feito, `6dd2aef`) e da 015, com os gates T005 e T007. |
| Mitigado | A16 (localizador B3 §3.3.1.1) | Conferir na T056 ou omitir. Nunca será citado como "oficial". |
| Pré-existente | P1 (Spec 008, V.4) | `Dinheiro.exigirMesmaMoeda` repete os códigos de moeda na mensagem. Fica para a Spec 015. A 013 não toca nisso. |

**Decisões de escopo do mantenedor:**
- O `Prazo` padrão aceita numerador até 36.600 e denominador até 1.000. O teto estrutural é 10^6/10^5, e o custo de ampliar a regra está documentado.
- Os juros usam a taxa publicada em `Percentual`.
- O fator simples ≤ 0 é rejeitado por padrão.
- A política de nulos é NPE.
- Todos os limites são padrões que o consumidor pode estender.

**Cobertura:** todos os requisitos FR-001 a FR-010 e critérios SC-001 a SC-004 têm ao menos uma tarefa. Toda tarefa de código tem antes um teste RED.

**Evidência dos vetores:** protótipo e saídas idênticas em JDK 1.8.0_512 e 21.0.13.1, guardados no scratchpad da sessão (`v013/`). Os vetores serão congelados nos testes na T007.

## 1. Verificação independente dos vetores

Programa descartável (`BigDecimal` de `100` dígitos, `HALF_EVEN`, raiz por Newton-Raphson com estimativa `StrictMath`) executado no JDK 21.0.13.1 e no JDK 1.8.0_512; **saída idêntica nas duas JVMs**. Resultado completo em `research.md` D12.

| Vetor | Resultado |
| --- | --- |
| `1.01^12`, montante `1126.83`, juros `126.83` | confere |
| `1.01^(3/2)` (34 dígitos), montante `1015.04`; simples `1015.00` | confere |
| `12%` a.a. → a.m. `0.009488792934582974126355069193493956` | confere (arredondando a diferença, não o fator) |
| `13.65%` a.a. → a.d. `0.0005078803732618577986939783524132244`; ida e volta `1.1365` (erro relativo `1.2·10^-35`) | confere |
| `1%` a.m. → a.a. `12.6825030131969720661201%` | confere |
| Price `1000.00/1%/12`: `88.85` ×11, `88.84`, juros `66.19`, última amortização `87.96` | confere |
| SAC `1000.00/1%/12`: `83.34` ×4, `83.33` ×8, juros `65.00` | confere |
| SAC `0.01/3`: `0.01, 0.00, 0.00` | confere |

**Divergências registradas** (nenhum valor numérico estava errado): (a) Price `R$ 0.01`/`3` não "quita antes", a prestação arredondada é `0.00` e a última parcela absorve o saldo; só `R$ 0.02` quita antes; (b) `fatorSimples` só é exato para prazo inteiro; (c) critério de parada do Newton trocado por `6` iterações fixas; (d) limites de `Percentual` (`38` dígitos, escala `40`) ausentes no rascunho; (e) caso Price degenerado `R$ 1.00`/`1200` não previsto; (f) IDs `F-22`/`F-23` pertencem à Spec 012, corrigidos para `F-25`/`F-26`.

## 2. Achados da análise de consistência

| # | Gravidade | Categoria | Achado | Resolução |
| --- | --- | --- | --- | --- |
| A1 | ALTA | Proveniência | O rascunho usava `F-22`/`F-23`, já reservados à Spec 012; `develop` usa até `F-21`. | `spec.md`, `plan.md`, `tasks.md` usam `F-25`/`F-26` (T037). Resolvido. |
| A2 | ALTA | Inconsistência de contrato | Fatores arredondados antes de subtrair `1` perdem dígitos (31 em vez de 34) e zeram taxas minúsculas; contradizia o vetor `12%` a.a. → a.m. do próprio rascunho. | Taxa efetiva `round(fatorTrabalho - 1)` em `spec.md` (Clarifications, FR-003), `contracts/api.md` e `research.md` D4. Resolvido. |
| A3 | ALTA | Cobertura | Caso de borda do Price com prestação arredondada `<=` juros não estava especificado (amortização negativa possível). | `FR-006` com `clamp(prestação - juros, 0, saldo)`, edge case, tabela D7 e teste T025. Resolvido (decisão de negócio ao mantenedor, ver seção 4). |
| A4 | MÉDIA | Ambiguidade | `aplicarSerie` não dizia se devolve juros ou montante. | Clarifications e `contracts/api.md`: devolve o montante. Resolvido. |
| A5 | MÉDIA | Inconsistência de plano | `Percentual` só aceita `38` dígitos e escala `<= 40`; o rascunho citava apenas a escala. | `FR-003` e `contracts/api.md` limitam a `min(precisão, 38)` e `40` casas; teste em T017. Resolvido. |
| A6 | MÉDIA | Determinismo | Parada do Newton por convergência cria ramo inalcançável e dependente do dado (PIT) e não prova identidade JDK 8/21. | `6` iterações fixas com demonstração de convergência (`research.md` D3); vetores congelados rodam nos dois JDKs (T010, T019, T042). Resolvido. |
| A7 | MÉDIA | Referência cruzada | `spec.md` e `checklists/requirements.md` apontavam `research.md` D4 para o caso Price; o correto é D7. | Corrigido nos dois arquivos. Resolvido. |
| A8 | MÉDIA | Referência cruzada | `plan.md` citava T047 para a revisão independente; em `tasks.md` é T045. `quickstart.md` citava T006/T040 e um `Real.zero()` inexistente. | `plan.md`, `quickstart.md` ajustados (`Real.deInteiro(0)`, T024, T035). Resolvido. |
| A9 | MÉDIA | Dependência | A numeração `F-25`/`F-26` e os blocos de `README`, `CHANGELOG` e `docs/*` dependem da integração da Spec 012. | Gate T004 em `tasks.md` e decisão "Delivery order" no plano; `JurosAmortizacao.kt` separado de `Financas.kt`. Mitigado. |
| A10 | MÉDIA | Conformidade `FR-009` | Nada verificava que 013 não importa tipos da 012. | T041 inclui a busca por imports da Spec 012. Resolvido. |
| A11 | BAIXA | Conformidade `JA-5` | Argumentos nulos lançam `IllegalArgumentException`, não `NullPointerException`. | Documentado em `FR-008` e `contracts/api.md`; é a política já publicada em `Percentual`/`Dinheiro`/`AritmeticaMonetaria`. Aceito. |
| A12 | BAIXA | TDD | Teste RED de interface inexistente falharia por erro de compilação, não pelo motivo esperado. | `tasks.md` (cabeçalho e T024): esqueleto mínimo que compila e lança `UnsupportedOperationException`. Resolvido. |
| A13 | BAIXA | Mutação | Vetores pesados distorcem o PIT. | T019 usa o sufixo `*EquivalenceTest`, já excluído em `brasil4j-core/pom.xml`. Resolvido. |
| A14 | BAIXA | Questão aberta | Aceitar ou rejeitar cronogramas Price degenerados (prestação arredondada `<=` juros com `n > 1`). | Default: aceitar e documentar (`V.6`); pergunta ao mantenedor em T047 e `research.md` D7. Aberto, sem bloquear. |

Contagem: **CRÍTICA** 0; **ALTA** 3 (resolvidas); **MÉDIA** 7 (6 resolvidas, 1 mitigada); **BAIXA** 4 (3 resolvidas, 1 aceita); mais 1 questão aberta ao mantenedor (A14).

## 3. Cobertura requisito → tarefa

| Requisito | Tarefas |
| --- | --- |
| `FR-001` (`Prazo`, `ConvencaoDias`) | T008, T009 |
| `FR-002` (`Juros`, fatores, raiz `q`) | T010, T011, T012, T013, T015 |
| `FR-003` (equivalência, acumulados) | T017, T018, T019 |
| `FR-004` (operações monetárias genéricas) | T014, T015, T017, T018 |
| `FR-005` (contrato, valores, invariantes) | T020–T024, T027, T028 |
| `FR-006` (Price e SAC) | T025, T026, T028, T029 |
| `FR-007` (Kotlin, exemplos, `F-25`/`F-26`) | T031–T040 |
| `FR-008` (erros estáticos, nulos) | T008, T012, T013, T017, T020, T022 |
| `FR-009` (aditivo, sem Spec 012) | T041 |
| `SC-001` (34 dígitos, JDK 8/21) | T010, T019, T042 |
| `SC-002` (propriedades `n` `1..1200`) | T027 |
| `SC-003` (verify, japicmp, PIT) | T041, T042, T043 |
| `SC-004` (motor do consumidor) | T024, T035 |

Todos os requisitos e critérios têm ao menos uma tarefa; toda tarefa de código tem teste RED antecedente.

## 4. Conformidade com a constituição v0.6.0

- `I.1`–`I.3`: spec, pesquisa, plano, tarefas e esta análise precedem o código; Design Quality Gate e Design Decisions presentes.
- `II.1`–`II.3`: invariantes nos tipos de valor; calendário e índices fora do escopo; sem dependência entre contextos.
- `III.1`–`III.3`: TDD por invariante, vetores congelados, `*JarIT` Java e Kotlin.
- `IV.1`–`IV.6`: Java 8 puro (`BigDecimal.sqrt` evitado), só JDK no core, JaCoCo, japicmp `v0.2.0`, PIT `>= 89`, DocLint e Dokka.
- `V.2`, `V.5`, `V.6`: `F-25`/`F-26` `CONVENCAO_TECNICA`, nenhum termo "oficial", convenções e sistemas como opções do consumidor.
- `VI.1`–`VI.9`: gate completo no plano; revisão independente em T045.
- `VII.1`–`VII.4`: branch `feature/*` de `develop`, PR com checks, `CHANGELOG`.

**Pendências para o mantenedor**: (1) aceitar ou rejeitar o cronograma Price degenerado (`research.md` D7); (2) confirmar a integração da Spec 012 antes de T004.

**Conclusão do gate pré-código:** zero inconsistências críticas ou altas pendentes. Liberado para execução TDD após a integração da Spec 012.

## 5. Evidência de execução (a preencher na implementação)

| Tarefa | RED (motivo esperado) | GREEN | Refactor | Data |
| --- | --- | --- | --- | --- |
| T008–T009 | _pendente_ | _pendente_ | _pendente_ | — |
| T010–T011 | _pendente_ | _pendente_ | _pendente_ | — |
| T012–T016 | _pendente_ | _pendente_ | _pendente_ | — |
| T017–T019 | _pendente_ | _pendente_ | _pendente_ | — |
| T020–T030 | _pendente_ | _pendente_ | _pendente_ | — |
| T031–T036 | _pendente_ | _pendente_ | _pendente_ | — |
| T041–T043 | comandos e pontuações de JDK 8/21, bytecode, japicmp e PIT: _pendente_ | | | — |
| T045 | achados da revisão independente: _pendente_ | | | — |

## Verificação final · 2026-12-14

- **Status** Entregue na 0.3.0: a tag `v0.3.0` (`ce84367`) contém `Juros`, `Prazo`, `ConvencaoDias` e a amortização Price e SAC.
- **Tarefas** 62 de 62 marcadas em `tasks.md`.
- **CHANGELOG** Seção `0.3.0` de `CHANGELOG.md`.
- **Reexecução da tag** Em 2026-12-14, numa worktree destacada da `v0.3.0`, `clean verify` passou em Corretto 8u512 e 21.0.13 sem falhas, e `check-bytecode.py` confirmou bytecode 52 nos JARs do núcleo e do Kotlin.
