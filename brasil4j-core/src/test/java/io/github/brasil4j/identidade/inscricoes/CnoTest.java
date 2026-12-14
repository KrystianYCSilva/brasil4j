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

class CnoTest extends DocumentParserContractTest<Cno> {
    @Override protected DocumentParser<Cno> parser() { return Cno.parser(); }
    @Override protected String validInput() { return "001234567890"; }
    @Override protected String errorMessage() { return "CNO inválido."; }

    @Test
    void preservaZerosRepeticoesEIdentidade() {
        Cno valor = parser().parseOrThrow(validInput());
        Cno igual = parser().parseOrThrow(validInput());
        assertEquals(validInput(), valor.getCanonicalValue());
        assertEquals(valor, igual);
        assertEquals(valor.hashCode(), igual.hashCode());
        assertEquals("000000000000", parser().parseOrThrow("000000000000").getCanonicalValue());
        assertFalse(valor.toString().contains(validInput()));
    }

    @Test
    void especieFazParteDaIdentidade() {
        assertFalse(parser().parseOrThrow(validInput()).equals(Cei.parser().parseOrThrow(validInput())));
    }

    @ParameterizedTest
    @ValueSource(strings = {"00000000000", "0000000000000", "00123456789A", "00012345678901", " 001234567890", "001234567890 ", "00.1234567890", "００１２３４５６７８９０",
            "00123456789０"})
    void rejeitaLarguraOuAlfabetoDivergente(String entrada) {
        ValidationResult<Cno> resultado = parser().parse(entrada);
        assertEquals(RejectionReason.INVALID_FORMAT, resultado.getRejection().get().getReason());
        assertFalse(resultado.toString().contains(entrada));
        assertFalse(resultado.getRejection().get().toString().contains(entrada));
    }
}
