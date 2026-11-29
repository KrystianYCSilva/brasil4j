package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Caracterização (TQ-2) dos cinco caminhos de despacho de arredondamento de {@code AritmeticaMonetaria}
 * (Spec 015, T008/T049): cada política padrão e a política customizada pelos caminhos intermediário, de
 * fator, seguro, de multiplicação decimal e de divisão, sempre pela API pública.
 */
class ArredondamentoCaracterizacaoTest {

    private static final BigDecimal VALOR_MEIO = new BigDecimal("2.345");
    private static final BigDecimal VALOR_MEIO_NEGATIVO = new BigDecimal("-2.345");

    private static MetodoArredondamento politica(String nome) {
        switch (nome) {
            case "ABNT_NBR_5891":
                return MetodoArredondamento.ABNT_NBR_5891;
            case "FINANCEIRO":
                return MetodoArredondamento.FINANCEIRO;
            case "TRUNCAMENTO":
                return MetodoArredondamento.TRUNCAMENTO;
            case "PARA_CIMA":
                return MetodoArredondamento.PARA_CIMA;
            case "TETO":
                return MetodoArredondamento.TETO;
            case "PISO":
                return MetodoArredondamento.PISO;
            case "MEIO_PARA_BAIXO":
                return MetodoArredondamento.fromRoundingMode(RoundingMode.HALF_DOWN);
            default:
                throw new IllegalArgumentException(nome);
        }
    }

    private static final String VETORES =
            "ABNT_NBR_5891|2.34|-2.34\n"
                    + "FINANCEIRO|2.35|-2.35\n"
                    + "TRUNCAMENTO|2.34|-2.34\n"
                    + "PARA_CIMA|2.35|-2.35\n"
                    + "TETO|2.35|-2.34\n"
                    + "PISO|2.34|-2.35\n"
                    + "MEIO_PARA_BAIXO|2.34|-2.34";

    @ParameterizedTest(name = "{0}: {1} / {2}")
    @CsvSource(delimiter = '|', textBlock = VETORES)
    void caminhoSeguroDeArredondamentoDeEntrada(String nome, String positivo, String negativo) {
        assertEquals(positivo, Real.de(VALOR_MEIO, politica(nome)).getValor().toPlainString());
        assertEquals(negativo, Real.de(VALOR_MEIO_NEGATIVO, politica(nome)).getValor().toPlainString());
        assertEquals(positivo, Real.de("2.345", politica(nome)).getValor().toPlainString());
    }

    @ParameterizedTest(name = "{0}: {1} / {2}")
    @CsvSource(delimiter = '|', textBlock = VETORES)
    void caminhoIntermediarioDaCalculadoraFinanceira(String nome, String positivo, String negativo) {
        assertEquals(
                positivo,
                CalculadoraFinanceira.emReais(politica(nome), mc -> VALOR_MEIO).getValor().toPlainString());
        assertEquals(
                negativo,
                CalculadoraFinanceira.emReais(politica(nome), mc -> VALOR_MEIO_NEGATIVO)
                        .getValor()
                        .toPlainString());
    }

    @ParameterizedTest(name = "{0}: {1} / {2}")
    @CsvSource(delimiter = '|', textBlock = VETORES)
    void caminhoDeFatorDoPercentual(String nome, String positivo, String negativo) {
        Percentual dezPorCento = Percentual.de("10");
        assertEquals(
                positivo,
                dezPorCento.aplicarSobre(Real.de("23.45"), politica(nome)).getValor().toPlainString());
        assertEquals(
                negativo,
                dezPorCento.aplicarSobre(Real.de("-23.45"), politica(nome)).getValor().toPlainString());
    }

    @ParameterizedTest(name = "{0}: {1} / {2}")
    @CsvSource(delimiter = '|', textBlock = VETORES)
    void caminhoDeMultiplicacaoDecimalEDeCambioDireto(String nome, String positivo, String negativo) {
        assertEquals(
                positivo,
                Real.de("0.50").multiplicar(new BigDecimal("4.69"), politica(nome)).getValor().toPlainString());
        assertEquals(
                negativo,
                Real.de("-0.50").multiplicar(new BigDecimal("4.69"), politica(nome)).getValor().toPlainString());
        TaxaCambio meio = TaxaCambio.umDolarEmReais("0.5");
        assertEquals(
                positivo,
                Dolar.de("4.69").paraReal(meio, politica(nome)).getValor().toPlainString());
        assertEquals(
                negativo,
                Dolar.de("-4.69").paraReal(meio, politica(nome)).getValor().toPlainString());
    }

    @ParameterizedTest(name = "{0}: {1} / {2}")
    @CsvSource(delimiter = '|', textBlock = VETORES)
    void caminhoDeDivisaoEDeCambioInvertido(String nome, String positivo, String negativo) {
        assertEquals(positivo, Real.de("4.69").dividir(2, politica(nome)).getValor().toPlainString());
        assertEquals(negativo, Real.de("-4.69").dividir(2, politica(nome)).getValor().toPlainString());
        TaxaCambio invertida = TaxaCambio.umDolarEmReais("2");
        assertEquals(
                positivo,
                Real.de("4.69").converter(invertida.inverter(), politica(nome)).getValor().toPlainString());
        assertEquals(
                negativo,
                Real.de("-4.69").converter(invertida.inverter(), politica(nome)).getValor().toPlainString());
    }

