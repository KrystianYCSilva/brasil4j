package io.github.brasil4j.financas;

import java.math.RoundingMode;
import org.junit.jupiter.api.Nested;

/** Contrato de {@link MetodoArredondamento} com as sete políticas da biblioteca. Spec 015, T055. */
class MetodoArredondamentoPadraoContractTest {

    abstract static class Politica extends MetodoArredondamentoContractTest {
        private final MetodoArredondamento metodo;
        private final String positivo;
        private final String negativo;

        Politica(MetodoArredondamento metodo, String positivo, String negativo) {
            this.metodo = metodo;
            this.positivo = positivo;
            this.negativo = negativo;
        }

        @Override
        protected MetodoArredondamento metodo() {
            return metodo;
        }

        @Override
        protected String esperadoParaMeioPositivo() {
            return positivo;
        }

        @Override
        protected String esperadoParaMeioNegativo() {
            return negativo;
        }
    }

    @Nested
    class Abnt extends Politica {
        Abnt() {
            super(MetodoArredondamento.ABNT_NBR_5891, "2.34", "-2.34");
        }
    }

    @Nested
    class Financeiro extends Politica {
        Financeiro() {
            super(MetodoArredondamento.FINANCEIRO, "2.35", "-2.35");
        }
    }

    @Nested
    class Truncamento extends Politica {
        Truncamento() {
            super(MetodoArredondamento.TRUNCAMENTO, "2.34", "-2.34");
        }
    }

    @Nested
    class ParaCima extends Politica {
        ParaCima() {
            super(MetodoArredondamento.PARA_CIMA, "2.35", "-2.35");
        }
    }

    @Nested
    class Teto extends Politica {
        Teto() {
            super(MetodoArredondamento.TETO, "2.35", "-2.34");
        }
    }

    @Nested
    class Piso extends Politica {
        Piso() {
            super(MetodoArredondamento.PISO, "2.34", "-2.35");
        }
    }

    @Nested
    class MeioParaBaixo extends Politica {
        MeioParaBaixo() {
            super(MetodoArredondamento.deModoJdk(RoundingMode.HALF_DOWN), "2.34", "-2.34");
        }
    }
}
