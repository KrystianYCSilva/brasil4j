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
