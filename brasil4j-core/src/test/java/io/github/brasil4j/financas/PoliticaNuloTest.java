package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Política de nulos da superfície pública de {@code financas} (JA-5, D-03): todo parâmetro de referência
 * nulo falha com {@link NullPointerException} de mensagem estática; as demais violações continuam
 * {@link IllegalArgumentException}. Spec 015, T016.
 */
class PoliticaNuloTest {

    private static final Dinheiro REAL = Real.de("10.00");
    private static final Moeda IENE = Moeda.iso("JPY", 0);
    private static final TaxaCambio TAXA = TaxaCambio.umDolarEmReais("5");
    private static final CalculoFinanceiro CALCULO = mc -> BigDecimal.ONE;
    private static final String MSG_ARREDONDAMENTO = "A política de arredondamento não pode ser nula.";
    private static final String MSG_DECIMAL = "O valor decimal não pode ser nulo.";
    private static final String MSG_TEXTO = "O texto decimal não pode ser nulo.";
    private static final String MSG_MOEDA = "A moeda não pode ser nula.";
    private static final String MSG_VALOR = "O valor monetário não pode ser nulo.";

    private static Arguments caso(String nome, Executable acao, String mensagem) {
        return Arguments.of(nome, acao, mensagem);
    }

    static Stream<Arguments> moedaEArredondamento() {
        return Stream.of(
                caso("Moeda.iso(codigo)", () -> Moeda.iso(null, 2), "O código da moeda não pode ser nulo."),
                caso("Moeda.of(codigo)", () -> Moeda.of(null, 2, "X"), "O código da moeda não pode ser nulo."),
                caso("Moeda.of(simbolo)", () -> Moeda.of("ABC", 2, null), "O símbolo da moeda não pode ser nulo."),
                caso("Moeda.fromJdkCurrency(currency)", () -> Moeda.fromJdkCurrency(null, 2), "A moeda do JDK não pode ser nula."),
                caso(
                        "MetodoArredondamento.fromRoundingMode(modo)",
                        () -> MetodoArredondamento.fromRoundingMode(null),
                        "O modo de arredondamento não pode ser nulo."));
    }

    static Stream<Arguments> dinheiroEstatico() {
        return Stream.of(
                caso("Dinheiro.de(String valor)", () -> Dinheiro.de((String) null, Moeda.BRL), MSG_TEXTO),
                caso("Dinheiro.de(String, moeda)", () -> Dinheiro.de("1", null), MSG_MOEDA),
                caso("Dinheiro.de(String, Moeda, arredondamento)", () -> Dinheiro.de("1", Moeda.BRL, null), MSG_ARREDONDAMENTO),
                caso("Dinheiro.de(BigDecimal valor)", () -> Dinheiro.de((BigDecimal) null, Moeda.BRL), MSG_DECIMAL),
                caso("Dinheiro.de(BigDecimal, moeda)", () -> Dinheiro.de(BigDecimal.ONE, null), MSG_MOEDA),
                caso("Dinheiro.de(BigDecimal, Moeda, arredondamento)", () -> Dinheiro.de(BigDecimal.ONE, Moeda.BRL, null), MSG_ARREDONDAMENTO),
                caso("Dinheiro.exato(String valor)", () -> Dinheiro.exato((String) null, Moeda.BRL), MSG_TEXTO),
                caso("Dinheiro.exato(String, moeda)", () -> Dinheiro.exato("1", null), MSG_MOEDA),
                caso("Dinheiro.exato(String, Moeda, arredondamento)", () -> Dinheiro.exato("1", Moeda.BRL, null), MSG_ARREDONDAMENTO),
                caso("Dinheiro.exato(BigDecimal valor)", () -> Dinheiro.exato((BigDecimal) null, Moeda.BRL), MSG_DECIMAL),
                caso("Dinheiro.exato(BigDecimal, moeda)", () -> Dinheiro.exato(BigDecimal.ONE, null), MSG_MOEDA),
                caso("Dinheiro.exato(BigDecimal, Moeda, arredondamento)", () -> Dinheiro.exato(BigDecimal.ONE, Moeda.BRL, null), MSG_ARREDONDAMENTO),
                caso("Dinheiro.deInteiro(moeda)", () -> Dinheiro.deInteiro(1L, null), MSG_MOEDA),
                caso("Dinheiro.deInteiro(arredondamento)", () -> Dinheiro.deInteiro(1L, Moeda.BRL, null), MSG_ARREDONDAMENTO),
                caso("Dinheiro.deUnidadesMinimas(moeda)", () -> Dinheiro.deUnidadesMinimas(1L, null), MSG_MOEDA),
                caso("Dinheiro.deUnidadesMinimas(arredondamento)", () -> Dinheiro.deUnidadesMinimas(1L, Moeda.BRL, null), MSG_ARREDONDAMENTO),
                caso("Dinheiro.zero(moeda)", () -> Dinheiro.zero(null), MSG_MOEDA));
    }

