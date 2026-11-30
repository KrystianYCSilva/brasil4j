package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Spec 013, T030: juros e montantes monetários definidos pela taxa do prazo publicada em {@link Percentual}
 * (research D4, D5, D9; F-25): {@code juros ≡ taxa.aplicarSobre(capital)} e {@code montante ≡ taxa.acrescentarEm(capital)}.
 */
class JurosMonetarioTest {
    private static final Percentual UM_PCT = Percentual.de("1");
    private static final Percentual DOZE_PCT = Percentual.de("12");
    private static final Juros J = Juros.PADRAO;
    private static final MetodoArredondamento CUSTOMIZADA = (v, casas) -> v.setScale(casas, RoundingMode.HALF_UP);

    static List<MetodoArredondamento> politicas() {
        return Arrays.asList(MetodoArredondamento.ABNT_NBR_5891, MetodoArredondamento.FINANCEIRO,
                MetodoArredondamento.TRUNCAMENTO, MetodoArredondamento.PARA_CIMA, MetodoArredondamento.TETO,
                MetodoArredondamento.PISO, MetodoArredondamento.deModoJdk(RoundingMode.HALF_DOWN), CUSTOMIZADA);
    }

    static Stream<Arguments> capitaisEPrazos() {
        Moeda jpy = Moeda.deIso("JPY", 0);
        Moeda kwd = Moeda.deIso("KWD", 3);
        List<Dinheiro> capitais = Arrays.asList(Real.de("1000.00"), Dolar.de("-2500.55"), Euro.de("0.07"),
                QuantiaMonetaria.de("123457", jpy), QuantiaMonetaria.de("999.999", kwd));
        List<Prazo> prazos = Arrays.asList(Prazo.ZERO, Prazo.UM_PERIODO, Prazo.periodos(12), Prazo.fracao(45, 30),
                Prazo.fracao(1, 252), Prazo.fracao(6, 73), Prazo.fracao(366, 365));
        return capitais.stream().flatMap(c -> prazos.stream().flatMap(p -> politicas().stream()
                .map(m -> Arguments.of(c.comArredondamento(m), p))));
    }

    @ParameterizedTest(name = "{0} em {1}")
    @MethodSource("capitaisEPrazos")
    <T extends Dinheiro> void jurosEMontanteSaoATaxaDoPrazoPublicadaAplicadaSobreOCapital(T capital, Prazo prazo) {
        Percentual equivalente = J.taxaEquivalente(UM_PCT, prazo);
        Percentual proporcional = J.taxaProporcional(UM_PCT, prazo);
        assertEquals(equivalente.aplicarSobre(capital), J.jurosCompostos(capital, UM_PCT, prazo));
        assertEquals(equivalente.acrescentarEm(capital), J.montanteComposto(capital, UM_PCT, prazo));
        assertEquals(proporcional.aplicarSobre(capital), J.jurosSimples(capital, UM_PCT, prazo));
        assertEquals(proporcional.acrescentarEm(capital), J.montanteSimples(capital, UM_PCT, prazo));
        T montante = J.montanteComposto(capital, UM_PCT, prazo);
        assertEquals(capital.getClass(), montante.getClass());
        assertSame(capital.getArredondamento(), montante.getArredondamento());
        assertEquals(J.jurosCompostos(capital, UM_PCT, prazo).getValor(),
                montante.getValor().subtract(capital.getValor()));
        assertEquals(J.jurosSimples(capital, UM_PCT, prazo).getValor(),
                J.montanteSimples(capital, UM_PCT, prazo).getValor().subtract(capital.getValor()));
    }

