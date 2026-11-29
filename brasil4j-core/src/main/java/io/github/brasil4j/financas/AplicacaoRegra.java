package io.github.brasil4j.financas;

import java.util.Objects;
import java.util.Optional;

/** Aplicação de uma {@link RegraDominio} pelo núcleo: rejeição vira {@link IllegalArgumentException}. */
final class AplicacaoRegra {
    private AplicacaoRegra() {
    }

    /** Valida o retorno de uma regra: {@code null} é retorno inválido de callback e vira IAE estática. */
    static Optional<String> exigirResultado(Optional<String> resultado) {
        if (resultado == null) {
            throw new IllegalArgumentException("A regra de domínio devolveu um resultado nulo.");
        }
        return resultado;
    }

    /**
     * Aplica {@code regra} a {@code valor}.
     *
     * @param mensagemSeNula mensagem estática de {@link IllegalArgumentException} quando a regra devolve {@code null}
     *     (retorno inválido de callback, D-17)
     * @throws NullPointerException se {@code regra} for nula
     * @throws IllegalArgumentException com a mensagem da regra, usada como está, quando ela rejeita o valor
     */
    static <T> void exigir(RegraDominio<? super T> regra, T valor, String mensagemSeNula) {
        Objects.requireNonNull(regra, "A regra não pode ser nula.");
        Optional<String> rejeicao = regra.verificar(valor);
        if (rejeicao == null) {
            throw new IllegalArgumentException(mensagemSeNula);
        }
        if (rejeicao.isPresent()) {
            throw new IllegalArgumentException(rejeicao.get());
        }
    }
}
