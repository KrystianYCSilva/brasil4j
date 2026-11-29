package io.github.brasil4j.financas;

/**
 * Convenção de representação de valores estritamente negativos em {@link FormatadorMonetario}.
 */
public enum FormatoNegativoMonetario {
    /** Sinal {@code '-'} antes do símbolo ou número (ex.: {@code "-R$ 1.234,56"} ou {@code "-1.234,56"}). */
    SINAL_ANTES_DO_SIMBOLO,

    /** Sinal {@code '-'} após o símbolo e espaço (ex.: {@code "R$ -1.234,56"}; exige exibição de símbolo/código). */
    SINAL_APOS_O_SIMBOLO,

    /** Notação contábil entre parênteses (ex.: {@code "(R$ 1.234,56)"} ou {@code "(1.234,56)"}). */
    PARENTESES_CONTABIL,

    /**
     * Valores negativos são rejeitados: {@code formatar} lança {@link IllegalArgumentException} para negativo e
     * {@code lerMoeda} rejeita qualquer sinal ({@code '-'}, {@code '+'}) ou parênteses na parte numérica, com
     * mensagem estática (por exemplo, o perfil {@link FormatadorMonetario#SPED}). Um símbolo ou código da moeda
     * que contenha esses caracteres literalmente continua válido na moldura.
     */
    REJEITADO
}
