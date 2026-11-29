# Specification Quality Checklist: Conformidade de contratos antes da v0.3.0 (`015-conformidade-pre-release`)

**Purpose**: Validar completude e qualidade da especificação antes da implementação
**Created**: 2026-11-28
**Feature**: [spec.md](../spec.md)

## Content Quality

- [x] Foco em contratos observáveis (mensagens, exceções, assinaturas, determinismo), sem prescrever algoritmo interno além do necessário
- [x] Respeita as decisões vinculantes do mantenedor (escopo, política de nulos, limites substituíveis, determinismo sem perda de personalização)
- [x] Seções obrigatórias completas e fora de escopo (0.4.0) explícito

## Requirement Completeness

- [x] Nenhum marcador `[NEEDS CLARIFICATION]`; Q1–Q4 respondidas pelo mantenedor e registradas em `spec.md` e `plan.md` (Clarifications, 2026-11-29)
- [x] Requisitos testáveis (`FR-001` a `FR-025`) e critérios mensuráveis (`SC-001` a `SC-006`)
- [x] Casos de borda identificados (regra que lança, retorno inválido do consumidor, `unidades == 0`, moeda de consumidor inválida)
- [x] Cada achado da auditoria tem evidência `arquivo:linha` em `research.md`
- [x] Cada limite rígido classificado (INV, DER, POL) com custo
- [x] Papéis extensíveis decididos com justificativa `DP-*` (aceitos e rejeitados)

## Feature Readiness

- [x] Alinhada à Constituição v0.6.0 (`I`–`VII`) e ao Design Quality Gate (`VI`)
- [x] Compatibilidade declarada (`financas` livre, `geografia` aditivo, `japicmp` vs `v0.2.0`)
- [x] Contrato público exato e tabela de renomeações em `contracts/api.md`
- [x] `RegraDominio<T>` definida para reutilização pela Spec 013
- [x] Impacto em testes, exemplos, Kotlin e documentação listado em `tasks.md`
- [x] Confirmação do mantenedor sobre `Dinheiro.equals` por `(código, casas)` (`D-18`), em 2026-11-29
- [x] Revisão independente do plano registrada em `research.md` (Codex, 2026-11-29): pontos aceitos incorporados; só `analysis.md` e a renumeração da Spec 013 ficam fora desta rodada
- [ ] Revisão independente do código por outro modelo registrada (T077)
