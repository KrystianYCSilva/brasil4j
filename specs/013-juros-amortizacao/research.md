# Research · Spec 013 — Juros, equivalência de taxas e amortização (Price e SAC)

Todos os vetores abaixo foram recalculados de forma independente do rascunho Antigravity (`9afeb0a6`) com `BigDecimal` de 100 dígitos (`HALF_EVEN`), no JDK 21.0.13.1 e no JDK 1.8.0_512, com saída textual idêntica entre as duas JVMs. O programa de verificação não entra no repositório; os vetores congelados entram nos testes (`T0xx`).

## D1 · Nenhum `double` no resultado; sem `BigDecimal.sqrt`

- **Decision**: Todo fator, taxa e valor monetário é `BigDecimal`. `double` aparece apenas como estimativa inicial interna da raiz `q`-ésima (via `StrictMath`) e nunca é lido como resultado. `BigDecimal.sqrt` (JDK 9+) não é usado (`IV.1`, `JA-7`).
- **Rationale**: `Math.pow` diverge a partir da 15ª casa e entre JVMs; o contrato exige `34` dígitos reproduzíveis. A verificação independente usou `sqrt` apenas no JDK 21 como contraprova (`1.01^1.5`: diferença `1E-99`).
- **Alternatives considered**: `Math.pow` e `exp/log` em `double` (precisão insuficiente); biblioteca externa de matemática decimal (viola `IV.2`); `BigDecimal.sqrt` (quebra o JDK 8).

## D2 · `Prazo` como fração reduzida

- **Decision**: `Prazo` guarda `numerador/denominador` reduzidos por MDC, com `numerador` em `0..100000` e `denominador` em `1..100000`; `ConvencaoDias.emDias(dias)` devolve `Prazo.fracao(dias, base)`. `45/30` e `3/2` são iguais.
- **Rationale**: Prazo pró-rata exato (`45/30`) evita `BigDecimal` dízima como entrada; o expoente fracionário `a/b` vira potência inteira `a` e raiz `b`. O limite `100000` limita o custo da raiz e da potência e é bem maior que qualquer prazo real (`100000` dias ≈ 274 anos).
- **Alternatives considered**: `BigDecimal` como prazo (dízimas perdem exatidão, `1/3` não é representável); `java.time.Period` (sem fração e sem bases `252`).

## D3 · Fator composto: potência inteira + raiz `q`-ésima por Newton-Raphson determinística

- **Decision**: Com `p = a/b` reduzido e `y = 1 + i` (exato, `> 0`):
  1. `b == 1` → `y^a` por `BigDecimal.pow(a, ctxTrabalho)` (`a == 0` → `1`); `ctxTrabalho = new MathContext(precisão + 10, modo do contexto)`.
  2. `b > 1` → `z = y^a` em `ctxTrabalho`, depois `x = z^(1/b)` por Newton-Raphson `x ← ((b - 1)·x + z / x^(b-1)) / b`, tudo em `ctxTrabalho`.
  3. **Estimativa inicial**: `log10(z) = (precision - scale - 1) + StrictMath.log10(mantissa)`, com `mantissa = unscaledValue / 10^(precision-1)` convertida para `double`; `t = log10(z) / b`; `x0 = StrictMath.pow(10, t - floor(t))` como `BigDecimal` escalado por `10^floor(t)`. Evita overflow de `double` para `z` grande e usa só `StrictMath` (fdlibm, resultado idêntico em toda JVM).
  4. **Guarda de magnitude antes de iterar**: se `|t| > 180` (ou `|log10(z)| > 180` quando `b == 1`), `IllegalArgumentException` (`FR-002`).
  5. **Iterações fixas** (6), sem critério de parada dependente de dados.
  6. Resultado arredondado ao `MathContext` configurado (`precisão`, modo).
