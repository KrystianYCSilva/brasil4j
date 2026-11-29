package io.github.brasil4j.financas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * Contrato de {@link Moeda} com a implementação da biblioteca: a igualdade compara
 * {@code (código, casas, símbolo)} (D-14); {@code toString} é o código. Spec 015, T054.
 */
class MoedaPadraoContractTest extends MoedaContractTest {

    @Override
    protected Moeda moeda() {
        return Moeda.de("BRX", 2, "A");
    }

    @Override
    protected Moeda equivalente() {
        return Moeda.de("BRX", 2, "A");
    }

    @Override
    protected Moeda deOutroCodigo() {
        return Moeda.de("BRY", 2, "A");
    }

    @Override
    protected Moeda mesmoParComOutroSimbolo() {
        return Moeda.de("BRX", 2, "B");
    }

    @Test
    void igualdadeDaBibliotecaIncluiOSimboloECasas() {
        assertNotEquals(moeda(), mesmoParComOutroSimbolo());
        assertNotEquals(moeda(), Moeda.de("BRX", 3, "A"));
        assertEquals("BRX", moeda().toString());
    }
}
