package io.github.brasil4j.financas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/** Spec 013, T011: {@link ConvencaoDias} só traduz uma contagem de dias já apurada em {@link Prazo} (F-25). */
class ConvencaoDiasTest {

    @ParameterizedTest(name = "{0} {1} dias -> {3}")
    @CsvSource({
        "MES_COMERCIAL_30, 45, 30, 3/2",
        "MES_COMERCIAL_30, 30, 30, 1",
        "ANO_COMERCIAL_360, 90, 360, 1/4",
        "ANO_COMERCIAL_360, 1, 360, 1/360",
        "ANO_CIVIL_365, 30, 365, 6/73",
        "ANO_CIVIL_365, 366, 365, 366/365",
        "ANO_DIAS_UTEIS_252, 1, 252, 1/252",
        "ANO_DIAS_UTEIS_252, 504, 252, 2",
        "ANO_CIVIL_365, 0, 365, 0",
    })
    void traduzDiasEmPrazoRelativoAoPeriodoDaTaxa(ConvencaoDias convencao, long dias, int base, String prazo) {
        assertEquals(base, convencao.getDiasPorPeriodo());
        assertEquals(prazo, convencao.emDias(dias).toString());
        assertEquals(Prazo.fracao(dias, base), convencao.emDias(dias));
    }

    @Test
    void rejeitaDiasForaDoTetoComAMensagemDePrazo() {
        String teto = "O prazo deve ter numerador entre 0 e 1000000 e denominador entre 1 e 100000.";
        assertEquals(teto, assertThrowsExactly(IllegalArgumentException.class,
                () -> ConvencaoDias.ANO_CIVIL_365.emDias(-1)).getMessage());
        assertEquals(teto, assertThrowsExactly(IllegalArgumentException.class,
                () -> ConvencaoDias.MES_COMERCIAL_30.emDias(1_000_001)).getMessage());
        assertEquals("200000/73", ConvencaoDias.ANO_CIVIL_365.emDias(1_000_000).toString());
    }

    @Test
    void ordemEConstantesPublicadas() {
        assertEquals("[MES_COMERCIAL_30, ANO_COMERCIAL_360, ANO_CIVIL_365, ANO_DIAS_UTEIS_252]",
                java.util.Arrays.toString(ConvencaoDias.values()));
    }
}
