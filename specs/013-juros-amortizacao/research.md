# Research · Spec 013 — Juros, equivalência de taxas e amortização (Price e SAC)

Todos os vetores abaixo foram recalculados de forma independente do rascunho Antigravity (`9afeb0a6`). Na revisão de 2026-11-28 (pós-revisão Codex, D16), foram recalculados também por um protótipo descartável. O protótipo implementa o algoritmo de D3 (envoltórias com arredondamento dirigido e decisão exata) e rodou no JDK 21.0.13.1 e no JDK 1.8.0_512, com **saída textual idêntica** nas duas JVMs. Ele não entra no repositório; os vetores congelados entram nos testes (T008).

## D1 · Nenhum `double` no resultado; sem `BigDecimal.sqrt` nem `pow(int, MathContext)`

- **Decision**: Todo fator, taxa e valor monetário é `BigDecimal` ou `Percentual`. `double` aparece apenas na estimativa inicial interna da raiz e no pré-filtro de magnitude (D3), ambos via `StrictMath`, e nunca determina o resultado. Não se usa `BigDecimal.sqrt` (JDK 9+, `JA-7`) nem `BigDecimal.pow(int, MathContext)`, cujo algoritmo X3.274 não garante arredondamento correto. A potência inteira é implementada com arredondamento dirigido explícito (D3).
- **Rationale**: `Math.pow` diverge a partir da 15ª casa. O contrato passa a ser **arredondamento correto** (D3): o resultado vira uma função matemática da entrada e, portanto, é idêntico em qualquer JVM.
- **Alternatives considered**: `Math.pow` e `exp/log` em `double` (inexatos); biblioteca externa de matemática decimal (viola `IV.2`); `BigDecimal.sqrt` (quebra o JDK 8).

## D2 · `Prazo` como fração reduzida (domínio estreitado — decisão de escopo do mantenedor)

- **Decision**: `Prazo` guarda `numerador/denominador` reduzidos por MDC.
  - **Teto estrutural**: os argumentos são validados antes da redução, com `numerador` em `0..1000000` e `denominador` em `1..100000`. `ConvencaoDias.emDias(dias)` aceita `dias` em `0..1000000` e devolve `Prazo.fracao(dias, base)`. `45/30` e `3/2` são iguais.
  - **Limite de cálculo padrão**: na forma reduzida, numerador `<= 36600` e denominador `<= 1000`. Ele fica em `Juros.REGRA_PRAZO_PADRAO` (`RegraDominio<Prazo>`, D17), substituível por `Juros.comRegraPrazo(...)` até o teto estrutural. `Prazo` não expõe `emPeriodos(MathContext)`: o método foi removido por não ter uso interno e por ser ambíguo com contexto ilimitado, `UNNECESSARY` e dízimas (`DQ-14`).
- **Rationale (custo medido)**: com o limite anterior (`100000/100000`), não era possível provar custo limitado para o caminho exato de D3.
  - `c^q` com `q = 100000` tem `8,8·10^6` dígitos (`10,2 s` no JDK 21).
  - `y^a` com `a = 100000` tem `4·10^6` dígitos (`5,1 s`).
  - Com `q <= 1000`, o pior `c^q` tem cerca de `1,4·10^5` dígitos (medido: `12 ms` para `8,8·10^4` dígitos).
  - Com `a <= 36600`, o pior `y^a` tem `1,5·10^6` dígitos (`0,86 s` no JDK 21, `0,99 s` no JDK 8). Esse custo só é alcançável por entradas adversárias (D3).
  - `36600` cobre `100` anos de `366` dias. `1000` cobre todas as bases de contagem (`30`, `252`, `360`, `365`, `366`) e as frações usuais (`1/12`).
- **Custo de ampliar o limite** (pior caso teórico, só para entradas adversárias; os vetores usam `w0`): medido no JDK 21, o pior `y^a` leva `0,2 s` com `a = 10000`, `0,86 s` com `36600` e `5,1 s` com `100000`; o pior `c^q` leva `12 ms` com `q = 1000`, `0,4 s` com `10000` e `10,2 s` com `100000`. O custo cresce de forma aproximadamente linear-logarítmica no número de dígitos (`41·a` e `~140·q`). O teto estrutural (`10^6/10^5`) só impede custos de minutos.
- **Alternatives considered**: manter `100000` como trava fixa (custo de pior caso de segundos para todos, sem prova útil); trava fixa sem regra substituível (viola a decisão "padrão seguro, não trava", `DQ-16`); `BigDecimal` como prazo (dízimas: `1/3` não é representável); `java.time.Period` (sem fração e sem base `252`).

## D3 · Arredondamento correto de `(1 + i)^(a/b)` e de `(1 + i)^(a/b) - 1`

**Contrato.** Sejam `y = 1 + i` (exato, `> 0`) e `p = a/b` reduzido. Cada resultado é o valor exato `T` (o fator `f = y^p` ou o incremento `u = f - 1`) arredondado **uma única vez** na grade de destino, no `RoundingMode` do contexto. Ou seja: é o mesmo valor que `BigDecimal.round` (fatores) ou o formato `Percentual` (D4) produziriam sobre o número real exato. Vale para todos os modos, inclusive `CEILING`, `FLOOR`, `UP`, `DOWN` e os empates `HALF_*`.

**Algoritmo** (`PotenciaFracionaria`, pacote-privada):

