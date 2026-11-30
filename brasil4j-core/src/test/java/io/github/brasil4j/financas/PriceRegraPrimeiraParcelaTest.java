package io.github.brasil4j.financas;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/** Spec 013, T046: regra da primeira parcela do Price, padrão e customizações (research D7, D17; SC-004). */
class PriceRegraPrimeiraParcelaTest {
    private static final String MENSAGEM = "A prestação Price não amortiza o principal no primeiro período.";
    private static final Percentual UM_PCT = Percentual.de("1");

    @Test
    void padraoRejeitaOsCasosDegenerados() {
        for (Real principal : new Real[] {Real.de("0.01"), Real.de("0.01", MetodoArredondamento.TETO)}) {
            assertEquals(MENSAGEM, assertThrowsExactly(IllegalArgumentException.class,
                    () -> SistemaAmortizacao.PRICE.gerar(principal, UM_PCT, 3)).getMessage());
        }
        assertEquals(MENSAGEM, assertThrowsExactly(IllegalArgumentException.class,
                () -> SistemaAmortizacao.PRICE.gerar(Real.de("1.00"), UM_PCT, 1200)).getMessage());
        assertEquals(MENSAGEM, assertThrowsExactly(IllegalArgumentException.class,
                () -> SistemaAmortizacao.PRICE.gerar(Real.de("1000.00"), UM_PCT, 1200)).getMessage());
    }

    @Test
    void aRegraEhAplicadaUmaVezNaPrimeiraParcelaAntesDasDemais() {
        List<ParcelaAmortizacao<?>> vistas = new ArrayList<>();
        MotorAmortizacao<Real> espiao = SistemaAmortizacao.price(parcela -> {
            vistas.add(parcela);
            return Optional.of("Recusado pelo consumidor.");
        });
        assertEquals("Recusado pelo consumidor.", assertThrowsExactly(IllegalArgumentException.class,
                () -> espiao.gerar(Real.de("1000.00"), UM_PCT, 12)).getMessage());
        assertEquals(1, vistas.size());
        assertEquals(1, vistas.get(0).getNumero());
        assertEquals(Real.de("78.85"), vistas.get(0).getAmortizacao());
        assertEquals(Real.de("10.00"), vistas.get(0).getJuros());
    }

    @Test
    void aRegraNaoSeAplicaATaxaZeroNemAUmaParcela() {
        MotorAmortizacao<Real> recusaTudo = SistemaAmortizacao.price(RegraDominio.de(p -> false, "Nunca."));
        assertEquals(Real.de("1010.00"), recusaTudo.gerar(Real.de("1000.00"), UM_PCT, 1).getTotalPago());
        assertEquals(Real.de("0.01"), recusaTudo.gerar(Real.de("0.01"), Percentual.ZERO, 3).getTotalPago());
    }

    @Test
    void aceitarTudoGeraOCronogramaDegenerado() {
        MotorAmortizacao<Real> tolerante = SistemaAmortizacao.price(RegraDominio.aceitarTudo());
        CronogramaAmortizacao<Real> longo = tolerante.gerar(Real.de("1.00"), UM_PCT, 1200);
        for (int k = 0; k < 1199; k++) {
            assertEquals(Real.ZERO, longo.getParcelas().get(k).getAmortizacao());
        }
        assertEquals(Real.de("1.00"), longo.getParcelas().get(1199).getAmortizacao());
        assertEquals(Real.de("1.01"), longo.getParcelas().get(1199).getPrestacao());
        assertEquals(Real.de("12.00"), longo.getTotalJuros());
        CronogramaAmortizacao<Real> centavo = tolerante.gerar(Real.de("0.01"), UM_PCT, 3);
        assertEquals(Real.ZERO, centavo.getParcelas().get(0).getAmortizacao());
        assertEquals(Real.ZERO, centavo.getParcelas().get(1).getAmortizacao());
        assertEquals(Real.de("0.01"), centavo.getParcelas().get(2).getAmortizacao());
    }

    @Test
    void regraDoConsumidorComMensagemPropria() {
        MotorAmortizacao<Real> limitado = SistemaAmortizacao.price(SistemaAmortizacao.PRIMEIRA_PARCELA_AMORTIZA.e(
                RegraDominio.de(p -> p.getJuros().getValor().compareTo(new java.math.BigDecimal("50")) <= 0,
                        "Juros iniciais acima do limite do contrato.")));
        assertEquals(Real.de("66.19"), limitado.gerar(Real.de("1000.00"), UM_PCT, 12).getTotalJuros());
        assertEquals("Juros iniciais acima do limite do contrato.", assertThrowsExactly(IllegalArgumentException.class,
                () -> limitado.gerar(Real.de("10000.00"), UM_PCT, 12)).getMessage());
        assertEquals(MENSAGEM, assertThrowsExactly(IllegalArgumentException.class,
                () -> limitado.gerar(Real.de("1.00"), UM_PCT, 1200)).getMessage());
    }

    @Test
    void priceEquivaleAoMotorComARegraPadrao() {
        MotorAmortizacao<Real> padrao = SistemaAmortizacao.price(SistemaAmortizacao.PRIMEIRA_PARCELA_AMORTIZA);
        assertEquals(SistemaAmortizacao.PRICE.gerar(Real.de("5000.00"), UM_PCT, 36),
                padrao.gerar(Real.de("5000.00"), UM_PCT, 36));
        assertEquals(MENSAGEM, assertThrowsExactly(IllegalArgumentException.class,
                () -> padrao.gerar(Real.de("1.00"), UM_PCT, 1200)).getMessage());
    }

    @Test
    void regraNulaOuQueDevolveNulo() {
        assertEquals("A regra de domínio não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> SistemaAmortizacao.price(null)).getMessage());
        MotorAmortizacao<Real> quebrado = SistemaAmortizacao.price(p -> null);
        assertEquals("A regra da primeira parcela devolveu um resultado nulo.", assertThrowsExactly(
                IllegalArgumentException.class, () -> quebrado.gerar(Real.de("1000.00"), UM_PCT, 12)).getMessage());
    }

    /** Contrato de {@link RegraDominio} (Spec 015) estendido pela regra padrão da primeira parcela. */
    @Nested
    class ContratoDaRegraPadrao extends RegraDominioContractTest<ParcelaAmortizacao<?>> {
        @Override
        protected RegraDominio<ParcelaAmortizacao<?>> regra() {
            return SistemaAmortizacao.PRIMEIRA_PARCELA_AMORTIZA;
        }

        @Override
        protected ParcelaAmortizacao<?> valorAceito() {
            return ParcelaAmortizacao.de(1, Real.de("1000.00"), Real.de("10.00"), Real.de("78.85"));
        }

        @Override
        protected ParcelaAmortizacao<?> valorRejeitado() {
            return ParcelaAmortizacao.de(1, Real.de("1.00"), Real.de("0.01"), Real.ZERO);
        }

        @Override
        protected String mensagemEsperada() {
            return MENSAGEM;
        }
    }
}
