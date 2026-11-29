package io.github.brasil4j.financas;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExtensoMonetarioTest {

    @Nested
    class ContratoApresentacaoPadrao extends ApresentacaoMonetariaContractTest {
        @Override
        protected ApresentacaoMonetaria apresentacao() {
            return ExtensoMonetario.PADRAO;
        }

        @Override
        protected Dinheiro valorValido() {
            return Real.de("1234.56");
        }

        @Override
        protected String saidaEsperada() {
            return "mil duzentos e trinta e quatro reais e cinquenta e seis centavos";
        }

        @Override
        protected List<Dinheiro> valoresForaDoDominio() {
            return Arrays.asList(
                    Real.de("-0.01"),
                    Real.exato("1000000000000000000.00"),
                    Dinheiro.exato("10.00", Moeda.deIso("CHF", 2)),
                    Dinheiro.exato("1.0000", Moeda.deIso("CLF", 4)));
        }
    }

    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            value = {
                "0.00 | zero reais",
                "0.01 | um centavo",
                "0.12 | doze centavos",
                "0.50 | cinquenta centavos",
                "0.99 | noventa e nove centavos",
                "1.00 | um real",
                "1.01 | um real e um centavo",
                "2.00 | dois reais",
                "10.00 | dez reais",
                "11.00 | onze reais",
                "19.00 | dezenove reais",
                "20.00 | vinte reais",
                "21.00 | vinte e um reais",
                "100.00 | cem reais",
                "101.00 | cento e um reais",
                "115.00 | cento e quinze reais",
                "200.00 | duzentos reais",
                "230.00 | duzentos e trinta reais",
                "234.00 | duzentos e trinta e quatro reais",
                "999.99 | novecentos e noventa e nove reais e noventa e nove centavos",
                "1000.00 | mil reais",
                "1001.00 | mil e um reais",
                "1050.00 | mil e cinquenta reais",
                "1100.00 | mil e cem reais",
                "1200.00 | mil e duzentos reais",
                "1234.56 | mil duzentos e trinta e quatro reais e cinquenta e seis centavos",
                "2000.00 | dois mil reais",
                "100000.00 | cem mil reais",
                "100001.00 | cem mil e um reais",
                "100100.00 | cem mil e cem reais",
                "1000000.00 | um milhão de reais",
                "1000000.01 | um milhão de reais e um centavo",
                "1000000.50 | um milhão de reais e cinquenta centavos",
                "1000001.00 | um milhão e um reais",
                "1000100.00 | um milhão e cem reais",
                "1000150.00 | um milhão cento e cinquenta reais",
                "1001000.00 | um milhão e mil reais",
                "1100001.00 | um milhão cem mil e um reais",
                "1250000.00 | um milhão duzentos e cinquenta mil reais",
                "2000000.00 | dois milhões de reais",
                "2300050.00 | dois milhões trezentos mil e cinquenta reais",
                "2500000.00 | dois milhões e quinhentos mil reais",
                "1000000000.00 | um bilhão de reais",
                "2000000000.00 | dois bilhões de reais",
                "1000001000000.00 | um trilhão e um milhão de reais",
                "2000000000000.00 | dois trilhões de reais",
                "1000000000000000.00 | um quadrilhão de reais",
                "999999999999999999.99 | novecentos e noventa e nove quadrilhões novecentos e noventa e nove trilhões novecentos e noventa e nove bilhões novecentos e noventa e nove milhões novecentos e noventa e nove mil novecentos e noventa e nove reais e noventa e nove centavos"
            })
    void escreveReaisPorExtensoDaOrigemAte999Quadrilhoes(String valor, String esperado) {
        assertEquals(esperado, ExtensoMonetario.porExtenso(Real.exato(valor)));
    }

    private static final Moeda GBP = Moeda.deIso("GBP", 2);
    private static final Moeda JPY = Moeda.deIso("JPY", 0);
    private static final Moeda KWD = Moeda.deIso("KWD", 3);

    private static final VocabularioMoedaExtenso VOCAB_GBP = VocabularioMoedaExtenso.comSubunidade(
            "libra esterlina",
            "libras esterlinas",
            GeneroGramatical.FEMININO,
            "penny",
            "pence",
            GeneroGramatical.MASCULINO);
    private static final VocabularioMoedaExtenso VOCAB_JPY =
            VocabularioMoedaExtenso.semSubunidade("iene", "ienes", GeneroGramatical.MASCULINO);
    private static final VocabularioMoedaExtenso VOCAB_KWD = VocabularioMoedaExtenso.comSubunidade(
            "dinar kuwaitiano",
            "dinares kuwaitianos",
            GeneroGramatical.MASCULINO,
            "fils",
            "fils",
            GeneroGramatical.MASCULINO);
    private static final VocabularioMoedaExtenso VOCAB_EUR_PT = VocabularioMoedaExtenso.comSubunidade(
            "euro", "euros", GeneroGramatical.MASCULINO, "cêntimo", "cêntimos", GeneroGramatical.MASCULINO);

    private static ExtensoMonetario multimoeda() {
        return ExtensoMonetario.PADRAO
                .comVocabulario(GBP, VOCAB_GBP)
                .comVocabulario(JPY, VOCAB_JPY)
                .comVocabulario(KWD, VOCAB_KWD)
                .comVocabulario(Moeda.EUR, VOCAB_EUR_PT);
    }

    @Test
    void dolarEEuroNativos() {
        assertEquals("zero dólares", ExtensoMonetario.PADRAO.formatar(Dolar.ZERO));
        assertEquals("um dólar e um centavo", ExtensoMonetario.PADRAO.formatar(Dolar.de("1.01")));
        assertEquals("um milhão de dólares", ExtensoMonetario.PADRAO.formatar(Dolar.de("1000000.00")));
        assertEquals("zero euros", ExtensoMonetario.PADRAO.formatar(Euro.ZERO));
        assertEquals("dois euros e cinquenta centavos", ExtensoMonetario.PADRAO.formatar(Euro.de("2.50")));
    }

    @Test
    void politicaNegativaComSinalMenos() {
        assertEquals("menos quinze reais", ExtensoMonetario.COM_SINAL_MENOS.formatar(Real.de("-15.00")));
        assertEquals("menos um centavo", ExtensoMonetario.COM_SINAL_MENOS.formatar(Real.de("-0.01")));
        assertSame(ExtensoMonetario.PADRAO, ExtensoMonetario.de(ModoNegativoExtenso.REJEITAR));
        assertSame(ExtensoMonetario.COM_SINAL_MENOS, ExtensoMonetario.de(ModoNegativoExtenso.PREFIXO_MENOS));
    }

    @Test
    void sufixoOpcionalDeReciboParaSubunidadeIsolada() {
        ExtensoMonetario recibo = ExtensoMonetario.de(
                ModoNegativoExtenso.REJEITAR, SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR);
        assertEquals("cinquenta centavos de real", recibo.formatar(Real.de("0.50")));
        assertEquals("um centavo de dólar", recibo.formatar(Dolar.de("0.01")));
        assertEquals("um real e cinquenta centavos", recibo.formatar(Real.de("1.50")));
        assertEquals(ModoNegativoExtenso.REJEITAR, recibo.getModoNegativo());
        assertEquals(SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR, recibo.getSufixoSubunidadeIsolada());
        assertEquals(
                recibo,
                ExtensoMonetario.de(ModoNegativoExtenso.REJEITAR, SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR));
        assertNotEquals(ExtensoMonetario.PADRAO, recibo);
        assertNotEquals(ExtensoMonetario.PADRAO, "extenso");
        assertNotEquals(0, recibo.hashCode());
        assertTrue(recibo.toString().contains("REJEITAR"));
    }

    @Test
    void chaveCompostaCodigoECasasNaoCasaBrlComTresCasas() {
        Moeda brl3 = Moeda.deIso("BRL", 3);
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> ExtensoMonetario.PADRAO.formatar(Dinheiro.exato("0.250", brl3)));
    }

    @Test
    void vocabularioFemininoConcordaCentenasEUnidadesDaUnidadePrincipal() {
        ExtensoMonetario multi = multimoeda();
        assertEquals("uma libra esterlina e um penny", multi.formatar(Dinheiro.exato("1.01", GBP)));
        assertEquals(
                "vinte e uma mil trezentas e duas libras esterlinas",
                multi.formatar(Dinheiro.exato("21302.00", GBP)));
        assertEquals(
                "doze mil quatrocentas e cinquenta libras esterlinas",
                multi.formatar(Dinheiro.exato("12450.00", GBP)));
        assertEquals(
                "duzentas e uma mil libras esterlinas e dois pence",
                multi.formatar(Dinheiro.exato("201000.02", GBP)));
        assertEquals(
                "duzentos milhões de libras esterlinas",
                multi.formatar(Dinheiro.exato("200000000.00", GBP)));
        assertEquals(
                "seiscentas e setenta e duas libras esterlinas",
                multi.formatar(Dinheiro.exato("672.00", GBP)));
        assertEquals("setecentas e oitenta libras esterlinas", multi.formatar(Dinheiro.exato("780.00", GBP)));
        assertEquals("oitocentas e noventa libras esterlinas", multi.formatar(Dinheiro.exato("890.00", GBP)));
        assertEquals("novecentas libras esterlinas", multi.formatar(Dinheiro.exato("900.00", GBP)));
    }

    @Test
    void vocabularioFemininoEscreveDuasMilEConcordaApenasComOsGruposAteMil() {
        ExtensoMonetario multi = multimoeda();
        assertEquals("duas mil libras esterlinas", multi.formatar(Dinheiro.exato("2000.00", GBP)));
        assertEquals("duas libras esterlinas", multi.formatar(Dinheiro.exato("2.00", GBP)));
        assertEquals("duzentas mil libras esterlinas", multi.formatar(Dinheiro.exato("200000.00", GBP)));
        // Milhões e acima permanecem masculinos; apenas milhares e unidades concordam com a unidade principal.
        assertEquals("dois milhões de libras esterlinas", multi.formatar(Dinheiro.exato("2000000.00", GBP)));
        assertEquals(
                "dois milhões e duas mil libras esterlinas", multi.formatar(Dinheiro.exato("2002000.00", GBP)));
    }

    @Test
    void conjuncaoEApenasAntesDoUltimoGrupoNaoNuloMenorQue100OuMultiploDe100() {
        // Regra F-23: " e " somente antes do último grupo não nulo quando < 100 ou múltiplo de 100.
        assertEquals("dois milhões mil e duzentos reais", ExtensoMonetario.porExtenso(Real.exato("2001200.00")));
        assertEquals("dois milhões e um reais", ExtensoMonetario.porExtenso(Real.exato("2000001.00")));
        assertEquals("dois milhões mil e um reais", ExtensoMonetario.porExtenso(Real.exato("2001001.00")));
        assertEquals(
                "dois milhões mil duzentos e um reais", ExtensoMonetario.porExtenso(Real.exato("2001201.00")));
        assertEquals("mil e cem reais", ExtensoMonetario.porExtenso(Real.exato("1100.00")));
        assertEquals("mil cento e um reais", ExtensoMonetario.porExtenso(Real.exato("1101.00")));
        ExtensoMonetario multi = multimoeda();
        assertEquals(
                "dois milhões mil e duzentas libras esterlinas",
                multi.formatar(Dinheiro.exato("2001200.00", GBP)));
        assertEquals(
                "dois milhões e uma libras esterlinas", multi.formatar(Dinheiro.exato("2000001.00", GBP)));
    }

    @Test
    void moedasSemSubunidadeEComTresCasasEVocabularioSobrescrito() {
        ExtensoMonetario multi = multimoeda();
        assertEquals("zero ienes", multi.formatar(Dinheiro.exato("0", JPY)));
        assertEquals("um iene", multi.formatar(Dinheiro.exato("1", JPY)));
        assertEquals("um milhão de ienes", multi.formatar(Dinheiro.exato("1000000", JPY)));
        assertEquals("um fils", multi.formatar(Dinheiro.exato("0.001", KWD)));
        assertEquals(
                "um dinar kuwaitiano e duzentos e cinquenta fils",
                multi.formatar(Dinheiro.exato("1.250", KWD)));
        assertEquals("dois euros e cinquenta cêntimos", multi.formatar(Euro.de("2.50")));
    }

    @Test
    void comVocabularioValidaCasasESubunidadeEOsGettersDoVocabulario() {
        assertThrowsExactly(
                IllegalArgumentException.class, () -> ExtensoMonetario.PADRAO.comVocabulario(JPY, VOCAB_GBP));
        assertThrowsExactly(
                IllegalArgumentException.class, () -> ExtensoMonetario.PADRAO.comVocabulario(GBP, VOCAB_JPY));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> ExtensoMonetario.PADRAO.comVocabulario(Moeda.deIso("CLF", 4), VOCAB_GBP));
        assertThrowsExactly(
                NullPointerException.class,
                () -> VocabularioMoedaExtenso.semSubunidade("real", "reais", null));
        assertThrowsExactly(NullPointerException.class, () -> ExtensoMonetario.de(null));
        assertThrowsExactly(
                NullPointerException.class, () -> ExtensoMonetario.de(ModoNegativoExtenso.REJEITAR, null));

        assertEquals(VOCAB_GBP, VOCAB_GBP);
        assertNotEquals(VOCAB_GBP, "vocab");
        assertNotEquals(VOCAB_GBP, VOCAB_JPY);
        assertNotEquals(0, VOCAB_GBP.hashCode());
        assertTrue(VOCAB_GBP.temSubunidade());
        assertFalse(VOCAB_JPY.temSubunidade());
        assertEquals("libra esterlina", VOCAB_GBP.getUnidadeSingular());
        assertEquals("libras esterlinas", VOCAB_GBP.getUnidadePlural());
        assertEquals(GeneroGramatical.FEMININO, VOCAB_GBP.getGeneroUnidade());
        assertEquals(Optional.of("penny"), VOCAB_GBP.getSubunidadeSingular());
        assertEquals(Optional.of("pence"), VOCAB_GBP.getSubunidadePlural());
        assertEquals(Optional.of(GeneroGramatical.MASCULINO), VOCAB_GBP.getGeneroSubunidade());
        assertEquals(Optional.empty(), VOCAB_JPY.getSubunidadeSingular());
        assertEquals(Optional.empty(), VOCAB_JPY.getSubunidadePlural());
        assertEquals(Optional.empty(), VOCAB_JPY.getGeneroSubunidade());
        assertTrue(VOCAB_GBP.toString().contains("libra esterlina"));
    }
}
