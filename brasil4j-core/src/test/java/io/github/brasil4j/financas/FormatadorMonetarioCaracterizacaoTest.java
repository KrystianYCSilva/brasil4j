package io.github.brasil4j.financas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Caracterização (TQ-2) de {@code formatar} e {@code lerMoeda}: vetores congelados, exceções exatas e
 * mensagens. Rede de segurança da extração de {@code AnalisadorMonetario} (Spec 015, T005/T040).
 */
class FormatadorMonetarioCaracterizacaoTest {

    private static final String MSG_TEXTO_INVALIDO = "Representação textual monetária inválida.";
    private static final String MSG_FORMATO = "Representação textual monetária inválida para o formato configurado.";
    private static final String MSG_ZERO_NEGATIVO = "Zero com sinal negativo ou parênteses não é permitido.";
    private static final String MSG_PRECISAO =
            "O valor monetário excede a precisão máxima suportada (38 dígitos significativos).";
    private static final String MSG_SPED_NEGATIVO = "Este perfil não admite sinal: valores negativos são rejeitados.";

    private static FormatadorMonetario perfil(String nome) {
        switch (nome) {
            case "PT_BR":
                return FormatadorMonetario.PT_BR;
            case "CONTABIL_PT_BR":
                return FormatadorMonetario.CONTABIL_PT_BR;
            case "NUMERO_PT_BR":
                return FormatadorMonetario.NUMERO_PT_BR;
            case "SPED":
                return FormatadorMonetario.SPED;
            case "DECIMAL_PONTO":
                return FormatadorMonetario.DECIMAL_PONTO;
            default:
                throw new IllegalArgumentException(nome);
        }
    }

    @ParameterizedTest(name = "{0} formata {1} como [{2}]")
    @CsvSource(
            delimiter = '|',
            value = {
                "PT_BR|0.00|R$ 0,00",
                "PT_BR|0.05|R$ 0,05",
                "PT_BR|999.99|R$ 999,99",
                "PT_BR|1234.56|R$ 1.234,56",
                "PT_BR|1000000.00|R$ 1.000.000,00",
                "PT_BR|-0.05|-R$ 0,05",
                "PT_BR|-1234.56|-R$ 1.234,56",
                "CONTABIL_PT_BR|1234.56|R$ 1.234,56",
                "CONTABIL_PT_BR|-1234.56|(R$ 1.234,56)",
                "CONTABIL_PT_BR|-0.05|(R$ 0,05)",
                "NUMERO_PT_BR|1234.56|1.234,56",
                "NUMERO_PT_BR|-1234.56|-1.234,56",
                "NUMERO_PT_BR|0.00|0,00",
                "SPED|0.00|0,00",
                "SPED|1234.56|1234,56",
                "SPED|1000000.00|1000000,00",
                "DECIMAL_PONTO|1234.56|1234.56",
                "DECIMAL_PONTO|-1234.56|-1234.56",
                "DECIMAL_PONTO|0.07|0.07"
            })
    void formataPerfisComVetoresCongelados(String nome, String valor, String esperado) {
        assertEquals(esperado, perfil(nome).formatar(Real.de(valor)));
    }

    @Test
    void formataMoedasSemCasasEComTresCasas() {
        Moeda iene = Moeda.deIso("JPY", 0);
        Moeda dinar = Moeda.deIso("KWD", 3);
        assertEquals("JPY 1.234", FormatadorMonetario.builder()
                .exibicaoSimbolo(ExibicaoSimboloMonetario.CODIGO_COM_ESPACO)
                .build()
                .formatar(QuantiaMonetaria.de("1234", iene)));
        assertEquals("KWD 1.234,567", FormatadorMonetario.builder()
                .exibicaoSimbolo(ExibicaoSimboloMonetario.CODIGO_COM_ESPACO)
                .build()
                .formatar(QuantiaMonetaria.de("1234.567", dinar)));
        assertEquals("-0,005", FormatadorMonetario.NUMERO_PT_BR.formatar(QuantiaMonetaria.de("-0.005", dinar)));
        assertEquals("1234", FormatadorMonetario.SPED.formatar(QuantiaMonetaria.de("1234", iene)));
    }

