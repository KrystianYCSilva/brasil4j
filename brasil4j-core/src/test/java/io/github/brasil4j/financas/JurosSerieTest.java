package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.github.brasil4j.financas.VetoresJuros.FATOR_SERIE_1_2_3;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/** Spec 013, T035: fator e taxa acumulados e montante da série (racional exato, research D6; F-25). */
class JurosSerieTest {
    private static final List<Percentual> SERIE =
            Arrays.asList(Percentual.de("1"), Percentual.de("2"), Percentual.de("3"));
    private static final String MENSAGEM_TAMANHO = "A série de taxas deve conter entre 1 e 10000 itens.";
    private static final String MENSAGEM_NULO = "A série de taxas não pode ser nula nem conter itens nulos.";

    private static List<Percentual> repetir(Percentual taxa, int vezes) {
        return new ArrayList<>(Collections.nCopies(vezes, taxa));
    }

    @Test
    void vetorDaSerieUmDoisTres() {
        assertEquals(new BigDecimal(FATOR_SERIE_1_2_3), Juros.PADRAO.fatorAcumulado(SERIE));
        assertEquals(Percentual.deFator(new BigDecimal("0.061106")), Juros.PADRAO.taxaAcumulada(SERIE));
        assertEquals(Real.de("1061.11"), Juros.PADRAO.aplicarSerie(Real.de("1000.00"), SERIE));
        assertEquals(Real.de("1061.11"), Juros.PADRAO.aplicarSerie(Real.de("1000.00"), SERIE, MetodoArredondamento.TETO));
        Real piso = Juros.PADRAO.aplicarSerie(Real.de("1000.00"), SERIE, MetodoArredondamento.PISO);
        assertEquals(Real.de("1061.10"), piso);
        assertSame(MetodoArredondamento.PISO, piso.getArredondamento());
    }

    @Test
    void aplicarSerieEhATaxaAcumuladaAcrescidaAoCapital() {
        Dolar capital = Dolar.de("-777.77", MetodoArredondamento.FINANCEIRO);
        Percentual acumulada = Juros.PADRAO.taxaAcumulada(SERIE);
        Dolar montante = Juros.PADRAO.aplicarSerie(capital, SERIE);
        assertEquals(acumulada.acrescentarEm(capital), montante);
        assertSame(MetodoArredondamento.FINANCEIRO, montante.getArredondamento());
    }

    @Test
    void serieUnitariaEhAPropriaTaxaESerieLongaEquivaleAPotencia() {
        assertEquals(Percentual.de("12"), Juros.PADRAO.taxaAcumulada(Collections.singletonList(Percentual.de("12"))));
        List<Percentual> longa = repetir(Percentual.dePontosBase(1), 10000);
        assertEquals(Juros.PADRAO.fatorComposto(Percentual.dePontosBase(1), Prazo.periodos(10000)),
                Juros.PADRAO.fatorAcumulado(longa));
        assertEquals(Juros.PADRAO.taxaEquivalente(Percentual.dePontosBase(1), Prazo.periodos(10000)),
                Juros.PADRAO.taxaAcumulada(longa));
    }

    @ParameterizedTest(name = "empate 1.25 em {0}")
    @CsvSource({"HALF_EVEN, 0.2, 1.2", "HALF_UP, 0.3, 1.3", "HALF_DOWN, 0.2, 1.2", "CEILING, 0.3, 1.3",
        "FLOOR, 0.2, 1.2", "UP, 0.3, 1.3", "DOWN, 0.2, 1.2"})
    void empateExatoDoProdutoEhDecididoPeloModo(RoundingMode modo, String taxa, String fator) {
        List<Percentual> serie = Arrays.asList(Percentual.de("2.4"), Percentual.de("22.0703125"));
        assertEquals(0, new BigDecimal(taxa).compareTo(
                Juros.com(new MathContext(1, modo)).taxaAcumulada(serie).getFator()));
        assertEquals(0, new BigDecimal(fator).compareTo(Juros.com(new MathContext(2, modo)).fatorAcumulado(serie)));
    }

    @Test
    void taxasNegativasECancelamentoExato() {
        List<Percentual> volta = Arrays.asList(Percentual.de("-50"), Percentual.de("100"));
        assertEquals(BigDecimal.ONE, Juros.PADRAO.fatorAcumulado(volta));
        assertEquals(Percentual.ZERO, Juros.PADRAO.taxaAcumulada(volta));
        assertEquals(Real.de("10.00"), Juros.PADRAO.aplicarSerie(Real.de("10.00"), volta));
        assertEquals(new BigDecimal("0.81"),
                Juros.PADRAO.fatorAcumulado(Arrays.asList(Percentual.de("-10"), Percentual.de("-10"))));
    }

