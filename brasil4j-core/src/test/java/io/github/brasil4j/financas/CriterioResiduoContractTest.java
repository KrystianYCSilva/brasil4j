package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contrato abstrato (LSP, TQ-3) de {@link CriterioResiduo}: o núcleo só mostra ao critério os itens elegíveis
 * (resto positivo), entrega cópia defensiva, valida o retorno e garante soma exata e faixa {@code {piso, teto}}
 * por item, qualquer que seja a escolha. Spec 015, T044.
 */
abstract class CriterioResiduoContractTest {

    private static final String ESCOLHA_INVALIDA = "O critério de resíduo devolveu uma escolha inválida.";

    /** @return critério sob contrato */
    protected abstract CriterioResiduo criterio();

    private static String texto(Dinheiro valor) {
        return valor.getValor().toPlainString();
    }

    private static BigDecimal soma(List<? extends Dinheiro> partes) {
        BigDecimal total = BigDecimal.ZERO;
        for (Dinheiro parte : partes) {
            total = total.add(parte.getValor());
        }
        return total;
    }

    @Test
    void rateioPreservaASomaExataEDaNoMaximoUmaUnidadeExtraPorItem() {
        List<Real> partes = Real.de("100.00").ratear(3, criterio());
        assertEquals(3, partes.size());
        assertEquals(new BigDecimal("100.00"), soma(partes));
        int extras = 0;
        for (Real parte : partes) {
            String t = texto(parte);
            assertTrue("33.33".equals(t) || "33.34".equals(t), t);
            extras += "33.34".equals(t) ? 1 : 0;
        }
        assertEquals(1, extras);
    }

    @Test
    void rateioDeTotalNegativoCreditaResiduoComOSinalDoTotal() {
        List<Real> partes = Real.de("-0.05").ratear(3, criterio());
        assertEquals(new BigDecimal("-0.05"), soma(partes));
        for (Real parte : partes) {
            String t = texto(parte);
            assertTrue("-0.02".equals(t) || "-0.01".equals(t), t);
        }
    }

    @Test
    void alocacaoNuncaCreditaPesoZeroNemFaixaSemFracao() {
        List<BigDecimal> pesos = Arrays.asList(BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ONE);
        List<Real> partes = Real.de("0.03").alocar(pesos, criterio());
        assertEquals("0.00", texto(partes.get(0)));
        assertEquals(new BigDecimal("0.03"), soma(partes));
        List<Real> negativas = Real.de("-0.03").alocar(pesos, criterio());
        assertEquals("0.00", texto(negativas.get(0)));
        assertEquals(new BigDecimal("-0.03"), soma(negativas));
    }

    @Test
    void criterioRecebeSoOsElegiveisEAQuantidadeExataDeUnidades() {
        AtomicReference<int[]> visto = new AtomicReference<>();
        CriterioResiduo espia = (restos, unidades) -> {
            visto.set(new int[] {restos.length, unidades});
            return criterio().escolher(restos, unidades);
        };
        Real.de("0.05").ratear(3, espia);
        assertEquals(Arrays.toString(new int[] {3, 2}), Arrays.toString(visto.get()));
        Real.de("0.03").alocar(Arrays.asList(BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ONE), espia);
        assertEquals(Arrays.toString(new int[] {2, 1}), Arrays.toString(visto.get()));
    }

    @Test
    void criterioNaoEInvocadoQuandoNaoHaResiduo() {
        AtomicInteger chamadas = new AtomicInteger();
        CriterioResiduo contador = (restos, unidades) -> {
            chamadas.incrementAndGet();
            return criterio().escolher(restos, unidades);
        };
        Real.de("100.00").ratear(4, contador);
        Real.de("100.00").alocar(Arrays.asList(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE), contador);
        Real.de("0.00").ratear(3, contador);
        assertEquals(0, chamadas.get());
    }

