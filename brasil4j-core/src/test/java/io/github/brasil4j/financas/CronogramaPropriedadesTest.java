package io.github.brasil4j.financas;

import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Spec 013, T048 (SC-002): propriedades dos cronogramas com sementes fixas e oráculo independente de degeneração do
 * Price, calculado em {@link BigInteger} por arredondamento manual nos sete modos padrão.
 */
class CronogramaPropriedadesTest {
    private static final RoundingMode[] MODOS = {RoundingMode.HALF_EVEN, RoundingMode.HALF_UP, RoundingMode.HALF_DOWN,
        RoundingMode.FLOOR, RoundingMode.CEILING, RoundingMode.DOWN, RoundingMode.UP};
    private static final int[] CASAS = {0, 2, 3};

    /** Arredondamento manual de {@code num/den > 0} para inteiro, independente de {@code BigDecimal}. */
    static BigInteger arredondar(BigInteger num, BigInteger den, RoundingMode modo) {
        BigInteger[] qr = num.divideAndRemainder(den);
        BigInteger q = qr[0];
        int metade = qr[1].shiftLeft(1).compareTo(den);
        boolean sobe;
        switch (modo) {
            case CEILING:
            case UP:
                sobe = qr[1].signum() > 0;
                break;
            case HALF_UP:
                sobe = metade >= 0;
                break;
            case HALF_DOWN:
                sobe = metade > 0;
                break;
            case HALF_EVEN:
                sobe = metade > 0 || (metade == 0 && q.testBit(0));
                break;
            default:
                sobe = false;
        }
        return sobe ? q.add(BigInteger.ONE) : q;
    }

    /** Oráculo: com {@code i > 0} e {@code n > 1}, o Price é degenerado se a prestação arredondada {@code <=} juros 1. */
    static boolean degenerado(long principalMinimo, long taxaPontosBase, int n, RoundingMode modo) {
        if (taxaPontosBase == 0 || n == 1) {
            return false;
        }
        BigInteger p = BigInteger.valueOf(principalMinimo);
        BigInteger b = BigInteger.valueOf(10000);
        BigInteger i = BigInteger.valueOf(taxaPontosBase);
        BigInteger an = b.add(i).pow(n);
        BigInteger bn = b.pow(n);
        BigInteger prestacao = arredondar(p.multiply(i).multiply(an), b.multiply(an.subtract(bn)), modo);
        BigInteger juros = arredondar(p.multiply(i), b, modo);
        return prestacao.compareTo(juros) <= 0;
    }

    private static int sortearParcelas(Random aleatorio) {
        int faixa = aleatorio.nextInt(10);
        return faixa < 7 ? 1 + aleatorio.nextInt(60) : faixa < 9 ? 1 + aleatorio.nextInt(360) : 1 + aleatorio.nextInt(1200);
    }

    private static long sortearPrincipal(Random aleatorio, int casas) {
        long teto = 1_000_000_000L;
        for (int k = 0; k < casas; k++) {
            teto *= 10;
        }
        long magnitude = (long) Math.pow(10, aleatorio.nextInt(Long.toString(teto).length()));
        return Math.max(1, Math.min(teto, 1 + (long) (aleatorio.nextDouble() * magnitude)));
    }

    @Test
    void cronogramasSatisfazemAsInvariantesEOPriceRejeitaExatamenteOsDegenerados() {
        Random aleatorio = new Random(20261129L);
        Moeda[] moedas = {Moeda.deIso("JPY", 0), Moeda.deIso("BRL", 2), Moeda.deIso("KWD", 3)};
        int rejeitados = 0;
        for (int caso = 0; caso < 120; caso++) {
            int indiceCasas = aleatorio.nextInt(CASAS.length);
            RoundingMode modo = MODOS[aleatorio.nextInt(MODOS.length)];
            long principalMinimo = sortearPrincipal(aleatorio, CASAS[indiceCasas]);
            long pontosBase = aleatorio.nextInt(4) == 0 ? 0 : aleatorio.nextInt(1001);
            int n = sortearParcelas(aleatorio);
            Dinheiro principal = Dinheiro.deUnidadesMinimas(
                    principalMinimo, moedas[indiceCasas], MetodoArredondamento.deModoJdk(modo));
            Percentual taxa = Percentual.dePontosBase(pontosBase);

            verificar(SistemaAmortizacao.SAC.gerar(principal, taxa, n), true);
            verificar(SistemaAmortizacao.price(RegraDominio.aceitarTudo()).gerar(principal, taxa, n), true);
            if (degenerado(principalMinimo, pontosBase, n, modo)) {
                rejeitados++;
                assertThrowsExactly(IllegalArgumentException.class,
                        () -> SistemaAmortizacao.PRICE.gerar(principal, taxa, n));
            } else {
                CronogramaAmortizacao<Dinheiro> price = SistemaAmortizacao.PRICE.gerar(principal, taxa, n);
                verificar(price, true);
                assertEquals(price, SistemaAmortizacao.PRICE.<Dinheiro>motor().gerar(principal, taxa, n));
                if (n > 1 && pontosBase > 0) {
                    assertTrue(price.getParcelas().get(0).getAmortizacao().isPositivo());
                }
            }
        }
        assertTrue(rejeitados > 0, "a amostra deve incluir casos degenerados");
    }

    @Test
    void casosDegeneradosConhecidosConferemComOOraculo() {
        assertTrue(degenerado(1, 100, 3, RoundingMode.HALF_EVEN));
        assertTrue(degenerado(1, 100, 3, RoundingMode.CEILING));
        assertTrue(degenerado(100, 100, 1200, RoundingMode.HALF_EVEN));
        assertTrue(degenerado(100000, 100, 1200, RoundingMode.HALF_EVEN));
        assertFalse(degenerado(2, 100, 3, RoundingMode.HALF_EVEN));
        assertFalse(degenerado(100000, 100, 12, RoundingMode.HALF_EVEN));
        assertFalse(degenerado(1, 0, 3, RoundingMode.HALF_EVEN));
        assertFalse(degenerado(1, 100, 1, RoundingMode.HALF_EVEN));
        assertEquals(BigInteger.valueOf(3), arredondar(BigInteger.valueOf(5), BigInteger.valueOf(2), RoundingMode.HALF_UP));
        assertEquals(BigInteger.valueOf(2), arredondar(BigInteger.valueOf(5), BigInteger.valueOf(2), RoundingMode.HALF_EVEN));
        assertEquals(BigInteger.valueOf(2), arredondar(BigInteger.valueOf(5), BigInteger.valueOf(2), RoundingMode.HALF_DOWN));
    }

    /** Invariantes observáveis e, nos modos padrão, juros não crescentes. */
    private static <T extends Dinheiro> void verificar(CronogramaAmortizacao<T> cronograma, boolean modoPadrao) {
        assertEquals(cronograma.getPrincipal(), cronograma.getTotalAmortizado());
        Dinheiro anterior = null;
        Dinheiro saldo = cronograma.getPrincipal();
        for (ParcelaAmortizacao<T> parcela : cronograma.getParcelas()) {
            assertEquals(saldo, parcela.getSaldoInicial());
            assertFalse(parcela.getJuros().isNegativo());
            assertFalse(parcela.getAmortizacao().isNegativo());
            if (modoPadrao && anterior != null) {
                assertTrue(parcela.getJuros().compararMesmaMoeda(anterior) <= 0, "juros não crescentes");
            }
            anterior = parcela.getJuros();
            saldo = parcela.getSaldoFinal();
        }
        assertTrue(saldo.isZero());
    }
}
