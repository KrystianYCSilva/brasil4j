# Análise — Vigência e histórico de revisões

**Data** 2026-12-05 · **Branch** `feature/022-vigencias` · **Base** `45f03d9ae432b787f37da9553eb3e3cb755e2565`

## BMAD e Spec Kit

O desenho cruza o PRD, AD-1/AD-2 e o mapa da release com a constituição 0.7.0, II.3/AR-10 e o contrato aprovado da 017. A pesquisa usa o MOS S-1.3 até NO 13/2026 e o leiaute S-1.3 até NT 08/2026. A evidência local da UEM ficou na área ignorada de trabalho.

A worktree avançou de `2e846b8` ao `develop` que contém o MR #35. Dez arquivos foram preservados por hash na atualização. O único protótipo de teste fica fora do índice e do checkout de execução da 022. A política de revisões e precedência é do produto. Os períodos da 020 e das credenciais dependentes usam os mesmos tipos, sujeitos aos contratos de cada spec.

## Gate de design

Candidato para revisão independente do Claude/TL pelas lentes BMAD `adversarial`, `edge-case-hunter` e `verification-gap`. O plano explicita o grafo 017 → 022 → {020, 023, 024, 028, 029}. A 017 está integrada em nível documental. T001 exige a implementação da 017 e os testes empacotados antes do primeiro RED da 022.
