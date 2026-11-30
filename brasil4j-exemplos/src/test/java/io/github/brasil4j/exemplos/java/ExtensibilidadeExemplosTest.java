package io.github.brasil4j.exemplos.java;

import io.github.brasil4j.financas.ConversaoMonetaria;
import io.github.brasil4j.financas.CriterioResiduo;
import io.github.brasil4j.financas.Dinheiro;
import io.github.brasil4j.financas.Dolar;
import io.github.brasil4j.financas.FormatadorMonetario;
import io.github.brasil4j.financas.FormatoNegativoMonetario;
import io.github.brasil4j.financas.Moeda;
import io.github.brasil4j.financas.Percentual;
import io.github.brasil4j.financas.PoliticaResiduo;
import io.github.brasil4j.financas.Real;
import io.github.brasil4j.financas.RegraDominio;
import io.github.brasil4j.financas.TabelaProgressiva;
import io.github.brasil4j.financas.TaxaCambio;
import io.github.brasil4j.financas.VocabularioMoedaExtenso;
import io.github.brasil4j.geografia.Uf;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Exemplos de extensibilidade do módulo monetário (Spec 015, quickstart) como testes (TQ-8). */
class ExtensibilidadeExemplosTest {

    @Test
    void moedaDeterministicaERegraDeSimboloDoConsumidor() {
        Moeda usd = Moeda.deJdk(Currency.getInstance("USD"), 2);
        assertSame(Moeda.USD, usd);
        assertEquals("JPY", Moeda.deJdk(Currency.getInstance("JPY"), 0).getSimbolo());

        Moeda bra = Moeda.de("BRX", 2, "R$");
        Moeda outra = Moeda.de("BRX", 2, "BRX");
        assertEquals(true, Moeda.mesmaMoeda(bra, outra));

        RegraDominio<String> aceitaEmoji = RegraDominio.aceitarTudo();
        Moeda moeda = Moeda.de("XCN", 2, new String(Character.toChars(0x1FA99)), aceitaEmoji);
        assertEquals("XCN", moeda.getCodigo());
    }

    @Test
    void nulosEMensagensEstaticas() {
        assertThrows(NullPointerException.class, () -> Real.de((String) null));
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class, () -> Real.de("1").somarMesmaMoeda(Dolar.de("1")));
        assertEquals("Operação inválida entre moedas distintas.", erro.getMessage());
    }

    @Test
    void cambioDoConsumidorComSpread() {
        TaxaCambio ptax = TaxaCambio.umDolarEmReais("5.00");
        ConversaoMonetaria comSpread = (valor, destino, arr) ->
                ptax.converter(valor, arr).multiplicar(new BigDecimal("0.99"), arr);
        Dinheiro reais = Dolar.de("10").converter(comSpread, Moeda.BRL);
        assertEquals(Real.de("49.50"), reais);
    }

    @Test
    void criterioDeResiduoDoConsumidorEPoliticasDeLimite() {
        CriterioResiduo ultimoPrimeiro = (restos, unidades) -> {
            int[] escolhidos = new int[unidades];
            for (int i = 0; i < unidades; i++) {
                escolhidos[i] = restos.length - 1 - i;
            }
            return escolhidos;
        };
        List<Real> partes = Real.de("100.00").ratear(3, ultimoPrimeiro);
        assertEquals(Arrays.asList(Real.de("33.33"), Real.de("33.33"), Real.de("33.34")), partes);
        assertEquals(
                Real.de("100.00").ratear(3, PoliticaResiduo.ULTIMAS_PARCELAS),
                partes);

        assertEquals(
                20_000,
                Real.de("1000000.00")
                        .ratear(20_000, PoliticaResiduo.PRIMEIRAS_PARCELAS,
                                RegraDominio.de(n -> n <= 25_000, "Parcelas acima do limite do consumidor."))
                        .size());
        TabelaProgressiva<Real> tabela = TabelaProgressiva.emReais()
                .regraFaixas(RegraDominio.de(n -> n <= 1_500, "Faixas acima do limite do consumidor."))
                .faixaAte("2000.00", Percentual.de("0"))
                .faixaAcima(Percentual.de("10"));
        assertEquals(2, tabela.getFaixas().size());
    }

    @Test
    void spedSemSinalPorEnumEExtensoComSubunidadeOpcional() {
        FormatadorMonetario sped = FormatadorMonetario.builder()
                .exibicaoSimbolo(io.github.brasil4j.financas.ExibicaoSimboloMonetario.NENHUM)
                .agrupamentoMilhar(io.github.brasil4j.financas.AgrupamentoMilharMonetario.NENHUM)
                .separadorDecimal(io.github.brasil4j.financas.SeparadorDecimalMonetario.VIRGULA)
                .formatoNegativo(FormatoNegativoMonetario.REJEITADO)
                .build();
        assertSame(FormatadorMonetario.SPED, sped);
        assertEquals(Optional.of("centavo"), VocabularioMoedaExtenso.BRL.getSubunidadeSingular());
    }

    @Test
    void ufPorSiglaExata() {
        assertEquals(Optional.of(Uf.SP), Uf.fromSigla("SP"));
        assertEquals(Optional.empty(), Uf.fromSigla("sp"));
    }
}
