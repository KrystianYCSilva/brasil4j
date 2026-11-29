package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Arredondamento correto de {@code y^(a/b)} e de {@code y^(a/b) - 1}, com {@code y > 0} exato e {@code a/b} reduzido
 * (research D3). Sem {@code BigDecimal.sqrt} nem {@code BigDecimal.pow(int, MathContext)}: as potências usam
 * arredondamento dirigido explícito e {@code double} só aparece na semente de Newton e no pré-filtro de magnitude
 * ({@code strictfp}/{@link StrictMath}), nunca no resultado.
 */
final class PotenciaFracionaria {
    static final PotenciaFracionaria PADRAO = new PotenciaFracionaria(PotenciaFracionaria::sementeStrictMath);

    private static final String MENSAGEM_MAGNITUDE =
            "O fator resultante excede a ordem de grandeza suportada (10^-180 a 10^180).";
    private static final double EXPOENTE_REJEITADO = 181.0;
    private static final double EXPOENTE_SEGURO = 179.0;
    private static final BigDecimal LIMITE_SUPERIOR = new BigDecimal(BigInteger.ONE, -180);
    private static final BigDecimal LIMITE_INFERIOR = new BigDecimal(BigInteger.ONE, 180);
    private static final int DIGITOS_GUARDA = 20;
    private static final int DIGITOS_NEWTON_EXTRA = 5;
    private static final int MARGEM_ENVOLTORIA = 4;
    private static final int DIGITOS_COMPARACAO_INICIAL = 64;
    private static final int DIGITOS_COMPARACAO_MAXIMO = 1024;

    /** Estimativa inicial da raiz {@code base^(numerador/denominador)}; afeta só o custo, nunca o resultado. */
    @FunctionalInterface
    interface Semente {
        BigDecimal estimar(BigDecimal base, long numerador, long denominador);
    }

    private final Semente semente;

    PotenciaFracionaria(Semente semente) {
        this.semente = semente;
    }

    /**
     * Arredonda corretamente {@code base^(numerador/denominador) - deslocamento} na grade, depois da guarda de
     * magnitude.
     */
    BigDecimal arredondar(BigDecimal base, long numerador, long denominador, BigDecimal deslocamento,
            ArredondamentoCorreto.Grade grade) {
        if (numerador == 0 || base.compareTo(BigDecimal.ONE) == 0) {
            return grade.arredondar(BigDecimal.ONE.subtract(deslocamento));
        }
        exigirMagnitude(base, numerador, denominador);
        int extras = deslocamento.signum() == 0 ? 0 : digitosExtrasIncremento(base, numerador, denominador);
        ValorExato valor = new Potencia(base, numerador, denominador);
        return ArredondamentoCorreto.arredondar(
                valor, deslocamento, grade, grade.getPrecisao() + DIGITOS_GUARDA + extras);
    }

    /**
     * Envoltória rigorosa de {@code base^(numerador/denominador)} em {@code digitos} dígitos: potência dirigida e, para
     * {@code denominador > 1}, candidato de Newton com envoltória {@code x(1 ∓ 10^(4 - w))} verificada por potências
     * dirigidas. Vazia quando a verificação falha nessa precisão.
     */
    Optional<Intervalo> envoltoria(BigDecimal base, long numerador, long denominador, int digitos) {
        BigDecimal zInferior = potenciaDirigida(base, numerador, digitos, RoundingMode.FLOOR);
        BigDecimal zSuperior = potenciaDirigida(base, numerador, digitos, RoundingMode.CEILING);
        if (denominador == 1) {
            return Optional.of(new Intervalo(zInferior, zSuperior));
        }
        BigDecimal candidato = newton(zInferior, denominador, semente.estimar(base, numerador, denominador), digitos);
        BigDecimal margem = candidato.movePointLeft(digitos - MARGEM_ENVOLTORIA);
        BigDecimal inferior = candidato.subtract(margem);
        BigDecimal superior = candidato.add(margem);
        boolean verificada = potenciaDirigida(inferior, denominador, digitos, RoundingMode.CEILING).compareTo(zInferior) <= 0
                && potenciaDirigida(superior, denominador, digitos, RoundingMode.FLOOR).compareTo(zSuperior) >= 0;
        return verificada ? Optional.of(new Intervalo(inferior, superior)) : Optional.<Intervalo>empty();
    }

    private static BigDecimal newton(BigDecimal z, long denominador, BigDecimal inicial, int digitos) {
        MathContext contexto = new MathContext(digitos + DIGITOS_NEWTON_EXTRA, RoundingMode.HALF_EVEN);
        BigDecimal b = BigDecimal.valueOf(denominador);
        BigDecimal bMenosUm = BigDecimal.valueOf(denominador - 1);
        BigDecimal x = inicial;
        for (int k = iteracoesNewton(digitos); k > 0; k--) {
            BigDecimal potencia = potenciaDirigida(x, denominador - 1, contexto.getPrecision(), RoundingMode.HALF_EVEN);
            x = bMenosUm.multiply(x, contexto).add(z.divide(potencia, contexto), contexto).divide(b, contexto);
        }
        return x;
    }

    /** {@code ⌈log2(w/10)⌉ + 1} iterações de Newton para {@code w} dígitos (mínimo {@code 1}). */
    static int iteracoesNewton(int digitos) {
        int iteracoes = 1;
        for (long alcance = 10; alcance < digitos; alcance *= 2) {
            iteracoes++;
        }
        return iteracoes;
    }

