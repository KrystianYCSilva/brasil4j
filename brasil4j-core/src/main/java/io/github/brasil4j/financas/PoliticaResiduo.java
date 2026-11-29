package io.github.brasil4j.financas;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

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
     *
     * @throws NullPointerException se {@code restos} ou algum de seus elementos for nulo
     * @throws IllegalArgumentException se algum resto não for positivo ou se {@code unidades} estiver fora de
     *     {@code 0..restos.length}
     */
    @Override
    public int[] escolher(BigInteger[] restos, int unidades) {
        Objects.requireNonNull(restos, "Os restos não podem ser nulos.");
        for (BigInteger resto : restos) {
            Objects.requireNonNull(resto, "Os restos não podem conter elementos nulos.");
            if (resto.signum() <= 0) {
                throw new IllegalArgumentException("Os restos devem ser positivos.");
            }
        }
        if (unidades < 0 || unidades > restos.length) {
            throw new IllegalArgumentException("A quantidade de unidades deve estar entre 0 e a quantidade de restos.");
        }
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
