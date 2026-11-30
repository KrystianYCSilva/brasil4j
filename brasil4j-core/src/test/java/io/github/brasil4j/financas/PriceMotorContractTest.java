package io.github.brasil4j.financas;

/** Contrato de {@link MotorAmortizacao} para {@link SistemaAmortizacao#PRICE} (regra padrão). Spec 013, T042. */
class PriceMotorContractTest extends MotorAmortizacaoContractTest {
    @Override
    protected <T extends Dinheiro> MotorAmortizacao<T> motor() {
        return SistemaAmortizacao.PRICE.motor();
    }
}
