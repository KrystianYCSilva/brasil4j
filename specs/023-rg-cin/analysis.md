# Análise — RG legado e CIN

**Data** 2026-12-05 · **Branch** `feature/023-rg-cin` · **Base** `2f199301c1fa2b7d5173550177c7155eaaf907b9`

## BMAD e Spec Kit

O recorte segue o [PRD](../../docs/planejamento/v0.4.0/prd.md), AD-4 e a distinção de validade declarada da [arquitetura de release](../../docs/planejamento/v0.4.0/arquitetura.md). A 022 está integrada em nível documental. Sua implementação funcional em `develop` é pré-requisito do primeiro RED da 023. O `Cpf` e os contratos de documento já estão na v0.3.0 final.

A worktree avançou de `2e846b8` até o `develop` contendo o MR #36. Dez arquivos foram preservados por hash. O protótipo local de teste fica fora do índice e do checkout isolado de execução. A pesquisa conferiu o ZIP oficial e o leiaute histórico, as fontes da CIN e a aplicação da transição. A evidência de código da UEM fica na área ignorada da worktree.

## Revisão independente

Candidato antes de gerar tarefas. As lentes BMAD são `adversarial`, `edge-case-hunter` e `verification-gap`. O design separa RG literal, sigla de UF textual, declaração da CIN e transição do modelo antigo. O Claude examina somente os arquivos públicos do candidato.
