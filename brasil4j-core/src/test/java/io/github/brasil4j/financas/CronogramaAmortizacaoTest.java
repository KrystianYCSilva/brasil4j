package io.github.brasil4j.financas;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/** Spec 013, T040: invariantes universais de {@link CronogramaAmortizacao} validadas na fábrica (F-26). */
class CronogramaAmortizacaoTest {
    private static final Percentual UM_PCT = Percentual.de("1");

    private static Real r(String valor) {
        return Real.de(valor);
    }

    /** Cronograma americano manual de {@code R$ 300.00}, {@code 1%}, {@code 3}: juros {@code 3.00} e principal no fim. */
    private static List<ParcelaAmortizacao<Real>> americano() {
        return new ArrayList<>(Arrays.asList(
                ParcelaAmortizacao.de(1, r("300.00"), r("3.00"), Real.ZERO),
                ParcelaAmortizacao.de(2, r("300.00"), r("3.00"), Real.ZERO),
                ParcelaAmortizacao.de(3, r("300.00"), r("3.00"), r("300.00"))));
    }

    @Test
    void totaisCalculadosNaConstrucaoComAPoliticaDoPrincipal() {
        Real principal = Real.de("300.00", MetodoArredondamento.PISO);
        CronogramaAmortizacao<Real> cronograma = CronogramaAmortizacao.de(principal, UM_PCT, americano());
        assertSame(principal, cronograma.getPrincipal());
        assertEquals(UM_PCT, cronograma.getTaxaPorPeriodo());
        assertEquals(3, cronograma.getQuantidadeParcelas());
        assertEquals(r("9.00"), cronograma.getTotalJuros());
        assertEquals(r("300.00"), cronograma.getTotalAmortizado());
        assertEquals(r("309.00"), cronograma.getTotalPago());
        assertSame(MetodoArredondamento.PISO, cronograma.getTotalJuros().getArredondamento());
        assertSame(MetodoArredondamento.PISO, cronograma.getTotalPago().getArredondamento());
        assertSame(MetodoArredondamento.PISO, cronograma.getTotalAmortizado().getArredondamento());
    }

    @Test
    void listaEhCopiadaDefensivamenteEImutavel() {
        List<ParcelaAmortizacao<Real>> parcelas = americano();
        CronogramaAmortizacao<Real> cronograma = CronogramaAmortizacao.de(r("300.00"), UM_PCT, parcelas);
        parcelas.clear();
        assertEquals(3, cronograma.getParcelas().size());
        assertThrows(UnsupportedOperationException.class, () -> cronograma.getParcelas().clear());
    }

    @Test
    void quitacaoAntecipadaComParcelasZeradas() {
        List<ParcelaAmortizacao<Real>> parcelas = Arrays.asList(
                ParcelaAmortizacao.de(1, r("0.02"), Real.ZERO, r("0.01")),
                ParcelaAmortizacao.de(2, r("0.01"), Real.ZERO, r("0.01")),
                ParcelaAmortizacao.de(3, Real.ZERO, Real.ZERO, Real.ZERO));
        CronogramaAmortizacao<Real> cronograma = CronogramaAmortizacao.de(r("0.02"), UM_PCT, parcelas);
        assertEquals(r("0.02"), cronograma.getTotalPago());
        assertEquals(Real.ZERO, cronograma.getTotalJuros());
    }

