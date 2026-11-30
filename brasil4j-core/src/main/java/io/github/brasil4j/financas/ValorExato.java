package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Valor real positivo conhecido por envoltórias rigorosas e por comparação exata, base do arredondamento correto
 * (research D3, D6).
 */
interface ValorExato {

    /**
     * Envoltória rigorosa em {@code digitos} dígitos de trabalho.
     *
     * @return o intervalo que contém o valor, ou vazio quando a envoltória não pôde ser verificada nessa precisão
     */
    Optional<Intervalo> envoltoria(int digitos);

    /** Sinal exato de {@code valor - c}: {@code -1}, {@code 0} ou {@code 1}. */
    int compararCom(BigDecimal c);
}
