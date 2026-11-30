package io.github.brasil4j.financas;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contrato abstrato (LSP, TQ-3) de {@link ConversaoMonetaria}: o núcleo ({@code Dinheiro.converter}) valida
 * nulos, a moeda do resultado e retém a política solicitada; a estratégia é dona do par origem e destino.
 * Spec 015, T043.
 */
abstract class ConversaoMonetariaContractTest {

    /** @return estratégia sob contrato */
    protected abstract ConversaoMonetaria conversao();

    /** @return valor aceito pela estratégia */
    protected abstract Dinheiro valorDeOrigem();

    /** @return moeda de destino suportada pela estratégia para {@link #valorDeOrigem()} */
    protected abstract Moeda destino();

    /** @return resultado esperado com a política {@code ABNT_NBR_5891} */
    protected abstract Dinheiro esperado();

    /** @return valor de uma moeda de origem que a estratégia não suporta */
    protected abstract Dinheiro valorDeOrigemNaoSuportada();

    /** @return moeda de destino que a estratégia não suporta para {@link #valorDeOrigem()} */
    protected abstract Moeda destinoNaoSuportado();

    @Test
    void converteParaMoedaDeDestinoNaEscalaDaMoeda() {
        Dinheiro convertido = valorDeOrigem().converter(conversao(), destino());
        assertEquals(esperado(), convertido);
        assertTrue(Moeda.mesmaMoeda(destino(), convertido.getMoeda()));
        assertEquals(destino().getCasasDecimais(), convertido.getValor().scale());
    }

    @Test
    void retemAPoliticaSolicitadaEHerdaADoValorQuandoOmitida() {
        Dinheiro comTruncamento =
                valorDeOrigem().converter(conversao(), destino(), MetodoArredondamento.TRUNCAMENTO);
        assertSame(MetodoArredondamento.TRUNCAMENTO, comTruncamento.getArredondamento());
        Dinheiro herdada = valorDeOrigem()
                .comArredondamento(MetodoArredondamento.PARA_CIMA)
                .converter(conversao(), destino());
        assertSame(MetodoArredondamento.PARA_CIMA, herdada.getArredondamento());
    }

    @Test
    void rejeitaArgumentosNulosComMensagemEstatica() {
        assertEquals(
                "A conversão monetária não pode ser nula.",
                assertThrowsExactly(
                                NullPointerException.class,
                                () -> valorDeOrigem().converter((ConversaoMonetaria) null, destino()))
                        .getMessage());
        assertEquals(
                "A moeda de destino não pode ser nula.",
                assertThrowsExactly(NullPointerException.class, () -> valorDeOrigem().converter(conversao(), null))
                        .getMessage());
        assertEquals(
                "A política de arredondamento não pode ser nula.",
                assertThrowsExactly(
                                NullPointerException.class,
                                () -> valorDeOrigem().converter(conversao(), destino(), null))
                        .getMessage());
    }

    @Test
    void rejeitaDestinoDivergenteOuOrigemNaoSuportada() {
        assertThrowsExactly(
                IllegalArgumentException.class, () -> valorDeOrigem().converter(conversao(), destinoNaoSuportado()));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> valorDeOrigemNaoSuportada().converter(conversao(), destino()));
    }

    @Test
    void estrategiaRecebeValorDestinoEPoliticaSolicitados() {
        AtomicReference<Object[]> recebido = new AtomicReference<>();
        ConversaoMonetaria espia = (valor, dest, arredondamento) -> {
            recebido.set(new Object[] {valor, dest, arredondamento});
            return conversao().converter(valor, dest, arredondamento);
        };
        Dinheiro origem = valorDeOrigem();
        Moeda alvo = destino();
        origem.converter(espia, alvo, MetodoArredondamento.PISO);
        assertSame(origem, recebido.get()[0]);
        assertSame(alvo, recebido.get()[1]);
        assertSame(MetodoArredondamento.PISO, recebido.get()[2]);
    }

    @Test
    void nucleoRejeitaRetornoNuloOuDeOutraMoedaDaEstrategia() {
        ConversaoMonetaria nula = (valor, dest, arredondamento) -> null;
        IllegalArgumentException semResultado = assertThrowsExactly(
                IllegalArgumentException.class, () -> valorDeOrigem().converter(nula, destino()));
        assertEquals("A conversão devolveu um resultado nulo ou de moeda diferente da de destino.", semResultado.getMessage());

        ConversaoMonetaria outraMoeda = (valor, dest, arredondamento) -> valor;
        IllegalArgumentException divergente = assertThrowsExactly(
                IllegalArgumentException.class, () -> valorDeOrigem().converter(outraMoeda, destino()));
        assertEquals("A conversão devolveu um resultado nulo ou de moeda diferente da de destino.", divergente.getMessage());
    }
}
