package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/**
 * Motor imutável e configurável de juros simples e compostos, taxas proporcional e equivalente e séries de taxas
 * (Spec 013, F-25, {@code CONVENCAO_TECNICA}).
 *
 * <p><b>Arredondamento correto.</b> Cada fator e cada taxa é o valor real exato arredondado <b>uma única vez</b> no
 * {@link java.math.RoundingMode} do contexto, em todos os modos (inclusive empates e casos exatos), sem {@code double}
 * no resultado: o resultado é uma função matemática da entrada e, por isso, é idêntico em qualquer JVM. Os fatores
 * ({@code BigDecimal}) saem com {@code P} dígitos significativos do contexto; as taxas ({@link Percentual}) saem com
 * {@code min(P, 38)} dígitos significativos limitados à escala {@code 40}. Taxas abaixo da resolução de
 * {@link Percentual} ({@code 10^-40}) são arredondadas no modo do contexto.
 *
 * <p><b>Monetário.</b> As operações monetárias são <i>definidas</i> pela taxa do prazo publicada:
 * {@code jurosCompostos(c, i, p) ≡ taxaEquivalente(i, p).aplicarSobre(c)} e
 * {@code montanteComposto(c, i, p) ≡ taxaEquivalente(i, p).acrescentarEm(c)}; o mesmo vale para os juros simples
 * ({@link #taxaProporcional}) e para a série ({@link #taxaAcumulada}). Logo {@code montante - capital == juros}, com um
 * único arredondamento monetário, e o subtipo de {@link Dinheiro} é preservado. Sem política explícita, vale a política
 * retida no capital; com política explícita, ela é aplicada e retida.
 *
 * <p><b>Padrões seguros substituíveis</b> ({@link RegraDominio}, aplicadas antes do cálculo):
 * <ul>
 *   <li>{@link #REGRA_PRAZO_PADRAO}: forma reduzida com numerador até {@code 36600} ({@code 100} anos de {@code 366}
 *       dias) e denominador até {@code 1000}, que limita o pior caso do caminho exato a cerca de {@code 0,9 s}
 *       (entradas adversárias). Ampliá-la por {@link #comRegraPrazo} aumenta esse custo: denominador {@code 10000}
 *       cerca de {@code 0,4 s} e {@code 100000} cerca de {@code 10 s}; numerador {@code 100000} cerca de
 *       {@code 5 s} (research D2), até o teto estrutural de {@link Prazo}.</li>
 *   <li>{@link #REGRA_FATOR_SIMPLES_PADRAO}: fator simples {@code > 0}, o que garante montante simples {@code >= 0}
 *       para capital {@code > 0}; substituível por {@link #comRegraFatorSimples}.</li>
 * </ul>
 * A mensagem de rejeição de uma regra é usada como está; uma regra que devolve {@code Optional} nulo falha com
 * {@link IllegalArgumentException} estática; exceções da regra propagam sem alteração.
 *
 * <p><b>Domínio fixo.</b> Taxa {@code > -100%}; fator composto em {@code 10^-180..10^180} (inclusive, decidido em
 * decimal); série com {@code 1..10000} taxas; resultado monetário com até {@code 38} dígitos. Fórmulas próprias do
 * consumidor usam {@link CalculadoraFinanceira}.
 */
public final class Juros {
    private static final BigDecimal MENOS_UM = BigDecimal.ONE.negate();
    private static final long NUMERADOR_PADRAO = 36_600L;
    private static final long DENOMINADOR_PADRAO = 1_000L;
    private static final int ITENS_MAXIMOS_SERIE = 10_000;
    private static final int DIGITOS_GUARDA_SERIE = 20;
    private static final String MENSAGEM_SERIE_NULA = "A série de taxas não pode ser nula nem conter itens nulos.";

