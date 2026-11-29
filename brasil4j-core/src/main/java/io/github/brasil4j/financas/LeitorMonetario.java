package io.github.brasil4j.financas;

/**
 * Estratégia pública para interpretação estrita de representações textuais monetárias.
 *
 * <p>Implementações validam a apresentação antes de normalizar e lançam
 * {@link IllegalArgumentException} para entradas nulas, vazias, malformadas ou fora de escala,
 * sem ecoar o texto de entrada na mensagem de diagnóstico.
 */
@FunctionalInterface
public interface LeitorMonetario {

    /**
     * Interpreta estritamente {@code texto} na {@code moeda} informada, retendo {@code arredondamento}
     * na instância resultante de {@link Dinheiro}.
     *
     * @param texto representação textual canônica esperada por este leitor
     * @param moeda moeda alvo não nula
     * @param arredondamento política de arredondamento a reter para cálculos futuros
     * @return instância canônica de {@link Dinheiro} ({@link Real}, {@link Dolar}, {@link Euro} ou {@link QuantiaMonetaria})
     * @throws NullPointerException se qualquer argumento for nulo
     * @throws IllegalArgumentException se {@code texto} violar a gramática estrita
     */
    Dinheiro lerMoeda(String texto, Moeda moeda, MetodoArredondamento arredondamento);

    /**
     * Interpreta estritamente {@code texto} na {@code moeda} informada retendo {@link MetodoArredondamento#ABNT_NBR_5891}.
     *
     * @param texto representação textual esperada
     * @param moeda moeda alvo não nula
     * @return instância canônica de {@link Dinheiro}
     * @throws NullPointerException se qualquer argumento for nulo
     * @throws IllegalArgumentException se algum argumento for inválido
     */
    default Dinheiro lerMoeda(String texto, Moeda moeda) {
        AritmeticaMonetaria.exigirTexto(texto);
        AritmeticaMonetaria.exigirMoeda(moeda);
        Dinheiro lido = lerMoeda(texto, moeda, MetodoArredondamento.ABNT_NBR_5891);
        if (lido == null) {
            throw new IllegalArgumentException("O leitor monetário devolveu um valor ausente.");
        }
        return lido;
    }

    /**
     * Interpreta estritamente {@code texto} em {@link Real} ({@code BRL}) retendo {@link MetodoArredondamento#ABNT_NBR_5891}.
     *
     * @param texto representação textual esperada para {@code BRL}
     * @return quantia em {@link Real}
     * @throws NullPointerException se {@code texto} for nulo
     * @throws IllegalArgumentException se {@code texto} for inválido
     */
    default Real lerReais(String texto) {
        return lerReais(texto, MetodoArredondamento.ABNT_NBR_5891);
    }

    /**
     * Interpreta estritamente {@code texto} em {@link Real} ({@code BRL}) retendo {@code arredondamento}.
     *
     * @param texto representação textual esperada para {@code BRL}
     * @param arredondamento política retida
     * @return quantia em {@link Real}
     * @throws NullPointerException se qualquer argumento for nulo
     * @throws IllegalArgumentException se algum argumento for inválido, ou se a implementação devolver um valor ausente ou que não seja {@link Real}
     */
    default Real lerReais(String texto, MetodoArredondamento arredondamento) {
        AritmeticaMonetaria.exigirTexto(texto);
        AritmeticaMonetaria.exigirArredondamento(arredondamento);
        return AritmeticaMonetaria.exigirResultadoDoLeitor(lerMoeda(texto, Moeda.BRL, arredondamento), Real.class);
    }

    /**
     * Interpreta estritamente {@code texto} em {@link Dolar} ({@code USD}) retendo {@link MetodoArredondamento#ABNT_NBR_5891}.
     *
     * @param texto representação textual esperada para {@code USD}
     * @return quantia em {@link Dolar}
     * @throws NullPointerException se {@code texto} for nulo
     * @throws IllegalArgumentException se {@code texto} for inválido
     */
    default Dolar lerDolares(String texto) {
        return lerDolares(texto, MetodoArredondamento.ABNT_NBR_5891);
    }

    /**
     * Interpreta estritamente {@code texto} em {@link Dolar} ({@code USD}) retendo {@code arredondamento}.
     *
     * @param texto representação textual esperada para {@code USD}
     * @param arredondamento política retida
     * @return quantia em {@link Dolar}
     * @throws NullPointerException se qualquer argumento for nulo
     * @throws IllegalArgumentException se algum argumento for inválido, ou se a implementação devolver um valor ausente ou que não seja {@link Dolar}
     */
    default Dolar lerDolares(String texto, MetodoArredondamento arredondamento) {
        AritmeticaMonetaria.exigirTexto(texto);
        AritmeticaMonetaria.exigirArredondamento(arredondamento);
        return AritmeticaMonetaria.exigirResultadoDoLeitor(lerMoeda(texto, Moeda.USD, arredondamento), Dolar.class);
    }

    /**
     * Interpreta estritamente {@code texto} em {@link Euro} ({@code EUR}) retendo {@link MetodoArredondamento#ABNT_NBR_5891}.
     *
     * @param texto representação textual esperada para {@code EUR}
     * @return quantia em {@link Euro}
     * @throws NullPointerException se {@code texto} for nulo
     * @throws IllegalArgumentException se {@code texto} for inválido
     */
    default Euro lerEuros(String texto) {
        return lerEuros(texto, MetodoArredondamento.ABNT_NBR_5891);
    }

    /**
     * Interpreta estritamente {@code texto} em {@link Euro} ({@code EUR}) retendo {@code arredondamento}.
     *
     * @param texto representação textual esperada para {@code EUR}
     * @param arredondamento política retida
     * @return quantia em {@link Euro}
     * @throws NullPointerException se qualquer argumento for nulo
     * @throws IllegalArgumentException se algum argumento for inválido, ou se a implementação devolver um valor ausente ou que não seja {@link Euro}
     */
    default Euro lerEuros(String texto, MetodoArredondamento arredondamento) {
        AritmeticaMonetaria.exigirTexto(texto);
        AritmeticaMonetaria.exigirArredondamento(arredondamento);
        return AritmeticaMonetaria.exigirResultadoDoLeitor(lerMoeda(texto, Moeda.EUR, arredondamento), Euro.class);
    }
}