    /** Potência inteira por exponenciação binária com todas as multiplicações em {@code MathContext(w, modo)}. */
    static BigDecimal potenciaDirigida(BigDecimal base, long expoente, int digitos, RoundingMode modo) {
        MathContext contexto = new MathContext(digitos, modo);
        BigDecimal resultado = BigDecimal.ONE;
        BigDecimal fator = base;
        for (long e = expoente; e > 0; e >>= 1) {
            if ((e & 1) == 1) {
                resultado = resultado.multiply(fator, contexto);
            }
            if (e > 1) {
                fator = fator.multiply(fator, contexto);
            }
        }
        return resultado;
    }

    /**
     * Sinal exato de {@code y^a - c^b} para {@code y, c > 0}: envoltórias dirigidas com precisão dobrando e, além do
     * limite dirigido, potências exatas.
     */
    static int compararPotencias(BigDecimal y, long a, BigDecimal c, long b) {
        for (int w = DIGITOS_COMPARACAO_INICIAL; w <= DIGITOS_COMPARACAO_MAXIMO; w *= 2) {
            BigDecimal yInferior = potenciaDirigida(y, a, w, RoundingMode.FLOOR);
            BigDecimal ySuperior = potenciaDirigida(y, a, w, RoundingMode.CEILING);
            BigDecimal cInferior = potenciaDirigida(c, b, w, RoundingMode.FLOOR);
            BigDecimal cSuperior = potenciaDirigida(c, b, w, RoundingMode.CEILING);
            if (yInferior.compareTo(cSuperior) > 0) {
                return 1;
            }
            if (ySuperior.compareTo(cInferior) < 0) {
                return -1;
            }
            if (yInferior.compareTo(ySuperior) == 0 && cInferior.compareTo(cSuperior) == 0) {
                return yInferior.compareTo(cInferior);
            }
        }
        return y.pow(Math.toIntExact(a)).compareTo(c.pow(Math.toIntExact(b)));
    }

    /**
     * Guarda inclusiva {@code 10^-180 <= y^(a/b) <= 10^180}: rejeita {@code |t| > 181} sem calcular, aceita
     * {@code |t| < 179} e decide a faixa intermediária em decimal, comparando {@code y^a} com {@code (10^±180)^b}.
     */
    static void exigirMagnitude(BigDecimal base, long numerador, long denominador) {
        double t = expoenteDecimal(base, numerador, denominador);
        if (Math.abs(t) > EXPOENTE_REJEITADO) {
            throw new IllegalArgumentException(MENSAGEM_MAGNITUDE);
        }
        if (Math.abs(t) < EXPOENTE_SEGURO) {
            return;
        }
        BigDecimal limite = t > 0 ? LIMITE_SUPERIOR : LIMITE_INFERIOR;
        int sinal = compararPotencias(base, numerador, limite, denominador);
        if (sinal != 0 && (sinal > 0) == (t > 0)) {
            throw new IllegalArgumentException(MENSAGEM_MAGNITUDE);
        }
    }

    /** Estimativa {@code (a/b)·log10(y)} com erro absoluto {@code < 10^-6} no teto estrutural de {@link Prazo}. */
    static strictfp double expoenteDecimal(BigDecimal base, long numerador, long denominador) {
        int expoente = base.precision() - base.scale() - 1;
        double mantissa = base.movePointLeft(expoente).doubleValue();
        return (expoente + StrictMath.log10(mantissa)) * numerador / denominador;
    }

    /** Semente {@code 10^frac(t)·10^⌊t⌋} em {@code strictfp}, idêntica em JDK 8 e 21. */
    static strictfp BigDecimal sementeStrictMath(BigDecimal base, long numerador, long denominador) {
        double t = expoenteDecimal(base, numerador, denominador);
        double inteiro = StrictMath.floor(t);
        double mantissa = StrictMath.pow(10.0, t - inteiro);
        return new BigDecimal(mantissa).round(MathContext.DECIMAL64).scaleByPowerOfTen((int) inteiro);
    }

    /** {@code E = max(0, -⌊log10|p·i|⌋)}: dígitos extras para que o incremento pequeno não suma (custo apenas). */
    private static strictfp int digitosExtrasIncremento(BigDecimal base, long numerador, long denominador) {
        BigDecimal incremento = base.subtract(BigDecimal.ONE);
        int expoente = incremento.precision() - incremento.scale() - 1;
        double ordem = expoente + StrictMath.log10((double) numerador / denominador);
        return Math.max(0, -(int) StrictMath.floor(ordem));
    }

    /** {@code y^(a/b)} como {@link ValorExato}. */
    private final class Potencia implements ValorExato {
        private final BigDecimal base;
        private final long numerador;
        private final long denominador;

        Potencia(BigDecimal base, long numerador, long denominador) {
            this.base = base;
            this.numerador = numerador;
            this.denominador = denominador;
        }

        @Override
        public Optional<Intervalo> envoltoria(int digitos) {
            return PotenciaFracionaria.this.envoltoria(base, numerador, denominador, digitos);
        }

        @Override
        public int compararCom(BigDecimal c) {
            return c.signum() <= 0 ? 1 : compararPotencias(base, numerador, c, denominador);
        }
    }
}
