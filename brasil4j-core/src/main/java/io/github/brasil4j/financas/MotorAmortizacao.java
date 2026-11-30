package io.github.brasil4j.financas;

/**
 * Estratégia pública de geração de cronogramas de amortização (Strategy; Spec 013, F-26). Os sistemas nativos
 * ({@link SistemaAmortizacao#PRICE}, {@link SistemaAmortizacao#SAC} e {@link SistemaAmortizacao#price}) são construídos
 * com os mesmos blocos públicos que um consumidor usa: {@link ParcelaAmortizacao#de} e {@link CronogramaAmortizacao#de},
 * cujas fábricas validam as invariantes universais de qualquer cronograma.
 *
 * <p>Contrato: argumentos nulos lançam {@link NullPointerException}; domínio inválido lança
 * {@link IllegalArgumentException} antes de alocar ou iterar; o cronograma preserva o subtipo e a moeda do principal.
 * Um motor do consumidor (por exemplo, o sistema americano) implementa esta interface sem herdar de classe alguma.
 *
 * @param <T> subtipo monetário do principal e das parcelas
 */
@FunctionalInterface
public interface MotorAmortizacao<T extends Dinheiro> {

    /**
     * Gera o cronograma.
     *
     * @param principal principal financiado
     * @param taxaPorPeriodo taxa por período
     * @param quantidadeParcelas quantidade de parcelas
     * @return cronograma validado pelas invariantes universais
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se o domínio for inválido ou uma regra do motor rejeitar a entrada
     */
    CronogramaAmortizacao<T> gerar(T principal, Percentual taxaPorPeriodo, int quantidadeParcelas);
}
