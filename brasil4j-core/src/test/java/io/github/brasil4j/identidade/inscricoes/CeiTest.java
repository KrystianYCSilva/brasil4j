package io.github.brasil4j.identidade.inscricoes;

import io.github.brasil4j.identidade.DocumentParser;
import io.github.brasil4j.identidade.DocumentParserContractTest;
import io.github.brasil4j.identidade.RejectionReason;
import io.github.brasil4j.identidade.ValidationResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CeiTest extends DocumentParserContractTest<Cei> {
    @Override protected DocumentParser<Cei> parser() { return Cei.parser(); }
    @Override protected String validInput() { return "009876543210"; }
    @Override protected String errorMessage() { return "CEI inválido."; }

    @Test
    void preservaZerosRepeticoesEIdentidade() {
        Cei valor = parser().parseOrThrow(validInput());
        Cei igual = parser().parseOrThrow(validInput());
        assertEquals(validInput(), valor.getCanonicalValue());
        assertEquals(valor, igual);
        assertEquals(valor.hashCode(), igual.hashCode());
        assertEquals("000000000000", parser().parseOrThrow("000000000000").getCanonicalValue());
        assertFalse(valor.toString().contains(validInput()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"00000000000", "0000000000000", "00987654321A", "00012345678901", " 009876543210", "009876543210 ", "00.9876543210", "００１２３４５６７８９０",
            "00123456789０"})
    void rejeitaLarguraOuAlfabetoDivergente(String entrada) {
        ValidationResult<Cei> resultado = parser().parse(entrada);
        assertEquals(RejectionReason.INVALID_FORMAT, resultado.getRejection().get().getReason());
        assertFalse(resultado.toString().contains(entrada));
        assertFalse(resultado.getRejection().get().toString().contains(entrada));
    }
}
