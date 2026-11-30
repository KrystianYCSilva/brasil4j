package io.github.brasil4j.financas;

/**
 * Convenções técnicas de contagem de dias por período da taxa (F-25, {@code CONVENCAO_TECNICA}): traduzem uma
 * contagem de dias <b>já apurada pelo consumidor</b> em {@link Prazo} relativo à periodicidade da taxa.
 *
 * <p>A biblioteca não conta dias: o calendário de dias úteis, os feriados e os ajustes de datas (por exemplo, as
 * regras de dia {@code 31} das convenções {@code 30/360}) pertencem ao consumidor.
 */
public enum ConvencaoDias {
    /** Mês comercial de {@code 30} dias (taxa mensal). */
    MES_COMERCIAL_30(30),

    /** Ano comercial de {@code 360} dias (taxa anual). */
    ANO_COMERCIAL_360(360),

    /** Ano civil de {@code 365} dias fixos, inclusive em ano bissexto ({@code 366} dias dão {@code 366/365}). */
    ANO_CIVIL_365(365),

    /** Ano de {@code 252} dias úteis (taxa anual), com os dias úteis contados pelo consumidor. */
    ANO_DIAS_UTEIS_252(252);

    private final int diasPorPeriodo;

    ConvencaoDias(int diasPorPeriodo) {
        this.diasPorPeriodo = diasPorPeriodo;
    }

    /**
     * Retorna a quantidade de dias de um período da taxa nesta convenção.
     *
     * @return dias por período ({@code 30}, {@code 360}, {@code 365} ou {@code 252})
     */
    public int getDiasPorPeriodo() {
        return diasPorPeriodo;
    }

    /**
     * Traduz {@code dias} em prazo: {@code Prazo.fracao(dias, getDiasPorPeriodo())}.
     *
     * @param dias contagem de dias já apurada, em {@code 0..1000000}
     * @return prazo na forma reduzida
     * @throws IllegalArgumentException se {@code dias} estiver fora do teto estrutural de {@link Prazo}
     */
    public Prazo emDias(long dias) {
        return Prazo.fracao(dias, diasPorPeriodo);
    }
}
