package io.github.brasil4j.financas;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Caracterização (TQ-2) da conversão cambial direta, invertida e bidirecional (Spec 015, T011/T045). */
class TaxaCambioConversaoCaracterizacaoTest {

    private static final TaxaCambio PTAX = TaxaCambio.umDolarEmReais("5.4832");

    @Test
    void convertePeloSentidoDiretoComArredondamentoPadrao() {
        assertEquals(Real.de("548.32"), Dolar.de("100.00").converter(PTAX));
        assertEquals(Real.de("0.05"), Dolar.de("0.01").converter(PTAX));
        assertEquals(Real.de("-548.32"), Dolar.de("-100.00").converter(PTAX));
    }

    @Test
    void convertePeloSentidoInvertidoDividindoPelaCotacao() {
        TaxaCambio invertida = PTAX.inverter();
        assertEquals(Dolar.de("100.00"), Real.de("548.32").converter(invertida));
        assertEquals(Dolar.de("1.00"), Real.de("5.48").converter(invertida));
        assertEquals(Dolar.de("0.18"), Real.de("1.00").converter(invertida));
    }

    @Test
    void inverterDuasVezesRestauraATaxaEParidadeUmTrocaOsLados() {
        assertEquals(PTAX, PTAX.inverter().inverter());
        TaxaCambio paridade = TaxaCambio.de(Moeda.USD, Moeda.EUR, "1");
        TaxaCambio inversa = paridade.inverter();
        assertEquals(Moeda.EUR, inversa.getMoedaOrigem());
        assertEquals(Moeda.USD, inversa.getMoedaDestino());
        assertEquals(BigDecimal.ONE, inversa.getCotacaoBase());
    }

    @Test
    void converterParBidirecionalUsaATaxaNosDoisSentidos() {
        assertEquals(Dolar.de("100.00"), Real.de("548.32").paraDolar(PTAX));
        assertEquals(Real.de("548.32"), Dolar.de("100.00").paraReal(PTAX));
        TaxaCambio euro = TaxaCambio.umEuroEmReais("6.1");
        assertEquals(Euro.de("10.00"), Real.de("61.00").paraEuro(euro));
        assertEquals(Real.de("61.00"), Euro.de("10.00").paraReal(euro));
    }

    @Test
    void conversaoRetemAPoliticaDeArredondamentoSolicitada() {
        Real convertido = Dolar.de("0.01").paraReal(PTAX, MetodoArredondamento.TRUNCAMENTO);
        assertEquals("0.05", convertido.getValor().toPlainString());
        assertSame(MetodoArredondamento.TRUNCAMENTO, convertido.getArredondamento());
        Real teto = Dolar.de("0.01").paraReal(PTAX, MetodoArredondamento.TETO);
        assertEquals("0.06", teto.getValor().toPlainString());
        assertSame(MetodoArredondamento.TETO, teto.getArredondamento());
        Dinheiro herdado = Dolar.de("0.01", MetodoArredondamento.PARA_CIMA).converter(PTAX);
        assertSame(MetodoArredondamento.PARA_CIMA, herdado.getArredondamento());
        assertEquals("0.06", herdado.getValor().toPlainString());
    }

    @Test
    void conversaoDevolveOTipoCanonicoDaMoedaDeDestino() {
        TaxaCambio paraIene = TaxaCambio.de(Moeda.USD, Moeda.deIso("JPY", 0), "150.5");
        Dinheiro iene = Dolar.de("10.00").converter(paraIene);
        assertEquals("1505", iene.getValor().toPlainString());
        assertEquals("JPY", iene.getMoeda().getCodigo());
        assertEquals(QuantiaMonetaria.class, iene.getClass());
    }
}