- **Rationale (convergência)**: com `|t| <= 180` o erro relativo da estimativa é `<= 5·10^-14` (erro de `double` em `t` ≤ `180·1.1·10^-16`, mais o de `log10`/`pow`). Newton tem convergência quadrática com constante `(b-1)/2 <= 5·10^4`: erros `5·10^-14 → 1.3·10^-22 → 8·10^-40 → 3·10^-73 → 5·10^-140`. Quatro iterações já excedem os `100` dígitos do pior `ctxTrabalho` (`90 + 10`); seis dão folga e eliminam um ramo "não convergiu" inalcançável (pior para PIT). O protótipo com parada por convergência precisou de `4` iterações em todos os vetores.
- **Rationale (determinismo)**: `BigDecimal.pow(int, MathContext)`, `multiply`, `divide` e `round` têm algoritmo especificado e inalterado entre JDK 8 e 21; `StrictMath` é exato por especificação. SC-001 é verificado por vetores congelados rodando em ambos os JDKs no CI; o protótipo já produziu saída byte a byte idêntica nas duas JVMs.
- **Alternatives considered**: `exp(p·ln(y))` por série (mais código e erro acumulado); critério de parada por diferença (ramo extra inalcançável e dependente do dado); `Math.pow` como valor (inexato).
- **Vetores verificados**: `1.01^12 = 1.126825030131969720661201` (exato); `1.01^(3/2) = 1.015037437733209917292145756188717` (34 dígitos); `1.12^(1/12)` com resíduo `x^12 = 1.12` em `60` dígitos; `1.1365^(1/252)`.

## D4 · Taxa efetiva `round(fatorTrabalho - 1)` e limites de `Percentual`

- **Decision**: `taxaEfetiva(i, p) = round_ctx((1 + i)^p_trabalho - 1)` a `precisão` dígitos significativos; `taxaEquivalente` converte para `Percentual.deFator(...)` após limitar a `min(precisão, 38)` dígitos significativos (`Percentual` aceita no máximo `38` dígitos e escala `0..40`) e, se a escala exceder `40`, reduzir para `40` casas com o `RoundingMode` do contexto. Os juros monetários usam a mesma taxa efetiva: `juros = round_monetário(capital · taxaEfetiva)`; `montante = capital + juros` (soma exata).
- **Rationale**: Arredondar o fator a `34` dígitos e subtrair `1` deixa só `31` dígitos significativos em taxas de ~1% (`1.009488792934582974126355069193494 - 1`), e perde tudo em taxas `< 10^-34`. O vetor `12%` a.a. → a.m. confirma: `round(f - 1) = 0.009488792934582974126355069193493956` (34 dígitos) contra `round(f) - 1 = 0.009488792934582974126355069193494`.
- **Consequência registrada**: `taxaEquivalente(i, p)` pode diferir de `fatorComposto(i, p) - 1` nos últimos dígitos; ambas são documentadas e testadas.
- **Alternatives considered**: `fatorComposto - 1` (perde dígitos); devolver `BigDecimal` em vez de `Percentual` (perde o tipo de domínio e a conciliação com `Percentual.aplicarSobre`).

## D5 · Juros simples

- **Decision**: `taxaEfetivaSimples = round_ctx(i · a / b)` (a divisão `a/b` só ocorre se `b > 1`; para `p` inteiro o produto é exato); `fatorSimples = 1 + taxaEfetivaSimples`; `jurosSimples = round_monetário(capital · taxaEfetivaSimples)`.
- **Vetor verificado**: `1000.00` a `1%` e `45/30` → fator `1.015`, montante `1015.00`, juros `15.00`.

## D6 · Série de taxas

- **Decision**: `fatorAcumulado = round_ctx(Π(1 + i_k))` com o produto acumulado em `ctxTrabalho`; `taxaAcumulada` e `aplicarSerie` usam `round_ctx(Π - 1)` pelo mesmo princípio de D4. `aplicarSerie` devolve o **montante**.
- **Vetor verificado (algébrico)**: `[1%, 2%, 3%]` → fator `1.061106` exato, taxa `6.1106%`; sobre `R$ 1000.00` o montante é `R$ 1061.11` (`1061.106` em `HALF_EVEN`) e os juros `R$ 61.11` (`61.106`).

## D7 · Price: prestação única arredondada, amortização limitada e última parcela absorve o resíduo

