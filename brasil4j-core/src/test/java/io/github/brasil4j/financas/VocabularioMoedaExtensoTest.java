package io.github.brasil4j.financas;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Repertório portável de nomes do {@link VocabularioMoedaExtenso} (Spec 012, revisão 5, achados 2b e 3):
 * ASCII {@code A-Z a-z}, espaço interno, hífen, apóstrofo, letras do Latim-1 Suplemento
 * ({@code U+00C0..U+00FF} exceto {@code U+00D7} e {@code U+00F7}) e Latim Estendido-A
 * ({@code U+0100..U+017F}). Tabela definida no código, idêntica em JDK 8 e JDK 21 (IV.1).
 */
class VocabularioMoedaExtensoTest {

    private static VocabularioMoedaExtenso comNome(String nome) {
        return VocabularioMoedaExtenso.semSubunidade(nome, "plural", GeneroGramatical.MASCULINO);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "real",
                "Dólar",
                "libra esterlina",
                "ouro-prata",
                "d'ouro",
                "ÀÖØÞßàöøÿ",
                "Āſ",
                "Łódź",
                "cêntimo"
            })
    void aceitaNomesDoRepertorioPortavel(String nome) {
        assertEquals(nome, comNome(nome).getUnidadeSingular());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "x⃀y",
                "x💰y",
                "💰",
                "x×y",
                "x÷y",
                "x¿y",
                "xƀy",
                "x́y",
                "xªy",
                "x y",
                "x y",
                "x　y",
                "x​y",
                "x‮y",
                "x y",
                "x\u0007y",
                "x\ty",
                "x\ny",
                "xy",
                "x\uD800y",
                "x͸y",
                "a1",
                "a_b",
                "a.b",
                "a,b",
                "a/b"
            })
    void rejeitaPontosDeCodigoForaDoRepertorioInclusiveU20C0EAstrais(String nome) {
        IllegalArgumentException erro =
                assertThrowsExactly(IllegalArgumentException.class, () -> comNome(nome));
        assertFalse(erro.getMessage().contains(nome), "A mensagem não deve ecoar a entrada");
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", " real", "real ", " real", "real ", "\t"})
    void rejeitaEspacosNasBordas(String nome) {
        assertThrowsExactly(IllegalArgumentException.class, () -> comNome(nome));
    }

    @ParameterizedTest
    @NullSource
    void rejeitaNomeNuloComNullPointerException(String nome) {
        assertThrowsExactly(NullPointerException.class, () -> comNome(nome));
    }

    @ParameterizedTest
    @EmptySource
    void rejeitaNomeVazio(String nome) {
        assertThrowsExactly(IllegalArgumentException.class, () -> comNome(nome));
    }

    @Test
    void limitaOComprimentoA48Caracteres() {
        StringBuilder limite = new StringBuilder();
        for (int i = 0; i < 48; i++) {
            limite.append('a');
        }
        assertEquals(48, comNome(limite.toString()).getUnidadeSingular().length());
        assertThrowsExactly(IllegalArgumentException.class, () -> comNome(limite + "a"));
    }

    @Test
    void validaTodosOsNomesDaSubunidade() {
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> VocabularioMoedaExtenso.comSubunidade(
                        "real", "reais", GeneroGramatical.MASCULINO, "cent⃀", "centavos",
                        GeneroGramatical.MASCULINO));
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> VocabularioMoedaExtenso.comSubunidade(
                        "real", "reais", GeneroGramatical.MASCULINO, "centavo", "cent×vos",
                        GeneroGramatical.MASCULINO));
    }

    @Test
    void gettersDeSubunidadeDevolvemOptionalPresenteQuandoHaSubunidade() {
        VocabularioMoedaExtenso real = VocabularioMoedaExtenso.BRL;
        assertTrue(real.temSubunidade());
        assertEquals(Optional.of("centavo"), real.getSubunidadeSingular());
        assertEquals(Optional.of("centavos"), real.getSubunidadePlural());
        assertEquals(Optional.of(GeneroGramatical.MASCULINO), real.getGeneroSubunidade());
    }

    @Test
    void gettersDeSubunidadeDevolvemOptionalVazioNuncaNuloSemSubunidade() {
        VocabularioMoedaExtenso iene =
                VocabularioMoedaExtenso.semSubunidade("iene", "ienes", GeneroGramatical.MASCULINO);
        assertFalse(iene.temSubunidade());
        assertEquals(Optional.empty(), iene.getSubunidadeSingular());
        assertEquals(Optional.empty(), iene.getSubunidadePlural());
        assertEquals(Optional.empty(), iene.getGeneroSubunidade());
    }
}