    @Test
    void politicaCustomizadaVizinhaEhAceitaPorTodosOsCaminhos() {
        MetodoArredondamento piso = (valor, casas) -> valor.setScale(casas, RoundingMode.FLOOR);
        MetodoArredondamento teto = (valor, casas) -> valor.setScale(casas, RoundingMode.CEILING);

        assertEquals("2.34", Real.de(VALOR_MEIO, piso).getValor().toPlainString());
        assertEquals("2.35", Real.de(VALOR_MEIO, teto).getValor().toPlainString());
        assertEquals("-2.35", Real.de(VALOR_MEIO_NEGATIVO, piso).getValor().toPlainString());
        assertEquals("-2.34", Real.de(VALOR_MEIO_NEGATIVO, teto).getValor().toPlainString());
        assertEquals("2.34", CalculadoraFinanceira.emReais(piso, mc -> VALOR_MEIO).getValor().toPlainString());
        assertEquals(
                "2.35",
                Percentual.de("10").aplicarSobre(Real.de("23.45"), teto).getValor().toPlainString());
        assertEquals(
                "2.34",
                Real.de("0.50").multiplicar(new BigDecimal("4.69"), piso).getValor().toPlainString());
        assertEquals("2.35", Real.de("4.69").dividir(2, teto).getValor().toPlainString());
        assertEquals(
                "2.35",
                Dolar.de("4.69").paraReal(TaxaCambio.umDolarEmReais("0.5"), teto).getValor().toPlainString());
    }

    @Test
    void divisaoNaoTerminanteComPoliticaCustomizadaRecebeQuocienteEstritamenteEntreOsVizinhos() {
        MetodoArredondamento piso = (valor, casas) -> valor.setScale(casas, RoundingMode.FLOOR);
        MetodoArredondamento teto = (valor, casas) -> valor.setScale(casas, RoundingMode.CEILING);
        assertEquals("3.33", Real.de("10.00").dividir(3, piso).getValor().toPlainString());
        assertEquals("3.34", Real.de("10.00").dividir(3, teto).getValor().toPlainString());
        assertEquals("-3.34", Real.de("-10.00").dividir(3, piso).getValor().toPlainString());
        assertEquals("-3.33", Real.de("-10.00").dividir(3, teto).getValor().toPlainString());
    }

    @Test
    void politicaCustomizadaForaDosVizinhosOuForaDaEscalaEhRejeitadaComMensagemExata() {
        MetodoArredondamento distante = (valor, casas) -> valor.setScale(casas, RoundingMode.FLOOR).subtract(new BigDecimal("0.01"));
        IllegalArgumentException vizinhos = assertThrowsExactly(
                IllegalArgumentException.class, () -> Real.de(VALOR_MEIO, distante));
        assertEquals(
                "A política de arredondamento customizada deve retornar um dos vizinhos imediatos (FLOOR ou CEILING).",
                vizinhos.getMessage());

        MetodoArredondamento escalaErrada = (valor, casas) -> valor.setScale(casas + 1, RoundingMode.FLOOR);
        IllegalArgumentException escala = assertThrowsExactly(
                IllegalArgumentException.class, () -> Real.de(VALOR_MEIO, escalaErrada));
        assertEquals(
                "A política de arredondamento customizada deve retornar valor na escala da moeda.",
                escala.getMessage());
    }

    @Test
    void zeroEhNormalizadoNaEscalaDaMoedaSemSinal() {
        assertEquals("0.00", Real.de("0.001", MetodoArredondamento.TRUNCAMENTO).getValor().toPlainString());
        assertEquals("0.00", Real.de("-0.001", MetodoArredondamento.TRUNCAMENTO).getValor().toPlainString());
        assertEquals("0.00", Real.de("0.001").multiplicar(new BigDecimal("0.5")).getValor().toPlainString());
        assertEquals("0.00", Real.de("0.01").dividir(1000, MetodoArredondamento.TRUNCAMENTO).getValor().toPlainString());
        assertEquals(
                "0.00",
                CalculadoraFinanceira.emReais(MetodoArredondamento.TRUNCAMENTO, mc -> new BigDecimal("-0.004"))
                        .getValor()
                        .toPlainString());
    }

    @Test
    void divisaoNaoTerminanteComPoliticaPadraoArredondaNaEscalaDaMoeda() {
        assertEquals("3.33", Real.de("10.00").dividir(3).getValor().toPlainString());
        assertEquals("3.34", Real.de("10.00").dividir(3, MetodoArredondamento.PARA_CIMA).getValor().toPlainString());
        assertEquals("0.33", Real.de("1.00").dividir(3, MetodoArredondamento.FINANCEIRO).getValor().toPlainString());
    }

    @Test
    void politicaRetidaGovernaAsOperacoesSemPoliticaExplicita() {
        Real truncado = Real.de("4.69", MetodoArredondamento.TRUNCAMENTO);
        assertEquals("2.34", truncado.dividir(2).getValor().toPlainString());
        assertSame(MetodoArredondamento.TRUNCAMENTO, truncado.dividir(2).getArredondamento());
        assertEquals("2.34", Real.de("0.50", MetodoArredondamento.TRUNCAMENTO).multiplicar(new BigDecimal("4.69")).getValor().toPlainString());
    }

    @Test
    void precisaoMaximaDoResultadoEhImposta() {
        BigDecimal quase = new BigDecimal("999999999999999999999999999999999999.99");
        IllegalArgumentException e = assertThrowsExactly(
                IllegalArgumentException.class, () -> Real.de(quase).multiplicar(new BigDecimal("10")));
        assertEquals("O resultado monetário excede a precisão máxima suportada (38 dígitos).", e.getMessage());
    }
}
