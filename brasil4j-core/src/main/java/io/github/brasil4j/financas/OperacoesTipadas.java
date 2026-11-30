package io.github.brasil4j.financas;

import java.math.BigDecimal;

/**
 * Aritmética tipada em {@code T extends Dinheiro} para os cronogramas (research D11): a moeda é validada primeiro, com
 * mensagem estática própria (a de {@code Dinheiro.exigirMesmaMoeda} é outra), e o resultado é recriado pelo
 * <b>receptor</b> ({@code criarMesmoSubtipo}), com a política dele. O cast {@code unchecked} fica isolado aqui.
 */
final class OperacoesTipadas {
    private OperacoesTipadas() {
    }

    static void exigirMesmaMoeda(Dinheiro a, Dinheiro b) {
        if (!ValidacaoMoeda.mesmaMoeda(a.moeda, b.moeda)) {
            throw new IllegalArgumentException("Os valores monetários devem ter a mesma moeda.");
        }
    }

    /** Soma de valores cuja moeda já foi validada por {@link #exigirMesmaMoeda}. */
    static <T extends Dinheiro> T somar(T receptor, Dinheiro outro) {
        return recriar(receptor, AritmeticaMonetaria.somarEscalado(
                receptor.valor, outro.valor, receptor.moeda.getCasasDecimais()));
    }

    /** Subtração de valores cuja moeda já foi validada por {@link #exigirMesmaMoeda}. */
    static <T extends Dinheiro> T subtrair(T receptor, Dinheiro outro) {
        return recriar(receptor, AritmeticaMonetaria.subtrairEscalado(
                receptor.valor, outro.valor, receptor.moeda.getCasasDecimais()));
    }

    /** Recria {@code valorEscalado} (já na escala da moeda) no subtipo e na política de {@code modelo}. */
    @SuppressWarnings("unchecked")
    static <T extends Dinheiro> T recriar(T modelo, BigDecimal valorEscalado) {
        return (T) modelo.criarMesmoSubtipo(valorEscalado, modelo.arredondamento);
    }
}
