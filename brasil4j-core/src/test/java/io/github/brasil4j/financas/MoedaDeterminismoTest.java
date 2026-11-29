package io.github.brasil4j.financas;

import java.util.Currency;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Determinismo JDK 8/21 (IV.1, US1): os vetores têm resultado fixo e idêntico nos dois JDKs, sem depender de
 * {@code Locale}, de {@code Currency.getSymbol} nem de {@code Character.getType}. A paridade vale para
 * {@code Currency} já construída e casas explícitas ({@code Currency.getInstance} depende do catálogo do
 * JDK do chamador). Spec 015, T027.
 */
class MoedaDeterminismoTest {

    private static final String MENSAGEM_REPERTORIO = "O símbolo da moeda contém caractere fora do repertório permitido.";
    private static final String MENSAGEM_SUBSTITUTO = "O símbolo da moeda contém surrogate Unicode isolado inválido.";

    private static Moeda comSimbolo(String simbolo) {
        return Moeda.de("TST", 2, simbolo);
    }

    private static String ao(int pontoDeCodigo) {
        return "A" + new String(Character.toChars(pontoDeCodigo)) + "B";
    }

    private static Arguments vetor(int pontoDeCodigo, String descricao) {
        return Arguments.of(String.format("U+%04X %s", pontoDeCodigo, descricao), pontoDeCodigo);
    }

    static Stream<Arguments> aceitosPeloRepertorioPadrao() {
        return Stream.of(
                vetor(0x0020, "espaço interno (início ASCII imprimível)"),
                vetor(0x007E, "til (fim ASCII imprimível)"),
                vetor(0x00A1, "início Latin-1 sem hífen condicional"),
                vetor(0x00AC, "antes do hífen condicional"),
                vetor(0x00AE, "depois do hífen condicional"),
                vetor(0x00FF, "fim Latin-1"),
                vetor(0x0100, "início Latin estendido-A"),
                vetor(0x024F, "fim Latin estendido-B"),
                vetor(0x0370, "início grego"),
                vetor(0x03FF, "fim grego"),
                vetor(0x0400, "início cirílico"),
                vetor(0x04FF, "fim cirílico"),
                vetor(0x058F, "dram armênio"),
                vetor(0x060B, "afegane"),
                vetor(0x09F2, "rúpia bengali"),
                vetor(0x09F3, "taka bengali"),
                vetor(0x0AF1, "rúpia guzerate"),
                vetor(0x0BF9, "rúpia tâmil"),
                vetor(0x0E3F, "baht tailandês"),
                vetor(0x17DB, "riel khmer"),
                vetor(0x20A0, "início do bloco de moeda"),
                vetor(0x20BF, "bitcoin (Unicode 10)"),
                vetor(0x20C0, "sinal de moeda do Unicode 14 (desconhecido no JDK 8)"),
                vetor(0x20CF, "fim do bloco de moeda"),
                vetor(0xFDFC, "rial"),
                vetor(0xFE69, "pequeno cifrão"),
                vetor(0xFF04, "cifrão de largura plena"),
                vetor(0xFFE0, "centavo de largura plena"),
                vetor(0xFFE1, "libra de largura plena"),
                vetor(0xFFE5, "iene de largura plena"),
                vetor(0xFFE6, "won de largura plena"),
                vetor(0x5143, "yuan (元)"),
                vetor(0x5186, "iene (円)"),
                vetor(0x5706, "yuan (圆)"),
                vetor(0x5713, "yuan tradicional (圓)"),
                vetor(0xC6D0, "won (원)"));
    }

    static Stream<Arguments> rejeitadosPeloRepertorioPadrao() {
        return Stream.of(
                vetor(0x0001, "controle C0"),
                vetor(0x001F, "último controle C0"),
                vetor(0x007F, "DEL, logo após o ASCII imprimível"),
                vetor(0x0085, "controle C1 (NEL)"),
                vetor(0x00A0, "espaço sem quebra, logo antes de Latin-1"),
                vetor(0x00AD, "hífen condicional"),
                vetor(0x0250, "logo após o Latin estendido-B"),
                vetor(0x036F, "logo antes do grego"),
                vetor(0x0500, "logo após o cirílico"),
                vetor(0x058E, "logo antes do dram"),
                vetor(0x0590, "logo após o dram"),
                vetor(0x060A, "logo antes do afegane"),
                vetor(0x060C, "logo após o afegane"),
                vetor(0x09F1, "logo antes da rúpia bengali"),
                vetor(0x09F4, "logo após o taka bengali"),
                vetor(0x0AF0, "logo antes da rúpia guzerate"),
                vetor(0x0AF2, "logo após a rúpia guzerate"),
                vetor(0x0BF8, "logo antes da rúpia tâmil"),
                vetor(0x0BFA, "logo após a rúpia tâmil"),
                vetor(0x0E3E, "logo antes do baht"),
                vetor(0x0E40, "logo após o baht"),
                vetor(0x17DA, "logo antes do riel"),
                vetor(0x17DC, "logo após o riel"),
                vetor(0x200B, "espaço de largura zero"),
                vetor(0x2028, "separador de linha"),
                vetor(0x202E, "bidi override"),
                vetor(0x2060, "word joiner"),
                vetor(0x209F, "logo antes do bloco de moeda"),
                vetor(0x20D0, "logo após o bloco de moeda"),
                vetor(0xE000, "uso privado"),
                vetor(0xFDFB, "logo antes do rial"),
                vetor(0xFDFD, "logo após o rial"),
                vetor(0xFE68, "logo antes do pequeno cifrão"),
                vetor(0xFE6A, "logo após o pequeno cifrão"),
                vetor(0xFEFF, "marca de ordem de bytes"),
                vetor(0xFF03, "logo antes do cifrão largo"),
                vetor(0xFF05, "logo após o cifrão largo"),
                vetor(0xFFDF, "logo antes do centavo largo"),
                vetor(0xFFE2, "logo após a libra larga"),
                vetor(0xFFE4, "logo antes do iene largo"),
                vetor(0xFFE7, "logo após o won largo"),
                vetor(0x5142, "logo antes de 元"),
                vetor(0x5144, "logo após 元"),
                vetor(0x5185, "logo antes de 円"),
                vetor(0x5187, "logo após 円"),
                vetor(0x5705, "logo antes de 圆"),
                vetor(0x5707, "logo após 圆"),
                vetor(0x5712, "logo antes de 圓"),
                vetor(0x5714, "logo após 圓"),
                vetor(0xC6CF, "logo antes de 원"),
                vetor(0xC6D1, "logo após 원"),
                vetor(0x1FA99, "emoji de moeda (plano suplementar), rejeitado no padrão"));
    }