    /**
     * Regra de prazo padrão: na forma reduzida, numerador até {@code 36600} e denominador até {@code 1000}. Rejeita com
     * {@code "O prazo excede os limites de cálculo (numerador até 36600 e denominador até 1000)."}.
     */
    public static final RegraDominio<Prazo> REGRA_PRAZO_PADRAO = RegraDominio.de(
            prazo -> prazo.getNumerador() <= NUMERADOR_PADRAO && prazo.getDenominador() <= DENOMINADOR_PADRAO,
            "O prazo excede os limites de cálculo (numerador até 36600 e denominador até 1000).");

    /** Regra padrão do fator simples arredondado: {@code > 0}. Rejeita com {@code "O fator de juros simples deve ser positivo."}. */
    public static final RegraDominio<BigDecimal> REGRA_FATOR_SIMPLES_PADRAO =
            RegraDominio.de(fator -> fator.signum() > 0, "O fator de juros simples deve ser positivo.");

    /** Configuração padrão: {@link MathContext#DECIMAL128} e as regras padrão. */
    public static final Juros PADRAO =
            new Juros(MathContext.DECIMAL128, REGRA_PRAZO_PADRAO, REGRA_FATOR_SIMPLES_PADRAO);

    private final MathContext contexto;
    private final RegraDominio<? super Prazo> regraPrazo;
    private final RegraDominio<? super BigDecimal> regraFatorSimples;

    private Juros(MathContext contexto, RegraDominio<? super Prazo> regraPrazo,
            RegraDominio<? super BigDecimal> regraFatorSimples) {
        this.contexto = contexto;
        this.regraPrazo = regraPrazo;
        this.regraFatorSimples = regraFatorSimples;
    }

    /**
     * Atalho para {@code PADRAO.comPrecisaoIntermediaria(precisaoIntermediaria)}.
     *
     * @param precisaoIntermediaria contexto com precisão em {@code 1..90} e modo diferente de
     *     {@link java.math.RoundingMode#UNNECESSARY}
     * @return configuração com o contexto informado e as regras padrão
     * @throws NullPointerException se o contexto for nulo
     * @throws IllegalArgumentException se o contexto violar os limites
     */
    public static Juros com(MathContext precisaoIntermediaria) {
        return PADRAO.comPrecisaoIntermediaria(precisaoIntermediaria);
    }

    /**
     * Devolve uma configuração com outro contexto, mantendo as regras desta.
     *
     * @param precisaoIntermediaria contexto com precisão em {@code 1..90} e modo diferente de
     *     {@link java.math.RoundingMode#UNNECESSARY} (mesmas mensagens de {@link CalculadoraFinanceira})
     * @return configuração imutável ({@code this} se o contexto for igual)
     * @throws NullPointerException se o contexto for nulo
     * @throws IllegalArgumentException se o contexto violar os limites
     */
    public Juros comPrecisaoIntermediaria(MathContext precisaoIntermediaria) {
        ValidacaoContexto.exigirValido(precisaoIntermediaria);
        return contexto.equals(precisaoIntermediaria)
                ? this
                : new Juros(precisaoIntermediaria, regraPrazo, regraFatorSimples);
    }

    /**
     * Devolve uma configuração com outra regra de prazo, aplicada à forma reduzida antes de qualquer cálculo que
     * receba {@link Prazo}. Ampliar o padrão aumenta o custo de pior caso (ver a descrição da classe).
     *
     * @param regra regra de prazo do consumidor
     * @return configuração imutável
     * @throws NullPointerException se {@code regra} for nula
     */
    public Juros comRegraPrazo(RegraDominio<? super Prazo> regra) {
        return new Juros(contexto, exigirRegra(regra), regraFatorSimples);
    }

