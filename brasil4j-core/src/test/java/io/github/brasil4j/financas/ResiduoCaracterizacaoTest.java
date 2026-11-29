package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Caracterização (TQ-2) da distribuição de resíduo (Spec 015, T009/T047): {@code ratear} por política,
 * {@code alocar} (Hamilton) com empates e escalas distintas e a reconciliação {@code NO_TOTAL} com empates.
 * Os vetores ficam congelados para provar a equivalência com {@code CriterioResiduo}.
 */
class ResiduoCaracterizacaoTest {

    private static List<String> textos(List<? extends Dinheiro> valores) {
        String[] saida = new String[valores.size()];
        for (int i = 0; i < saida.length; i++) {
            saida[i] = valores.get(i).getValor().toPlainString();
        }
        return Arrays.asList(saida);
    }

    @Test
    void rateiaRestoPositivoNasPrimeirasOuNasUltimasParcelas() {
        Real total = Real.de("0.05");
        assertEquals(Arrays.asList("0.02", "0.02", "0.01"), textos(total.ratear(3, PoliticaResiduo.PRIMEIRAS_PARCELAS)));
        assertEquals(Arrays.asList("0.01", "0.02", "0.02"), textos(total.ratear(3, PoliticaResiduo.ULTIMAS_PARCELAS)));
        assertEquals(Arrays.asList("0.02", "0.02", "0.01"), textos(total.ratear(3)));
    }

    @Test
    void rateiaTotalNegativoComResiduoDeSinalIgualAoTotal() {
        Real total = Real.de("-0.05");
        assertEquals(Arrays.asList("-0.02", "-0.02", "-0.01"), textos(total.ratear(3, PoliticaResiduo.PRIMEIRAS_PARCELAS)));
        assertEquals(Arrays.asList("-0.01", "-0.02", "-0.02"), textos(total.ratear(3, PoliticaResiduo.ULTIMAS_PARCELAS)));
    }

    @Test
    void rateiaTodosOsRestosPossiveisDeUmaDivisaoPorSete() {
        Moeda iene = Moeda.deIso("JPY", 0);
        for (int resto = 0; resto < 7; resto++) {
            QuantiaMonetaria total = QuantiaMonetaria.de(String.valueOf(70 + resto), iene);
            List<String> primeiras = textos(total.ratear(7, PoliticaResiduo.PRIMEIRAS_PARCELAS));
            List<String> ultimas = textos(total.ratear(7, PoliticaResiduo.ULTIMAS_PARCELAS));
            for (int i = 0; i < 7; i++) {
                assertEquals(String.valueOf(10 + (i < resto ? 1 : 0)), primeiras.get(i));
                assertEquals(String.valueOf(10 + (i >= 7 - resto ? 1 : 0)), ultimas.get(i));
            }
        }
    }

    @Test
    void rateiaDivisaoExataETotalZeroSemResiduo() {
        assertEquals(Arrays.asList("0.01", "0.01", "0.01", "0.01"), textos(Real.de("0.04").ratear(4)));
        assertEquals(Arrays.asList("0.00", "0.00", "0.00"), textos(Real.de("0.00").ratear(3)));
        assertEquals(Arrays.asList("33.34", "33.33", "33.33"), textos(Real.de("100.00").ratear(3)));
    }

    @Test
    void alocaPesosIguaisDesempatandoPelaPosicao() {
        List<BigDecimal> pesos = Arrays.asList(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE);
        assertEquals(Arrays.asList("33.34", "33.33", "33.33"), textos(Real.de("100.00").alocar(pesos)));
        assertEquals(Arrays.asList("-33.34", "-33.33", "-33.33"), textos(Real.de("-100.00").alocar(pesos)));
    }

    @Test
    void alocaPesosDeEscalasDistintasPeloMaiorResto() {
        List<BigDecimal> pesos = Arrays.asList(new BigDecimal("1.0"), new BigDecimal("2"));
        assertEquals(Arrays.asList("33.33", "66.67"), textos(Real.de("100.00").alocar(pesos)));
        List<BigDecimal> tres = Arrays.asList(new BigDecimal("0.5"), new BigDecimal("1.25"), new BigDecimal("3"));
        assertEquals(Arrays.asList("10.53", "26.31", "63.16"), textos(Real.de("100.00").alocar(tres)));
    }

    @Test
    void alocaPesoZeroSemCreditarUnidadeResidual() {
        List<BigDecimal> pesos = Arrays.asList(BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ONE);
        assertEquals(Arrays.asList("0.00", "0.02", "0.01"), textos(Real.de("0.03").alocar(pesos)));
        assertEquals(Arrays.asList("0.00", "-0.02", "-0.01"), textos(Real.de("-0.03").alocar(pesos)));
        assertEquals(Arrays.asList("0.00", "0.00", "0.00"), textos(Real.de("0.00").alocar(pesos)));
    }

    @Test
    void reconciliaNoTotalComEmpatesDeRestoPelaPosicao() {
        TabelaProgressiva<Real> tabela = TabelaProgressiva.emReais()
                .faixaAte("1.00", Percentual.de("0.5"))
                .faixaAte("2.00", Percentual.de("0.5"))
                .faixaAcima(Percentual.de("0.5"));
        ApuracaoProgressiva<Real> noTotal = tabela.apurar(Real.de("2.00"), ModoApuracaoProgressiva.NO_TOTAL);
        assertEquals("0.01", noTotal.getValorTotal().getValor().toPlainString());
        assertEquals(
                Arrays.asList("0.01", "0.00", "0.00"),
                Arrays.asList(
                        noTotal.getFaixas().get(0).getValorApurado().getValor().toPlainString(),
                        noTotal.getFaixas().get(1).getValorApurado().getValor().toPlainString(),
                        noTotal.getFaixas().get(2).getValorApurado().getValor().toPlainString()));

        ApuracaoProgressiva<Real> porFaixa = tabela.apurar(Real.de("2.00"), ModoApuracaoProgressiva.POR_FAIXA);
        assertEquals("0.00", porFaixa.getValorTotal().getValor().toPlainString());
    }
}
