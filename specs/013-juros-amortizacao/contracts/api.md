# Contrato público · Spec 013 (`io.github.brasil4j.financas`)

Os tipos das seções 2 a 4 são novos; `RegraDominio` (seção 1) já existe desde a Spec 015 e é reusada sem alteração. A mudança é aditiva sobre a última tag de release (`v0.2.0`).
- **Falhas e nulos**: toda falha de domínio com argumento não nulo é `IllegalArgumentException` com mensagem estática em PT-BR, sem eco de entrada (`V.4`, `JA-6`). Argumento nulo, inclusive item nulo de lista, lança `NullPointerException` via `Objects.requireNonNull` com mensagem estática (`JA-5`, `FR-009`; política do pacote após a Spec 015).
- **Nomes da API existente**: seguem a API pós-015 em `develop` (`ab25b44`): `Moeda.de`/`deIso`/`deJdk`, `MetodoArredondamento.deModoJdk`, `Dinheiro` com igualdade por `(código, casas)` e valor, `PoliticaResiduo.PRIMEIRAS_PARCELAS` como `CriterioResiduo`, `LimitesMonetarios.PRECISAO_MAXIMA` (`38`) e `ESCALA_MAXIMA_PERCENTUAL` (`40`).
- **Forma dos tipos**: são `final` e imutáveis, sem construtores públicos (`JA-2`, `JA-3`).
- **Regras de domínio**: todo limite ou rejeição de domínio é uma `RegraDominio` padrão substituível (`research.md` D17).
- **Dependências**: nenhuma dependência de tipos da Spec 012.

## 1. Regra de domínio (existente, Spec 015)

```java
@FunctionalInterface
public interface RegraDominio<T> {
    Optional<String> verificar(T valor);                       // vazio = aceito; presente = mensagem estática
    static <T> RegraDominio<T> de(Predicate<? super T> condicao, String mensagemRejeicao);
    static <T> RegraDominio<T> aceitarTudo();
    default RegraDominio<T> e(RegraDominio<? super T> proxima); // primeira rejeição vence
}
```

- **Contrato**: a mensagem devolvida é usada como mensagem de uma `IllegalArgumentException` lançada por quem aplica a regra. Ela deve ser estática e não conter a entrada (`V.4`), e isso é responsabilidade de quem cria a regra. Exceções lançadas pela regra propagam sem alteração.
- **Nulos** (`NullPointerException`): `de` exige argumentos não nulos (`"A condição da regra não pode ser nula."`, `"A mensagem de rejeição não pode ser nula."`), e `e` exige `proxima` não nula (`"A regra seguinte não pode ser nula."`).
- **`default` justificado (`JA-11`)**: `e` é a composição canônica do contrato, sem estado, como em `ValidationRule.and` da Spec 010.
- **Aplicação pelo núcleo** (`AplicacaoRegra`, Spec 015): a rejeição vira `IllegalArgumentException` com a mensagem da regra, usada como está; um `Optional` nulo devolvido pela regra vira `IllegalArgumentException` estática: `"A regra de prazo devolveu um resultado nulo."`, `"A regra do fator simples devolveu um resultado nulo."` e `"A regra da primeira parcela devolveu um resultado nulo."`.

## 2. Prazo e convenções

```java
public final class Prazo implements Comparable<Prazo> {
    public static final Prazo ZERO;                 // 0/1
    public static final Prazo UM_PERIODO;           // 1/1
    public static Prazo periodos(long quantidade);  // quantidade/1, 0..1000000
    public static Prazo fracao(long numerador, long denominador); // 0..1000000 / 1..100000, reduzido por MDC
    public long getNumerador();
    public long getDenominador();
    public boolean isZero();
    public boolean isInteiro();
    public int compareTo(Prazo outro);              // compara as frações reduzidas
    // equals/hashCode sobre a forma reduzida; toString "45/30" -> "3/2", inteiro -> "12"
}

public enum ConvencaoDias {
    MES_COMERCIAL_30(30), ANO_COMERCIAL_360(360), ANO_CIVIL_365(365), ANO_DIAS_UTEIS_252(252);
    public int getDiasPorPeriodo();
    public Prazo emDias(long dias);                 // Prazo.fracao(dias, diasPorPeriodo); dias em 0..1000000
}
```

- **Teto estrutural**: `"O prazo deve ter numerador entre 0 e 1000000 e denominador entre 1 e 100000."`. É o teto de representação; o limite de cálculo padrão fica em `Juros`, na seção 3.
- **Bases**: `ANO_CIVIL_365` é fixo inclusive em ano bissexto (`emDias(366)` → `366/365`). Contagem de dias úteis, feriados e ajustes de datas são do consumidor.
- **Removido**: `Prazo.emPeriodos(MathContext)` não faz parte do contrato (`research.md` D2).

