package io.github.brasil4j.financas;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Os atalhos {@code default} de {@link LeitorMonetario} validam os próprios argumentos (NPE estática) antes de
 * invocar o leitor do consumidor e o retorno nulo do leitor (IAE estática). Spec 015, revisão independente.
 */
class LeitorMonetarioAtalhosTest {

    private static final AtomicInteger CHAMADAS = new AtomicInteger();

    /** Leitor que ignora o texto: se recebesse nulo, aceitaria sem erro. */
    private static LeitorMonetario ignoraTexto() {
        return (texto, moeda, arredondamento) -> {
            CHAMADAS.incrementAndGet();
            return Dinheiro.de("1.00", moeda);
        };
    }

    private static void exigeNpe(String mensagem, org.junit.jupiter.api.function.Executable acao) {
        CHAMADAS.set(0);
        assertEquals(mensagem, assertThrowsExactly(NullPointerException.class, acao).getMessage());
        assertEquals(0, CHAMADAS.get(), "O leitor do consumidor não deveria ser invocado");
    }

    @Test
    void atalhosTipadosRejeitamTextoEPoliticaNulosSemInvocarOLeitor() {
        LeitorMonetario leitor = ignoraTexto();
        String texto = "O texto monetário não pode ser nulo.";
        String politica = "A política de arredondamento não pode ser nula.";
        exigeNpe(texto, () -> leitor.lerReais(null));
        exigeNpe(texto, () -> leitor.lerReais(null, MetodoArredondamento.ABNT_NBR_5891));
        exigeNpe(politica, () -> leitor.lerReais("1", null));
        exigeNpe(texto, () -> leitor.lerDolares(null));
        exigeNpe(politica, () -> leitor.lerDolares("1", null));
        exigeNpe(texto, () -> leitor.lerEuros(null));
        exigeNpe(politica, () -> leitor.lerEuros("1", null));
    }

    @Test
    void atalhoGenericoRejeitaTextoEMoedaNulosSemInvocarOLeitor() {
        LeitorMonetario leitor = ignoraTexto();
        exigeNpe("O texto monetário não pode ser nulo.", () -> leitor.lerMoeda(null, Moeda.BRL));
        exigeNpe("A moeda não pode ser nula.", () -> leitor.lerMoeda("1", null));
    }

    @Test
    void atalhoGenericoRejeitaRetornoNuloDoLeitorComMensagemEstatica() {
        LeitorMonetario nulo = (texto, moeda, arredondamento) -> null;
        IllegalArgumentException erro =
                assertThrowsExactly(IllegalArgumentException.class, () -> nulo.lerMoeda("1", Moeda.BRL));
        assertEquals("O leitor monetário devolveu um valor ausente.", erro.getMessage());
    }

    @Test
    void atalhosComArgumentosValidosContinuamDelegandoAoLeitor() {
        CHAMADAS.set(0);
        assertEquals(Real.de("1.00"), ignoraTexto().lerReais("qualquer"));
        assertEquals(Dolar.de("1.00"), ignoraTexto().lerDolares("qualquer"));
        assertEquals(Euro.de("1.00"), ignoraTexto().lerEuros("qualquer"));
        assertEquals(Real.de("1.00"), ignoraTexto().lerMoeda("qualquer", Moeda.BRL));
        assertEquals(4, CHAMADAS.get());
    }
}
