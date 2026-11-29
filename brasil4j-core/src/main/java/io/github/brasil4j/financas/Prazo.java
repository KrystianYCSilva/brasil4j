package io.github.brasil4j.financas;

import java.util.Objects;

/**
 * Prazo imutável expresso em períodos da taxa, como fração {@code numerador/denominador} guardada na forma reduzida
 * pelo MDC ({@code 45/30} e {@code 3/2} são iguais).
 *
 * <p>O prazo é relativo à periodicidade da taxa: com taxa mensal, {@code Prazo.fracao(45, 30)} representa {@code 45}
 * dias na base de {@code 30} dias. A contagem de dias, o calendário e os ajustes de datas pertencem ao consumidor;
 * {@link ConvencaoDias} apenas traduz uma contagem já apurada.
 *
 * <p><b>Teto estrutural</b> (de representação, não substituível): os argumentos são validados antes da redução, com
 * numerador em {@code 0..1000000} e denominador em {@code 1..100000}. O limite de <i>cálculo</i> padrão, mais
 * estreito, pertence a {@link Juros#REGRA_PRAZO_PADRAO} e pode ser substituído por {@link Juros#comRegraPrazo}.
 */
public final class Prazo implements Comparable<Prazo> {
    static final long NUMERADOR_MAXIMO = 1_000_000L;
    static final long DENOMINADOR_MAXIMO = 100_000L;

    /** Prazo nulo ({@code 0}): fator {@code 1}, taxa e juros zero. */
    public static final Prazo ZERO = new Prazo(0L, 1L);

    /** Um período inteiro da taxa ({@code 1}). */
    public static final Prazo UM_PERIODO = new Prazo(1L, 1L);

    private final long numerador;
    private final long denominador;

    private Prazo(long numerador, long denominador) {
        this.numerador = numerador;
        this.denominador = denominador;
    }

    /**
     * Cria um prazo de {@code quantidade} períodos inteiros ({@code quantidade/1}).
     *
     * @param quantidade quantidade de períodos, em {@code 0..1000000}
     * @return prazo imutável
     * @throws IllegalArgumentException se {@code quantidade} estiver fora do teto estrutural
     */
    public static Prazo periodos(long quantidade) {
        return fracao(quantidade, 1L);
    }

    /**
     * Cria o prazo {@code numerador/denominador}, guardado na forma reduzida pelo MDC.
     *
     * @param numerador numerador, em {@code 0..1000000} (validado antes da redução)
     * @param denominador denominador, em {@code 1..100000} (validado antes da redução)
     * @return prazo imutável na forma reduzida ({@link #ZERO} quando o numerador é zero)
     * @throws IllegalArgumentException se algum argumento estiver fora do teto estrutural
     */
    public static Prazo fracao(long numerador, long denominador) {
        if (numerador < 0 || numerador > NUMERADOR_MAXIMO || denominador < 1 || denominador > DENOMINADOR_MAXIMO) {
            throw new IllegalArgumentException(
                    "O prazo deve ter numerador entre 0 e 1000000 e denominador entre 1 e 100000.");
        }
        if (numerador == 0) {
            return ZERO;
        }
        long mdc = mdc(numerador, denominador);
        return new Prazo(numerador / mdc, denominador / mdc);
    }

    private static long mdc(long a, long b) {
        long x = a;
        long y = b;
        while (y != 0) {
            long resto = x % y;
            x = y;
            y = resto;
        }
        return x;
    }

    /**
     * Retorna o numerador da forma reduzida.
     *
     * @return numerador ({@code 0..1000000})
     */
    public long getNumerador() {
        return numerador;
    }

    /**
     * Retorna o denominador da forma reduzida.
     *
     * @return denominador ({@code 1..100000})
     */
    public long getDenominador() {
        return denominador;
    }

    /**
     * Indica se o prazo é nulo.
     *
     * @return {@code true} quando o numerador é zero
     */
    public boolean isZero() {
        return numerador == 0;
    }

    /**
     * Indica se o prazo é um número inteiro de períodos.
     *
     * @return {@code true} quando o denominador reduzido é {@code 1}
     */
    public boolean isInteiro() {
        return denominador == 1;
    }

    /**
     * Compara as frações reduzidas pelo valor.
     *
     * @param outro prazo não nulo
     * @return inteiro negativo, zero ou positivo
     * @throws NullPointerException se {@code outro} for nulo
     */
    @Override
    public int compareTo(Prazo outro) {
        Objects.requireNonNull(outro, "O prazo a comparar não pode ser nulo.");
        return Long.compare(numerador * outro.denominador, outro.numerador * denominador);
    }

    /** Igualdade pela forma reduzida. */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Prazo)) {
            return false;
        }
        Prazo p = (Prazo) outro;
        return numerador == p.numerador && denominador == p.denominador;
    }

    /** {@inheritDoc} */
    @Override
    public int hashCode() {
        return 31 * Long.hashCode(numerador) + Long.hashCode(denominador);
    }

    /**
     * Retorna a forma reduzida: {@code "3/2"}, ou só o numerador quando inteiro ({@code "12"}).
     *
     * @return texto da fração reduzida
     */
    @Override
    public String toString() {
        return isInteiro() ? Long.toString(numerador) : numerador + "/" + denominador;
    }
}
