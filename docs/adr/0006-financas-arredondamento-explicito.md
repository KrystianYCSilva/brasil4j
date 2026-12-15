# ADR-0006 · Finanças exatas com arredondamento explícito

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.3.0 (2026-11-30)

## Contexto

Cálculos de folha, tributos e contabilidade exigem resultado reprodutível ao centavo. Arredondamento implícito, `double` e diferenças entre JDKs produzem divergências difíceis de auditar.

## Decisão

- `Dinheiro` imutável em hierarquia selada (`Real`, `Dolar`, `Euro`, `QuantiaMonetaria`) sobre `BigDecimal`.
- Método de arredondamento sempre explícito (`MetodoArredondamento`); nenhuma operação arredonda por conta própria.
- Expressões compostas em `MathContext.DECIMAL128` com um único arredondamento monetário final.
- Rateio, alocação e tabela progressiva com soma das partes igual ao total.
- Limites como `RegraDominio` substituíveis pelo consumidor.
- Resultado idêntico em JDK 8 e 21.

## Alternativas

- **Arredondamento padrão por moeda.** Rejeitada: esconde a escolha que a regra de negócio precisa declarar.
- **`double` com arredondamento na saída.** Rejeitada: não é exato.

## Consequências

- O consumidor escreve o método de arredondamento em cada operação que o exige.
- O determinismo é provado por vetores nos dois JDKs.
- Tabelas legais e índices não são embarcados; o consumidor os fornece.

## Fontes

- [Arquitetura da v0.3.0](../planejamento/v0.3.0/arquitetura.md), AD-4.
- Specs [008](../../specs/008-nucleo-monetario/spec.md), [011](../../specs/011-calculadora-percentual-faixas/spec.md), [012](../../specs/012-formatacao-extenso-monetario/spec.md), [013](../../specs/013-juros-amortizacao/spec.md) e [015](../../specs/015-conformidade-pre-release/spec.md).
- [Fontes](../fontes.md), F-13, F-14, F-21 a F-26.
