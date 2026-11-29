package io.github.brasil4j.financas;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Política de distribuição de resíduo da biblioteca: método dos maiores restos, que difere só no desempate.
 */
public enum PoliticaResiduo implements CriterioResiduo {
    /** Maiores restos; em empate, o menor índice recebe primeiro (padrão de {@code ratear}, {@code alocar} e {@code NO_TOTAL}). */
    PRIMEIRAS_PARCELAS {
        @Override
        Comparator<Integer> desempate() {
            return Comparator.naturalOrder();
        }
    },

    /** Maiores restos; em empate, o maior índice recebe primeiro. */
    ULTIMAS_PARCELAS {
        @Override
        Comparator<Integer> desempate() {
            return Comparator.reverseOrder();
        }
    };

    abstract Comparator<Integer> desempate();

    /**
     * {@inheritDoc}
     *
     * <p>Escolhe os {@code unidades} maiores restos, desempatando conforme a constante.
     */
    @Override
    public int[] escolher(BigInteger[] restos, int unidades) {
        Integer[] indices = new Integer[restos.length];
        for (int i = 0; i < indices.length; i++) {
            indices[i] = i;
        }
        Comparator<Integer> porResto = (a, b) -> restos[b].compareTo(restos[a]);
        Arrays.sort(indices, porResto.thenComparing(desempate()));
        int[] escolhidos = new int[unidades];
        for (int i = 0; i < unidades; i++) {
            escolhidos[i] = indices[i];
        }
        return escolhidos;
    }
}