## 3. Juros

```java
public final class Juros {
    public static final RegraDominio<Prazo> REGRA_PRAZO_PADRAO;           // numerador <= 36600, denominador <= 1000 (forma reduzida)
    public static final RegraDominio<BigDecimal> REGRA_FATOR_SIMPLES_PADRAO; // fator simples > 0
    public static final Juros PADRAO;               // DECIMAL128 + regras padrão
    public static Juros com(MathContext precisaoIntermediaria); // = PADRAO.comPrecisaoIntermediaria(...)
    public Juros comPrecisaoIntermediaria(MathContext precisaoIntermediaria); // precisão 1..90, modo != UNNECESSARY
    public Juros comRegraPrazo(RegraDominio<? super Prazo> regra);
    public Juros comRegraFatorSimples(RegraDominio<? super BigDecimal> regra);
    public MathContext getPrecisaoIntermediaria();

    // Fatores e taxas (arredondamento correto, um único arredondamento; taxa > -100%)
    public BigDecimal fatorSimples(Percentual taxa, Prazo prazo);      // arred_ctx((b + i·a)/b), submetido à regra de fator simples
    public BigDecimal fatorComposto(Percentual taxa, Prazo prazo);     // arred_ctx((1 + i)^(a/b))
    public Percentual taxaProporcional(Percentual taxa, Prazo prazo);  // arred_pct(i·a/b)
    public Percentual taxaEquivalente(Percentual taxa, Prazo prazo);   // arred_pct((1 + i)^(a/b) - 1)
    public BigDecimal fatorAcumulado(List<Percentual> taxas);          // arred_ctx(Π(1 + i_k)), 1..10000 itens
    public Percentual taxaAcumulada(List<Percentual> taxas);           // arred_pct(Π(1 + i_k) - 1)

    // Monetário genérico: preserva o subtipo; política retida no capital ou explícita (aplicada e retida)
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
    // equals/hashCode sobre MathContext e regras (identidade); toString sem dados de entrada
}
```

Regras:

- **Arredondamento correto (`research.md` D3)**: cada fator ou taxa é o valor real exato arredondado **uma vez**, no `RoundingMode` do contexto, em todos os modos, inclusive empates e casos exatos.
  - `arred_ctx` arredonda a `P` dígitos (`BigDecimal.round`).
  - `arred_pct` arredonda a `min(P, 38)` dígitos com escala `<= 40` e converte com `Percentual.deFator`.
  - Uma taxa que não cabe em `Percentual` (`|taxa| >= 10^38`) lança a mensagem publicada de `Percentual`.
  - Os resultados são idênticos em JDK 8 e 21 por construção.
- **Monetário (`D4`, decisão do mantenedor)**: `jurosX(c, ...) ≡ taxaX(...).aplicarSobre(c, pol)` e `montanteX(c, ...) ≡ taxaX(...).acrescentarEm(c, pol)`, em que `X` ∈ {simples → `taxaProporcional`, compostos → `taxaEquivalente`, série → `taxaAcumulada`}. Daí seguem `montante - capital == juros` e um único arredondamento monetário.
  - **Limite documentado**: taxas abaixo de `10^-40` arredondam no modo do contexto. Com `10^-40` e `p = 1/1000`, os juros sobre `R$ 1.00` com `TETO` são `R$ 0.00` em `PADRAO` e `R$ 0.01` com `MathContext(34, CEILING)`.
- **Regras configuráveis (`D17`)**:
  - Todo método que recebe `Prazo` aplica `regraPrazo` antes de calcular. O padrão rejeita com `"O prazo excede os limites de cálculo (numerador até 36600 e denominador até 1000)."`.
  - `fatorSimples`, `taxaProporcional`, `jurosSimples` e `montanteSimples` aplicam `regraFatorSimples` ao fator simples arredondado. O padrão rejeita `<= 0` com `"O fator de juros simples deve ser positivo."`, o que garante montante `>= 0` para capital `> 0`.
  - Ampliar a regra de prazo aumenta o custo do pior caso, conforme `research.md` D2.
- **Domínio fixo (não configurável)**:
  - `taxa.getFator() > -1`.
  - `taxas` com `1..10000` itens (`IllegalArgumentException`); lista ou item nulo → `NullPointerException`.
  - Fator composto em `10^-180..10^180` (inclusive, decidido em decimal), senão `"O fator resultante excede a ordem de grandeza suportada (10^-180 a 10^180)."`.
  - Resultado monetário com até `38` dígitos (mensagem de `AritmeticaMonetaria`).
