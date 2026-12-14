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

class CaepfTest extends DocumentParserContractTest<Caepf> {
    @Override protected DocumentParser<Caepf> parser() { return Caepf.parser(); }
    @Override protected String validInput() { return "00012345678901"; }
    @Override protected String errorMessage() { return "CAEPF inválido."; }

    @Test
    void preservaZerosRepeticoesEIdentidade() {
        Caepf valor = parser().parseOrThrow(validInput());
        Caepf igual = parser().parseOrThrow(validInput());
        assertEquals(validInput(), valor.getCanonicalValue());
        assertEquals(valor, igual);
        assertEquals(valor.hashCode(), igual.hashCode());
        assertEquals("00000000000000", parser().parseOrThrow("00000000000000").getCanonicalValue());
        assertFalse(valor.toString().contains(validInput()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0000000000000", "000000000000000", "0001234567890A", "001234567890", " 00012345678901", "00012345678901 ", "00.012345678901", "０００１２３４５６７８９０１",
            "0001234567890１"})
    void rejeitaLarguraOuAlfabetoDivergente(String entrada) {
        ValidationResult<Caepf> resultado = parser().parse(entrada);
        assertEquals(RejectionReason.INVALID_FORMAT, resultado.getRejection().get().getReason());
        assertFalse(resultado.toString().contains(entrada));
        assertFalse(resultado.getRejection().get().toString().contains(entrada));
    }
}
