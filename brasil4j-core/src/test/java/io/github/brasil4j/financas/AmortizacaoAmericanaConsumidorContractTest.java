package io.github.brasil4j.financas;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Motor do consumidor (sistema americano: juros periódicos e principal na última parcela) construído só com as
 * fábricas públicas, sob o mesmo contrato dos motores nativos (DQ-16, SC-004). Spec 013, T042.
 */
class AmortizacaoAmericanaConsumidorContractTest extends MotorAmortizacaoContractTest {

    /** Implementação de consumidor, fora da biblioteca: valida o domínio antes de alocar. */
    static final class Americano<T extends Dinheiro> implements MotorAmortizacao<T> {
        @Override
        public CronogramaAmortizacao<T> gerar(T principal, Percentual taxa, int n) {
            Objects.requireNonNull(principal, "O principal não pode ser nulo.");
            Objects.requireNonNull(taxa, "A taxa não pode ser nula.");
            if (!principal.isPositivo() || taxa.isNegativo() || n < 1 || n > 1200) {
                throw new IllegalArgumentException("Parâmetros do cronograma americano inválidos.");
            }
            List<ParcelaAmortizacao<T>> parcelas = new ArrayList<>(n);
            T zero = Percentual.ZERO.aplicarSobre(principal);
            for (int k = 1; k <= n; k++) {
                T amortizacao = k == n ? principal : zero;
                parcelas.add(ParcelaAmortizacao.de(k, principal, taxa.aplicarSobre(principal), amortizacao));
            }
            return CronogramaAmortizacao.de(principal, taxa, parcelas);
        }
    }

    @Override
    protected <T extends Dinheiro> MotorAmortizacao<T> motor() {
        return new Americano<>();
    }

    @Test
    void jurosPeriodicosEPrincipalNoFim() {
        CronogramaAmortizacao<Real> cronograma =
                new Americano<Real>().gerar(Real.de("1000.00"), Percentual.de("1"), 12);
        assertEquals(Real.de("120.00"), cronograma.getTotalJuros());
        assertEquals(Real.de("1010.00"), cronograma.getParcelas().get(11).getPrestacao());
        assertEquals(Real.de("10.00"), cronograma.getParcelas().get(0).getPrestacao());
    }
}
