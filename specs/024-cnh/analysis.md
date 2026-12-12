# Análise — Registro nacional e CNH

**Data** 2026-12-12 · **Branch** `feature/024-cnh` · **Base** `2f199301c1fa2b7d5173550177c7155eaaf907b9`

O desenho segue o [PRD](../../docs/planejamento/v0.4.0/prd.md), a [arquitetura](../../docs/planejamento/v0.4.0/arquitetura.md) e o [contrato da 022](../022-vigencias/contracts/api.md). A 022 está integrada em nível documental. O primeiro RED depende de sua implementação funcional. A worktree avançou de `2e846b8` e o protótipo foi preservado por hash fora do índice.

A [pesquisa](research.md) distingue fontes de formato, facetas do XSD histórico, periodicidade, vencimento declarado e a Deliberação 279/2026 com referendo da Resolução 1.033. O exemplo usa data e revisão de forma explícita.

## Revisão independente

O Claude/TL examinou `136c654` pelas lentes BMAD adversarial, casos de borda e lacunas de verificação antes de gerar as tarefas. Veredito inicial **APROVAR COM AJUSTES**. Os pareceres estão na área local `.squad-reviews/024-design/`. A rodada 2 confirmou os ajustes e as 18 tarefas no commit `a1247f4`, com veredito **APROVAR**. O parecer está em `.squad-reviews/024-design/r2-claude-tl.md`. As observações sobre fachada Kotlin, AR-2, autoridade da CEFIC e vetores de suspensão/cassação foram aplicadas.

| Questões | Decisão |
| --- | --- |
| 1–2 · Nulos | Duas sobrecargas Kotlin espelham o Java. A que recebe vencimento exige valor. Sem vencimento há emissão e validade desconhecida. |
| 3 e 9 · Via | A emissão abre a projeção civil da via. Igualdade usa registro e datas, preservando a representação de dois espelhos idênticos nesses dados. |
| 4 e 11 · Ato | Seleção por data e revisão explícitas em histórico civil do consumidor. O exemplo conserva o corte de publicação, vencimento e estado externo na referência. T011/T013 provam bordas, exclusões e revisão anterior sem ato. |
| 5 · Arestas | O plano lista classes e pacotes exatos. T002 declara antes do RED e T015 verifica o isolamento e a direção das dependências. Kotlin usa o tipo Java. |
| 6–8 · Estrutura | Escopo de apresentação, extensão por regra, zeros preservados, brancos como formato inválido e origem explícita para qualquer recuperação. |
| 10 · Fontes | Texto do DOU da Deliberação 279, referendo 1.033, Resolução 1.020 por URL único e denominação da CEFIC conferida. |
| 12 · Baselines | `v0.3.0` final é fixada agora. O SHA concreto da 022 funcional deve ser registrado antes de TDD, quando existir. |

## speckit-analyze

A análise cruzou sete requisitos, seis critérios, 18 tarefas e nove âncoras. Conferiu fontes, links locais, facetas históricas e vetores de consulta às revisões. O resultado documental ficou sem bloqueadores. Os gates em JDK 8 e 21 pertencem à implementação.

| Rastreio | Evidência planejada |
| --- | --- |
| FR-001/004, SC-001 | T005–T007, estrutura do registro e origem do campo. |
| FR-002/003, SC-002/003 | T008–T010, emissão, vencimento e projeção civil inclusiva. |
| FR-004/007, SC-006 | T011–T013, seleção na origem, ato por revisão e data, estado externo e bordas. |
| FR-005/006, SC-004/005 | T005–T013, sigilo, operações explícitas e paridade empacotada. |
| III, IV e VI | T001–T004 e T014–T018, TDD isolado, CI, compatibilidade, fontes e revisão futura do diff. |
