package io.github.brasil4j.financas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

/**
 * Diagnósticos estáticos (V.4, JA-6): cada local de eco listado em {@code research.md} R2 falha com mensagem
 * exata e estática; os dados do chamador (sentinelas {@code ZZZ}, {@code YYY} e {@code 19}) nunca aparecem.
 * Spec 015, T017.
 */
class EcoDiagnosticoTest {

    private static final Moeda ZZZ = Moeda.de("ZZZ", 2, "Z");
    private static final Moeda YYY = Moeda.de("YYY", 2, "Y");

    private static void exigirMensagemEstatica(Class<? extends Throwable> tipo, org.junit.jupiter.api.function.Executable acao,
            String esperada, String... sentinelas) {
        Throwable erro = assertThrowsExactly(tipo, acao);
        assertEquals(esperada, erro.getMessage());
        for (String sentinela : sentinelas) {
            assertFalse(erro.getMessage().contains(sentinela), "A mensagem ecoou " + sentinela);
        }
    }

    @Test
    void operacaoEntreMoedasDistintasNaoEcoaOsCodigos() {
        exigirMensagemEstatica(
                IllegalArgumentException.class,
                () -> QuantiaMonetaria.de("1", ZZZ).somarMesmaMoeda(Real.de("1")),
                "Operação inválida entre moedas distintas.",
                "ZZZ",
                "BRL");
    }

    @Test
    void conversaoComValorDeOutraMoedaNaoEcoaOsCodigos() {
        exigirMensagemEstatica(
                IllegalArgumentException.class,
                () -> TaxaCambio.umDolarEmReais("5").converter(QuantiaMonetaria.de("1", ZZZ)),
                "A moeda do valor diverge da moeda de origem da taxa.",
                "ZZZ",
                "USD");
    }

    @Test
    void conversaoBidirecionalForaDoParNaoEcoaOsCodigos() {
        TaxaCambio outraTaxa = TaxaCambio.de(ZZZ, YYY, "2");
        exigirMensagemEstatica(
                IllegalArgumentException.class,
                () -> Real.de("1").paraDolar(outraTaxa),
                "A taxa de câmbio não corresponde ao par de moedas informado.",
                "ZZZ",
                "YYY",
                "->");
    }

    @Test
    void baseDeOutraMoedaNaTabelaNaoEcoaOsCodigos() {
        TabelaProgressiva<Dinheiro> tabela =
                TabelaProgressiva.paraMoeda(Moeda.BRL).faixaAte("100.00", Percentual.ZERO).faixaAcima(Percentual.CEM);
        exigirMensagemEstatica(
                IllegalArgumentException.class,
                () -> tabela.apurar(QuantiaMonetaria.de("1", ZZZ)),
                "A moeda da base diverge da moeda da tabela.",
                "ZZZ",
                "BRL");
    }

    @Test
    void limiteDeOutraMoedaNoBuilderNaoEcoaOsCodigos() {
        exigirMensagemEstatica(
                IllegalArgumentException.class,
                () -> TabelaProgressiva.paraMoeda(Moeda.BRL).faixaAte(QuantiaMonetaria.de("1", ZZZ), Percentual.ZERO),
                "A moeda do limite diverge da moeda da tabela.",
                "ZZZ",
                "BRL");
    }

    @Test
    void moedaReservadaEmQuantiaMonetariaNaoEcoaOCodigo() {
        exigirMensagemEstatica(
                IllegalArgumentException.class,
                () -> QuantiaMonetaria.de("1", Moeda.BRL),
                "Use Real, Dolar, Euro ou Dinheiro.de para moedas dedicadas.",
                "BRL",
                "/2");
    }

    @Test
    void casasPercentuaisForaDoIntervaloNaoEcoamOInteiro() {
        TabelaProgressiva<Real> tabela =
                TabelaProgressiva.emReais().faixaAte("100.00", Percentual.ZERO).faixaAcima(Percentual.CEM);
        ApuracaoProgressiva<Real> apuracao = tabela.apurar(Real.de("200.00"));
        exigirMensagemEstatica(
                IllegalArgumentException.class,
                () -> apuracao.getAliquotaEfetiva(19, MetodoArredondamento.ABNT_NBR_5891),
                "A quantidade de casas percentuais deve estar entre 0 e 18.",
                "19");
    }
}
