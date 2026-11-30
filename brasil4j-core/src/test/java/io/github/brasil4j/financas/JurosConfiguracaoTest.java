package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Spec 013, T022: configuração imutável de {@link Juros} por <i>withers</i> (research D17). */
class JurosConfiguracaoTest {
    private static final MathContext TETO_34 = new MathContext(34, RoundingMode.CEILING);

    @Test
    void padraoUsaDecimal128EAsRegrasPadrao() {
        assertEquals(MathContext.DECIMAL128, Juros.PADRAO.getPrecisaoIntermediaria());
        assertEquals(Juros.PADRAO, Juros.com(MathContext.DECIMAL128));
        assertEquals(Juros.PADRAO,
                Juros.PADRAO.comRegraPrazo(Juros.REGRA_PRAZO_PADRAO).comRegraFatorSimples(Juros.REGRA_FATOR_SIMPLES_PADRAO));
    }

    @Test
    void comEhAtalhoSobreOPadrao() {
        Juros teto = Juros.com(TETO_34);
        assertEquals(TETO_34, teto.getPrecisaoIntermediaria());
        assertEquals(Juros.PADRAO.comPrecisaoIntermediaria(TETO_34), teto);
        assertEquals(1, Juros.com(new MathContext(1, RoundingMode.HALF_UP)).getPrecisaoIntermediaria().getPrecision());
        assertEquals(90, Juros.com(new MathContext(90, RoundingMode.FLOOR)).getPrecisaoIntermediaria().getPrecision());
    }

    @Test
    void contextoInvalidoUsaAsMensagensDaCalculadora() {
        assertEquals("O MathContext intermediário não pode ser nulo.",
                assertThrowsExactly(NullPointerException.class, () -> Juros.com(null)).getMessage());
        assertEquals("O MathContext intermediário não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.comPrecisaoIntermediaria(null)).getMessage());
        String precisao = "A precisão do MathContext intermediário deve estar entre 1 e 90 dígitos.";
        assertEquals(precisao, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.com(MathContext.UNLIMITED)).getMessage());
        assertEquals(precisao, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.com(new MathContext(91))).getMessage());
        assertEquals("RoundingMode.UNNECESSARY não é permitido no MathContext intermediário.",
                assertThrowsExactly(IllegalArgumentException.class,
                        () -> Juros.com(new MathContext(34, RoundingMode.UNNECESSARY))).getMessage());
    }

    @Test
    void regrasNulasLancamNullPointerException() {
        assertEquals("A regra de domínio não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.comRegraPrazo(null)).getMessage());
        assertEquals("A regra de domínio não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.comRegraFatorSimples(null)).getMessage());
    }

    @Test
    void withersSaoImutaveisEPreservamOsDemaisCampos() {
        RegraDominio<Prazo> prazoLivre = RegraDominio.aceitarTudo();
        RegraDominio<BigDecimal> fatorLivre = RegraDominio.aceitarTudo();
        Juros configurado = Juros.com(TETO_34).comRegraPrazo(prazoLivre).comRegraFatorSimples(fatorLivre);
        assertEquals(MathContext.DECIMAL128, Juros.PADRAO.getPrecisaoIntermediaria());
        assertEquals(TETO_34, configurado.getPrecisaoIntermediaria());
        assertNotSame(Juros.PADRAO, configurado);

        Juros outraPrecisao = configurado.comPrecisaoIntermediaria(MathContext.DECIMAL64);
        assertEquals(MathContext.DECIMAL64, outraPrecisao.getPrecisaoIntermediaria());
        assertEquals(Juros.PADRAO.comPrecisaoIntermediaria(MathContext.DECIMAL64)
                .comRegraPrazo(prazoLivre).comRegraFatorSimples(fatorLivre), outraPrecisao);
        assertNotEquals(Juros.PADRAO.comPrecisaoIntermediaria(MathContext.DECIMAL64), outraPrecisao);
    }

    @Test
    void igualdadePorContextoEIdentidadeDasRegras() {
        RegraDominio<Prazo> prazoLivre = RegraDominio.aceitarTudo();
        Juros a = Juros.PADRAO.comRegraPrazo(prazoLivre);
        Juros b = Juros.PADRAO.comRegraPrazo(prazoLivre);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(a, a);
        assertNotEquals(a, Juros.PADRAO);
        assertNotEquals(Juros.PADRAO.comRegraPrazo(p -> java.util.Optional.empty()),
                Juros.PADRAO.comRegraPrazo(p -> java.util.Optional.empty()));
        assertNotEquals(Juros.PADRAO, Juros.PADRAO.comRegraFatorSimples(RegraDominio.aceitarTudo()));
        assertNotEquals(Juros.PADRAO, Juros.com(TETO_34));
        assertNotEquals(Juros.PADRAO.hashCode(), Juros.com(TETO_34).hashCode());
        assertFalse(Juros.PADRAO.equals("Juros"));
        assertFalse(Juros.PADRAO.equals(null));
    }

    @Test
    void textoNaoExpoeEntradas() {
        assertEquals("Juros[precisao=precision=34 roundingMode=HALF_EVEN]", Juros.PADRAO.toString());
        assertTrue(Juros.com(TETO_34).toString().contains("CEILING"));
    }

    @Test
    void padraoECom128SaoAMesmaInstancia() {
        assertSame(Juros.PADRAO, Juros.com(MathContext.DECIMAL128));
    }
}
