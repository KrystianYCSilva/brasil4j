package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static io.github.brasil4j.financas.VetoresJuros.FATOR_12PCT_1_12;
import static io.github.brasil4j.financas.VetoresJuros.FATOR_1PCT_12;
import static io.github.brasil4j.financas.VetoresJuros.FATOR_1PCT_12_P24_CEILING;
import static io.github.brasil4j.financas.VetoresJuros.FATOR_1PCT_12_P24_FLOOR;
import static io.github.brasil4j.financas.VetoresJuros.FATOR_1PCT_3_2;
import static io.github.brasil4j.financas.VetoresJuros.FATOR_1PCT_3_2_CEILING;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_12PCT_1_12;
import static io.github.brasil4j.financas.VetoresJuros.TAXA_1E40_1_1000;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Spec 013, T014–T021: arredondamento correto de {@code y^(a/b)} e {@code y^(a/b) - 1} (research D3, F-25). */
class PotenciaFracionariaTest {
    private static final BigDecimal UM = BigDecimal.ONE;
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final String MAGNITUDE = "O fator resultante excede a ordem de grandeza suportada (10^-180 a 10^180).";

    private static BigDecimal d(String valor) {
        return new BigDecimal(valor);
    }

    private static BigDecimal fator(String y, long a, long b, int precisao, RoundingMode modo) {
        return PotenciaFracionaria.PADRAO.arredondar(d(y), a, b, ZERO,
                ArredondamentoCorreto.Grade.contexto(new MathContext(precisao, modo)));
    }

    private static BigDecimal taxa(String y, long a, long b, int precisao, RoundingMode modo) {
        return PotenciaFracionaria.PADRAO.arredondar(d(y), a, b, UM,
                ArredondamentoCorreto.Grade.percentual(new MathContext(precisao, modo)));
    }

    /** (a) T014: potência com arredondamento dirigido. */
    @Nested
    class PotenciaDirigida {

        @ParameterizedTest(name = "1.01^12 com w = {0}")
        @ValueSource(ints = {5, 10, 20, 24})
        void floorECeilingEnvolvemOValorExato(int w) {
            BigDecimal exato = d("1.01").pow(12);
            BigDecimal baixo = PotenciaFracionaria.potenciaDirigida(d("1.01"), 12, w, RoundingMode.FLOOR);
            BigDecimal alto = PotenciaFracionaria.potenciaDirigida(d("1.01"), 12, w, RoundingMode.CEILING);
            assertTrue(baixo.compareTo(exato) < 0, "FLOOR abaixo do exato");
            assertTrue(alto.compareTo(exato) > 0, "CEILING acima do exato");
            assertTrue(alto.subtract(baixo).compareTo(exato.movePointLeft(w - 3)) < 0, "largura limitada");
            assertTrue(baixo.precision() <= w && alto.precision() <= w);
        }

        @Test
        void precisaoQueCobreOValorExatoDevolveOExato() {
            assertEquals(d(FATOR_1PCT_12), PotenciaFracionaria.potenciaDirigida(d("1.01"), 12, 25, RoundingMode.FLOOR));
            assertEquals(d(FATOR_1PCT_12), PotenciaFracionaria.potenciaDirigida(d("1.01"), 12, 25, RoundingMode.CEILING));
        }

        @Test
        void expoentesZeroUmEGrande() {
            assertEquals(UM, PotenciaFracionaria.potenciaDirigida(d("1.23456"), 0, 3, RoundingMode.FLOOR));
            assertEquals(d("1.23"), PotenciaFracionaria.potenciaDirigida(d("1.23456"), 1, 3, RoundingMode.FLOOR));
            assertEquals(d("1.24"), PotenciaFracionaria.potenciaDirigida(d("1.23456"), 1, 3, RoundingMode.CEILING));
            BigDecimal exato = d("1.5").pow(36600);
            BigDecimal baixo = PotenciaFracionaria.potenciaDirigida(d("1.5"), 36600, 40, RoundingMode.FLOOR);
            BigDecimal alto = PotenciaFracionaria.potenciaDirigida(d("1.5"), 36600, 40, RoundingMode.CEILING);
            assertTrue(baixo.compareTo(exato) < 0 && alto.compareTo(exato) > 0);
            assertTrue(alto.subtract(baixo).compareTo(exato.movePointLeft(36)) < 0);
        }

