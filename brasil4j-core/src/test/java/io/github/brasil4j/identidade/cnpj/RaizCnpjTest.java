package io.github.brasil4j.identidade.cnpj;

import io.github.brasil4j.identidade.DocumentParser;
import io.github.brasil4j.identidade.DocumentParserContractTest;
import io.github.brasil4j.identidade.Rejection;
import io.github.brasil4j.identidade.RejectionReason;
import io.github.brasil4j.identidade.ValidationRule;
import io.github.brasil4j.identidade.ValidationResult;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static io.github.brasil4j.identidade.cnpj.CnpjValidationMode.ALPHANUMERIC;
import static io.github.brasil4j.identidade.cnpj.CnpjValidationMode.NUMERIC;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RaizCnpjTest {
    @Nested
    class Numerico extends DocumentParserContractTest<RaizCnpj> {
        @Override protected DocumentParser<RaizCnpj> parser() { return RaizCnpj.parser(NUMERIC); }
        @Override protected String validInput() { return "00012345"; }
        @Override protected String errorMessage() { return "Raiz de CNPJ inválida."; }
    }

    @Nested
    class Alfanumerico extends DocumentParserContractTest<RaizCnpj> {
        @Override protected DocumentParser<RaizCnpj> parser() { return RaizCnpj.parser(ALPHANUMERIC); }
        @Override protected String validInput() { return "12ABC345"; }
        @Override protected String errorMessage() { return "Raiz de CNPJ inválida."; }
    }

    @ParameterizedTest
    @ValueSource(strings = {"0001234", "000123456", "00012345678901", "12aBC345",
            "１２ＡＢＣ３４５", "001-2345", " 00012345", "00012345 "})
    void recusaApresentacaoDivergente(String entrada) {
        for (CnpjValidationMode mode : new CnpjValidationMode[] {NUMERIC, ALPHANUMERIC}) {
            ValidationResult<RaizCnpj> resultado = RaizCnpj.parser(mode).parse(entrada);
            assertEquals(RejectionReason.INVALID_FORMAT, resultado.getRejection().get().getReason());
            assertFalse(resultado.toString().contains(entrada));
            assertFalse(resultado.getRejection().get().toString().contains(entrada));
        }
    }

    @Test
    void modoEscolheAlfabetoSemMudarIdentidade() {
        RaizCnpj numerica = RaizCnpj.parser(NUMERIC).parseOrThrow("00012345");
        RaizCnpj alfanumerica = RaizCnpj.parser(ALPHANUMERIC).parseOrThrow("00012345");
        assertEquals("00012345", numerica.getCanonicalValue());
        assertEquals(numerica, alfanumerica);
        assertEquals(numerica.hashCode(), alfanumerica.hashCode());
        assertFalse(numerica.toString().contains("00012345"));
        assertEquals(RaizCnpj.parser(NUMERIC).parseOrThrow("00000000"),
                RaizCnpj.parser(ALPHANUMERIC).parseOrThrow("00000000"));
        assertEquals(RejectionReason.INVALID_FORMAT,
                RaizCnpj.parser(NUMERIC).parse("12ABC345").getRejection().get().getReason());
    }

    @ParameterizedTest
    @CsvSource({"12ABC34501DE35,12ABC345,ALPHANUMERIC", "04252011000110,04252011,NUMERIC"})
    void derivaDaInscricaoInterpretada(String cnpj, String raiz, CnpjValidationMode mode) {
        RaizCnpj derivada = RaizCnpj.from(Cnpj.parse(cnpj, mode));
        RaizCnpj interpretada = RaizCnpj.parser(mode).parseOrThrow(raiz);
        assertEquals(raiz, derivada.getCanonicalValue());
        assertEquals(interpretada, derivada);
        assertEquals(interpretada.hashCode(), derivada.hashCode());
    }

    @ParameterizedTest
    @EnumSource(value = CnpjValidationMode.class, names = {"NUMERIC", "ALPHANUMERIC"})
    void regraDoConsumidorSoRodaAposAForma(CnpjValidationMode mode) {
        AtomicInteger chamadas = new AtomicInteger();
        DocumentParser<RaizCnpj> parser = RaizCnpj.parser(mode).withRule(ValidationRule.of(raiz -> {
            chamadas.incrementAndGet();
            return raiz.getCanonicalValue().equals("00012345");
        }, Rejection.of(RejectionReason.POLICY)));
        String invalida = mode == NUMERIC ? "12ABC345" : "12aBC345";
        assertEquals(RejectionReason.INVALID_FORMAT, parser.parse(invalida).getRejection().get().getReason());
        assertEquals(0, chamadas.get());
        assertEquals("00012345", parser.parseOrThrow("00012345").getCanonicalValue());
        assertEquals(1, chamadas.get());
        assertEquals(Optional.of(Rejection.of(RejectionReason.POLICY)), parser.parse("00012346").getRejection());
        assertEquals(2, chamadas.get());
    }

    @Test
    void recusaModoDeFormatoDoCnpjCompleto() {
        assertEquals("Modo da raiz do CNPJ deve ser NUMERIC ou ALPHANUMERIC.",
                assertThrows(IllegalArgumentException.class,
                        () -> RaizCnpj.parser(CnpjValidationMode.FORMAT_ONLY)).getMessage());
    }

    @Test
    void derivaDoCnpjInterpretadoPeloPerfilDeFormato() {
        Cnpj cnpj = Cnpj.parse("12ABC34501DE00", CnpjValidationMode.FORMAT_ONLY);
        assertEquals(RaizCnpj.parser(ALPHANUMERIC).parseOrThrow("12ABC345"), RaizCnpj.from(cnpj));
    }

    @Test
    void recusaArgumentoNuloComMensagemFixa() {
        assertEquals("Modo da raiz do CNPJ obrigatório.",
                assertThrows(NullPointerException.class, () -> RaizCnpj.parser(null)).getMessage());
        assertEquals("CNPJ obrigatório.", assertThrows(NullPointerException.class, () -> RaizCnpj.from(null)).getMessage());
    }
}