    @Test
    void formataBuilderComSinalAposOSimboloECodigo() {
        FormatadorMonetario aposSimbolo = FormatadorMonetario.builder()
                .formatoNegativo(FormatoNegativoMonetario.SINAL_APOS_O_SIMBOLO)
                .build();
        assertEquals("R$ -1.234,56", aposSimbolo.formatar(Real.de("-1234.56")));
        assertEquals("R$ 1.234,56", aposSimbolo.formatar(Real.de("1234.56")));
        assertEquals(Real.de("-1234.56"), aposSimbolo.lerReais("R$ -1.234,56"));

        FormatadorMonetario codigo = FormatadorMonetario.builder()
                .exibicaoSimbolo(ExibicaoSimboloMonetario.CODIGO_COM_ESPACO)
                .formatoNegativo(FormatoNegativoMonetario.PARENTESES_CONTABIL)
                .build();
        assertEquals("(BRL 10,50)", codigo.formatar(Real.de("-10.50")));
        assertEquals(Real.de("-10.50"), codigo.lerReais("(BRL 10,50)"));
        assertEquals(Real.de("10.50"), codigo.lerReais("BRL 10,50"));
    }

    @Test
    void builderEquivalenteAoPtBrDevolveAConstante() {
        assertSame(FormatadorMonetario.PT_BR, FormatadorMonetario.builder().build());
    }

    @Test
    void builderRejeitaConfiguracoesInconsistentesComMensagemExata() {
        IllegalArgumentException milharIgualDecimal = assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.builder()
                        .agrupamentoMilhar(AgrupamentoMilharMonetario.PONTO)
                        .separadorDecimal(SeparadorDecimalMonetario.PONTO)
                        .build());
        assertEquals("O separador de milhar não pode ser idêntico ao separador decimal.", milharIgualDecimal.getMessage());

