package io.github.brasil4j.financas;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Regra de domínio injetável sobre um valor do tipo {@code T}: devolve vazio quando o valor é aceito e a
 * mensagem de rejeição quando não é.
 *
 * <p>O contrato é o mesmo da Spec 013 e não depende de tipos de outros contextos: quem aplica a regra (o
 * núcleo de {@code financas}) lança {@link IllegalArgumentException} com a mensagem devolvida. A mensagem
 * deve ser estática e nunca conter o valor verificado (a biblioteca garante isso nas regras padrão de
 * {@link LimitesMonetarios}; a mensagem de uma regra do consumidor é usada como está). Implementações devem
 * ser determinísticas, sem efeitos colaterais e seguras para uso concorrente. Exceções lançadas pela regra
 * propagam sem alteração.
 *
 * <p>Exemplo de regra do consumidor para o símbolo de uma moeda:
 *
 * <pre>{@code
 * RegraDominio<String> somenteAscii =
 *         RegraDominio.de(s -> s.chars().allMatch(c -> c < 0x80), "O símbolo deve ser ASCII.");
 * Moeda moeda = Moeda.de("XCN", 2, "X$", somenteAscii);
 * }</pre>
 *
 * @param <T> tipo do valor verificado
 */
@FunctionalInterface
public interface RegraDominio<T> {

    /**
     * Verifica o valor.
     *
     * @param valor valor a verificar (nunca nulo quando invocada pelo núcleo)
     * @return {@link Optional#empty()} se o valor for aceito; a mensagem de rejeição, caso contrário (nunca
     *     {@code null})
     */
    Optional<String> verificar(T valor);

    /**
     * Cria uma regra a partir de uma condição: condição verdadeira aceita o valor.
     *
     * @param condicao condição de aceitação
     * @param mensagemRejeicao mensagem devolvida quando a condição for falsa
     * @param <T> tipo do valor verificado
     * @return regra imutável
     * @throws NullPointerException se {@code condicao} ou {@code mensagemRejeicao} for nulo
     */
    static <T> RegraDominio<T> de(Predicate<? super T> condicao, String mensagemRejeicao) {
        Objects.requireNonNull(condicao, "A condição da regra não pode ser nula.");
        Objects.requireNonNull(mensagemRejeicao, "A mensagem de rejeição não pode ser nula.");
        return valor -> condicao.test(valor) ? Optional.empty() : Optional.of(mensagemRejeicao);
    }

    /**
     * Devolve a regra que aceita qualquer valor (Null Object); é sempre a mesma instância.
     *
     * @param <T> tipo do valor verificado
     * @return regra que nunca rejeita
     */
    @SuppressWarnings("unchecked")
    static <T> RegraDominio<T> aceitarTudo() {
        return (RegraDominio<T>) RegrasAceitaTudo.INSTANCIA;
    }

    /**
     * Compõe esta regra com {@code proxima} em conjunção com curto-circuito: a primeira rejeição vence e a
     * regra seguinte não é consultada depois dela.
     *
     * <p>Um {@code Optional} {@code null} devolvido por qualquer operando é retorno inválido e falha com
     * {@link IllegalArgumentException} de mensagem estática.
     *
     * <p>Este método é {@code default} porque a conjunção é a composição canônica, sem estado, que todas as
     * implementações compartilham; uma implementação que a sobrescrever deve preservar a semântica.
     *
     * @param proxima regra aplicada se esta aceitar o valor
     * @return regra composta
     * @throws NullPointerException se {@code proxima} for nula
     */
    default RegraDominio<T> e(RegraDominio<? super T> proxima) {
        Objects.requireNonNull(proxima, "A regra seguinte não pode ser nula.");
        return valor -> {
            Optional<String> primeira = AplicacaoRegra.exigirResultado(verificar(valor));
            return primeira.isPresent() ? primeira : AplicacaoRegra.exigirResultado(proxima.verificar(valor));
        };
    }
}
