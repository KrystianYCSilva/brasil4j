package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Fronteiras {@code N}/{@code N+1} de cada limite classificado em {@code research.md} R6 (invariantes,
 * derivados e políticas injetáveis), com mensagens exatas. Spec 015, T050.
 */
class LimitesFronteiraTest {

    private static String repetir(String trecho, int vezes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vezes; i++) {
            sb.append(trecho);
        }
        return sb.toString();
    }

    private static void rejeita(String mensagem, org.junit.jupiter.api.function.Executable acao) {
        assertEquals(mensagem, assertThrowsExactly(IllegalArgumentException.class, acao).getMessage());
    }

    @Test
    void precisaoMaximaDe38Digitos() {
        assertNotNull(Real.de(repetir("9", 36) + ".99"));
        assertThrowsExactly(IllegalArgumentException.class, () -> Real.de(repetir("9", 37) + ".99"));
        assertThrowsExactly(IllegalArgumentException.class, () -> Real.de(new BigDecimal(repetir("9", 39))));
    }

    @Test
    void casasDecimaisDe18() {
        assertEquals(18, Moeda.deIso("XXX", 18).getCasasDecimais());
        rejeita("As casas decimais devem estar entre 0 e 18.", () -> Moeda.deIso("XXX", 19));
        rejeita("As casas decimais devem estar entre 0 e 18.", () -> Moeda.deIso("XXX", -1));
    }

    @Test
    void tamanhoDoCodigoDe16() {
        assertEquals(16, Moeda.de(repetir("A", 16), 2, "X").getCodigo().length());
        rejeita(
                "O código da moeda deve conter entre 1 e 16 caracteres ASCII visíveis sem espaços.",
                () -> Moeda.de(repetir("A", 17), 2, "X"));
    }

    @Test
    void tamanhoDoSimboloDe16() {
        assertEquals(16, Moeda.de("TST", 2, repetir("S", 16)).getSimbolo().length());
        rejeita("O símbolo da moeda deve conter entre 1 e 16 caracteres.", () -> Moeda.de("TST", 2, repetir("S", 17)));
    }

    @Test
    void tamanhoDoNomeDoExtensoDe48() {
        GeneroGramatical genero = GeneroGramatical.MASCULINO;
        assertNotNull(VocabularioMoedaExtenso.semSubunidade(repetir("a", 48), "b", genero));
        rejeita(
                "O texto monetário informado possui comprimento inválido.",
                () -> VocabularioMoedaExtenso.semSubunidade(repetir("a", 49), "b", genero));
    }

    @Test
    void escalaDoFatorPercentualDe40() {
        assertNotNull(Percentual.deFator("0." + repetir("0", 39) + "1"));
        rejeita(
                "O fator percentual excede os limites suportados (precisão <= 38 e escala 0..40).",
                () -> Percentual.deFator("0." + repetir("0", 40) + "1"));
    }

    @Test
    void textoDecimalDe64Caracteres() {
        assertEquals("1.00", Real.de(repetir("0", 63) + "1").getValor().toPlainString());
        rejeita("Representação textual monetária inválida.", () -> Real.de(repetir("0", 64) + "1"));
    }

    @Test
    void larguraPosicionalDe1A64() {
        assertEquals(1, FormatadorPosicionalMonetario.deLargura(1).getLargura());
        assertEquals(64, FormatadorPosicionalMonetario.deLargura(64).getLargura());
        rejeita("A largura do campo posicional deve estar entre 1 e 64.", () -> FormatadorPosicionalMonetario.deLargura(65));
        rejeita("A largura do campo posicional deve estar entre 1 e 64.", () -> FormatadorPosicionalMonetario.deLargura(0));
    }

    @Test
    void leituraDe128Caracteres() {
        rejeita(
                "Representação textual monetária inválida para o formato configurado.",
                () -> FormatadorMonetario.PT_BR.lerReais(repetir("9", 128)));
        rejeita(
                "Representação textual monetária inválida.",
                () -> FormatadorMonetario.PT_BR.lerReais(repetir("9", 129)));
    }

    @Test
    void mathContextDe90Digitos() {
        assertNotNull(CalculadoraFinanceira.de(MetodoArredondamento.ABNT_NBR_5891, new MathContext(90)));
        rejeita(
                "A precisão do MathContext intermediário deve estar entre 1 e 90 dígitos.",
                () -> CalculadoraFinanceira.de(MetodoArredondamento.ABNT_NBR_5891, new MathContext(91)));
    }

    @Test
    void itensDeDistribuicaoDe10000ComRegraPadrao() {
        assertEquals(10_000, Real.de("100.00").ratear(10_000).size());
        String mensagem = "A quantidade de itens da distribuição está fora do limite permitido.";
        rejeita(mensagem, () -> Real.de("100.00").ratear(10_001));
        rejeita(mensagem, () -> Real.de("100.00").ratear(0));
        rejeita(mensagem, () -> Real.de("100.00").alocar(umaLista(10_001)));
        assertEquals(10_000, Real.de("100.00").alocar(umaLista(10_000)).size());
    }

    private static List<BigDecimal> umaLista(int tamanho) {
        BigDecimal[] pesos = new BigDecimal[tamanho];
        Arrays.fill(pesos, BigDecimal.ONE);
        return Arrays.asList(pesos);
    }

    @Test
    void itensDeDistribuicaoComRegraDoConsumidorEMensagemPropria() {
        RegraDominio<Integer> ate25mil = RegraDominio.de(n -> n <= 25_000, "Parcelas acima do limite do consumidor.");
        assertEquals(
                20_000,
                Real.de("1000000.00").ratear(20_000, PoliticaResiduo.PRIMEIRAS_PARCELAS, ate25mil).size());
        rejeita(
                "Parcelas acima do limite do consumidor.",
                () -> Real.de("1000000.00").ratear(25_001, PoliticaResiduo.PRIMEIRAS_PARCELAS, ate25mil));
        assertEquals(
                20_000,
                Real.de("1000000.00").alocar(umaLista(20_000), PoliticaResiduo.PRIMEIRAS_PARCELAS, ate25mil).size());
        rejeita(
                "Parcelas acima do limite do consumidor.",
                () -> Real.de("1000000.00").alocar(umaLista(25_001), PoliticaResiduo.PRIMEIRAS_PARCELAS, ate25mil));
    }

    @Test
    void regraDeItensNulaFalhaComNullPointerException() {
        assertThrowsExactly(
                NullPointerException.class,
                () -> Real.de("1.00").ratear(2, PoliticaResiduo.PRIMEIRAS_PARCELAS, null));
        assertThrowsExactly(
                NullPointerException.class,
                () -> Real.de("1.00").alocar(umaLista(2), PoliticaResiduo.PRIMEIRAS_PARCELAS, null));
    }

    @Test
    void tetoAbsolutoDeUmMilhaoValeMesmoComRegraPermissiva() {
        RegraDominio<Integer> permissiva = RegraDominio.aceitarTudo();
        String mensagem = "A quantidade de itens excede o teto absoluto permitido.";
        rejeita(
                mensagem,
                () -> Real.de("0.00").ratear(1_000_001, PoliticaResiduo.PRIMEIRAS_PARCELAS, permissiva));
        rejeita(
                "A quantidade de itens deve ser positiva.",
                () -> Real.de("0.00").ratear(0, PoliticaResiduo.PRIMEIRAS_PARCELAS, permissiva));
        assertEquals(
                1_000_000,
                Real.ZERO.ratear(1_000_000, PoliticaResiduo.PRIMEIRAS_PARCELAS, permissiva).size());
    }

    @Test
    void alocarValidaOTamanhoAntesDeCopiarEConfereDeNovoDepois() {
        List<BigDecimal> enorme = new AbstractList<BigDecimal>() {
            @Override
            public BigDecimal get(int indice) {
                throw new AssertionError("A lista não pode ser percorrida antes de validar o tamanho.");
            }

            @Override
            public int size() {
                return 2_000_000;
            }
        };
        rejeita(
                "A quantidade de itens da distribuição está fora do limite permitido.",
                () -> Real.de("1.00").alocar(enorme));
        List<BigDecimal> mutante = new AbstractList<BigDecimal>() {
            @Override
            public BigDecimal get(int indice) {
                return BigDecimal.ONE;
            }

            @Override
            public int size() {
                return 2;
            }

            @Override
            public Object[] toArray() {
                return new Object[] {BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE};
            }
        };
        rejeita("A lista de pesos foi alterada durante a alocação.", () -> Real.de("1.00").alocar(mutante));
    }

    @Test
    void faixasLimitadasDe999ComFaixaAbertaForaDaContagem() {
        TabelaProgressiva.Builder<Real> builder = TabelaProgressiva.emReais();
        for (int i = 1; i <= 999; i++) {
            builder.faixaAte(i + ".00", Percentual.ZERO);
        }
        rejeita(
                "A quantidade de faixas da tabela progressiva está fora do limite permitido.",
                () -> builder.faixaAte("1000.00", Percentual.ZERO));
        TabelaProgressiva<Real> tabela = builder.faixaAcima(Percentual.CEM);
        assertEquals(1_000, tabela.getFaixas().size());
    }

    @Test
    void faixasComRegraDoConsumidorMensagemPropriaETetoAbsoluto() {
        RegraDominio<Integer> ate1500 = RegraDominio.de(n -> n <= 1_500, "Faixas acima do limite do consumidor.");
        TabelaProgressiva.Builder<Real> builder = TabelaProgressiva.emReais().regraFaixas(ate1500);
        for (int i = 1; i <= 1_500; i++) {
            builder.faixaAte(i + ".00", Percentual.ZERO);
        }
        rejeita("Faixas acima do limite do consumidor.", () -> builder.faixaAte("1501.00", Percentual.ZERO));
        assertEquals(1_501, builder.faixaAcima(Percentual.CEM).getFaixas().size());
    }
}