1. **Casos triviais exatos**: `a == 0` ou `i == 0` → `f = 1`, `u = 0`.
2. **Pré-filtro de magnitude** (`strictfp`, `StrictMath`): estima `t ≈ (a/b)·log10(y)` pela decomposição `log10(y) = expoente + StrictMath.log10(mantissa)`.
   - O erro absoluto de `t` é `< 10^-6`, porque `a/b <= 10^6` (teto estrutural) e o erro relativo de `double` é `~10^-16`.
   - `|t| > 181` → `IllegalArgumentException`.
   - `|t| < 179` → dentro do limite.
   - Nos demais casos, a guarda inclusiva `10^-180 <= f <= 10^180` é decidida exatamente pelo passo 5, contra `c = 10^±180` (`c^b` tem um dígito).
   - Vetores: `900%` com `a = 180` → `1E+180`, aceito; `-90%` com `a = 180` → `1E-180`, aceito; `9900%` com `p = 181/2` → rejeitado.
3. **Envoltória** em precisão de trabalho `w0 = P + 20 + E`. Para incrementos, `E = max(0, -⌊log10 |p·i|⌋)`, e `E <= 44` porque `|i| >= 10^-40` (escala máxima de `Percentual`) e `p >= 1/1000` na regra padrão (`E <= 46` no teto estrutural `q <= 100000`). Para fatores, `E = 0`.
   - **Potência `y^a`**: exponenciação binária (`<= 2⌈log2 a⌉ <= 32` multiplicações), feita duas vezes: uma com todas as multiplicações em `MathContext(w, FLOOR)` e outra em `MathContext(w, CEILING)`. Como os operandos são positivos e a multiplicação é monótona, vale `zLo <= y^a <= zHi` rigorosamente. Quando `w` excede os dígitos do valor exato, `zLo == zHi == y^a`.
   - **Raiz (`b > 1`)**: um candidato `x` é obtido por Newton-Raphson em `w + 5` dígitos, com `x ← ((b - 1)·x + z / x^(b-1)) / b` e `n = ⌈log2(w/10)⌉ + 1` iterações.
     - A semente usa `StrictMath`: `10^frac(t)·10^⌊t⌋`.
     - O método da semente é `strictfp`, para que o JDK 8 avalie o `double` em modo estrito (JLS 8 §15.4). A partir do JDK 17 todo ponto flutuante já é estrito.
     - Medição: `2..5` iterações bastam para `w <= 200`, com `b` até `100000` e sementes de `1E-40` a `1E+38`. A convergência de Newton para `x^b - z` com `x > 0` é global e quadrática na fase final (constante `(b - 1)/2`).
   - **Verificação da raiz**: a envoltória `[xLo, xHi] = x·(1 ∓ 10^(4-w))` é **verificada**, não presumida: exige `xLo^b <= zLo` (calculado em `CEILING`) e `xHi^b >= zHi` (calculado em `FLOOR`). Se a verificação falhar, `w` dobra. Esse ramo é alcançável por teste com semente degradada e não depende da análise de erro de Newton.
4. **Decisão por monotonicidade**: `rLo = arred(L - s)` e `rHi = arred(U - s)`, com `s = 0` para fator e `s = 1` para incremento. Como todo arredondamento é monótono, `rLo == rHi` prova que `arred(T) = rLo`. Todos os vetores congelados terminam aqui (maior `w` usado: `108`).
5. **Caso ambíguo** (`rLo != rHi`):
   - Se a largura da envoltória não for `< (rHi - rLo)/4`, `w` dobra.
   - Caso contrário, `rLo` e `rHi` são vizinhos, e os únicos pontos críticos são `rLo`, `m = (rLo + rHi)/2` e `rHi`.
   - Para cada `c`, o sinal de `T - c` é decidido **exatamente** comparando `y^a` com `(c + s)^b`. A comparação é equivalente porque `x ↦ x^b` é estritamente crescente em `x > 0`; se `c + s <= 0`, então `T > c`. Os dois lados usam envoltórias dirigidas, e `w` dobra até que se separem ou fiquem ambos exatos.
   - Se `T == c`, o resultado é `arred(c)`: o próprio `RoundingMode` trata o empate ou o valor exato. Se `T` está estritamente entre pontos críticos, arredonda-se um ponto interior do subintervalo.
6. **Correção e término**: os passos 4 e 5 só devolvem `arred(T)`. **Zero (revisão numérica independente, 2026-11-30)**: quando a envoltória de `T` cruza o zero, o zero é ponto crítico de todos os modos e, em `UP` (e na grade de contexto, sem espaçamento mínimo), os candidatos nunca ficam vizinhos; antes da correção o laço só terminava quando a envoltória dirigida ficava exata (série de `10000` taxas com produto exatamente `1`: `487 s`). Agora o sinal de `T` é decidido uma vez pela comparação exata: `T == 0` devolve o zero; caso contrário a envoltória é cortada no zero e o laço converge. O laço termina porque `y^a` e `(c + s)^b` são racionais decimais exatos e ficam exatos com `w` finito (`<= 41·a` e `<= (P + E + 3)·b` dígitos). Custo: `w0` em todos os vetores; o pior caso teórico (comparação exata) é limitado pelo domínio de D2 (`<= 1,5·10^6` e `<= 1,4·10^5` dígitos).
7. **Determinismo**: o resultado é o único valor corretamente arredondado, então a identidade entre JDK 8 e JDK 21 é consequência do contrato. A semente e o número de iterações só afetam o custo. SC-001 é verificado por vetores congelados nos dois JDKs.

