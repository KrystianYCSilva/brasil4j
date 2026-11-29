package io.github.brasil4j.financas;

import java.util.Optional;

/** Instância única da regra que aceita tudo, fora da interface pública para não expor um campo (JA-4). */
final class RegrasAceitaTudo {
    static final RegraDominio<Object> INSTANCIA = valor -> Optional.empty();

    private RegrasAceitaTudo() {
    }
}
