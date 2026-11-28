package io.github.brasil4j.financas;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Contrato reutilizável para implementações de {@link ApresentacaoMonetaria} (TQ-3):
 * determinismo, rejeição de nulo, rejeição de valores fora do domínio e ausência de eco em diagnósticos (V.4).
 */
public abstract class ApresentacaoMonetariaContractTest {

    /** @return instância sob teste */
    protected abstract ApresentacaoMonetaria apresentacao();

    /** @return valor válido aceito pela apresentação */
    protected abstract Dinheiro valorValido();

    /** @return saída textual esperada para {@link #valorValido()} */
    protected abstract String saidaEsperada();

    /** @return valores fora do domínio desta apresentação (vazio quando aceita qualquer {@link Dinheiro}) */
    protected List<Dinheiro> valoresForaDoDominio() {
        return Collections.emptyList();
    }

    @Test
    void formataValorValidoDeFormaDeterministica() {
        String primeira = apresentacao().formatar(valorValido());
        String segunda = apresentacao().formatar(valorValido());
        assertNotNull(primeira);
        assertFalse(primeira.isEmpty());
        assertEquals(saidaEsperada(), primeira);
        assertEquals(primeira, segunda);
    }

    @Test
    void rejeitaNuloComIllegalArgumentException() {
        assertThrowsExactly(IllegalArgumentException.class, () -> apresentacao().formatar(null));
    }

    @Test
    void rejeitaValoresForaDoDominioSemEcoarValorNaMensagem() {
        for (Dinheiro invalido : valoresForaDoDominio()) {
            String marcador = invalido.getValor().toPlainString();
            IllegalArgumentException erro = assertThrowsExactly(
                    IllegalArgumentException.class, () -> apresentacao().formatar(invalido));
            assertNotNull(erro.getMessage());
            assertFalse(erro.getMessage().contains(marcador));
        }
    }
}