        @Test
        void expoentesPareImparPercorremTodosOsBits() {
            assertEquals(d("1.5").pow(5), PotenciaFracionaria.potenciaDirigida(d("1.5"), 5, 30, RoundingMode.FLOOR));
            assertEquals(d("1.5").pow(6), PotenciaFracionaria.potenciaDirigida(d("1.5"), 6, 30, RoundingMode.CEILING));
            assertEquals(d("2").pow(10), PotenciaFracionaria.potenciaDirigida(d("2"), 10, 30, RoundingMode.FLOOR));
        }
    }

    /** (b) T016: candidato de Newton e envoltória verificada da raiz. */
    @Nested
    class RaizVerificada {

        @ParameterizedTest(name = "w = {0} -> {1} iterações")
        @CsvSource({"1, 1", "10, 1", "11, 2", "20, 2", "21, 3", "40, 3", "54, 4", "80, 4", "108, 5", "216, 6"})
        void iteracoesDeNewtonCrescemComLog2DaPrecisao(int w, int iteracoes) {
            assertEquals(iteracoes, PotenciaFracionaria.iteracoesNewton(w));
        }

        @ParameterizedTest(name = "{0}^(1/{1})")
        @CsvSource({
            "1.1365, 2", "1.1365, 12", "1.1365, 252", "1.1365, 365", "1.1365, 1000",
            "1E-40, 2", "1E-40, 12", "1E-40, 1000",
            "99999999999999999999999999999999999999, 2", "99999999999999999999999999999999999999, 252",
            "99999999999999999999999999999999999999, 1000",
        })
        void envoltoriaVerificadaContemARaizEEhEstreita(String base, long q) {
            int w = 54;
            Optional<Intervalo> envoltoria = PotenciaFracionaria.PADRAO.envoltoria(d(base), 1, q, w);
            assertTrue(envoltoria.isPresent());
            BigDecimal baixo = envoltoria.get().getInferior();
            BigDecimal alto = envoltoria.get().getSuperior();
            assertTrue(baixo.pow((int) q).compareTo(d(base)) <= 0, "inferior^q <= base");
            assertTrue(alto.pow((int) q).compareTo(d(base)) >= 0, "superior^q >= base");
            assertTrue(alto.subtract(baixo).compareTo(baixo.movePointLeft(w - 5)) < 0, "largura relativa < 10^(5-w)");
        }

        @Test
        void sementeStrictMathEhProximaDaRaiz() {
            BigDecimal semente = PotenciaFracionaria.sementeStrictMath(d("1.1365"), 1, 252);
            BigDecimal raiz = PotenciaFracionaria.PADRAO.envoltoria(d("1.1365"), 1, 252, 60).get().getInferior();
            assertTrue(semente.subtract(raiz).abs().compareTo(d("1E-12")) < 0);
            BigDecimal grande = PotenciaFracionaria.sementeStrictMath(d("1E+38"), 1, 2);
            assertTrue(grande.subtract(d("1E+19")).abs().compareTo(d("1E+7")) < 0);
            BigDecimal pequena = PotenciaFracionaria.sementeStrictMath(d("1E-40"), 3, 2);
            assertTrue(pequena.subtract(d("1E-60")).abs().compareTo(d("1E-72")) < 0);
        }

        @Test
        void sementeDegradadaFalhaNaVerificacaoEDobraAPrecisao() {
            PotenciaFracionaria.Semente ruim = (y, a, b) -> PotenciaFracionaria.sementeStrictMath(y, a, b).movePointRight(6);
            assertFalse(new PotenciaFracionaria(ruim).envoltoria(d("1.12"), 1, 12, 54).isPresent());

            AtomicInteger chamadas = new AtomicInteger();
            PotenciaFracionaria.Semente primeiraRuim = (y, a, b) -> chamadas.getAndIncrement() == 0
                    ? ruim.estimar(y, a, b)
                    : PotenciaFracionaria.sementeStrictMath(y, a, b);
            BigDecimal resultado = new PotenciaFracionaria(primeiraRuim).arredondar(d("1.12"), 1, 12, ZERO,
                    ArredondamentoCorreto.Grade.contexto(MathContext.DECIMAL128));
            assertEquals(d(FATOR_12PCT_1_12), resultado);
            assertEquals(2, chamadas.get());
        }

