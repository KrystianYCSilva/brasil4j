package io.github.brasil4j.financas;

import java.math.BigDecimal;

/**
 * Sistema Price (research D7): prestação {@code P·i·(1+i)^n / ((1+i)^n - 1)} como racional exato, arredondada uma vez
 * na política do principal ({@code AritmeticaMonetaria.dividirExato}); amortização
 * {@code clamp(prestação - juros, 0, saldo)} e, na última parcela, o saldo. Com taxa zero, delega ao rateio do SAC.
 * Com {@code i > 0} e {@code n > 1}, a primeira parcela passa pela regra configurada antes das demais.
 */
final class MotorPrice<T extends Dinheiro> implements MotorAmortizacao<T> {
    private final RegraDominio<? super ParcelaAmortizacao<?>> regraPrimeiraParcela;

    MotorPrice(RegraDominio<? super ParcelaAmortizacao<?>> regraPrimeiraParcela) {
        this.regraPrimeiraParcela = regraPrimeiraParcela;
    }

    @Override
    public CronogramaAmortizacao<T> gerar(T principal, Percentual taxaPorPeriodo, int quantidadeParcelas) {
        ConstrutorCronograma.exigirDominio(principal, taxaPorPeriodo, quantidadeParcelas);
        if (taxaPorPeriodo.isZero()) {
            return MotorSac.gerar(principal, taxaPorPeriodo, quantidadeParcelas);
        }
        BigDecimal prestacao = prestacao(principal, taxaPorPeriodo, quantidadeParcelas);
        RegraDominio<? super ParcelaAmortizacao<?>> regra =
                quantidadeParcelas > 1 ? regraPrimeiraParcela : RegraDominio.aceitarTudo();
        return ConstrutorCronograma.construir(principal, taxaPorPeriodo, quantidadeParcelas,
                (numero, saldo, juros) -> numero == quantidadeParcelas
                        ? saldo
                        : prestacao.subtract(juros).max(BigDecimal.ZERO).min(saldo),
                regra);
    }

    private static BigDecimal prestacao(Dinheiro principal, Percentual taxa, int quantidadeParcelas) {
        BigDecimal potencia = taxa.getFatorAcrescimo().pow(quantidadeParcelas);
        BigDecimal numerador = principal.valor.multiply(taxa.getFator()).multiply(potencia);
        return AritmeticaMonetaria.dividirExato(numerador, potencia.subtract(BigDecimal.ONE),
                principal.moeda.getCasasDecimais(), principal.arredondamento);
    }
}
