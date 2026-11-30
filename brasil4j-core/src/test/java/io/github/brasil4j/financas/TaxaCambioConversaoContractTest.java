package io.github.brasil4j.financas;

/** Contrato de {@link ConversaoMonetaria} com {@link TaxaCambio} (implementação da biblioteca). Spec 015, T043. */
class TaxaCambioConversaoContractTest extends ConversaoMonetariaContractTest {

    @Override
    protected ConversaoMonetaria conversao() {
        return TaxaCambio.umDolarEmReais("5.00");
    }

    @Override
    protected Dinheiro valorDeOrigem() {
        return Dolar.de("10.00");
    }

    @Override
    protected Moeda destino() {
        return Moeda.BRL;
    }

    @Override
    protected Dinheiro esperado() {
        return Real.de("50.00");
    }

    @Override
    protected Dinheiro valorDeOrigemNaoSuportada() {
        return Euro.de("10.00");
    }

    @Override
    protected Moeda destinoNaoSuportado() {
        return Moeda.EUR;
    }
}
