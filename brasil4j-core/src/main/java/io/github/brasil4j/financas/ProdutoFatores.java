package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Produto exato {@code ∏ y_k} de fatores positivos como {@link ValorExato} (research D6): envoltória por produtos
 * sequenciais {@code FLOOR}/{@code CEILING} (produto monótono de positivos) e, além do limite dirigido, produto exato
 * em árvore balanceada.
 */
final class ProdutoFatores implements ValorExato {
    private static final String MENSAGEM_MAGNITUDE =
            "O fator resultante excede a ordem de grandeza suportada (10^-180 a 10^180).";
    private static final double EXPOENTE_REJEITADO = 181.0;
    private static final double EXPOENTE_SEGURO = 179.0;
    private static final BigDecimal LIMITE_SUPERIOR = BigDecimal.ONE.scaleByPowerOfTen(180);
    private static final BigDecimal LIMITE_INFERIOR = BigDecimal.ONE.scaleByPowerOfTen(-180);
    private static final int DIGITOS_COMPARACAO_INICIAL = 64;
    private static final int DIGITOS_COMPARACAO_MAXIMO = 1024;

    private final BigDecimal[] fatores;

    ProdutoFatores(BigDecimal[] fatores) {
        this.fatores = fatores.clone();
    }

    @Override
    public Optional<Intervalo> envoltoria(int digitos) {
        return Optional.of(new Intervalo(
                produtoDirigido(digitos, RoundingMode.FLOOR), produtoDirigido(digitos, RoundingMode.CEILING)));
    }

    @Override
    public int compararCom(BigDecimal c) {
        if (c.signum() <= 0) {
            return 1;
        }
        for (int w = DIGITOS_COMPARACAO_INICIAL; w <= DIGITOS_COMPARACAO_MAXIMO; w *= 2) {
            BigDecimal inferior = produtoDirigido(w, RoundingMode.FLOOR);
            BigDecimal superior = produtoDirigido(w, RoundingMode.CEILING);
            if (inferior.compareTo(c) > 0) {
                return 1;
            }
            if (superior.compareTo(c) < 0) {
                return -1;
            }
            if (inferior.compareTo(superior) == 0) {
                return 0;
            }
        }
        return produtoExato(fatores).compareTo(c);
    }

    /** Guarda inclusiva {@code 10^-180 <= ∏ y_k <= 10^180}, com a faixa {@code 179 <= |t| <= 181} decidida em decimal. */
    void exigirMagnitude() {
        double t = 0;
        for (BigDecimal fator : fatores) {
            t += PotenciaFracionaria.expoenteDecimal(fator, 1, 1);
        }
        if (Math.abs(t) > EXPOENTE_REJEITADO) {
            throw new IllegalArgumentException(MENSAGEM_MAGNITUDE);
        }
        if (Math.abs(t) < EXPOENTE_SEGURO) {
            return;
        }
        int sinal = compararCom(t > 0 ? LIMITE_SUPERIOR : LIMITE_INFERIOR);
        if (sinal != 0 && (sinal > 0) == (t > 0)) {
            throw new IllegalArgumentException(MENSAGEM_MAGNITUDE);
        }
    }

    private BigDecimal produtoDirigido(int digitos, RoundingMode modo) {
        MathContext contexto = new MathContext(digitos, modo);
        BigDecimal produto = BigDecimal.ONE;
        for (BigDecimal fator : fatores) {
            produto = produto.multiply(fator, contexto);
        }
        return produto;
    }

    /** Produto exato em árvore balanceada (o produto sequencial de {@code 10000} fatores de {@code 41} dígitos é lento). */
    static BigDecimal produtoExato(BigDecimal[] fatores) {
        return produtoExato(fatores, 0, fatores.length);
    }

    private static BigDecimal produtoExato(BigDecimal[] fatores, int inicio, int fim) {
        if (fim - inicio == 1) {
            return fatores[inicio];
        }
        int meio = (inicio + fim) >>> 1;
        return produtoExato(fatores, inicio, meio).multiply(produtoExato(fatores, meio, fim));
    }
}
