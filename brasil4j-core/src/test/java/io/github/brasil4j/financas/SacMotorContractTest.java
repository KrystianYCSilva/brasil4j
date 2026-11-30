package io.github.brasil4j.financas;

/** Contrato de {@link MotorAmortizacao} para {@link SistemaAmortizacao#SAC}. Spec 013, T042. */
class SacMotorContractTest extends MotorAmortizacaoContractTest {
    @Override
    protected <T extends Dinheiro> MotorAmortizacao<T> motor() {
        return SistemaAmortizacao.SAC.motor();
    }
}
