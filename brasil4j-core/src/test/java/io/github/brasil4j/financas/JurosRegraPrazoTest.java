package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/** Spec 013, T024: regra de prazo padrão e customizações do consumidor (research D2, D17, SC-004). */
class JurosRegraPrazoTest {
    private static final String MENSAGEM =
            "O prazo excede os limites de cálculo (numerador até 36600 e denominador até 1000).";
    private static final Percentual UM_PCT = Percentual.de("1");
    private static final Real CAPITAL = Real.de("1000.00");

    /** Todos os métodos de {@link Juros} que recebem {@link Prazo}. */
    private static List<Function<Prazo, Object>> metodos(Juros juros) {
        return Arrays.asList(
                p -> juros.fatorSimples(UM_PCT, p),
                p -> juros.fatorComposto(UM_PCT, p),
                p -> juros.taxaProporcional(UM_PCT, p),
                p -> juros.taxaEquivalente(UM_PCT, p),
                p -> juros.jurosSimples(CAPITAL, UM_PCT, p),
                p -> juros.jurosSimples(CAPITAL, UM_PCT, p, MetodoArredondamento.TETO),
                p -> juros.montanteSimples(CAPITAL, UM_PCT, p),
                p -> juros.montanteSimples(CAPITAL, UM_PCT, p, MetodoArredondamento.TETO),
                p -> juros.jurosCompostos(CAPITAL, UM_PCT, p),
                p -> juros.jurosCompostos(CAPITAL, UM_PCT, p, MetodoArredondamento.TETO),
                p -> juros.montanteComposto(CAPITAL, UM_PCT, p),
                p -> juros.montanteComposto(CAPITAL, UM_PCT, p, MetodoArredondamento.TETO));
    }

    @Test
    void padraoAceitaAsFronteiras() {
        for (Function<Prazo, Object> metodo : metodos(Juros.PADRAO)) {
            metodo.apply(Prazo.fracao(1, 1000));
            metodo.apply(Prazo.fracao(36600, 1000));
            metodo.apply(Prazo.fracao(100, 1000));
        }
        assertEquals(Optional.empty(), Juros.REGRA_PRAZO_PADRAO.verificar(Prazo.periodos(36600)));
        assertEquals(Optional.empty(), Juros.REGRA_PRAZO_PADRAO.verificar(Prazo.fracao(36000, 1000)));
    }

    @Test
    void padraoRejeitaForaDasFronteirasEmTodosOsMetodosComMensagemExata() {
        for (Function<Prazo, Object> metodo : metodos(Juros.PADRAO)) {
            for (Prazo prazo : Arrays.asList(Prazo.periodos(36601), Prazo.fracao(1, 1001), Prazo.fracao(36601, 1001))) {
                IllegalArgumentException erro =
                        assertThrowsExactly(IllegalArgumentException.class, () -> metodo.apply(prazo));
                assertEquals(MENSAGEM, erro.getMessage());
            }
        }
    }

    @Test
    void aRegraEhAplicadaSobreAFormaReduzida() {
        assertEquals(Optional.empty(), Juros.REGRA_PRAZO_PADRAO.verificar(Prazo.fracao(73200, 2000)));
        assertEquals(Optional.of(MENSAGEM), Juros.REGRA_PRAZO_PADRAO.verificar(Prazo.fracao(1, 1001)));
    }

    @Test
    void aRegraEhAplicadaAntesDeCalcular() {
        AtomicInteger chamadas = new AtomicInteger();
        Juros contando = Juros.PADRAO.comRegraPrazo(p -> {
            chamadas.incrementAndGet();
            return Optional.of("Recusado pelo consumidor.");
        });
        for (Function<Prazo, Object> metodo : metodos(contando)) {
            IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class,
                    () -> metodo.apply(Prazo.periodos(1_000_000)));
            assertEquals("Recusado pelo consumidor.", erro.getMessage());
        }
        assertEquals(12, chamadas.get());
    }

    @Test
    void regraAmpliadaDoConsumidorAceitaUmCentoMilesimo() {
        Juros ampliado = Juros.com(new MathContext(34, RoundingMode.CEILING)).comRegraPrazo(
                RegraDominio.de(p -> p.getDenominador() <= 100000 && p.getNumerador() <= 36600,
                        "O prazo excede os limites de cálculo do contrato."));
        Percentual minuscula = Percentual.deFator(new BigDecimal("1E-40"));
        assertEquals(new BigDecimal("1.000000000000000000000000000000001"),
                ampliado.fatorComposto(minuscula, Prazo.fracao(1, 100000)));
        assertEquals(Percentual.ZERO,
                Juros.PADRAO.comRegraPrazo(RegraDominio.aceitarTudo()).taxaEquivalente(minuscula, Prazo.fracao(1, 100000)));
        assertEquals("O prazo excede os limites de cálculo do contrato.", assertThrowsExactly(
                IllegalArgumentException.class, () -> ampliado.fatorComposto(minuscula, Prazo.periodos(36601)))
                .getMessage());
    }

    @Test
    void regraRestritivaDoConsumidorRejeitaComAMensagemDele() {
        Juros restrito = Juros.PADRAO.comRegraPrazo(
                Juros.REGRA_PRAZO_PADRAO.e(RegraDominio.de(Prazo::isInteiro, "Somente prazos inteiros.")));
        assertEquals(new BigDecimal(VetoresJuros.FATOR_1PCT_12), restrito.fatorComposto(UM_PCT, Prazo.periodos(12)));
        assertEquals("Somente prazos inteiros.", assertThrowsExactly(IllegalArgumentException.class,
                () -> restrito.fatorComposto(UM_PCT, Prazo.fracao(3, 2))).getMessage());
        assertEquals(MENSAGEM, assertThrowsExactly(IllegalArgumentException.class,
                () -> restrito.fatorComposto(UM_PCT, Prazo.periodos(40000))).getMessage());
    }

    @Test
    void regraQueDevolveNuloEhRejeitadaComMensagemEstatica() {
        Juros quebrado = Juros.PADRAO.comRegraPrazo(p -> null);
        assertEquals("A regra de prazo devolveu um resultado nulo.", assertThrowsExactly(
                IllegalArgumentException.class, () -> quebrado.fatorComposto(UM_PCT, Prazo.UM_PERIODO)).getMessage());
    }

    @Test
    void excecaoDaRegraPropagaSemAlteracao() {
        IllegalStateException propria = new IllegalStateException("da regra");
        Juros explosivo = Juros.PADRAO.comRegraPrazo(p -> {
            throw propria;
        });
        assertEquals(propria, assertThrowsExactly(IllegalStateException.class,
                () -> explosivo.fatorComposto(UM_PCT, Prazo.UM_PERIODO)));
    }

    /** Contrato de {@link RegraDominio} (Spec 015) estendido pela regra de prazo padrão. */
    @Nested
    class ContratoDaRegraPadrao extends RegraDominioContractTest<Prazo> {
        @Override
        protected RegraDominio<Prazo> regra() {
            return Juros.REGRA_PRAZO_PADRAO;
        }

        @Override
        protected Prazo valorAceito() {
            return Prazo.fracao(36600, 1000);
        }

        @Override
        protected Prazo valorRejeitado() {
            return Prazo.fracao(1, 1001);
        }

        @Override
        protected String mensagemEsperada() {
            return MENSAGEM;
        }
    }
}
