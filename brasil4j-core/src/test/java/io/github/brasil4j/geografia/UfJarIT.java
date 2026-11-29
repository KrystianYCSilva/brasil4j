package io.github.brasil4j.geografia;

import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UfJarIT {
    @Test
    void resolveSiglaExataPeloJarEmpacotado() {
        assertTrue(Uf.class.getProtectionDomain().getCodeSource().getLocation().getPath().endsWith(".jar"));
        assertEquals(Optional.of(Uf.SP), Uf.fromSigla("SP"));
        assertEquals(Optional.of(Uf.DF), Uf.fromSigla("DF"));
        assertEquals(Optional.empty(), Uf.fromSigla("sp"));
        assertEquals(Optional.empty(), Uf.fromSigla(null));
    }
}
