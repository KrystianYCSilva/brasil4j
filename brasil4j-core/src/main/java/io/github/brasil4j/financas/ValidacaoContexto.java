package io.github.brasil4j.financas;

import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Validação compartilhada do {@link MathContext} intermediário de {@link CalculadoraFinanceira} e {@link Juros}:
 * precisão em {@code 1..90} e modo diferente de {@link RoundingMode#UNNECESSARY}, com as mensagens publicadas pela
 * Spec 011 (forma pós-Spec 015: nulo lança {@link NullPointerException}).
 */
final class ValidacaoContexto {
    static final int PRECISAO_MAXIMA = 90;

    private ValidacaoContexto() {
    }

    static MathContext exigirValido(MathContext contexto) {
        Objects.requireNonNull(contexto, "O MathContext intermediário não pode ser nulo.");
        int precisao = contexto.getPrecision();
        if (precisao < 1 || precisao > PRECISAO_MAXIMA) {
            throw new IllegalArgumentException(
                    "A precisão do MathContext intermediário deve estar entre 1 e 90 dígitos.");
        }
        if (contexto.getRoundingMode() == RoundingMode.UNNECESSARY) {
            throw new IllegalArgumentException(
                    "RoundingMode.UNNECESSARY não é permitido no MathContext intermediário.");
        }
        return contexto;
    }
}
