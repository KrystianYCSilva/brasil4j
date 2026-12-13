# Análise da Spec 020

**Data** 2026-12-04 · **Branch** `feature/020-calendario-brasileiro` · **Base** `da92fb2dba5e78934dc7fef05775f57b6d9e582a`

A worktree avançou de `2e846b8` até a integração documental da 019 pelo MR #30. Os nove rascunhos foram preservados e conferidos por hash. A tag final `v0.3.0`, `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, é ancestral e rege a compatibilidade de API. Em 2026-12-13, a worktree incorporou `c1c3c6e`, após o MR #45, preservando os nove artefatos da 020. A 022 está documentada na base, com implementação ainda pendente.

## BMAD e Spec Kit

O desenho segue o [PRD](../../docs/planejamento/v0.4.0/prd.md), a [arquitetura transversal](../../docs/planejamento/v0.4.0/arquitetura.md) e o [mapa](../../docs/planejamento/v0.4.0/mapa-integracao.md). A dependência de implementação é `017 → 022 → 020`. A revisão usou as lentes BMAD de crítica adversarial e casos de borda, com lacunas de verificação avaliadas sobre os testes planejados.

O Spec Kit resolveu o template ativo e a [spec](spec.md), consolidou o [plano](plan.md) e derivou as [tarefas](tasks.md) após a primeira revisão de design. `setup-plan.ps1 -Json`, `setup-tasks.ps1 -Json` e `check-prerequisites.ps1 -Json -RequireSpec -RequireTasks -IncludeTasks` localizaram a mesma feature.

## Pareceres e decisões

| Rodada | Claude, TL | Agy, QA |
|---|---|---|
| 1, design | Aprovar com ajustes | Reprovar por lacunas nos testes de construção/diagnósticos e no oráculo anual financeiro. |
| 2, design corrigido e tarefas | Aprovar com ajustes. Conferiu o tratamento dos dois bloqueios. | Confirmação pendente. O CLI retornou cota esgotada (`RESOURCE_EXHAUSTED`, HTTP 429), com renovação em cerca de 20 horas no momento da tentativa. |
| 3, confirmação do desenho e das tarefas (2026-12-13, `428617d`) | — | Aprovar com ajustes. Confirmou os dois bloqueios resolvidos. Pediu testes explícitos de nulidade em construção, classificação e ajuste, inclusive precedência sobre a verificação de cobertura. |
| 4, conferência do ajuste (2026-12-13, `1a6a62d`) | — | Aprovar. Conferiu T005 e T011 com a estratégia do plano e o contrato, incluindo o diagnóstico fixo e a validação antes da cobertura. |

Os pareceres integrais ficam na worktree em `.squad-reviews/020-design/`. Os ajustes finais abaixo incorporam os pareceres recebidos. O gate documental VI.9 foi concluído. Os pareceres trataram dos artefatos de planejamento e dos testes previstos.

| Tema | Decisão e rastreio |
|---|---|
| Fontes e janela (V.2, V.5–V.6) | O nacional fixo cobre 2003–2026 e reconhece o primeiro 20/11 em 2024. As duas edições federais preservam as 19 datas gerais do art. 1º, com a passagem de 28/10 para 30/10. As 13 datas financeiras distinguem 9 feriados e 4 dias não úteis próprios do recorte. O contrato registra o CMN como autoridade do perfil e a Febraban como evidência operacional, inclusive para 03/04. [Pesquisa](research.md) · T003, T005, T008, T011. |
| Construção e classificação (III.2, V.4, JA-5–JA-6) | Validar registros e cobertura antes de criar o snapshot. O planejamento cobre duplicidade, cópia defensiva, `Iterable` vazio e de passo único, matriz de perfis, horários parciais, igualdade/hash e exceções de tipo e texto exatos sem dados de entrada. T005–T009, T011. |
| Ajuste e limites (III.2, VI.8) | Diferenciar data encontrada, fim de cobertura e política parcial necessária. Os vetores cobrem base parcial, ambos os sentidos, parcial em fim de semana, início e fim da janela, dias elegíveis e inelegíveis em `LocalDate.MIN/MAX`, e a política omitida no Kotlin. T011–T014. |
| Nulidade nas consultas (V.4, III.2) | Achado da rodada 3 aceito. T005 planeja testes de `de(null)` e `classificar(null)`. T011 cobre no plano os argumentos obrigatórios das duas sobrecargas de `ajustar` e exige a mesma exceção e mensagem quando faltarem direção ou política com data-base fora da cobertura. O contrato público permanece o mesmo. |
| Fronteira temporal (II.3, VI.7, AR-10) | T001 exige a 022 funcional em `develop` e confirma fim finito máximo versus sem termo. Divergência reabre o design antes do RED. T002 registra a aresta do calendário para a classe exata `tempo.VigenciaData` antes do código, e T015 prova o isolamento no núcleo. AR-2 e o POM cobrem as dependências do adaptador. |
| Consumo e regressão (III.3, IV.4) | Os dois JarITs verificam `VigenciaData` e os tipos novos no JAR core, a fachada Kotlin no seu JAR e os resultados dos perfis em JDK 8/21. A sonda `Real` compara fonte e comportamento da API publicada e o Verify futuro cobre também as regressões da 022 integrada. T007, T010, T013–T018. |

## speckit-analyze após os ajustes

| Requisitos e critérios | Tarefas |
|---|---|
| FR-001/002, SC-001 · perfis e feriados nacionais | T003, T005–T007 |
| FR-003, SC-002 · edições federais e limites parciais | T003, T008–T010 |
| FR-004, SC-003 · edição financeira e distinções | T003, T011–T014 |
| FR-005, SC-004 · edições fornecidas, cobertura e proveniência | T006, T008–T009, T011–T014 |
| FR-006, SC-003 · ajuste e resultados sem data | T011–T014 |
| FR-007, SC-001–004 · paridade, JARs e exemplos | T007, T010, T013–T018 |

**Resultado documental** 7 requisitos, 4 critérios, 18 tarefas abertas, 16 campos com citações resolvidas, links locais conferidos, 19 datas por edição federal e 13 no perfil financeiro. A análise de consistência passou. O Agy aprovou o pacote documental. A disponibilidade de `VigenciaData` da 022 e a entrada de arquitetura de T002 condicionam o início da implementação.