- **Decision**: `v = (1 + i)^-n` em `ctxTrabalho` (`n <= 1200`, potência inteira); `prestação = round_monetário(P·i / (1 - v))` com a política retida no principal; para cada parcela `k`: `juros_k = round(saldo_k · i)`, `amortização_k = clamp(prestação - juros_k, 0, saldo_k)`, exceto `k = n`, onde `amortização_n = saldo_n`. Com `i = 0` a prestação e a amortização vêm do rateio exato (`ratear(n, PRIMEIRAS_PARCELAS)`).
- **Rationale**: O arredondamento da prestação cria um resíduo de poucos centavos; absorvê-lo na última parcela é a convenção observada em cronogramas de crédito e a única que preserva `Σ amortização == principal` sem alterar a prestação das demais. O `clamp` inferior em `0` impede amortização negativa quando a prestação arredondada é `<=` os juros; o superior impede saldo negativo quando a prestação arredondada para cima quita antes.
- **Vetores verificados (Price `R$ 1000.00`, `1%`, `12`)**: prestação `88.85`; parcela `1`: `j=10.00 a=78.85 sf=921.15`; parcela `11`: `j=1.75 a=87.10 sf=87.96`; parcela `12`: `j=0.88 a=87.96 p=88.84 sf=0.00`; `Σ juros = 66.19`; `Σ prestação = 1066.19`.
- **Casos limites verificados**:

  | Caso | Prestação | Resultado |
  | --- | --- | --- |
  | `R$ 0.02`, `1%`, `3` | `0.01` | amortizações `0.01, 0.01, 0.00`; parcela `3` toda zero |
  | `R$ 0.01`, `1%`, `3` | `0.00` | amortizações `0.00, 0.00, 0.01`; última prestação `0.01` |
  | `R$ 1.00`, `1%`, `1200` | `0.01` | juros `0.01` a cada parcela, amortização `0.00` até a `1200` (`1.00`), `Σ juros = 12.00` |
  | `100000` (`0` casas), `1%`, `3` | `34002` | amortizações `33002, 33332, 33666`; `Σ juros = 2007` |
  | `1000.000` (`3` casas), `1%`, `3` | `340.022` | amortizações `330.022, 333.322, 336.656`; `Σ juros = 20.067` |
  | `1000.00`, `0%`, `12` | rateio | `83.34 ×4`, `83.33 ×8`; `Σ juros = 0` |
  | `1000.00`, `1%`, `1` | `1010.00` | amortização `1000.00`, juros `10.00` |

- **Questão aberta ao mantenedor**: o caso `R$ 1.00 / 1200` é matematicamente consistente mas economicamente degenerado (o saldo não amortiza até o fim). O default adotado é **aceitar e documentar**, mantendo `V.6` (nenhuma regra restrita é imposta); a alternativa é rejeitar com `IllegalArgumentException` quando `prestação <= juros_1` e `n > 1`. Mudar para rejeitar é uma decisão sobre semântica de dinheiro e não foi tomada aqui.
- **Alternatives considered**: distribuir o resíduo em todas as parcelas (altera a prestação publicada); ajustar a primeira parcela (convenção menos usual); manter a prestação constante e deixar saldo residual (viola o saldo final zero).

## D8 · SAC: rateio exato do principal

- **Decision**: `amortização_k` vem de `principal.ratear(n, PoliticaResiduo.PRIMEIRAS_PARCELAS)` (reuso da Spec 008, sem perda); `juros_k = round(saldo_k · i)`; a prestação é `juros_k + amortização_k` (decrescente).
- **Rationale**: Reaproveita o rateio já testado e garante `Σ amortização == principal`. `saldo_k` nunca fica negativo porque as cotas são não negativas e somam o principal.
- **Vetor verificado (SAC `R$ 1000.00`, `1%`, `12`)**: amortizações `83.34 ×4` e `83.33 ×8`; juros `10.00, 9.17, 8.33, 7.50, 6.67, 5.83, 5.00, 4.17, 3.33, 2.50, 1.67, 0.83`; `Σ juros = 65.00`; prestação `1`: `93.34`, prestação `12`: `84.16`.
- **Alternatives considered**: `principal.dividir(n)` com ajuste final (resíduo só na última parcela, menos coerente com `ratear`).

## D9 · Semântica da convenção `252`

- **Decision**: `ConvencaoDias` é só tradutor de contagem de dias para `Prazo` relativo à periodicidade da taxa: `ANO_DIAS_UTEIS_252.emDias(21)` = `21/252` do período anual. A conversão `a.a. → a.d.` por `Prazo.fracao(1, 252)` é composta (`(1 + i)^(1/252) - 1`). O consumidor informa a contagem de dias úteis; a biblioteca não conhece feriados.
- **Rationale**: Mantém o motor puro e determinístico (`V.6`: o calendário é opção do consumidor). A base `252` é uma convenção de mercado observada em renda fixa; sem fonte normativa confirmada neste repositório, é registrada como `CONVENCAO_TECNICA` (`V.5`).
- **Vetor verificado**: `13.65%` a.a. → a.d. `0.0005078803732618577986939783524132244`; `(1 + d)^252 = 1.136500000000000000000000000000000013618` (erro relativo `1.2·10^-35`).
- **Alternatives considered**: embutir calendário nacional de feriados (fora do escopo, dependente de legislação e de fonte).

