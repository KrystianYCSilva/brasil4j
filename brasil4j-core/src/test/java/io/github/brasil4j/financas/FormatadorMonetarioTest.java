package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormatadorMonetarioTest {

    @Nested
    class ContratoApresentacaoPtBr extends ApresentacaoMonetariaContractTest {
        @Override
        protected ApresentacaoMonetaria apresentacao() {
            return FormatadorMonetario.PT_BR;
        }

        @Override
        protected Dinheiro valorValido() {
            return Real.de("1234.56");
        }

        @Override
        protected String saidaEsperada() {
            return "R$ 1.234,56";
        }
    }

    @Nested
    class ContratoLeitorPtBr extends LeitorMonetarioContractTest {
        @Override
        protected LeitorMonetario leitor() {
            return FormatadorMonetario.PT_BR;
        }

        @Override
        protected String entradaReaisValida() {
            return "R$ 1.234,56";
        }

        @Override
        protected Real realEsperado() {
            return Real.de("1234.56");
        }
    }

    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            value = {
                "0.00 | R$ 0,00 | R$ 0,00 | 0,00 | 0,00 | 0.00",
                "0.05 | R$ 0,05 | R$ 0,05 | 0,05 | 0,05 | 0.05",
                "1234.56 | R$ 1.234,56 | R$ 1.234,56 | 1.234,56 | 1234,56 | 1234.56",
                "-1234.56 | -R$ 1.234,56 | (R$ 1.234,56) | -1.234,56 | SEM_SINAL | -1234.56",
                "1000000.00 | R$ 1.000.000,00 | R$ 1.000.000,00 | 1.000.000,00 | 1000000,00 | 1000000.00"
            })
    void perfisPreConfiguradosGarantemEspacoAscii0x20EBijecaoEstrita(
            String canonico,
            String ptBr,
            String contabil,
            String numeroPtBr,
            String sped,
            String decimalPonto) {
        Real valor = Real.exato(canonico);

        assertEquals(ptBr, FormatadorMonetario.PT_BR.formatar(valor));
        assertArrayEquals(
                ptBr.getBytes(StandardCharsets.UTF_8),
                FormatadorMonetario.PT_BR.formatar(valor).getBytes(StandardCharsets.UTF_8));
        assertFalse(FormatadorMonetario.PT_BR.formatar(valor).contains("\u00A0"));

        assertEquals(contabil, FormatadorMonetario.CONTABIL_PT_BR.formatar(valor));
        assertEquals(numeroPtBr, FormatadorMonetario.NUMERO_PT_BR.formatar(valor));
        if (!"SEM_SINAL".equals(sped)) {
            assertEquals(sped, FormatadorMonetario.SPED.formatar(valor));
        }
        assertEquals(decimalPonto, FormatadorMonetario.DECIMAL_PONTO.formatar(valor));

        assertEquals(valor, FormatadorMonetario.PT_BR.lerReais(ptBr));
        assertEquals(valor, FormatadorMonetario.CONTABIL_PT_BR.lerReais(contabil));
        assertEquals(valor, FormatadorMonetario.NUMERO_PT_BR.lerReais(numeroPtBr));
        if (!"SEM_SINAL".equals(sped)) {
            assertEquals(valor, FormatadorMonetario.SPED.lerReais(sped));
        }
        assertEquals(valor, FormatadorMonetario.DECIMAL_PONTO.lerReais(decimalPonto));
    }

    // Os vetores de espaço Unicode não ASCII (NBSP, U+1680, U+2000..) migraram para
    // MoedaSimboloInjetavelTest: a moeda os rejeita no repertório padrão e só os aceita por regra do consumidor.
    @ParameterizedTest
    @ValueSource(strings = {" X", "X "})
    void simboloComEspacoNasBordasEhRejeitadoNoFormatadorDeFormaPortavelEntreJdks(String simbolo) {
        // Espaço ASCII é aceito pela moeda (repertório padrão) e rejeitado pela moldura do formatador (IV.1).
        Moeda moeda = Moeda.de("ESP", 2, simbolo);
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.PT_BR.formatar(Dinheiro.exato("42.10", moeda)));
        assertThrowsExactly(
                IllegalArgumentException.class, () -> FormatadorMonetario.PT_BR.lerMoeda("X 42,10", moeda));
        assertEquals("42,10", FormatadorMonetario.NUMERO_PT_BR.formatar(Dinheiro.exato("42.10", moeda)));
    }

    @Test
    void spedRejeitaValoresNegativosNaFormatacaoSemEcoarOValor() {
        // Guia Prático da EFD-ICMS/IPI: campos numéricos com decimais não admitem sinal (Spec 012, revisão 5, achado 1).
        Real negativo = Real.exato("-1234.56");
        IllegalArgumentException ex = assertThrowsExactly(
                IllegalArgumentException.class, () -> FormatadorMonetario.SPED.formatar(negativo));
        assertFalse(ex.getMessage().contains("1234"));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.SPED.formatar(Dinheiro.exato("-1", Moeda.deIso("JPY", 0))));
        assertThrowsExactly(NullPointerException.class, () -> FormatadorMonetario.SPED.formatar(null));
        assertEquals("0,00", FormatadorMonetario.SPED.formatar(Real.exato("0.00")));
    }

    @Test
    void spedRejeitaSinalNaLeituraInclusiveMenosEMais() {
        for (String comSinal : new String[] {"-1234,56", "+1234,56", "-0,00", "(1234,56)"}) {
            assertThrowsExactly(
                    IllegalArgumentException.class, () -> FormatadorMonetario.SPED.lerReais(comSinal));
        }
        assertEquals(Real.exato("1234.56"), FormatadorMonetario.SPED.lerReais("1234,56"));
    }

    @Test
    void sinalAlgebricoPermaneceDisponivelNosPerfisGenericosEPeloBuilder() {
        Real negativo = Real.exato("-1234.56");
        FormatadorMonetario semMilharComVirgula = FormatadorMonetario.builder()
                .exibicaoSimbolo(ExibicaoSimboloMonetario.NENHUM)
                .agrupamentoMilhar(AgrupamentoMilharMonetario.NENHUM)
                .build();
        assertEquals("-1234,56", semMilharComVirgula.formatar(negativo));
        assertEquals(negativo, semMilharComVirgula.lerReais("-1234,56"));
        assertEquals("-1234.56", FormatadorMonetario.DECIMAL_PONTO.formatar(negativo));
        assertEquals("-1.234,56", FormatadorMonetario.NUMERO_PT_BR.formatar(negativo));
        assertNotEquals(FormatadorMonetario.SPED, semMilharComVirgula);
        assertTrue(FormatadorMonetario.SPED.toString().contains("negativo=REJEITADO"));
        assertFalse(FormatadorMonetario.SPED.toString().contains("semSinal"));
        assertTrue(semMilharComVirgula.toString().contains("negativo=SINAL_ANTES_DO_SIMBOLO"));
    }

    @Test
    void builderConfiguracoesMoedasDe0_2_3CasasSimbolosEspeciaisE38Digitos() {
        // Builder padrão equivale a PT_BR
        FormatadorMonetario padraoBuilder = FormatadorMonetario.builder().build();
        assertEquals(FormatadorMonetario.PT_BR, padraoBuilder);
        assertEquals(FormatadorMonetario.PT_BR, FormatadorMonetario.PT_BR);
        assertNotEquals(FormatadorMonetario.PT_BR, "formatador");
        assertNotEquals(FormatadorMonetario.PT_BR, FormatadorMonetario.SPED);
        assertEquals(FormatadorMonetario.PT_BR.hashCode(), padraoBuilder.hashCode());
        assertNotEquals(0, padraoBuilder.hashCode());
        assertEquals(ExibicaoSimboloMonetario.SIMBOLO_COM_ESPACO, padraoBuilder.getExibicaoSimbolo());
        assertEquals(AgrupamentoMilharMonetario.PONTO, padraoBuilder.getAgrupamentoMilhar());
        assertEquals(SeparadorDecimalMonetario.VIRGULA, padraoBuilder.getSeparadorDecimal());
        assertEquals(FormatoNegativoMonetario.SINAL_ANTES_DO_SIMBOLO, padraoBuilder.getFormatoNegativo());
        assertTrue(padraoBuilder.toString().contains("SIMBOLO_COM_ESPACO"));

        // SINAL_APOS_O_SIMBOLO + CODIGO_COM_ESPACO + milhar VIRGULA + decimal PONTO
        FormatadorMonetario intlApos = FormatadorMonetario.builder()
                .exibicaoSimbolo(ExibicaoSimboloMonetario.CODIGO_COM_ESPACO)
                .agrupamentoMilhar(AgrupamentoMilharMonetario.VIRGULA)
                .separadorDecimal(SeparadorDecimalMonetario.PONTO)
                .formatoNegativo(FormatoNegativoMonetario.SINAL_APOS_O_SIMBOLO)
                .build();
        assertEquals("USD -1,234.56", intlApos.formatar(Dolar.de("-1234.56")));
        assertEquals(Dolar.de("-1234.56"), intlApos.lerDolares("USD -1,234.56"));
        assertEquals(
                Dolar.de("-1234.56"),
                intlApos.lerDolares("USD -1,234.56", MetodoArredondamento.FINANCEIRO));
        assertEquals("EUR 9,876.54", intlApos.formatar(Euro.de("9876.54")));
        assertEquals(Euro.de("9876.54"), intlApos.lerEuros("EUR 9,876.54"));
        assertSame(
                MetodoArredondamento.TRUNCAMENTO,
                intlApos.lerEuros("EUR 9,876.54", MetodoArredondamento.TRUNCAMENTO).getArredondamento());

        // Combinações inválidas no Builder
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.builder()
                        .agrupamentoMilhar(AgrupamentoMilharMonetario.PONTO)
                        .separadorDecimal(SeparadorDecimalMonetario.PONTO)
                        .build());
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.builder()
                        .agrupamentoMilhar(AgrupamentoMilharMonetario.VIRGULA)
                        .separadorDecimal(SeparadorDecimalMonetario.VIRGULA)
                        .build());
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.builder()
                        .exibicaoSimbolo(ExibicaoSimboloMonetario.NENHUM)
                        .formatoNegativo(FormatoNegativoMonetario.SINAL_APOS_O_SIMBOLO)
                        .build());
        assertThrowsExactly(NullPointerException.class, () -> FormatadorMonetario.builder().exibicaoSimbolo(null));
        assertThrowsExactly(NullPointerException.class, () -> FormatadorMonetario.builder().agrupamentoMilhar(null));
        assertThrowsExactly(NullPointerException.class, () -> FormatadorMonetario.builder().separadorDecimal(null));
        assertThrowsExactly(NullPointerException.class, () -> FormatadorMonetario.builder().formatoNegativo(null));

        // Moedas de 0 casas (JPY) e 3 casas (KWD)
        Moeda jpy = Moeda.deIso("JPY", 0);
        Dinheiro ienes = Dinheiro.exato("1234567", jpy);
        assertEquals("JPY 1.234.567", FormatadorMonetario.PT_BR.formatar(ienes));
        assertEquals("1234567", FormatadorMonetario.SPED.formatar(ienes));
        assertEquals(ienes, FormatadorMonetario.PT_BR.lerMoeda("JPY 1.234.567", jpy));
        assertEquals(ienes, FormatadorMonetario.SPED.lerMoeda("1234567", jpy));

        Moeda kwd = Moeda.deIso("KWD", 3);
        Dinheiro dinares = Dinheiro.exato("-1234.567", kwd);
        assertEquals("(KWD 1.234,567)", FormatadorMonetario.CONTABIL_PT_BR.formatar(dinares));
        assertEquals(dinares, FormatadorMonetario.CONTABIL_PT_BR.lerMoeda("(KWD 1.234,567)", kwd));

        // Símbolos customizados com dígitos, parênteses e hífens + normalização canônica de BRL (M3)
        for (String simboloEspecial : new String[] {"R1", "(X)", "X-", "-"}) {
            Moeda mEsp = Moeda.de("ESP", 2, simboloEspecial);
            Dinheiro pos = Dinheiro.exato("42.10", mEsp);
            Dinheiro neg = Dinheiro.exato("-42.10", mEsp);
            for (FormatadorMonetario fmt : new FormatadorMonetario[] {
                FormatadorMonetario.PT_BR, FormatadorMonetario.CONTABIL_PT_BR
            }) {
                assertEquals(pos, fmt.lerMoeda(fmt.formatar(pos), mEsp));
                assertEquals(neg, fmt.lerMoeda(fmt.formatar(neg), mEsp));
            }
        }
        Moeda brlSimboloAlternativo = Moeda.de("BRL", 2, "BRL");
        assertEquals(
                Real.de("10.00"),
                FormatadorMonetario.PT_BR.lerMoeda("R$ 10,00", brlSimboloAlternativo));

        // Símbolos com NBSP (\u00A0) ou espaço nas bordas são rejeitados em SIMBOLO_COM_ESPACO (ida e volta simétrica)
        Moeda mNbsp = Moeda.de("ESP", 2, "X\u00A0Y", RegraDominio.aceitarTudo());
        Moeda mBorda = Moeda.de("ESP", 2, " X");
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.PT_BR.formatar(Dinheiro.exato("42.10", mNbsp)));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.PT_BR.lerMoeda("X\u00A0Y 42,10", mNbsp));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.PT_BR.formatar(Dinheiro.exato("42.10", mBorda)));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.PT_BR.lerMoeda(" X 42,10", mBorda));
        // Em perfil sem símbolo (NUMERO_PT_BR / SPED), a moeda continua formatável normalmente:
        assertEquals("42,10", FormatadorMonetario.SPED.formatar(Dinheiro.exato("42.10", mNbsp)));

        // 19 noves e 38 noves via BigInteger sem longValueExact() (A2)
        String noves19 = "99999999999999999.99";
        Real r19 = Real.exato(noves19);
        assertEquals(r19, FormatadorMonetario.PT_BR.lerReais(FormatadorMonetario.PT_BR.formatar(r19)));

        BigDecimal bd38 = new BigDecimal(new BigInteger("99999999999999999999999999999999999999"), 2);
        Real r38 = Real.exato(bd38);
        String r38Fmt = FormatadorMonetario.PT_BR.formatar(r38);
        assertEquals(r38, FormatadorMonetario.PT_BR.lerReais(r38Fmt));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "-R$ 0,00",
                "R$ -0,00",
                "(R$ 0,00)",
                "+R$ 10,00",
                "R$ +10,00",
                "R$\u00A01.234,56",
                " R$ 10,00",
                "R$ 10,00 ",
                "R$ 01,00",
                "R$ 00,00",
                "R$ 000.123,45",
                "R$ 1.23,45",
                "R$ .123,45",
                "R$ 1..234,56",
                "R$ 1234,56",
                "R$ 10,5",
                "R$ 10,500",
                "R$ 10",
                "R$ ,50",
                "US$ 10,00",
                "R$ 10,0A",
                "R$ 10,０0"
            })
    void leituraEstritaRejeitaFormasNaoCanonicasSemEcoarEntrada(String malformado) {
        IllegalArgumentException ex = assertThrowsExactly(
                IllegalArgumentException.class, () -> FormatadorMonetario.PT_BR.lerReais(malformado));
        assertFalse(ex.getMessage().contains(malformado.trim()));
    }

    @Test
    void rejeitaEntradaAcimaDe128CaracteresOuAcimaDe38DigitosSignificativos() {
        String maisDe128 = "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789012345678901234567890"
                + "12345678901234567890123456789,00";
        assertTrue(maisDe128.length() > 128);
        assertThrowsExactly(
                IllegalArgumentException.class, () -> FormatadorMonetario.SPED.lerReais(maisDe128));

        // 39 dígitos significativos no SPED (comprimento 40 <= 128) -> deve lançar IllegalArgumentException
        String trintaENoveDigitos = "1000000000000000000000000000000000000,00";
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.SPED.lerReais(trintaENoveDigitos));

        // Moeda de 0 casas não aceita separador decimal
        Moeda jpy = Moeda.deIso("JPY", 0);
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.SPED.lerMoeda("100,0", jpy));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.SPED.lerReais("-0,00"));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.CONTABIL_PT_BR.lerReais("(R$ 0,00)"));
    }

    private static FormatadorMonetario rejeitado(ExibicaoSimboloMonetario exibicao, AgrupamentoMilharMonetario milhar) {
        return FormatadorMonetario.builder()
                .exibicaoSimbolo(exibicao)
                .agrupamentoMilhar(milhar)
                .separadorDecimal(SeparadorDecimalMonetario.VIRGULA)
                .formatoNegativo(FormatoNegativoMonetario.REJEITADO)
                .build();
    }

    @Test
    void builderComRejeitadoEhIgualAoSpedEDevolveAConstante() {
        FormatadorMonetario equivalente =
                rejeitado(ExibicaoSimboloMonetario.NENHUM, AgrupamentoMilharMonetario.NENHUM);
        assertSame(FormatadorMonetario.SPED, equivalente);
        assertEquals(FormatadorMonetario.SPED, equivalente);
        assertEquals(FormatadorMonetario.SPED.hashCode(), equivalente.hashCode());
        assertEquals(FormatoNegativoMonetario.REJEITADO, FormatadorMonetario.SPED.getFormatoNegativo());
    }

    @Test
    void rejeitadoRejeitaNegativoNaFormatacaoComMensagemEstatica() {
        FormatadorMonetario comSimbolo =
                rejeitado(ExibicaoSimboloMonetario.SIMBOLO_COM_ESPACO, AgrupamentoMilharMonetario.PONTO);
        IllegalArgumentException erro = assertThrowsExactly(
                IllegalArgumentException.class, () -> comSimbolo.formatar(Real.exato("-1234.56")));
        assertEquals("Este perfil não admite sinal: valores negativos são rejeitados.", erro.getMessage());
        assertEquals("R$ 1.234,56", comSimbolo.formatar(Real.exato("1234.56")));
        assertEquals("R$ 0,00", comSimbolo.formatar(Real.exato("0.00")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-R$ 1,00", "R$ -1,00", "+R$ 1,00", "R$ +1,00", "(R$ 1,00)", "R$ (1,00)", "R$ 1,00-"})
    void rejeitadoRejeitaSinalEParentesesNaLeituraComSimboloEAgrupamento(String texto) {
        FormatadorMonetario comSimbolo =
                rejeitado(ExibicaoSimboloMonetario.SIMBOLO_COM_ESPACO, AgrupamentoMilharMonetario.PONTO);
        IllegalArgumentException erro =
                assertThrowsExactly(IllegalArgumentException.class, () -> comSimbolo.lerReais(texto));
        assertEquals("Representação textual monetária inválida para o formato configurado.", erro.getMessage());
        assertEquals(Real.exato("1234.56"), comSimbolo.lerReais("R$ 1.234,56"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"X-", "(X)", "-", "R1"})
    void rejeitadoFazIdaEVoltaComSimbolosLiteraisQueTemSinalOuParenteses(String simbolo) {
        Moeda moeda = Moeda.de("ESP", 2, simbolo);
        FormatadorMonetario formatador =
                rejeitado(ExibicaoSimboloMonetario.SIMBOLO_COM_ESPACO, AgrupamentoMilharMonetario.PONTO);
        Dinheiro valor = Dinheiro.exato("42.10", moeda);
        assertEquals(simbolo + " 42,10", formatador.formatar(valor));
        assertEquals(valor, formatador.lerMoeda(formatador.formatar(valor), moeda));
        assertThrowsExactly(
                IllegalArgumentException.class, () -> formatador.lerMoeda(simbolo + " -42,10", moeda));
        assertThrowsExactly(
                IllegalArgumentException.class, () -> formatador.lerMoeda("-" + simbolo + " 42,10", moeda));
    }

    @Test
    void rejeitadoCombinaComCodigoSemSimboloEComQualquerSeparador() {
        FormatadorMonetario comCodigo = FormatadorMonetario.builder()
                .exibicaoSimbolo(ExibicaoSimboloMonetario.CODIGO_COM_ESPACO)
                .separadorDecimal(SeparadorDecimalMonetario.PONTO)
                .agrupamentoMilhar(AgrupamentoMilharMonetario.NENHUM)
                .formatoNegativo(FormatoNegativoMonetario.REJEITADO)
                .build();
        assertEquals("BRL 1234.56", comCodigo.formatar(Real.exato("1234.56")));
        assertEquals(Real.exato("1234.56"), comCodigo.lerReais("BRL 1234.56"));
        assertThrowsExactly(IllegalArgumentException.class, () -> comCodigo.lerReais("BRL -1234.56"));
        assertThrowsExactly(IllegalArgumentException.class, () -> comCodigo.formatar(Real.exato("-0.01")));
    }
}
