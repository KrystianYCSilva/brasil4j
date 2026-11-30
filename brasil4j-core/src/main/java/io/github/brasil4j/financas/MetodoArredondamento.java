package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Política determinística de arredondamento decimal para valores monetários.
 *
 * <p>Políticas customizadas fornecidas pelo consumidor devem devolver uma instância padrão de
 * {@link BigDecimal} não nula com {@code scale() == casasDecimais} igual a um dos dois vizinhos
 * imediatos ({@link RoundingMode#FLOOR} ou {@link RoundingMode#CEILING}) do valor recebido.
 * Em divisões terminantes, o núcleo entrega o quociente decimal exato; em divisões não
 * terminantes, entrega um valor intermediário com 34 casas adicionais além de {@code casasDecimais}
 * mais um dígito <i>sticky</i> assinado.
 *
 * <p><b>Restrição de política customizada:</b> o resultado final tem no máximo {@code 38} dígitos, a política
 * é chamada uma vez por operação e deve ser determinística e sem estado mutável. Em divisão não terminante o
 * valor recebido é o quociente truncado com {@code 34} casas extras além de {@code casasDecimais}, acrescido do
 * dígito <i>sticky</i> que preserva o sinal e a não exatidão.
 */
@FunctionalInterface
public interface MetodoArredondamento {
    /**
     * Desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14 em {@code docs/fontes.md}):
     * empate exato em {@code 5} arredonda para o algarismo par mais próximo ({@link RoundingMode#HALF_EVEN}
     * sobre decimais exatos). O identificador é mantido por compatibilidade de nomes e não certifica
     * conformidade com a norma.
     */
    MetodoArredondamento ABNT_NBR_5891 = ModoArredondamentoPadrao.ABNT_NBR_5891;

    /** Arredondamento comercial/financeiro: empate em {@code 5} afasta de zero ({@link RoundingMode#HALF_UP}). */
    MetodoArredondamento FINANCEIRO = ModoArredondamentoPadrao.FINANCEIRO;

    /** Truncamento das casas excedentes em direção a zero ({@link RoundingMode#DOWN}). */
    MetodoArredondamento TRUNCAMENTO = ModoArredondamentoPadrao.TRUNCAMENTO;

    /** Arredondamento afastando de zero para qualquer fração não nula ({@link RoundingMode#UP}). */
    MetodoArredondamento PARA_CIMA = ModoArredondamentoPadrao.PARA_CIMA;

    /** Arredondamento em direção ao infinito positivo ({@link RoundingMode#CEILING}). */
    MetodoArredondamento TETO = ModoArredondamentoPadrao.TETO;

    /** Arredondamento em direção ao infinito negativo ({@link RoundingMode#FLOOR}). */
    MetodoArredondamento PISO = ModoArredondamentoPadrao.PISO;

    /**
     * Escalona {@code valor} para {@code casasDecimais}, devolvendo um dos vizinhos imediatos na escala alvo.
     *
     * @param valor instância padrão não nula de {@link BigDecimal}
     * @param casasDecimais quantidade de casas decimais alvo ({@code 0..18})
     * @return valor arredondado com {@code scale() == casasDecimais}
     * @throws NullPointerException se {@code valor} for nulo
     * @throws IllegalArgumentException se {@code valor} for subclasse não confiável ou estiver fora dos limites, ou se {@code casasDecimais} estiver fora de {@code 0..18}
     */
    BigDecimal arredondar(BigDecimal valor, int casasDecimais);

    /**
     * Obtém a política equivalente a um {@link RoundingMode} do JDK, exceto {@link RoundingMode#UNNECESSARY}.
     *
     * @param modo modo do JDK não nulo e diferente de {@code UNNECESSARY}
     * @return política correspondente de arredondamento
     * @throws NullPointerException se {@code modo} for nulo
     * @throws IllegalArgumentException se {@code modo} for {@code UNNECESSARY}
     */
    static MetodoArredondamento deModoJdk(RoundingMode modo) {
        Objects.requireNonNull(modo, "O modo de arredondamento não pode ser nulo.");
        switch (modo) {
            case HALF_EVEN:
                return ABNT_NBR_5891;
            case HALF_UP:
                return FINANCEIRO;
            case DOWN:
                return TRUNCAMENTO;
            case UP:
                return PARA_CIMA;
            case CEILING:
                return TETO;
            case FLOOR:
                return PISO;
            case HALF_DOWN:
                return ModoArredondamentoPadrao.MEIO_PARA_BAIXO;
            case UNNECESSARY:
            default:
                throw new IllegalArgumentException("RoundingMode.UNNECESSARY não define política de arredondamento.");
        }
    }
}
