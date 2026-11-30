package io.github.brasil4j.financas;

import java.util.Objects;

/**
 * Sistemas de amortização nativos (Spec 013, F-26, {@code CONVENCAO_TECNICA}): cronogramas matemáticos padrão, sem
 * regra de contrato, produto ou tributo.
 *
 * <p>Domínio dos motores nativos, validado antes de alocar ou iterar: principal {@code > 0}, taxa por período
 * {@code >= 0%} e {@code 1..1200} parcelas. Todos os valores usam e retêm a política de arredondamento do principal; os
 * juros de cada parcela são {@code taxa.aplicarSobre(saldo)}. O resultado é sempre aceito por
 * {@link CronogramaAmortizacao#de}, que valida as invariantes universais.
 *
 * <p><b>Price degenerado.</b> Com {@code n > 1} e taxa {@code > 0}, se a prestação arredondada não superar os juros do
 * primeiro período, o cronograma não amortizaria o principal até a última parcela. {@link #PRICE} rejeita esse caso
 * pela regra padrão {@link #PRIMEIRA_PARCELA_AMORTIZA}; {@link #price(RegraDominio)} cria um Price com outra regra
 * (por exemplo, {@link RegraDominio#aceitarTudo()} para aceitar o caso degenerado). Um sistema novo é um
 * {@link MotorAmortizacao} do consumidor, construído com as fábricas públicas.
 */
public enum SistemaAmortizacao {
    /**
     * Sistema Price (prestações constantes): prestação racional exata arredondada uma vez, última parcela igual ao saldo
     * residual mais os juros, quitação antecipada com parcelas zeradas e rateio exato à taxa zero. Equivale a
     * {@code price(PRIMEIRA_PARCELA_AMORTIZA)}.
     */
    PRICE {
        @Override
        public <T extends Dinheiro> CronogramaAmortizacao<T> gerar(
                T principal, Percentual taxaPorPeriodo, int quantidadeParcelas) {
            return new MotorPrice<T>(PRIMEIRA_PARCELA_AMORTIZA).gerar(principal, taxaPorPeriodo, quantidadeParcelas);
        }
    },

    /**
     * Sistema de Amortização Constante: amortizações pelo rateio exato do principal, com as unidades mínimas residuais
     * nas primeiras parcelas, e juros sobre o saldo.
     */
    SAC {
        @Override
        public <T extends Dinheiro> CronogramaAmortizacao<T> gerar(
                T principal, Percentual taxaPorPeriodo, int quantidadeParcelas) {
            return MotorSac.gerar(principal, taxaPorPeriodo, quantidadeParcelas);
        }
    };

    /**
     * Regra padrão do Price: a primeira parcela calculada deve ter amortização {@code > 0}. Rejeita com
     * {@code "A prestação Price não amortiza o principal no primeiro período."}.
     */
    public static final RegraDominio<ParcelaAmortizacao<?>> PRIMEIRA_PARCELA_AMORTIZA = RegraDominio.de(
            parcela -> parcela.getAmortizacao().isPositivo(),
            "A prestação Price não amortiza o principal no primeiro período.");

    /**
     * Cria um motor Price cuja primeira parcela (com taxa {@code > 0} e {@code n > 1}) é submetida a
     * {@code regraPrimeiraParcela} antes da geração das demais; a mensagem de rejeição da regra é usada como está.
     *
     * @param <T> subtipo monetário
     * @param regraPrimeiraParcela regra aplicada à primeira parcela
     * @return motor Price imutável
     * @throws NullPointerException se a regra for nula
     */
    public static <T extends Dinheiro> MotorAmortizacao<T> price(
            RegraDominio<? super ParcelaAmortizacao<?>> regraPrimeiraParcela) {
        return new MotorPrice<>(Objects.requireNonNull(regraPrimeiraParcela, "A regra de domínio não pode ser nula."));
    }

    /**
     * Gera o cronograma deste sistema.
     *
     * @param <T> subtipo monetário preservado
     * @param principal principal financiado, {@code > 0}
     * @param taxaPorPeriodo taxa por período, {@code >= 0%}
     * @param quantidadeParcelas de {@code 1} a {@code 1200}
     * @return cronograma validado
     * @throws NullPointerException se algum argumento for nulo
     * @throws IllegalArgumentException se o domínio for inválido ou, no {@link #PRICE}, se o cronograma for degenerado
     */
    public abstract <T extends Dinheiro> CronogramaAmortizacao<T> gerar(
            T principal, Percentual taxaPorPeriodo, int quantidadeParcelas);

    /**
     * Retorna este sistema como {@link MotorAmortizacao} ({@code motor().gerar(...)} equivale a {@code gerar(...)}).
     *
     * @param <T> subtipo monetário
     * @return motor que delega a {@link #gerar}
     */
    public <T extends Dinheiro> MotorAmortizacao<T> motor() {
        return this::gerar;
    }
}