    static Stream<Arguments> dinheiroInstancia() {
        return Stream.of(
                caso("Dinheiro.comArredondamento", () -> REAL.comArredondamento(null), MSG_ARREDONDAMENTO),
                caso("Dinheiro.somarMesmaMoeda", () -> REAL.somarMesmaMoeda(null), "O operando monetário não pode ser nulo."),
                caso("Dinheiro.subtrairMesmaMoeda", () -> REAL.subtrairMesmaMoeda(null), "O operando monetário não pode ser nulo."),
                caso("Dinheiro.compararMesmaMoeda", () -> REAL.compararMesmaMoeda(null), "O operando monetário não pode ser nulo."),
                caso("Dinheiro.multiplicar(fator)", () -> REAL.multiplicar((BigDecimal) null), MSG_DECIMAL),
                caso("Dinheiro.multiplicar(fator, arredondamento)", () -> REAL.multiplicar(BigDecimal.ONE, null), MSG_ARREDONDAMENTO),
                caso("Dinheiro.dividir(divisor, arredondamento)", () -> REAL.dividir(2, null), MSG_ARREDONDAMENTO),
                caso("Dinheiro.ratear(politica)", () -> REAL.ratear(2, null), "A política de resíduo não pode ser nula."),
                caso("Dinheiro.alocar(pesos)", () -> REAL.alocar(null), "A lista de pesos não pode ser nula."),
                caso(
                        "Dinheiro.alocar(elemento nulo)",
                        () -> REAL.alocar(Arrays.asList(BigDecimal.ONE, null)),
                        "O peso de alocação não pode ser nulo."),
                caso("Dinheiro.converter(taxa)", () -> REAL.converter((TaxaCambio) null), "A taxa de câmbio não pode ser nula."),
                caso("Dinheiro.converter(taxa, arredondamento)", () -> Dolar.de("1").converter(TAXA, null), MSG_ARREDONDAMENTO),
                caso("Dinheiro.converter(null, arredondamento)", () -> REAL.converter((TaxaCambio) null, MetodoArredondamento.TRUNCAMENTO), "A taxa de câmbio não pode ser nula."));
    }