    @Test
    void porFaixaNaoInvocaOCriterioEReconciliacaoNoTotalInvocaComOsEmpatados() {
        TabelaProgressiva<Real> tabela = TabelaProgressiva.emReais()
                .faixaAte("1.00", Percentual.de("0.5"))
                .faixaAte("2.00", Percentual.de("0.5"))
                .faixaAcima(Percentual.de("0.5"));
        AtomicInteger chamadas = new AtomicInteger();
        AtomicReference<int[]> visto = new AtomicReference<>();
        CriterioResiduo espia = (restos, unidades) -> {
            chamadas.incrementAndGet();
            visto.set(new int[] {restos.length, unidades});
            return criterio().escolher(restos, unidades);
        };
        tabela.apurar(Real.de("2.00"), ModoApuracaoProgressiva.POR_FAIXA, MetodoArredondamento.ABNT_NBR_5891, espia);
        assertEquals(0, chamadas.get());
        ApuracaoProgressiva<Real> noTotal =
                tabela.apurar(Real.de("2.00"), ModoApuracaoProgressiva.NO_TOTAL, MetodoArredondamento.ABNT_NBR_5891, espia);
        assertEquals(1, chamadas.get());
        assertEquals(Arrays.toString(new int[] {2, 1}), Arrays.toString(visto.get()));
        assertEquals("0.01", texto(noTotal.getValorTotal()));
        BigDecimal somaFaixas = BigDecimal.ZERO;
        for (FaixaApurada<Real> faixa : noTotal.getFaixas()) {
            somaFaixas = somaFaixas.add(faixa.getValorApurado().getValor());
        }
        assertEquals(new BigDecimal("0.01"), somaFaixas);
    }

    @Test
    void criterioNuloFalhaComNullPointerExceptionMesmoEmPorFaixa() {
        String mensagem = "O critério de resíduo não pode ser nulo.";
        assertEquals(
                mensagem,
                assertThrowsExactly(NullPointerException.class, () -> Real.de("1.00").ratear(3, (CriterioResiduo) null))
                        .getMessage());
        assertEquals(
                mensagem,
                assertThrowsExactly(
                                NullPointerException.class,
                                () -> Real.de("1.00").alocar(Arrays.asList(BigDecimal.ONE), (CriterioResiduo) null))
                        .getMessage());
        TabelaProgressiva<Real> tabela = TabelaProgressiva.emReais().faixaAcima(Percentual.CEM);
        assertEquals(
                mensagem,
                assertThrowsExactly(
                                NullPointerException.class,
                                () -> tabela.apurar(
                                        Real.de("1.00"),
                                        ModoApuracaoProgressiva.POR_FAIXA,
                                        MetodoArredondamento.ABNT_NBR_5891,
                                        null))
                        .getMessage());
    }

    @Test
    void criterioRecebeCopiaDefensivaDosRestos() {
        CriterioResiduo destrutivo = (restos, unidades) -> {
            int[] escolha = criterio().escolher(restos.clone(), unidades);
            Arrays.fill(restos, BigInteger.ZERO);
            return escolha;
        };
        List<Real> partes = Real.de("100.00").ratear(3, destrutivo);
        assertEquals(new BigDecimal("100.00"), soma(partes));
        assertEquals(partes, Real.de("100.00").ratear(3, destrutivo));
    }

    @Test
    void nucleoRejeitaEscolhaInvalidaComMensagemEstatica() {
        CriterioResiduo[] invalidos = {
            (restos, unidades) -> null,
            (restos, unidades) -> new int[unidades + 1],
            (restos, unidades) -> new int[0],
            (restos, unidades) -> new int[] {0, 0},
            (restos, unidades) -> new int[] {0, restos.length},
            (restos, unidades) -> new int[] {-1, 1},
        };
        for (CriterioResiduo invalido : invalidos) {
            IllegalArgumentException erro = assertThrowsExactly(
                    IllegalArgumentException.class, () -> Real.de("0.05").ratear(3, invalido));
            assertEquals(ESCOLHA_INVALIDA, erro.getMessage());
        }
    }
}
