package io.github.brasil4j.identidade.inscricoes;

import io.github.brasil4j.identidade.Document;
import io.github.brasil4j.identidade.DocumentParser;
import io.github.brasil4j.identidade.RejectionReason;
import io.github.brasil4j.identidade.ValidationResult;
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode;
import io.github.brasil4j.identidade.cnpj.RaizCnpj;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VetoresInscricoesTest {
    @ParameterizedTest
    @CsvFileSource(resources = "/018-inscricoes-cadastrais/vetores.csv", delimiter = ';', numLinesToSkip = 1)
    void reproduzVetoresFixados(String tipo, String perfil, String entrada, String esperado) {
        ValidationResult<? extends Document> resultado = parser(tipo, perfil).parse(entrada);
        if ("INVALID_FORMAT".equals(esperado)) {
            assertEquals(RejectionReason.INVALID_FORMAT, resultado.getRejection().get().getReason());
        } else {
            assertEquals(esperado, resultado.getDocument().get().getCanonicalValue());
        }
    }

    private static DocumentParser<? extends Document> parser(String tipo, String perfil) {
        switch (tipo) {
            case "CNO":
                return Cno.parser();
            case "CAEPF":
                return Caepf.parser();
            case "CEI":
                return Cei.parser();
            case "RAIZ":
                return RaizCnpj.parser(CnpjValidationMode.valueOf(perfil));
            default:
                throw new AssertionError("Espécie de inscrição desconhecida no vetor.");
        }
    }
}
