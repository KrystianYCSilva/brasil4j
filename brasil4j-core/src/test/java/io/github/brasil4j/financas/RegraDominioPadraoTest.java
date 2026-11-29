package io.github.brasil4j.financas;

/** Contrato de {@link RegraDominio} com a implementação da biblioteca (fábrica {@code de}). Spec 015, T028. */
class RegraDominioPadraoTest extends RegraDominioContractTest<String> {

    @Override
    protected RegraDominio<String> regra() {
        return RegraDominio.de(texto -> texto.length() < 3, "Texto longo demais.");
    }

    @Override
    protected String valorAceito() {
        return "ab";
    }

    @Override
    protected String valorRejeitado() {
        return "abcd";
    }

    @Override
    protected String mensagemEsperada() {
        return "Texto longo demais.";
    }
}
