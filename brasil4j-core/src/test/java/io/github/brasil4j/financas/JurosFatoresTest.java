package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static io.github.brasil4j.financas.VetoresJuros.FATOR_12PCT_1_12;
import static io.github.brasil4j.financas.VetoresJuros.FATOR_1PCT_12;
import static io.github.brasil4j.financas.VetoresJuros.FATOR_1PCT_3_2;
import static io.github.brasil4j.financas.VetoresJuros.FATOR_1PCT_3_2_CEILING;
import static io.github.brasil4j.financas.VetoresJuros.FATOR_SIMPLES_12PCT_30_365;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/** Spec 013, T026: fatores simples (racional exato) e compostos (arredondamento correto), F-25. */
class JurosFatoresTest {
    private static final Percentual UM_PCT = Percentual.de("1");

    private static BigDecimal d(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void fatorSimplesEhORacionalArredondadoUmaVez() {
        assertEquals(d("1.015"), Juros.PADRAO.fatorSimples(UM_PCT, Prazo.fracao(45, 30)));
        assertEquals(d("2"), Juros.com(new MathContext(1, RoundingMode.HALF_EVEN))
                .fatorSimples(Percentual.de("56"), Prazo.UM_PERIODO));
        assertEquals(d(FATOR_SIMPLES_12PCT_30_365),
                Juros.PADRAO.fatorSimples(Percentual.de("12"), ConvencaoDias.ANO_CIVIL_365.emDias(30)));
        assertEquals(d("1.12"), Juros.PADRAO.fatorSimples(Percentual.de("12"), Prazo.UM_PERIODO));
        assertEquals(d("1.003333333333333333333333333333333"), Juros.PADRAO.fatorSimples(UM_PCT, Prazo.fracao(1, 3)));
        assertEquals(d("1.003333333333333333333333333333334"),
                Juros.com(new MathContext(34, RoundingMode.CEILING)).fatorSimples(UM_PCT, Prazo.fracao(1, 3)));
        assertEquals(d("0.5"), Juros.PADRAO.fatorSimples(Percentual.de("-50"), Prazo.UM_PERIODO));
    }

    @Test
    void fatorCompostoEhCorretamenteArredondado() {
        assertEquals(d(FATOR_1PCT_12), Juros.PADRAO.fatorComposto(UM_PCT, Prazo.periodos(12)));
        assertEquals(d(FATOR_1PCT_3_2), Juros.PADRAO.fatorComposto(UM_PCT, Prazo.fracao(45, 30)));
        assertEquals(d(FATOR_1PCT_3_2),
                Juros.com(new MathContext(34, RoundingMode.FLOOR)).fatorComposto(UM_PCT, Prazo.fracao(3, 2)));
        assertEquals(d(FATOR_1PCT_3_2_CEILING),
                Juros.com(new MathContext(34, RoundingMode.CEILING)).fatorComposto(UM_PCT, Prazo.fracao(3, 2)));
        assertEquals(d(FATOR_12PCT_1_12), Juros.PADRAO.fatorComposto(Percentual.de("12"), Prazo.fracao(1, 12)));
        assertEquals(d("0.5"), Juros.PADRAO.fatorComposto(Percentual.de("-50"), Prazo.UM_PERIODO));
        assertEquals(d("0.9"), Juros.PADRAO.fatorComposto(Percentual.de("-19"), Prazo.fracao(1, 2)));
    }

    @Test
    void fatoresSaoTextoPlanoSemZerosSuperfluos() {
        assertEquals("1", Juros.PADRAO.fatorComposto(Percentual.de("21"), Prazo.ZERO).toPlainString());
        assertEquals(0, d("1E+180").compareTo(Juros.PADRAO.fatorComposto(Percentual.de("900"), Prazo.periodos(180))));
        assertEquals(0, Juros.PADRAO.fatorComposto(Percentual.de("900"), Prazo.periodos(180)).scale());
        assertEquals("1.1", Juros.PADRAO.fatorComposto(Percentual.de("21"), Prazo.fracao(1, 2)).toPlainString());
        assertEquals("1.1", Juros.PADRAO.fatorSimples(Percentual.de("20"), Prazo.fracao(1, 2)).toPlainString());
    }

    @Test
    void prazoZeroETaxaZeroDaoFatorUm() {
        assertEquals(BigDecimal.ONE, Juros.PADRAO.fatorComposto(Percentual.de("37"), Prazo.ZERO));
        assertEquals(BigDecimal.ONE, Juros.PADRAO.fatorComposto(Percentual.ZERO, Prazo.fracao(7, 3)));
        assertEquals(BigDecimal.ONE, Juros.PADRAO.fatorSimples(Percentual.de("37"), Prazo.ZERO));
        assertEquals(BigDecimal.ONE, Juros.PADRAO.fatorSimples(Percentual.ZERO, Prazo.fracao(7, 3)));
    }

    @ParameterizedTest(name = "taxa {0}% rejeitada")
    @ValueSource(strings = {"-100", "-100.01", "-250"})
    void taxaMenorOuIgualAMenosCemPorCentoEhRejeitada(String pontos) {
        Percentual taxa = Percentual.de(pontos);
        for (java.util.function.Supplier<Object> chamada : java.util.Arrays.<java.util.function.Supplier<Object>>asList(
                () -> Juros.PADRAO.fatorComposto(taxa, Prazo.UM_PERIODO),
                () -> Juros.PADRAO.fatorSimples(taxa, Prazo.UM_PERIODO),
                () -> Juros.PADRAO.taxaEquivalente(taxa, Prazo.ZERO),
                () -> Juros.PADRAO.taxaProporcional(taxa, Prazo.ZERO))) {
            IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class, chamada::get);
            assertEquals("A taxa deve ser maior que -100%.", erro.getMessage());
        }
    }

    @Test
    void magnitudeForaDaFaixaEhRejeitada() {
        IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.fatorComposto(Percentual.de("9900"), Prazo.fracao(181, 2)));
        assertEquals("O fator resultante excede a ordem de grandeza suportada (10^-180 a 10^180).", erro.getMessage());
        assertEquals(0, d("1E-180").compareTo(Juros.PADRAO.fatorComposto(Percentual.de("-90"), Prazo.periodos(180))));
    }

    @Test
    void nulosLancamNullPointerExceptionComMensagemEstatica() {
        assertEquals("A taxa não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.fatorComposto(null, Prazo.UM_PERIODO)).getMessage());
        assertEquals("O prazo não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.fatorComposto(UM_PCT, null)).getMessage());
        assertEquals("A taxa não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.fatorSimples(null, Prazo.UM_PERIODO)).getMessage());
        assertEquals("O prazo não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.fatorSimples(UM_PCT, null)).getMessage());
    }
}
