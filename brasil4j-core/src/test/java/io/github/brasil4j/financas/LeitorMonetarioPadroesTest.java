package io.github.brasil4j.financas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Métodos {@code default} de {@link LeitorMonetario} diante de implementações de consumidor que devolvem
 * outro tipo de {@link Dinheiro} (Spec 012, revisão 5, achado 4): erro de contrato explícito, nunca
 * {@link ClassCastException}.
 */
class LeitorMonetarioPadroesTest {

    private static LeitorMonetario devolvendo(Dinheiro fixo) {
        return (texto, moeda, arredondamento) -> fixo;
    }

    @Test
    void devolveOTipoEsperadoQuandoOLeitorHonraOContrato() {
        Real real = Real.de("1.00");
        Dolar dolar = Dolar.de("2.00");
        Euro euro = Euro.de("3.00");
        assertSame(real, devolvendo(real).lerReais("x"));
        assertSame(dolar, devolvendo(dolar).lerDolares("x"));
        assertSame(euro, devolvendo(euro).lerEuros("x"));
        assertEquals(real, devolvendo(real).lerReais("x", MetodoArredondamento.FINANCEIRO));
    }

    @Test
    void lancaIllegalArgumentExceptionEstaticaQuandoOLeitorDevolveOutroTipoDeDinheiro() {
        Dolar dolar = Dolar.de("2.00");
        Real real = Real.de("1.00");

        IllegalArgumentException reais = assertThrowsExactly(
                IllegalArgumentException.class, () -> devolvendo(dolar).lerReais("SENTINELA-123"));
        assertThrowsExactly(IllegalArgumentException.class, () -> devolvendo(real).lerDolares("x"));
        assertThrowsExactly(IllegalArgumentException.class, () -> devolvendo(real).lerEuros("x"));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> devolvendo(dolar).lerReais("x", MetodoArredondamento.FINANCEIRO));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> devolvendo(real).lerDolares("x", MetodoArredondamento.FINANCEIRO));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> devolvendo(real).lerEuros("x", MetodoArredondamento.FINANCEIRO));
        assertEquals(false, reais.getMessage().contains("SENTINELA-123"));
    }

    @Test
    void lancaIllegalArgumentExceptionQuandoOLeitorDevolveNulo() {
        assertThrowsExactly(IllegalArgumentException.class, () -> devolvendo(null).lerReais("x"));
        assertThrowsExactly(IllegalArgumentException.class, () -> devolvendo(null).lerDolares("x"));
        assertThrowsExactly(IllegalArgumentException.class, () -> devolvendo(null).lerEuros("x"));
    }
}
