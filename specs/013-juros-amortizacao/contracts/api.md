# Contrato público · Spec 013 (`io.github.brasil4j.financas`)

Todos os tipos são novos (mudança aditiva sobre a `v0.2.0`). Toda falha de domínio é `IllegalArgumentException` com mensagem estática em PT-BR, sem eco de entrada (`V.4`, `JA-6`); argumentos nulos seguem a política do pacote (`IllegalArgumentException`). Tipos são `final`, imutáveis, sem construtores públicos (`JA-2`, `JA-3`). Nenhuma dependência de tipos da Spec 012.

## 1. Prazo e convenções

```java
public final class Prazo implements Comparable<Prazo> {
    public static final Prazo ZERO;                 // 0/1
    public static final Prazo UM_PERIODO;           // 1/1
    public static Prazo periodos(long quantidade);  // quantidade/1, 0..100000
    public static Prazo fracao(long numerador, long denominador); // 0..100000 / 1..100000, reduzido por MDC
    public long getNumerador();
    public long getDenominador();
    public boolean isZero();
    public boolean isInteiro();
    public BigDecimal emPeriodos(MathContext contexto); // numerador/denominador no contexto
    public int compareTo(Prazo outro);              // compara as frações reduzidas
    // equals/hashCode sobre a forma reduzida; toString "45/30" -> "3/2", inteiro -> "12"
}

public enum ConvencaoDias {
    MES_COMERCIAL_30(30), ANO_COMERCIAL_360(360), ANO_CIVIL_365(365), ANO_DIAS_UTEIS_252(252);
    public int getDiasPorPeriodo();
    public Prazo emDias(long dias);                 // Prazo.fracao(dias, diasPorPeriodo); dias em 0..100000
}
```

Mensagens: `"O prazo deve ter numerador entre 0 e 100000 e denominador entre 1 e 100000."`.

## 2. Juros

```java
public final class Juros {
    public static final Juros PADRAO;               // MathContext.DECIMAL128
    public static Juros com(MathContext precisaoIntermediaria); // precisão 1..90, modo != UNNECESSARY
    public MathContext getPrecisaoIntermediaria();

    // Fatores (BigDecimal arredondado ao contexto; taxa > -100%)
    public BigDecimal fatorSimples(Percentual taxa, Prazo prazo);      // 1 + i·p
    public BigDecimal fatorComposto(Percentual taxa, Prazo prazo);     // (1 + i)^p
    public Percentual taxaEquivalente(Percentual taxa, Prazo prazo);   // round((1 + i)^p - 1), <= min(precisão,38) dígitos, escala <= 40
    public BigDecimal fatorAcumulado(List<Percentual> taxas);          // Π(1 + i_k), 1..10000 itens
    public Percentual taxaAcumulada(List<Percentual> taxas);           // round(Π(1 + i_k) - 1)

    // Monetário genérico: preserva o subtipo; política retida no capital ou explícita
    public <T extends Dinheiro> T jurosSimples(T capital, Percentual taxa, Prazo prazo);
    public <T extends Dinheiro> T jurosSimples(T capital, Percentual taxa, Prazo prazo, MetodoArredondamento arredondamento);
    public <T extends Dinheiro> T montanteSimples(T capital, Percentual taxa, Prazo prazo);
    public <T extends Dinheiro> T montanteSimples(T capital, Percentual taxa, Prazo prazo, MetodoArredondamento arredondamento);
    public <T extends Dinheiro> T jurosCompostos(T capital, Percentual taxa, Prazo prazo);
    public <T extends Dinheiro> T jurosCompostos(T capital, Percentual taxa, Prazo prazo, MetodoArredondamento arredondamento);
    public <T extends Dinheiro> T montanteComposto(T capital, Percentual taxa, Prazo prazo);
    public <T extends Dinheiro> T montanteComposto(T capital, Percentual taxa, Prazo prazo, MetodoArredondamento arredondamento);
    public <T extends Dinheiro> T aplicarSerie(T capital, List<Percentual> taxas);     // devolve o MONTANTE
    public <T extends Dinheiro> T aplicarSerie(T capital, List<Percentual> taxas, MetodoArredondamento arredondamento);
    // equals/hashCode/toString sobre o MathContext
}
```

