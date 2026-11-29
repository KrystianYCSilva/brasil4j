package io.github.brasil4j.financas;

import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Caracterização (TQ-2) do extenso com e sem subunidade e com 0, 2 e 3 casas (Spec 015, T012/T037). */
class ExtensoSubunidadeCaracterizacaoTest {

    private static final Moeda IENE = Moeda.deIso("JPY", 0);
    private static final Moeda DINAR = Moeda.deIso("KWD", 3);

    private static final ExtensoMonetario EXTENSO = ExtensoMonetario.PADRAO
            .comVocabulario(IENE, VocabularioMoedaExtenso.semSubunidade("iene", "ienes", GeneroGramatical.MASCULINO))
            .comVocabulario(
                    DINAR,
                    VocabularioMoedaExtenso.comSubunidade(
                            "dinar", "dinares", GeneroGramatical.MASCULINO, "fils", "fils", GeneroGramatical.MASCULINO));

    @Test
    void escreveMoedasComDuasCasasEComSubunidade() {
        assertEquals("zero reais", ExtensoMonetario.porExtenso(Real.de("0.00")));
        assertEquals("um real", ExtensoMonetario.porExtenso(Real.de("1.00")));
        assertEquals("um centavo", ExtensoMonetario.porExtenso(Real.de("0.01")));
        assertEquals("um real e um centavo", ExtensoMonetario.porExtenso(Real.de("1.01")));
        assertEquals("dois reais e cinquenta centavos", ExtensoMonetario.porExtenso(Real.de("2.50")));
        assertEquals("mil e duzentos dólares", ExtensoMonetario.porExtenso(Dolar.de("1200.00")));
        assertEquals("um milhão de euros", ExtensoMonetario.porExtenso(Euro.de("1000000.00")));
    }

    @Test
    void escreveMoedaSemCasasSemSubunidade() {
        assertEquals("zero ienes", EXTENSO.formatar(QuantiaMonetaria.de("0", IENE)));
        assertEquals("um iene", EXTENSO.formatar(QuantiaMonetaria.de("1", IENE)));
        assertEquals("mil e duzentos ienes", EXTENSO.formatar(QuantiaMonetaria.de("1200", IENE)));
    }

    @Test
    void escreveMoedaComTresCasas() {
        assertEquals("um dinar e quinhentos fils", EXTENSO.formatar(QuantiaMonetaria.de("1.500", DINAR)));
        assertEquals("cinco fils", EXTENSO.formatar(QuantiaMonetaria.de("0.005", DINAR)));
        assertEquals("dois dinares", EXTENSO.formatar(QuantiaMonetaria.de("2.000", DINAR)));
    }

    @Test
    void sufixoDeUnidadeSingularSoSeAplicaASubunidadeIsolada() {
        ExtensoMonetario comSufixo =
                ExtensoMonetario.de(ModoNegativoExtenso.REJEITAR, SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR);
        assertEquals("um centavo de real", comSufixo.formatar(Real.de("0.01")));
        assertEquals("um real e um centavo", comSufixo.formatar(Real.de("1.01")));
    }

    @Test
    void modoNegativoPrefixaMenos() {
        assertEquals("menos um real e um centavo", ExtensoMonetario.COM_SINAL_MENOS.formatar(Real.de("-1.01")));
    }

    @Test
    void vocabulariosExpoemUnidadeESubunidade() {
        VocabularioMoedaExtenso real = VocabularioMoedaExtenso.BRL;
        assertEquals("real", real.getUnidadeSingular());
        assertEquals("reais", real.getUnidadePlural());
        assertTrue(real.temSubunidade());
        assertEquals(Optional.of("centavo"), real.getSubunidadeSingular());
        assertEquals(Optional.of("centavos"), real.getSubunidadePlural());
        assertEquals(Optional.of(GeneroGramatical.MASCULINO), real.getGeneroSubunidade());
        assertFalse(
                VocabularioMoedaExtenso.semSubunidade("iene", "ienes", GeneroGramatical.MASCULINO).temSubunidade());
    }
}
