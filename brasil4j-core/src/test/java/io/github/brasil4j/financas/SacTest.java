package io.github.brasil4j.financas;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static io.github.brasil4j.financas.VetoresJuros.SAC_JUROS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/** Spec 013, T043: SAC por rateio exato do principal e juros sobre o saldo (research D8; F-26). */
class SacTest {
    private static final Percentual UM_PCT = Percentual.de("1");

    private static <T extends Dinheiro> List<String> valores(List<ParcelaAmortizacao<T>> parcelas, String campo) {
        List<String> lista = new ArrayList<>();
        for (ParcelaAmortizacao<T> p : parcelas) {
            Dinheiro v = "juros".equals(campo) ? p.getJuros() : "prestacao".equals(campo) ? p.getPrestacao() : p.getAmortizacao();
            lista.add(v.getValor().toPlainString());
        }
        return lista;
    }

    @Test
    void vetorDeMilReaisEmDozeParcelas() {
        CronogramaAmortizacao<Real> sac = SistemaAmortizacao.SAC.gerar(Real.de("1000.00"), UM_PCT, 12);
        List<String> amortizacoes = valores(sac.getParcelas(), "amortizacao");
        assertEquals("[83.34, 83.34, 83.34, 83.34, 83.33, 83.33, 83.33, 83.33, 83.33, 83.33, 83.33, 83.33]",
                amortizacoes.toString());
        assertEquals(java.util.Arrays.asList(SAC_JUROS), valores(sac.getParcelas(), "juros"));
        assertEquals(Real.de("65.00"), sac.getTotalJuros());
        assertEquals(Real.de("84.16"), sac.getParcelas().get(11).getPrestacao());
        assertEquals(Real.de("93.34"), sac.getParcelas().get(0).getPrestacao());
    }

    @Test
    void principalMenorQueAsParcelasRepeteEZeraAmortizacoes() {
        CronogramaAmortizacao<Real> sac = SistemaAmortizacao.SAC.gerar(Real.de("0.01"), UM_PCT, 3);
        assertEquals("[0.01, 0.00, 0.00]", valores(sac.getParcelas(), "amortizacao").toString());
        assertEquals(Real.ZERO, sac.getTotalJuros());
        assertEquals(Real.ZERO, sac.getParcelas().get(2).getSaldoInicial());
    }

    @Test
    void moedasDeZeroETresCasas() {
        Moeda jpy = Moeda.deIso("JPY", 0);
        CronogramaAmortizacao<QuantiaMonetaria> ienes =
                SistemaAmortizacao.SAC.gerar(QuantiaMonetaria.de("100000", jpy), UM_PCT, 3);
        assertEquals("[33334, 33333, 33333]", valores(ienes.getParcelas(), "amortizacao").toString());
        assertEquals("[1000, 667, 333]", valores(ienes.getParcelas(), "juros").toString());
        assertEquals(QuantiaMonetaria.de("2000", jpy), ienes.getTotalJuros());
        assertEquals(QuantiaMonetaria.de("33666", jpy), ienes.getParcelas().get(2).getPrestacao());
        Moeda kwd = Moeda.deIso("KWD", 3);
        CronogramaAmortizacao<QuantiaMonetaria> dinares =
                SistemaAmortizacao.SAC.gerar(QuantiaMonetaria.de("1000.000", kwd), UM_PCT, 3);
        assertEquals(QuantiaMonetaria.de("20.000", kwd), dinares.getTotalJuros());
        assertEquals(QuantiaMonetaria.de("336.666", kwd), dinares.getParcelas().get(2).getPrestacao());
    }

    @Test
    void taxaZeroEUmaParcela() {
        CronogramaAmortizacao<Real> semJuros = SistemaAmortizacao.SAC.gerar(Real.de("1000.00"), Percentual.ZERO, 12);
        assertEquals(Real.ZERO, semJuros.getTotalJuros());
        assertEquals(Real.de("83.34"), semJuros.getParcelas().get(0).getPrestacao());
        CronogramaAmortizacao<Real> unica = SistemaAmortizacao.SAC.gerar(Real.de("1000.00"), UM_PCT, 1);
        assertEquals(Real.de("1010.00"), unica.getTotalPago());
    }

    @Test
    void politicaDoPrincipalEhUsadaERetida() {
        Real principal = Real.de("1000.00", MetodoArredondamento.TETO);
        CronogramaAmortizacao<Real> sac = SistemaAmortizacao.SAC.gerar(principal, Percentual.de("1.001"), 12);
        assertEquals(Real.de("10.01"), sac.getParcelas().get(0).getJuros());
        assertEquals(Real.de("9.18"), sac.getParcelas().get(1).getJuros());
        for (ParcelaAmortizacao<Real> parcela : sac.getParcelas()) {
            assertSame(MetodoArredondamento.TETO, parcela.getJuros().getArredondamento());
            assertSame(MetodoArredondamento.TETO, parcela.getSaldoFinal().getArredondamento());
        }
        assertSame(MetodoArredondamento.TETO, sac.getTotalJuros().getArredondamento());
    }

    @Test
    void mensagensDoDominioNativo() {
        assertEquals("O principal não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> SistemaAmortizacao.SAC.gerar((Real) null, UM_PCT, 3)).getMessage());
        assertEquals("A taxa por período não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> SistemaAmortizacao.SAC.gerar(Real.de("1.00"), null, 3)).getMessage());
        assertEquals("O principal deve ser positivo.", assertThrowsExactly(IllegalArgumentException.class,
                () -> SistemaAmortizacao.SAC.gerar(Real.ZERO, UM_PCT, 3)).getMessage());
        assertEquals("A taxa por período não pode ser negativa.", assertThrowsExactly(IllegalArgumentException.class,
                () -> SistemaAmortizacao.SAC.gerar(Real.de("1.00"), Percentual.de("-1"), 3)).getMessage());
        assertEquals("A quantidade de parcelas deve estar entre 1 e 1200.", assertThrowsExactly(
                IllegalArgumentException.class, () -> SistemaAmortizacao.SAC.gerar(Real.de("1.00"), UM_PCT, 1201))
                .getMessage());
    }

    @Test
    void motorEquivaleAGerar() {
        MotorAmortizacao<Real> motor = SistemaAmortizacao.SAC.motor();
        assertEquals(SistemaAmortizacao.SAC.gerar(Real.de("777.77"), UM_PCT, 7), motor.gerar(Real.de("777.77"), UM_PCT, 7));
    }
}
