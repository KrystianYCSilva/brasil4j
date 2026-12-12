---
title: "Arquitetura transversal da v0.2.0"
template: arch-spine
status: final
updated: 2026-12-12
---

# Arquitetura transversal da v0.2.0

> Reconstrução retrospectiva do desenho em vigor na tag `v0.2.0` (`8e94704`), sob a constituição 0.4.0 da época. A [arquitetura vigente](../../arquitetura.md) e a [constituição atual](../../../.specify/memory/constitution.md) prevalecem para trabalho novo.

## Contexto e invariantes

A evolução é aditiva sobre a [v0.1.0](../v0.1.0/arquitetura.md). O núcleo continua só com o JDK em runtime e bytecode 52. Geografia entra como segundo contexto de domínio, ao lado de Identidade. Cadastro e vigência municipal pertencem ao consumidor.

## Acoplamentos e fronteiras

| Decisão | Alcance | Risco coberto e critério |
|---|---|---|
| AD-1 · Contexto Geografia | Novo pacote `geografia` no núcleo e `kotlin.geografia` no adaptador, sem dependência com `identidade`. | Justificado por dois consumidores com a mesma decomposição ([retomada](descoberta/c1/retomada.md)). Um contexto novo exige demanda identificada, como pede o princípio II. |
| AD-2 · Valor estrutural, não catálogo | O código municipal confere sete dígitos ASCII e resolve a UF pelo prefixo, sem DV nem consulta. O vetor sintético `3599999` mostra a resolução sem existência. | Separa forma, existência em edição e regra cadastral. A comparação com UF nula é falsa nos dois módulos. |
| AD-3 · UFs como referência embarcada | Enum com as 27 UFs: sigla, nome, código, capital e DDDs imutáveis. | Dados conferidos com IBGE e Anatel/MCom no [snapshot](../../../specs/005-municipio-ibge-uf/research.md#snapshot-uf). A edição e a origem ficam em [fontes](../../fontes.md). |
| AD-4 · Adaptação a `Long` limitada | A conversão numérica atende a borda do Censo sem trocar o texto canônico. | Sinal, zero acrescentado e dígitos Unicode, aceitos pela conversão `Long` do Java, são rejeitados pela gramática ASCII. |
| AD-5 · Compatibilidade de API | Na entrega, japicmp local contra os JARs da v0.1.0 do bundle da 004, conferidos por SHA-256, nos dois JDKs. A T010 levou a comparação ao job JDK 21 do CI, com a referência reconstruída do commit `8a6780d` da tag v0.1.0. | Passa a ser gate por release: binário e fonte, por módulo. O ensaio rejeitou uma remoção pública. |
| AD-6 · Publicação fora do build regular | Perfil do Central só em JDK 21, com assinatura GPG por chave em variável de ambiente e envio desabilitado. | O build regular em JDK 8 não muda. A tag `v0.1.0` conserva o commit. |

## Contratos, stack e operações

Mantêm-se Maven Wrapper, Java 8, JDK 8 e 21, JaCoCo, DocLint e os testes pelos JARs da v0.1.0. Entram o japicmp no CI e o perfil de publicação. Na entrega da 005 (T006 e T007), cada JDK passou 343 testes sem falhas nem skips; depois da T010 e da T011, 345. Os contratos detalhados estão nas [Specs 004](../../../specs/004-publicacao-central/spec.md) e [005](../../../specs/005-municipio-ibge-uf/spec.md).

## Decisões em aberto na época

- Prova do namespace `io.github.brasil4j` no Portal: depende da modalidade oferecida pelo Central e foi documentada, não executada.
- DV do código municipal e catálogo por edição: fora do aceite da API estrutural.

Os desdobramentos por incremento seguem no [PRD](prd.md) e no [mapa](mapa-integracao.md).