        @Test
        void potenciaInteiraNaoUsaRaiz() {
            PotenciaFracionaria.Semente proibida = (y, a, b) -> {
                throw new AssertionError("a potência inteira não estima raiz");
            };
            Intervalo intervalo = new PotenciaFracionaria(proibida).envoltoria(d("1.01"), 12, 1, 30).get();
            assertEquals(d(FATOR_1PCT_12), intervalo.getInferior());
            assertEquals(d(FATOR_1PCT_12), intervalo.getSuperior());
        }
    }

    /** (c) T018: decisão por monotonicidade e comparação exata (arredondamento correto em todos os modos). */
    @Nested
    class Decisao {

        @ParameterizedTest(name = "56.25% em 1/2, precisão 1, {0} -> {1}")
        @CsvSource({
            "HALF_EVEN, 0.2", "HALF_DOWN, 0.2", "FLOOR, 0.2", "DOWN, 0.2", "HALF_UP, 0.3", "CEILING, 0.3", "UP, 0.3",
        })
        void empateExatoNoIncrementoEhDecididoPeloModo(RoundingMode modo, String esperado) {
            assertEquals(0, d(esperado).compareTo(taxa("1.5625", 1, 2, 1, modo)));
        }

        @ParameterizedTest(name = "fator 125% em 1/2, precisão 1, {0} -> {1}")
        @CsvSource({"HALF_EVEN, 2", "HALF_UP, 2", "CEILING, 2", "UP, 2", "HALF_DOWN, 1", "FLOOR, 1", "DOWN, 1"})
        void empateExatoNoFatorEhDecididoPeloModo(RoundingMode modo, String esperado) {
            assertEquals(0, d(esperado).compareTo(fator("2.25", 1, 2, 1, modo)));
        }

        @ParameterizedTest(name = "21% e -19% em 1/2 exatos em {0}")
        @ValueSource(strings = {"HALF_EVEN", "HALF_UP", "HALF_DOWN", "FLOOR", "CEILING", "DOWN", "UP"})
        void valoresExatosSaoExatosEmTodosOsModos(RoundingMode modo) {
            assertEquals(0, d("0.1").compareTo(taxa("1.21", 1, 2, 34, modo)));
            assertEquals(0, d("-0.1").compareTo(taxa("0.81", 1, 2, 34, modo)));
            assertEquals(d(FATOR_1PCT_12), fator("1.01", 12, 1, 25, modo));
        }

        @ParameterizedTest(name = "1.01^12 com P = 24 em {0}")
        @CsvSource({
            "HALF_EVEN, " + FATOR_1PCT_12_P24_FLOOR, "HALF_UP, " + FATOR_1PCT_12_P24_FLOOR,
            "HALF_DOWN, " + FATOR_1PCT_12_P24_FLOOR, "FLOOR, " + FATOR_1PCT_12_P24_FLOOR,
            "DOWN, " + FATOR_1PCT_12_P24_FLOOR, "CEILING, " + FATOR_1PCT_12_P24_CEILING,
            "UP, " + FATOR_1PCT_12_P24_CEILING,
        })
        void potenciaInteiraArredondaUmaVez(RoundingMode modo, String esperado) {
            assertEquals(d(esperado), fator("1.01", 12, 1, 24, modo));
        }

        @Test
        void vetoresDecimal128() {
            assertEquals(d(FATOR_1PCT_3_2), fator("1.01", 3, 2, 34, RoundingMode.HALF_EVEN));
            assertEquals(d(FATOR_1PCT_3_2), fator("1.01", 3, 2, 34, RoundingMode.FLOOR));
            assertEquals(d(FATOR_1PCT_3_2_CEILING), fator("1.01", 3, 2, 34, RoundingMode.CEILING));
            assertEquals(d(FATOR_12PCT_1_12), fator("1.12", 1, 12, 34, RoundingMode.HALF_EVEN));
            assertEquals(d(TAXA_12PCT_1_12), taxa("1.12", 1, 12, 34, RoundingMode.HALF_EVEN));
        }

