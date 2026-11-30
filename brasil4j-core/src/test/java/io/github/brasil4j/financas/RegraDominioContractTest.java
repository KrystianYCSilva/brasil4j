package io.github.brasil4j.financas;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Contrato abstrato (LSP, TQ-3) de {@link RegraDominio}: toda implementação, da biblioteca ou do consumidor,
 * devolve um {@link Optional} nunca nulo, determinístico, e compõe por {@code e} com a primeira rejeição
 * vencendo e curto-circuito. Spec 015, T028.
 */
abstract class RegraDominioContractTest<T> {

    /** Regra sob contrato: aceita {@link #valorAceito()} e rejeita {@link #valorRejeitado()} com {@link #mensagemEsperada()}. */
    protected abstract RegraDominio<T> regra();

    protected abstract T valorAceito();

    protected abstract T valorRejeitado();

    protected abstract String mensagemEsperada();

    @Test
    void valorAceitoDevolveOptionalVazio() {
        assertEquals(Optional.empty(), regra().verificar(valorAceito()));
    }

    @Test
    void valorRejeitadoDevolveAMensagemDaRegra() {
        assertEquals(Optional.of(mensagemEsperada()), regra().verificar(valorRejeitado()));
    }

    @Test
    void verificarNuncaDevolveNuloEEhDeterministico() {
        for (T valor : java.util.Arrays.asList(valorAceito(), valorRejeitado())) {
            Optional<String> primeira = regra().verificar(valor);
            assertNotNull(primeira);
            assertEquals(primeira, regra().verificar(valor));
        }
    }

    @Test
    void aceitarTudoNuncaRejeitaESempreDevolveAMesmaInstancia() {
        RegraDominio<T> livre = RegraDominio.aceitarTudo();
        assertSame(livre, RegraDominio.aceitarTudo());
        assertEquals(Optional.empty(), livre.verificar(valorRejeitado()));
        assertEquals(Optional.empty(), livre.verificar(valorAceito()));
    }

    @Test
    void conjuncaoPrimeiraRejeicaoVence() {
        RegraDominio<T> outra = RegraDominio.de(valor -> false, "Outra rejeição.");
        assertEquals(Optional.of(mensagemEsperada()), regra().e(outra).verificar(valorRejeitado()));
        assertEquals(Optional.of("Outra rejeição."), outra.e(regra()).verificar(valorRejeitado()));
        assertEquals(Optional.of("Outra rejeição."), regra().e(outra).verificar(valorAceito()));
    }

    @Test
    void conjuncaoComAceitarTudoPreservaAMensagem() {
        RegraDominio<T> livre = RegraDominio.aceitarTudo();
        assertEquals(Optional.of(mensagemEsperada()), regra().e(livre).verificar(valorRejeitado()));
        assertEquals(Optional.of(mensagemEsperada()), livre.e(regra()).verificar(valorRejeitado()));
        assertEquals(Optional.empty(), regra().e(livre).verificar(valorAceito()));
    }

    @Test
    void conjuncaoCurtoCircuitaAposAPrimeiraRejeicao() {
        AtomicInteger chamadas = new AtomicInteger();
        RegraDominio<T> contadora = valor -> {
            chamadas.incrementAndGet();
            return Optional.empty();
        };
        regra().e(contadora).verificar(valorRejeitado());
        assertEquals(0, chamadas.get());
        regra().e(contadora).verificar(valorAceito());
        assertEquals(1, chamadas.get());
    }

    @Test
    void conjuncaoComRegraNulaFalhaComMensagemEstatica() {
        NullPointerException erro = assertThrowsExactly(NullPointerException.class, () -> regra().e(null));
        assertEquals("A regra seguinte não pode ser nula.", erro.getMessage());
    }

    @Test
    void fabricaDeRegraRejeitaCondicaoEMensagemNulas() {
        NullPointerException condicao =
                assertThrowsExactly(NullPointerException.class, () -> RegraDominio.<T>de(null, "mensagem"));
        assertEquals("A condição da regra não pode ser nula.", condicao.getMessage());
        NullPointerException mensagem =
                assertThrowsExactly(NullPointerException.class, () -> RegraDominio.<T>de(valor -> true, null));
        assertEquals("A mensagem de rejeição não pode ser nula.", mensagem.getMessage());
    }

    @Test
    void fabricaDeRegraTraduzCondicaoVerdadeiraEmAceiteEFalsaEmMensagem() {
        assertEquals(Optional.empty(), RegraDominio.<T>de(valor -> true, "x").verificar(valorAceito()));
        assertEquals(Optional.of("x"), RegraDominio.<T>de(valor -> false, "x").verificar(valorAceito()));
    }

    @Test
    void conjuncaoRejeitaOptionalNuloDeQualquerOperandoComMensagemEstaticaEPreservaCurtoCircuito() {
        String mensagem = "A regra de domínio devolveu um resultado nulo.";
        RegraDominio<T> nula = valor -> null;
        IllegalArgumentException primeira = assertThrowsExactly(
                IllegalArgumentException.class, () -> nula.e(regra()).verificar(valorAceito()));
        assertEquals(mensagem, primeira.getMessage());
        IllegalArgumentException segunda = assertThrowsExactly(
                IllegalArgumentException.class, () -> regra().e(nula).verificar(valorAceito()));
        assertEquals(mensagem, segunda.getMessage());
        // curto-circuito: a primeira rejeição vence antes de consultar um segundo operando que devolveria nulo
        assertEquals(Optional.of(mensagemEsperada()), regra().e(nula).verificar(valorRejeitado()));
    }
}
