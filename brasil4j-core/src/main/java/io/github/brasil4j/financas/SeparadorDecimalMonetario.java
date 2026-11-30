package io.github.brasil4j.financas;

/**
 * Caractere separador entre a parte inteira e a parte fracionária em {@link FormatadorMonetario}.
 */
public enum SeparadorDecimalMonetario {
    /** Vírgula decimal {@code ','} (padrão brasileiro e SPED). */
    VIRGULA(','),

    /** Ponto decimal {@code '.'} (padrão técnico internacional / XML). */
    PONTO('.');

    private final char caractere;

    SeparadorDecimalMonetario(char caractere) {
        this.caractere = caractere;
    }

    char caractere() {
        return caractere;
    }
}
