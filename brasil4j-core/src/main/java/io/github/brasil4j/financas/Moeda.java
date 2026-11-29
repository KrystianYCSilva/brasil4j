package io.github.brasil4j.financas;

import java.util.Currency;
import java.util.Objects;

/**
 * Descritor monetário composto por código identificador ASCII visível, quantidade de casas
 * decimais ({@code 0..18}) e símbolo textual.
 *
 * <p>Consumidores podem usar as constantes prontas ({@link #BRL}, {@link #USD}, {@link #EUR}),
 * códigos ISO 4217 via {@link #deIso(String, int)} ou implementar esta interface para unidades
 * customizadas. Valores monetários capturam um instantâneo imutável ao construir instâncias.
 *
 * <p><b>Igualdade:</b> é definida pela implementação. As implementações da biblioteca comparam
 * {@code (código, casas, símbolo)} em {@code equals} e {@code hashCode}; {@code toString} é o código. Quem precisa
 * de outra noção implementa a própria {@code Moeda}. A <b>compatibilidade aritmética</b> não usa
 * {@code equals}: {@code Dinheiro}, {@code TaxaCambio} e {@code TabelaProgressiva} comparam
 * {@code (código, casas)} (símbolo ignorado) via {@link #mesmaMoeda(Moeda, Moeda)}, inclusive em suas próprias
 * igualdade e {@code hashCode}.
 */
public interface Moeda {
    /** Real brasileiro ({@code BRL}, {@code 2} casas decimais, símbolo {@code R$}). */
    Moeda BRL = ValidacaoMoeda.criarConstanteInicial("BRL", "R$");

    /** Dólar americano ({@code USD}, {@code 2} casas decimais, símbolo {@code US$}). */
    Moeda USD = ValidacaoMoeda.criarConstanteInicial("USD", "US$");

    /** Euro ({@code EUR}, {@code 2} casas decimais, símbolo {@code €}). */
    Moeda EUR = ValidacaoMoeda.criarConstanteInicial("EUR", "€");

    /**
     * Retorna o código identificador ASCII visível ({@code 1..16} caracteres, sem espaços).
     *
     * @return código da moeda
     */
    String getCodigo();

    /**
     * Retorna a quantidade de casas decimais da moeda ({@code 0..18}).
     *
     * @return quantidade de casas decimais
     */
    int getCasasDecimais();

    /**
     * Retorna o símbolo textual da moeda ({@code 1..16} caracteres, sem controle ou formatação invisível).
     * Por padrão devolve {@link #getCodigo()}.
     *
     * @return símbolo da moeda
     */
    default String getSimbolo() {
        return getCodigo();
    }

    /**
     * Cria ou recupera uma moeda com código no formato ISO 4217 ({@code [A-Z]{3}}), com símbolo igual ao código
     * (ou a constante canônica para {@code BRL/2}, {@code USD/2} e {@code EUR/2}). A biblioteca confere apenas
     * o formato do código e as casas; não embute a lista oficial de moedas.
     *
     * @param codigo código de três letras maiúsculas ASCII ({@code [A-Z]{3}})
     * @param casasDecimais quantidade de casas decimais ({@code 0..18})
     * @return instância imutável de moeda
     * @throws NullPointerException se {@code codigo} for nulo
     * @throws IllegalArgumentException se o código for inválido ou as casas estiverem fora de {@code 0..18}
     */
    static Moeda deIso(String codigo, int casasDecimais) {
        return ValidacaoMoeda.criarIso(codigo, casasDecimais);
    }

    /**
     * Cria uma moeda imutável com código, casas decimais e símbolo explícitos, validando o símbolo com
     * {@link LimitesMonetarios#REGRA_SIMBOLO_PADRAO} (repertório explícito, igual em JDK 8 e 21).
     *
     * @param codigo código ASCII visível ({@code 1..16} caracteres, sem espaços)
     * @param casasDecimais quantidade de casas decimais ({@code 0..18})
     * @param simbolo símbolo textual ({@code 1..16} unidades UTF-16 dentro do repertório padrão)
     * @return instância imutável de moeda
     * @throws NullPointerException se {@code codigo} ou {@code simbolo} for nulo
     * @throws IllegalArgumentException se algum argumento violar os limites ou o símbolo sair do repertório
     */
    static Moeda de(String codigo, int casasDecimais, String simbolo) {
        return ValidacaoMoeda.criarGeral(codigo, casasDecimais, simbolo);
    }

    /**
     * Cria uma moeda imutável com uma regra de símbolo do consumidor no lugar do repertório padrão. As
     * invariantes de representação (símbolo de {@code 1..16} unidades UTF-16, sem substituto isolado) valem
     * antes da regra, que só decide o conteúdo. A regra é aplicada apenas na criação.
     *
     * @param codigo código ASCII visível ({@code 1..16} caracteres, sem espaços)
     * @param casasDecimais quantidade de casas decimais ({@code 0..18})
     * @param simbolo símbolo textual ({@code 1..16} unidades UTF-16)
     * @param regraSimbolo regra que aceita ou rejeita o conteúdo do símbolo
     * @return instância imutável de moeda
     * @throws NullPointerException se {@code codigo}, {@code simbolo} ou {@code regraSimbolo} for nulo
     * @throws IllegalArgumentException se algum argumento violar os limites ou se a regra rejeitar o símbolo
     *     (a mensagem da regra é usada como está)
     */
    static Moeda de(String codigo, int casasDecimais, String simbolo, RegraDominio<String> regraSimbolo) {
        return ValidacaoMoeda.criarGeral(codigo, casasDecimais, simbolo, regraSimbolo);
    }

    /**
     * Adapta uma instância {@link Currency} do JDK fixando explicitamente as casas decimais. O símbolo é
     * determinístico e não depende de {@link java.util.Locale} nem da versão do JDK: as constantes canônicas
     * para {@code BRL/2}, {@code USD/2} e {@code EUR/2} e o próprio código nos demais casos. A paridade vale
     * para uma {@link Currency} já construída; {@code Currency.getInstance} depende do catálogo do JDK do
     * chamador.
     *
     * @param currency instância não nula de {@link Currency}
     * @param casasDecimais quantidade de casas decimais ({@code 0..18})
     * @return instância imutável de moeda
     * @throws NullPointerException se {@code currency} for nula
     * @throws IllegalArgumentException se as casas estiverem fora de {@code 0..18}
     */
    static Moeda deJdk(Currency currency, int casasDecimais) {
        Objects.requireNonNull(currency, "A moeda do JDK não pode ser nula.");
        return ValidacaoMoeda.criarIso(currency.getCurrencyCode(), casasDecimais);
    }

    /**
     * Confere se duas referências representam a mesma moeda contábil pelo par
     * {@code (codigo, casasDecimais)}, sem considerar o símbolo e devolvendo {@code false}
     * para referências nulas ou com código/casas inválidos.
     *
     * @param a primeira moeda (pode ser nula)
     * @param b segunda moeda (pode ser nula)
     * @return {@code true} se ambas tiverem código ASCII válido idêntico e mesmas casas ({@code 0..18}); {@code false} caso contrário
     */
    static boolean mesmaMoeda(Moeda a, Moeda b) {
        return ValidacaoMoeda.mesmaMoeda(a, b);
    }
}
