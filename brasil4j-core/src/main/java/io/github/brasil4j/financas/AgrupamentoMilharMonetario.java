package io.github.brasil4j.financas;

/**
 * Estratégia de agrupamento de milhares na parte inteira em {@link FormatadorMonetario}.
 */
public enum AgrupamentoMilharMonetario {
    /** Sem separador de milhar (ex.: {@code "1234,56"} no padrão SPED). */
    NENHUM('\0'),

    /** Separador de milhar com ponto {@code '.'} (ex.: {@code "1.234,56"}). */
    PONTO('.'),

    /** Separador de milhar com vírgula {@code ','} (ex.: {@code "1,234.56"}). */
    VIRGULA(',');

    private final char caractere;

    AgrupamentoMilharMonetario(char caractere) {
        this.caractere = caractere;
    }

    char caractere() {
        return caractere;
    }
}
