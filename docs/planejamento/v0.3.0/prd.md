---
title: "PRD da brasil4j v0.3.0"
template: prd
status: final
updated: 2026-12-12
---

# PRD da brasil4j v0.3.0

> Planejamento retrospectivo. A v0.3.0 foi publicada em 2026-11-30 na tag `v0.3.0` (`ce84367`). Este PRD reconstrói, com o template `prd` do BMAD Method 7.1.0, o que as descobertas e as Specs 006–015 decidiram. Não acrescenta decisão nova. As [descobertas](#descobertas-da-release) e as specs prevalecem.

## Problema e usuários

Os mesmos consumidores Java e Kotlin passaram a precisar de três frentes além de CPF, CNPJ e município: o NIS de sistemas de pessoal e da UEM, com legados que divergem no DV; um tipo monetário comum, porque os serviços repetiam `setScale` com modos diferentes, passavam valores por `double` e mantinham cerca de 25 cópias divergentes de valor por extenso ([trilha financeira](descoberta/financeiro/recorte.md)); e a conferência de CTPS em registros históricos do eSocial. A cada documento novo, repetir parser, máscara e DV tornava a biblioteca difícil de estender pelo próprio consumidor.

## Resultados e medidas

| Resultado | Aceite verificável | Evidência |
|---|---|---|
| R1 · Identidade extensível | NIS estrutural classifica os 22 vetores da [matriz do C1](../v0.2.0/descoberta/c1/nis-matriz.md). CPF, CNPJ, NIS e um documento sintético do consumidor passam pela mesma suíte de contrato, sem exceção para entrada inválida nem eco da entrada em diagnósticos. | [Spec 006](../../../specs/006-nis-estrutural/spec.md); [Spec 010](../../../specs/010-contratos-documentos/spec.md), SC-001 a SC-005 |
| R2 · Finanças exatas | Rateio e alocação somam exatamente o total. Os arredondamentos de borda dão o resultado esperado nos seis métodos. Formatação idêntica byte a byte em JDK 8 e 21. Cronogramas Price e SAC satisfazem suas invariantes. | [Specs 008](../../../specs/008-nucleo-monetario/spec.md), [011](../../../specs/011-calculadora-percentual-faixas/spec.md), [012](../../../specs/012-formatacao-extenso-monetario/spec.md) e [013](../../../specs/013-juros-amortizacao/spec.md) |
| R3 · CTPS histórica | Os 11 fragmentos sintéticos são classificados nos grupos previstos, com número, série e origem preservados e sem exposição de identificadores. | [Spec 014](../../../specs/014-ctps-historica/spec.md), SC-001 a SC-004 |
| R4 · Consumo demonstrado | Toda família pública tem exemplo executável em Java e Kotlin no `clean verify`, sem entrar na publicação. | [Spec 009](../../../specs/009-exemplos-utilizacao/spec.md), SC-001 a SC-003 |
| R5 · Base estável | japicmp contra a v0.2.0 sem incompatibilidade, `clean verify` igual em JDK 8 e 21, bytecode 52, JaCoCo ≥90% linhas e ≥85% ramos por módulo, PIT ≥90%, e nenhum "oficial" sem fonte confirmada. | [Spec 015](../../../specs/015-conformidade-pre-release/spec.md); gates da [013](../../../specs/013-juros-amortizacao/analysis.md) |

## Escopo e limites

A release agrega os contratos de documento (`Document`, `DocumentParser`, `ValidationResult`, `ValidationRule`, `DocumentFormatter`), o NIS estrutural com validadores de DV opcionais nomeados pela fonte, o núcleo monetário completo (moedas, `Dinheiro` selado, arredondamento explícito, rateio, câmbio, calculadora, percentuais, tabela progressiva, formatação, extenso, juros e amortização), a CTPS histórica e o módulo de exemplos. O detalhe está no [CHANGELOG](../../../CHANGELOG.md).

Ficam com o consumidor: a política de negócio sobre o documento (entra por `withPolicy` e `withRule`), a decisão sobre DV do NIS quando a fonte não é normativa, a aceitação legal de uma carteira e a escolha de arredondamento. A composição `DocumentCheck` da Spec 007 foi substituída pelos contratos da 010 antes do lançamento e não consta da release.

## Invariantes e conceitos compartilhados

- Valores são imutáveis. Nenhum arredondamento é implícito: o método é sempre um parâmetro.
- Diagnósticos não ecoam a entrada. O texto padrão de documentos pessoais é mascarado.
- Formato, DV, política do consumidor e apresentação são etapas distintas e componíveis.
- Uma regra só é chamada de oficial com fonte normativa confirmada em [fontes](../../fontes.md) (V.5). DVs opcionais sem fonte normativa confirmada são nomeados pela fonte: `CAIXA_FGTS_V016` (fórmula da Caixa para o PIS/Pasep no FGTS) e `LEGACY_MOD11` (convenção dos legados).
- A API Java fornece o comportamento. Kotlin delega ao mesmo núcleo.

## Mapa de épicos

| Incremento | Resultado |
|---|---|
| 006 · NIS estrutural | Inscrição de NIS, PIS, Pasep e NIT com 11 dígitos ASCII, zeros preservados e valor oculto. |
| 007 · Composição de identidade | Validação e formatação compostas para CPF, CNPJ e NIS. Substituída pela 010 antes do lançamento. |
| 008 · Núcleo monetário | Moedas, `Dinheiro`, arredondamento explícito, rateio, alocação e câmbio. |
| 009 · Exemplos de utilização | Módulo `brasil4j-exemplos`, só testes, fora da publicação. |
| 010 · Contratos de documento | Contratos polimórficos, regras componíveis, `Modulus11` e `DocumentMask` reutilizáveis. |
| 011 · Calculadora, percentuais e faixas | Expressões em `DECIMAL128`, `Percentual` com cálculo por dentro e `TabelaProgressiva`. |
| 012 · Formatação e extenso | Formatação determinística (pt-BR, contábil, SPED e campo posicional genérico em unidades mínimas, com o CNAB 240 como exemplo de largura) e valor por extenso. |
| 013 · Juros e amortização | Equivalência de taxas, Price e SAC com pontos de extensão. |
| 014 · CTPS histórica | Conferência estrutural de número, série e UF com proveniência. |
| 015 · Conformidade pré-release | Determinismo entre JDKs, diagnósticos sem eco, nulos, extensões e governança de fontes. |

A ordem e as dependências estão no [mapa de integração](mapa-integracao.md). As fronteiras técnicas estão na [arquitetura](arquitetura.md).

## Decisões adiadas e riscos

| Questão | Destino |
|---|---|
| Bundle do Central para as versões publicadas | `scripts/central-bundle.py`, depois da release, com envio manual. |
| Novos documentos, referências e tempo | Ondas do [roteiro revisado](descoberta/roteiro-expansao-revisao.md), com horizontes próprios (referências em 0.5.x; saúde, trânsito e registros em 0.6+). O recorte planejado em seguida está na [v0.4.0](../v0.4.0/prd.md). |

## Descobertas da release

- [NIS: recorte](descoberta/006-nis/recorte.md), [leiautes oficiais](descoberta/006-nis/leiautes-oficiais.md) e [revisão](descoberta/006-nis/revisao.md)
- [Composição de identidade: recorte](descoberta/007-composicao-identidade/recorte.md) e [revisão](descoberta/007-composicao-identidade/revisao.md)
- [Contratos de documento: recorte](descoberta/010-contratos-documentos/recorte.md), [revisão](descoberta/010-contratos-documentos/revisao.md) e [plano de governança e qualidade](descoberta/010-contratos-documentos/plano-governanca-qualidade.md)
- [Trilha financeira](descoberta/financeiro/recorte.md) e [auditoria do núcleo monetário](descoberta/auditoria-008-nucleo-monetario.md)
- [CTPS: recorte](descoberta/ctps/recorte.md) e [revisão](descoberta/ctps/revisao.md)
- [Revisão do roteiro de expansão](descoberta/roteiro-expansao-revisao.md)