        IllegalArgumentException sinalSemSimbolo = assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.builder()
                        .exibicaoSimbolo(ExibicaoSimboloMonetario.NENHUM)
                        .formatoNegativo(FormatoNegativoMonetario.SINAL_APOS_O_SIMBOLO)
                        .build());
        assertEquals("SINAL_APOS_O_SIMBOLO exige exibição de símbolo ou código de moeda.", sinalSemSimbolo.getMessage());
    }

    @ParameterizedTest(name = "{0} lê [{1}] como {2}")
    @CsvSource(
            delimiter = '|',
            value = {
                "PT_BR|R$ 0,00|0.00",
                "PT_BR|R$ 1.234,56|1234.56",
                "PT_BR|-R$ 1.234,56|-1234.56",
                "PT_BR|R$ 1.000.000,00|1000000.00",
                "PT_BR|R$ 0,05|0.05",
                "CONTABIL_PT_BR|(R$ 1.234,56)|-1234.56",
                "CONTABIL_PT_BR|R$ 1.234,56|1234.56",
                "NUMERO_PT_BR|1.234,56|1234.56",
                "NUMERO_PT_BR|-1.234,56|-1234.56",
                "SPED|1234,56|1234.56",
                "SPED|0,00|0.00",
                "DECIMAL_PONTO|1234.56|1234.56",
                "DECIMAL_PONTO|-1234.56|-1234.56"
            })
    void leMoedaComVetoresCongelados(String nome, String texto, String esperado) {
        assertEquals(Real.de(esperado), perfil(nome).lerReais(texto));
    }

    @ParameterizedTest(name = "{0} rejeita [{1}]")
    @CsvSource(
            delimiter = '|',
            value = {
                "PT_BR|R$ 1234,56",
                "PT_BR|R$ 1.23,56",
                "PT_BR|R$ 1.2345,56",
                "PT_BR|R$ 01.234,56",
                "PT_BR|R$ 1.234,5",
                "PT_BR|R$ 1.234,567",
                "PT_BR|R$ 1.234.56",
                "PT_BR|R$1.234,56",
                "PT_BR|1.234,56",
                "PT_BR|R$ ,56",
                "PT_BR|R$ 1.234,",
                "PT_BR|R$ 1.234,5a",
                "PT_BR|R$ ٣,00",
                "PT_BR|(R$ 1.234,56)",
                "PT_BR|R$ -1.234,56",
                "PT_BR|+R$ 1.234,56",
                "CONTABIL_PT_BR|-R$ 1.234,56",
                "CONTABIL_PT_BR|(R$ 1.234,56",
                "SPED|-1234,56",
                "SPED|+1234,56",
                "SPED|(1234,56)",
                "SPED|1.234,56",
                "DECIMAL_PONTO|1234,56",
                "DECIMAL_PONTO|01234.56"
            })
    void rejeitaLeituraForaDaMolduraComMensagemExata(String nome, String texto) {
        IllegalArgumentException e =
                assertThrowsExactly(IllegalArgumentException.class, () -> perfil(nome).lerReais(texto));
        assertEquals(MSG_FORMATO, e.getMessage());
    }

    @Test
    void rejeitaTextoVazioOuMaiorQueOLimiteDeLeitura() {
        for (String texto : new String[] {"", repetir('9', 129)}) {
            IllegalArgumentException e = assertThrowsExactly(
                    IllegalArgumentException.class, () -> FormatadorMonetario.PT_BR.lerReais(texto));
            assertEquals(MSG_TEXTO_INVALIDO, e.getMessage());
        }
    }

    @Test
    void rejeitaZeroComSinalNegativoOuParenteses() {
        assertEquals(
                MSG_ZERO_NEGATIVO,
                assertThrowsExactly(
                                IllegalArgumentException.class, () -> FormatadorMonetario.PT_BR.lerReais("-R$ 0,00"))
                        .getMessage());
        assertEquals(
                MSG_ZERO_NEGATIVO,
                assertThrowsExactly(
                                IllegalArgumentException.class,
                                () -> FormatadorMonetario.CONTABIL_PT_BR.lerReais("(R$ 0,00)"))
                        .getMessage());
    }

    @Test
    void rejeitaMaisDe38DigitosSignificativosComMensagemExata() {
        String trintaENove = "R$ 1" + repetir('0', 36) + "0,00";
        // 1 + 36 zeros + 0 + 2 casas = 40 dígitos, 40 significativos > 38
        IllegalArgumentException e = assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.builder()
                        .agrupamentoMilhar(AgrupamentoMilharMonetario.NENHUM)
                        .build()
                        .lerReais(trintaENove));
        assertEquals(MSG_PRECISAO, e.getMessage());
    }

    @Test
    void aceitaExatamente38DigitosSignificativos() {
        String texto = "R$ " + repetir('9', 36) + ",99";
        Real lido = FormatadorMonetario.builder()
                .agrupamentoMilhar(AgrupamentoMilharMonetario.NENHUM)
                .build()
                .lerReais(texto);
        assertEquals(repetir('9', 36) + ".99", lido.getValor().toPlainString());
    }

    @Test
    void spedRejeitaNegativoNaFormatacao() {
        IllegalArgumentException e = assertThrowsExactly(
                IllegalArgumentException.class, () -> FormatadorMonetario.SPED.formatar(Real.de("-0.01")));
        assertEquals(MSG_SPED_NEGATIVO, e.getMessage());
    }

    @Test
    void leituraMoedaSemCasasEComTresCasas() {
        Moeda iene = Moeda.deIso("JPY", 0);
        Moeda dinar = Moeda.deIso("KWD", 3);
        assertEquals(QuantiaMonetaria.de("1234", iene), FormatadorMonetario.NUMERO_PT_BR.lerMoeda("1.234", iene));
        assertThrowsExactly(
                IllegalArgumentException.class, () -> FormatadorMonetario.NUMERO_PT_BR.lerMoeda("1.234,0", iene));
        assertEquals(
                QuantiaMonetaria.de("-1234.567", dinar), FormatadorMonetario.NUMERO_PT_BR.lerMoeda("-1.234,567", dinar));
    }

    @Test
    void leituraPreservaAPoliticaDeArredondamentoSolicitada() {
        Real lido = FormatadorMonetario.PT_BR.lerReais("R$ 10,00", MetodoArredondamento.TRUNCAMENTO);
        assertSame(MetodoArredondamento.TRUNCAMENTO, lido.getArredondamento());
    }

    private static String repetir(char c, int vezes) {
        StringBuilder sb = new StringBuilder(vezes);
        for (int i = 0; i < vezes; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
