package io.github.brasil4j.financas;

/**
 * Política de tratamento para montantes negativos em {@link ExtensoMonetario}.
 */
public enum ModoNegativoExtenso {
    /** Rejeita valores negativos com {@link IllegalArgumentException} (padrão seguro para recibos, cheques e contratos). */
    REJEITAR,

    /** Antecede o valor por extenso com {@code "menos "} (ex.: {@code "menos quinze reais"}). */
    PREFIXO_MENOS
}
