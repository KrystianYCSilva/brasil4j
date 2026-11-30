package io.github.brasil4j.financas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contrato abstrato (LSP, TQ-3) de {@link Moeda}: duas noções distintas. (a) A igualdade é da implementação
 * (reflexiva, simétrica, com {@code hashCode} coerente); (b) a compatibilidade aritmética é por
 * {@code (código, casas)} em {@link Moeda#mesmaMoeda(Moeda, Moeda)}, e um valor monetário captura um
 * instantâneo da moeda. Spec 015, T054.
 */
abstract class MoedaContractTest {

    /** @return moeda sob contrato, de código {@code BRX} e {@code 2} casas */
    protected abstract Moeda moeda();

    /** @return outra instância que a implementação considera igual a {@link #moeda()} */
    protected abstract Moeda equivalente();

    /** @return moeda de outro código, diferente por qualquer noção */
    protected abstract Moeda deOutroCodigo();

    /** @return mesmo código e casas de {@link #moeda()} com outro símbolo */
    protected abstract Moeda mesmoParComOutroSimbolo();

    @Test
    void igualdadeDaImplementacaoEReflexivaSimetricaECoerenteComHashCode() {
        Moeda a = moeda();
        Moeda b = equivalente();
        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, deOutroCodigo());
        assertFalse(a.equals(null));
        assertFalse(a.equals("BRX"));
    }

    @Test
    void compatibilidadeAritmeticaEPorCodigoECasasEIgnoraOSimbolo() {
        assertTrue(Moeda.mesmaMoeda(moeda(), equivalente()));
        assertTrue(Moeda.mesmaMoeda(moeda(), mesmoParComOutroSimbolo()));
        assertTrue(Moeda.mesmaMoeda(mesmoParComOutroSimbolo(), moeda()));
        assertFalse(Moeda.mesmaMoeda(moeda(), deOutroCodigo()));
        assertFalse(Moeda.mesmaMoeda(moeda(), null));
    }

    @Test
    void valorMonetarioCapturaInstantaneoESomaEntreSimbolosDiferentes() {
        QuantiaMonetaria um = QuantiaMonetaria.de("1.50", moeda());
        QuantiaMonetaria dois = QuantiaMonetaria.de("2.25", mesmoParComOutroSimbolo());
        assertNotNull(um.getMoeda());
        assertEquals(moeda().getCodigo(), um.getMoeda().getCodigo());
        assertEquals(moeda().getCasasDecimais(), um.getMoeda().getCasasDecimais());
        assertEquals("3.75", um.somar(dois).getValor().toPlainString());
        assertEquals(0, um.compareTo(QuantiaMonetaria.de("1.50", mesmoParComOutroSimbolo())));
    }
}
