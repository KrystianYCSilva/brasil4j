# Data Model · Spec 013 — Juros, equivalência de taxas e amortização (Price e SAC)

## 1. `Prazo` (valor imutável, `final`, `Comparable<Prazo>`)

- `numerador`: `long` em `0..100000`; `denominador`: `long` em `1..100000`; ambos na forma reduzida por MDC (`0/d` → `0/1`).
- Igualdade e `hashCode` pela forma reduzida (`45/30 == 3/2`); `toString` `"3/2"` ou `"12"` quando inteiro.
- `emPeriodos(MathContext)`: `numerador / denominador` no contexto.

## 2. `ConvencaoDias` (`enum`)

- `MES_COMERCIAL_30` (`30`), `ANO_COMERCIAL_360` (`360`), `ANO_CIVIL_365` (`365`), `ANO_DIAS_UTEIS_252` (`252`); `diasPorPeriodo` positivo.
- `emDias(dias)` → `Prazo.fracao(dias, diasPorPeriodo)`.

## 3. `Juros` (valor imutável, `final`)

- `precisaoIntermediaria`: `MathContext` com `precision` em `1..90` e `roundingMode != UNNECESSARY` (padrão `DECIMAL128`).
- `contextoTrabalho` (derivado, não exposto): `precision + 10`, mesmo modo.
- Igualdade pelo `MathContext`.

## 4. `ParcelaAmortizacao<T extends Dinheiro>` (valor imutável, `final`)

- `numero`: `int >= 1`; `saldoInicial`, `juros`, `amortizacao`: `T` da mesma moeda; derivados `prestacao = juros + amortizacao` e `saldoFinal = saldoInicial - amortizacao`.
- Invariantes: `saldoInicial >= 0`, `juros >= 0`, `0 <= amortizacao <= saldoInicial` (portanto `saldoFinal >= 0`).

## 5. `CronogramaAmortizacao<T extends Dinheiro>` (valor imutável, `final`)

- `principal`: `T > 0`; `taxaPorPeriodo`: `Percentual >= 0%`; `parcelas`: lista imutável de `1..1200` `ParcelaAmortizacao<T>` numeradas `1..n`.
- Invariantes encadeadas: `parcela_1.saldoInicial == principal`; `parcela_k.saldoInicial == parcela_{k-1}.saldoFinal`; `parcela_n.saldoFinal == 0`.
- Derivados (sempre calculados dos itens): `totalJuros = Σ juros`; `totalAmortizado = Σ amortizacao == principal`; `totalPago = Σ prestacao == principal + totalJuros`.

## 6. Tipos internos (pacote-privados em `financas`)

- `PotenciaFracionaria`: `potencia(BigDecimal base, long expoente, MathContext)`, `raizInteira(BigDecimal valor, long indice, MathContext)` (Newton-Raphson, `6` iterações fixas, estimativa `StrictMath`) e a guarda de magnitude `±180`.
- `MotorPrice`, `MotorSac`: implementações de `MotorAmortizacao` usadas por `SistemaAmortizacao`.
- `ConstrutorCronograma`: esqueleto compartilhado (laço de parcelas, juros `round(saldo·i)`, saldo encadeado) parametrizado por uma regra de amortização por parcela (função `(numero, saldoInicial, juros) → amortização`).
- `OperacoesTipadas`: soma e subtração de `T` sobre `somarMesmaMoeda`/`subtrairMesmaMoeda` com cast `unchecked` isolado.

## 7. Fluxo de cálculo

```text
Percentual i, Prazo a/b ──► PotenciaFracionaria (ctxTrabalho) ──► ef = round_ctx(fatorTrabalho - 1)
                                                                      │
Dinheiro capital ──► AritmeticaMonetaria.multiplicar(capital, ef) ──► juros = round_monetário
                                                                      └──► montante = capital + juros (exato)
```
