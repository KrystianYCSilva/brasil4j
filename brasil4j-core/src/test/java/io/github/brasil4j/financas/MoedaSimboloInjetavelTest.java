package io.github.brasil4j.financas;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Regra de símbolo injetável (DQ-16, D-02): o consumidor amplia ou restringe o repertório sem editar a
 * biblioteca, e as invariantes de representação ({@code 1..16} unidades UTF-16, sem substituto isolado)
 * valem antes de qualquer regra. Spec 015, T032.
 */
class MoedaSimboloInjetavelTest {

    private static final String EMOJI = new String(Character.toChars(0x1FA99));
    private static final RegraDominio<String> ACEITA_TUDO = RegraDominio.aceitarTudo();

    @Test
    void moedaComEmojiCriadaPorRegraDoConsumidorCirculaPorDinheiroEFormatador() {
        Moeda moeda = Moeda.de("XCN", 2, EMOJI, ACEITA_TUDO);
        Dinheiro valor = Dinheiro.de("1234.56", moeda);

        assertEquals(EMOJI, valor.getMoeda().getSimbolo());
        assertEquals(EMOJI + " 1.234,56", FormatadorMonetario.PT_BR.formatar(valor));
        assertEquals(valor, FormatadorMonetario.PT_BR.lerMoeda(EMOJI + " 1.234,56", moeda));
        assertEquals(valor.somarMesmaMoeda(valor), Dinheiro.de("2469.12", moeda));
    }

    @Test
    void extensoDaMoedaComEmojiExigeVocabularioRegistradoAntes() {
        Moeda moeda = Moeda.de("XCN", 2, EMOJI, ACEITA_TUDO);
        Dinheiro valor = Dinheiro.de("1.00", moeda);
        assertThrowsExactly(IllegalArgumentException.class, () -> ExtensoMonetario.PADRAO.formatar(valor));

        ExtensoMonetario extenso = ExtensoMonetario.PADRAO.comVocabulario(
                moeda,
                VocabularioMoedaExtenso.comSubunidade(
                        "moeda", "moedas", GeneroGramatical.FEMININO, "centavo", "centavos", GeneroGramatical.MASCULINO));
        assertEquals("uma moeda", extenso.formatar(valor));
    }

    @Test
    void regraDoConsumidorPodeRestringirOPadrao() {
        RegraDominio<String> somenteAscii = RegraDominio.de(
                simbolo -> simbolo.chars().allMatch(c -> c < 0x80), "O símbolo deve ser ASCII.");
        IllegalArgumentException erro = assertThrowsExactly(
                IllegalArgumentException.class, () -> Moeda.de("TST", 2, "€", somenteAscii));
        assertEquals("O símbolo deve ser ASCII.", erro.getMessage());
        assertEquals("T$", Moeda.de("TST", 2, "T$", somenteAscii).getSimbolo());
    }

    @Test
    void regraDoConsumidorPodeAmpliarOPadraoSemEditarABiblioteca() {
        RegraDominio<String> padraoMaisEmoji = simbolo -> simbolo.equals(EMOJI)
                ? Optional.empty()
                : LimitesMonetarios.REGRA_SIMBOLO_PADRAO.verificar(simbolo);
        assertEquals(EMOJI, Moeda.de("TST", 2, EMOJI, padraoMaisEmoji).getSimbolo());
        assertEquals("R$", Moeda.de("TST", 2, "R$", padraoMaisEmoji).getSimbolo());
        assertThrowsExactly(
                IllegalArgumentException.class, () -> Moeda.de("TST", 2, "​", padraoMaisEmoji));
    }

    @Test
    void regraPadraoComponivelPorConjuncaoComARegraDoConsumidor() {
        RegraDominio<String> padraoEMaiusculas =
                LimitesMonetarios.REGRA_SIMBOLO_PADRAO.e(RegraDominio.de(simbolo -> simbolo.equals(simbolo.toUpperCase(java.util.Locale.ROOT)), "Só maiúsculas."));
        assertEquals("US$", Moeda.de("TST", 2, "US$", padraoEMaiusculas).getSimbolo());
        IllegalArgumentException erro = assertThrowsExactly(
                IllegalArgumentException.class, () -> Moeda.de("TST", 2, "us$", padraoEMaiusculas));
        assertEquals("Só maiúsculas.", erro.getMessage());
    }

    @Test
    void mensagemPropriaDaRegraEhDevolvidaExatamenteComoEstaEPadraoUsaMensagemEstatica() {
        RegraDominio<String> propria = simbolo -> Optional.of("Mensagem própria do consumidor.");
        IllegalArgumentException erro =
                assertThrowsExactly(IllegalArgumentException.class, () -> Moeda.de("TST", 2, "X", propria));
        assertEquals("Mensagem própria do consumidor.", erro.getMessage());

        IllegalArgumentException padrao =
                assertThrowsExactly(IllegalArgumentException.class, () -> Moeda.de("TST", 2, EMOJI));
        assertEquals("O símbolo da moeda contém caractere fora do repertório permitido.", padrao.getMessage());
    }

