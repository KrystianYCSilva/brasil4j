---
title: "Validação do planejamento da v0.3.0"
template: revisao
status: final
updated: 2026-12-12
---

# Validação do planejamento da v0.3.0

## Execução em 2026-12-12

- **Método.** Planejamento retrospectivo: as peças reconstroem o que as tags, as specs, as descobertas e o CHANGELOG registram, sem decisão nova. O [PRD](prd.md) usa o template `prd` e a [arquitetura](arquitetura.md) o `arch-spine` do BMAD Method 7.1.0. O [mapa](mapa-integracao.md) segue o formato da v0.4.0, com tabela e diagrama derivados das dependências declaradas nas specs.
- **Instalação.** Os módulos `core-tools` e `method` estão fixados em 7.1.0. A verificação de instalação retornou `problems: []`. Nenhum workflow de implementação do BMAD foi usado.
- **Rubricas.** As rubricas de planejamento e de arquitetura do BMAD orientaram a autoavaliação. Como na v0.4.0, as peças não têm bandas Passable/Good/Excellent nem Binds/Prevents/Rule por AD.
- **Reorganização.** As descobertas saíram de `docs/descoberta/` para `descoberta/` da versão que alimentaram, com `git mv`. Os links em specs, docs, README e dois comentários Java foram reescritos. A verificação local não encontrou link relativo quebrado. Caminhos citados como registro histórico, como a convenção `docs/descoberta/NNN-*` e a instrução de sincronização da trilha financeira, ficaram como estavam.

## Revisão independente

Uma só rodada cobriu as três versões, sobre o diff `origin/develop..d16e143`. Cada achado foi conferido na fonte antes de ser aceito.

| Revisor | Resultado | Encaminhamento |
|---|---|---|
| Codex · TL | Aprovar com ajustes | O mapa separa dependência técnica de referência de desenho: a 010 é referência para a 013, e a aresta 008 → 013 entrou no diagrama. A 012 descreve o campo posicional genérico, com o CNAB 240 como exemplo. Os presets do NIS distinguem a fórmula da Caixa da convenção dos legados. As ondas do roteiro mantêm seus horizontes. A instrução de sincronização da trilha financeira voltou ao caminho da época. Dois achados foram só registrados, sem editar documentos históricos: o rótulo `v0.2.0` dado a `5fd9dae` no recorte financeiro, que é a base de trabalho com a 006 integrada (a tag é `8e94704`), e a tabela de SHA-256 da revisão do NIS, que identifica o pacote enviado aos revisores e não os bytes atuais do recorte, alterados pela reescrita de links. |
| Antigravity · QA | Aprovar com ajustes | A 012 deixa de depender da 011; a ordem de integração fica na sequência. A 015 passa a depender também da 005 (`Uf.fromSigla`) e da 009 (migração dos exemplos). A nota do diagrama registra que a 009 recebeu exemplos das specs 010 a 014. A arquitetura registra a exceção da 013, cuja revisão de código foi feita por dois modelos Claude. Os números dos gates em `55f1bd7` vêm da análise da 013, que o revisor recebeu truncada. |

A rodada de confirmação do Codex (TL) sobre as correções, diff `d16e143..9fc494e`, aprovou com dois ajustes, também conferidos e aplicados. A 013 deixou de depender da 012, porque o FR-010 dela exclui tipos da 012. Os DVs do NIS passaram a ser descritos como "sem fonte normativa confirmada".

Pareceres integrais e logs da revisão permanecem locais, fora do controle de versão.
