package io.github.brasil4j.financas;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Nested;

/**
 * Exercita {@link ApresentacaoMonetariaContractTest} e {@link LeitorMonetarioContractTest}
 * com uma implementação estilo consumidor (TQ-3): formato CSV com código ISO separado por pipe ({@code "BRL|12.34"}).
 */
class ApresentacaoConsumidorContractTest {

    private static final class FormatoPipeConsumidor implements ApresentacaoMonetaria, LeitorMonetario {
        @Override
        public String formatar(Dinheiro valor) {
            Objects.requireNonNull(valor, "Valor nulo não suportado no layout pipe.");
            if (valor.isNegativo()) {
                throw new IllegalArgumentException("Valor negativo não suportado no layout pipe.");
            }
            return valor.getMoeda().getCodigo() + "|" + FormatadorMonetario.DECIMAL_PONTO.formatar(valor);
        }

        @Override
        public Dinheiro lerMoeda(String texto, Moeda moeda, MetodoArredondamento arredondamento) {
            Objects.requireNonNull(texto, "Texto nulo no layout pipe.");
            Objects.requireNonNull(moeda, "Moeda nula no layout pipe.");
            Objects.requireNonNull(arredondamento, "Arredondamento nulo no layout pipe.");
            String prefixo = moeda.getCodigo() + "|";
            if (!texto.startsWith(prefixo)) {
                throw new IllegalArgumentException("Cabeçalho de moeda inválido no layout pipe.");
            }
            Dinheiro lido = FormatadorMonetario.DECIMAL_PONTO.lerMoeda(
                    texto.substring(prefixo.length()), moeda, arredondamento);
            if (lido.isNegativo()) {
                throw new IllegalArgumentException("Valor negativo não permitido no layout pipe.");
            }
            return lido;
        }
    }

    @Nested
    class ContratoApresentacao extends ApresentacaoMonetariaContractTest {
        @Override
        protected ApresentacaoMonetaria apresentacao() {
            return new FormatoPipeConsumidor();
        }

        @Override
        protected Dinheiro valorValido() {
            return Real.de("12.34");
        }

        @Override
        protected String saidaEsperada() {
            return "BRL|12.34";
        }

        @Override
        protected List<Dinheiro> valoresForaDoDominio() {
            return Collections.singletonList(Real.de("-12.34"));
        }
    }

    @Nested
    class ContratoLeitor extends LeitorMonetarioContractTest {
        @Override
        protected LeitorMonetario leitor() {
            return new FormatoPipeConsumidor();
        }

        @Override
        protected String entradaReaisValida() {
            return "BRL|12.34";
        }

        @Override
        protected Real realEsperado() {
            return Real.de("12.34");
        }
    }
}
