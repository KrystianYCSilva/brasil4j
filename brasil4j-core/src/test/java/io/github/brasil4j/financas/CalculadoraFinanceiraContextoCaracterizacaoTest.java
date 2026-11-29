package io.github.brasil4j.financas;

import java.math.MathContext;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Caracterização (TQ-2, Spec 013 T013) da validação de {@link MathContext} de {@link CalculadoraFinanceira} na forma
 * pós-Spec 015, fixada antes da extração para {@code ValidacaoContexto}: tipos e mensagens exatas.
 */
class CalculadoraFinanceiraContextoCaracterizacaoTest {
    private static final MetodoArredondamento ABNT = MetodoArredondamento.ABNT_NBR_5891;

    @Test
    void contextoNuloLancaNullPointerExceptionComMensagemEstatica() {
        NullPointerException erro =
                assertThrowsExactly(NullPointerException.class, () -> CalculadoraFinanceira.de(ABNT, null));
        assertEquals("O MathContext intermediário não pode ser nulo.", erro.getMessage());
    }

    @Test
    void precisaoForaDe1a90LancaIllegalArgumentException() {
        String mensagem = "A precisão do MathContext intermediário deve estar entre 1 e 90 dígitos.";
        assertEquals(mensagem, assertThrowsExactly(IllegalArgumentException.class,
                () -> CalculadoraFinanceira.de(ABNT, MathContext.UNLIMITED)).getMessage());
        assertEquals(mensagem, assertThrowsExactly(IllegalArgumentException.class,
                () -> CalculadoraFinanceira.de(ABNT, new MathContext(91, RoundingMode.HALF_EVEN))).getMessage());
    }

    @Test
    void unnecessaryLancaIllegalArgumentException() {
        IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class,
                () -> CalculadoraFinanceira.de(ABNT, new MathContext(16, RoundingMode.UNNECESSARY)));
        assertEquals("RoundingMode.UNNECESSARY não é permitido no MathContext intermediário.", erro.getMessage());
    }

    @Test
    void fronteirasAceitasEPadraoCompartilhado() {
        assertEquals(1, CalculadoraFinanceira.de(ABNT, new MathContext(1, RoundingMode.FLOOR))
                .getPrecisaoIntermediaria().getPrecision());
        assertEquals(90, CalculadoraFinanceira.de(ABNT, new MathContext(90, RoundingMode.CEILING))
                .getPrecisaoIntermediaria().getPrecision());
        assertSame(CalculadoraFinanceira.PADRAO, CalculadoraFinanceira.de(ABNT, MathContext.DECIMAL128));
    }

    @Test
    void politicaNulaEhVerificadaAntesDoContexto() {
        NullPointerException erro =
                assertThrowsExactly(NullPointerException.class, () -> CalculadoraFinanceira.de(null, null));
        assertEquals("A política de arredondamento não pode ser nula.", erro.getMessage());
    }
}
