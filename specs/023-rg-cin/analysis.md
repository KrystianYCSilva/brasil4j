# Análise — RG legado e CIN

**Data** 2026-12-05 · **Branch** `feature/023-rg-cin` · **Base** `2f199301c1fa2b7d5173550177c7155eaaf907b9`

## BMAD e Spec Kit

O recorte segue o [PRD](../../docs/planejamento/v0.4.0/prd.md), AD-4 e a separação de validade declarada na [arquitetura de release](../../docs/planejamento/v0.4.0/arquitetura.md). A 022 está integrada documentalmente. O primeiro RED da 023 depende de seu contrato funcional em `develop`. As APIs de CPF e documentos já existem na v0.3.0 final.

A worktree avançou de `2e846b8` até o `develop` contendo o MR #36. Dez arquivos foram preservados por hash. O protótipo local fica fora do índice e do checkout isolado de execução. A [pesquisa](research.md) registra ZIP oficial do eSocial 2.5, fontes legais, orientação do MGI e o conjunto Unicode adotado. Evidência local da UEM permanece na área ignorada da worktree.

## Revisão independente

O Claude/TL examinou `214d4d0` pelas lentes BMAD adversarial, casos de borda e lacunas de verificação antes da geração das tarefas. A rodada 1 retornou **APROVAR COM AJUSTES**. O parecer integral está em `.squad-reviews/023-design/`. A rodada 2 confirmou os ajustes e as 18 tarefas no commit `455365d` com **APROVAR**, sem bloqueios. O parecer fica em `.squad-reviews/023-design/r2-claude-tl.md`. A observação sobre órgão vazio foi aplicada. A tag v0.3.0 confirma que `ValidationRule<T>` e `ValidationResult<T>` são públicos e aceitam o registro composto, que `Rejection` aceita código e que o parser publicado oferece `withRule`.

| Achado | Decisão |
| --- | --- |
| B1 · identidade | Só `NumeroRgLegado` implementa `Document`. O `RgLegado` composto compara número e expedição. O contrato publicado de `Document` permanece aplicável. T005/T006 demonstram os dois escopos de igualdade. |
| B2 · Unicode | Fixar Cc e Zs pela UCD 15.0.0. Casos U+180E e Zs de referência aparecem no contrato, nos testes e nos JarITs. |
| B3 · rejeição de linha | `RgLegado.parseS2200V25` reutiliza o parser de número e devolve `ValidationResult<RgLegado>` com códigos fixos de metadados. A regra do consumidor só recebe registro aceito. A estrutura evita parser por linha. |
| B4 · arquitetura | T002 registra as allowlists de RG e CIN e a aresta exata para `VigenciaData` antes de código. T015 prova a ausência de arestas reversas e RG → UF. |
| B5/M1 · transição | O exemplo devolve `NAO_AVALIADO` antes da janela. O corte 28/02/2032 é orientação do MGI. O ensaio com outro limite verifica parametrização. |
| M2/M3 · dados declarados | Igualdade literal descreve a declaração da origem, não o documento físico. O consumidor guarda declaração parcial recusada e não a converte em ausência. |
| M4/M5/M6 · perfil | O perfil é identificado pelo S-2200 v2.5. A pesquisa diferencia Zs, controles e as facetas do XSD. O metadado de órgão do registro usa seu próprio contrato, e rejeições preservam a fonte no consumidor. |
| M7/M8 · mensagens e sigilo | Mensagem de nulo da CIN acompanha a 022. Na v0.3.0, `Cpf.toJava()` devolve o próprio delegado Java, sem criar outro objeto, fato conferido na implementação publicada. O teste distingue a apresentação padrão da leitura explícita dos componentes. |

## speckit-analyze

As 18 tarefas foram derivadas com o template ativo após a revisão de design. A análise documental confere seis requisitos, seis critérios, oito âncoras do modelo, links locais, facetas do ZIP oficial e fronteiras de idade e transição.

| Rastreio | Evidência planejada |
| --- | --- |
| FR-001/002, SC-001/002 | T005–T007, número literal, identidade, rejeição de expedição e regra posterior. |
| FR-003, SC-003 | T008–T013, CPF composto, formas declaradas, limites e recusa de fonte parcial. |
| FR-004, SC-004 | T011–T013, corte etário, janela geral de 2032 e formato de aceitação do consumidor. |
| FR-005/006, SC-005/006 | T005–T013, sigilo e resultados nos JARs Java/Kotlin em JDK 8 e 21. |
| Constituição III, IV, VI | T001–T004 e T014–T018, arquitetura, TDD, fontes, regressões e revisão do diff futuro. |

A análise revisada ficou sem bloqueadores. Os gates de execução pertencem à implementação, após a 022 funcional em `develop`.
