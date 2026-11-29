package io.github.brasil4j.financas;

import java.util.Objects;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Contrato de {@link Moeda} com uma implementação de consumidor cuja igualdade é só por
 * {@code (código, casas)}: a noção de igualdade é da implementação (D-14) e a compatibilidade aritmética não
 * depende dela. Spec 015, T054.
 */
class MoedaConsumidorContractTest extends MoedaContractTest {

    private static final class MoedaDoConsumidor implements Moeda {
        private final String codigo;
        private final String simbolo;

        MoedaDoConsumidor(String codigo, String simbolo) {
            this.codigo = codigo;
            this.simbolo = simbolo;
        }

        @Override
        public String getCodigo() {
            return codigo;
        }

        @Override
        public int getCasasDecimais() {
            return 2;
        }

        @Override
        public String getSimbolo() {
            return simbolo;
        }

        @Override
        public boolean equals(Object outro) {
            return outro instanceof MoedaDoConsumidor && ((MoedaDoConsumidor) outro).codigo.equals(codigo);
        }

        @Override
        public int hashCode() {
            return Objects.hash(codigo);
        }
    }

    @Override
    protected Moeda moeda() {
        return new MoedaDoConsumidor("BRX", "A");
    }

    @Override
    protected Moeda equivalente() {
        return new MoedaDoConsumidor("BRX", "A");
    }

    @Override
    protected Moeda deOutroCodigo() {
        return new MoedaDoConsumidor("BRY", "A");
    }

    @Override
    protected Moeda mesmoParComOutroSimbolo() {
        return new MoedaDoConsumidor("BRX", "B");
    }

    @Test
    void consumidorPodeIgnorarOSimboloNaPropriaIgualdade() {
        assertEquals(moeda(), mesmoParComOutroSimbolo());
    }
}
