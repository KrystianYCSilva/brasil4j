package io.github.brasil4j.financas;

import java.util.Optional;

/** Contrato de {@link RegraDominio} com uma implementação própria de consumidor, sem a fábrica da biblioteca. Spec 015, T028. */
class RegraDominioConsumidorContractTest extends RegraDominioContractTest<Integer> {

    private static final class SomentePares implements RegraDominio<Integer> {
        @Override
        public Optional<String> verificar(Integer valor) {
            return valor % 2 == 0 ? Optional.empty() : Optional.of("Somente pares são aceitos.");
        }
    }

    @Override
    protected RegraDominio<Integer> regra() {
        return new SomentePares();
    }

    @Override
    protected Integer valorAceito() {
        return 4;
    }

    @Override
    protected Integer valorRejeitado() {
        return 5;
    }

    @Override
    protected String mensagemEsperada() {
        return "Somente pares são aceitos.";
    }
}
