package io.github.brasil4j.geografia;

import java.util.Locale;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Regressão com a localidade padrão turca (TQ-11): a normalização de nome usa {@code Locale.ROOT} e não deve
 * confundir {@code i} com {@code İ}/{@code ı}. A localidade é restaurada em {@code finally} e o recurso
 * {@code LOCALE} é travado para não interferir em testes paralelos.
 */
@ResourceLock(Resources.LOCALE)
class UfTurcoTest {

    private static <T> T comLocalePadraoTurco(java.util.function.Supplier<T> acao) {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("tr", "TR"));
            return acao.get();
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void buscaPorNomeIndependeDaLocalidadePadraoTurca() {
        assertEquals(Optional.of(Uf.PI), comLocalePadraoTurco(() -> Uf.fromName("Piau\u00ED")));
        assertEquals(Optional.of(Uf.PI), comLocalePadraoTurco(() -> Uf.fromName("PIAUI")));
        assertEquals(Optional.of(Uf.PA), comLocalePadraoTurco(() -> Uf.fromName("par\u00E1")));
        assertEquals(Optional.of(Uf.SP), comLocalePadraoTurco(() -> Uf.fromName("S\u00C3O PAULO")));
        assertEquals(Optional.of(Uf.SP), comLocalePadraoTurco(() -> Uf.fromName("s\u00E3o paulo")));
    }

    @Test
    void buscaPorSiglaContinuaExataComLocalePadraoTurco() {
        assertEquals(Optional.of(Uf.PI), comLocalePadraoTurco(() -> Uf.fromSigla("PI")));
        assertEquals(Optional.empty(), comLocalePadraoTurco(() -> Uf.fromSigla("pi")));
    }
}
