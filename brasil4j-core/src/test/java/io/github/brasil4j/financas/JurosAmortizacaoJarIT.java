package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.net.URL;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Spec 013, T050: consumidor Java de juros e amortização contra o JAR empacotado (TQ-7, III.3). */
class JurosAmortizacaoJarIT {

    @Test
    void consomeJurosEAmortizacaoPeloJarEmpacotado() {
        for (Class<?> tipo : Arrays.<Class<?>>asList(Juros.class, Prazo.class, SistemaAmortizacao.class)) {
            URL origem = tipo.getProtectionDomain().getCodeSource().getLocation();
            assertNotNull(origem);
            assertTrue(origem.getPath().endsWith(".jar"), () -> "Esperado JAR empacotado, obtido: " + origem);
        }
        Real capital = Real.de("1000.00");
        Percentual umPorCento = Percentual.de("1");
        assertEquals(Real.de("1126.83"), Juros.PADRAO.montanteComposto(capital, umPorCento, Prazo.periodos(12)));
        assertEquals(Real.de("1015.04"), Juros.PADRAO.montanteComposto(capital, umPorCento, Prazo.fracao(45, 30)));
        assertEquals(new BigDecimal("0.009488792934582974126355069193493956"),
                Juros.PADRAO.taxaEquivalente(Percentual.de("12"), Prazo.fracao(1, 12)).getFator());
        assertEquals(Real.de("66.19"), SistemaAmortizacao.PRICE.gerar(capital, umPorCento, 12).getTotalJuros());
        assertEquals(Real.de("65.00"), SistemaAmortizacao.SAC.gerar(capital, umPorCento, 12).getTotalJuros());
    }

    @Test
    void regrasSubstituidasPeloConsumidor() {
        assertThrows(IllegalArgumentException.class,
                () -> SistemaAmortizacao.PRICE.gerar(Real.de("1.00"), Percentual.de("1"), 1200));
        MotorAmortizacao<Real> tolerante = SistemaAmortizacao.price(RegraDominio.aceitarTudo());
        assertEquals(Real.de("12.00"), tolerante.gerar(Real.de("1.00"), Percentual.de("1"), 1200).getTotalJuros());
        Juros ampliado = Juros.com(new java.math.MathContext(34, java.math.RoundingMode.CEILING))
                .comRegraPrazo(RegraDominio.de(p -> p.getDenominador() <= 100000, "Prazo fora do contrato."));
        assertEquals(new BigDecimal("1.000000000000000000000000000000001"),
                ampliado.fatorComposto(Percentual.deFator(new BigDecimal("1E-40")), Prazo.fracao(1, 100000)));
    }
}