- **Vetores verificados (`P = 34`, `HALF_EVEN`)**: `1.01^12 = 1.126825030131969720661201` (exato); `1.01^(3/2) = 1.015037437733209917292145756188717` (`FLOOR` dá o mesmo; `CEILING` termina em `...718`); `1.12^(1/12) = 1.009488792934582974126355069193494`.
- **Casos exatos e empates (arredondamento correto)**:
  - `56.25%` com `p = 1/2`: `1.5625^(1/2) = 1.25`, incremento `0.25` exato. Em `MathContext(1, modo)` dá `20%` em `HALF_EVEN`, `HALF_DOWN`, `FLOOR` e `DOWN`, e `30%` em `HALF_UP`, `CEILING` e `UP`.
  - `125%` com `p = 1/2` (fator `1.5`), precisão `1`: `2` em `HALF_EVEN`, `HALF_UP`, `CEILING` e `UP`; `1` em `HALF_DOWN`, `FLOOR` e `DOWN`.
  - `21%` e `-19%` com `p = 1/2` → `10%` e `-10%` exatos em todos os modos.
  - `1.01^12` com `P = 24` → `1.12682503013196972066120` (`FLOOR`) e `...121` (`CEILING`); com `P = 25`, exato em todos os modos.
- **Contraexemplo da revisão reproduzido**: `i = 10^-40`, `p = 1/100000`. O fator em `44` dígitos menos `1` dá `0`; o incremento correto é `1.000000000000000000000000000000000E-45`. Além da correção algorítmica (passos 3 a 5), o domínio estreitado (D2) exclui `q = 100000`. No novo limite (`p = 1/1000`), o incremento correto é `1.000000000000000000000000000000000E-43`, e o fator com `P = 34` é `1` (`HALF_EVEN`) ou `1.000000000000000000000000000000001` (`CEILING`).
- **Alternatives considered**:
  - `6` iterações fixas sem verificação, com um único arredondamento final em `P + 10`: apaga incrementos pequenos e não decide modos direcionais perto de valores exatos (contraexemplo acima).
  - Séries `expm1/log1p` em `BigDecimal`: mais código, exige análise de erro própria e não detecta casos exatos.
  - Parada de Newton por convergência como critério de correção: não prova nada sobre o arredondamento.

## D4 · Taxa equivalente no formato `Percentual` e rota monetária única (decisão do mantenedor)

- **Decision**: `taxaEquivalente(i, p) = Percentual.deFator(arredPct(u))`. `arredPct` arredonda **uma única vez** (D3), no `RoundingMode` do contexto, para `min(P, 38)` dígitos significativos limitados à escala `40`. Isso equivale a arredondar na escala `σ = min(40, min(P, 38) - 1 - ⌊log10 |u|⌋)`.
  - Se o resultado não couber em `Percentual` (`|u| >= 10^38`), lança `IllegalArgumentException` com a mensagem já publicada por `Percentual`: `"O fator percentual excede os limites suportados (precisão <= 38 e escala 0..40)."`.
  - `fatorComposto = arredCtx(f)`, em `P` dígitos, é calculado separadamente: a taxa não é `fator - 1`.
- **Rota monetária**: toda operação monetária de `Juros` aplica a taxa do prazo **já no formato `Percentual`**, pelos métodos publicados:
  - `jurosCompostos(c, i, p, pol) ≡ taxaEquivalente(i, p).aplicarSobre(c, pol)`;
  - `montanteComposto(c, i, p, pol) ≡ taxaEquivalente(i, p).acrescentarEm(c, pol)`;
  - o mesmo vale para juros simples (`taxaProporcional`, D5) e séries (`taxaAcumulada`, D6).
- **Consequências**:
  - (a) A reconciliação é auditável pela API pública: o consumidor reproduz os juros a partir da taxa publicada.
  - (b) Há um único arredondamento monetário, exato sobre o produto `capital · taxa` (`AritmeticaMonetaria.multiplicarPorFatorValidado`), sem rota nova.
  - (c) A precisão `P > 38` só afeta os fatores `BigDecimal`.
  - (d) Limite documentado: taxas do prazo abaixo da resolução de `Percentual` (`10^-40`) são arredondadas no modo do contexto.
    - `10^-40` com `p = 1/1000` em `PADRAO` → `Percentual.ZERO`; juros de `R$ 0.00` sobre `R$ 1.00`, mesmo com `TETO` no capital.
    - Com `MathContext(34, CEILING)` → `10^-40`; juros de `R$ 0.01` com `TETO`.
- **Rationale**: arredondar o fator a `34` dígitos e subtrair `1` deixa `31` dígitos em taxas de ~1% e zera taxas minúsculas. O vetor `12%` a.a. → a.m. confirma: `0.009488792934582974126355069193493956` (34 dígitos) contra `round(f) - 1 = 0.009488792934582974126355069193494`.
- **Vetores verificados (`PADRAO`)**:
  - `12%`, `1/12` → `0.009488792934582974126355069193493956`.
  - `1%`, `12` → `0.126825030131969720661201` (exato).
  - `1%`, `3/2` → `0.01503743773320991729214575618871719`; sobre `R$ 1000.00`, juros de `R$ 15.04` e montante de `R$ 1015.04`. `FLOOR` dá o mesmo; `CEILING` dá `0.0150374377332099172921457561887172`.
- **Alternatives considered**: `fatorComposto - 1` (perde dígitos); juros sobre a taxa de trabalho em `P` dígitos e escala ilimitada (exigiria rota nova em `AritmeticaMonetaria` e impediria reproduzir os juros pelos `Percentual` publicados); arredondar duas vezes (primeiro dígitos, depois escala `40`).

## D5 · Juros simples (racional exato; fator `<= 0` rejeitado — decisão do mantenedor)