        @Test
        void incrementoMinusculoNaoSomeNoContextoEArredondaNoFormatoPercentual() {
            BigDecimal y = d("1.0000000000000000000000000000000000000001");
            ArredondamentoCorreto.Grade ctx = ArredondamentoCorreto.Grade.contexto(MathContext.DECIMAL128);
            assertEquals(d(TAXA_1E40_1_1000), PotenciaFracionaria.PADRAO.arredondar(y, 1, 1000, UM, ctx));
            assertEquals(0, ZERO.compareTo(taxa(y.toPlainString(), 1, 1000, 34, RoundingMode.HALF_EVEN)));
            assertEquals(d("1E-40"), taxa(y.toPlainString(), 1, 1000, 34, RoundingMode.CEILING));
            assertEquals(0, UM.compareTo(fator(y.toPlainString(), 1, 1000, 34, RoundingMode.HALF_EVEN)));
            assertEquals(d("1.000000000000000000000000000000001"),
                    fator(y.toPlainString(), 1, 1000, 34, RoundingMode.CEILING));
            assertEquals(d("0.9999999999999999999999999999999999"),
                    fator("0.9999999999999999999999999999999999999999", 1, 1000, 34, RoundingMode.FLOOR));
        }

        @ParameterizedTest(name = "-99.75% em 1/2, precisão 1, {0} -> {1}")
        @CsvSource({"HALF_EVEN, -1", "HALF_UP, -1", "FLOOR, -1", "UP, -1", "HALF_DOWN, -0.9", "CEILING, -0.9",
            "DOWN, -0.9"})
        void pontoCriticoEmMenosCemPorCentoUsaOSinalConhecido(RoundingMode modo, String esperado) {
            assertEquals(0, d(esperado).compareTo(taxa("0.0025", 1, 2, 1, modo)));
        }

        @Test
        void comparacaoExataAlcancaAIgualdade() {
            assertEquals(0, PotenciaFracionaria.compararPotencias(d("1.5625"), 1, d("1.25"), 2));
            assertEquals(0, PotenciaFracionaria.compararPotencias(d("2.25"), 1, d("1.5"), 2));
            assertEquals(1, PotenciaFracionaria.compararPotencias(d("1.5625"), 1, d("1.2499999999"), 2));
            assertEquals(-1, PotenciaFracionaria.compararPotencias(d("1.5625"), 1, d("1.2500000001"), 2));
            assertEquals(0, PotenciaFracionaria.compararPotencias(d("1.01"), 24, d("1.0201"), 12));
            BigDecimal vizinho = d("1.01").pow(24).add(d("1E-60"));
            assertEquals(-1, PotenciaFracionaria.compararPotencias(d("1.01"), 24, vizinho, 1));
            assertEquals(1, PotenciaFracionaria.compararPotencias(d("1.01"), 24, d("1.01").pow(24).subtract(d("1E-60")), 1));
        }

        @Test
        void comparacaoExataAlemDoLimiteDirigido() {
            BigDecimal quase = d("1.01").pow(300).subtract(d("1E-3000"));
            assertEquals(1, PotenciaFracionaria.compararPotencias(d("1.01"), 300, quase, 1));
            assertEquals(-1, PotenciaFracionaria.compararPotencias(quase, 1, d("1.01"), 300));
            assertEquals(0, PotenciaFracionaria.compararPotencias(d("1.01"), 300, d("1.01").pow(300), 1));
        }

        @Test
        void prazoZeroETaxaZeroSaoExatos() {
            assertEquals(0, UM.compareTo(fator("1.37", 0, 1, 34, RoundingMode.HALF_EVEN)));
            assertEquals(0, ZERO.compareTo(taxa("1.37", 0, 1, 34, RoundingMode.CEILING)));
            assertEquals(0, UM.compareTo(fator("1", 7, 3, 34, RoundingMode.FLOOR)));
            assertEquals(0, ZERO.compareTo(taxa("1", 7, 3, 34, RoundingMode.UP)));
        }
    }

