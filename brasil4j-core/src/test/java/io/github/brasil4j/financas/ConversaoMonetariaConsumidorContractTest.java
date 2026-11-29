package io.github.brasil4j.financas;

import java.math.BigDecimal;

/**
 * Contrato de {@link ConversaoMonetaria} com uma lambda de consumidor: câmbio com <i>spread</i> de 1% montado
 * com os mesmos blocos públicos da biblioteca, sem editá-la (DQ-16). Spec 015, T043.
 */
class ConversaoMonetariaConsumidorContractTest extends ConversaoMonetariaContractTest {

    private static final TaxaCambio PTAX = TaxaCambio.umDolarEmReais("5.00");

    @Override
    protected ConversaoMonetaria conversao() {
        return (valor, destino, arredondamento) ->
                PTAX.converter(valor, arredondamento).multiplicar(new BigDecimal("0.99"), arredondamento);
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
        return Real.de("49.50");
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
