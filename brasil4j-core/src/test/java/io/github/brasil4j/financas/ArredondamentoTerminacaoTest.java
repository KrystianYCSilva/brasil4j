package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

/**
 * Revisão numérica independente da Spec 013 (MUST FIX): quando o valor arredondado é exatamente {@code 0} e a
 * envoltória cruza o zero, {@code UP} arredonda os dois lados para longe de zero e os candidatos nunca ficam vizinhos;
 * o laço só terminava quando o produto dirigido ficava exato (k = 5000 pares: 487 s). O custo agora é limitado pela
 * comparação exata (produto em árvore).
 */
class ArredondamentoTerminacaoTest {
    /** {@code (1 + 4.55…) = 5^54·10^-37} e {@code (1 - 0.8198…) = 2^54·10^-17}: cada par multiplica {@code 1}. */
    private static final String CINCO_54 = "4.5511151231257827021181583404541015625";
    private static final String DOIS_54 = "-0.81985601490518016";

    private static List<Percentual> pares(String a, String b, int k) {
        List<Percentual> serie = new ArrayList<>(Collections.nCopies(k, Percentual.deFator(new BigDecimal(a))));
        serie.addAll(Collections.nCopies(k, Percentual.deFator(new BigDecimal(b))));
        return serie;
    }

    @ParameterizedTest(name = "taxa acumulada nula com {0}")
    @EnumSource(value = RoundingMode.class, names = "UNNECESSARY", mode = EnumSource.Mode.EXCLUDE)
    void serieMaximaComProdutoExatamenteUmTerminaRapidoEmTodosOsModos(RoundingMode modo) {
        List<Percentual> serie = pares(CINCO_54, DOIS_54, 5000);
        Juros juros = Juros.com(new MathContext(34, modo));
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            assertEquals(Percentual.ZERO, juros.taxaAcumulada(serie));
            assertEquals(BigDecimal.ONE, juros.fatorAcumulado(serie));
        });
    }

    @ParameterizedTest(name = "{0}×{2} e {1}×{2} com P = {3}")
    @CsvSource({"0.25, -0.2, 5000, 1", "0.25, -0.2, 5000, 34", "0.25, -0.2, 5000, 90", "1.5, -0.6, 4000, 34"})
    void seriesCurtasQueCancelamTerminamRapidoEmUp(String a, String b, int k, int precisao) {
        List<Percentual> serie = pares(a, b, k);
        Juros juros = Juros.com(new MathContext(precisao, RoundingMode.UP));
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            assertEquals(Percentual.ZERO, juros.taxaAcumulada(serie));
            assertEquals(BigDecimal.ONE, juros.fatorAcumulado(serie));
        });
    }

    @ParameterizedTest(name = "zero exato com envoltória que nunca fica exata, {0}")
    @EnumSource(value = RoundingMode.class, names = "UNNECESSARY", mode = EnumSource.Mode.EXCLUDE)
    void zeroExatoComEnvoltoriaInexataTerminaNasDuasGrades(RoundingMode modo) {
        ValorExato zero = new ValorExato() {
            @Override
            public Optional<Intervalo> envoltoria(int digitos) {
                BigDecimal meia = BigDecimal.ONE.movePointLeft(Math.min(digitos, 400));
                return Optional.of(new Intervalo(BigDecimal.ONE.subtract(meia), BigDecimal.ONE.add(meia)));
            }

            @Override
            public int compararCom(BigDecimal c) {
                return BigDecimal.ONE.compareTo(c);
            }
        };
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            for (ArredondamentoCorreto.Grade grade : new ArredondamentoCorreto.Grade[] {
                ArredondamentoCorreto.Grade.percentual(new MathContext(34, modo)),
                ArredondamentoCorreto.Grade.contexto(new MathContext(34, modo))}) {
                assertEquals(0, ArredondamentoCorreto.arredondar(zero, BigDecimal.ONE, grade, 54).signum());
            }
        });
    }

    @ParameterizedTest(name = "incremento minúsculo positivo e negativo perto de zero em {0}")
    @EnumSource(value = RoundingMode.class, names = "UNNECESSARY", mode = EnumSource.Mode.EXCLUDE)
    void incrementoMinusculoPertoDeZeroMantemOSinal(RoundingMode modo) {
        List<Percentual> positiva = pares(CINCO_54, DOIS_54, 1000);
        positiva.add(Percentual.deFator(new BigDecimal("1E-40")));
        List<Percentual> negativa = pares(CINCO_54, DOIS_54, 1000);
        negativa.add(Percentual.deFator(new BigDecimal("-1E-40")));
        Juros juros = Juros.com(new MathContext(34, modo));
        assertTimeoutPreemptively(Duration.ofSeconds(4), () -> {
            assertEquals(Percentual.deFator(new BigDecimal("1E-40")), juros.taxaAcumulada(positiva));
            assertEquals(Percentual.deFator(new BigDecimal("-1E-40")), juros.taxaAcumulada(negativa));
        });
    }
}
