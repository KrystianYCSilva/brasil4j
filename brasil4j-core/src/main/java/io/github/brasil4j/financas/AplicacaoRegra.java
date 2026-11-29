package io.github.brasil4j.financas;

import java.util.Objects;
import java.util.Optional;

/** Aplicação de uma {@link RegraDominio} pelo núcleo: rejeição vira {@link IllegalArgumentException}. */
final class AplicacaoRegra {
    private AplicacaoRegra() {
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
