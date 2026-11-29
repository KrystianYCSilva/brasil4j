package io.github.brasil4j.financas;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Caracterização (TQ-2), só do que se preserva (Spec 015, T010): compatibilidade aritmética por
 * {@code (código, casas)} entre símbolos diferentes, instantâneo de implementação do consumidor e
 * {@code mesmaMoeda}. A igualdade de {@code MoedaPadrao} com símbolo entra como RED em T054/T056.
 */
class MoedaCompatibilidadeCaracterizacaoTest {

    private static final class MoedaConsumidor implements Moeda {
        private final String codigo;
        private final int casas;

        MoedaConsumidor(String codigo, int casas) {
            this.codigo = codigo;
            this.casas = casas;
        }

        @Override
        public String getCodigo() {
            return codigo;
        }

        @Override
        public int getCasasDecimais() {
            return casas;
        }
    }

    @Test
    void somaSubtraiEComparaMoedasDeSimbolosDiferentes() {
        Moeda a = Moeda.of("BRX", 2, "A");
        Moeda b = Moeda.of("BRX", 2, "B");
        QuantiaMonetaria um = QuantiaMonetaria.de("1.50", a);
        QuantiaMonetaria dois = QuantiaMonetaria.de("2.25", b);
        assertEquals("3.75", um.somar(dois).getValor().toPlainString());
        assertEquals("-0.75", um.subtrair(dois).getValor().toPlainString());
        assertEquals("3.75", um.somarMesmaMoeda(dois).getValor().toPlainString());
        assertTrue(um.compareTo(dois) < 0);
        assertTrue(dois.compararMesmaMoeda(um) > 0);
    }

    @Test
    void mesmaMoedaConsideraCodigoECasasEIgnoraSimbolo() {
        assertTrue(Moeda.mesmaMoeda(Moeda.of("BRX", 2, "A"), Moeda.of("BRX", 2, "B")));
        assertTrue(Moeda.mesmaMoeda(Moeda.BRL, Moeda.of("BRL", 2, "BRL")));
        assertFalse(Moeda.mesmaMoeda(Moeda.of("BRX", 2, "A"), Moeda.of("BRX", 3, "A")));
        assertFalse(Moeda.mesmaMoeda(Moeda.of("BRX", 2, "A"), Moeda.of("BRY", 2, "A")));
        assertFalse(Moeda.mesmaMoeda(null, Moeda.BRL));
        assertFalse(Moeda.mesmaMoeda(Moeda.BRL, null));
        assertFalse(Moeda.mesmaMoeda(null, null));
    }

    @Test
    void capturaInstantaneoDeMoedaDoConsumidorComSimboloPadraoIgualAoCodigo() {
        Moeda consumidor = new MoedaConsumidor("XCN", 2);
        QuantiaMonetaria valor = QuantiaMonetaria.de("10.00", consumidor);
        assertEquals("XCN", valor.getMoeda().getCodigo());
        assertEquals("XCN", valor.getMoeda().getSimbolo());
        assertEquals(2, valor.getMoeda().getCasasDecimais());
        assertTrue(Moeda.mesmaMoeda(consumidor, valor.getMoeda()));
        assertEquals("XCN 10.00", valor.toString());
    }

    @Test
    void moedaCanonicaDescartaOSimboloPersonalizado() {
        Dinheiro valor = Dinheiro.de("1.00", Moeda.of("BRL", 2, "X"));
        assertEquals(Moeda.BRL.getSimbolo(), valor.getMoeda().getSimbolo());
        assertTrue(valor instanceof Real);
    }

    @Test
    void conversaoEntreMoedasNaoCanonicasIgnoraSimbolo() {
        Moeda origemA = Moeda.of("BRX", 2, "A");
        Moeda origemB = Moeda.of("BRX", 2, "B");
        TaxaCambio taxa = TaxaCambio.de(origemA, Moeda.BRL, new BigDecimal("2"));
        Dinheiro convertido = QuantiaMonetaria.de("10.00", origemB).converter(taxa);
        assertEquals(Real.de("20.00"), convertido);
    }

    @Test
    void tabelaProgressivaAceitaBaseEmMoedaDeMesmoCodigoECasas() {
        Moeda a = Moeda.of("BRX", 2, "A");
        Moeda b = Moeda.of("BRX", 2, "B");
        TabelaProgressiva<Dinheiro> tabela = TabelaProgressiva.paraMoeda(a)
                .faixaAte(QuantiaMonetaria.de("100.00", a), Percentual.de("10"))
                .faixaAcima(Percentual.de("20"));
        ApuracaoProgressiva<Dinheiro> apuracao = tabela.apurar(QuantiaMonetaria.de("100.00", b));
        assertEquals("10.00", apuracao.getValorTotal().getValor().toPlainString());
    }
}