- **Decision**:
  - `taxaProporcional(i, p)` é o `Percentual` de `arredPct(i·a/b)`. O valor é racional e sai de `BigDecimal.divide` na escala de D4, com arredondamento correto.
  - `fatorSimples(i, p) = arredCtx((b + i·a)/b)`, por `BigDecimal.divide(divisor, MathContext)`, que é correto. **Não** é `1 + arred(i·p)`.
  - `jurosSimples ≡ taxaProporcional(i, p).aplicarSobre(c, pol)` e `montanteSimples ≡ taxaProporcional(i, p).acrescentarEm(c, pol)`.
- **Guarda (regra padrão substituível)**: `fatorSimples`, `taxaProporcional`, `jurosSimples` e `montanteSimples` submetem o fator simples arredondado à `RegraDominio<BigDecimal>` configurada (D17).
  - A regra padrão `Juros.REGRA_FATOR_SIMPLES_PADRAO` exige fator `> 0`; senão, `IllegalArgumentException("O fator de juros simples deve ser positivo.")`.
  - O teste sobre o fator arredondado equivale ao teste sobre o exato (`b + i·a > 0`): o arredondamento por precisão preserva o sinal e nunca produz `0` a partir de um valor não nulo.
  - Com `Juros.comRegraFatorSimples(RegraDominio.aceitarTudo())`, o consumidor volta a aceitar fator `<= 0` (`-50%`, `p = 3` → fator `-0.5`, montante de `R$ 1000.00` = `-R$ 500.00`).
  - O que se segue vale para a regra padrão:
  - Com fator exato positivo, o arredondamento por precisão nunca produz `0`.
  - A taxa proporcional exata fica `> -1`, e seu arredondamento fica `>= -1`, porque o arredondamento é monótono e `-1` é representável.
  - Portanto, para capital `> 0`, o montante é `>= 0`: pode zerar por arredondamento, mas nunca fica negativo.
- **Vetores verificados**:
  - `1000.00` a `1%` com `45/30` → taxa `1.5%`, juros `15.00`, montante `1015.00`, fator `1.015`.
  - Precisão `1`, `i = 56%`, `p = 1` → fator `2`; `1 + round(i)` daria `1.6`, fora da precisão contratada.
  - `1%` com `1/3` → `0.003333333333333333333333333333333333`.
  - Taxa `-50%`: com `p = 1`, fator `0.5`, aceito (montante de `R$ 1000.00` = `R$ 500.00`); com `p = 2`, fator exato `0`, **rejeitado**; com `p = 3`, fator `-0.5`, **rejeitado**.

## D6 · Série de taxas (racional exato)

- **Decision**: `Π = ∏(1 + i_k)` é racional.
  - `fatorAcumulado = arredCtx(Π)` e `taxaAcumulada` é o `Percentual` de `arredPct(Π - 1)`. Ambos usam envoltória `FLOOR/CEILING` em `w` dígitos (fatores positivos, produto monótono) e a decisão de D3, passos 4 e 5.
  - O caminho exato usa produto em árvore balanceada: `<= 4,1·10^5` dígitos para `10000` fatores de `41` dígitos. O produto sequencial mediu `1,6 s` e ficou rejeitado.
  - `aplicarSerie ≡ taxaAcumulada(taxas).acrescentarEm(c, pol)` devolve o **montante**.
  - **Custo limitado** (revisão numérica independente, 2026-11-30): a comparação exata da série faz uma única tentativa dirigida em `64` dígitos e, depois, usa o produto exato em árvore, calculado **uma única vez** e reaproveitado por todas as comparações (sinal do zero, pontos críticos, guarda de magnitude). O pior caso da série fica limitado ao custo desse produto (`<= 10000 × 41` dígitos); a série máxima com produto exatamente `1` em `UP` leva `< 2 s` nos JDK 8 e 21.
- **Vetor verificado**: `[1%, 2%, 3%]` → `Π = 1.061106` exato, taxa `6.1106%`. Sobre `R$ 1000.00`: juros de `R$ 61.11` (`61.106` em `HALF_EVEN`) e montante de `R$ 1061.11`.

## D7 · Price: prestação racional exata, rejeição do cronograma degenerado e última parcela

- **Decision**: com `i > 0`, `Y = (1 + i)^n` é calculado **exatamente** (`n <= 1200`, `<= 4,9·10^4` dígitos, `25–36 ms` medidos).
  - A prestação é o racional `PMT = P·i·Y / (Y - 1)`, arredondado uma vez na política retida no principal por `AritmeticaMonetaria.dividirExato` (reuso: correto nos modos padrão e com vizinhos exatos para políticas customizadas).
  - Para cada parcela `k`: `juros_k = taxa.aplicarSobre(saldo_k)` (produto exato, um arredondamento; saldo `0` → juros `0`) e `amortização_k = clamp(PMT - juros_k, 0, saldo_k)`.
  - Na parcela `k = n`: `amortização_n = saldo_n` e `prestação_n = saldo_n + juros_n`.
  - Com `i = 0`, as prestações são o rateio exato do principal (`ratear(n, PRIMEIRAS_PARCELAS)`), idêntico ao SAC.
