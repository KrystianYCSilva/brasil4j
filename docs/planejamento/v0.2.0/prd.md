---
title: "PRD da brasil4j v0.2.0"
template: prd
status: final
updated: 2026-12-12
---

# PRD da brasil4j v0.2.0

> Planejamento retrospectivo. A v0.2.0 foi publicada em 2026-11-26 na tag `v0.2.0` (`8e94704`). Este PRD reconstrói, com o template `prd` do BMAD Method 7.1.0, o que a retomada da C1 e as Specs 004–005 decidiram. Não acrescenta decisão nova. A [descoberta](descoberta/c1/retomada.md) e as specs prevalecem.

## Problema e usuários

Depois de CPF e CNPJ, a [retomada da C1](descoberta/c1/retomada.md) comparou os candidatos seguintes por evidência de uso: código de município do IBGE e UF, calendário e dias úteis, NIS/PIS/Pasep e complementos de identidade. O código municipal teve dois pontos de uso reais, no Obrigações Core e no Censo Superior/UEM, com representações diferentes na borda e a mesma definição do IBGE. Ao mesmo tempo, a v0.1.0 precisava de um caminho verificável para o Maven Central sob `io.github.brasil4j`.

## Resultados e medidas

| Resultado | Aceite verificável | Evidência |
|---|---|---|
| R1 · Bundle do Central | JDK 21 produz exatamente os nove arquivos Maven esperados, todos com assinatura e checksum válidos. O build em JDK 8 passa e a tag `v0.1.0` conserva o mesmo commit. O guia identifica a prova de namespace e a condição `Verified`. | [Spec 004](../../../specs/004-publicacao-central/spec.md), SC-001 a SC-003 |
| R2 · Município e UF | Os quatro vetores dos consumidores, conferidos na tabela oficial, preservam o texto e produzem a UF esperada. Código e prefixo das 27 UFs conferem com o snapshot, e os dados conferem com IBGE e Anatel/MCom. | [Spec 005](../../../specs/005-municipio-ibge-uf/spec.md), SC-001 a SC-004 |
| R3 · Compatibilidade | Os JARs da v0.2.0 não quebram os contratos da v0.1.0. | japicmp contra os JARs da v0.1.0, só adições ([análise da 005](../../../specs/005-municipio-ibge-uf/analysis.md#verificação-da-entrega--2026-11-26)) |

## Escopo e limites

A release entrega o código estrutural de município com preservação do texto, resolução de UF por prefixo e comparação explícita; as 27 UFs com nome, sigla, código IBGE, capital, DDDs imutáveis e busca por nome; e o bundle local do Central, com envio desabilitado e assinatura por chave em variável de ambiente.

Ficam fora: DV do código municipal, existência do município numa edição do catálogo, vigência municipal e consulta remota; a configuração HTTP de cada consumidor; e o envio ao Central, que continua manual. Calendário, NIS e complementos de identidade seguem como candidatos ([roteiro de expansão](descoberta/c1/roteiro-expansao.md)).

## Invariantes e conceitos compartilhados

- Mantêm-se os invariantes da [v0.1.0](../v0.1.0/prd.md): valores imutáveis, apresentação validada antes do canônico, Kotlin delegado ao núcleo.
- Valor estrutural, existência em edição do catálogo e regra cadastral são decisões distintas. A biblioteca entrega só a primeira.
- Entradas inválidas são rejeitadas sem vazar o texto na mensagem.
- Segredos de assinatura só em variáveis de ambiente. A tag publicada não é reescrita.

## Mapa de épicos

| Incremento | Resultado |
|---|---|
| 004 · Bundle para Maven Central | ZIP local com POM pai e módulos, `sources` e `javadoc` reais, assinaturas e checksums, e guia de namespace. |
| 005 · Código IBGE de município e UF | Pacote `geografia` no núcleo e no adaptador Kotlin, com as 27 UFs como dados de referência. |

A ordem e as dependências estão no [mapa de integração](mapa-integracao.md). As fronteiras técnicas estão na [arquitetura](arquitetura.md).

## Decisões adiadas e riscos

| Questão | Destino |
|---|---|
| Adoção do código municipal pelos consumidores | Decisão de cada mantenedor ([fechamento da C1](descoberta/c1/fechamento-expansao.md)). |
| NIS/PIS/Pasep | A [matriz NIS](descoberta/c1/nis-matriz.md) caracterizou os dois legados; a Spec 006 entra na [v0.3.0](../v0.3.0/prd.md). |
| Calendário e dias úteis | Exige um vencimento real nomeado, com jurisdição e fonte. Segue candidato. |
| Ondas de expansão de identidade e referências | [Roteiro de expansão](descoberta/c1/roteiro-expansao.md) e seu [inventário](descoberta/c1/inventario-expansao.csv), revisados depois em [roteiro revisado](../v0.3.0/descoberta/roteiro-expansao-revisao.md). |

## Descobertas da release

- [Retomada da C1](descoberta/c1/retomada.md) e [fechamento da expansão](descoberta/c1/fechamento-expansao.md)
- [Roteiro de expansão](descoberta/c1/roteiro-expansao.md) e [inventário da expansão (CSV)](descoberta/c1/inventario-expansao.csv)
- [Matriz NIS](descoberta/c1/nis-matriz.md), insumo da Spec 006 na [v0.3.0](../v0.3.0/prd.md)