    @Test
    void encadeamentoNumeracaoESaldoFinal() {
        assertEquals("Os saldos do cronograma não são encadeados.", assertThrowsExactly(IllegalArgumentException.class,
                () -> CronogramaAmortizacao.de(r("300.01"), UM_PCT, americano())).getMessage());
        List<ParcelaAmortizacao<Real>> quebrado = Arrays.asList(
                ParcelaAmortizacao.de(1, r("2.00"), Real.ZERO, r("1.00")),
                ParcelaAmortizacao.de(2, r("1.50"), Real.ZERO, r("1.50")));
        assertEquals("Os saldos do cronograma não são encadeados.", assertThrowsExactly(IllegalArgumentException.class,
                () -> CronogramaAmortizacao.de(r("2.00"), UM_PCT, quebrado)).getMessage());
        List<ParcelaAmortizacao<Real>> pulando = Arrays.asList(
                ParcelaAmortizacao.de(1, r("2.00"), Real.ZERO, r("1.00")),
                ParcelaAmortizacao.de(3, r("1.00"), Real.ZERO, r("1.00")));
        assertEquals("A numeração das parcelas deve ser contígua a partir de 1.", assertThrowsExactly(
                IllegalArgumentException.class, () -> CronogramaAmortizacao.de(r("2.00"), UM_PCT, pulando)).getMessage());
        List<ParcelaAmortizacao<Real>> comecandoEm2 = Collections.singletonList(
                ParcelaAmortizacao.de(2, r("2.00"), Real.ZERO, r("2.00")));
        assertEquals("A numeração das parcelas deve ser contígua a partir de 1.", assertThrowsExactly(
                IllegalArgumentException.class, () -> CronogramaAmortizacao.de(r("2.00"), UM_PCT, comecandoEm2))
                .getMessage());
        List<ParcelaAmortizacao<Real>> sobra = Arrays.asList(
                ParcelaAmortizacao.de(1, r("2.00"), Real.ZERO, r("1.00")),
                ParcelaAmortizacao.de(2, r("1.00"), Real.ZERO, r("0.99")));
        assertEquals("O saldo final do cronograma deve ser zero.", assertThrowsExactly(IllegalArgumentException.class,
                () -> CronogramaAmortizacao.de(r("2.00"), UM_PCT, sobra)).getMessage());
    }

    @Test
    void dominioDoCronograma() {
        assertEquals("O principal deve ser positivo.", assertThrowsExactly(IllegalArgumentException.class,
                () -> CronogramaAmortizacao.de(Real.ZERO, UM_PCT, americano())).getMessage());
        assertEquals("O principal deve ser positivo.", assertThrowsExactly(IllegalArgumentException.class,
                () -> CronogramaAmortizacao.de(r("-300.00"), UM_PCT, americano())).getMessage());
        assertEquals("A taxa por período não pode ser negativa.", assertThrowsExactly(IllegalArgumentException.class,
                () -> CronogramaAmortizacao.de(r("300.00"), Percentual.de("-1"), americano())).getMessage());
        String quantidade = "A quantidade de parcelas deve estar entre 1 e 1200.";
        assertEquals(quantidade, assertThrowsExactly(IllegalArgumentException.class,
                () -> CronogramaAmortizacao.de(r("300.00"), UM_PCT, Collections.<ParcelaAmortizacao<Real>>emptyList()))
                .getMessage());
        List<ParcelaAmortizacao<Real>> longa = new ArrayList<>(Collections.nCopies(1201,
                ParcelaAmortizacao.de(1, Real.ZERO, Real.ZERO, Real.ZERO)));
        assertEquals(quantidade, assertThrowsExactly(IllegalArgumentException.class,
                () -> CronogramaAmortizacao.de(r("300.00"), UM_PCT, longa)).getMessage());
        assertEquals(CronogramaAmortizacao.de(r("300.00"), Percentual.ZERO, Collections.singletonList(
                ParcelaAmortizacao.de(1, r("300.00"), Real.ZERO, r("300.00")))).getTotalPago(), r("300.00"));
    }

