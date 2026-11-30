package io.github.brasil4j.financas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/** Spec 013, T038: invariantes universais de {@link ParcelaAmortizacao} validadas na fábrica (research D11, D14; F-26). */
class ParcelaAmortizacaoTest {
    private static final String MESMA_MOEDA = "Os valores monetários devem ter a mesma moeda.";

    private static Real r(String valor) {
        return Real.de(valor);
    }

    @Test
    void derivadosSaoCalculadosNaFabricaComAPoliticaDoSaldoInicial() {
        Real saldo = Real.de("1000.00", MetodoArredondamento.TETO);
        ParcelaAmortizacao<Real> parcela = ParcelaAmortizacao.de(1, saldo, r("10.00"), r("78.85"));
        assertEquals(1, parcela.getNumero());
        assertSame(saldo, parcela.getSaldoInicial());
        assertEquals(r("10.00"), parcela.getJuros());
        assertEquals(r("78.85"), parcela.getAmortizacao());
        assertEquals(r("88.85"), parcela.getPrestacao());
        assertEquals(r("921.15"), parcela.getSaldoFinal());
        assertSame(MetodoArredondamento.TETO, parcela.getPrestacao().getArredondamento());
        assertSame(MetodoArredondamento.TETO, parcela.getSaldoFinal().getArredondamento());
        assertEquals(Real.class, parcela.getPrestacao().getClass());
    }

    @Test
    void quitacaoAntecipadaPermiteParcelaToda0EAmortizacaoIntegral() {
        ParcelaAmortizacao<Real> zerada = ParcelaAmortizacao.de(3, Real.ZERO, Real.ZERO, Real.ZERO);
        assertEquals(Real.ZERO, zerada.getPrestacao());
        assertEquals(Real.ZERO, zerada.getSaldoFinal());
        ParcelaAmortizacao<Real> ultima = ParcelaAmortizacao.de(12, r("87.96"), r("0.88"), r("87.96"));
        assertEquals(r("88.84"), ultima.getPrestacao());
        assertEquals(Real.ZERO, ultima.getSaldoFinal());
    }

    @Test
    void quantiasDeOutrasMoedasPreservamOSubtipo() {
        Moeda jpy = Moeda.deIso("JPY", 0);
        ParcelaAmortizacao<QuantiaMonetaria> parcela = ParcelaAmortizacao.de(
                1, QuantiaMonetaria.de("100000", jpy), QuantiaMonetaria.de("1000", jpy), QuantiaMonetaria.de("33002", jpy));
        assertEquals(QuantiaMonetaria.de("34002", jpy), parcela.getPrestacao());
        assertEquals(QuantiaMonetaria.class, parcela.getSaldoFinal().getClass());
    }

    @Test
    void rejeicoesComMensagensExatas() {
        assertEquals("O número da parcela deve ser positivo.", assertThrowsExactly(IllegalArgumentException.class,
                () -> ParcelaAmortizacao.de(0, r("1.00"), r("0.00"), r("0.00"))).getMessage());
        assertEquals("O saldo inicial não pode ser negativo.", assertThrowsExactly(IllegalArgumentException.class,
                () -> ParcelaAmortizacao.de(1, r("-1.00"), r("0.00"), r("0.00"))).getMessage());
        assertEquals("Os juros não podem ser negativos.", assertThrowsExactly(IllegalArgumentException.class,
                () -> ParcelaAmortizacao.de(1, r("1.00"), r("-0.01"), r("0.00"))).getMessage());
        String faixa = "A amortização deve estar entre zero e o saldo inicial.";
        assertEquals(faixa, assertThrowsExactly(IllegalArgumentException.class,
                () -> ParcelaAmortizacao.de(1, r("1.00"), r("0.00"), r("-0.01"))).getMessage());
        assertEquals(faixa, assertThrowsExactly(IllegalArgumentException.class,
                () -> ParcelaAmortizacao.de(1, r("1.00"), r("0.00"), r("1.01"))).getMessage());
        ParcelaAmortizacao.de(1, r("1.00"), r("0.00"), r("1.00"));
    }