    /**
     * Devolve uma configuração com outra regra do fator simples, aplicada ao fator simples arredondado por
     * {@link #fatorSimples}, {@link #taxaProporcional}, {@code jurosSimples} e {@code montanteSimples}.
     *
     * @param regra regra do fator simples do consumidor (por exemplo, {@link RegraDominio#aceitarTudo()})
     * @return configuração imutável
     * @throws NullPointerException se {@code regra} for nula
     */
    public Juros comRegraFatorSimples(RegraDominio<? super BigDecimal> regra) {
        return new Juros(contexto, regraPrazo, exigirRegra(regra));
    }

    private static <R> R exigirRegra(R regra) {
        return Objects.requireNonNull(regra, "A regra de domínio não pode ser nula.");
    }

    /**
     * Retorna o contexto intermediário desta configuração.
     *
     * @return contexto ({@link MathContext#DECIMAL128} no padrão)
     */
    public MathContext getPrecisaoIntermediaria() {
        return contexto;
    }

    /**
     * Fator de juros simples {@code (b + i·a)/b} para o prazo {@code a/b}, arredondado uma vez no contexto e
     * submetido à regra do fator simples.
     *
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @return fator em texto plano, sem zeros supérfluos
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se a taxa, o prazo ou o fator forem rejeitados
     */
    public BigDecimal fatorSimples(Percentual taxa, Prazo prazo) {
        exigirEntrada(taxa, prazo);
        return fatorSimplesValidado(taxa, prazo);
    }

    /**
     * Fator de juros compostos {@code (1 + i)^(a/b)}, corretamente arredondado no contexto.
     *
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @return fator em texto plano, sem zeros supérfluos
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se a taxa ou o prazo forem rejeitados ou o fator sair de
     *     {@code 10^-180..10^180}
     */
    public BigDecimal fatorComposto(Percentual taxa, Prazo prazo) {
        exigirEntrada(taxa, prazo);
        return AritmeticaMonetaria.normalizarDecimalPlano(PotenciaFracionaria.PADRAO.arredondar(
                taxa.getFatorAcrescimo(), prazo.getNumerador(), prazo.getDenominador(), BigDecimal.ZERO,
                ArredondamentoCorreto.Grade.contexto(contexto)));
    }

    /**
     * Taxa proporcional {@code i·a/b} (juros simples), arredondada uma vez no formato {@link Percentual}. O fator
     * simples é submetido antes à regra do fator simples.
     *
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @return taxa do prazo
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se a taxa, o prazo ou o fator forem rejeitados, ou se a taxa não couber em
     *     {@link Percentual}
     */
    public Percentual taxaProporcional(Percentual taxa, Prazo prazo) {
        exigirEntrada(taxa, prazo);
        fatorSimplesValidado(taxa, prazo);
        BigDecimal numerador = taxa.getFator().multiply(BigDecimal.valueOf(prazo.getNumerador()));
        return Percentual.deFator(dividirNoFormatoPercentual(numerador, BigDecimal.valueOf(prazo.getDenominador())));
    }

    /**
     * Taxa equivalente {@code (1 + i)^(a/b) - 1}, arredondada uma única vez no formato {@link Percentual}
     * ({@code 12%} ao ano em {@code 1/12} dá {@code 0.009488792934582974126355069193493956}).
     *
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @return taxa do prazo
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se a taxa ou o prazo forem rejeitados, o fator sair de
     *     {@code 10^-180..10^180} ou a taxa não couber em {@link Percentual}
     */
    public Percentual taxaEquivalente(Percentual taxa, Prazo prazo) {
        exigirEntrada(taxa, prazo);
        return Percentual.deFator(PotenciaFracionaria.PADRAO.arredondar(
                taxa.getFatorAcrescimo(), prazo.getNumerador(), prazo.getDenominador(), BigDecimal.ONE,
                ArredondamentoCorreto.Grade.percentual(contexto)));
    }

