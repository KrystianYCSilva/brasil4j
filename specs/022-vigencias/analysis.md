# Análise — Vigência e histórico de revisões

**Data** 2026-12-05 · **Branch** `feature/022-vigencias` · **Base** `45f03d9ae432b787f37da9553eb3e3cb755e2565`

## BMAD e Spec Kit

O desenho cruza o [PRD](../../docs/planejamento/v0.4.0/prd.md), [AD-1/AD-2](../../docs/planejamento/v0.4.0/arquitetura.md) e o [mapa](../../docs/planejamento/v0.4.0/mapa-integracao.md) com a constituição 0.7.0, II.3/AR-10 e o [contrato aprovado da 017](../017-datas-competencias/contracts/api.md). A [pesquisa](research.md) usa o MOS S-1.3 até NO 13/2026 e o leiaute S-1.3 até NT 08/2026. A evidência local da UEM ficou na área ignorada de trabalho.

A worktree avançou de `2e846b8` ao `develop` com o MR #35. Dez arquivos foram preservados por hash na atualização. O protótipo de teste fica fora do índice e do checkout de execução. A 017 está integrada documentalmente. T001 exige a implementação de seu contrato antes do primeiro RED da 022. A 020 e as credenciais dependentes reutilizam os tipos temporais conforme suas próprias specs.

## Revisão independente

O Claude/TL examinou o design publicado em `fefc98d` pelas lentes BMAD `adversarial`, `edge-case-hunter` e `verification-gap`, antes de gerar as tarefas. A rodada 1 retornou **APROVAR COM AJUSTES**. O parecer integral está em `.squad-reviews/022-design/`. A rodada 2 confirmou os ajustes e as tarefas no commit `c65aa87`, com veredito **APROVAR** e sem bloqueios. O parecer fica em `.squad-reviews/022-design/r2-claude-tl.md`. A observação sobre Failsafe foi aplicada em T016.

| Achados | Decisão aplicada |
| --- | --- |
| M1 · máximo finito e sem termo | Contrato e vetores fixam interseção finita no empate, recorte sem sucessor possível, inclusão conflitante e retirada/substituição na borda, em T005/T006 e T008–T012. |
| M2 · responsabilidade de `tempo` | AD-1 prevê o histórico. O plano fixa linhagem local, prioridade explícita e identidade de criação. T018 atualiza a descrição e verifica AR-10 quando o pacote estiver funcional. |
| M3 · igualdade e sigilo | Períodos têm igualdade estrutural. Histórico e projeções têm identidade de objeto, evitando igualdade instável baseada em payload. A paridade compara campos e a apresentação usa marcadores fixos. |
| M4 · teto de revisões | T008/T009 verificam o incremento e o teto por uma operação interna pura. Os snapshots públicos só começam em revisão zero. |
| B1/B6 · rejeições | Validação textual com `String.trim()`, preservação literal e mensagens nativas enumeradas. T005/T008/T011 cobrem as categorias por comportamento. |
| B2/B3 · proveniência | Consolidação usa `revisaoDeOrigem` na linhagem. Inclusão e substituição usam o mesmo argumento para a nova ocorrência e sua revisão. Retirada guarda somente a origem da revisão nova e conserva a origem das sobras. |
| B4/B5 · Kotlin e edição | Typealiases e extensões de leitura anulável em T007/T010. A edição é escolhida por chave opaca de modelo e edição no exemplo de T014. |
| B7/B8 · bases e custo | Compatibilidade pública com v0.3.0 final e regressão da 017 contra o SHA de `develop` fixado em T001. O plano declara espaço por snapshot, custo de lookup de revisão e de varredura de fronteiras. |

## speckit-analyze

As tarefas foram derivadas com o template ativo após a primeira revisão do desenho. A análise de consistência conferiu os artefatos da 022, 8 requisitos, 6 critérios, 21 tarefas abertas, 16 âncoras do modelo e o roteiro sintético de 7 consultas da rubrica. O resultado documental ficou sem bloqueadores. Os gates de execução pertencem à implementação, condicionada à 017 funcional em `develop`.

| Rastreio | Evidência planejada |
| --- | --- |
| FR-001/002, SC-001 | T005–T007, períodos, ordem, bissexto e virada de ano em ambas as unidades. |
| FR-003/004/006, SC-002/004/005 | T008–T010, precedência, origem, revisão zero, erros e sequência efetiva. |
| FR-003/005/006, SC-003/004 | T011–T013, substituição, retirada, lacunas, reprodução e proveniência. |
| FR-007/008, SC-005/006 | T007, T010, T013–T017, conversão 017, exemplos de rubrica e carteira e JARs Java/Kotlin. |
| Constituição III, IV, VI | T001–T004 e T018–T021, TDD por invariante, AR-10, JDK 8/21, bytecode 52 e regressões por baseline. |