- **Mensagens estáticas**:
  - `"A taxa deve ser maior que -100%."`
  - `IllegalArgumentException`: `"A série de taxas deve conter entre 1 e 10000 itens."`
  - `NullPointerException`: `"O capital não pode ser nulo."`, `"O prazo não pode ser nulo."`, `"A taxa não pode ser nula."`, `"A série de taxas não pode ser nula nem conter itens nulos."`, `"A regra de domínio não pode ser nula."`, `"A política de arredondamento não pode ser nula."`
  - Contexto: as mensagens de `CalculadoraFinanceira` (nulo → `NullPointerException` após a Spec 015) (`"O MathContext intermediário não pode ser nulo."`, `"A precisão do MathContext intermediário deve estar entre 1 e 90 dígitos."`, `"RoundingMode.UNNECESSARY não é permitido no MathContext intermediário."`), via o auxiliar compartilhado `ValidacaoContexto`.
- **Extensão de cálculo**: não há Strategy de algoritmo (YAGNI, `D17`). Fórmulas próprias usam `CalculadoraFinanceira` (Spec 011).

## 4. Amortização

```java
@FunctionalInterface
public interface MotorAmortizacao<T extends Dinheiro> {
    CronogramaAmortizacao<T> gerar(T principal, Percentual taxaPorPeriodo, int quantidadeParcelas);
}

public enum SistemaAmortizacao {
    PRICE, SAC;
    public static final RegraDominio<ParcelaAmortizacao<?>> PRIMEIRA_PARCELA_AMORTIZA; // amortização > 0
    public static <T extends Dinheiro> MotorAmortizacao<T> price(RegraDominio<? super ParcelaAmortizacao<?>> regraPrimeiraParcela);
    public <T extends Dinheiro> CronogramaAmortizacao<T> gerar(T principal, Percentual taxaPorPeriodo, int quantidadeParcelas);
    public <T extends Dinheiro> MotorAmortizacao<T> motor();   // referência a gerar(...)
}

public final class ParcelaAmortizacao<T extends Dinheiro> {
    public static <T extends Dinheiro> ParcelaAmortizacao<T> de(int numero, T saldoInicial, T juros, T amortizacao);
    public int getNumero();
    public T getSaldoInicial();
    public T getJuros();
    public T getAmortizacao();
    public T getPrestacao();     // juros + amortizacao, calculado na fábrica
    public T getSaldoFinal();    // saldoInicial - amortizacao, calculado na fábrica
    // equals/hashCode/toString por valor
}

public final class CronogramaAmortizacao<T extends Dinheiro> {
    public static <T extends Dinheiro> CronogramaAmortizacao<T> de(T principal, Percentual taxaPorPeriodo, List<ParcelaAmortizacao<T>> parcelas);
    public T getPrincipal();
    public Percentual getTaxaPorPeriodo();
    public List<ParcelaAmortizacao<T>> getParcelas();   // imutável
    public int getQuantidadeParcelas();
    public T getTotalJuros();                           // calculados na fábrica
    public T getTotalAmortizado();                      // == principal
    public T getTotalPago();                            // == principal + totalJuros
    // equals/hashCode/toString por valor
}
```

**Invariantes universais**, validadas pelas fábricas e não substituíveis:

- `ParcelaAmortizacao.de`:
  - `numero >= 1`;
  - argumentos não nulos (`NullPointerException`) e da mesma moeda, com a moeda validada **antes** de qualquer soma: `"Os valores monetários devem ter a mesma moeda."` (mensagem própria da 013, porque `Dinheiro.exigirMesmaMoeda` ecoa os códigos, `V.4`);
  - `saldoInicial >= 0`, `juros >= 0` e `0 <= amortizacao <= saldoInicial`;
  - `prestacao` e `saldoFinal` com até `38` dígitos; eles retêm a política de `saldoInicial`.
- `CronogramaAmortizacao.de`:
  - `principal > 0`, `taxaPorPeriodo >= 0%`, `1..1200` parcelas (lista ou item nulo → `NullPointerException`), todas na moeda do principal;
  - `numero` contíguo `1..n`, `saldoInicial_1 == principal`, `saldoInicial_k == saldoFinal_{k-1}` e `saldoFinal_n == 0`;
  - totais calculados e validados (`38` dígitos) na construção, retendo a política do principal;
  - a lista é copiada defensivamente; o `MetodoArredondamento` não integra a igualdade.
- **Quitação antecipada**: quando o saldo zera antes da parcela `n`, as parcelas seguintes têm todos os campos zero. É o único caso em que `saldoInicial` pode ser `0`.

**Geração nativa** (`SistemaAmortizacao.gerar`, `price(regra)`):

