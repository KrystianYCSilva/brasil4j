package io.github.brasil4j.financas;

/**
 * Modo de exibição do identificador da moeda em {@link FormatadorMonetario}.
 */
public enum ExibicaoSimboloMonetario {
    /** Não exibe símbolo nem código ISO (ex.: {@code "1.234,56"}). */
    NENHUM,

    /** Exibe {@link Moeda#getSimbolo()} seguido de espaço ASCII {@code 0x20} (ex.: {@code "R$ 1.234,56"}). */
    SIMBOLO_COM_ESPACO,

    /** Exibe {@link Moeda#getCodigo()} seguido de espaço ASCII {@code 0x20} (ex.: {@code "BRL 1.234,56"}). */
    CODIGO_COM_ESPACO
}
