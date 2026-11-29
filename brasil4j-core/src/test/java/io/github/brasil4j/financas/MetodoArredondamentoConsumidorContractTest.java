package io.github.brasil4j.financas;

import java.math.RoundingMode;

/**
 * Contrato de {@link MetodoArredondamento} com uma política de consumidor (lambda) que devolve sempre o vizinho
 * {@code FLOOR}, validando a entrada como a política da biblioteca. Spec 015, T055.
 */
class MetodoArredondamentoConsumidorContractTest extends MetodoArredondamentoContractTest {

    private static final MetodoArredondamento PISO_DO_CONSUMIDOR = (valor, casas) -> {
        if (valor == null) {
            throw new NullPointerException("valor");
        }
        if (casas < 0 || casas > 18) {
            throw new IllegalArgumentException("casas");
        }
        return valor.setScale(casas, RoundingMode.FLOOR);
    };

    @Override
    protected MetodoArredondamento metodo() {
        return PISO_DO_CONSUMIDOR;
    }

    @Override
    protected String esperadoParaMeioPositivo() {
        return "2.34";
    }

    @Override
    protected String esperadoParaMeioNegativo() {
        return "-2.35";
    }
}