- **Rejeição (decisão do mantenedor; padrão seguro substituível)**: com `i > 0` e `n > 1`, o motor calcula a primeira parcela (`clamp` incluído) e a submete à `RegraDominio<? super ParcelaAmortizacao<?>>` configurada, **antes** de gerar as demais.
  - A regra padrão `SistemaAmortizacao.PRIMEIRA_PARCELA_AMORTIZA` exige amortização `> 0`. Isso equivale a `PMT_arredondada > juros_1_arredondados`, pois o saldo inicial é `> 0`. Se a regra recusa, `SistemaAmortizacao.PRICE` lança `IllegalArgumentException("A prestação Price não amortiza o principal no primeiro período.")`.
  - `SistemaAmortizacao.price(regra)` cria um motor Price com outra regra. `RegraDominio.aceitarTudo()` aceita o caso degenerado: `R$ 1.00`, `1%`, `1200` → amortização `0.00` até a parcela `1200`, que amortiza `1.00` com prestação `1.01`, `Σ juros = 12.00`; `R$ 0.01`, `3` → amortizações `0.00, 0.00, 0.01`.
  - Uma regra do consumidor pode, por exemplo, aceitar só quando a amortização da primeira parcela for `0` com `n <= 12`.
  - As invariantes universais continuam validadas pelas fábricas em qualquer regra.
  - O `clamp` inferior em `0` continua como defesa para políticas customizadas não monótonas, em que os juros podem alternar entre vizinhos e alcançar `PMT`.
  - Com os modos padrão, os juros são não crescentes e a amortização é `>= 1` unidade mínima até a quitação.
  - O `clamp` superior cobre a quitação antecipada.
- **Rationale**: o racional exato elimina a perda de dígitos de `1 - v` em precisão finita. Com `P = 10^30`, `i = 10^-30` e `n = 2`, a prestação em `44` dígitos dá `500000000000000000000000000000.00`, e a correta é `500000000000000000000000000000.75` (contraexemplo da revisão reproduzido). O racional também decide `TETO`/`PISO` e empates sem análise de erro.
- **Vetores verificados (Price `R$ 1000.00`, `1%`, `12`)**:
  - `HALF_EVEN`: prestação `88.85`; juros `10.00, 9.21, 8.42, 7.61, 6.80, 5.98, 5.15, 4.31, 3.47, 2.61, 1.75, 0.88`; amortizações `78.85 … 87.10, 87.96`; última prestação `88.84`; `Σ juros = 66.19`; `Σ prestação = 1066.19`.
  - `TETO`: prestação `88.85`, última `88.90`, `Σ juros = 66.25`.
  - `PISO`: prestação `88.84`, última `88.90`, `Σ juros = 66.14`.
- **Casos limites verificados**:

  | Caso | Prestação | Resultado |
  | --- | --- | --- |
  | `R$ 0.02`, `1%`, `3` | `0.01` | aceito; amortizações `0.01, 0.01, 0.00`; parcela `3` toda zero (quitação antecipada) |
  | `R$ 0.01`, `1%`, `3` | `0.00` (`TETO`: `0.01`) | **rejeitado** (`0.00 <=` juros `0.00`; em `TETO`, `0.01 <= 0.01`) |
  | `R$ 1.00`, `1%`, `1200` | `0.01` | **rejeitado** (`0.01 <= 0.01`) |
  | `R$ 1000.00`, `1%`, `1200` | `10.00` | **rejeitado** (`10.00 <= 10.00`; `PMT` exata `10.0000654…`) |
  | `R$ 1.00`, `1%`, `100` | `0.02` | aceito; quita antes da parcela `100`; `Σ juros = 0.50` |
  | `100000` (`0` casas), `1%`, `3` | `34002` | amortizações `33002, 33332, 33666`; juros `1000, 670, 337`; última prestação `34003`; `Σ juros = 2007` |
  | `1000.000` (`3` casas), `1%`, `3` | `340.022` | amortizações `330.022, 333.322, 336.656`; última prestação `340.023`; `Σ juros = 20.067` |
  | `R$ 10^30`, `10^-30`, `2` | `…000.75` | juros `1.00, 0.50`; amortizações `…999.75, …000.25`; `Σ juros = 1.50` |
  | `R$ 1000.00`, `0%`, `12` | rateio | `83.34 ×4`, `83.33 ×8`; `Σ juros = 0` |
  | `R$ 0.01`, `0%`, `3` | rateio | aceito: `0.01, 0.00, 0.00` (taxa zero não passa pela guarda) |
  | `R$ 1000.00`, `1%`, `1` | `1010.00` | amortização `1000.00`, juros `10.00` (`n = 1` não passa pela guarda) |

- **Alternatives considered**:
  - `P / Σ (1 + i)^-k` em precisão finita, sugerido pela revisão: correto com precisão suficiente, mas exige análise de erro e decisão de empates, que o racional exato dispensa.
  - Aceitar e documentar o cronograma degenerado: era o default anterior, substituído pela decisão do mantenedor.
  - Distribuir o resíduo em todas as parcelas: altera a prestação publicada.

## D8 · SAC: rateio exato do principal

- **Decision**: as amortizações seguem o mesmo algoritmo de `Dinheiro.ratear(n, PoliticaResiduo.PRIMEIRAS_PARCELAS)` (`AritmeticaMonetaria.ratearEscalado` + `criarMesmoSubtipo`, D11). `juros_k = taxa.aplicarSobre(saldo_k)` e a prestação é `juros_k + amortização_k`.
  - As amortizações diferem entre si por no máximo uma unidade mínima, podem repetir e podem ser `0` quando o principal tem menos unidades mínimas que parcelas.
  - O SAC não tem caso degenerado.
- **Vetores verificados**:
  - `R$ 1000.00`, `1%`, `12`: amortizações `83.34 ×4` e `83.33 ×8`; juros `10.00, 9.17, 8.33, 7.50, 6.67, 5.83, 5.00, 4.17, 3.33, 2.50, 1.67, 0.83`; `Σ juros = 65.00`; última prestação `84.16`.
  - `R$ 0.01`, `3`: `0.01, 0.00, 0.00`.
  - `100000` (`0` casas): amortizações `33334, 33333, 33333`; juros `1000, 667, 333`; `Σ = 2000`; última prestação `33666`.
  - `1000.000` (`3` casas): `Σ juros = 20.000`; última prestação `336.666`.

## D9 · Bases de contagem (`30`, `360`, `365`, `252`)

