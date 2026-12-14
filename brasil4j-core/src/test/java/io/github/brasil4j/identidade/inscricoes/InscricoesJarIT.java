package io.github.brasil4j.identidade.inscricoes;

import io.github.brasil4j.identidade.RejectionReason;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InscricoesJarIT {

    @Test
    void consomeTiposDoJarEPreservaEspecie() {
        assertTrue(Cno.class.getProtectionDomain().getCodeSource().getLocation().getPath()
                .matches(".*brasil4j-core-[^/]+\\.jar"));
        assertTrue(Caepf.class.getProtectionDomain().getCodeSource().getLocation().getPath()
                .matches(".*brasil4j-core-[^/]+\\.jar"));
        assertTrue(Cei.class.getProtectionDomain().getCodeSource().getLocation().getPath()
                .matches(".*brasil4j-core-[^/]+\\.jar"));
        String numero = "001234567890";
        Cno cno = Cno.parser().parseOrThrow(numero);
        Cei cei = Cei.parser().parseOrThrow(numero);
        assertEquals(numero, cno.getCanonicalValue());
        assertEquals(numero, cei.getCanonicalValue());
        Caepf caepf = Caepf.parser().parseOrThrow("00012345678901");
        assertEquals("00012345678901", caepf.getCanonicalValue());
        assertNotEquals(cno, cei);
        assertEquals(cno.hashCode(), Cno.parser().parseOrThrow(numero).hashCode());
        assertFalse(cno.toString().contains(numero));
        assertFalse(cei.toString().contains(numero));
        assertFalse(caepf.toString().contains(caepf.getCanonicalValue()));
        assertEquals(RejectionReason.MISSING, Cno.parser().parse(null).getRejection().get().getReason());
        assertEquals(RejectionReason.INVALID_FORMAT, Cei.parser().parse(" ").getRejection().get().getReason());
        assertEquals(RejectionReason.POLICY, Caepf.parser().withPolicy(cadastro -> false)
                .parse("00012345678901").getRejection().get().getReason());
    }
}
