package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Arredondamento correto (único) de {@code T = v - s}, em que {@code v} é um {@link ValorExato} e {@code s} um
 * deslocamento exato ({@code 0} para fatores, {@code 1} para incrementos), em uma {@link Grade} monótona
 * (research D3, passos 4 a 6).
 *
 * <p>Correção: como todo arredondamento para a grade é monótono, {@code arred(L - s) == arred(U - s)} prova o
 * resultado. Caso contrário, quando os dois candidatos são vizinhos na grade, os únicos pontos em que o
 * arredondamento muda são os próprios vizinhos e o ponto médio, e o sinal de {@code T} em relação a cada um é
 * decidido exatamente por {@link ValorExato#compararCom(BigDecimal)}.
 */
final class ArredondamentoCorreto {
    /** Número de dobras da precisão antes de recorrer à comparação exata quando a envoltória ainda é larga. */
    private static final int FATOR_LIMITE_DOBRAS = 4;
    private static final BigDecimal DOIS = BigDecimal.valueOf(2);
    private static final BigDecimal QUATRO = BigDecimal.valueOf(4);
    private static final int SINAL_DESCONHECIDO = 2;

    private ArredondamentoCorreto() {
    }

    static BigDecimal arredondar(ValorExato valor, BigDecimal deslocamento, Grade grade, int precisaoInicial) {
        int digitos = precisaoInicial;
        int sinal = SINAL_DESCONHECIDO;
        while (true) {
            Optional<Intervalo> envoltoria = valor.envoltoria(digitos);
            if (envoltoria.isPresent()) {
                BigDecimal inferior = envoltoria.get().getInferior().subtract(deslocamento);
                BigDecimal superior = envoltoria.get().getSuperior().subtract(deslocamento);
                if (inferior.signum() < 0 && superior.signum() > 0) {
                    // Envoltória cruzando o zero: o zero é ponto crítico de todos os modos (UP e a grade de contexto
                    // não têm vizinhos em torno dele). O sinal de T é decidido uma vez, exatamente, e a envoltória é
                    // cortada no zero; T == 0 devolve o zero sem esperar o valor dirigido ficar exato.
                    if (sinal == SINAL_DESCONHECIDO) {
                        sinal = valor.compararCom(deslocamento);
                    }
                    if (sinal == 0) {
                        return grade.arredondar(BigDecimal.ZERO);
                    }
                    inferior = sinal > 0 ? BigDecimal.ZERO : inferior;
                    superior = sinal < 0 ? BigDecimal.ZERO : superior;
                }
                BigDecimal rInferior = grade.arredondar(inferior);
                BigDecimal rSuperior = grade.arredondar(superior);
                if (rInferior.compareTo(rSuperior) == 0) {
                    return rInferior;
                }
                boolean ampliar = digitos < FATOR_LIMITE_DOBRAS * precisaoInicial
                        && superior.subtract(inferior).multiply(QUATRO).compareTo(rSuperior.subtract(rInferior)) >= 0;
                if (grade.vizinhos(rInferior, rSuperior) && !ampliar) {
                    return decidir(valor, deslocamento, grade, rInferior, rSuperior);
                }
            }
            digitos *= 2;
        }
    }

    /** Decide entre dois vizinhos da grade pelos pontos críticos {@code r1}, ponto médio e {@code r2}. */
    private static BigDecimal decidir(
            ValorExato valor, BigDecimal deslocamento, Grade grade, BigDecimal r1, BigDecimal r2) {
        if (valor.compararCom(r1.add(deslocamento)) <= 0) {
            return r1;
        }
        if (valor.compararCom(r2.add(deslocamento)) >= 0) {
            return r2;
        }
        BigDecimal medio = r1.add(r2).divide(DOIS);
        int sinal = valor.compararCom(medio.add(deslocamento));
        if (sinal == 0) {
            return grade.arredondar(medio);
        }
        BigDecimal interior = sinal < 0 ? r1.add(medio).divide(DOIS) : medio.add(r2).divide(DOIS);
        return grade.arredondar(interior);
    }

    /** Grade de destino monótona: contexto ({@code P} dígitos) ou formato {@link Percentual}. */
    abstract static class Grade {
        private final int precisao;
        private final RoundingMode modo;

        private Grade(int precisao, RoundingMode modo) {
            this.precisao = precisao;
            this.modo = modo;
        }

        /** Arredonda a {@code P} dígitos significativos ({@code BigDecimal.round}). */
        static Grade contexto(MathContext contexto) {
            return new Contexto(contexto.getPrecision(), contexto.getRoundingMode());
        }

        /**
         * Formato {@link Percentual}: {@code min(P, 38)} dígitos significativos limitados à escala {@code 40}, em um
         * único arredondamento (research D4).
         */
        static Grade percentual(MathContext contexto) {
            return new FormatoPercentual(
                    Math.min(contexto.getPrecision(), LimitesMonetarios.PRECISAO_MAXIMA), contexto.getRoundingMode());
        }

        final int getPrecisao() {
            return precisao;
        }

        final BigDecimal arredondar(BigDecimal valor) {
            return arredondar(valor, modo);
        }

        abstract BigDecimal arredondar(BigDecimal valor, RoundingMode modoGrade);

        /** Indica se não há ponto da grade estritamente entre {@code a < b}, ambos pontos da grade. */
        final boolean vizinhos(BigDecimal a, BigDecimal b) {
            BigDecimal medio = a.add(b).divide(DOIS);
            return arredondar(medio, RoundingMode.FLOOR).compareTo(a) == 0
                    && arredondar(medio, RoundingMode.CEILING).compareTo(b) == 0;
        }

        private static final class Contexto extends Grade {
            Contexto(int precisao, RoundingMode modo) {
                super(precisao, modo);
            }

            @Override
            BigDecimal arredondar(BigDecimal valor, RoundingMode modoGrade) {
                return valor.round(new MathContext(getPrecisao(), modoGrade));
            }
        }

        private static final class FormatoPercentual extends Grade {
            FormatoPercentual(int precisao, RoundingMode modo) {
                super(precisao, modo);
            }

            @Override
            BigDecimal arredondar(BigDecimal valor, RoundingMode modoGrade) {
                if (valor.signum() == 0) {
                    return BigDecimal.ZERO;
                }
                int expoente = valor.precision() - valor.scale() - 1;
                int escala = Math.min(LimitesMonetarios.ESCALA_MAXIMA_PERCENTUAL, getPrecisao() - 1 - expoente);
                return valor.setScale(escala, modoGrade);
            }
        }
    }
}
