package io.github.brasil4j.financas;

/**
 * Opção de qualificação da subunidade quando a parte inteira da quantia é igual a zero em {@link ExtensoMonetario}.
 */
public enum SufixoSubunidadeIsolada {
    /** Exibe apenas a subunidade (ex.: {@code "cinquenta centavos"}, padrão). */
    NENHUM,

    /** Qualifica com {@code " de <unidadeSingular>"} (ex.: {@code "cinquenta centavos de real"}). */
    DE_UNIDADE_SINGULAR
}