    static Stream<Arguments> subtiposCanonicos() {
        return Stream.of(
                caso("Real.de(String)", () -> Real.de((String) null), MSG_TEXTO),
                caso("Real.de(String, arredondamento)", () -> Real.de("1", (MetodoArredondamento) null), MSG_ARREDONDAMENTO),
                caso("Real.de(BigDecimal)", () -> Real.de((BigDecimal) null), MSG_DECIMAL),
                caso("Real.de(BigDecimal, arredondamento)", () -> Real.de(BigDecimal.ONE, (MetodoArredondamento) null), MSG_ARREDONDAMENTO),
                caso("Real.exato(String)", () -> Real.exato((String) null), MSG_TEXTO),
                caso("Real.exato(String, arredondamento)", () -> Real.exato("1", (MetodoArredondamento) null), MSG_ARREDONDAMENTO),
                caso("Real.exato(BigDecimal)", () -> Real.exato((BigDecimal) null), MSG_DECIMAL),
                caso("Real.exato(BigDecimal, arredondamento)", () -> Real.exato(BigDecimal.ONE, (MetodoArredondamento) null), MSG_ARREDONDAMENTO),
                caso("Real.deInteiro(arredondamento)", () -> Real.deInteiro(1L, (MetodoArredondamento) null), MSG_ARREDONDAMENTO),
                caso("Real.deCentavos(arredondamento)", () -> Real.deCentavos(1L, (MetodoArredondamento) null), MSG_ARREDONDAMENTO),
                caso("Real.somar", () -> Real.de("1").somar(null), "O operando em Real não pode ser nulo."),
                caso("Real.subtrair", () -> Real.de("1").subtrair(null), "O operando em Real não pode ser nulo."),
                caso("Real.compareTo", () -> Real.de("1").compareTo(null), "O operando em Real não pode ser nulo."),
                caso("Real.paraDolar(taxa)", () -> Real.de("1").paraDolar(null), "A taxa de câmbio não pode ser nula."),
                caso("Real.paraDolar(taxa, arredondamento)", () -> Real.de("1").paraDolar(TaxaCambio.umDolarEmReais("5"), null), MSG_ARREDONDAMENTO),
                caso("Real.paraEuro(taxa)", () -> Real.de("1").paraEuro(null), "A taxa de câmbio não pode ser nula."),
                caso("Dolar.de(String)", () -> Dolar.de((String) null), MSG_TEXTO),
                caso("Dolar.de(BigDecimal, arredondamento)", () -> Dolar.de(BigDecimal.ONE, (MetodoArredondamento) null), MSG_ARREDONDAMENTO),
                caso("Dolar.somar", () -> Dolar.de("1").somar(null), "O operando em Dólar não pode ser nulo."),
                caso("Dolar.subtrair", () -> Dolar.de("1").subtrair(null), "O operando em Dólar não pode ser nulo."),
                caso("Dolar.compareTo", () -> Dolar.de("1").compareTo(null), "O operando em Dólar não pode ser nulo."),
                caso("Dolar.paraReal(taxa)", () -> Dolar.de("1").paraReal(null), "A taxa de câmbio não pode ser nula."),
                caso("Euro.de(String)", () -> Euro.de((String) null), MSG_TEXTO),
                caso("Euro.de(BigDecimal, arredondamento)", () -> Euro.de(BigDecimal.ONE, (MetodoArredondamento) null), MSG_ARREDONDAMENTO),
                caso("Euro.somar", () -> Euro.de("1").somar(null), "O operando em Euro não pode ser nulo."),
                caso("Euro.subtrair", () -> Euro.de("1").subtrair(null), "O operando em Euro não pode ser nulo."),
                caso("Euro.compareTo", () -> Euro.de("1").compareTo(null), "O operando em Euro não pode ser nulo."),
                caso("Euro.paraReal(taxa)", () -> Euro.de("1").paraReal(null), "A taxa de câmbio não pode ser nula."),
                caso("QuantiaMonetaria.de(String)", () -> QuantiaMonetaria.de((String) null, IENE), MSG_TEXTO),
                caso("QuantiaMonetaria.de(moeda)", () -> QuantiaMonetaria.de("1", null), MSG_MOEDA),
                caso("QuantiaMonetaria.de(BigDecimal)", () -> QuantiaMonetaria.de((BigDecimal) null, IENE), MSG_DECIMAL),
                caso("QuantiaMonetaria.de(arredondamento)", () -> QuantiaMonetaria.de("1", IENE, null), MSG_ARREDONDAMENTO),
                caso("QuantiaMonetaria.exato(moeda)", () -> QuantiaMonetaria.exato("1", null), MSG_MOEDA),
                caso("QuantiaMonetaria.deInteiro(arredondamento)", () -> QuantiaMonetaria.deInteiro(1L, IENE, null), MSG_ARREDONDAMENTO),
                caso("QuantiaMonetaria.deUnidadesMinimas(moeda)", () -> QuantiaMonetaria.deUnidadesMinimas(1L, null), MSG_MOEDA),
                caso("QuantiaMonetaria.somar", () -> QuantiaMonetaria.de("1", IENE).somar(null), "O operando monetário não pode ser nulo."),
                caso("QuantiaMonetaria.subtrair", () -> QuantiaMonetaria.de("1", IENE).subtrair(null), "O operando monetário não pode ser nulo."),
                caso("QuantiaMonetaria.compareTo", () -> QuantiaMonetaria.de("1", IENE).compareTo(null), "O operando monetário não pode ser nulo."));
    }

