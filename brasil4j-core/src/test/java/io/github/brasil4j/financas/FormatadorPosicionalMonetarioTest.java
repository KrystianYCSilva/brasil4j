package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormatadorPosicionalMonetarioTest {

    @Nested
    class ContratoApresentacaoCnab15 extends ApresentacaoMonetariaContractTest {
        @Override
        protected ApresentacaoMonetaria apresentacao() {
            return FormatadorPosicionalMonetario.deLargura(15);
        }

        @Override
        protected Dinheiro valorValido() {
            return Real.de("1234.56");
        }

        @Override
        protected String saidaEsperada() {
            return "000000000123456";
        }

        @Override
        protected List<Dinheiro> valoresForaDoDominio() {
            return Arrays.asList(Real.de("-0.01"), Real.de("10000000000000.00"));
        }
    }

    @Nested
    class ContratoLeitorCnab15 extends LeitorMonetarioContractTest {
        @Override
        protected LeitorMonetario leitor() {
            return FormatadorPosicionalMonetario.deLargura(15);
        }

        @Override
        protected String entradaReaisValida() {
            return "000000000123456";
        }

        @Override
        protected Real realEsperado() {
            return Real.de("1234.56");
        }
    }

    @Test
    void formataELeDe1A64PosicoesComZero19E38DigitosSemLongOverflow() {
        assertThrowsExactly(IllegalArgumentException.class, () -> FormatadorPosicionalMonetario.deLargura(0));
        assertThrowsExactly(IllegalArgumentException.class, () -> FormatadorPosicionalMonetario.deLargura(65));

        FormatadorPosicionalMonetario cnab15 = FormatadorPosicionalMonetario.deLargura(15);
        FormatadorPosicionalMonetario cnab15Copia = FormatadorPosicionalMonetario.deLargura(15);
        FormatadorPosicionalMonetario cnab64 = FormatadorPosicionalMonetario.deLargura(64);

        assertEquals(15, cnab15.getLargura());
        assertEquals(cnab15, cnab15);
        assertEquals(cnab15, cnab15Copia);
        assertNotEquals(cnab15, "cnab");
        assertNotEquals(cnab15, cnab64);
        assertEquals(cnab15.hashCode(), cnab15Copia.hashCode());
        assertNotEquals(0, cnab15.hashCode());
        assertTrue(cnab15.toString().contains("15"));

        assertEquals("000000000000000", cnab15.formatar(Real.ZERO));
        assertEquals(Real.ZERO, cnab15.lerReais("000000000000000"));
        assertEquals(Dolar.de("50.25"), cnab15.lerDolares("000000000005025"));
        assertEquals(Euro.de("50.25"), cnab15.lerEuros("000000000005025"));

        // 19 noves e 38 noves em largura 64 (A2)
        FormatadorPosicionalMonetario cnab19 = FormatadorPosicionalMonetario.deLargura(19);
        Real r19 = Real.exato("99999999999999999.99");
        assertEquals("9999999999999999999", cnab19.formatar(r19));
        assertEquals(r19, cnab19.lerReais("9999999999999999999"));

        Real r38 = Real.exato(new BigDecimal(new BigInteger("99999999999999999999999999999999999999"), 2));
        String campo64 = cnab64.formatar(r38);
        assertEquals(64, campo64.length());
        assertEquals(r38, cnab64.lerReais(campo64));

        // 39 dígitos significativos em largura 64 deve lançar IllegalArgumentException (nunca ArithmeticException!)
        String trintaENoveEm64 = "0000000000000000000000000100000000000000000000000000000000000000";
        assertEquals(64, trintaENoveEm64.length());
        assertThrowsExactly(IllegalArgumentException.class, () -> cnab64.lerReais(trintaENoveEm64));

        // Estouro de largura na formatação (1234.56 tem 6 dígitos > largura 5)
        FormatadorPosicionalMonetario cnab5 = FormatadorPosicionalMonetario.deLargura(5);
        assertThrowsExactly(IllegalArgumentException.class, () -> cnab5.formatar(Real.de("1234.56")));

        // Moeda de 0 casas (JPY) e 3 casas (KWD)
        Moeda jpy = Moeda.deIso("JPY", 0);
        assertEquals("00125", cnab5.formatar(Dinheiro.exato("125", jpy)));
        assertEquals(Dinheiro.exato("125", jpy), cnab5.lerMoeda("00125", jpy));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "00000000012345",
                "0000000001234567",
                "-00000000123456",
                "+00000000123456",
                "00000000012345A",
                " 00000000123456",
                "00000000012345６"
            })
    void rejeitaCamposComLarguraDivergenteSinalOuDigitosNaoAsciiSemEcoarEntrada(String campoInvalido) {
        FormatadorPosicionalMonetario cnab15 = FormatadorPosicionalMonetario.deLargura(15);
        IllegalArgumentException ex =
                assertThrowsExactly(IllegalArgumentException.class, () -> cnab15.lerReais(campoInvalido));
        assertFalse(ex.getMessage().contains(campoInvalido.trim()));
    }

    @Test
    void campoPosicionalNaoCarregaAEscalaEOChamadorDeveCasarLarguraEEscala() {
        // O campo é inteiro em unidades mínimas implícitas: a escala vem da Moeda de quem formata/lê,
        // não do formatador. Um valor com 3 casas cabe na mesma largura e seria lido 10x maior com 2 casas
        // (Spec 012, revisão 5, achado 7). Este teste documenta e fixa o comportamento.
        FormatadorPosicionalMonetario cnab = FormatadorPosicionalMonetario.deLargura(15);
        Moeda tresCasas = Moeda.deIso("KWD", 3);
        Dinheiro tresDecimais = Dinheiro.exato("12.340", tresCasas);

        String campo = cnab.formatar(tresDecimais);
        assertEquals("000000000012340", campo);

        assertEquals(tresDecimais, cnab.lerMoeda(campo, tresCasas));
        Dinheiro lidoComDuasCasas = cnab.lerMoeda(campo, Moeda.BRL);
        assertEquals(Real.de("123.40"), lidoComDuasCasas);
    }
}
