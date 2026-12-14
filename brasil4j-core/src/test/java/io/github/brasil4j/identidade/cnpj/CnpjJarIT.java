package io.github.brasil4j.identidade.cnpj;

import io.github.brasil4j.identidade.RejectionReason;
import io.github.brasil4j.identidade.ValidationResult;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Exercita também as fachadas legadas enquanto elas fizerem parte da API.
@SuppressWarnings("deprecation")
class CnpjJarIT {
    @ParameterizedTest
    @CsvFileSource(resources = {"/cnpj-c1.csv", "/cnpj-rfb-ascii.csv"}, nullValues = "<null>", ignoreLeadingAndTrailingWhitespace = false)
    void executaVetoresDeCnpjPeloJarDoNucleo(String entrada, String canonico) {
        assertTrue(Cnpj.class.getProtectionDomain().getCodeSource().getLocation().getPath().endsWith(".jar"));
        assertEquals(canonico != null, CnpjValidator.isValid(entrada));
        if (canonico == null) {
            assertThrows(IllegalArgumentException.class, () -> Cnpj.parse(entrada));
        } else {
            assertEquals(canonico, Cnpj.parse(entrada).getCanonicalValue());
        }
    }

    @ParameterizedTest
    @CsvSource({
            "11222333000181,11222333000191,11222333000182,NUMERIC",
            "12ABC34501DE35,12ABC34501DE45,12ABC34501DE36,ALPHANUMERIC"
    })
    void confereCadaDigitoEPreservaOTextoCanonico(
            String canonico, String primeiroInvalido, String segundoInvalido, CnpjValidationMode modo) {
        Cnpj valido = Cnpj.parse(canonico, modo);
        assertEquals(canonico, valido.toString());
        assertTrue(Cnpj.parser(CnpjValidationMode.ALPHANUMERIC).isValid(canonico));

        for (String invalido : new String[] {primeiroInvalido, segundoInvalido}) {
            assertTrue(Cnpj.parser(CnpjValidationMode.FORMAT_ONLY).isValid(invalido));
            String comMascara = Cnpj.parse(invalido, CnpjValidationMode.FORMAT_ONLY).applyMask();
            ValidationResult<Cnpj> rejeitado = Cnpj.parser(modo).parse(comMascara);
            assertEquals(RejectionReason.INVALID_CHECK_DIGITS, rejeitado.getRejection().get().getReason());
            assertFalse(rejeitado.toString().contains(invalido));
            assertFalse(rejeitado.toString().contains(comMascara));
        }
    }
}