    static Stream<Arguments> percentualECambio() {
        return Stream.of(
                caso("Percentual.de(String)", () -> Percentual.de((String) null), MSG_TEXTO),
                caso("Percentual.de(BigDecimal)", () -> Percentual.de((BigDecimal) null), MSG_DECIMAL),
                caso("Percentual.deFator(String)", () -> Percentual.deFator((String) null), MSG_TEXTO),
                caso("Percentual.deFator(BigDecimal)", () -> Percentual.deFator((BigDecimal) null), MSG_DECIMAL),
                caso("Percentual.somar", () -> Percentual.CEM.somar(null), "O percentual a somar não pode ser nulo."),
                caso("Percentual.subtrair", () -> Percentual.CEM.subtrair(null), "O percentual a subtrair não pode ser nulo."),
                caso("Percentual.compareTo", () -> Percentual.CEM.compareTo(null), "O percentual a comparar não pode ser nulo."),
                caso("Percentual.aplicarSobre(valor)", () -> Percentual.CEM.aplicarSobre((Real) null), MSG_VALOR),
                caso("Percentual.aplicarSobre(arredondamento)", () -> Percentual.CEM.aplicarSobre(Real.de("1"), null), MSG_ARREDONDAMENTO),
                caso("Percentual.acrescentarEm(valor)", () -> Percentual.CEM.acrescentarEm((Real) null), MSG_VALOR),
                caso("Percentual.acrescentarEm(arredondamento)", () -> Percentual.CEM.acrescentarEm(Real.de("1"), null), MSG_ARREDONDAMENTO),
                caso("Percentual.descontarDe(valor)", () -> Percentual.CEM.descontarDe((Real) null), MSG_VALOR),
                caso("Percentual.descontarDe(arredondamento)", () -> Percentual.CEM.descontarDe(Real.de("1"), null), MSG_ARREDONDAMENTO),
                caso("Percentual.calcularBasePorDentro(valor)", () -> Percentual.ZERO.calcularBasePorDentro((Real) null), MSG_VALOR),
                caso("Percentual.calcularBasePorDentro(arredondamento)", () -> Percentual.ZERO.calcularBasePorDentro(Real.de("1"), null), MSG_ARREDONDAMENTO),
                caso("TaxaCambio.de(origem)", () -> TaxaCambio.de(null, Moeda.BRL, "1"), MSG_MOEDA),
                caso("TaxaCambio.de(destino)", () -> TaxaCambio.de(Moeda.USD, null, "1"), MSG_MOEDA),
                caso("TaxaCambio.de(String cotacao)", () -> TaxaCambio.de(Moeda.USD, Moeda.BRL, (String) null), MSG_TEXTO),
                caso("TaxaCambio.de(BigDecimal cotacao)", () -> TaxaCambio.de(Moeda.USD, Moeda.BRL, (BigDecimal) null), MSG_DECIMAL),
                caso("TaxaCambio.umDolarEmReais(String)", () -> TaxaCambio.umDolarEmReais((String) null), MSG_TEXTO),
                caso("TaxaCambio.umDolarEmReais(BigDecimal)", () -> TaxaCambio.umDolarEmReais((BigDecimal) null), MSG_DECIMAL),
                caso("TaxaCambio.umEuroEmReais(String)", () -> TaxaCambio.umEuroEmReais((String) null), MSG_TEXTO),
                caso("TaxaCambio.umEuroEmReais(BigDecimal)", () -> TaxaCambio.umEuroEmReais((BigDecimal) null), MSG_DECIMAL),
                caso("TaxaCambio.getFatorAproximado", () -> TAXA.getFatorAproximado(null), "O MathContext não pode ser nulo."),
                caso("TaxaCambio.converter(valor)", () -> TAXA.converter(null), "O valor a converter não pode ser nulo."),
                caso("TaxaCambio.converter(valor, arredondamento)", () -> TAXA.converter(null, MetodoArredondamento.TRUNCAMENTO), "O valor a converter não pode ser nulo."),
                caso("TaxaCambio.converter(arredondamento)", () -> TAXA.converter(Dolar.de("1"), null), MSG_ARREDONDAMENTO));
    }

