package io.github.brasil4j.financas;

/** Contrato de {@link MotorAmortizacao} para o Price com {@link RegraDominio#aceitarTudo()}. Spec 013, T042. */
class PriceToleranteMotorContractTest extends MotorAmortizacaoContractTest {
    @Override
    protected <T extends Dinheiro> MotorAmortizacao<T> motor() {
        return SistemaAmortizacao.price(RegraDominio.aceitarTudo());
    }
}
