package io.github.brasil4j.financas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Contrato reutilizável para implementações de {@link LeitorMonetario} (TQ-3):
 * aceitação de entrada canônica, retenção da política de arredondamento e rejeição estrita sem eco da entrada (V.4).
 */
public abstract class LeitorMonetarioContractTest {

    /** @return leitor sob teste */
    protected abstract LeitorMonetario leitor();

    /** @return texto canônico válido em Reais */
    protected abstract String entradaReaisValida();

    /** @return valor em Reais correspondente a {@link #entradaReaisValida()} */
    protected abstract Real realEsperado();

    @Test
    void interpretaEntradaCanonicaERetemPoliticaDeArredondamento() {
        Real padrao = leitor().lerReais(entradaReaisValida());
        assertEquals(realEsperado(), padrao);
        assertSame(MetodoArredondamento.ABNT_NBR_5891, padrao.getArredondamento());

        Real comPolitica = leitor().lerReais(entradaReaisValida(), MetodoArredondamento.FINANCEIRO);
        assertEquals(realEsperado(), comPolitica);
        assertSame(MetodoArredondamento.FINANCEIRO, comPolitica.getArredondamento());

        Dinheiro viaMoeda = leitor().lerMoeda(entradaReaisValida(), Moeda.BRL);
        assertEquals(realEsperado(), viaMoeda);
    }

    @ParameterizedTest
    @NullSource
    void rejeitaTextoNuloComNullPointerException(String ausente) {
        assertThrowsExactly(NullPointerException.class, () -> leitor().lerReais(ausente));
    }

    @ParameterizedTest
    @EmptySource
    void rejeitaTextoVazioComIllegalArgumentException(String vazio) {
        assertThrowsExactly(IllegalArgumentException.class, () -> leitor().lerReais(vazio));
    }

    @ParameterizedTest
    @ValueSource(strings = {"SENTINELA-INVALIDA-98765", "   ", "\t", "１２３"})
    void rejeitaFormatoInvalidoSemEcoarEntradaNaMensagem(String invalida) {
        IllegalArgumentException erro =
                assertThrowsExactly(IllegalArgumentException.class, () -> leitor().lerReais(invalida));
        assertNotNull(erro.getMessage());
        assertFalse(erro.getMessage().contains(invalida.trim().isEmpty() ? "SENTINELA" : invalida));
    }

    @Test
    void rejeitaMoedaOuPoliticaNula() {
        assertThrowsExactly(
                NullPointerException.class, () -> leitor().lerMoeda(entradaReaisValida(), null));
        assertThrowsExactly(
                NullPointerException.class,
                () -> leitor().lerMoeda(entradaReaisValida(), Moeda.BRL, null));
        assertThrowsExactly(
                NullPointerException.class,
                () -> leitor().lerReais(entradaReaisValida(), null));
    }
}