## D10 · Extensibilidade do motor de amortização

- **Decision**: `MotorAmortizacao<T>` é a Strategy pública; `SistemaAmortizacao` é um `enum` cujas constantes têm corpo próprio e delegam a `MotorPrice`/`MotorSac` (pacote-privados), que usam o mesmo esqueleto `ConstrutorCronograma` e as fábricas públicas `ParcelaAmortizacao.de` e `CronogramaAmortizacao.de`. Um consumidor implementa `MotorAmortizacao<Real>` (ex.: sistema americano) e valida pelas mesmas fábricas.
- **Rationale**: `DQ-16` (dogfooding) e `DP-1`; um novo sistema é nova classe, sem editar `switch` (`DQ-8`).
- **Alternatives considered**: `enum` com `switch` interno (viola `DQ-8`); `interface` com `default` de validação (`JA-11` exige razão e o contrato fica mais frágil).

## D11 · Aritmética tipada `T` sem expor gancho novo

- **Decision**: soma e subtração de `T` usam `Dinheiro.somarMesmaMoeda`/`subtrairMesmaMoeda` (preservam o subtipo e a política do receptor) com `@SuppressWarnings("unchecked")` isolado em um auxiliar pacote-privado; multiplicações usam `AritmeticaMonetaria` e `Dinheiro.criarMesmoSubtipo` (pacote-privado), como `Percentual`.
- **Rationale**: `Dinheiro` é selado por pacote (`criarMesmoSubtipo` é pacote-privado), então o cast `T` é seguro dentro de `financas` e nenhuma API pública nova é exposta em `Dinheiro` (`JA-1`, `DP-9`).

## D12 · Verificação dos vetores do rascunho

| Vetor do rascunho | Recalculado | Resultado |
| --- | --- | --- |
| `1.01^12 = 1.126825030131969720661201`, `1126.83`, `126.83` | idêntico | confere |
| `1.01^1.5` (34 dígitos), `1015.04` | `1.015037437733209917292145756188717`, `1015.04` | confere |
| `12%` a.a. → a.m. `0.009488792934582974126355069193493956` | idêntico (round da diferença) | confere |
| `13.65%` a.a. → a.d. (252) | `0.0005078803732618577986939783524132244`, ida e volta `1.1365` | confere |
| `1%` a.m. → a.a. `12.6825030131969720661201%` | idêntico | confere |
| Price `88.85/88.84`, juros `66.19`, última amortização `87.96` | idêntico | confere |
| SAC `83.34 ×4` / `83.33 ×8`, juros `65.00` | idêntico | confere |
| SAC `R$ 0.01`, `3`: `0.01, 0.00, 0.00` | idêntico | confere |
| Price `R$ 0.01`, `3`: "pode quitar antes" | prestação arredondada `0.00`; amortizações `0.00, 0.00, 0.01` | **corrigido** (o rascunho descrevia só o caso `R$ 0.02`) |
| `fatorSimples` "exato" | exato só para prazo inteiro (`45/30` exige divisão) | **corrigido** (arredondado ao contexto) |
| Newton "até duas iterações coincidirem" | Newton com `6` iterações fixas | **corrigido** (D3) |
| Limite de `Percentual` não citado | `precision <= 38` e `scale <= 40` | **acrescentado** (D4) |
| Caso `prestação <= juros` | `R$ 1.00 / 1200`: amortização `0` até a última | **acrescentado** (D7, questão aberta) |
| IDs de proveniência `F-22`/`F-23` | `F-22`/`F-23` pertencem à Spec 012 | **corrigido** para `F-24`/`F-25` |

Nenhum valor numérico do rascunho estava errado; as correções são semânticas (casos limites e prosa).

## D13 · Proveniência (`V.2`, `V.5`, `V.6`)

- **Decision**: `F-24` (juros simples/compostos, taxa equivalente, fator e taxa acumulados, convenções `30/360/365/252`) e `F-25` (Price e SAC) entram em `docs/fontes.md` como `CONVENCAO_TECNICA`, com evidência nos vetores desta pesquisa e sem citar norma. Nenhum texto público usa "oficial".
- **Rationale**: Fórmulas de matemática financeira são de domínio público e as convenções de base de dias não têm fonte normativa confirmada aqui.