    @Test
    void cronogramaDe1200ParcelasEhAceito() {
        List<ParcelaAmortizacao<Real>> parcelas = new ArrayList<>();
        Real saldo = r("12.00");
        for (int k = 1; k <= 1200; k++) {
            ParcelaAmortizacao<Real> parcela = ParcelaAmortizacao.de(k, saldo, Real.ZERO, r("0.01"));
            parcelas.add(parcela);
            saldo = parcela.getSaldoFinal();
        }
        assertEquals(1200, CronogramaAmortizacao.de(r("12.00"), Percentual.ZERO, parcelas).getQuantidadeParcelas());
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void moedaDasParcelasDeveSerADoPrincipal() {
        List dolares = Collections.singletonList(ParcelaAmortizacao.de(1, Dolar.de("1.00"), Dolar.ZERO, Dolar.de("1.00")));
        assertEquals("Os valores monetários devem ter a mesma moeda.", assertThrowsExactly(
                IllegalArgumentException.class, () -> CronogramaAmortizacao.de(r("1.00"), UM_PCT, dolares)).getMessage());
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void listaPoluidaPorTipoBrutoFalhaComMensagemEstatica() {
        List poluida = new ArrayList(americano());
        poluida.add(1, "não é parcela");
        IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class,
                () -> CronogramaAmortizacao.de(r("300.00"), UM_PCT, poluida));
        assertEquals("A lista de parcelas deve conter somente parcelas de amortização.", erro.getMessage());
    }

    @Test
    void totaisAcimaDe38DigitosSaoRejeitadosNaFabrica() {
        Real principal = r("900000000000000000000000000000000000.00");
        Real juros = r("400000000000000000000000000000000000.00");
        List<ParcelaAmortizacao<Real>> parcelas = Arrays.asList(
                ParcelaAmortizacao.de(1, principal, juros, r("500000000000000000000000000000000000.00")),
                ParcelaAmortizacao.de(2, juros, juros, juros));
        IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class,
                () -> CronogramaAmortizacao.de(principal, UM_PCT, parcelas));
        assertEquals("O resultado monetário excede a precisão máxima suportada (38 dígitos).", erro.getMessage());
    }

    @Test
    void nulos() {
        assertEquals("O principal não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> CronogramaAmortizacao.de(null, UM_PCT, americano())).getMessage());
        assertEquals("A taxa por período não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> CronogramaAmortizacao.de(r("300.00"), null, americano())).getMessage());
        String lista = "A lista de parcelas não pode ser nula nem conter itens nulos.";
        assertEquals(lista, assertThrowsExactly(NullPointerException.class,
                () -> CronogramaAmortizacao.de(r("300.00"), UM_PCT, null)).getMessage());
        List<ParcelaAmortizacao<Real>> comNulo = americano();
        comNulo.set(1, null);
        assertEquals(lista, assertThrowsExactly(NullPointerException.class,
                () -> CronogramaAmortizacao.de(r("300.00"), UM_PCT, comNulo)).getMessage());
    }

    @Test
    void igualdadeHashETexto() {
        CronogramaAmortizacao<Real> a = CronogramaAmortizacao.de(r("300.00"), UM_PCT, americano());
        CronogramaAmortizacao<Real> b = CronogramaAmortizacao.de(Real.de("300.00", MetodoArredondamento.TETO), UM_PCT,
                americano());
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(a, a);
        assertNotEquals(a, CronogramaAmortizacao.de(r("300.00"), Percentual.de("2"), americano()));
        List<ParcelaAmortizacao<Real>> outra = Arrays.asList(
                ParcelaAmortizacao.de(1, r("300.00"), r("3.00"), r("300.00")));
        assertNotEquals(a, CronogramaAmortizacao.de(r("300.00"), UM_PCT, outra));
        assertNotEquals(a, CronogramaAmortizacao.de(r("301.00"), UM_PCT, Collections.singletonList(
                ParcelaAmortizacao.de(1, r("301.00"), r("3.00"), r("301.00")))));
        assertNotEquals(a.hashCode(), CronogramaAmortizacao.de(r("300.00"), Percentual.de("2"), americano()).hashCode());
        assertFalse(a.equals("cronograma"));
        assertFalse(a.equals(null));
        assertEquals("CronogramaAmortizacao[principal=BRL 300.00, taxaPorPeriodo=1%, parcelas=3, totalJuros=BRL 9.00,"
                + " totalPago=BRL 309.00]", a.toString());
    }
}