- O domínio é validado **antes** de alocar ou iterar: argumentos não nulos (`NullPointerException`), principal `> 0`, `taxaPorPeriodo >= 0%` e `1 <= n <= 1200`.
- Os valores usam e retêm a política do principal.
- Prestação Price: racional exato, arredondado uma vez por `AritmeticaMonetaria.dividirExato`.
- Juros: `taxa.aplicarSobre(saldo)`.
- Taxa `0`: rateio `PRIMEIRAS_PARCELAS`, igual ao SAC.
- **Regra da primeira parcela (Price, `i > 0`, `n > 1`)**: aplicada à primeira parcela calculada antes das demais. Com a regra padrão `PRIMEIRA_PARCELA_AMORTIZA`, uma rejeição lança `"A prestação Price não amortiza o principal no primeiro período."`. Com regra substituta, a mensagem devolvida por ela.
- O resultado é sempre aceito por `CronogramaAmortizacao.de`.

**Mensagens estáticas**:

- `"O principal deve ser positivo."`
- `"A taxa por período não pode ser negativa."`
- `"A quantidade de parcelas deve estar entre 1 e 1200."`
- `"Os saldos do cronograma não são encadeados."`
- `"A numeração das parcelas deve ser contígua a partir de 1."`
- `"O saldo final do cronograma deve ser zero."`
- `"A amortização deve estar entre zero e o saldo inicial."`
- `"Os juros não podem ser negativos."`
- `"Os valores monetários devem ter a mesma moeda."`
- `"A prestação Price não amortiza o principal no primeiro período."`
- `"A regra de domínio não pode ser nula."`
- `"O número da parcela deve ser positivo."`
- `"O saldo inicial não pode ser negativo."`
- `NullPointerException`: `"O principal não pode ser nulo."`, `"A taxa por período não pode ser nula."`, `"O saldo inicial não pode ser nulo."`, `"Os juros não podem ser nulos."`, `"A amortização não pode ser nula."`, `"A lista de parcelas não pode ser nula nem conter itens nulos."`

## 5. Kotlin (`io.github.brasil4j.kotlin.financas`, arquivo `JurosAmortizacao.kt`)

```kotlin
public fun <T : Dinheiro> T.jurosSimples(taxa: Percentual, prazo: Prazo, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.jurosSimples(taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.montanteSimples(taxa: Percentual, prazo: Prazo, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.montanteSimples(taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.jurosCompostos(taxa: Percentual, prazo: Prazo, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.jurosCompostos(taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.montanteComposto(taxa: Percentual, prazo: Prazo, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.montanteComposto(taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.aplicarSerie(taxas: List<Percentual>, juros: Juros = Juros.PADRAO): T
public fun <T : Dinheiro> T.aplicarSerie(taxas: List<Percentual>, arredondamento: MetodoArredondamento, juros: Juros = Juros.PADRAO): T
public fun Percentual.equivalente(prazo: Prazo, juros: Juros = Juros.PADRAO): Percentual
public fun Percentual.proporcional(prazo: Prazo, juros: Juros = Juros.PADRAO): Percentual
public fun List<Percentual>.acumulada(juros: Juros = Juros.PADRAO): Percentual
public fun <T : Dinheiro> T.amortizar(sistema: SistemaAmortizacao, taxaPorPeriodo: Percentual, parcelas: Int): CronogramaAmortizacao<T>
public fun <T : Dinheiro> T.amortizar(motor: MotorAmortizacao<T>, taxaPorPeriodo: Percentual, parcelas: Int): CronogramaAmortizacao<T>
public val Int.periodos: Prazo
public infix fun Long.diasEm(convencao: ConvencaoDias): Prazo
```

- **Delegação**: todas as extensões apenas delegam ao núcleo (`KA-1`), sem `data class` (`KA-5`), com KDoc e visibilidade explícita (`KA-4`, `KA-13`).
- **Nomes**: as extensões não sombreiam membros Java (`KA-11`), porque esses nomes não existem em `Dinheiro`/`Percentual`.
- **Regras e motor**: as regras configuradas entram pelo `Juros` passado; o motor do consumidor, por conversão SAM de `MotorAmortizacao`, e a regra Price, por `SistemaAmortizacao.price(regra)`.
- **Evolução**: as assinaturas acima ficam congeladas; parâmetros novos entram só por sobrecarga nova (`KA-6`).

## 6. Compatibilidade

- **Binária e fonte**: aditiva (`JA-10`). Nenhum tipo publicado muda; japicmp contra a última tag de release (`v0.2.0`, confirmada no rebase sobre `ab25b44`, T005) sem incompatibilidade.
- **Comportamental**: nenhum comportamento existente muda. A extração de `ValidacaoContexto` preserva tipos e mensagens de `CalculadoraFinanceira`, com caracterização antes (`TQ-2`).
- **Visibilidade**: os tipos auxiliares (`PotenciaFracionaria`, `MotorPrice`, `MotorSac`, `ConstrutorCronograma`, `OperacoesTipadas`, `ValidacaoContexto`) são pacote-privados (`JA-1`). `ArchitectureTest` permanece verde: `financas` só depende do JDK e não depende de `identidade` (`AR-5`).
