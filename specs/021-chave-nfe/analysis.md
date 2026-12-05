# Análise — Chave de NF-e e NFC-e

**2026-12-04 · Candidato documental para revisão de design.**

A branch foi atualizada para `da92fb2` de `develop`. Os três protótipos locais em `fiscal/nfe` foram preservados no checkout e mantidos fora do escopo documental. O plano atende ao recorte R3 do [planejamento da release](../../docs/planejamento/v0.4.0/prd.md).

A proposta resolve a decisão **021 → CNPJ** por composição dentro de Identidade. `ChaveNfe` usa o parser estrito publicado para o emitente e confere o DV global em etapa própria. A allowlist de dependências e o teste da direção inversa estão no [plano](plan.md). A [pesquisa](research.md) registra MOC 7.0, NT 2026.004 v1.01, NT Conjunta 2025.001 v1.00 e o uso localizado do C100 no guia EFD 3.2.2.

O parecer independente do Claude e a análise final do conjunto continuam pendentes. Os testes, as verificações em JDK 8/21 e a compatibilidade da implementação estão planejados para a etapa de código.
