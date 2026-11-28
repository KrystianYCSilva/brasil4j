package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;

/**
 * Formatador e leitor posicional inteiro sem sinal para valores monetários em unidades mínimas
 * implícitas ({@code moeda.getCasasDecimais()}, padrão FEBRABAN CNAB 240/400 {@code 9(n)V9(casas)}).
 *
 * <p>Opera integralmente sobre {@link BigInteger}, suportando larguras de {@code 1} a {@code 64}
 * posições e até {@code 38} dígitos significativos sem truncamento em {@code long}.
 *
 * <p><b>Largura e escala são responsabilidade do chamador.</b> Este formatador guarda apenas a
 * largura; a escala vem de {@link Moeda#getCasasDecimais()} da quantia formatada ou da moeda passada
 * à leitura. O campo não carrega ponto decimal: uma quantia com 3 casas cabe na mesma largura que uma
 * com 2 casas e seria lida 10 vezes maior se a moeda de leitura tiver 2 casas. Confira largura e
 * escala contra o leiaute do campo (por exemplo, o campo 20.3A do CNAB 240 da FEBRABAN: 15 posições e
 * 2 casas decimais, ver {@code F-22} em {@code docs/fontes.md}) antes de formatar ou ler.
 */
public final class FormatadorPosicionalMonetario implements ApresentacaoMonetaria, LeitorMonetario {
    private static final int LARGURA_MINIMA = 1;
    private static final int LARGURA_MAXIMA = 64;

    private final int largura;

    private FormatadorPosicionalMonetario(int largura) {
        this.largura = largura;
    }

    /**
     * Cria um formatador/leitor posicional para a quantidade exata de posições informada.
     *
     * @param largura quantidade de dígitos ASCII ({@code 1..64})
     * @return instância imutável de {@link FormatadorPosicionalMonetario}
     * @throws IllegalArgumentException se {@code largura} estiver fora de {@code 1..64}
     */
    public static FormatadorPosicionalMonetario deLargura(int largura) {
        if (largura < LARGURA_MINIMA || largura > LARGURA_MAXIMA) {
            throw new IllegalArgumentException("A largura do campo posicional deve estar entre 1 e 64.");
        }
        return new FormatadorPosicionalMonetario(largura);
    }

    /**
     * Retorna a largura fixa em caracteres configurada neste formatador.
     *
     * @return largura ({@code 1..64})
     */
    public int getLargura() {
        return largura;
    }

    @Override
    public String formatar(Dinheiro valor) {
        if (valor == null) {
            throw new IllegalArgumentException("O valor monetário não pode ser nulo.");
        }
        if (valor.isNegativo()) {
            throw new IllegalArgumentException(
                    "Campos posicionais sem sinal não suportam valores monetários negativos.");
        }
        String digitos = valor.getValor().unscaledValue().toString();
        if (digitos.length() > largura) {
            throw new IllegalArgumentException(
                    "A quantidade de unidades mínimas excede a largura configurada do campo posicional.");
        }
        if (digitos.length() == largura) {
            return digitos;
        }
        StringBuilder sb = new StringBuilder(largura);
        for (int i = digitos.length(); i < largura; i++) {
            sb.append('0');
        }
        sb.append(digitos);
        return sb.toString();
    }

    @Override
    public Dinheiro lerMoeda(String campo, Moeda moeda, MetodoArredondamento arredondamento) {
        if (campo == null || campo.length() != largura) {
            throw new IllegalArgumentException(
                    "O campo posicional deve ser não nulo e possuir exatamente a largura configurada.");
        }
        MoedaPadrao m = ValidacaoMoeda.normalizarMoedaCanonica(moeda);
        AritmeticaMonetaria.exigirArredondamento(arredondamento);

        int primeiroNaoZero = -1;
        for (int i = 0; i < largura; i++) {
            char c = campo.charAt(i);
            if (!FormatadorMonetario.ehDigitoAscii(c)) {
                throw new IllegalArgumentException("O campo posicional deve conter apenas dígitos ASCII (0..9).");
            }
            if (primeiroNaoZero < 0 && c != '0') {
                primeiroNaoZero = i;
            }
        }

        if (primeiroNaoZero < 0) {
            return Dinheiro.exato(BigDecimal.ZERO.setScale(m.getCasasDecimais()), m, arredondamento);
        }

        int significativos = largura - primeiroNaoZero;
        if (significativos > AritmeticaMonetaria.PRECISAO_MAXIMA) {
            throw new IllegalArgumentException(
                    "O campo posicional excede a precisão máxima suportada (38 dígitos significativos).");
        }

        BigInteger unscaled = new BigInteger(campo.substring(primeiroNaoZero));
        return Dinheiro.exato(new BigDecimal(unscaled, m.getCasasDecimais()), m, arredondamento);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FormatadorPosicionalMonetario)) {
            return false;
        }
        return largura == ((FormatadorPosicionalMonetario) obj).largura;
    }

    @Override
    public int hashCode() {
        return Objects.hash(largura);
    }

    @Override
    public String toString() {
        return "FormatadorPosicionalMonetario[largura=" + largura + "]";
    }
}
