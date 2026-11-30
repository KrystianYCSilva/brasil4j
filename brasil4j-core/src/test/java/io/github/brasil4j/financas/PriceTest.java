package io.github.brasil4j.financas;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

import static io.github.brasil4j.financas.VetoresJuros.PRICE_AMORTIZACOES_HALF_EVEN;
import static io.github.brasil4j.financas.VetoresJuros.PRICE_JUROS_HALF_EVEN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Spec 013, T045: Price com prestação racional exata arredondada uma vez e última parcela de ajuste (D7; F-26). */
class PriceTest {
    private static final Percentual UM_PCT = Percentual.de("1");

    private static List<String> campo(CronogramaAmortizacao<? extends Dinheiro> cronograma, String nome) {
        List<String> lista = new ArrayList<>();
        for (ParcelaAmortizacao<? extends Dinheiro> p : cronograma.getParcelas()) {
            Dinheiro v = "juros".equals(nome) ? p.getJuros()
                    : "prestacao".equals(nome) ? p.getPrestacao() : p.getAmortizacao();
            lista.add(v.getValor().toPlainString());
        }
        return lista;
    }

    @Test
    void vetorDeMilReaisEmDozeParcelasHalfEven() {
        CronogramaAmortizacao<Real> price = SistemaAmortizacao.PRICE.gerar(Real.de("1000.00"), UM_PCT, 12);
        assertEquals(Arrays.asList(PRICE_JUROS_HALF_EVEN), campo(price, "juros"));
        assertEquals(Arrays.asList(PRICE_AMORTIZACOES_HALF_EVEN), campo(price, "amortizacao"));
        for (int k = 0; k < 11; k++) {
            assertEquals(Real.de("88.85"), price.getParcelas().get(k).getPrestacao());
        }
        assertEquals(Real.de("88.84"), price.getParcelas().get(11).getPrestacao());
        assertEquals(Real.de("66.19"), price.getTotalJuros());
        assertEquals(Real.de("1066.19"), price.getTotalPago());
    }

    @Test
    void politicasDirecionaisDoPrincipal() {
        CronogramaAmortizacao<Real> teto =
                SistemaAmortizacao.PRICE.gerar(Real.de("1000.00", MetodoArredondamento.TETO), UM_PCT, 12);
        assertEquals(Real.de("88.85"), teto.getParcelas().get(0).getPrestacao());
        assertEquals(Real.de("88.90"), teto.getParcelas().get(11).getPrestacao());
        assertEquals(Real.de("66.25"), teto.getTotalJuros());
        assertSame(MetodoArredondamento.TETO, teto.getTotalJuros().getArredondamento());
        CronogramaAmortizacao<Real> piso =
                SistemaAmortizacao.PRICE.gerar(Real.de("1000.00", MetodoArredondamento.PISO), UM_PCT, 12);
        assertEquals(Real.de("88.84"), piso.getParcelas().get(0).getPrestacao());
        assertEquals(Real.de("88.90"), piso.getParcelas().get(11).getPrestacao());
        assertEquals(Real.de("66.14"), piso.getTotalJuros());
        CronogramaAmortizacao<Real> customizada = SistemaAmortizacao.PRICE.gerar(
                Real.de("1000.00", (v, casas) -> v.setScale(casas, RoundingMode.HALF_EVEN)), UM_PCT, 12);
        assertEquals(Real.de("66.19"), customizada.getTotalJuros());
    }

    @Test
    void prestacaoRacionalExataNaoPerdeDigitos() {
        Real principal = Real.de("1000000000000000000000000000000.00");
        CronogramaAmortizacao<Real> price = SistemaAmortizacao.PRICE.gerar(
                principal, Percentual.deFator(new java.math.BigDecimal("1E-30")), 2);
        assertEquals(Real.de("500000000000000000000000000000.75"), price.getParcelas().get(0).getPrestacao());
        assertEquals("[1.00, 0.50]", campo(price, "juros").toString());
        assertEquals("[499999999999999999999999999999.75, 500000000000000000000000000000.25]",
                campo(price, "amortizacao").toString());
        assertEquals(Real.de("1.50"), price.getTotalJuros());
    }

