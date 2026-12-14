# Análise da Spec 019

**Data** 2026-12-04 · **Branch** `feature/019-cnae-cbo` · **Base** `6beb8f09541cf7ac6211fbadef2b8f76dee2771b`

A worktree avançou de `2e846b8` até a integração do MR #29. Os nove rascunhos e quatro protótipos foram arquivados e conferidos por hash. Os protótipos continuam locais e excluídos do commit documental. A tag final `v0.3.0` em `ce84367ebafb22d0b75b4d76978d3bb16efb791a` é ancestral da base e rege a comparação de API (IV.4).

## BMAD e Spec Kit

O desenho segue [R3 do PRD](../../docs/planejamento/v0.4.0/prd.md), [arquitetura transversal](../../docs/planejamento/v0.4.0/arquitetura.md) e [mapa de integração](../../docs/planejamento/v0.4.0/mapa-integracao.md). A 019 fornece o CNAE para o cadastro econômico e o CBO numérico para o cenário da APS. O exemplo integrado fiscal R3 fica na validação da release após 017, 018, 019 e 021.

O template ativo, a [spec](spec.md) e as clarificações foram conferidos antes da revisão do [plano](plan.md). O resolvedor do BMAD forneceu as lentes de crítica adversarial e casos de borda. As lacunas de verificação foram avaliadas sobre testes planejados. Os pareceres integrais ficam em `.squad-reviews/019-design/`. O Spec Kit resolveu a feature com `setup-plan.ps1 -Json`, `setup-tasks.ps1 -Json` e `check-prerequisites.ps1 -Json -RequireSpec -RequireTasks -IncludeTasks`. As [tarefas](tasks.md) foram derivadas após a primeira revisão de design.

## Pareceres e fechamento

| Rodada | Claude, TL | Agy, QA |
|---|---|---|
| 1, desenho | Aprovar com ajustes | Reprovar. Cobertura insuficiente de contratos e sigilo, e fronteira ArchUnit incompleta. |
| 2, desenho corrigido e tarefas | Aprovar com ajustes, com os dois bloqueios encerrados | Aprovar com ajustes, com os dois bloqueios encerrados |

| Tema | Decisão e evidência planejada |
|---|---|
| Pacote e reuso (II.3, VI.2–VI.4, VI.7) | `identidade.classificacao` usa o JDK, os próprios tipos, os contratos da raiz exata `identidade` e `mascara`. O ArchUnit proíbe dependências de outros pacotes do núcleo para ele. O desenho usa `DocumentMask`, `DocumentParser` e os presets existentes, com fachada Kotlin delegada. T006, T009, T015. |
| Formato e diagnósticos (III.2, V.3, V.4, VI.8) | A gramática fixa máscara completa da subclasse e perfil numérico de CBO. Os testes cobrem nulo, vazio, espaços, Unicode, separadores deslocados, zeros, mensagens exatas, `withRule` e as duas formas de saída. A suíte Kotlin repete as fronteiras em cada extensão. T003, T005–T010. |
| Metadados (JA-2, JA-5, V.4) | As oito combinações, as ausências equivalentes por nulo/vazio/U+0020, TAB/LF/NBSP preservados, igualdade e privacidade de texto ficam explícitos. T011–T014. |
| Proveniência (V.2, V.5–V.6) | Revalidamos o vetor e a máscara na CNAE-Subclasses 2.3, `cnaePrep` de sete posições no S-1005, a função do CBO do profissional no Quadro 3.2 do CDS e `225142` na RNDS. A evidência alfanumérica `2231F8` usa a publicação do Siscan pelo INCA, no escopo próprio. Os exemplos consomem só os campos isolados. [Pesquisa](research.md) · T003, T014–T015. |
| RED, JARs e compatibilidade (III.1–III.3, IV.4) | RED isolado por invariante, com evidências distintas para falta de API e falha de comportamento. Os JarITs exigem origem nos JARs dos módulos nos JDKs 8 e 21. Sondas Java/Kotlin usam `Cnpj`, `DocumentParser` e `DocumentFormatter` da v0.3.0. T004, T007, T010, T013, T016–T018. |

## speckit-analyze após os ajustes

| Requisitos e critérios | Tarefas |
|---|---|
| FR-001/002, SC-001 · apresentações CNAE | T003, T005–T007, T014 |
| FR-003, SC-002 · perfil numérico CBO e APS | T003, T008–T010, T014 |
| FR-004, SC-003 · metadados por edição | T011–T014 |
| FR-005, SC-001/002/004 · limites estruturais | T005–T010, T014–T015 |
| FR-006, SC-004 · rejeições e sigilo nos dois perfis | T005, T007–T008, T010–T011, T013–T014 |

**Resultado** 6 FRs, 4 SCs, 18 tarefas abertas e 6 campos com âncoras resolvidas nas tarefas de implementação. A conferência de consistência passou sem impedimentos documentais. A implementação, o Verify em JDK 8/21 e o restante dos gates de execução estão planejados em T005–T018.
