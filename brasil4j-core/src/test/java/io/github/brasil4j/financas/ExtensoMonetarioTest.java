package io.github.brasil4j.financas;

import java.util.Arrays;
import java.util.List;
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
                    Dinheiro.exato("10.00", Moeda.iso("CHF", 2)),
                    Dinheiro.exato("1.0000", Moeda.iso("CLF", 4)));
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

    @Test
    void dolarEuroOpcoesNegativoESufixoDeReciboEVocabulariosCustomizadosComGeneroEChaveComposta() {
        // USD e EUR nativos
        assertEquals("zero dólares", ExtensoMonetario.PADRAO.formatar(Dolar.ZERO));
        assertEquals("um dólar e um centavo", ExtensoMonetario.PADRAO.formatar(Dolar.de("1.01")));
        assertEquals("um milhão de dólares", ExtensoMonetario.PADRAO.formatar(Dolar.de("1000000.00")));
        assertEquals("zero euros", ExtensoMonetario.PADRAO.formatar(Euro.ZERO));
        assertEquals("dois euros e cinquenta centavos", ExtensoMonetario.PADRAO.formatar(Euro.de("2.50")));

        // Política negativa (COM_SINAL_MENOS) e sufixo opcional de recibo ("cinquenta centavos de real")
        assertEquals("menos quinze reais", ExtensoMonetario.COM_SINAL_MENOS.formatar(Real.de("-15.00")));
        assertEquals("menos um centavo", ExtensoMonetario.COM_SINAL_MENOS.formatar(Real.de("-0.01")));
        assertSame(ExtensoMonetario.PADRAO, ExtensoMonetario.de(ModoNegativoExtenso.REJEITAR));
        assertSame(ExtensoMonetario.COM_SINAL_MENOS, ExtensoMonetario.de(ModoNegativoExtenso.PREFIXO_MENOS));

        ExtensoMonetario recibo = ExtensoMonetario.de(
                ModoNegativoExtenso.REJEITAR, SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR);
        assertEquals("cinquenta centavos de real", recibo.formatar(Real.de("0.50")));
        assertEquals("um centavo de dólar", recibo.formatar(Dolar.de("0.01")));
        assertEquals("um real e cinquenta centavos", recibo.formatar(Real.de("1.50")));

        // Chave composta (codigo, casasDecimais): BRL com 3 casas NÃO casa com ("BRL", 2)! (A3)
        Moeda brl3 = Moeda.iso("BRL", 3);
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> ExtensoMonetario.PADRAO.formatar(Dinheiro.exato("0.250", brl3)));

        // Moedas customizadas: GBP feminina, JPY 0 casas, KWD 3 casas e sobrescrita de EUR para cêntimos
        Moeda gbp = Moeda.iso("GBP", 2);
        Moeda jpy = Moeda.iso("JPY", 0);
        Moeda kwd = Moeda.iso("KWD", 3);
        VocabularioMoedaExtenso vocabGbp = VocabularioMoedaExtenso.comSubunidade(
                "libra esterlina",
                "libras esterlinas",
                GeneroGramatical.FEMININO,
                "penny",
                "pence",
                GeneroGramatical.MASCULINO);
        VocabularioMoedaExtenso vocabJpy =
                VocabularioMoedaExtenso.semSubunidade("iene", "ienes", GeneroGramatical.MASCULINO);
        VocabularioMoedaExtenso vocabKwd = VocabularioMoedaExtenso.comSubunidade(
                "dinar kuwaitiano",
                "dinares kuwaitianos",
                GeneroGramatical.MASCULINO,
                "fils",
                "fils",
                GeneroGramatical.MASCULINO);
        VocabularioMoedaExtenso vocabEurPt = VocabularioMoedaExtenso.comSubunidade(
                "euro", "euros", GeneroGramatical.MASCULINO, "cêntimo", "cêntimos", GeneroGramatical.MASCULINO);

        ExtensoMonetario multi = ExtensoMonetario.PADRAO
                .comVocabulario(gbp, vocabGbp)
                .comVocabulario(jpy, vocabJpy)
                .comVocabulario(kwd, vocabKwd)
                .comVocabulario(Moeda.EUR, vocabEurPt);

        assertEquals(
                "uma libra esterlina e um penny",
                multi.formatar(Dinheiro.exato("1.01", gbp)));
        assertEquals(
                "vinte e uma mil trezentas e duas libras esterlinas",
                multi.formatar(Dinheiro.exato("21302.00", gbp)));
        assertEquals(
                "doze mil quatrocentas e cinquenta libras esterlinas",
                multi.formatar(Dinheiro.exato("12450.00", gbp)));
        assertEquals(
                "duzentas e uma mil libras esterlinas e dois pence",
                multi.formatar(Dinheiro.exato("201000.02", gbp)));
        assertEquals(
                "duzentos milhões de libras esterlinas",
                multi.formatar(Dinheiro.exato("200000000.00", gbp)));
        assertEquals(
                "seiscentas e setenta e duas libras esterlinas",
                multi.formatar(Dinheiro.exato("672.00", gbp)));
        assertEquals("setecentas e oitenta libras esterlinas", multi.formatar(Dinheiro.exato("780.00", gbp)));
        assertEquals("oitocentas e noventa libras esterlinas", multi.formatar(Dinheiro.exato("890.00", gbp)));
        assertEquals("novecentas libras esterlinas", multi.formatar(Dinheiro.exato("900.00", gbp)));

        assertEquals("zero ienes", multi.formatar(Dinheiro.exato("0", jpy)));
        assertEquals("um iene", multi.formatar(Dinheiro.exato("1", jpy)));
        assertEquals("um milhão de ienes", multi.formatar(Dinheiro.exato("1000000", jpy)));

        assertEquals("um fils", multi.formatar(Dinheiro.exato("0.001", kwd)));
        assertEquals(
                "um dinar kuwaitiano e duzentos e cinquenta fils",
                multi.formatar(Dinheiro.exato("1.250", kwd)));
        assertEquals("dois euros e cinquenta cêntimos", multi.formatar(Euro.de("2.50")));

        // Validações de comVocabulario e VocabularioMoedaExtenso + igualdade/hashCode/toString
        assertThrowsExactly(IllegalArgumentException.class, () -> ExtensoMonetario.PADRAO.comVocabulario(jpy, vocabGbp));
        assertThrowsExactly(IllegalArgumentException.class, () -> ExtensoMonetario.PADRAO.comVocabulario(gbp, vocabJpy));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> ExtensoMonetario.PADRAO.comVocabulario(Moeda.iso("CLF", 4), vocabGbp));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> VocabularioMoedaExtenso.semSubunidade(" ", "reais", GeneroGramatical.MASCULINO));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> VocabularioMoedaExtenso.semSubunidade("\u00A0iene", "ienes", GeneroGramatical.MASCULINO));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> VocabularioMoedaExtenso.semSubunidade("\u202Fiene", "ienes", GeneroGramatical.MASCULINO));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> VocabularioMoedaExtenso.semSubunidade("i\u202Eene", "ienes", GeneroGramatical.MASCULINO));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> VocabularioMoedaExtenso.semSubunidade("i\u2028ene", "ienes", GeneroGramatical.MASCULINO));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> VocabularioMoedaExtenso.semSubunidade("real", "reais", null));
        assertThrowsExactly(IllegalArgumentException.class, () -> ExtensoMonetario.de(null));
        assertThrowsExactly(
                IllegalArgumentException.class, () -> ExtensoMonetario.de(ModoNegativoExtenso.REJEITAR, null));

        assertEquals(ModoNegativoExtenso.REJEITAR, recibo.getModoNegativo());
        assertEquals(SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR, recibo.getSufixoSubunidadeIsolada());
        assertEquals(vocabGbp, vocabGbp);
        assertNotEquals(vocabGbp, "vocab");
        assertNotEquals(vocabGbp, vocabJpy);
        assertNotEquals(0, vocabGbp.hashCode());
        assertTrue(vocabGbp.temSubunidade());
        assertFalse(vocabJpy.temSubunidade());
        assertEquals("libra esterlina", vocabGbp.getUnidadeSingular());
        assertEquals("libras esterlinas", vocabGbp.getUnidadePlural());
        assertEquals(GeneroGramatical.FEMININO, vocabGbp.getGeneroUnidade());
        assertEquals("penny", vocabGbp.getSubunidadeSingular());
        assertEquals("pence", vocabGbp.getSubunidadePlural());
        assertEquals(GeneroGramatical.MASCULINO, vocabGbp.getGeneroSubunidade());
        assertTrue(vocabGbp.toString().contains("libra esterlina"));

        assertEquals(recibo, ExtensoMonetario.de(ModoNegativoExtenso.REJEITAR, SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR));
        assertNotEquals(ExtensoMonetario.PADRAO, recibo);
        assertNotEquals(ExtensoMonetario.PADRAO, "extenso");
        assertNotEquals(0, recibo.hashCode());
        assertTrue(recibo.toString().contains("REJEITAR"));
    }
}
