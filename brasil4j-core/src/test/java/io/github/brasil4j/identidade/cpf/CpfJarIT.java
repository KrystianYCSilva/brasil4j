package io.github.brasil4j.identidade.cpf;

import io.github.brasil4j.identidade.RejectionReason;
import io.github.brasil4j.identidade.ValidationResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Exercita também as fachadas legadas enquanto elas fizerem parte da API.
@SuppressWarnings("deprecation")
class CpfJarIT {
    @Test
    void consomeCpfDoJarPublicadoPeloReator() {
        assertTrue(Cpf.class.getProtectionDomain().getCodeSource().getLocation().getPath().endsWith(".jar"));
        assertEquals("***.***.***-**", Cpf.parse("280.012.389-39").toString());
        assertFalse(CpfValidator.isValid("28001238939", CpfValidationMode.NUMERIC));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "00000000000", "11111111111", "22222222222", "33333333333", "44444444444",
            "55555555555", "66666666666", "77777777777", "88888888888", "99999999999"
    })
    void separaOCalculoDoDvDaPoliticaDeDigitosRepetidos(String entrada) {
        assertEquals(entrada, Cpf.parser(CpfValidationMode.FORMAT_ONLY).parseOrThrow(entrada).getCanonicalValue());
        assertEquals(entrada, Cpf.parser(CpfValidationMode.NUMERIC).parseOrThrow(entrada).getCanonicalValue());
    }

    @Test
    void confereVetorDaEFinanceiraEPreservaPrivacidadeNaRejeicao() {
        assertEquals("28001238938", Cpf.parse("280.012.389-38", CpfValidationMode.NUMERIC).getCanonicalValue());
        assertFalse(Cpf.parser(CpfValidationMode.FORMAT_ONLY).isValid("2800123893"));
        String entrada = "280.012.389-39";
        ValidationResult<Cpf> resultado = Cpf.parser(CpfValidationMode.NUMERIC).parse(entrada);
        assertEquals(RejectionReason.INVALID_CHECK_DIGITS, resultado.getRejection().get().getReason());
        assertFalse(resultado.toString().contains(entrada));
        assertFalse(resultado.toString().contains("28001238939"));
    }
}
