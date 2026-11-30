package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/** Spec 013, T028: regra do fator simples padrão ({@code > 0}) e customizações (research D5, D17, SC-004). */
class JurosRegraFatorSimplesTest {
    private static final String MENSAGEM = "O fator de juros simples deve ser positivo.";
    private static final Percentual MENOS_50 = Percentual.de("-50");
    private static final Real CAPITAL = Real.de("1000.00");

    private static List<Function<Prazo, Object>> metodos(Juros juros) {
        return Arrays.asList(
                p -> juros.fatorSimples(MENOS_50, p),
                p -> juros.taxaProporcional(MENOS_50, p),
                p -> juros.jurosSimples(CAPITAL, MENOS_50, p),
                p -> juros.jurosSimples(CAPITAL, MENOS_50, p, MetodoArredondamento.PISO),
                p -> juros.montanteSimples(CAPITAL, MENOS_50, p),
                p -> juros.montanteSimples(CAPITAL, MENOS_50, p, MetodoArredondamento.PISO));
    }

    @Test
    void padraoAceitaFatorPositivo() {
        assertEquals(new BigDecimal("0.5"), Juros.PADRAO.fatorSimples(MENOS_50, Prazo.UM_PERIODO));
        assertEquals(Percentual.de("-50"), Juros.PADRAO.taxaProporcional(MENOS_50, Prazo.UM_PERIODO));
        assertEquals(Real.de("500.00"), Juros.PADRAO.montanteSimples(CAPITAL, MENOS_50, Prazo.UM_PERIODO));
        assertEquals(Real.de("-500.00"), Juros.PADRAO.jurosSimples(CAPITAL, MENOS_50, Prazo.UM_PERIODO));
        assertEquals(Real.de("0.00"), Juros.PADRAO.montanteSimples(CAPITAL, Percentual.de("-99.9999"), Prazo.UM_PERIODO));
    }

    @Test
    void padraoRejeitaFatorZeroENegativoEmTodosOsMetodos() {
        for (Function<Prazo, Object> metodo : metodos(Juros.PADRAO)) {
            for (Prazo prazo : Arrays.asList(Prazo.periodos(2), Prazo.periodos(3))) {
                IllegalArgumentException erro =
                        assertThrowsExactly(IllegalArgumentException.class, () -> metodo.apply(prazo));
                assertEquals(MENSAGEM, erro.getMessage());
            }
        }
    }

    @Test
    void aceitarTudoDevolveOFatorNegativoEOMontanteNegativo() {
        Juros livre = Juros.PADRAO.comRegraFatorSimples(RegraDominio.aceitarTudo());
        assertEquals(new BigDecimal("-0.5"), livre.fatorSimples(MENOS_50, Prazo.periodos(3)));
        assertEquals(BigDecimal.ZERO, livre.fatorSimples(MENOS_50, Prazo.periodos(2)));
        assertEquals(Percentual.de("-150"), livre.taxaProporcional(MENOS_50, Prazo.periodos(3)));
        assertEquals(Real.de("-500.00"), livre.montanteSimples(CAPITAL, MENOS_50, Prazo.periodos(3)));
        assertEquals(Real.de("-1500.00"), livre.jurosSimples(CAPITAL, MENOS_50, Prazo.periodos(3)));
    }

    @Test
    void regraDoConsumidorComLimiteProprio() {
        Juros prudente = Juros.PADRAO.comRegraFatorSimples(
                RegraDominio.de(f -> f.compareTo(new BigDecimal("0.5")) >= 0, "Fator abaixo do mínimo do contrato."));
        assertEquals(new BigDecimal("0.5"), prudente.fatorSimples(MENOS_50, Prazo.UM_PERIODO));
        assertEquals("Fator abaixo do mínimo do contrato.", assertThrowsExactly(IllegalArgumentException.class,
                () -> prudente.jurosSimples(CAPITAL, MENOS_50, Prazo.fracao(3, 2))).getMessage());
    }

    @Test
    void regraRecebeOFatorArredondadoNoContexto() {
        BigDecimal[] visto = new BigDecimal[1];
        Juros espiao = Juros.PADRAO.comRegraFatorSimples(f -> {
            visto[0] = f;
            return Optional.empty();
        });
        espiao.taxaProporcional(Percentual.de("1"), Prazo.fracao(1, 3));
        assertEquals(new BigDecimal("1.003333333333333333333333333333333"), visto[0]);
    }

    @Test
    void regraQueDevolveNuloEhRejeitadaComMensagemEstatica() {
        Juros quebrado = Juros.PADRAO.comRegraFatorSimples(f -> null);
        assertEquals("A regra do fator simples devolveu um resultado nulo.", assertThrowsExactly(
                IllegalArgumentException.class, () -> quebrado.fatorSimples(MENOS_50, Prazo.UM_PERIODO)).getMessage());
    }

    @Test
    void regraDoFatorNaoAfetaJurosCompostos() {
        Juros recusaTudo = Juros.PADRAO.comRegraFatorSimples(RegraDominio.de(f -> false, "Nunca."));
        assertEquals(new BigDecimal("0.25"), recusaTudo.fatorComposto(MENOS_50, Prazo.periodos(2)));
    }

    /** Contrato de {@link RegraDominio} (Spec 015) estendido pela regra do fator simples padrão. */
    @Nested
    class ContratoDaRegraPadrao extends RegraDominioContractTest<BigDecimal> {
        @Override
        protected RegraDominio<BigDecimal> regra() {
            return Juros.REGRA_FATOR_SIMPLES_PADRAO;
        }

        @Override
        protected BigDecimal valorAceito() {
            return new BigDecimal("0.0000001");
        }

        @Override
        protected BigDecimal valorRejeitado() {
            return BigDecimal.ZERO;
        }

        @Override
        protected String mensagemEsperada() {
            return MENSAGEM;
        }
    }
}