- **Decision**: `ConvencaoDias` só traduz em `Prazo`, relativo à periodicidade da taxa, uma contagem **já apurada pelo consumidor**:
  - `MES_COMERCIAL_30`: `30` dias por mês comercial.
  - `ANO_COMERCIAL_360`: `360` dias por ano comercial.
  - `ANO_CIVIL_365`: `365` dias fixos, inclusive em ano bissexto (`366` dias → `p = 366/365`).
  - `ANO_DIAS_UTEIS_252`: `252` por ano, em dias úteis contados pelo consumidor.
  - Ajustes de datas (por exemplo, as regras de dia `31` das convenções `30/360`) e o calendário de feriados ficam com o consumidor (`V.6`).
- **Proveniência**: `F-25`/`F-26` como `CONVENCAO_TECNICA` (`V.5`). Localizador citado pela revisão para a base `252`: B3, *Caderno de Fórmulas — Notas Comerciais*, §3.3.1.1, escopo notas comerciais. O PDF foi obtido, mas o texto não pôde ser extraído nesta revisão. O localizador fica **a conferir** (conteúdo, revisão e escopo) na T056, antes de entrar em `docs/fontes.md`, e nunca como "oficial".
- **Vetores verificados (`PADRAO`, taxa `12%` a.a.)**:
  - Base `360`, `90` dias (`1/4`) → `0.02873734472208028042542138437061005`; montante composto de `R$ 1000.00` = `R$ 1028.74`; juros simples `R$ 30.00`.
  - Base `360`, `1` dia → `0.0003148514589497289392119267356096346`.
  - Base `365`, `30` dias (`6/73`) → `0.00935820316541351051435634632631843`; montante `R$ 1009.36`; juros simples `R$ 9.86`; fator simples `1.009863013698630136986301369863014`.
  - Base `365`, `1` dia → `0.0003105377556553767443007867263479983`.
  - Base `365`, `366` dias → `0.1203478022863340219536168811335098`; juros simples `R$ 120.33`.
  - Base `252`: `13.65%` a.a. → a.d. `0.0005078803732618577986939783524132244`; `(1 + d)^252 = 1.136500000000000000000000000000000013618` (erro relativo `1.2·10^-35`).

## D10 · Extensibilidade do motor de amortização

- **Decision**: `MotorAmortizacao<T>` é a Strategy pública. `SistemaAmortizacao` é um `enum` cujas constantes delegam a `MotorPrice` e `MotorSac` (pacote-privados). Esses motores usam o laço compartilhado `ConstrutorCronograma` (**detalhe de pacote**, sem classe-base pública) e as fábricas públicas `ParcelaAmortizacao.de` e `CronogramaAmortizacao.de`. O sistema americano do consumidor prova a extensão pelas fábricas públicas (`DQ-16`).
- **Rationale**: `DP-1`. Um novo sistema é uma nova classe, sem editar `switch` (`DQ-8`). Uma classe-base pública seria um Template Method sem demanda (`DQ-13`, `DQ-14`).

## D11 · Aritmética tipada `T` e reuso

- **Decision**: a soma e a subtração de `T` ficam em `OperacoesTipadas`, com o cast `unchecked` isolado.
  - A moeda é validada **primeiro**, com mensagem própria e estática: `"Os valores monetários devem ter a mesma moeda."`.
  - O tipo é recriado pelo **receptor**: `criarMesmoSubtipo(AritmeticaMonetaria.somarEscalado/subtrairEscalado(...), política)`.
  - Não se usam `somarMesmaMoeda` nem `subtrairMesmaMoeda`. A mensagem de moeda divergente publicada em `Dinheiro.exigirMesmaMoeda` ecoa os códigos das moedas (problema preexistente da Spec 008, `V.4`, registrado em `analysis.md`; o código da 008 não muda aqui). Além disso, esses métodos recriam o subtipo **canônico** (`instanciarCanonico`), e a coincidência desse subtipo com o tipo do receptor depende de um invariante indireto (`QuantiaMonetaria` não aceita BRL/USD/EUR de `2` casas).
  - Rateio por `AritmeticaMonetaria.ratearEscalado(..., PRIMEIRAS_PARCELAS)`, o mesmo algoritmo de `Dinheiro.ratear`; juros por `Percentual.aplicarSobre`; prestação Price por `AritmeticaMonetaria.dividirExato`. `alocar` (por pesos) não é necessário.
- **Validação de `MathContext` compartilhada**: a validação embutida em `CalculadoraFinanceira.de`, na forma pós-Spec 015 (nulo → `NullPointerException`), vai para um auxiliar pacote-privado (`ValidacaoContexto`), usado também por `Juros.com`. As mensagens publicadas são preservadas, com caracterização antes da extração (`TQ-2`):
  - `"O MathContext intermediário não pode ser nulo."`;
  - `"A precisão do MathContext intermediário deve estar entre 1 e 90 dígitos."`;
  - `"RoundingMode.UNNECESSARY não é permitido no MathContext intermediário."`.

## D12 · Verificação dos vetores do rascunho