    @Test
    void vetoresDoCapitalDeMilReais() {
        Real capital = Real.de("1000.00");
        assertEquals(Real.de("1126.83"), J.montanteComposto(capital, UM_PCT, Prazo.periodos(12)));
        assertEquals(Real.de("126.83"), J.jurosCompostos(capital, UM_PCT, Prazo.periodos(12)));
        assertEquals(Real.de("1015.04"), J.montanteComposto(capital, UM_PCT, Prazo.fracao(45, 30)));
        assertEquals(Real.de("15.04"), J.jurosCompostos(capital, UM_PCT, Prazo.fracao(45, 30)));
        assertEquals(Real.de("1015.00"), J.montanteSimples(capital, UM_PCT, Prazo.fracao(45, 30)));
        assertEquals(Real.de("15.00"), J.jurosSimples(capital, UM_PCT, Prazo.fracao(45, 30)));
        assertEquals(Real.de("1028.74"), J.montanteComposto(capital, DOZE_PCT, ConvencaoDias.ANO_COMERCIAL_360.emDias(90)));
        assertEquals(Real.de("30.00"), J.jurosSimples(capital, DOZE_PCT, ConvencaoDias.ANO_COMERCIAL_360.emDias(90)));
        assertEquals(Real.de("1009.36"), J.montanteComposto(capital, DOZE_PCT, ConvencaoDias.ANO_CIVIL_365.emDias(30)));
        assertEquals(Real.de("9.86"), J.jurosSimples(capital, DOZE_PCT, ConvencaoDias.ANO_CIVIL_365.emDias(30)));
        assertEquals(Real.de("120.33"), J.jurosSimples(capital, DOZE_PCT, ConvencaoDias.ANO_CIVIL_365.emDias(366)));
    }

    @Test
    void politicaExplicitaEhAplicadaERetida() {
        Real capital = Real.de("1000.00");
        Real teto = J.jurosCompostos(capital, UM_PCT, Prazo.fracao(1, 3), MetodoArredondamento.TETO);
        Real piso = J.jurosCompostos(capital, UM_PCT, Prazo.fracao(1, 3), MetodoArredondamento.PISO);
        assertEquals(Real.de("3.33"), teto);
        assertEquals(Real.de("3.32"), piso);
        assertSame(MetodoArredondamento.TETO, teto.getArredondamento());
        Real montantePiso = J.montanteComposto(capital, UM_PCT, Prazo.fracao(1, 3), MetodoArredondamento.PISO);
        assertEquals(Real.de("1003.32"), montantePiso);
        assertSame(MetodoArredondamento.PISO, montantePiso.getArredondamento());
        assertEquals(Real.de("3.34"), J.jurosSimples(capital, UM_PCT, Prazo.fracao(1, 3), MetodoArredondamento.TETO));
        assertEquals(Real.de("1003.33"),
                J.montanteSimples(capital, UM_PCT, Prazo.fracao(1, 3), MetodoArredondamento.TRUNCAMENTO));
        assertSame(MetodoArredondamento.TRUNCAMENTO,
                J.montanteSimples(capital, UM_PCT, Prazo.fracao(1, 3), MetodoArredondamento.TRUNCAMENTO)
                        .getArredondamento());
        assertSame(CUSTOMIZADA, J.jurosSimples(capital, UM_PCT, Prazo.UM_PERIODO, CUSTOMIZADA).getArredondamento());
    }

    @Test
    void capitalNegativoEMontanteNaoNegativoParaCapitalPositivo() {
        assertEquals(Real.de("-1126.83"), J.montanteComposto(Real.de("-1000.00"), UM_PCT, Prazo.periodos(12)));
        assertEquals(Real.de("-126.83"), J.jurosCompostos(Real.de("-1000.00"), UM_PCT, Prazo.periodos(12)));
        Real quaseTudo = J.montanteComposto(Real.de("0.01"), Percentual.de("-99.99"), Prazo.periodos(3));
        assertEquals(Real.de("0.00"), quaseTudo);
        assertFalse(quaseTudo.isNegativo());
        assertFalse(J.montanteSimples(Real.de("0.01"), Percentual.de("-99.99"), Prazo.UM_PERIODO).isNegativo());
    }

