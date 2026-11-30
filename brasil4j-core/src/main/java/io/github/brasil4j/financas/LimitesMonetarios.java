package io.github.brasil4j.financas;

import java.util.Optional;

/**
 * Limites do módulo monetário: invariantes de representação (constantes fixas), o teto absoluto de itens e as
 * regras padrão das políticas substituíveis pelo consumidor.
 *
 * <p>Os limites derivados (texto decimal de {@code 64} caracteres, escalas intermediárias, {@code MathContext}
 * de {@code 90} dígitos, leitura de {@code 128} caracteres e largura posicional máxima de {@code 64}) decorrem
 * dos invariantes abaixo, permanecem internos e não são contrato. O alcance do extenso ({@code 10^18}
 * exclusivo) é invariante gramatical documentada em {@link ExtensoMonetario}.
 *
 * <p>As constantes numéricas são inlined pelo compilador; as invariantes não mudam e o teto absoluto só muda
 * em versão MAJOR.
 */
public final class LimitesMonetarios {
    /*
     * Limites derivados (DER) e sua derivação, mantidos privados: texto decimal de 64 caracteres (38 dígitos +
     * sinal + ponto = 40 <= 64); intermediários de arredondamento (precisão 180, escala -60..180: produto de dois
     * operandos de 38 dígitos + 34 casas extras + margem); MathContext de 90 dígitos (>= 2 x 38 + 14); leitura de
     * 128 caracteres (moldura 2 x 16 + 3 + 38 dígitos + 12 milhares + 1 decimal ~ 86); largura posicional 1..64.
     */

    /** Precisão máxima, em dígitos, de um valor monetário ({@code 38}). */
    public static final int PRECISAO_MAXIMA = 38;

    /** Quantidade máxima de casas decimais de uma {@link Moeda} ({@code 18}). */
    public static final int CASAS_DECIMAIS_MAXIMAS = 18;

    /** Tamanho máximo, em caracteres ASCII visíveis, do código de uma {@link Moeda} ({@code 16}). */
    public static final int TAMANHO_MAXIMO_CODIGO = 16;

    /** Tamanho máximo, em unidades UTF-16, do símbolo de uma {@link Moeda} ({@code 16}). */
    public static final int TAMANHO_MAXIMO_SIMBOLO = 16;

    /** Tamanho máximo, em caracteres, de cada nome de um {@link VocabularioMoedaExtenso} ({@code 48}). */
    public static final int TAMANHO_MAXIMO_NOME_EXTENSO = 48;

    /** Escala máxima do fator de um {@link Percentual} ({@code 40}). */
    public static final int ESCALA_MAXIMA_PERCENTUAL = 40;

    /**
     * Teto absoluto de itens de uma distribuição ou de faixas de uma tabela ({@code 1.000.000}), imposto depois
     * de qualquer {@link RegraDominio} de itens ou de faixas, mesmo permissiva (proteção de memória).
     */
    public static final int TETO_ABSOLUTO_ITENS = 1_000_000;

    /**
     * Regra padrão do símbolo de uma {@link Moeda}: repertório explícito de pontos de código (ASCII
     * imprimível, Latin-1 e Latin estendido, grego, cirílico, sinais de moeda isolados, o bloco inteiro
     * {@code U+20A0..U+20CF} e ideogramas de moeda), igual em JDK 8 e 21. Componível por
     * {@link RegraDominio#e(RegraDominio)}; ao rejeitar, devolve uma mensagem estática.
     */
    public static final RegraDominio<String> REGRA_SIMBOLO_PADRAO = RepertorioSimbolo.PADRAO;

    /**
     * Regra padrão da quantidade de itens de uma distribuição ({@code ratear} e {@code alocar}): de
     * {@code 1} a {@code 10.000}. Ao rejeitar, devolve uma mensagem estática.
     */
    public static final RegraDominio<Integer> REGRA_ITENS_DISTRIBUICAO_PADRAO = quantidade -> {
        boolean aceita = quantidade >= 1 && quantidade <= 10_000;
        return aceita
                ? Optional.<String>empty()
                : Optional.of("A quantidade de itens da distribuição está fora do limite permitido.");
    };

    /**
     * Regra padrão da quantidade de faixas limitadas de uma tabela progressiva: de {@code 1} a {@code 999}
     * (a faixa aberta não conta). Ao rejeitar, devolve uma mensagem estática.
     */
    public static final RegraDominio<Integer> REGRA_FAIXAS_PADRAO = quantidade -> {
        boolean aceita = quantidade >= 1 && quantidade <= 999;
        return aceita
                ? Optional.<String>empty()
                : Optional.of("A quantidade de faixas da tabela progressiva está fora do limite permitido.");
    };

    private LimitesMonetarios() {
    }
}