    @Test
    void tamanhoDaSerie() {
        assertEquals(MENSAGEM_TAMANHO, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.fatorAcumulado(Collections.<Percentual>emptyList())).getMessage());
        assertEquals(MENSAGEM_TAMANHO, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.taxaAcumulada(repetir(Percentual.ZERO, 10001))).getMessage());
        assertEquals(MENSAGEM_TAMANHO, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.aplicarSerie(Real.de("1.00"), Collections.<Percentual>emptyList())).getMessage());
    }

    @Test
    void nulosETaxaInvalida() {
        assertEquals(MENSAGEM_NULO, assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.fatorAcumulado(null)).getMessage());
        assertEquals(MENSAGEM_NULO, assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.taxaAcumulada(Arrays.asList(Percentual.de("1"), null))).getMessage());
        assertEquals("O capital não pode ser nulo.", assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.aplicarSerie((Real) null, SERIE)).getMessage());
        assertEquals("A política de arredondamento não pode ser nula.", assertThrowsExactly(NullPointerException.class,
                () -> Juros.PADRAO.aplicarSerie(Real.de("1.00"), SERIE, null)).getMessage());
        assertEquals("A taxa deve ser maior que -100%.", assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.fatorAcumulado(Arrays.asList(Percentual.de("1"), Percentual.de("-100"))))
                .getMessage());
    }

    @Test
    void magnitudeDoProdutoEhLimitada() {
        String mensagem = "O fator resultante excede a ordem de grandeza suportada (10^-180 a 10^180).";
        assertEquals(mensagem, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.fatorAcumulado(repetir(Percentual.de("900"), 181))).getMessage());
        assertEquals(mensagem, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.taxaAcumulada(repetir(Percentual.de("-90"), 181))).getMessage());
        assertEquals(mensagem, assertThrowsExactly(IllegalArgumentException.class, () -> Juros.PADRAO.fatorAcumulado(
                repetir(Percentual.de("99999999999999999999999999999999999999"), 10000))).getMessage());
        assertEquals(0, new BigDecimal("1E+180").compareTo(Juros.PADRAO.fatorAcumulado(repetir(Percentual.de("900"), 180))));
        assertEquals(0, new BigDecimal("1E-180").compareTo(Juros.PADRAO.fatorAcumulado(repetir(Percentual.de("-90"), 180))));
        List<Percentual> faixa = repetir(Percentual.de("900"), 179);
        faixa.add(Percentual.deFator(new BigDecimal("9.0000000001")));
        assertEquals(mensagem, assertThrowsExactly(IllegalArgumentException.class,
                () -> Juros.PADRAO.fatorAcumulado(faixa)).getMessage());
    }

    @Test
    void produtoExatoEmArvoreIgualAoSequencial() {
        BigDecimal[] fatores = new BigDecimal[1000];
        BigDecimal sequencial = BigDecimal.ONE;
        for (int k = 0; k < fatores.length; k++) {
            fatores[k] = new BigDecimal("1.000000000000000000000000000000000000" + (k % 97 + 1));
            sequencial = sequencial.multiply(fatores[k]);
        }
        assertEquals(sequencial, ProdutoFatores.produtoExato(fatores));
        assertEquals(new BigDecimal("6"), ProdutoFatores.produtoExato(new BigDecimal[] {
            new BigDecimal("2"), new BigDecimal("3")}));
        assertEquals(new BigDecimal("7"), ProdutoFatores.produtoExato(new BigDecimal[] {new BigDecimal("7")}));
    }

    @Test
    void comparacaoExataAlemDoLimiteDirigido() {
        BigDecimal[] fatores = new BigDecimal[40];
        for (int k = 0; k < fatores.length; k++) {
            fatores[k] = new BigDecimal("1.0123456789012345678901234567890123456" + (k % 9 + 1));
        }
        BigDecimal exato = ProdutoFatores.produtoExato(fatores);
        ProdutoFatores produto = new ProdutoFatores(fatores);
        assertEquals(0, produto.compararCom(exato));
        assertEquals(1, produto.compararCom(exato.subtract(new BigDecimal("1E-3000"))));
        assertEquals(-1, produto.compararCom(exato.add(new BigDecimal("1E-3000"))));
        assertEquals(1, produto.compararCom(BigDecimal.ZERO));
        assertEquals(1, produto.compararCom(new BigDecimal("1.5")));
        assertEquals(-1, produto.compararCom(new BigDecimal("2")));
    }
}
