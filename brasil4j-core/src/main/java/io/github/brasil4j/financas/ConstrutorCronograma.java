package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Laço compartilhado pelos motores nativos (detalhe de pacote, sem classe-base pública; research D10): juros
 * {@code taxa.aplicarSobre(saldo)} com a política do principal, amortização dada pela regra de cada sistema e saldo
 * encadeado, usando as fábricas públicas {@link ParcelaAmortizacao#de} e {@link CronogramaAmortizacao#de}.
 */
final class ConstrutorCronograma {

    /** Amortização da parcela {@code numero}, na escala da moeda, a partir do saldo inicial e dos juros dela. */
    @FunctionalInterface
    interface RegraAmortizacao {
        BigDecimal amortizar(int numero, BigDecimal saldoInicial, BigDecimal juros);
    }

    private ConstrutorCronograma() {
    }

    /** Valida o domínio dos motores nativos antes de alocar ou iterar. */
    static void exigirDominio(Dinheiro principal, Percentual taxaPorPeriodo, int quantidadeParcelas) {
        Objects.requireNonNull(principal, "O principal não pode ser nulo.");
        Objects.requireNonNull(taxaPorPeriodo, "A taxa por período não pode ser nula.");
        CronogramaAmortizacao.exigirDominio(principal, taxaPorPeriodo, quantidadeParcelas);
    }

    /** Gera as parcelas; a primeira é submetida a {@code regraPrimeiraParcela} antes de gerar as demais. */
    static <T extends Dinheiro> CronogramaAmortizacao<T> construir(T principal, Percentual taxaPorPeriodo,
            int quantidadeParcelas, RegraAmortizacao regra,
            RegraDominio<? super ParcelaAmortizacao<?>> regraPrimeiraParcela) {
        List<ParcelaAmortizacao<T>> parcelas = new ArrayList<>(quantidadeParcelas);
        T saldo = principal;
        for (int numero = 1; numero <= quantidadeParcelas; numero++) {
            T juros = taxaPorPeriodo.aplicarSobre(saldo);
            T amortizacao = OperacoesTipadas.recriar(principal, regra.amortizar(numero, saldo.valor, juros.valor));
            ParcelaAmortizacao<T> parcela = ParcelaAmortizacao.de(numero, saldo, juros, amortizacao);
            if (numero == 1) {
                AplicacaoRegra.exigir(regraPrimeiraParcela, parcela,
                        "A regra da primeira parcela devolveu um resultado nulo.");
            }
            parcelas.add(parcela);
            saldo = parcela.getSaldoFinal();
        }
        return CronogramaAmortizacao.de(principal, taxaPorPeriodo, parcelas);
    }
}