| Vetor do rascunho | Recalculado | Resultado |
| --- | --- | --- |
| `1.01^12 = 1.126825030131969720661201`, `1126.83`, `126.83` | idêntico | confere |
| `1.01^1.5` (34 dígitos), `1015.04` | `1.015037437733209917292145756188717`, `1015.04` | confere |
| `12%` a.a. → a.m. `0.009488792934582974126355069193493956` | idêntico (arredondamento único do incremento) | confere |
| `13.65%` a.a. → a.d. (252) | `0.0005078803732618577986939783524132244`, ida e volta `1.1365` | confere |
| `1%` a.m. → a.a. `12.6825030131969720661201%` | idêntico | confere |
| Price `88.85/88.84`, juros `66.19`, última amortização `87.96` | idêntico | confere |
| SAC `83.34 ×4` / `83.33 ×8`, juros `65.00` | idêntico | confere |
| SAC `R$ 0.01`, `3`: `0.01, 0.00, 0.00` | idêntico | confere |
| Price `R$ 0.01`, `3`: "pode quitar antes" | prestação `0.00 <=` juros `0.00` | **corrigido**: agora rejeitado (D7) |
| Price `R$ 1.00`, `1200` | prestação `0.01 <=` juros `0.01` | **corrigido**: agora rejeitado (D7) |
| `fatorSimples` "exato" | racional `(b + i·a)/b` arredondado uma vez; `<= 0` rejeitado | **corrigido** (D5) |
| Newton "até duas iterações coincidirem" | Newton só gera o candidato; envoltória verificada e decisão exata | **corrigido** (D3) |
| Limite de `Percentual` não citado | `precision <= 38` e `scale <= 40`, arredondamento único | **acrescentado** (D4) |
| IDs de proveniência `F-22`/`F-23` | `F-22`/`F-23` pertencem à Spec 012 e `F-24` à Spec 015 (UF → DDD) | **corrigido** para `F-25`/`F-26` |

## D13 · Proveniência (`V.2`, `V.5`, `V.6`)

- **Decision**: `F-25` e `F-26` entram em `docs/fontes.md` como `CONVENCAO_TECNICA`.
  - `F-25`: juros simples e compostos, taxas proporcional e equivalente, fator e taxa acumulados, bases `30/360/365/252`.
  - `F-26`: Price e SAC, incluindo a rejeição do Price degenerado como regra de domínio da biblioteca.
  - Cada linha registra a evidência nos vetores desta pesquisa, a revisão `2026-11-28` e o escopo "matemática financeira de cronogramas e juros; sem regra contratual, de produto ou tributária", além do localizador B3 de D9 depois de conferido. Nenhum texto público usa "oficial".

## D14 · Reconciliação, políticas retidas e limites de `38` dígitos

- **Políticas**:
  - Os resultados de `Juros` retêm a política explícita ou, sem ela, a do capital (comportamento de `Percentual.aplicarSobre`/`acrescentarEm`).
  - Nos motores nativos, todo valor do cronograma usa e retém a política do principal.
  - Em `ParcelaAmortizacao.de`, `prestacao` e `saldoFinal` retêm a política de `saldoInicial`.
  - Em `CronogramaAmortizacao.de`, os totais retêm a política do principal.
  - A política não integra a igualdade.
- **Validação nas fábricas**:
  - `ParcelaAmortizacao.de` calcula `prestacao` e `saldoFinal`, e `CronogramaAmortizacao.de` calcula `totalJuros`, `totalAmortizado` e `totalPago`, **na construção**.
  - Um estouro de `38` dígitos lança `IllegalArgumentException("O resultado monetário excede a precisão máxima suportada (38 dígitos).")` na fábrica, com a mensagem publicada de `AritmeticaMonetaria`, nunca no getter.
  - Moedas divergentes falham com a mensagem estática de D11 antes de qualquer soma.
- **Juros zero sobre saldo zero**: garantidos por `aplicarSobre`. Os modos padrão dão `0`, e uma política customizada só pode devolver um vizinho imediato de `0`, que é o próprio `0`.

## D15 · Kotlin

- **Decision**: as extensões em `JurosAmortizacao.kt` delegam ao núcleo.
  - A política explícita entra por sobrecarga com o parâmetro `arredondamento: MetodoArredondamento` (sem default), espelhando o Java. `juros: Juros = Juros.PADRAO` é o último parâmetro.
  - O motor de consumidor entra por `T.amortizar(motor: MotorAmortizacao<T>, taxa, parcelas)`, além de `T.amortizar(sistema: SistemaAmortizacao, ...)`. Como `MotorAmortizacao` é interface funcional Java, o consumidor Kotlin usa conversão SAM.
  - As assinaturas publicadas ficam congeladas; parâmetros novos só entram por **sobrecarga nova** (`KA-6`).

## D16 · Disposição da revisão independente do plano (Codex, REPROVA, 2026-11-28)

Cada afirmação foi verificada: os contraexemplos foram recalculados no protótipo, com saída idêntica nos JDK 8 e 21.

| Ponto | Verificação | Disposição |
| --- | --- | --- |
| MUST · Price degenerado rejeitado | decisão do mantenedor | **aceito** (D7, FR-006; vetores de rejeição) |
| MUST · precisão/determinismo (`10^-40`, `1/100000` apaga juros) | reproduzido: `0` contra `1E-45` | **aceito**, com algoritmo de arredondamento correto (D3) e domínio estreitado (D2) |
| MUST · Price `10^30` perde `R$ 0,75` | reproduzido | **aceito**; resolvido por racional exato em vez de `P/Σv^k` (D7) |
| MUST · `fatorSimples = round(1 + i·p)`; precisão `1` e `56%` dão `1.6` | reproduzido | **aceito** (D5); fator `<= 0` rejeitado (decisão do mantenedor) |
| MUST · arredondamento único, `38` dígitos, rota monetária | — | **aceito**; rota pelo `Percentual` publicado, sem rota nova em `AritmeticaMonetaria` (D4, decisão do mantenedor) |
| MUST · reconciliação (juros zero, moeda estática, `38` dígitos na fábrica, políticas) | `exigirMesmaMoeda` ecoa as moedas | **aceito** (D11, D14) |
| MUST · ordem e cobertura das tarefas | — | **aceito** (`tasks.md` refeito) |
| SHOULD · bases de dias, vetores `360/365`, `F-25/F-26` | vetores calculados | **aceito** (D9); localizador B3 a conferir |
| SHOULD · reuso, cast canônico, `MathContext` compartilhado | invariante canônico confirmado, mas indireto | **aceito** (D11), recriando pelo receptor |
| SHOULD · `emPeriodos`, nulos, Kotlin, JARs, tag do japicmp | — | **aceito**; `emPeriodos` removido em vez de especificado (D2); nulos passam a `NullPointerException` (decisão do mantenedor, `JA-5`) |
| SHOULD · última prestação `34003`/`340.023`, SAC, monotonicidade | reproduzido | **aceito** (D7, D8, T048) |
| SUGGESTION · laço como detalhe de pacote | — | **aceito** (D10) |