Regras:

- **Taxa efetiva**: `ef = round_ctx(fatorTrabalho - 1)` (composto), `round_ctx(i·a/b)` (simples) ou `round_ctx(Π(1 + i_k) - 1)` (série), na precisão do contexto; `fatorSimples = 1 + ef`; `fatorComposto = round_ctx(fatorTrabalho)`.
- **Monetário**: `juros* = round_monetário(capital · ef)` com um único arredondamento (`AritmeticaMonetaria`), `montante* = capital + juros*` (soma exata, `montante - capital == juros`). `capital` negativo preserva o sinal. `arredondamento` explícito é aplicado e retido no resultado; sem ele vale `capital.getArredondamento()`.
- **fatorComposto com `p = a/b` reduzido**: `y = 1 + i`; `b == 1` → `y^a` (`BigDecimal.pow(a, ctxTrabalho)`, `a == 0` → `1`); `b > 1` → `z = y^a` e raiz `b`-ésima de `z` por Newton-Raphson `x ← ((b - 1)·x + z / x^(b-1)) / b`, `ctxTrabalho = precisão + 10`, estimativa inicial por `StrictMath` (decomposição `10^floor(t) · 10^frac(t)`, `t = log10(z)/b`), `6` iterações fixas, arredondamento final ao contexto. `|log10(resultado)| > 180` → `IllegalArgumentException`.
- **taxaEquivalente**: converte `ef` com `Percentual.deFator`, após limitar a `min(precisão, 38)` dígitos significativos e, se a escala exceder `40`, a `40` casas com o `RoundingMode` do contexto.
- **Domínio**: `taxa.getFator() > -1` (`taxa > -100%`); `taxas` com `1..10000` itens e sem nulos; resultado monetário com até `38` dígitos significativos.

Mensagens estáticas: `"A taxa deve ser maior que -100%."`, `"A precisão intermediária deve estar entre 1 e 90 e o modo não pode ser UNNECESSARY."`, `"A série de taxas deve conter entre 1 e 10000 itens não nulos."`, `"O capital não pode ser nulo."`, `"O prazo não pode ser nulo."`, `"O fator resultante excede a ordem de grandeza suportada (10^-180 a 10^180)."`; política nula reaproveita `AritmeticaMonetaria.exigirArredondamento`.

## 3. Amortização

```java
@FunctionalInterface
public interface MotorAmortizacao<T extends Dinheiro> {
    CronogramaAmortizacao<T> gerar(T principal, Percentual taxaPorPeriodo, int quantidadeParcelas);
}

public enum SistemaAmortizacao {
    PRICE, SAC;
    public <T extends Dinheiro> CronogramaAmortizacao<T> gerar(T principal, Percentual taxaPorPeriodo, int quantidadeParcelas);
    public <T extends Dinheiro> MotorAmortizacao<T> motor();   // referência a gerar(...)
}

public final class ParcelaAmortizacao<T extends Dinheiro> {
    public static <T extends Dinheiro> ParcelaAmortizacao<T> de(int numero, T saldoInicial, T juros, T amortizacao);
    public int getNumero();
    public T getSaldoInicial();
    public T getJuros();
    public T getAmortizacao();
    public T getPrestacao();     // juros + amortizacao
    public T getSaldoFinal();    // saldoInicial - amortizacao
    // equals/hashCode/toString por valor
}

public final class CronogramaAmortizacao<T extends Dinheiro> {
    public static <T extends Dinheiro> CronogramaAmortizacao<T> de(T principal, Percentual taxaPorPeriodo, List<ParcelaAmortizacao<T>> parcelas);
    public T getPrincipal();
    public Percentual getTaxaPorPeriodo();
    public List<ParcelaAmortizacao<T>> getParcelas();   // imutável
    public int getQuantidadeParcelas();
    public T getTotalJuros();
    public T getTotalAmortizado();                      // == principal
    public T getTotalPago();                            // == principal + totalJuros
    // equals/hashCode/toString por valor
}
```

