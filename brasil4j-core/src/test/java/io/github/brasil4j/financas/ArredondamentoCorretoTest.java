package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Spec 013, T018/T019: decisão de {@link ArredondamentoCorreto} com um valor exato dublê cuja envoltória estreita só
 * com a precisão (caso ambíguo sem ser empate), cobrindo a ampliação, a vizinhança e os subintervalos.
 */
class ArredondamentoCorretoTest {

    /** Valor exato conhecido; a envoltória tem meia largura 0.1, 0.04 e 0.01 conforme a precisão cresce. */
    private static final class Dubla implements ValorExato {
        private final BigDecimal valor;
        private final AtomicInteger chamadas = new AtomicInteger();

        Dubla(String valor) {
            this.valor = new BigDecimal(valor);
        }

        @Override
        public Optional<Intervalo> envoltoria(int digitos) {
            chamadas.incrementAndGet();
            BigDecimal meia = new BigDecimal(digitos < 30 ? "0.1" : digitos < 60 ? "0.04" : "0.01");
            return Optional.of(new Intervalo(valor.subtract(meia), valor.add(meia)));
        }

        @Override
        public int compararCom(BigDecimal c) {
            return Integer.signum(valor.compareTo(c));
        }
    }

    @ParameterizedTest(name = "{0} em {1} -> {2}")
    @CsvSource({"0.255, HALF_EVEN, 0.3", "0.245, HALF_EVEN, 0.2", "0.25, HALF_EVEN, 0.2", "0.25, HALF_UP, 0.3",
        "0.255, FLOOR, 0.2", "0.255, CEILING, 0.3", "0.3, FLOOR, 0.3", "0.2, CEILING, 0.2"})
    void decideOsCasosAmbiguosPeloSinalExato(String valor, RoundingMode modo, String esperado) {
        Dubla dubla = new Dubla(valor);
        BigDecimal resultado = ArredondamentoCorreto.arredondar(
                dubla, BigDecimal.ZERO, ArredondamentoCorreto.Grade.percentual(new MathContext(1, modo)), 21);
        assertEquals(0, new BigDecimal(esperado).compareTo(resultado));
    }

    @Test
    void ampliaAPrecisaoEnquantoAEnvoltoriaEhLargaOuNaoVizinhaAteOLimite() {
        Dubla dubla = new Dubla("0.255");
        ArredondamentoCorreto.arredondar(
                dubla, BigDecimal.ZERO, ArredondamentoCorreto.Grade.percentual(new MathContext(1, RoundingMode.HALF_EVEN)), 21);
        assertEquals(3, dubla.chamadas.get());
        Dubla larga = new Dubla("0.255");
        ArredondamentoCorreto.arredondar(
                larga, BigDecimal.ZERO, ArredondamentoCorreto.Grade.percentual(new MathContext(1, RoundingMode.HALF_EVEN)), 40);
        assertEquals(2, larga.chamadas.get());
    }

    @Test
    void deslocamentoEhSubtraidoAntesDeArredondar() {
        BigDecimal resultado = ArredondamentoCorreto.arredondar(new Dubla("1.255"), BigDecimal.ONE,
                ArredondamentoCorreto.Grade.percentual(new MathContext(1, RoundingMode.HALF_EVEN)), 21);
        assertEquals(0, new BigDecimal("0.3").compareTo(resultado));
    }

    @Test
    void vizinhancaNaGrade() {
        ArredondamentoCorreto.Grade grade = ArredondamentoCorreto.Grade.percentual(new MathContext(1, RoundingMode.HALF_EVEN));
        assertTrue(grade.vizinhos(new BigDecimal("0.2"), new BigDecimal("0.3")));
        assertFalse(grade.vizinhos(new BigDecimal("0.2"), new BigDecimal("0.4")));
        assertTrue(grade.vizinhos(new BigDecimal("0.09"), new BigDecimal("0.1")));
        assertEquals(0, grade.arredondar(BigDecimal.ZERO).signum());
    }
}