    /** (d) T020: guarda de magnitude {@code 10^-180..10^180}, inclusiva e decidida em decimal. */
    @Nested
    class GuardaMagnitude {

        @Test
        void limitesInclusivosSaoAceitos() {
            assertEquals(0, d("1E+180").compareTo(fator("10", 180, 1, 34, RoundingMode.HALF_EVEN)));
            assertEquals(0, d("1E-180").compareTo(fator("0.1", 180, 1, 34, RoundingMode.HALF_EVEN)));
            assertEquals(0, d("1E+179").compareTo(fator("10", 179, 1, 34, RoundingMode.HALF_EVEN)));
            assertEquals(0, d("1E-179").compareTo(fator("0.1", 179, 1, 34, RoundingMode.HALF_EVEN)));
        }

        @ParameterizedTest(name = "{0}^({1}/{2}) rejeitado")
        @CsvSource({
            "100, 181, 2", "10, 181, 1", "0.1, 181, 1", "10.000000001, 180, 1", "0.099999999, 180, 1",
            "100, 200, 1", "0.0000000000000000000000000000000000000001, 5, 1",
        })
        void foraDaFaixaEhRejeitado(String base, long a, long b) {
            IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class,
                    () -> PotenciaFracionaria.exigirMagnitude(d(base), a, b));
            assertEquals(MAGNITUDE, erro.getMessage());
        }

        @ParameterizedTest(name = "{0}^({1}/{2}) aceito na faixa de decisão decimal")
        @CsvSource({"9.999999999, 180, 1", "0.100000001, 180, 1", "10, 359, 2", "10, 3599, 20"})
        void faixaDeDecisaoDecimalAceitaOQueCabe(String base, long a, long b) {
            PotenciaFracionaria.exigirMagnitude(d(base), a, b);
            assertTrue(Math.abs(PotenciaFracionaria.expoenteDecimal(d(base), a, b)) >= 179);
        }

        @Test
        void foraDaFaixaLargaRejeitaSemCalcular() {
            assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
                assertThrowsExactly(IllegalArgumentException.class, () -> PotenciaFracionaria.exigirMagnitude(
                        d("99999999999999999999999999999999999999"), 1_000_000, 1));
                assertThrowsExactly(IllegalArgumentException.class, () -> PotenciaFracionaria.PADRAO.arredondar(
                        d("99999999999999999999999999999999999999"), 1_000_000, 7, UM,
                        ArredondamentoCorreto.Grade.percentual(MathContext.DECIMAL128)));
            });
        }

        @Test
        void digitosExtrasDoIncrementoPequeno() {
            assertEquals(43, PotenciaFracionaria.digitosExtrasIncremento(
                    d("1.0000000000000000000000000000000000000001"), 1, 1000));
            assertEquals(3, PotenciaFracionaria.digitosExtrasIncremento(d("1.12"), 1, 12));
            assertEquals(3, PotenciaFracionaria.digitosExtrasIncremento(d("0.99"), 1, 2));
            assertEquals(0, PotenciaFracionaria.digitosExtrasIncremento(d("2"), 5, 1));
            assertEquals(2, PotenciaFracionaria.digitosExtrasIncremento(d("1.5"), 1, 10));
        }

        @Test
        void expoenteDecimalDeBaseMinusculaNaoSubtransborda() {
            assertEquals(-200.0, PotenciaFracionaria.expoenteDecimal(d("1E-200"), 1, 1), 1e-9);
            assertEquals(300.0, PotenciaFracionaria.expoenteDecimal(d("1E+300"), 1, 1), 1e-9);
        }

        @Test
        void expoenteDecimalEstimaALogaritmo() {
            assertEquals(180.0, PotenciaFracionaria.expoenteDecimal(d("10"), 180, 1), 1e-9);
            assertEquals(-90.0, PotenciaFracionaria.expoenteDecimal(d("0.01"), 45, 1), 1e-9);
            assertEquals(0.0, PotenciaFracionaria.expoenteDecimal(d("1.5"), 0, 1), 0.0);
            assertEquals(StrictMath.log10(1.21) / 2, PotenciaFracionaria.expoenteDecimal(d("1.21"), 1, 2), 1e-15);
        }
    }
}