    /**
     * Fator acumulado {@code ∏(1 + i_k)}, arredondado uma vez no contexto.
     *
     * @param taxas série de {@code 1..10000} taxas, todas {@code > -100%}
     * @return fator acumulado em texto plano
     * @throws NullPointerException se a lista ou algum item for nulo
     * @throws IllegalArgumentException se a série for vazia, longa demais ou tiver taxa rejeitada, ou se o fator sair
     *     de {@code 10^-180..10^180}
     */
    public BigDecimal fatorAcumulado(List<Percentual> taxas) {
        return AritmeticaMonetaria.normalizarDecimalPlano(
                acumular(taxas, BigDecimal.ZERO, ArredondamentoCorreto.Grade.contexto(contexto)));
    }

    /**
     * Taxa acumulada {@code ∏(1 + i_k) - 1}, arredondada uma vez no formato {@link Percentual}.
     *
     * @param taxas série de {@code 1..10000} taxas, todas {@code > -100%}
     * @return taxa acumulada
     * @throws NullPointerException se a lista ou algum item for nulo
     * @throws IllegalArgumentException se a série for vazia, longa demais ou tiver taxa rejeitada, se o fator sair de
     *     {@code 10^-180..10^180} ou se a taxa não couber em {@link Percentual}
     */
    public Percentual taxaAcumulada(List<Percentual> taxas) {
        return Percentual.deFator(acumular(taxas, BigDecimal.ONE, ArredondamentoCorreto.Grade.percentual(contexto)));
    }

    /**
     * Juros simples {@code taxaProporcional(taxa, prazo).aplicarSobre(capital)}, com a política retida no capital.
     *
     * @param <T> subtipo monetário preservado
     * @param capital capital (pode ser negativo, por exemplo um estorno)
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @return juros do prazo
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se alguma regra ou limite rejeitar a entrada ou o resultado
     */
    public <T extends Dinheiro> T jurosSimples(T capital, Percentual taxa, Prazo prazo) {
        return jurosSimples(capital, taxa, prazo, exigirCapital(capital).getArredondamento());
    }

    /**
     * Juros simples com a política explícita, aplicada e retida.
     *
     * @param <T> subtipo monetário preservado
     * @param capital capital
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @param arredondamento política a aplicar e reter
     * @return juros do prazo
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se alguma regra ou limite rejeitar a entrada ou o resultado
     */
    public <T extends Dinheiro> T jurosSimples(
            T capital, Percentual taxa, Prazo prazo, MetodoArredondamento arredondamento) {
        exigirMonetario(capital, arredondamento);
        return taxaProporcional(taxa, prazo).aplicarSobre(capital, arredondamento);
    }

    /**
     * Montante simples {@code taxaProporcional(taxa, prazo).acrescentarEm(capital)}, com a política retida no capital.
     *
     * @param <T> subtipo monetário preservado
     * @param capital capital
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @return montante ({@code capital + juros})
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se alguma regra ou limite rejeitar a entrada ou o resultado
     */
    public <T extends Dinheiro> T montanteSimples(T capital, Percentual taxa, Prazo prazo) {
        return montanteSimples(capital, taxa, prazo, exigirCapital(capital).getArredondamento());
    }

    /**
     * Montante simples com a política explícita, aplicada e retida.
     *
     * @param <T> subtipo monetário preservado
     * @param capital capital
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @param arredondamento política a aplicar e reter
     * @return montante ({@code capital + juros})
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se alguma regra ou limite rejeitar a entrada ou o resultado
     */
    public <T extends Dinheiro> T montanteSimples(
            T capital, Percentual taxa, Prazo prazo, MetodoArredondamento arredondamento) {
        exigirMonetario(capital, arredondamento);
        return taxaProporcional(taxa, prazo).acrescentarEm(capital, arredondamento);
    }

    /**
     * Juros compostos {@code taxaEquivalente(taxa, prazo).aplicarSobre(capital)}, com a política retida no capital.
     *
     * @param <T> subtipo monetário preservado
     * @param capital capital
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @return juros do prazo
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se alguma regra ou limite rejeitar a entrada ou o resultado
     */
    public <T extends Dinheiro> T jurosCompostos(T capital, Percentual taxa, Prazo prazo) {
        return jurosCompostos(capital, taxa, prazo, exigirCapital(capital).getArredondamento());
    }