    static Stream<Arguments> tabelaEApuracao() {
        TabelaProgressiva<Real> tabela = TabelaProgressiva.emReais().faixaAte("100.00", Percentual.ZERO).faixaAcima(Percentual.CEM);
        return Stream.of(
                caso("TabelaProgressiva.paraMoeda", () -> TabelaProgressiva.paraMoeda(null), MSG_MOEDA),
                caso("TabelaProgressiva.apurar(base)", () -> tabela.apurar(null), "A base de cálculo não pode ser nula."),
                caso("TabelaProgressiva.apurar(base, modo)", () -> tabela.apurar(Real.de("1"), null), "O modo de apuração progressiva não pode ser nulo."),
                caso("TabelaProgressiva.apurar(modo, arredondamento)", () -> tabela.apurar(Real.de("1"), ModoApuracaoProgressiva.NO_TOTAL, null), MSG_ARREDONDAMENTO),
                caso("Builder.faixaAte(String limite)", () -> TabelaProgressiva.emReais().faixaAte((String) null, Percentual.ZERO), MSG_TEXTO),
                caso("Builder.faixaAte(String, aliquota)", () -> TabelaProgressiva.emReais().faixaAte("1.00", null), "A alíquota da faixa progressiva não pode ser nula."),
                caso("Builder.faixaAte(limite)", () -> TabelaProgressiva.emReais().faixaAte((Real) null, Percentual.ZERO), "O limite superior da faixa não pode ser nulo."),
                caso("Builder.faixaAte(limite, aliquota)", () -> TabelaProgressiva.emReais().faixaAte(Real.de("1.00"), null), "A alíquota da faixa progressiva não pode ser nula."),
                caso("Builder.faixaAcima(aliquota)", () -> TabelaProgressiva.emReais().faixaAcima(null), "A alíquota da faixa progressiva não pode ser nula."),
                caso(
                        "ApuracaoProgressiva.getAliquotaEfetiva(arredondamento)",
                        () -> tabela.apurar(Real.de("200.00")).getAliquotaEfetiva(2, null),
                        MSG_ARREDONDAMENTO));
    }

    static Stream<Arguments> calculadora() {
        String semCalculo = "A função de cálculo financeiro não pode ser nula.";
        return Stream.of(
                caso("CalculadoraFinanceira.de(arredondamento)", () -> CalculadoraFinanceira.de(null), MSG_ARREDONDAMENTO),
                caso("CalculadoraFinanceira.de(MathContext arredondamento)", () -> CalculadoraFinanceira.de(null, MathContext.DECIMAL64), MSG_ARREDONDAMENTO),
                caso("CalculadoraFinanceira.de(MathContext)", () -> CalculadoraFinanceira.de(MetodoArredondamento.TETO, null), "O MathContext intermediário não pode ser nulo."),
                caso("CalculadoraFinanceira.calcularReais", () -> CalculadoraFinanceira.PADRAO.calcularReais(null), semCalculo),
                caso("CalculadoraFinanceira.calcularDolares", () -> CalculadoraFinanceira.PADRAO.calcularDolares(null), semCalculo),
                caso("CalculadoraFinanceira.calcularEuros", () -> CalculadoraFinanceira.PADRAO.calcularEuros(null), semCalculo),
                caso("CalculadoraFinanceira.calcularMoeda(moeda)", () -> CalculadoraFinanceira.PADRAO.calcularMoeda(null, CALCULO), MSG_MOEDA),
                caso("CalculadoraFinanceira.calcularMoeda(calculo)", () -> CalculadoraFinanceira.PADRAO.calcularMoeda(Moeda.BRL, null), semCalculo),
                caso("CalculadoraFinanceira.emReais(calculo)", () -> CalculadoraFinanceira.emReais(null), semCalculo),
                caso("CalculadoraFinanceira.emReais(arredondamento, calculo)", () -> CalculadoraFinanceira.emReais(null, CALCULO), MSG_ARREDONDAMENTO),
                caso("CalculadoraFinanceira.emDolares(calculo)", () -> CalculadoraFinanceira.emDolares(null), semCalculo),
                caso("CalculadoraFinanceira.emEuros(calculo)", () -> CalculadoraFinanceira.emEuros(null), semCalculo),
                caso("CalculadoraFinanceira.emMoeda(moeda, calculo)", () -> CalculadoraFinanceira.emMoeda(null, CALCULO), MSG_MOEDA),
                caso("CalculadoraFinanceira.emMoeda(arredondamento)", () -> CalculadoraFinanceira.emMoeda(Moeda.BRL, null, CALCULO), MSG_ARREDONDAMENTO));
    }

