package io.github.brasil4j.identidade.cnpj;

import io.github.brasil4j.identidade.RejectionReason;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RaizCnpjJarIT {

    @Test
    void consomeJarComOsDoisModosEAConversao() {
        assertTrue(RaizCnpj.class.getProtectionDomain().getCodeSource().getLocation().getPath()
                .matches(".*brasil4j-core-[^/]+\\.jar"));
        assertTrue(Cnpj.class.getProtectionDomain().getCodeSource().getLocation().getPath()
                .matches(".*brasil4j-core-[^/]+\\.jar"));
        String raiz = "12ABC345";
        RaizCnpj valor = RaizCnpj.from(Cnpj.parse("12ABC34501DE35", CnpjValidationMode.ALPHANUMERIC));
        assertEquals(raiz, valor.getCanonicalValue());
        assertEquals(valor, RaizCnpj.parser(CnpjValidationMode.ALPHANUMERIC).parseOrThrow(raiz));
        assertEquals("04252011", RaizCnpj.from(Cnpj.parse("04252011000110", CnpjValidationMode.NUMERIC))
                .getCanonicalValue());
        assertFalse(valor.toString().contains(raiz));
        assertEquals(RejectionReason.MISSING, RaizCnpj.parser(CnpjValidationMode.NUMERIC)
                .parse(null).getRejection().get().getReason());
        assertEquals(RejectionReason.INVALID_FORMAT, RaizCnpj.parser(CnpjValidationMode.NUMERIC)
                .parse(" ").getRejection().get().getReason());
        assertThrows(IllegalArgumentException.class, () -> RaizCnpj.parser(CnpjValidationMode.FORMAT_ONLY));
        assertEquals(RejectionReason.INVALID_FORMAT, RaizCnpj.parser(CnpjValidationMode.NUMERIC)
                .parse(raiz).getRejection().get().getReason());
        assertEquals(RejectionReason.POLICY, RaizCnpj.parser(CnpjValidationMode.ALPHANUMERIC)
                .withPolicy(documento -> false).parse(raiz).getRejection().get().getReason());
    }
}
