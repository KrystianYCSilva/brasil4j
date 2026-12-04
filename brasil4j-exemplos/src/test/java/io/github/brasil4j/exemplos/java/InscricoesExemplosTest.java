package io.github.brasil4j.exemplos.java;

import io.github.brasil4j.identidade.Document;
import io.github.brasil4j.identidade.cnpj.Cnpj;
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode;
import io.github.brasil4j.identidade.cnpj.RaizCnpj;
import io.github.brasil4j.identidade.inscricoes.Caepf;
import io.github.brasil4j.identidade.inscricoes.Cno;
import io.github.brasil4j.identidade.inscricoes.Cei;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class InscricoesExemplosTest {
    @Test
    void escolheEspeciePeloCampoDaOrigem() {
        String numero = "001234567890";
        InscricaoDeclarada obra = new InscricaoDeclarada("CNO", numero);
        InscricaoDeclarada matricula = new InscricaoDeclarada("CEI", numero);
        InscricaoDeclarada semEspecie = new InscricaoDeclarada(null, numero);

        Document cno = obra.interpretar().get();
        Document cei = matricula.interpretar().get();
        assertEquals(Cno.class, cno.getClass());
        assertEquals(Cei.class, cei.getClass());
        assertEquals(numero, cno.getCanonicalValue());
        assertEquals(numero, cei.getCanonicalValue());
        assertNotEquals(cno, cei);
        assertFalse(semEspecie.interpretar().isPresent());
        assertEquals(numero, semEspecie.campoOriginal());
    }
    @Test
    void confereAtividadeEconomicaEAgrupaPorRaiz() {
        String campoCaepf = "00012345678901";
        assertEquals(campoCaepf, new InscricaoDeclarada("CAEPF", campoCaepf).interpretar().get().getCanonicalValue());

        Cnpj estabelecimento = Cnpj.parse("12ABC34501DE35", CnpjValidationMode.ALPHANUMERIC);
        RaizCnpj chave = RaizCnpj.from(estabelecimento);
        assertEquals(chave, RaizCnpj.parser(CnpjValidationMode.ALPHANUMERIC).parseOrThrow("12ABC345"));
        assertEquals("04252011", RaizCnpj.from(Cnpj.parse("04252011000110", CnpjValidationMode.NUMERIC))
                .getCanonicalValue());
    }

    private static final class InscricaoDeclarada {
        private final String especie;
        private final String campoOriginal;

        private InscricaoDeclarada(String especie, String campoOriginal) {
            this.especie = especie;
            this.campoOriginal = campoOriginal;
        }

        private String campoOriginal() {
            return campoOriginal;
        }

        private Optional<? extends Document> interpretar() {
            if ("CNO".equals(especie)) {
                return Cno.parser().parse(campoOriginal).getDocument();
            }
            if ("CEI".equals(especie)) {
                return Cei.parser().parse(campoOriginal).getDocument();
            }
            if ("CAEPF".equals(especie)) {
                return Caepf.parser().parse(campoOriginal).getDocument();
            }
            return Optional.empty();
        }
    }
}
