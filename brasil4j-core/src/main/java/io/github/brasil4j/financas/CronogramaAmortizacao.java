package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Cronograma imutável de amortização (F-26), construído e validado pela fábrica pública {@link #de}, a mesma usada
 * pelos motores da biblioteca ({@link SistemaAmortizacao}) e por motores do consumidor ({@link MotorAmortizacao}).
 *
 * <p><b>Invariantes universais</b> (não substituíveis; definem o que é um cronograma): principal {@code > 0}; taxa por
 * período {@code >= 0%}; de {@code 1} a {@code 1200} parcelas, todas na moeda do principal e numeradas {@code 1..n};
 * {@code saldoInicial_1 == principal}, {@code saldoInicial_k == saldoFinal_{k-1}} e {@code saldoFinal_n == 0}. Logo
 * {@code totalAmortizado == principal} e {@code totalPago == principal + totalJuros}. Os totais são calculados na
 * construção, com até {@code 38} dígitos, e retêm a política do principal. Quando o saldo zera antes da parcela
 * {@code n} (quitação antecipada), as parcelas seguintes têm todos os campos zero. A lista é copiada defensivamente e a
 * política de arredondamento não integra a igualdade.
 *
 * <p>A fábrica <b>não</b> confere a coerência dos juros com {@code taxaPorPeriodo}: a taxa é registrada como
 * informada e o cálculo dos juros pertence ao motor ({@link SistemaAmortizacao} usa {@code taxa.aplicarSobre(saldo)};
 * um {@link MotorAmortizacao} do consumidor responde pelos próprios juros).
 *
 * @param <T> subtipo monetário do principal e de todas as parcelas
 */
public final class CronogramaAmortizacao<T extends Dinheiro> {
    static final int PARCELAS_MAXIMAS = 1200;
    private static final String MENSAGEM_LISTA = "A lista de parcelas não pode ser nula nem conter itens nulos.";

    private final T principal;
    private final Percentual taxaPorPeriodo;
    private final List<ParcelaAmortizacao<T>> parcelas;
    private final T totalJuros;
    private final T totalAmortizado;
    private final T totalPago;

    private CronogramaAmortizacao(T principal, Percentual taxaPorPeriodo, List<ParcelaAmortizacao<T>> parcelas) {
        this.principal = principal;
        this.taxaPorPeriodo = taxaPorPeriodo;
        this.parcelas = parcelas;
        T zero = OperacoesTipadas.recriar(principal,
                BigDecimal.ZERO.setScale(principal.moeda.getCasasDecimais(), RoundingMode.UNNECESSARY));
        T somaJuros = zero;
        T somaAmortizacao = zero;
        T somaPrestacoes = zero;
        for (ParcelaAmortizacao<T> parcela : parcelas) {
            somaJuros = OperacoesTipadas.somar(somaJuros, parcela.getJuros());
            somaAmortizacao = OperacoesTipadas.somar(somaAmortizacao, parcela.getAmortizacao());
            somaPrestacoes = OperacoesTipadas.somar(somaPrestacoes, parcela.getPrestacao());
        }
        this.totalJuros = somaJuros;
        this.totalAmortizado = somaAmortizacao;
        this.totalPago = somaPrestacoes;
    }

    /**
     * Cria o cronograma validando as invariantes universais e calculando os totais.
     *
     * @param <T> subtipo monetário
     * @param principal principal financiado, {@code > 0}
     * @param taxaPorPeriodo taxa por período, {@code >= 0%}
     * @param parcelas de {@code 1} a {@code 1200} parcelas encadeadas
     * @return cronograma imutável
     * @throws NullPointerException se algum argumento ou parcela for nulo
     * @throws IllegalArgumentException se alguma invariante for violada ou algum total exceder {@code 38} dígitos
     */
    public static <T extends Dinheiro> CronogramaAmortizacao<T> de(
            T principal, Percentual taxaPorPeriodo, List<ParcelaAmortizacao<T>> parcelas) {
        Objects.requireNonNull(principal, "O principal não pode ser nulo.");
        Objects.requireNonNull(taxaPorPeriodo, "A taxa por período não pode ser nula.");
        Objects.requireNonNull(parcelas, MENSAGEM_LISTA);
        exigirDominio(principal, taxaPorPeriodo, parcelas.size());
        List<ParcelaAmortizacao<T>> copia = copiar(parcelas.toArray());
        exigirEncadeamento(principal, copia);
        return new CronogramaAmortizacao<>(principal, taxaPorPeriodo, Collections.unmodifiableList(copia));
    }

    /** Cópia defensiva com o tipo de cada item verificado (uma lista bruta poluída falha com mensagem estática). */
    @SuppressWarnings("unchecked")
    private static <T extends Dinheiro> List<ParcelaAmortizacao<T>> copiar(Object[] itens) {
        List<ParcelaAmortizacao<T>> copia = new ArrayList<>(itens.length);
        for (Object item : itens) {
            Objects.requireNonNull(item, MENSAGEM_LISTA);
            if (!(item instanceof ParcelaAmortizacao)) {
                throw new IllegalArgumentException("A lista de parcelas deve conter somente parcelas de amortização.");
            }
            copia.add((ParcelaAmortizacao<T>) item);
        }
        return copia;
    }

    /** Domínio comum aos cronogramas e aos motores nativos, validado antes de alocar ou iterar. */
    static void exigirDominio(Dinheiro principal, Percentual taxaPorPeriodo, int quantidadeParcelas) {
        if (!principal.isPositivo()) {
            throw new IllegalArgumentException("O principal deve ser positivo.");
        }
        if (taxaPorPeriodo.isNegativo()) {
            throw new IllegalArgumentException("A taxa por período não pode ser negativa.");
        }
        if (quantidadeParcelas < 1 || quantidadeParcelas > PARCELAS_MAXIMAS) {
            throw new IllegalArgumentException("A quantidade de parcelas deve estar entre 1 e 1200.");
        }
    }

    private static void exigirEncadeamento(Dinheiro principal, List<? extends ParcelaAmortizacao<?>> parcelas) {
        Dinheiro saldoEsperado = principal;
        for (int k = 0; k < parcelas.size(); k++) {
            ParcelaAmortizacao<?> parcela = parcelas.get(k);
            if (parcela.getNumero() != k + 1) {
                throw new IllegalArgumentException("A numeração das parcelas deve ser contígua a partir de 1.");
            }
            OperacoesTipadas.exigirMesmaMoeda(principal, parcela.getSaldoInicial());
            if (parcela.getSaldoInicial().valor.compareTo(saldoEsperado.valor) != 0) {
                throw new IllegalArgumentException("Os saldos do cronograma não são encadeados.");
            }
            saldoEsperado = parcela.getSaldoFinal();
        }
        if (!saldoEsperado.isZero()) {
            throw new IllegalArgumentException("O saldo final do cronograma deve ser zero.");
        }
    }

    /**
     * Retorna o principal financiado.
     *
     * @return principal
     */
    public T getPrincipal() {
        return principal;
    }

    /**
     * Retorna a taxa por período informada.
     *
     * @return taxa por período
     */
    public Percentual getTaxaPorPeriodo() {
        return taxaPorPeriodo;
    }

    /**
     * Retorna as parcelas, na ordem.
     *
     * @return lista imutável de parcelas
     */
    public List<ParcelaAmortizacao<T>> getParcelas() {
        return parcelas;
    }

    /**
     * Retorna a quantidade de parcelas.
     *
     * @return quantidade, de {@code 1} a {@code 1200}
     */
    public int getQuantidadeParcelas() {
        return parcelas.size();
    }

    /**
     * Retorna a soma dos juros, com a política do principal.
     *
     * @return total de juros
     */
    public T getTotalJuros() {
        return totalJuros;
    }

    /**
     * Retorna a soma das amortizações, igual ao principal.
     *
     * @return total amortizado
     */
    public T getTotalAmortizado() {
        return totalAmortizado;
    }

    /**
     * Retorna a soma das prestações, igual a {@code principal + totalJuros}.
     *
     * @return total pago
     */
    public T getTotalPago() {
        return totalPago;
    }

    /** Igualdade pelo principal, pela taxa e pelas parcelas (sem a política de arredondamento). */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof CronogramaAmortizacao)) {
            return false;
        }
        CronogramaAmortizacao<?> c = (CronogramaAmortizacao<?>) outro;
        return principal.equals(c.principal) && taxaPorPeriodo.equals(c.taxaPorPeriodo) && parcelas.equals(c.parcelas);
    }

    /** {@inheritDoc} */
    @Override
    public int hashCode() {
        return Objects.hash(principal, taxaPorPeriodo, parcelas);
    }

    /**
     * Retorna um resumo do cronograma (as parcelas ficam em {@link #getParcelas()}).
     *
     * @return texto com principal, taxa, quantidade de parcelas e totais
     */
    @Override
    public String toString() {
        return "CronogramaAmortizacao[principal=" + principal + ", taxaPorPeriodo=" + taxaPorPeriodo + ", parcelas="
                + parcelas.size() + ", totalJuros=" + totalJuros + ", totalPago=" + totalPago + "]";
    }
}