    @Test
    void moedasDeZeroETresCasas() {
        Moeda jpy = Moeda.deIso("JPY", 0);
        CronogramaAmortizacao<QuantiaMonetaria> ienes =
                SistemaAmortizacao.PRICE.gerar(QuantiaMonetaria.de("100000", jpy), UM_PCT, 3);
        assertEquals("[34002, 34002, 34003]", campo(ienes, "prestacao").toString());
        assertEquals("[33002, 33332, 33666]", campo(ienes, "amortizacao").toString());
        assertEquals("[1000, 670, 337]", campo(ienes, "juros").toString());
        assertEquals(QuantiaMonetaria.de("2007", jpy), ienes.getTotalJuros());
        Moeda kwd = Moeda.deIso("KWD", 3);
        CronogramaAmortizacao<QuantiaMonetaria> dinares =
                SistemaAmortizacao.PRICE.gerar(QuantiaMonetaria.de("1000.000", kwd), UM_PCT, 3);
        assertEquals("[340.022, 340.022, 340.023]", campo(dinares, "prestacao").toString());
        assertEquals("[330.022, 333.322, 336.656]", campo(dinares, "amortizacao").toString());
        assertEquals(QuantiaMonetaria.de("20.067", kwd), dinares.getTotalJuros());
    }

    @Test
    void taxaZeroEhORateioExatoIgualAoSac() {
        CronogramaAmortizacao<Real> price = SistemaAmortizacao.PRICE.gerar(Real.de("1000.00"), Percentual.ZERO, 12);
        assertEquals(SistemaAmortizacao.SAC.gerar(Real.de("1000.00"), Percentual.ZERO, 12), price);
        assertEquals("[83.34, 83.34, 83.34, 83.34, 83.33, 83.33, 83.33, 83.33, 83.33, 83.33, 83.33, 83.33]",
                campo(price, "amortizacao").toString());
        assertEquals("[0.01, 0.00, 0.00]",
                campo(SistemaAmortizacao.PRICE.gerar(Real.de("0.01"), Percentual.ZERO, 3), "amortizacao").toString());
    }

    @Test
    void umaParcelaQuitaComJuros() {
        CronogramaAmortizacao<Real> price = SistemaAmortizacao.PRICE.gerar(Real.de("1000.00"), UM_PCT, 1);
        assertEquals(Real.de("1010.00"), price.getParcelas().get(0).getPrestacao());
        assertEquals(Real.de("10.00"), price.getTotalJuros());
    }

    @Test
    void quitacaoAntecipada() {
        CronogramaAmortizacao<Real> centavos = SistemaAmortizacao.PRICE.gerar(Real.de("0.02"), UM_PCT, 3);
        assertEquals("[0.01, 0.01, 0.00]", campo(centavos, "amortizacao").toString());
        assertEquals("[0.01, 0.01, 0.00]", campo(centavos, "prestacao").toString());
        assertEquals(Real.ZERO, centavos.getParcelas().get(2).getSaldoInicial());
        CronogramaAmortizacao<Real> cem = SistemaAmortizacao.PRICE.gerar(Real.de("1.00"), UM_PCT, 100);
        assertEquals(Real.de("0.50"), cem.getTotalJuros());
        assertEquals(Real.ZERO, cem.getParcelas().get(99).getPrestacao());
        assertEquals(Real.de("0.02"), cem.getParcelas().get(0).getPrestacao());
    }

    @Test
    void ultimaParcelaEhOSaldoResidualMaisJuros() {
        CronogramaAmortizacao<Real> price = SistemaAmortizacao.PRICE.gerar(Real.de("1000.00"), UM_PCT, 12);
        ParcelaAmortizacao<Real> ultima = price.getParcelas().get(11);
        assertEquals(ultima.getSaldoInicial(), ultima.getAmortizacao());
        assertEquals(Real.de("87.96"), ultima.getAmortizacao());
        assertEquals(Real.de("0.88"), ultima.getJuros());
    }

    @Test
    void motorEquivaleAGerar() {
        MotorAmortizacao<Real> motor = SistemaAmortizacao.PRICE.motor();
        assertEquals(SistemaAmortizacao.PRICE.gerar(Real.de("5000.00"), Percentual.de("1.5"), 24),
                motor.gerar(Real.de("5000.00"), Percentual.de("1.5"), 24));
    }
}