    @Test
    void taxaAbaixoDaResolucaoDoPercentualArredondaNoModoDoContexto() {
        Real umReal = Real.de("1.00", MetodoArredondamento.TETO);
        Percentual minuscula = Percentual.deFator(new BigDecimal("1E-40"));
        assertEquals(Real.de("0.00"), J.jurosCompostos(umReal, minuscula, Prazo.fracao(1, 1000)));
        assertEquals(Real.de("0.01"), Juros.com(new MathContext(34, RoundingMode.CEILING))
                .jurosCompostos(umReal, minuscula, Prazo.fracao(1, 1000)));
    }

    @Test
    void resultadoAcimaDe38DigitosEhRejeitado() {
        Real enorme = Real.de("100000000000000000000000000000000000.00");
        IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class,
                () -> J.jurosCompostos(enorme, Percentual.de("1000"), Prazo.UM_PERIODO));
        assertEquals("O resultado monetário excede a precisão máxima suportada (38 dígitos).", erro.getMessage());
        assertThrowsExactly(IllegalArgumentException.class,
                () -> J.montanteSimples(enorme, Percentual.de("900"), Prazo.UM_PERIODO));
    }

    @Test
    void preservaOSubtipoDeQuantiaMonetaria() {
        QuantiaMonetaria ienes = QuantiaMonetaria.de("100000", Moeda.deIso("JPY", 0));
        QuantiaMonetaria montante = J.montanteComposto(ienes, UM_PCT, Prazo.periodos(3));
        assertInstanceOf(QuantiaMonetaria.class, montante);
        assertEquals(QuantiaMonetaria.de("103030", Moeda.deIso("JPY", 0)), montante);
        assertEquals(new BigDecimal("3030"), J.jurosCompostos(ienes, UM_PCT, Prazo.periodos(3)).getValor());
    }

    @Test
    void nulosLancamNullPointerExceptionComMensagemEstatica() {
        Real capital = Real.de("1.00");
        assertEquals("O capital não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> J.jurosCompostos((Real) null, UM_PCT, Prazo.UM_PERIODO)).getMessage());
        assertEquals("O capital não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> J.montanteSimples((Real) null, UM_PCT, Prazo.UM_PERIODO, MetodoArredondamento.TETO)).getMessage());
        for (java.util.function.Supplier<Object> semCapital : Arrays.<java.util.function.Supplier<Object>>asList(
                () -> J.jurosSimples((Real) null, UM_PCT, Prazo.UM_PERIODO, null),
                () -> J.jurosCompostos((Real) null, UM_PCT, Prazo.UM_PERIODO, null),
                () -> J.montanteComposto((Real) null, UM_PCT, Prazo.UM_PERIODO, null),
                () -> J.aplicarSerie((Real) null, java.util.Collections.singletonList(UM_PCT), null))) {
            assertEquals("O capital não pode ser nulo.",
                    assertThrowsExactly(NullPointerException.class, semCapital::get).getMessage());
        }
        assertEquals("A taxa não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> J.jurosSimples(capital, null, Prazo.UM_PERIODO)).getMessage());
        assertEquals("O prazo não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> J.montanteComposto(capital, UM_PCT, null)).getMessage());
        for (java.util.function.Supplier<Object> chamada : Arrays.<java.util.function.Supplier<Object>>asList(
                () -> J.jurosSimples(capital, UM_PCT, Prazo.UM_PERIODO, null),
                () -> J.montanteSimples(capital, UM_PCT, Prazo.UM_PERIODO, null),
                () -> J.jurosCompostos(capital, UM_PCT, Prazo.UM_PERIODO, null),
                () -> J.montanteComposto(capital, UM_PCT, Prazo.UM_PERIODO, null))) {
            assertEquals("A política de arredondamento não pode ser nula.",
                    assertThrowsExactly(NullPointerException.class, chamada::get).getMessage());
        }
    }
}
