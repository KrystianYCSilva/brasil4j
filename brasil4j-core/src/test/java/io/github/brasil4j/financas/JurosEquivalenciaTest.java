package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.github.brasil4j.financas.VetoresJuros.IDA_E_VOLTA_1365PCT_252;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_12PCT_1_12;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_12PCT_1_360;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_12PCT_1_365;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_12PCT_30_365;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_12PCT_366_365;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_12PCT_90_360;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_1365PCT_1_252;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_1PCT_12;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_1PCT_3_2;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_1PCT_3_2_CEILING;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_PROPORCIONAL_1PCT_1_3;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Spec 013, T033: taxas equivalente e proporcional no formato {@link Percentual}, um arredondamento (D4, D5, D9). */
class JurosEquivalenciaTest {
    private static final Percentual DOZE = Percentual.de("12");
    private static final String LIMITE_PERCENTUAL =
            "O fator percentual excede os limites suportados (precisão <= 38 e escala 0..40).";

    private static Percentual fator(String valor) {
        return Percentual.deFator(new BigDecimal(valor));
    }

    @Test
    void vetoresDaTaxaEquivalente() {
        assertEquals(fator(TAXA_12PCT_1_12), Juros.PADRAO.taxaEquivalente(DOZE, Prazo.fracao(1, 12)));
        assertEquals(fator(TAXA_1PCT_12), Juros.PADRAO.taxaEquivalente(Percentual.de("1"), Prazo.periodos(12)));
        assertEquals(fator(TAXA_1PCT_3_2), Juros.PADRAO.taxaEquivalente(Percentual.de("1"), Prazo.fracao(45, 30)));
        assertEquals(fator(TAXA_1PCT_3_2), Juros.com(new MathContext(34, RoundingMode.FLOOR))
                .taxaEquivalente(Percentual.de("1"), Prazo.fracao(3, 2)));
        assertEquals(fator(TAXA_1PCT_3_2_CEILING), Juros.com(new MathContext(34, RoundingMode.CEILING))
                .taxaEquivalente(Percentual.de("1"), Prazo.fracao(3, 2)));
        assertEquals("12.6825030131969720661201%",
                Juros.PADRAO.taxaEquivalente(Percentual.de("1"), Prazo.periodos(12)).toString());
    }

    @Test
    void basesDeContagem() {
        assertEquals(fator(TAXA_1365PCT_1_252),
                Juros.PADRAO.taxaEquivalente(Percentual.de("13.65"), ConvencaoDias.ANO_DIAS_UTEIS_252.emDias(1)));
        assertEquals(fator(TAXA_12PCT_90_360),
                Juros.PADRAO.taxaEquivalente(DOZE, ConvencaoDias.ANO_COMERCIAL_360.emDias(90)));
        assertEquals(fator(TAXA_12PCT_1_360),
                Juros.PADRAO.taxaEquivalente(DOZE, ConvencaoDias.ANO_COMERCIAL_360.emDias(1)));
        assertEquals(fator(TAXA_12PCT_30_365), Juros.PADRAO.taxaEquivalente(DOZE, ConvencaoDias.ANO_CIVIL_365.emDias(30)));
        assertEquals(fator(TAXA_12PCT_1_365), Juros.PADRAO.taxaEquivalente(DOZE, ConvencaoDias.ANO_CIVIL_365.emDias(1)));
        assertEquals(fator(TAXA_12PCT_366_365),
                Juros.PADRAO.taxaEquivalente(DOZE, ConvencaoDias.ANO_CIVIL_365.emDias(366)));
    }

    @Test
    void idaEVoltaDaBase252() {
        Percentual diaria = Juros.PADRAO.taxaEquivalente(Percentual.de("13.65"), Prazo.fracao(1, 252));
        BigDecimal volta = Juros.com(new MathContext(40, RoundingMode.HALF_EVEN)).fatorComposto(diaria, Prazo.periodos(252));
        assertEquals(new BigDecimal(IDA_E_VOLTA_1365PCT_252), volta);
        BigDecimal erroRelativo = volta.subtract(new BigDecimal("1.1365")).abs()
                .divide(new BigDecimal("1.1365"), MathContext.DECIMAL64);
        assertTrue(erroRelativo.compareTo(new BigDecimal("1E-32")) < 0);
    }