Nenhum ponto foi rejeitado. Dois foram resolvidos por um mecanismo diferente do sugerido: a prestação Price, por racional exato em vez de `P / Σ(1 + i)^-k` em precisão finita; e a taxa efetiva monetária, pela própria `Percentual` publicada em vez de uma rota nova de `AritmeticaMonetaria` para taxas acima de `38` dígitos. A afirmação de que `BigDecimal.pow(int, MathContext)` erra "até duas ulps" não foi conferida, porque o método deixou de ser usado.

## D17 · Pontos de extensão: limites e rejeições como padrões seguros substituíveis (decisão do mantenedor)

- **Decision**: todo limite e toda rejeição de domínio desta spec é uma **regra padrão** publicada como constante e substituível por configuração, sem editar a biblioteca (`DQ-8`, `DQ-16`; mesma filosofia de `ValidationRule`/`DocumentParsers.builder` da Spec 010).
  - **Abstração** (publicada pela Spec 015 e reusada aqui sem alteração): `@FunctionalInterface RegraDominio<T>` em `financas`, com `Optional<String> verificar(T valor)` (vazio = aceito; presente = mensagem estática de rejeição); as fábricas `de(Predicate<? super T>, String)` e `aceitarTudo()`; e a composição `e(RegraDominio<? super T>)`, que devolve a primeira rejeição. Quem usa a regra lança `IllegalArgumentException` com a mensagem devolvida. Exceções lançadas pela própria regra propagam sem alteração.
  - **Por que não reusar `ValidationRule`**: ela está em `identidade` e devolve `Rejection`/`RejectionReason` de documentos. Reusá-la acoplaria `financas` a `identidade`, o que `AR-5` proíbe, e a semântica de `RejectionReason` não cabe no domínio. Mover a interface para um bloco compartilhado seria mudança incompatível na API publicada da Spec 010.
  - **Pontos de extensão e padrões**:

    | Ponto | Configuração | Padrão (constante) | Mensagem padrão |
    | --- | --- | --- | --- |
    | Limite de prazo de `Juros` | `Juros.comRegraPrazo(RegraDominio<? super Prazo>)` | `Juros.REGRA_PRAZO_PADRAO` (numerador `<= 36600`, denominador `<= 1000`) | `"O prazo excede os limites de cálculo (numerador até 36600 e denominador até 1000)."` |
    | Fator de juros simples | `Juros.comRegraFatorSimples(RegraDominio<? super BigDecimal>)` | `Juros.REGRA_FATOR_SIMPLES_PADRAO` (fator `> 0`) | `"O fator de juros simples deve ser positivo."` |
    | Price degenerado | `SistemaAmortizacao.price(RegraDominio<? super ParcelaAmortizacao<?>>)` | `SistemaAmortizacao.PRIMEIRA_PARCELA_AMORTIZA` (amortização `> 0` na primeira parcela, `n > 1`, `i > 0`) | `"A prestação Price não amortiza o principal no primeiro período."` |
    | Precisão | `Juros.com(MathContext)` / `Juros.comPrecisaoIntermediaria(MathContext)` | `DECIMAL128` | mensagens de `CalculadoraFinanceira` (D11) |
    | Motor inteiro | implementar `MotorAmortizacao<T>` | `PRICE`, `SAC` | as do consumidor |

  - **Não substituível**: as invariantes universais de `ParcelaAmortizacao`/`CronogramaAmortizacao` (definem o que é um cronograma), o teto estrutural de `Prazo` (`10^6/10^5`), os limites de `Percentual`/`Dinheiro` (`38` dígitos, escala) e a guarda de magnitude `10^±180` (protege a representação e o custo, não é regra de negócio).
- **Estratégia de cálculo (YAGNI)**: não se publica uma Strategy para trocar o algoritmo de `Juros`. O contrato já é o resultado corretamente arredondado; outra estratégia só mudaria o custo ou trocaria a semântica. A trocaria, por exemplo, uma taxa de trabalho em vez do `Percentual` publicado, o que contradiz a decisão D4. Caminho de extensão documentado: `CalculadoraFinanceira` (Spec 011), com um `CalculoFinanceiro` próprio e `MathContext` injetado, para fórmulas do consumidor; e um `MotorAmortizacao<T>` próprio para cronogramas.
- **Igualdade de `Juros`**: pelo `MathContext` e pela identidade das regras configuradas (`equals` das regras; lambdas comparam por referência). `PADRAO` usa as constantes padrão.
- **Alternatives considered**: travas fixas (rejeitadas pelo mantenedor); `boolean aceitarDegenerado` (viola `DQ-4`); enum fechado de políticas (não admite regra do consumidor, `DQ-8`); builder mutável `Juros.Configuracao` (com três opções independentes, *withers* imutáveis bastam e evitam um tipo público a mais, `DQ-14`).
