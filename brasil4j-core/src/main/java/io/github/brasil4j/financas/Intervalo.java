package io.github.brasil4j.financas;

import java.math.BigDecimal;

/** Intervalo fechado {@code [inferior, superior]} que contém, com rigor, um valor real (research D3). */
final class Intervalo {
    private final BigDecimal inferior;
    private final BigDecimal superior;

    Intervalo(BigDecimal inferior, BigDecimal superior) {
        this.inferior = inferior;
        this.superior = superior;
    }

    BigDecimal getInferior() {
        return inferior;
    }

    BigDecimal getSuperior() {
        return superior;
    }
}