    @ParameterizedTest(name = "{0} é aceito")
    @MethodSource("aceitosPeloRepertorioPadrao")
    void aceitaOsPontosDeCodigoDoRepertorioPadraoNosDoisJdks(String nome, int pontoDeCodigo) {
        assertEquals(ao(pontoDeCodigo), comSimbolo(ao(pontoDeCodigo)).getSimbolo(), nome);
    }

    @ParameterizedTest(name = "{0} é rejeitado")
    @MethodSource("rejeitadosPeloRepertorioPadrao")
    void rejeitaOsPontosDeCodigoForaDoRepertorioPadraoNosDoisJdks(String nome, int pontoDeCodigo) {
        IllegalArgumentException erro =
                assertThrowsExactly(IllegalArgumentException.class, () -> comSimbolo(ao(pontoDeCodigo)), nome);
        assertEquals(MENSAGEM_REPERTORIO, erro.getMessage(), nome);
    }

    @Test
    void parUtf16ValidoForaDoRepertorioEhRejeitadoPeloRepertorioENaoComoSubstituto() {
        String paValido = "A" + new String(Character.toChars(0x1F4B0)) + "B";
        IllegalArgumentException erro = assertThrowsExactly(IllegalArgumentException.class, () -> comSimbolo(paValido));
        assertEquals(MENSAGEM_REPERTORIO, erro.getMessage());
    }

    @Test
    void substitutoIsoladoOuParInvertidoEhRejeitadoComMensagemPropria() {
        for (String invalido : new String[] {"A\uD83DB", "A\uDCB0B", "A\uDCB0\uD83DB", "A\uD83D"}) {
            IllegalArgumentException erro =
                    assertThrowsExactly(IllegalArgumentException.class, () -> comSimbolo(invalido));
            assertEquals(MENSAGEM_SUBSTITUTO, erro.getMessage());
        }
    }

    static Stream<Arguments> moedasDoJdk() {
        return Stream.of(
                Arguments.of("BRL/2 é a constante canônica", "BRL", 2, "R$"),
                Arguments.of("USD/2 é a constante canônica", "USD", 2, "US$"),
                Arguments.of("EUR/2 é a constante canônica", "EUR", 2, "€"),
                Arguments.of("USD/0 usa o código", "USD", 0, "USD"),
                Arguments.of("BRL/3 usa o código", "BRL", 3, "BRL"),
                Arguments.of("EUR/0 usa o código", "EUR", 0, "EUR"),
                Arguments.of("JPY/0 usa o código", "JPY", 0, "JPY"),
                Arguments.of("JPY/2 usa o código", "JPY", 2, "JPY"),
                Arguments.of("KWD/3 usa o código", "KWD", 3, "KWD"),
                Arguments.of("XXX/0 usa o código", "XXX", 0, "XXX"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("moedasDoJdk")
    void moedaDoJdkTemSimboloDeterministicoIndependenteDoLocaleEDoJdk(
            String nome, String codigo, int casas, String simboloEsperado) {
        Moeda moeda = Moeda.deJdk(Currency.getInstance(codigo), casas);
        assertEquals(codigo, moeda.getCodigo(), nome);
        assertEquals(casas, moeda.getCasasDecimais(), nome);
        assertEquals(simboloEsperado, moeda.getSimbolo(), nome);
    }

    @Test
    void moedaDoJdkCanonicaDevolveAConstanteDaBiblioteca() {
        assertSame(Moeda.BRL, Moeda.deJdk(Currency.getInstance("BRL"), 2));
        assertSame(Moeda.USD, Moeda.deJdk(Currency.getInstance("USD"), 2));
        assertSame(Moeda.EUR, Moeda.deJdk(Currency.getInstance("EUR"), 2));
    }
}