    static Stream<Arguments> apresentacaoELeitura() {
        FormatadorMonetario.Builder builder = FormatadorMonetario.builder();
        FormatadorPosicionalMonetario posicional = FormatadorPosicionalMonetario.deLargura(10);
        return Stream.of(
                caso("FormatadorMonetario.formatar", () -> FormatadorMonetario.PT_BR.formatar(null), MSG_VALOR),
                caso("FormatadorMonetario.lerMoeda(texto)", () -> FormatadorMonetario.PT_BR.lerMoeda(null, Moeda.BRL, MetodoArredondamento.ABNT_NBR_5891), "O texto monetário não pode ser nulo."),
                caso("FormatadorMonetario.lerMoeda(moeda)", () -> FormatadorMonetario.PT_BR.lerMoeda("R$ 1,00", null, MetodoArredondamento.ABNT_NBR_5891), MSG_MOEDA),
                caso("FormatadorMonetario.lerMoeda(arredondamento)", () -> FormatadorMonetario.PT_BR.lerMoeda("R$ 1,00", Moeda.BRL, null), MSG_ARREDONDAMENTO),
                caso("LeitorMonetario.lerReais(texto)", () -> FormatadorMonetario.PT_BR.lerReais(null), "O texto monetário não pode ser nulo."),
                caso("FormatadorMonetario.Builder.exibicaoSimbolo", () -> builder.exibicaoSimbolo(null), "A exibição de símbolo não pode ser nula."),
                caso("FormatadorMonetario.Builder.agrupamentoMilhar", () -> builder.agrupamentoMilhar(null), "O agrupamento de milhar não pode ser nulo."),
                caso("FormatadorMonetario.Builder.separadorDecimal", () -> builder.separadorDecimal(null), "O separador decimal não pode ser nulo."),
                caso("FormatadorMonetario.Builder.formatoNegativo", () -> builder.formatoNegativo(null), "O formato negativo não pode ser nulo."),
                caso("FormatadorPosicionalMonetario.formatar", () -> posicional.formatar(null), MSG_VALOR),
                caso("FormatadorPosicionalMonetario.lerMoeda(campo)", () -> posicional.lerMoeda(null, Moeda.BRL, MetodoArredondamento.ABNT_NBR_5891), "O campo posicional não pode ser nulo."),
                caso("FormatadorPosicionalMonetario.lerMoeda(moeda)", () -> posicional.lerMoeda("0000000100", null, MetodoArredondamento.ABNT_NBR_5891), MSG_MOEDA),
                caso("FormatadorPosicionalMonetario.lerMoeda(arredondamento)", () -> posicional.lerMoeda("0000000100", Moeda.BRL, null), MSG_ARREDONDAMENTO),
                caso("ExtensoMonetario.de(modo)", () -> ExtensoMonetario.de(null), "O modo negativo do extenso não pode ser nulo."),
                caso("ExtensoMonetario.de(modo, sufixo)", () -> ExtensoMonetario.de(ModoNegativoExtenso.REJEITAR, null), "O sufixo de subunidade isolada não pode ser nulo."),
                caso("ExtensoMonetario.de(modo nulo, sufixo)", () -> ExtensoMonetario.de(null, SufixoSubunidadeIsolada.NENHUM), "O modo negativo do extenso não pode ser nulo."),
                caso("ExtensoMonetario.porExtenso", () -> ExtensoMonetario.porExtenso(null), MSG_VALOR),
                caso("ExtensoMonetario.formatar", () -> ExtensoMonetario.PADRAO.formatar(null), MSG_VALOR),
                caso("ExtensoMonetario.comVocabulario(moeda)", () -> ExtensoMonetario.PADRAO.comVocabulario(null, VocabularioMoedaExtenso.BRL), MSG_MOEDA),
                caso("ExtensoMonetario.comVocabulario(vocabulario)", () -> ExtensoMonetario.PADRAO.comVocabulario(Moeda.BRL, null), "O vocabulário da moeda não pode ser nulo."));
    }

