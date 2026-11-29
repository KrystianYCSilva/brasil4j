package io.github.brasil4j.financas;

/**
 * Estratégia de conversão entre moedas (Strategy): câmbio com <i>spread</i>, cotação por data, triangulação ou
 * tabela do consumidor. {@link TaxaCambio} é a implementação da biblioteca.
 *
 * <p>Quem chama {@link Dinheiro#converter(ConversaoMonetaria, Moeda, MetodoArredondamento)} tem o contrato
 * validado pelo núcleo: argumentos não nulos ({@link NullPointerException}), resultado não nulo e da moeda
 * {@code destino} por {@code (código, casas)} ({@link IllegalArgumentException} de mensagem estática) e a
 * política solicitada reaplicada ao resultado. A estratégia é dona do par: deve rejeitar com
 * {@link IllegalArgumentException} estática uma origem ou um destino que não suporta. Implementações devem ser
 * determinísticas, sem efeitos colaterais, e devolver no máximo {@code 38} dígitos.
 *
 * <p><b>Sobrecargas e {@code null}:</b> {@code Dinheiro.converter(taxa, null)} é ambíguo para o compilador
 * quando o segundo argumento é o literal {@code null} (há {@code converter(TaxaCambio, MetodoArredondamento)} e
 * {@code converter(ConversaoMonetaria, Moeda)}); passe sempre uma referência tipada.
 */
@FunctionalInterface
public interface ConversaoMonetaria {

    /**
     * Converte {@code valor} para a moeda {@code destino}.
     *
     * @param valor valor a converter (nunca nulo quando invocada pelo núcleo)
     * @param destino moeda de destino solicitada (nunca nula quando invocada pelo núcleo)
     * @param arredondamento política solicitada (nunca nula quando invocada pelo núcleo)
     * @return valor convertido, na moeda {@code destino}
     * @throws IllegalArgumentException se a origem de {@code valor} ou o {@code destino} não forem suportados
     */
    Dinheiro converter(Dinheiro valor, Moeda destino, MetodoArredondamento arredondamento);
}
