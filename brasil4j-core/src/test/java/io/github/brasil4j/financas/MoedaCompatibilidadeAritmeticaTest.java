package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * D-18: a aritmética, a igualdade e o {@code hashCode} de {@link Dinheiro}, {@link TaxaCambio} e
 * {@link TabelaProgressiva} usam {@code (código, casas)}, com moeda <b>não canônica</b> de símbolos diferentes
 * (a canônica normaliza o símbolo e esconderia a diferença). Spec 015, T054.
 */
class MoedaCompatibilidadeAritmeticaTest {

    private static final Moeda A = Moeda.de("BRX", 2, "A");
    private static final Moeda B = Moeda.de("BRX", 2, "B");

    @Test
    void somaSubtracaoEComparacaoIgnoramOSimbolo() {
        QuantiaMonetaria um = QuantiaMonetaria.de("1.50", A);
        QuantiaMonetaria dois = QuantiaMonetaria.de("2.25", B);
        assertEquals("3.75", um.somar(dois).getValor().toPlainString());
        assertEquals("-0.75", um.subtrair(dois).getValor().toPlainString());
        assertEquals("3.75", um.somarMesmaMoeda(dois).getValor().toPlainString());
        assertEquals("0.75", dois.subtrairMesmaMoeda(um).getValor().toPlainString());
        assertEquals(0, um.compareTo(QuantiaMonetaria.de("1.50", B)));
        assertEquals(0, um.compararMesmaMoeda(QuantiaMonetaria.de("1.50", B)));
        assertTrue(um.compareTo(dois) < 0);
    }

    @Test
    void igualdadeEHashCodeDeDinheiroSaoPorCodigoCasasEValor() {
        QuantiaMonetaria a = QuantiaMonetaria.de("1.50", A);
        QuantiaMonetaria b = QuantiaMonetaria.de("1.50", B);
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, QuantiaMonetaria.de("1.51", B));
        assertNotEquals(a, QuantiaMonetaria.de("1.50", Moeda.de("BRY", 2, "A")));
    }

    @Test
    void colecoesTratamQuantiasDaMesmaMoedaContabilComoIguais() {
        QuantiaMonetaria a = QuantiaMonetaria.de("1.50", A);
        QuantiaMonetaria b = QuantiaMonetaria.de("1.50", B);
        Set<Dinheiro> hashSet = new HashSet<>(Arrays.asList(a, b));
        assertEquals(1, hashSet.size());
        Map<Dinheiro, String> hashMap = new HashMap<>();
        hashMap.put(a, "primeira");
        assertEquals("primeira", hashMap.get(b));
        TreeSet<QuantiaMonetaria> arvore = new TreeSet<>(Arrays.asList(a, b, QuantiaMonetaria.de("0.10", B)));
        assertEquals(2, arvore.size());
    }

    @Test
    void conversaoComMoedaDeOrigemDeSimboloDiferenteDaDaTaxa() {
        TaxaCambio taxa = TaxaCambio.de(A, Moeda.BRL, new BigDecimal("2"));
        assertEquals(Real.de("20.00"), QuantiaMonetaria.de("10.00", B).converter(taxa));
        assertEquals(Real.de("20.00"), QuantiaMonetaria.de("10.00", B).converter(taxa, Moeda.BRL));
        TaxaCambio paraB = TaxaCambio.de(Moeda.BRL, B, new BigDecimal("2"));
        assertEquals(QuantiaMonetaria.de("10.00", A), Real.de("5.00").converter(paraB));
    }

    @Test
    void taxaCambioIgualaPorCodigoECasasEHashCodeCoerente() {
        TaxaCambio ta = TaxaCambio.de(A, Moeda.BRL, new BigDecimal("2"));
        TaxaCambio tb = TaxaCambio.de(B, Moeda.BRL, new BigDecimal("2"));
        assertEquals(ta, tb);
        assertEquals(ta.hashCode(), tb.hashCode());
        assertEquals(1, new HashSet<>(Arrays.asList(ta, tb)).size());
    }

    @Test
    void taxaCambioRejeitaOrigemEDestinoDaMesmaMoedaMesmoComSimbolosDiferentes() {
        IllegalArgumentException erro = assertThrowsExactly(
                IllegalArgumentException.class, () -> TaxaCambio.de(A, B, new BigDecimal("1")));
        assertEquals("A moeda de origem e a moeda de destino devem ser distintas.", erro.getMessage());
    }

    @Test
    void tabelaProgressivaIgualaPorCodigoECasasEAceitaBaseEmOutroSimbolo() {
        TabelaProgressiva<Dinheiro> ta = TabelaProgressiva.paraMoeda(A)
                .faixaAte(QuantiaMonetaria.de("100.00", A), Percentual.de("10"))
                .faixaAcima(Percentual.de("20"));
        TabelaProgressiva<Dinheiro> tb = TabelaProgressiva.paraMoeda(B)
                .faixaAte(QuantiaMonetaria.de("100.00", B), Percentual.de("10"))
                .faixaAcima(Percentual.de("20"));
        assertEquals(ta, tb);
        assertEquals(ta.hashCode(), tb.hashCode());
        assertEquals("10.00", ta.apurar(QuantiaMonetaria.de("100.00", B)).getValorTotal().getValor().toPlainString());
        IllegalArgumentException limite = assertThrowsExactly(
                IllegalArgumentException.class,
                () -> TabelaProgressiva.paraMoeda(A).faixaAte(QuantiaMonetaria.de("1.00", Moeda.de("BRY", 2, "A")), Percentual.ZERO));
        assertEquals("A moeda do limite diverge da moeda da tabela.", limite.getMessage());
    }

    private static final class MoedaMutavel implements Moeda {
        private String codigo = "BRX";

        @Override
        public String getCodigo() {
            return codigo;
        }

        @Override
        public int getCasasDecimais() {
            return 2;
        }

        @Override
        public String getSimbolo() {
            return "A";
        }
    }

    @Test
    void conversaoCapturaInstantaneoDoDestinoAntesDaEstrategia() {
        MoedaMutavel destino = new MoedaMutavel();
        java.util.concurrent.atomic.AtomicReference<Moeda> recebida = new java.util.concurrent.atomic.AtomicReference<>();
        ConversaoMonetaria muda = (valor, alvo, arredondamento) -> {
            recebida.set(alvo);
            destino.codigo = "BRY";
            return QuantiaMonetaria.de("1.00", A);
        };
        Dinheiro resultado = Real.de("1.00").converter(muda, destino);
        assertEquals("BRX", resultado.getMoeda().getCodigo());
        assertEquals("BRX", recebida.get().getCodigo());
        org.junit.jupiter.api.Assertions.assertNotSame(destino, recebida.get());
    }

    @Test
    void valoresIgualPorCodigoECasasPodemTerMoedasComSimbolosDiferentes() {
        QuantiaMonetaria a = QuantiaMonetaria.de("1.50", A);
        QuantiaMonetaria b = QuantiaMonetaria.de("1.50", B);
        assertEquals(a, b);
        assertNotEquals(a.getMoeda(), b.getMoeda());
        assertEquals("A", a.getMoeda().getSimbolo());
        assertEquals("B", b.getMoeda().getSimbolo());
    }
}