    @Test
    void moedasDiferentesSaoRejeitadasComMensagemEstaticaAntesDeSomar() {
        Dinheiro dolar = Dolar.de("1.00");
        assertEquals(MESMA_MOEDA, assertThrowsExactly(IllegalArgumentException.class,
                () -> ParcelaAmortizacao.de(1, (Dinheiro) r("10.00"), dolar, (Dinheiro) r("1.00"))).getMessage());
        assertEquals(MESMA_MOEDA, assertThrowsExactly(IllegalArgumentException.class,
                () -> ParcelaAmortizacao.de(1, (Dinheiro) r("10.00"), (Dinheiro) r("1.00"), dolar)).getMessage());
        Dinheiro quatroCasas = Dinheiro.de("1.0000", Moeda.de("BRL", 4, "R$"));
        assertEquals(MESMA_MOEDA, assertThrowsExactly(IllegalArgumentException.class,
                () -> ParcelaAmortizacao.de(1, (Dinheiro) r("10.00"), quatroCasas, (Dinheiro) r("1.00"))).getMessage());
    }

    @Test
    void nulosLancamNullPointerException() {
        assertEquals("O saldo inicial não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> ParcelaAmortizacao.de(1, null, r("0.00"), r("0.00"))).getMessage());
        assertEquals("Os juros não podem ser nulos.", assertThrowsExactly(NullPointerException.class,
                () -> ParcelaAmortizacao.de(1, r("1.00"), null, r("0.00"))).getMessage());
        assertEquals("A amortização não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> ParcelaAmortizacao.de(1, r("1.00"), r("0.00"), null)).getMessage());
    }

    @Test
    void nulosSaoVerificadosAntesDoNumero() {
        assertEquals("O saldo inicial não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> ParcelaAmortizacao.de(0, null, r("0.00"), r("0.00"))).getMessage());
        assertEquals("A amortização não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> ParcelaAmortizacao.de(-1, r("1.00"), r("0.00"), null)).getMessage());
    }

    @Test
    void prestacaoAcimaDe38DigitosEhRejeitadaNaFabrica() {
        Real saldo = r("999999999999999999999999999999999999.99");
        IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class,
                () -> ParcelaAmortizacao.de(1, saldo, saldo, saldo));
        assertEquals("O resultado monetário excede a precisão máxima suportada (38 dígitos).", erro.getMessage());
    }

    @Test
    void igualdadeHashETexto() {
        ParcelaAmortizacao<Real> a = ParcelaAmortizacao.de(1, r("1000.00"), r("10.00"), r("78.85"));
        ParcelaAmortizacao<Real> b = ParcelaAmortizacao.de(
                1, Real.de("1000.00", MetodoArredondamento.PISO), r("10.00"), r("78.85"));
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(a, a);
        assertNotEquals(a, ParcelaAmortizacao.de(2, r("1000.00"), r("10.00"), r("78.85")));
        assertNotEquals(a, ParcelaAmortizacao.de(1, r("1000.01"), r("10.00"), r("78.85")));
        assertNotEquals(a, ParcelaAmortizacao.de(1, r("1000.00"), r("10.01"), r("78.85")));
        assertNotEquals(a, ParcelaAmortizacao.de(1, r("1000.00"), r("10.00"), r("78.86")));
        assertNotEquals(a.hashCode(), ParcelaAmortizacao.de(2, r("1000.00"), r("10.00"), r("78.85")).hashCode());
        assertFalse(a.equals("parcela"));
        assertFalse(a.equals(null));
        assertEquals("ParcelaAmortizacao[numero=1, saldoInicial=BRL 1000.00, juros=BRL 10.00, amortizacao=BRL 78.85,"
                + " prestacao=BRL 88.85, saldoFinal=BRL 921.15]", a.toString());
    }
}
