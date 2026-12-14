# Análise da Spec 016

**Data** 2026-12-04 · **Branch** `feature/016-paises` · **Base** `79a57025b1d0130f3b88b7d2c2d73533f7c75d00`

A worktree avançou de `2e846b8` até a integração do PR #28. Os nove rascunhos foram preservados e verificados por hash. A referência de compatibilidade é a tag final `v0.3.0`, commit `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, ancestral da base atual (IV.4).

## BMAD e Spec Kit

O recorte segue [R2 do PRD](../../docs/planejamento/v0.4.0/prd.md) e o [mapa de integração](../../docs/planejamento/v0.4.0/mapa-integracao.md). A 016 fornece os dados de país e os vínculos por edição para o cenário institucional. A 029 consome `Pais` no exemplo. Foi usado o resolver do BMAD instalado e aplicado o recorte das lentes de crítica adversarial, casos de borda e lacunas da verificação planejada. Os pareceres integrais e os estados de execução ficam na worktree, em `.squad-reviews/016-design/`.

O Spec Kit resolveu os templates ativos, conferiu a [spec](spec.md) e as clarificações, atualizou o [plano](plan.md) e o Design Quality Gate e derivou as [tarefas](tasks.md) após a primeira revisão de design. `setup-plan.ps1 -Json`, `setup-tasks.ps1 -Json` e `check-prerequisites.ps1 -Json -RequireSpec -RequireTasks -IncludeTasks` resolveram a mesma feature.

## Pareceres e decisões

| Rodada | Claude, TL | Agy, QA |
|---|---|---|
| 1, spec e design | Aprovar com ajustes | Reprovar. Testes incompletos para o contrato das tabelas e a evolução do catálogo. |
| 2, design revisado e tarefas | Aprovar com ajustes, com os dois bloqueios encerrados | Aprovar com ajustes, com os dois bloqueios encerrados |

| Tema | Decisão e rastreio |
|---|---|
| Numérico, vigência e curadoria (V.2, V.3, JA-9) | O contrato usa o numérico ISO do CLDR. A pesquisa explica o uso estatístico de `158` pela ONU. Três chaves e ordinais ficam estáveis na versão principal. A edição documenta retiradas. A curadoria fixa `AC`, `TA`, `001` e `XK`, com rejeição de identificador não classificado. T003–T007, T011–T012, T021. |
| Evolução e dados offline (IV.4, VI.8) | Fixtures testam retirada, acréscimo ao final, três chaves sem reatribuição e mudanças de DDI. No Verify, vetores independentes, digest completo da projeção pública e testes Python offline. O gate de manutenção confere os blobs e reproduz o manifesto. T006–T007, T011–T012, T022–T025. |
| Ordenação e ausências (III.2, TQ-10) | Casos Unicode na largura exata, DDIs com larguras distintas e fixture de evolução com ordem de declaração diferente de alfa-2. O gerador ordena numericamente os DDIs de cada país e o núcleo ordena a consulta inversa por alfa-2. T004, T011–T014. |
| Valores de leiaute (V.4, JA-2, JA-5, JA-6) | Exceções e mensagens exatas para entradas inválidas isoladas, fronteiras de branco ASCII, metadados e chaves literais, cópia defensiva, `Iterable` de passo único e igualdade/hash que ignoram a ordem e repetições idênticas do mapa. A precedência entre erros simultâneos fica a critério da implementação. Mensagens fixas omitem os dados de entrada. T016–T020. |
| Consumo e licenças (III.3, IV.2, VI.6) | Tipos e extensões Kotlin usados a partir do JAR Kotlin, paridade nos caminhos presente/ausente, leitura dos avisos e licenças via `JarFile` do núcleo e regressões de Geografia na `v0.3.0`. O TSV de gentílicos permanece canônico nos recursos de teste, compartilhado pelo gerador e pelo teste JVM. T008–T009, T013–T014, T018–T025. |

A sondagem em cópias locais dos insumos fixados confirmou os blobs dos dados, os 249 identificadores únicos por índice com nomes, BR/076, AF/004, TW/158, DDI 1 compartilhado, 212 → EH/MA, SH → 247/290 e ausência de DDI para AQ. A conferência corrigiu a transcrição do blob da licença CLDR. As fontes e os limites de distribuição dos dados constam da [pesquisa](research.md).

## speckit-analyze após os ajustes

| Requisitos e critérios | Tarefas |
|---|---|
| FR-001 e FR-002, SC-001 · catálogo e buscas | T004–T005, T008–T010 |
| FR-003, SC-005 · gentílicos e proveniência | T003, T006–T010 |
| FR-004, SC-002 · DDIs e ausências | T011–T015 |
| FR-005 e FR-006, SC-003 · tabelas e interpretação literal | T016–T020 |
| FR-007, SC-004 · fontes, licenças e manutenção | T003, T006–T007, T011–T012, T022 |
| FR-008, SC-004 · paridade e consumo | T008–T010, T013–T015, T018–T020, T023–T025 |
| FR-009, SC-006 · evolução e compatibilidade | T006–T007, T011–T012, T022–T025 |

**Resultado** 9 FRs, 6 SCs, 26 tarefas abertas com IDs únicos e 15 campos com referências resolvidas no modelo. As ligações documentais da spec, plano e tarefas resolvem na branch. A checagem de consistência passou sem achados impeditivos para a implementação. O roteiro em JDK 8 e 21, os testes de consumo pelos JARs, a compatibilidade com a v0.3.0 e os demais gates de execução permanecem nas tarefas da implementação.
