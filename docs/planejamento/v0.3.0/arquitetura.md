---
title: "Arquitetura transversal da v0.3.0"
template: arch-spine
status: final
updated: 2026-12-12
---

# Arquitetura transversal da v0.3.0

> Reconstrução retrospectiva do desenho em vigor na tag `v0.3.0` (`ce84367`). A constituição passou de 0.4.0 a 0.6.0 durante a release. A [arquitetura vigente](../../arquitetura.md) e a [constituição atual](../../../.specify/memory/constitution.md) prevalecem para trabalho novo.

## Contexto e invariantes

A evolução é aditiva sobre a [v0.2.0](../v0.2.0/arquitetura.md): o núcleo continua só com o JDK em runtime e bytecode 52, e o japicmp contra a v0.2.0 não pode acusar quebra. A emenda 0.5.0 acompanhou a descoberta da Spec 010. A 0.6.0, em inglês, acrescentou os princípios VI (qualidade de desenho e de teste) e VII (entrega), o Design Quality Gate dos planos (I.3) e o Gitflow com PRs e checks obrigatórios (VII.1) ([plano de governança](descoberta/010-contratos-documentos/plano-governanca-qualidade.md)).

## Acoplamentos e fronteiras

| Decisão | Alcance | Risco coberto e critério |
|---|---|---|
| AD-1 · Contratos de documento | `identidade` ganha `Document`, `DocumentParser`, `ValidationResult`, `ValidationRule` e `DocumentFormatter`, adotados por CPF, CNPJ e NIS. Substituem a composição `DocumentCheck` da 007 antes do lançamento. | O consumidor cria documentos no mesmo padrão sem alterar a biblioteca. As suítes antigas ficam verdes sem mudar asserções e o japicmp não acusa quebra (Spec 010, SC-001 e SC-005). |
| AD-2 · Blocos sem contexto | `verificacao` (`Modulus11`, presets com fonte) e `mascara` (`DocumentMask`) não dependem de nenhum contexto (AR-4). | O DV de CPF e CNPJ coincide com o cálculo anterior em 10 000 bases por documento. |
| AD-3 · Isolamento entre documentos e contextos | `identidade.cpf`, `.cnpj` e `.nis` não dependem entre si (AR-6). `identidade`, `geografia` e `financas` também não (AR-5). | `ArchitectureTest` (ArchUnit) verifica AR-4 a AR-9 no bytecode de produção. |
| AD-4 · Finanças exatas | Pacote `financas`: `Dinheiro` selado (`Real`, `Dolar`, `Euro`, `QuantiaMonetaria`), método de arredondamento sempre explícito, `MathContext.DECIMAL128` nas expressões compostas, limites como `RegraDominio` substituíveis. | Determinismo entre JDK 8 e 21 provado por vetores (Spec 015, `MoedaDeterminismoTest`). Soma das partes igual ao total no rateio, na alocação e nas faixas. |
| AD-5 · Trabalhista isolado | `trabalhista.ctps` usa só o JDK, os próprios tipos e `geografia.Uf`. Nenhum outro pacote depende dele (AR-9). | Mantém o perfil histórico fora de `identidade`. A origem do registro é preservada, sem inferência. |
| AD-6 · Privacidade e diagnósticos | Diagnósticos não ecoam a entrada. Máscara de segurança configurável em CPF, CNPJ e NIS, sem mudar o texto padrão. | `EcoDiagnosticoTest` cobre todos os pontos com uma sentinela (Spec 015, SC-002). |
| AD-7 · Exemplos fora da publicação | `brasil4j-exemplos` contém só testes e é excluído do perfil `central` (AR-3). | O contrato de publicação da Spec 004 (3 POMs e 6 JARs) permanece intacto. |
| AD-8 · Proveniência | "Oficial" só com fonte normativa confirmada (V.5). DVs opcionais sem fonte normativa confirmada recebem o nome da fonte: `CAIXA_FGTS_V016`, a fórmula publicada pela Caixa para o PIS/Pasep no FGTS, e `LEGACY_MOD11`, a convenção observada nos legados de Declarações e UEM. | Busca textual de governança na Spec 015 (SC-006). |

## Contratos, stack e operações

As Specs 006 a 009 foram integradas antes do Gitflow, com TDD; as revisões estão registradas nas descobertas e nos artefatos de cada spec. Da constituição 0.6.0 em diante, cada PR passou por TDD com RED registrado, JarITs, `clean verify` em JDK 8 e 21, bytecode 52, JaCoCo ≥90% linhas e ≥85% ramos por módulo, DocLint, Dokka no JDK 21, PIT (limiar elevado de 89 para 90 pela Spec 015), japicmp contra a v0.2.0 e revisão independente por outro modelo. A exceção foi a revisão de código da 013 (T059): sem Codex nem Antigravity disponíveis, as duas revisões foram feitas por modelos Claude, com independência menor, como registra a [análise da 013](../../../specs/013-juros-amortizacao/analysis.md). Nos gates da última integração antes da release (Spec 013, `55f1bd7`), o `clean verify` deu os mesmos números nos dois JDKs: core 22.167 testes e 105 ITs, Kotlin 83 testes e 101 ITs, exemplos 73. Os contratos detalhados estão nas specs de cada incremento e o resumo, no [CHANGELOG](../../../CHANGELOG.md).

## Decisões em aberto na época

- Validação de DV do NIS fora de fonte normativa: fica opcional e nomeada pela fonte, com o padrão estrutural.
- Tempo, calendário e documentos com vigência: candidatos do [roteiro revisado](descoberta/roteiro-expansao-revisao.md), planejados na [v0.4.0](../v0.4.0/arquitetura.md).

Os desdobramentos por incremento seguem no [PRD](prd.md) e no [mapa](mapa-integracao.md).
