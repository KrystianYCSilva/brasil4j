package io.github.brasil4j.financas;

import java.util.Optional;

/**
 * Repertório padrão e explícito de pontos de código aceitos no símbolo de uma {@link Moeda}.
 *
 * <p>A lista é fixa e independe de {@code Character.getType}, cujo resultado muda com a versão do Unicode do
 * JDK (JDK 8 e 21 divergem). Os pontos ainda não atribuídos dentro dos blocos aceitos são aceitos por
 * desenho: determinismo vale mais que curadoria; o consumidor que precisa de outra política injeta uma
 * {@link RegraDominio} em {@code Moeda.de}.
 */
final class RepertorioSimbolo {
    static final String MENSAGEM_FORA_DO_REPERTORIO =
            "O símbolo da moeda contém caractere fora do repertório permitido.";

    /** Pares inclusivos {@code {inicio, fim}} de pontos de código aceitos. */
    private static final int[][] FAIXAS = {
        {0x0020, 0x007E}, // ASCII imprimível, com espaço interno
        {0x00A1, 0x00AC}, // Latin-1 suplementar, antes do hífen condicional
        {0x00AE, 0x00FF}, // Latin-1 suplementar, depois do hífen condicional
        {0x0100, 0x024F}, // Latin estendido-A e B
        {0x0370, 0x03FF}, // grego
        {0x0400, 0x04FF}, // cirílico
        {0x058F, 0x058F}, // dram armênio
        {0x060B, 0x060B}, // afegane
        {0x09F2, 0x09F3}, // rúpia e taka bengali
        {0x0AF1, 0x0AF1}, // rúpia guzerate
        {0x0BF9, 0x0BF9}, // rúpia tâmil
        {0x0E3F, 0x0E3F}, // baht tailandês
        {0x17DB, 0x17DB}, // riel khmer
        {0x20A0, 0x20CF}, // bloco Símbolos de Moeda inteiro
        {0xFDFC, 0xFDFC}, // rial
        {0xFE69, 0xFE69}, // pequeno cifrão
        {0xFF04, 0xFF04}, // cifrão de largura plena
        {0xFFE0, 0xFFE1}, // centavo e libra de largura plena
        {0xFFE5, 0xFFE6}, // iene e won de largura plena
        {0x5143, 0x5143}, // 元
        {0x5186, 0x5186}, // 円
        {0x5706, 0x5706}, // 圆
        {0x5713, 0x5713}, // 圓
        {0xC6D0, 0xC6D0}, // 원
    };

    /** Regra padrão do símbolo: todo ponto de código deve estar no repertório. */
    static final RegraDominio<String> PADRAO = simbolo -> todosAceitos(simbolo)
            ? Optional.<String>empty()
            : Optional.of(MENSAGEM_FORA_DO_REPERTORIO);

    private RepertorioSimbolo() {
    }

    private static boolean todosAceitos(String simbolo) {
        for (int i = 0; i < simbolo.length(); ) {
            int pontoDeCodigo = simbolo.codePointAt(i);
            if (!aceita(pontoDeCodigo)) {
                return false;
            }
            i += Character.charCount(pontoDeCodigo);
        }
        return true;
    }

    static boolean aceita(int pontoDeCodigo) {
        for (int[] faixa : FAIXAS) {
            if (pontoDeCodigo >= faixa[0] && pontoDeCodigo <= faixa[1]) {
                return true;
            }
        }
        return false;
    }
}