    static Stream<Arguments> vocabulario() {
        GeneroGramatical masc = GeneroGramatical.MASCULINO;
        String texto = "O texto monetário não pode ser nulo.";
        String genero = "O gênero gramatical não pode ser nulo.";
        return Stream.of(
                caso("comSubunidade(unidadeSingular)", () -> VocabularioMoedaExtenso.comSubunidade(null, "b", masc, "c", "d", masc), texto),
                caso("comSubunidade(unidadePlural)", () -> VocabularioMoedaExtenso.comSubunidade("a", null, masc, "c", "d", masc), texto),
                caso("comSubunidade(generoUnidade)", () -> VocabularioMoedaExtenso.comSubunidade("a", "b", null, "c", "d", masc), genero),
                caso("comSubunidade(subunidadeSingular)", () -> VocabularioMoedaExtenso.comSubunidade("a", "b", masc, null, "d", masc), texto),
                caso("comSubunidade(subunidadePlural)", () -> VocabularioMoedaExtenso.comSubunidade("a", "b", masc, "c", null, masc), texto),
                caso("comSubunidade(generoSubunidade)", () -> VocabularioMoedaExtenso.comSubunidade("a", "b", masc, "c", "d", null), genero),
                caso("semSubunidade(unidadeSingular)", () -> VocabularioMoedaExtenso.semSubunidade(null, "b", masc), texto),
                caso("semSubunidade(unidadePlural)", () -> VocabularioMoedaExtenso.semSubunidade("a", null, masc), texto),
                caso("semSubunidade(generoUnidade)", () -> VocabularioMoedaExtenso.semSubunidade("a", "b", null), genero));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource({
        "moedaEArredondamento",
        "dinheiroEstatico",
        "dinheiroInstancia",
        "subtiposCanonicos",
        "percentualECambio",
        "tabelaEApuracao",
        "calculadora",
        "apresentacaoELeitura",
        "vocabulario"
    })
    void parametroDeReferenciaNuloFalhaComNullPointerExceptionDeMensagemEstatica(
            String nome, Executable acao, String mensagem) {
        NullPointerException erro = assertThrowsExactly(NullPointerException.class, acao, nome);
        assertEquals(mensagem, erro.getMessage(), nome);
    }

    @Test
    void mesmaMoedaAceitaNuloEDevolveFalse() {
        assertFalse(Moeda.mesmaMoeda(null, Moeda.BRL));
        assertFalse(Moeda.mesmaMoeda(Moeda.BRL, null));
        assertFalse(Moeda.mesmaMoeda(null, null));
    }

    @Test
    void equalsAceitaNuloSemExcecao() {
        assertFalse(REAL.equals(null));
        assertFalse(Percentual.CEM.equals(null));
        assertFalse(TAXA.equals(null));
        assertFalse(Moeda.BRL.equals(null));
    }

    // Violações que NÃO são nulo seguem IllegalArgumentException (JA-6).

    static Stream<Arguments> permaneceIllegalArgument() {
        List<Object> listaBruta = Arrays.<Object>asList("texto");
        @SuppressWarnings({"unchecked", "rawtypes"})
        List<BigDecimal> pesosErrados = (List) listaBruta;
        return Stream.of(
                caso("divisor zero", () -> REAL.dividir(0), "O divisor não pode ser zero."),
                caso(
                        "alíquota negativa",
                        () -> TabelaProgressiva.emReais().faixaAte("1.00", Percentual.de("-1")),
                        "A alíquota de uma faixa progressiva deve ser não negativa (>= 0%)."),
                caso(
                        "largura inválida",
                        () -> FormatadorPosicionalMonetario.deLargura(0),
                        "A largura do campo posicional deve estar entre 1 e 64."),
                caso(
                        "campo posicional com largura divergente",
                        () -> FormatadorPosicionalMonetario.deLargura(3).lerMoeda("12", Moeda.BRL, MetodoArredondamento.ABNT_NBR_5891),
                        "O campo posicional deve possuir exatamente a largura configurada."),
                caso(
                        "elemento de tipo errado em lista bruta",
                        () -> REAL.alocar(pesosErrados),
                        "O peso de alocação deve ser um BigDecimal."),
                caso(
                        "retorno nulo do cálculo financeiro",
                        () -> CalculadoraFinanceira.PADRAO.calcularReais(mc -> null),
                        "O valor devolvido pelo cálculo ou pela política não pode ser nulo."),
                caso(
                        "retorno nulo da política de arredondamento",
                        () -> Real.de(new BigDecimal("2.345"), (valor, casas) -> null),
                        "O valor devolvido pelo cálculo ou pela política não pode ser nulo."),
                caso(
                        "retorno nulo do leitor monetário",
                        () -> ((LeitorMonetario) (texto, moeda, arredondamento) -> null).lerReais("1"),
                        "O leitor monetário devolveu um valor ausente ou de tipo diferente do esperado para a moeda solicitada."));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("permaneceIllegalArgument")
    void violacaoQueNaoENuloPermaneceIllegalArgumentException(String nome, Executable acao, String mensagem) {
        IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class, acao, nome);
        assertEquals(mensagem, erro.getMessage(), nome);
    }

    @Test
    void roundingModeUnnecessaryContinuaIllegalArgument() {
        assertThrowsExactly(
                IllegalArgumentException.class, () -> MetodoArredondamento.fromRoundingMode(RoundingMode.UNNECESSARY));
    }
}