    /**
     * Juros compostos com a política explícita, aplicada e retida.
     *
     * @param <T> subtipo monetário preservado
     * @param capital capital
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @param arredondamento política a aplicar e reter
     * @return juros do prazo
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se alguma regra ou limite rejeitar a entrada ou o resultado
     */
    public <T extends Dinheiro> T jurosCompostos(
            T capital, Percentual taxa, Prazo prazo, MetodoArredondamento arredondamento) {
        exigirMonetario(capital, arredondamento);
        return taxaEquivalente(taxa, prazo).aplicarSobre(capital, arredondamento);
    }

    /**
     * Montante composto {@code taxaEquivalente(taxa, prazo).acrescentarEm(capital)}, com a política retida no capital.
     *
     * @param <T> subtipo monetário preservado
     * @param capital capital
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @return montante ({@code capital + juros})
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se alguma regra ou limite rejeitar a entrada ou o resultado
     */
    public <T extends Dinheiro> T montanteComposto(T capital, Percentual taxa, Prazo prazo) {
        return montanteComposto(capital, taxa, prazo, exigirCapital(capital).getArredondamento());
    }

    /**
     * Montante composto com a política explícita, aplicada e retida.
     *
     * @param <T> subtipo monetário preservado
     * @param capital capital
     * @param taxa taxa por período, {@code > -100%}
     * @param prazo prazo em períodos da taxa
     * @param arredondamento política a aplicar e reter
     * @return montante ({@code capital + juros})
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se alguma regra ou limite rejeitar a entrada ou o resultado
     */
    public <T extends Dinheiro> T montanteComposto(
            T capital, Percentual taxa, Prazo prazo, MetodoArredondamento arredondamento) {
        exigirMonetario(capital, arredondamento);
        return taxaEquivalente(taxa, prazo).acrescentarEm(capital, arredondamento);
    }

    /**
     * Montante da série: {@code taxaAcumulada(taxas).acrescentarEm(capital)}, com a política retida no capital.
     *
     * @param <T> subtipo monetário preservado
     * @param capital capital
     * @param taxas série de {@code 1..10000} taxas
     * @return montante ({@code capital + juros})
     * @throws NullPointerException se algum argumento ou item for nulo
     * @throws IllegalArgumentException se a série ou o resultado forem rejeitados
     */
    public <T extends Dinheiro> T aplicarSerie(T capital, List<Percentual> taxas) {
        return aplicarSerie(capital, taxas, exigirCapital(capital).getArredondamento());
    }

    /**
     * Montante da série com a política explícita, aplicada e retida.
     *
     * @param <T> subtipo monetário preservado
     * @param capital capital
     * @param taxas série de {@code 1..10000} taxas
     * @param arredondamento política a aplicar e reter
     * @return montante ({@code capital + juros})
     * @throws NullPointerException se algum argumento ou item for nulo
     * @throws IllegalArgumentException se a série ou o resultado forem rejeitados
     */
    public <T extends Dinheiro> T aplicarSerie(T capital, List<Percentual> taxas, MetodoArredondamento arredondamento) {
        exigirMonetario(capital, arredondamento);
        return taxaAcumulada(taxas).acrescentarEm(capital, arredondamento);
    }

    private BigDecimal acumular(List<Percentual> taxas, BigDecimal deslocamento, ArredondamentoCorreto.Grade grade) {
        ProdutoFatores produto = new ProdutoFatores(fatoresDaSerie(taxas));
        produto.exigirMagnitude();
        return ArredondamentoCorreto.arredondar(produto, deslocamento, grade, grade.getPrecisao() + DIGITOS_GUARDA_SERIE);
    }

