package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contrato abstrato (LSP, TQ-3, DQ-9; Spec 013 T042) de {@link MotorAmortizacao}: toda implementação, da biblioteca
 * ou do consumidor, valida o domínio antes de alocar, preserva subtipo e moeda e gera um cronograma que satisfaz as
 * invariantes universais. O contrato não impõe a regra do Price degenerado aos demais motores.
 */
abstract class MotorAmortizacaoContractTest {

    /** Motor sob contrato. */
    protected abstract <T extends Dinheiro> MotorAmortizacao<T> motor();

    private static final Moeda JPY = Moeda.deIso("JPY", 0);
    private static final Moeda KWD = Moeda.deIso("KWD", 3);

    private static List<Object[]> casosValidos() {
        return Arrays.asList(
                new Object[] {Real.de("1000.00"), Percentual.de("1"), 12},
                new Object[] {Real.de("1000.00", MetodoArredondamento.TETO), Percentual.de("1"), 12},
                new Object[] {Dolar.de("250000.00"), Percentual.de("0.75"), 360},
                new Object[] {Euro.de("99.99"), Percentual.ZERO, 7},
                new Object[] {QuantiaMonetaria.de("100000", JPY), Percentual.de("1"), 3},
                new Object[] {QuantiaMonetaria.de("1000.000", KWD), Percentual.de("1"), 3},
                new Object[] {Real.de("1000.00"), Percentual.de("1"), 1},
                new Object[] {Real.de("50000.00"), Percentual.de("0.5"), 1200});
    }

    private <T extends Dinheiro> CronogramaAmortizacao<T> gerar(T principal, Percentual taxa, int n) {
        return this.<T>motor().gerar(principal, taxa, n);
    }

    @Test
    void cronogramaSatisfazAsInvariantesUniversais() {
        for (Object[] caso : casosValidos()) {
            Dinheiro principal = (Dinheiro) caso[0];
            Percentual taxa = (Percentual) caso[1];
            int n = (Integer) caso[2];
            CronogramaAmortizacao<Dinheiro> cronograma = gerar(principal, taxa, n);
            assertEquals(n, cronograma.getQuantidadeParcelas());
            assertEquals(principal, cronograma.getPrincipal());
            assertEquals(taxa, cronograma.getTaxaPorPeriodo());
            assertEquals(principal, cronograma.getTotalAmortizado());
            assertEquals(principal.getValor().add(cronograma.getTotalJuros().getValor()),
                    cronograma.getTotalPago().getValor());
            Dinheiro saldo = principal;
            BigDecimal somaAmortizacoes = BigDecimal.ZERO;
            for (ParcelaAmortizacao<Dinheiro> parcela : cronograma.getParcelas()) {
                assertEquals(saldo, parcela.getSaldoInicial());
                assertFalse(parcela.getJuros().isNegativo());
                assertFalse(parcela.getAmortizacao().isNegativo());
                assertEquals(principal.getClass(), parcela.getJuros().getClass());
                assertEquals(principal.getClass(), parcela.getAmortizacao().getClass());
                assertEquals(principal.getMoeda(), parcela.getPrestacao().getMoeda());
                somaAmortizacoes = somaAmortizacoes.add(parcela.getAmortizacao().getValor());
                saldo = parcela.getSaldoFinal();
            }
            assertTrue(saldo.isZero());
            assertEquals(0, principal.getValor().compareTo(somaAmortizacoes));
        }
    }

    @Test
    void preservaOSubtipoEstaticamente() {
        Real principal = Real.de("1000.00");
        CronogramaAmortizacao<Real> cronograma = gerar(principal, Percentual.de("1"), 12);
        Real totalJuros = cronograma.getTotalJuros();
        assertTrue(totalJuros.isPositivo());
        QuantiaMonetaria ienes = QuantiaMonetaria.de("100000", JPY);
        QuantiaMonetaria primeiraPrestacao = gerar(ienes, Percentual.de("1"), 3).getParcelas().get(0).getPrestacao();
        assertEquals(JPY.getCodigo(), primeiraPrestacao.getMoeda().getCodigo());
    }

    @Test
    void ehDeterministico() {
        for (Object[] caso : casosValidos()) {
            Dinheiro principal = (Dinheiro) caso[0];
            assertEquals(gerar(principal, (Percentual) caso[1], (Integer) caso[2]),
                    gerar(principal, (Percentual) caso[1], (Integer) caso[2]));
        }
    }

    @Test
    void argumentosNulosLancamNullPointerException() {
        assertThrowsExactly(NullPointerException.class, () -> gerar((Real) null, Percentual.de("1"), 12));
        assertThrowsExactly(NullPointerException.class, () -> gerar(Real.de("1.00"), null, 12));
    }

    @Test
    void dominioInvalidoLancaIllegalArgumentExceptionAntesDeAlocar() {
        for (Executable invalido : Arrays.<Executable>asList(
                () -> gerar(Real.ZERO, Percentual.de("1"), 12),
                () -> gerar(Real.de("-1.00"), Percentual.de("1"), 12),
                () -> gerar(Real.de("1.00"), Percentual.de("-0.01"), 12),
                () -> gerar(Real.de("1.00"), Percentual.de("1"), 0),
                () -> gerar(Real.de("1.00"), Percentual.de("1"), -5),
                () -> gerar(Real.de("1.00"), Percentual.de("1"), 1201),
                () -> gerar(Real.de("1.00"), Percentual.de("1"), Integer.MAX_VALUE))) {
            assertThrowsExactly(IllegalArgumentException.class, invalido);
        }
    }
}
