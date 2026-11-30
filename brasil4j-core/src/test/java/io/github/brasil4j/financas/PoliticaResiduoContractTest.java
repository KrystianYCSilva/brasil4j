package io.github.brasil4j.financas;

import java.math.BigInteger;
import java.util.Arrays;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Contrato de {@link CriterioResiduo} com as duas constantes de {@link PoliticaResiduo}. Spec 015, T044. */
class PoliticaResiduoContractTest {

    private static BigInteger[] restos(long... valores) {
        BigInteger[] saida = new BigInteger[valores.length];
        for (int i = 0; i < valores.length; i++) {
            saida[i] = BigInteger.valueOf(valores[i]);
        }
        return saida;
    }

    private static String ordenado(int[] escolha) {
        int[] copia = escolha.clone();
        Arrays.sort(copia);
        return Arrays.toString(copia);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(PoliticaResiduo.class)
    void chamadaDiretaValidaPreCondicoesComMensagemEstatica(PoliticaResiduo politica) {
        assertEquals(
                "Os restos não podem ser nulos.",
                org.junit.jupiter.api.Assertions.assertThrowsExactly(
                                NullPointerException.class, () -> politica.escolher(null, 1))
                        .getMessage());
        assertEquals(
                "Os restos não podem conter elementos nulos.",
                org.junit.jupiter.api.Assertions.assertThrowsExactly(
                                NullPointerException.class,
                                () -> politica.escolher(new BigInteger[] {BigInteger.ONE, null}, 1))
                        .getMessage());
        String intervalo = "A quantidade de unidades deve estar entre 0 e a quantidade de restos.";
        for (int invalido : new int[] {-1, 3}) {
            assertEquals(
                    intervalo,
                    org.junit.jupiter.api.Assertions.assertThrowsExactly(
                                    IllegalArgumentException.class, () -> politica.escolher(restos(1, 2), invalido))
                            .getMessage());
        }
        String positivos = "Os restos devem ser positivos.";
        for (long ruim : new long[] {0, -1}) {
            assertEquals(
                    positivos,
                    org.junit.jupiter.api.Assertions.assertThrowsExactly(
                                    IllegalArgumentException.class, () -> politica.escolher(restos(1, ruim), 1))
                            .getMessage());
        }
        assertEquals(0, politica.escolher(restos(1, 2), 0).length);
    }

    @Nested
    class PrimeirasParcelas extends CriterioResiduoContractTest {
        @Override
        protected CriterioResiduo criterio() {
            return PoliticaResiduo.PRIMEIRAS_PARCELAS;
        }

        @Test
        void maioresRestosComEmpatePeloMenorIndice() {
            assertEquals("[1, 2]", ordenado(criterio().escolher(restos(1, 3, 3, 2), 2)));
            assertEquals("[0, 1, 3]", ordenado(criterio().escolher(restos(5, 5, 1, 5), 3)));
        }
    }

    @Nested
    class UltimasParcelas extends CriterioResiduoContractTest {
        @Override
        protected CriterioResiduo criterio() {
            return PoliticaResiduo.ULTIMAS_PARCELAS;
        }

        @Test
        void maioresRestosComEmpatePeloMaiorIndice() {
            assertEquals("[1, 2]", ordenado(criterio().escolher(restos(1, 3, 3, 2), 2)));
            assertEquals("[1, 3]", ordenado(criterio().escolher(restos(5, 5, 1, 5), 2)));
        }
    }
}
