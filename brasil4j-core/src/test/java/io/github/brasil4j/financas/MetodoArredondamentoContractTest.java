package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contrato abstrato (LSP, TQ-3) de {@link MetodoArredondamento}: resultado padrão na escala pedida, igual a
 * um dos vizinhos {@code FLOOR} ou {@code CEILING}, determinístico, e aceito pelo núcleo quando retido por um
 * valor. Spec 015, T055.
 */
abstract class MetodoArredondamentoContractTest {

    private static final BigDecimal MEIO = new BigDecimal("2.345");
    private static final BigDecimal MEIO_NEGATIVO = new BigDecimal("-2.345");

    /** @return política sob contrato */
    protected abstract MetodoArredondamento metodo();

    /** @return resultado esperado para {@code 2.345} em {@code 2} casas */
    protected abstract String esperadoParaMeioPositivo();

    /** @return resultado esperado para {@code -2.345} em {@code 2} casas */
    protected abstract String esperadoParaMeioNegativo();

    @Test
    void arredondaOsVetoresDeEmpateNaEscalaPedida() {
        assertEquals(esperadoParaMeioPositivo(), metodo().arredondar(MEIO, 2).toPlainString());
        assertEquals(esperadoParaMeioNegativo(), metodo().arredondar(MEIO_NEGATIVO, 2).toPlainString());
        assertEquals(2, metodo().arredondar(MEIO, 2).scale());
    }

    @Test
    void devolveUmDosVizinhosImediatosEEhDeterministico() {
        for (BigDecimal valor : new BigDecimal[] {MEIO, MEIO_NEGATIVO, new BigDecimal("0.001"), new BigDecimal("-7.0049")}) {
            BigDecimal resultado = metodo().arredondar(valor, 2);
            BigDecimal piso = valor.setScale(2, RoundingMode.FLOOR);
            BigDecimal teto = valor.setScale(2, RoundingMode.CEILING);
            assertTrue(resultado.compareTo(piso) == 0 || resultado.compareTo(teto) == 0, valor.toPlainString());
            assertEquals(resultado, metodo().arredondar(valor, 2));
        }
    }

    @Test
    void zeroEhNormalizadoNaEscalaSemSinal() {
        assertEquals("0.00", metodo().arredondar(new BigDecimal("0.0000"), 2).toPlainString());
    }

    @Test
    void rejeitaNuloEEscalaForaDeZeroADezoito() {
        assertThrowsExactly(NullPointerException.class, () -> metodo().arredondar(null, 2));
        assertThrowsExactly(IllegalArgumentException.class, () -> metodo().arredondar(MEIO, -1));
        assertThrowsExactly(IllegalArgumentException.class, () -> metodo().arredondar(MEIO, 19));
    }

    @Test
    void valorRetemAPoliticaEAplicaNaConstrucao() {
        Real real = Real.de(MEIO, metodo());
        assertSame(metodo(), real.getArredondamento());
        assertEquals(esperadoParaMeioPositivo(), real.getValor().toPlainString());
        assertEquals(
                esperadoParaMeioPositivo(),
                Real.de("0.50").multiplicar(new BigDecimal("4.69"), metodo()).getValor().toPlainString());
    }
}