Invariantes validadas pelas fábricas:

- `ParcelaAmortizacao.de`: `numero >= 1`; argumentos não nulos e da mesma moeda; `saldoInicial >= 0`; `juros >= 0`; `0 <= amortizacao <= saldoInicial`.
- `CronogramaAmortizacao.de`: `principal > 0`; `taxaPorPeriodo >= 0%`; `1..1200` parcelas sem nulos; mesma moeda do principal; `numero` contíguo `1..n`; `saldoInicial_1 == principal`; `saldoInicial_k == saldoFinal_{k-1}`; `saldoFinal_n == 0`. A lista é copiada defensivamente. O `MetodoArredondamento` não integra a igualdade (igual a `Dinheiro.equals`).
- Quitação antecipada por arredondamento: quando o saldo zera antes da parcela `n`, as parcelas seguintes têm todos os campos zero. É o único caso em que `saldoInicial` pode ser `0` (`research.md` D7).

Geração nativa (`SistemaAmortizacao.gerar`): principal `> 0`, `taxaPorPeriodo >= 0%`, `1 <= n <= 1200`; resultado sempre aceito por `CronogramaAmortizacao.de`.

Mensagens estáticas: `"O principal deve ser positivo."`, `"A taxa por período não pode ser negativa."`, `"A quantidade de parcelas deve estar entre 1 e 1200."`, `"Os saldos do cronograma não são encadeados."`, `"A numeração das parcelas deve ser contígua a partir de 1."`, `"O saldo final do cronograma deve ser zero."`, `"A amortização deve estar entre zero e o saldo inicial."`, `"Os juros não podem ser negativos."`, `"Os valores da parcela devem ter a mesma moeda."`.

## 4. Kotlin (`io.github.brasil4j.kotlin.financas`, arquivo `JurosAmortizacao.kt`)

```kotlin
public fun <T : Dinheiro> T.jurosSimples(taxa: Percentual, prazo: Prazo, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.montanteSimples(taxa: Percentual, prazo: Prazo, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.jurosCompostos(taxa: Percentual, prazo: Prazo, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.montanteComposto(taxa: Percentual, prazo: Prazo, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.aplicarSerie(taxas: List<Percentual>, juros: Juros = Juros.PADRAO): T
public fun Percentual.equivalente(prazo: Prazo, juros: Juros = Juros.PADRAO): Percentual
public fun List<Percentual>.acumulada(juros: Juros = Juros.PADRAO): Percentual
public fun <T : Dinheiro> T.amortizar(sistema: SistemaAmortizacao, taxaPorPeriodo: Percentual, parcelas: Int): CronogramaAmortizacao<T>
public val Int.periodos: Prazo
public infix fun Long.diasEm(convencao: ConvencaoDias): Prazo
```

Todas apenas delegam ao núcleo (`KA-1`), sem `data class` (`KA-5`), com KDoc e visibilidade explícita (`KA-4`, `KA-13`). Extensões não sombreiam membros Java (`KA-11`): os nomes não existem em `Dinheiro`/`Percentual`.

## 5. Compatibilidade

- **Binária e fonte**: aditiva (`JA-10`); nenhum tipo publicado muda. japicmp contra `v0.2.0` sem incompatibilidade.
- **Comportamental**: nenhum comportamento existente muda.
- **Visibilidade**: tipos auxiliares (`PotenciaFracionaria`, `MotorPrice`, `MotorSac`, `ConstrutorCronograma`, `OperacoesTipadas`) são pacote-privados (`JA-1`); `ArchitectureTest` permanece verde (`financas` só depende do JDK).