    @Test
    void excecaoLancadaPelaRegraPropagaSemAlteracao() {
        IllegalStateException origem = new IllegalStateException("falha da regra");
        RegraDominio<String> lancadora = simbolo -> {
            throw origem;
        };
        IllegalStateException erro =
                assertThrowsExactly(IllegalStateException.class, () -> Moeda.de("TST", 2, "X", lancadora));
        assertSame(origem, erro);
    }

    @Test
    void regraQueDevolveNuloEhRejeitadaComMensagemEstatica() {
        RegraDominio<String> nula = simbolo -> null;
        IllegalArgumentException erro =
                assertThrowsExactly(IllegalArgumentException.class, () -> Moeda.de("TST", 2, "X", nula));
        assertEquals("A regra de símbolo devolveu um resultado nulo.", erro.getMessage());
    }

    @Test
    void invariantesDeRepresentacaoValemAntesDeQualquerRegra() {
        IllegalArgumentException vazio =
                assertThrowsExactly(IllegalArgumentException.class, () -> Moeda.de("TST", 2, "", ACEITA_TUDO));
        assertEquals("O símbolo da moeda deve conter entre 1 e 16 caracteres.", vazio.getMessage());

        IllegalArgumentException longo = assertThrowsExactly(
                IllegalArgumentException.class, () -> Moeda.de("TST", 2, "12345678901234567", ACEITA_TUDO));
        assertEquals("O símbolo da moeda deve conter entre 1 e 16 caracteres.", longo.getMessage());
        assertEquals("1234567890123456", Moeda.de("TST", 2, "1234567890123456", ACEITA_TUDO).getSimbolo());

        IllegalArgumentException substituto = assertThrowsExactly(
                IllegalArgumentException.class, () -> Moeda.de("TST", 2, "A\uD83DB", ACEITA_TUDO));
        assertEquals("O símbolo da moeda contém surrogate Unicode isolado inválido.", substituto.getMessage());
    }

    @Test
    void regraPermissivaNaoRelaxaOCodigoNemAsCasas() {
        assertThrowsExactly(IllegalArgumentException.class, () -> Moeda.de("T S", 2, "X", ACEITA_TUDO));
        assertThrowsExactly(IllegalArgumentException.class, () -> Moeda.de("TST", 19, "X", ACEITA_TUDO));
    }

    @Test
    void argumentosNulosFalhamComMensagemEstatica() {
        assertEquals(
                "A regra de símbolo não pode ser nula.",
                assertThrowsExactly(NullPointerException.class, () -> Moeda.de("TST", 2, "X", null)).getMessage());
        assertEquals(
                "O símbolo da moeda não pode ser nulo.",
                assertThrowsExactly(NullPointerException.class, () -> Moeda.de("TST", 2, null, ACEITA_TUDO))
                        .getMessage());
        assertEquals(
                "O código da moeda não pode ser nulo.",
                assertThrowsExactly(NullPointerException.class, () -> Moeda.de(null, 2, "X", ACEITA_TUDO))
                        .getMessage());
    }

    @ParameterizedTest(name = "símbolo com espaço ambíguo [{index}] é rejeitado pelo formatador, não pela moeda")
    @ValueSource(strings = {"X Y", "X Y", "X Y", "X Y", "X Y", "X Y", "X Y", "X　Y", " X", "X "})
    void simboloComEspacoUnicodeNaoAsciiOuNasBordasEhRejeitadoNoFormatadorDeFormaPortavelEntreJdks(String simbolo) {
        // Lista explícita de espaços (sem Character.getType): idêntica em JDK 8 e 21 (IV.1). A moeda os aceita só
        // por regra do consumidor; o formatador continua rejeitando a moldura ambígua.
        Moeda moeda = Moeda.de("ESP", 2, simbolo, ACEITA_TUDO);
        assertThrowsExactly(
                IllegalArgumentException.class,
                () -> FormatadorMonetario.PT_BR.formatar(Dinheiro.exato("42.10", moeda)));
        assertThrowsExactly(
                IllegalArgumentException.class, () -> FormatadorMonetario.PT_BR.lerMoeda("X 42,10", moeda));
        assertEquals("42,10", FormatadorMonetario.NUMERO_PT_BR.formatar(Dinheiro.exato("42.10", moeda)));
    }

    @Test
    void instantaneoDeMoedaDoConsumidorUsaORepertorioPadrao() {
        Moeda consumidor = new Moeda() {
            @Override
            public String getCodigo() {
                return "XCN";
            }

            @Override
            public int getCasasDecimais() {
                return 2;
            }

            @Override
            public String getSimbolo() {
                return EMOJI;
            }
        };
        IllegalArgumentException erro =
                assertThrowsExactly(IllegalArgumentException.class, () -> Dinheiro.de("1.00", consumidor));
        assertEquals("O símbolo da moeda contém caractere fora do repertório permitido.", erro.getMessage());
        // Para outro repertório o consumidor recria a moeda com a própria regra.
        Moeda recriada = Moeda.de(consumidor.getCodigo(), consumidor.getCasasDecimais(), consumidor.getSimbolo(), ACEITA_TUDO);
        assertEquals("XCN", Dinheiro.de("1.00", recriada).getMoeda().getCodigo());
    }
}
