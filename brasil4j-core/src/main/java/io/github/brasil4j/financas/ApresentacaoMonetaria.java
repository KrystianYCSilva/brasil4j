package io.github.brasil4j.financas;

/**
 * Estratégia pública e imutável de formatação textual para valores de {@link Dinheiro}.
 *
 * <p>Implementações com domínio restrito (como campos posicionais sem sinal ou escrita por extenso
 * padrão que rejeita negativos) lançam {@link IllegalArgumentException} quando {@code valor} for
 * nulo ou estiver fora do domínio suportado, sem jamais ecoar entradas ou valores na mensagem.
 */
@FunctionalInterface
public interface ApresentacaoMonetaria {

    /**
     * Formata {@code valor} segundo as regras desta apresentação.
     *
     * @param valor montante monetário não nulo dentro do domínio desta apresentação
     * @return representação textual determinística
     * @throws NullPointerException se {@code valor} for nulo
     * @throws IllegalArgumentException se {@code valor} estiver fora do domínio suportado
     */
    String formatar(Dinheiro valor);
}
