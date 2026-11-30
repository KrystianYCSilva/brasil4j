package io.github.brasil4j.financas;

import java.lang.reflect.Method;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Spec 013, T011: teto estrutural, forma reduzida, ordem e texto de {@link Prazo}. */
class PrazoTest {
    private static final String TETO =
            "O prazo deve ter numerador entre 0 e 1000000 e denominador entre 1 e 100000.";

    @ParameterizedTest(name = "{0}/{1} -> {2}/{3} ({4})")
    @CsvSource({
        "45, 30, 3, 2, 3/2",
        "12, 1, 12, 1, 12",
        "1, 12, 1, 12, 1/12",
        "366, 365, 366, 365, 366/365",
        "30, 365, 6, 73, 6/73",
        "90, 360, 1, 4, 1/4",
        "0, 30, 0, 1, 0",
        "1000000, 100000, 10, 1, 10",
        "999983, 99999, 999983, 99999, 999983/99999",
    })
    void reduzPeloMdcEExpoeAFormaReduzida(long n, long d, long nr, long dr, String texto) {
        Prazo prazo = Prazo.fracao(n, d);
        assertEquals(nr, prazo.getNumerador());
        assertEquals(dr, prazo.getDenominador());
        assertEquals(texto, prazo.toString());
        assertEquals(dr == 1, prazo.isInteiro());
        assertEquals(nr == 0, prazo.isZero());
    }

    @ParameterizedTest(name = "{0}/{1} rejeitado")
    @CsvSource({"-1, 1", "1000001, 1", "1, 0", "1, -1", "1, 100001", "-5, 0"})
    void rejeitaArgumentosForaDoTetoEstruturalAntesDaReducao(long n, long d) {
        IllegalArgumentException erro =
                assertThrowsExactly(IllegalArgumentException.class, () -> Prazo.fracao(n, d));
        assertEquals(TETO, erro.getMessage());
    }

    @Test
    void periodosInteirosEConstantes() {
        assertEquals(Prazo.fracao(7, 1), Prazo.periodos(7));
        assertEquals("1000000", Prazo.periodos(1_000_000).toString());
        assertEquals(TETO, assertThrowsExactly(IllegalArgumentException.class, () -> Prazo.periodos(-1)).getMessage());
        assertEquals(TETO,
                assertThrowsExactly(IllegalArgumentException.class, () -> Prazo.periodos(1_000_001)).getMessage());
        assertEquals("0", Prazo.ZERO.toString());
        assertEquals("1", Prazo.UM_PERIODO.toString());
        assertSame(Prazo.ZERO, Prazo.fracao(0, 77));
        assertSame(Prazo.ZERO, Prazo.periodos(0));
        assertTrue(Prazo.ZERO.isZero());
        assertTrue(Prazo.ZERO.isInteiro());
        assertFalse(Prazo.UM_PERIODO.isZero());
        assertFalse(Prazo.fracao(1, 2).isInteiro());
    }

    @Test
    void igualdadeEHashPelaFormaReduzida() {
        assertEquals(Prazo.fracao(45, 30), Prazo.fracao(3, 2));
        assertEquals(Prazo.fracao(45, 30).hashCode(), Prazo.fracao(3, 2).hashCode());
        assertNotEquals(Prazo.fracao(3, 2), Prazo.fracao(2, 3));
        assertNotEquals(Prazo.fracao(3, 2), Prazo.fracao(3, 1));
        assertNotEquals(Prazo.fracao(1, 2).hashCode(), Prazo.fracao(2, 1).hashCode());
        assertNotEquals(Prazo.fracao(1, 2), "1/2");
        assertNotEquals(Prazo.fracao(1, 2), null);
        Prazo umMeio = Prazo.fracao(1, 2);
        assertEquals(umMeio, umMeio);
    }

    @Test
    void comparaAsFracoesReduzidas() {
        Prazo[] ordenados = {Prazo.fracao(3, 2), Prazo.ZERO, Prazo.fracao(1, 3), Prazo.periodos(2), Prazo.fracao(1, 2)};
        Arrays.sort(ordenados);
        assertEquals("[0, 1/3, 1/2, 3/2, 2]", Arrays.toString(ordenados));
        assertEquals(0, Prazo.fracao(45, 30).compareTo(Prazo.fracao(3, 2)));
        assertTrue(Prazo.fracao(999983, 99999).compareTo(Prazo.fracao(1000000, 100000)) < 0);
        assertTrue(Prazo.fracao(1, 100000).compareTo(Prazo.fracao(1, 99999)) < 0);
        NullPointerException erro = assertThrowsExactly(NullPointerException.class, () -> Prazo.ZERO.compareTo(null));
        assertEquals("O prazo a comparar não pode ser nulo.", erro.getMessage());
    }

    @Test
    void naoExpoeEmPeriodos() {
        for (Method metodo : Prazo.class.getMethods()) {
            assertNotEquals("emPeriodos", metodo.getName());
        }
    }
}
