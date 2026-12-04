---
title: "Mapa de integração da v0.4.0"
template: po-initiative-map
status: final
updated: 2026-12-04
---

# Mapa de integração da v0.4.0

## Base, estado e pré-requisitos

O snapshot verificado do `origin/develop` é `e7b8fb0`. A v0.3.0 final aponta para `ce84367` e é a referência dos gates. As Specs 001–015 estão em `develop`, incluindo a 015 de conformidade. O rascunho de Município e CEP passou para a **030**. Os artefatos de planejamento vivem em worktrees de feature.

Na tabela, **documentado** indica que os pré-requisitos documentais foram conferidos e que restam o parecer de design e a análise de consistência individuais. A **018** tem implementação e gates locais registrados em 2026-12-04 sobre `e7b8fb0`: 22.643 testes aprovados em cada JDK, PIT de 91%, japicmp e sondas contra `v0.3.0`. A implementação está no diff local e os logs ficam na área de evidência da worktree. A revisão do diff e a integração estão pendentes. Revalidar a matriz da candidata após atualizar a base. Cada branch se atualiza a partir de `develop` antes de executar seu ciclo de implementação, preservando protótipos para evidência e mantendo o RED em base isolada.

| Spec | Entrega | Precisa de | Estado no snapshot |
|---|---|---|---|
| 017 | Datas e competências | — | Documentado |
| 022 | Vigências | 017 | Documentado |
| 016 | Países | — | Documentado |
| 030 | Município e CEP | — | Documentado |
| 018 | Inscrições cadastrais | — | Implementada e validada localmente |
| 019 | CNAE e CBO | — | Documentado |
| 021 | Chave de NF-e/NFC-e | — | Design bloqueado pela decisão de fronteira em `fiscal.nfe` |
| 025 | Título de eleitor | — | Documentado |
| 026 | CGC | — | Documentado |
| 027 | Número de processo CNJ | — | Documentado em `identidade.cnj` |
| 020 | Calendário brasileiro | 022 | Documentado |
| 023 | RG legado e CIN | 022 | Documentado |
| 024 | CNH | 022 | Documentado |
| 028 | RNM e CRNM | 022 | Documentado |
| 029 | Passaporte brasileiro | 022, 016 (exemplos) | Documentado |

```mermaid
flowchart LR
  S017["017 · Datas e competências"]
  S022["022 · Vigências"]
  S016["016 · Países"]
  S030["030 · Município e CEP"]
  S018["018 · Inscrições cadastrais"]
  S019["019 · CNAE e CBO"]
  S021["021 · Chave de NF-e/NFC-e"]
  S025["025 · Título de eleitor"]
  S026["026 · CGC"]
  S027["027 · Número de processo CNJ"]
  S020["020 · Calendário brasileiro"]
  S023["023 · RG legado e CIN"]
  S024["024 · CNH"]
  S028["028 · RNM e CRNM"]
  S029["029 · Passaporte brasileiro"]
  S017 --> S022
  S022 --> S020
  S022 --> S023
  S022 --> S024
  S022 --> S028
  S022 --> S029
  S016 -.->|exemplos| S029
```

## Sequência e pontos de decisão

- A validação documental ocorre para todas as specs antes de iniciar código novo. Cada uma passa por spec, plan, revisão do design, tasks e `speckit-analyze`. As decisões e os pareceres ficam registrados por incremento.
- O caminho temporal começa pela **017**, segue pela **022** e libera **020, 023, 024, 028 e 029**. A 029 precisa também da **016** no módulo `brasil4j-exemplos`. O núcleo de passaporte depende apenas do contrato temporal compartilhado. A 018 já está validada localmente e pode seguir para revisão do diff quando a fase documental for concluída.
- A 021 e a 026 usam o CNPJ já publicado. Compartilhar a área de CNPJ com a 018 pede conferência de diffs e da base, sem uma dependência nova entre as três specs. A decisão de arquitetura da 021 consta na [arquitetura transversal](arquitetura.md).
- Integrar uma spec por vez pelo Gitflow. Antes de cada PR, conferir o estado de `develop`, o catálogo de fontes e os checks da revisão candidata. Atribuir novos IDs de fontes na integração de cada incremento.

## Dependências dos fluxos de aceitação

| Fluxo | Incrementos que fornecem os dados |
|---|---|
| Trabalhista (R1) | 017, 022, 023 e 027, com CTPS histórica já publicada |
| Institucional (R2) | 016, 017, 029 e 030 |
| Fiscal (R3) | 017, 018, 019 e 021 |

Os fluxos integrados complementam o aceite individual das 15 specs. A 020 comprova o ajuste de datas por perfil e cobertura, a 024 preserva a validade declarada da CNH, a 025 confere a inscrição eleitoral, a 026 preserva a origem na conversão do CGC e a 028 demonstra RNM/CRNM com RNE de origem. Cada uma comprova seus requisitos em suíte própria, exemplos Java/Kotlin e JarITs do resultado R4. As dependências entre os incrementos estão na tabela e no diagrama acima.

## Aceite e corte da release

A release reúne as 15 entregas do [PRD](prd.md). Os três cenários de consumo, os gates da arquitetura e os PRs integrados são a evidência do corte. Uma spec bloqueada mantém o corte pendente. Qualquer redução de escopo exige decisão explícita no planejamento da release e ajuste das specs afetadas.
