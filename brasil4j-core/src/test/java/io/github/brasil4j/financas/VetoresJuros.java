package io.github.brasil4j.financas;

/**
 * Vetores congelados da Spec 013 (T008), rastreáveis a {@code docs/fontes.md} F-25 (juros e equivalência) e F-26
 * (Price e SAC). Recalculados de forma independente por protótipo de arredondamento correto (research D3, D16) com
 * saída idêntica em JDK 1.8.0_512 e 21.0.13.1. Contexto {@code DECIMAL128} ({@code HALF_EVEN}) salvo indicação.
 */
final class VetoresJuros {

    // F-25 · fatores compostos (research D3)
    static final String FATOR_1PCT_12 = "1.126825030131969720661201";
    static final String FATOR_1PCT_3_2 = "1.015037437733209917292145756188717";
    static final String FATOR_1PCT_3_2_CEILING = "1.015037437733209917292145756188718";
    static final String FATOR_12PCT_1_12 = "1.009488792934582974126355069193494";
    static final String FATOR_1PCT_12_P24_FLOOR = "1.12682503013196972066120";
    static final String FATOR_1PCT_12_P24_CEILING = "1.12682503013196972066121";

    // F-25 · taxas equivalentes no formato Percentual (research D4, D9)
    static final String TAXA_12PCT_1_12 = "0.009488792934582974126355069193493956";
    static final String TAXA_1PCT_12 = "0.126825030131969720661201";
    static final String TAXA_1PCT_3_2 = "0.01503743773320991729214575618871719";
    static final String TAXA_1PCT_3_2_CEILING = "0.0150374377332099172921457561887172";
    static final String TAXA_1365PCT_1_252 = "0.0005078803732618577986939783524132244";
    static final String IDA_E_VOLTA_1365PCT_252 = "1.136500000000000000000000000000000013618";
    static final String TAXA_12PCT_90_360 = "0.02873734472208028042542138437061005";
    static final String TAXA_12PCT_1_360 = "0.0003148514589497289392119267356096346";
    static final String TAXA_12PCT_30_365 = "0.00935820316541351051435634632631843";
    static final String TAXA_12PCT_1_365 = "0.0003105377556553767443007867263479983";
    static final String TAXA_12PCT_366_365 = "0.1203478022863340219536168811335098";
    static final String TAXA_1E40_1_1000 = "1.000000000000000000000000000000000E-43";

    // F-25 · juros simples (research D5, D9)
    static final String TAXA_PROPORCIONAL_1PCT_1_3 = "0.003333333333333333333333333333333333";
    static final String FATOR_SIMPLES_12PCT_30_365 = "1.009863013698630136986301369863014";

    // F-25 · série (research D6)
    static final String FATOR_SERIE_1_2_3 = "1.061106";

    // F-26 · Price R$ 1000.00, 1%, 12 (research D7)
    static final String[] PRICE_JUROS_HALF_EVEN = {
        "10.00", "9.21", "8.42", "7.61", "6.80", "5.98", "5.15", "4.31", "3.47", "2.61", "1.75", "0.88"
    };
    static final String[] PRICE_AMORTIZACOES_HALF_EVEN = {
        "78.85", "79.64", "80.43", "81.24", "82.05", "82.87", "83.70", "84.54", "85.38", "86.24", "87.10", "87.96"
    };

    // F-26 · SAC R$ 1000.00, 1%, 12 (research D8)
    static final String[] SAC_JUROS = {
        "10.00", "9.17", "8.33", "7.50", "6.67", "5.83", "5.00", "4.17", "3.33", "2.50", "1.67", "0.83"
    };

    private VetoresJuros() {
    }
}