    @Test
    void taxaProporcionalEhORacionalNoFormatoPercentual() {
        assertEquals(Percentual.de("1.5"), Juros.PADRAO.taxaProporcional(Percentual.de("1"), Prazo.fracao(45, 30)));
        assertEquals(fator(TAXA_PROPORCIONAL_1PCT_1_3),
                Juros.PADRAO.taxaProporcional(Percentual.de("1"), Prazo.fracao(1, 3)));
        assertEquals(fator("0.003333333333333333333333333333333334"),
                Juros.com(new MathContext(34, RoundingMode.CEILING)).taxaProporcional(Percentual.de("1"), Prazo.fracao(1, 3)));
        assertEquals(Percentual.de("3"), Juros.PADRAO.taxaProporcional(DOZE, Prazo.fracao(1, 4)));
        assertEquals(Percentual.ZERO, Juros.PADRAO.taxaProporcional(Percentual.ZERO, Prazo.fracao(1, 4)));
        assertEquals(Percentual.ZERO, Juros.PADRAO.taxaProporcional(DOZE, Prazo.ZERO));
        assertEquals(Percentual.de("-4"), Juros.PADRAO.taxaProporcional(Percentual.de("-12"), Prazo.fracao(1, 3)));
    }

    @ParameterizedTest(name = "taxa proporcional 1%/3 com P = {0} em {1} -> {2}")
    @CsvSource({
        "1, HALF_EVEN, 0.003", "1, CEILING, 0.004", "2, FLOOR, 0.0033",
        "60, HALF_EVEN, 0.0033333333333333333333333333333333333333",
        "60, CEILING, 0.0033333333333333333333333333333333333334",
    })
    void escalaEPrecisaoDoFormatoPercentual(int precisao, RoundingMode modo, String esperado) {
        assertEquals(fator(esperado),
                Juros.com(new MathContext(precisao, modo)).taxaProporcional(Percentual.de("1"), Prazo.fracao(1, 3)));
    }

    @Test
    void precisaoAcimaDe38SoAfetaOsFatores() {
        Juros sessenta = Juros.com(new MathContext(60, RoundingMode.HALF_EVEN));
        Percentual taxa = sessenta.taxaEquivalente(DOZE, Prazo.fracao(1, 12));
        assertTrue(taxa.getFator().precision() <= 38);
        assertEquals(fator("0.0094887929345829741263550691934939563945"), taxa);
        assertEquals(60, sessenta.fatorComposto(DOZE, Prazo.fracao(1, 12)).precision());
        Percentual minima = Juros.PADRAO.taxaEquivalente(Percentual.deFator(new BigDecimal("1E-30")), Prazo.fracao(1, 1000));
        assertEquals(new BigDecimal("1E-33"), minima.getFator());
        assertEquals(new BigDecimal("1E-40"), Juros.PADRAO.taxaEquivalente(
                Percentual.deFator(new BigDecimal("1E-37")), Prazo.fracao(1, 1000)).getFator());
    }

    @Test
    void taxaForaDoFormatoPercentualUsaAMensagemDoPercentual() {
        Percentual enorme = Percentual.de("99999999999999999999999999999999999999");
        assertEquals(LIMITE_PERCENTUAL, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.taxaEquivalente(enorme, Prazo.periodos(2))).getMessage());
        assertEquals(LIMITE_PERCENTUAL, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.taxaProporcional(Percentual.deFator(new BigDecimal("1E+37")), Prazo.periodos(10)))
                .getMessage());
        assertEquals(LIMITE_PERCENTUAL, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.taxaAcumulada(java.util.Arrays.asList(enorme, enorme))).getMessage());
    }

    @Test
    void taxasNegativas() {
        assertEquals(Percentual.de("-10"), Juros.PADRAO.taxaEquivalente(Percentual.de("-19"), Prazo.fracao(1, 2)));
        assertEquals(Percentual.de("-75"), Juros.PADRAO.taxaEquivalente(Percentual.de("-50"), Prazo.periodos(2)));
        Percentual mensal = Juros.PADRAO.taxaEquivalente(Percentual.de("-12"), Prazo.fracao(1, 12));
        assertTrue(mensal.isNegativo());
        assertEquals(fator("-0.01059624103531900239747230098876898"), mensal);
    }
}