    private static BigDecimal[] fatoresDaSerie(List<Percentual> taxas) {
        Objects.requireNonNull(taxas, MENSAGEM_SERIE_NULA);
        if (taxas.isEmpty() || taxas.size() > ITENS_MAXIMOS_SERIE) {
            throw new IllegalArgumentException("A série de taxas deve conter entre 1 e 10000 itens.");
        }
        Object[] copia = taxas.toArray();
        BigDecimal[] fatores = new BigDecimal[copia.length];
        for (int k = 0; k < copia.length; k++) {
            Percentual taxa = (Percentual) Objects.requireNonNull(copia[k], MENSAGEM_SERIE_NULA);
            exigirTaxa(taxa);
            fatores[k] = taxa.getFatorAcrescimo();
        }
        return fatores;
    }

    private BigDecimal fatorSimplesValidado(Percentual taxa, Prazo prazo) {
        BigDecimal b = BigDecimal.valueOf(prazo.getDenominador());
        BigDecimal exato = b.add(taxa.getFator().multiply(BigDecimal.valueOf(prazo.getNumerador())));
        BigDecimal fator = AritmeticaMonetaria.normalizarDecimalPlano(exato.divide(b, contexto));
        AplicacaoRegra.exigir(regraFatorSimples, fator, "A regra do fator simples devolveu um resultado nulo.");
        return fator;
    }

    /** {@code numerador/denominador} arredondado uma única vez no formato {@link Percentual} (research D5). */
    private BigDecimal dividirNoFormatoPercentual(BigDecimal numerador, BigDecimal denominador) {
        if (numerador.signum() == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal truncado = numerador.divide(denominador, new MathContext(5, RoundingMode.DOWN));
        int expoente = truncado.precision() - truncado.scale() - 1;
        int digitos = Math.min(contexto.getPrecision(), LimitesMonetarios.PRECISAO_MAXIMA);
        int escala = Math.min(LimitesMonetarios.ESCALA_MAXIMA_PERCENTUAL, digitos - 1 - expoente);
        return numerador.divide(denominador, escala, contexto.getRoundingMode());
    }

    private void exigirEntrada(Percentual taxa, Prazo prazo) {
        exigirTaxa(taxa);
        Objects.requireNonNull(prazo, "O prazo não pode ser nulo.");
        AplicacaoRegra.exigir(regraPrazo, prazo, "A regra de prazo devolveu um resultado nulo.");
    }

    private static void exigirTaxa(Percentual taxa) {
        Objects.requireNonNull(taxa, "A taxa não pode ser nula.");
        if (taxa.getFator().compareTo(MENOS_UM) <= 0) {
            throw new IllegalArgumentException("A taxa deve ser maior que -100%.");
        }
    }

    private static <T extends Dinheiro> T exigirCapital(T capital) {
        return Objects.requireNonNull(capital, "O capital não pode ser nulo.");
    }

    private static void exigirMonetario(Dinheiro capital, MetodoArredondamento arredondamento) {
        exigirCapital(capital);
        AritmeticaMonetaria.exigirArredondamento(arredondamento);
    }

    /** Igualdade pelo contexto e pela identidade ({@code equals}) das regras configuradas. */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Juros)) {
            return false;
        }
        Juros j = (Juros) outro;
        return contexto.equals(j.contexto) && regraPrazo.equals(j.regraPrazo)
                && regraFatorSimples.equals(j.regraFatorSimples);
    }

    /** {@inheritDoc} */
    @Override
    public int hashCode() {
        return Objects.hash(contexto, regraPrazo, regraFatorSimples);
    }

    /**
     * Retorna o contexto configurado, sem dados de entrada (por exemplo,
     * {@code "Juros[precisao=precision=34 roundingMode=HALF_EVEN]"}).
     *
     * @return texto diagnóstico
     */
    @Override
    public String toString() {
        return "Juros[precisao=" + contexto + "]";
    }
}
