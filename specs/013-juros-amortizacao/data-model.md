# Data Model · Spec 013 — Juros, equivalência de taxas e amortização (Price e SAC)

## 1. `RegraDominio<T>` (interface funcional pública existente, Spec 015; reusada)

- `verificar(T)` devolve `Optional<String>`: vazio quando a regra aceita; quando rejeita, a mensagem estática de rejeição.
- Fábricas `de(Predicate, mensagem)` e `aceitarTudo()`; composição `e(...)`, em que a primeira rejeição vence.
- Usada por todos os limites e rejeições configuráveis (`research.md` D17). Sem estado.

## 2. `Prazo` (valor imutável, `final`, `Comparable<Prazo>`)

- **Teto estrutural**: argumentos `numerador` em `0..1000000` e `denominador` em `1..100000`, guardados na forma reduzida por MDC (`0/d` → `0/1`).
- **Limite de cálculo**: o padrão (`36600/1000`, forma reduzida) não pertence a `Prazo`; pertence à regra de prazo de `Juros`.
- **Igualdade e texto**: igualdade e `hashCode` pela forma reduzida (`45/30 == 3/2`); `toString` dá `"3/2"`, ou `"12"` quando inteiro. Não há `emPeriodos`.

## 3. `ConvencaoDias` (`enum`)

- Constantes e dias por período: `MES_COMERCIAL_30` (`30`), `ANO_COMERCIAL_360` (`360`), `ANO_CIVIL_365` (`365`, fixo inclusive em ano bissexto) e `ANO_DIAS_UTEIS_252` (`252`, dias úteis já contados).
- `emDias(dias)`, com `dias` em `0..1000000`, devolve `Prazo.fracao(dias, diasPorPeriodo)`.

## 4. `Juros` (valor imutável, `final`)

- `precisaoIntermediaria`: `MathContext` com precisão `1..90` e modo diferente de `UNNECESSARY` (padrão `DECIMAL128`). É validado por `ValidacaoContexto`, compartilhado com `CalculadoraFinanceira`.
- `regraPrazo`: `RegraDominio<? super Prazo>` (padrão `REGRA_PRAZO_PADRAO`).
- `regraFatorSimples`: `RegraDominio<? super BigDecimal>` (padrão `REGRA_FATOR_SIMPLES_PADRAO`).
- Configuração por *withers* imutáveis (`comPrecisaoIntermediaria`, `comRegraPrazo`, `comRegraFatorSimples`); `com(MathContext)` é um atalho sobre `PADRAO`.
- Igualdade pelo `MathContext` e pelas regras.

## 5. `ParcelaAmortizacao<T extends Dinheiro>` (valor imutável, `final`)

- `numero`: `int >= 1`.
- `saldoInicial`, `juros` e `amortizacao`: `T`, todos da mesma moeda (mensagem estática, validada antes de somar).
- Derivados calculados na fábrica, com até `38` dígitos e retendo a política de `saldoInicial`: `prestacao = juros + amortizacao` e `saldoFinal = saldoInicial - amortizacao`.
- Invariantes universais: `saldoInicial >= 0`, `juros >= 0`, `0 <= amortizacao <= saldoInicial`.

## 6. `CronogramaAmortizacao<T extends Dinheiro>` (valor imutável, `final`)

- `principal`: `T > 0`.
- `taxaPorPeriodo`: `Percentual >= 0%`.
- `parcelas`: lista imutável de `1..1200` itens `ParcelaAmortizacao<T>`, numerados `1..n`.
- Encadeamento: `parcela_1.saldoInicial == principal`, `parcela_k.saldoInicial == parcela_{k-1}.saldoFinal` e `parcela_n.saldoFinal == 0`.
- Totais calculados e validados na fábrica (`38` dígitos), retendo a política do principal:
  - `totalJuros = Σ juros`;
  - `totalAmortizado = Σ amortizacao == principal`;
  - `totalPago = Σ prestacao == principal + totalJuros`.

## 7. `SistemaAmortizacao` (`enum` + fábrica)

- `PRICE` e `SAC` delegam aos motores nativos. `PRICE` equivale a `price(PRIMEIRA_PARCELA_AMORTIZA)`.
- `price(regra)` cria um motor Price cuja primeira parcela (com `i > 0` e `n > 1`) é submetida à regra antes da geração das demais.

## 8. Tipos internos (pacote-privados em `financas`)

- `PotenciaFracionaria`: arredondamento correto de `y^(a/b)` e `y^(a/b) - 1` para uma grade (contexto ou formato `Percentual`). Inclui a envoltória com potências `FLOOR`/`CEILING`, o candidato de Newton com semente `strictfp`/`StrictMath`, a verificação da envoltória, a decisão por monotonicidade, a comparação exata com `w` dobrando e a guarda de magnitude `10^±180` (`research.md` D3).
- `ValidacaoContexto`: a validação de `MathContext` extraída de `CalculadoraFinanceira`, com as mesmas mensagens.
- `MotorPrice` (configurado com a regra da primeira parcela) e `MotorSac`: implementações de `MotorAmortizacao`.
- `ConstrutorCronograma`: laço compartilhado (juros `taxa.aplicarSobre(saldo)`, saldo encadeado), parametrizado por uma regra de amortização por parcela, `(numero, saldoInicial, juros) → amortização`. É detalhe de pacote, sem classe-base pública.
- `OperacoesTipadas`: soma e subtração de `T`, com moeda validada por mensagem estática e recriação pelo receptor (`criarMesmoSubtipo`). O cast `unchecked` fica isolado aqui.

## 9. Fluxo de cálculo

```text
Percentual i, Prazo a/b ──► regraPrazo ──► PotenciaFracionaria (arredondamento correto)
                                              ├──► fatorComposto = arred_ctx((1+i)^(a/b))
                                              └──► taxaEquivalente = Percentual(arred_pct((1+i)^(a/b) - 1))
Dinheiro capital ──► taxaEquivalente.aplicarSobre(capital, pol) ──► juros (um arredondamento monetário)
                 └─► taxaEquivalente.acrescentarEm(capital, pol) ──► montante = capital + juros (exato)

Price: Y = (1+i)^n exato ──► PMT = dividirExato(P·i·Y, Y-1) ──► parcela 1 ──► regra da 1ª parcela ──► demais parcelas ──► CronogramaAmortizacao.de
```
