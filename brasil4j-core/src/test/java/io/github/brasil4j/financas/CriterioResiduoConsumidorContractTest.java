package io.github.brasil4j.financas;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Comparator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Contrato de {@link CriterioResiduo} com um critério de consumidor de desempate <b>diferente</b> do padrão:
 * menores restos primeiro, empate pelo último índice. Só a soma exata e a faixa por item são garantidas pelo
 * núcleo; a propriedade de maiores restos é de {@link PoliticaResiduo}. Spec 015, T044.
 */
class CriterioResiduoConsumidorContractTest extends CriterioResiduoContractTest {

    @Override
    protected CriterioResiduo criterio() {
        return (restos, unidades) -> {
            Integer[] indices = new Integer[restos.length];
            for (int i = 0; i < indices.length; i++) {
                indices[i] = i;
            }
            Arrays.sort(indices, Comparator.<Integer, BigInteger>comparing(i -> restos[i]).thenComparing(Comparator.reverseOrder()));
            int[] escolhidos = new int[unidades];
            for (int i = 0; i < unidades; i++) {
                escolhidos[i] = indices[i];
            }
            return escolhidos;
        };
    }

    @Test
    void odesempateDoConsumidorMudaQuemRecebeAUnidadeExtra() {
        assertEquals(
                java.util.Arrays.asList(
                        Real.de("33.33"), Real.de("33.33"), Real.de("33.34")),
                Real.de("100.00").ratear(3, criterio()));
        assertEquals(
                java.util.Arrays.asList(Real.de("33.34"), Real.de("33.33"), Real.de("33.33")),
                Real.de("100.00").ratear(3, PoliticaResiduo.PRIMEIRAS_PARCELAS));
    }
}
