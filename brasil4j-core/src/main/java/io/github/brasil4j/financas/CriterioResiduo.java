package io.github.brasil4j.financas;

import java.math.BigInteger;

/**
 * Critério de distribuição do resíduo (Strategy) em {@code ratear}, {@code alocar} e na reconciliação
 * {@link ModoApuracaoProgressiva#NO_TOTAL}: decide quais itens recebem as unidades mínimas que sobram depois
 * da divisão exata. {@link PoliticaResiduo} é a implementação da biblioteca (maiores restos).
 *
 * <p>O núcleo mostra ao critério apenas os itens <b>elegíveis</b>: aqueles de resto fracionário positivo, na
 * ordem original (itens de peso zero, de faixa de valor exato zero ou já exatos nunca aparecem, logo nunca são
 * creditados). O array {@code restos} é uma cópia defensiva que o critério pode alterar. O critério devolve
 * exatamente {@code unidades} índices distintos, relativos a esse array; o núcleo copia o retorno, valida
 * ({@link IllegalArgumentException} estática para {@code null}, tamanho, faixa ou repetição) e mapeia aos itens
 * originais. Cada item recebe no máximo uma unidade extra; a soma exata e a faixa {@code {piso, teto}} por item
 * são garantidas pelo núcleo. A escolha é livre entre os elegíveis: só {@link PoliticaResiduo} garante a
 * propriedade dos maiores restos.
 */
@FunctionalInterface
public interface CriterioResiduo {

    /**
     * Escolhe os itens que recebem uma unidade mínima extra.
     *
     * <p>Pré-condições (garantidas pelo núcleo; uma chamada direta que as viole recebe
     * {@link NullPointerException} para {@code restos} ou elemento nulo e {@link IllegalArgumentException}
     * para resto não positivo ou {@code unidades} fora de {@code 0..restos.length}, na implementação da
     * biblioteca): {@code restos} e seus elementos não nulos, restos estritamente positivos e
     * {@code 0 <= unidades <= restos.length} (o núcleo só invoca o critério com {@code unidades >= 1}).
     *
     * @param restos restos fracionários positivos dos itens elegíveis, na ordem original (cópia defensiva)
     * @param unidades quantidade de itens a escolher, {@code 1 <= unidades <= restos.length}
     * @return exatamente {@code unidades} índices distintos em {@code [0, restos.length)}
     */
    int[] escolher(BigInteger[] restos, int unidades);
}
