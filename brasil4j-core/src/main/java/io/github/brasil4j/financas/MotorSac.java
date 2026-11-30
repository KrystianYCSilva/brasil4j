package io.github.brasil4j.financas;

import java.math.BigDecimal;

/**
 * Sistema de Amortização Constante (research D8): amortizações pelo rateio exato do principal
 * ({@link PoliticaResiduo#PRIMEIRAS_PARCELAS}, o mesmo algoritmo de {@code Dinheiro.ratear}) e juros sobre o saldo.
 * Também é o Price à taxa zero. Não tem caso degenerado.
 */
final class MotorSac {
    private MotorSac() {
    }

    static <T extends Dinheiro> CronogramaAmortizacao<T> gerar(
            T principal, Percentual taxaPorPeriodo, int quantidadeParcelas) {
        ConstrutorCronograma.exigirDominio(principal, taxaPorPeriodo, quantidadeParcelas);
        BigDecimal[] cotas = AritmeticaMonetaria.ratearEscalado(principal.valor, principal.moeda.getCasasDecimais(),
                quantidadeParcelas, PoliticaResiduo.PRIMEIRAS_PARCELAS, LimitesMonetarios.REGRA_ITENS_DISTRIBUICAO_PADRAO);
        return ConstrutorCronograma.construir(principal, taxaPorPeriodo, quantidadeParcelas,
                (numero, saldo, juros) -> cotas[numero - 1], RegraDominio.aceitarTudo());
    }
}
