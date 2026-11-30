package io.github.brasil4j.financas;

import java.util.Objects;

/**
 * Parcela imutável de um cronograma de amortização (F-26), construída e validada pela fábrica pública {@link #de},
 * a mesma usada pelos motores da biblioteca e por motores do consumidor ({@link MotorAmortizacao}).
 *
 * <p><b>Invariantes universais</b> (não substituíveis): {@code numero >= 1}; os três valores na mesma moeda (validada
 * antes de qualquer soma); {@code saldoInicial >= 0}, {@code juros >= 0} e {@code 0 <= amortizacao <= saldoInicial}.
 * A prestação ({@code juros + amortizacao}) e o saldo final ({@code saldoInicial - amortizacao}) são calculados na
 * fábrica, com até {@code 38} dígitos, e retêm a política de {@code saldoInicial}. A política não integra a igualdade.
 *
 * @param <T> subtipo monetário de todos os valores da parcela
 */
public final class ParcelaAmortizacao<T extends Dinheiro> {
    private final int numero;
    private final T saldoInicial;
    private final T juros;
    private final T amortizacao;
    private final T prestacao;
    private final T saldoFinal;

    private ParcelaAmortizacao(int numero, T saldoInicial, T juros, T amortizacao) {
        this.numero = numero;
        this.saldoInicial = saldoInicial;
        this.juros = juros;
        this.amortizacao = amortizacao;
        this.prestacao = OperacoesTipadas.recriar(saldoInicial, AritmeticaMonetaria.somarEscalado(
                juros.valor, amortizacao.valor, saldoInicial.moeda.getCasasDecimais()));
        this.saldoFinal = OperacoesTipadas.subtrair(saldoInicial, amortizacao);
    }

    /**
     * Cria a parcela validando as invariantes universais.
     *
     * @param <T> subtipo monetário
     * @param numero número da parcela, a partir de {@code 1}
     * @param saldoInicial saldo devedor antes da parcela, {@code >= 0}
     * @param juros juros do período, {@code >= 0}
     * @param amortizacao amortização do principal, entre zero e {@code saldoInicial}
     * @return parcela imutável com prestação e saldo final calculados
     * @throws NullPointerException se algum valor for nulo
     * @throws IllegalArgumentException se alguma invariante for violada, as moedas divergirem ou a prestação exceder
     *     {@code 38} dígitos
     */
    public static <T extends Dinheiro> ParcelaAmortizacao<T> de(int numero, T saldoInicial, T juros, T amortizacao) {
        if (numero < 1) {
            throw new IllegalArgumentException("O número da parcela deve ser positivo.");
        }
        Objects.requireNonNull(saldoInicial, "O saldo inicial não pode ser nulo.");
        Objects.requireNonNull(juros, "Os juros não podem ser nulos.");
        Objects.requireNonNull(amortizacao, "A amortização não pode ser nula.");
        OperacoesTipadas.exigirMesmaMoeda(saldoInicial, juros);
        OperacoesTipadas.exigirMesmaMoeda(saldoInicial, amortizacao);
        if (saldoInicial.isNegativo()) {
            throw new IllegalArgumentException("O saldo inicial não pode ser negativo.");
        }
        if (juros.isNegativo()) {
            throw new IllegalArgumentException("Os juros não podem ser negativos.");
        }
        if (amortizacao.isNegativo() || amortizacao.valor.compareTo(saldoInicial.valor) > 0) {
            throw new IllegalArgumentException("A amortização deve estar entre zero e o saldo inicial.");
        }
        return new ParcelaAmortizacao<>(numero, saldoInicial, juros, amortizacao);
    }

    /**
     * Retorna o número da parcela.
     *
     * @return número, a partir de {@code 1}
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Retorna o saldo devedor antes da parcela.
     *
     * @return saldo inicial
     */
    public T getSaldoInicial() {
        return saldoInicial;
    }

    /**
     * Retorna os juros do período.
     *
     * @return juros
     */
    public T getJuros() {
        return juros;
    }

    /**
     * Retorna a amortização do principal.
     *
     * @return amortização
     */
    public T getAmortizacao() {
        return amortizacao;
    }

    /**
     * Retorna a prestação ({@code juros + amortizacao}), calculada na fábrica com a política do saldo inicial.
     *
     * @return prestação
     */
    public T getPrestacao() {
        return prestacao;
    }

    /**
     * Retorna o saldo após a parcela ({@code saldoInicial - amortizacao}), com a política do saldo inicial.
     *
     * @return saldo final
     */
    public T getSaldoFinal() {
        return saldoFinal;
    }

    /** Igualdade pelo número e pelos valores (sem a política de arredondamento). */
    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof ParcelaAmortizacao)) {
            return false;
        }
        ParcelaAmortizacao<?> p = (ParcelaAmortizacao<?>) outro;
        return numero == p.numero && saldoInicial.equals(p.saldoInicial) && juros.equals(p.juros)
                && amortizacao.equals(p.amortizacao);
    }

    /** {@inheritDoc} */
    @Override
    public int hashCode() {
        return Objects.hash(numero, saldoInicial, juros, amortizacao);
    }

    /**
     * Retorna a representação textual de todos os campos.
     *
     * @return texto canônico da parcela
     */
    @Override
    public String toString() {
        return "ParcelaAmortizacao[numero=" + numero + ", saldoInicial=" + saldoInicial + ", juros=" + juros
                + ", amortizacao=" + amortizacao + ", prestacao=" + prestacao + ", saldoFinal=" + saldoFinal + "]";
    }
}
