package io.github.brasil4j.kotlin.financas

import io.github.brasil4j.financas.Dinheiro
import io.github.brasil4j.financas.Dolar
import io.github.brasil4j.financas.Euro
import io.github.brasil4j.financas.ExtensoMonetario
import io.github.brasil4j.financas.FormatadorMonetario
import io.github.brasil4j.financas.MetodoArredondamento
import io.github.brasil4j.financas.Moeda
import io.github.brasil4j.financas.Real
import java.math.BigDecimal
import java.math.MathContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

/**
 * Caracterização (TQ-2) de toda chamada Kotlin que usa argumento padrão em `Financas.kt` (Spec 015, T013):
 * os resultados congelados aqui devem permanecer idênticos quando os argumentos padrão virarem sobrecargas.
 */
class FinancasChamadasCaracterizacaoTest {

    private val truncamento = MetodoArredondamento.TRUNCAMENTO
    private val iene = Moeda.deIso("JPY", 0)

    @Test
    fun `criacao de Real Dolar e Euro por texto e BigDecimal usa ABNT por padrao`() {
        assertSame(MetodoArredondamento.ABNT_NBR_5891, "2.345".reais().arredondamento)
        assertEquals("2.34", "2.345".reais().valor.toPlainString())
        assertEquals("2.35", "2.345".reais(MetodoArredondamento.FINANCEIRO).valor.toPlainString())
        assertEquals("2.34", BigDecimal("2.345").reais().valor.toPlainString())
        assertEquals("2.35", BigDecimal("2.345").reais(MetodoArredondamento.FINANCEIRO).valor.toPlainString())
        assertEquals("2.34", "2.345".dolares().valor.toPlainString())
        assertEquals("2.35", "2.345".dolares(MetodoArredondamento.FINANCEIRO).valor.toPlainString())
        assertEquals("2.34", BigDecimal("2.345").dolares().valor.toPlainString())
        assertEquals("2.35", BigDecimal("2.345").dolares(MetodoArredondamento.FINANCEIRO).valor.toPlainString())
        assertEquals("2.34", "2.345".euros().valor.toPlainString())
        assertEquals("2.35", "2.345".euros(MetodoArredondamento.FINANCEIRO).valor.toPlainString())
        assertEquals("2.34", BigDecimal("2.345").euros().valor.toPlainString())
        assertEquals("2.35", BigDecimal("2.345").euros(MetodoArredondamento.FINANCEIRO).valor.toPlainString())
        assertSame(truncamento, "1.00".reais(arredondamento = truncamento).arredondamento)
    }

    @Test
    fun `criacao por inteiros e centavos retem a politica informada ou a padrao`() {
        assertEquals("1050.00", 1050L.reaisInteiros().valor.toPlainString())
        assertEquals("1050.00", 1050.reaisInteiros(truncamento).valor.toPlainString())
        assertSame(truncamento, 1050L.reaisInteiros(truncamento).arredondamento)
        assertEquals("10.50", 1050L.centavosReais().valor.toPlainString())
        assertSame(truncamento, 1050L.centavosReais(truncamento).arredondamento)
        assertEquals("1050.00", 1050L.dolaresInteiros().valor.toPlainString())
        assertEquals("1050.00", 1050.dolaresInteiros(truncamento).valor.toPlainString())
        assertEquals("10.50", 1050L.centavosDolares().valor.toPlainString())
        assertSame(truncamento, 1050L.centavosDolares(truncamento).arredondamento)
        assertEquals("1050.00", 1050L.eurosInteiros().valor.toPlainString())
        assertEquals("1050.00", 1050.eurosInteiros(truncamento).valor.toPlainString())
        assertEquals("10.50", 1050L.centavosEuros().valor.toPlainString())
        assertSame(truncamento, 1050L.centavosEuros(truncamento).arredondamento)
    }

    @Test
    fun `emMoeda interpreta texto e BigDecimal com e sem politica`() {
        assertEquals("100", "100".emMoeda(iene).valor.toPlainString())
        assertEquals("100", BigDecimal("100").emMoeda(iene).valor.toPlainString())
        assertSame(truncamento, "100".emMoeda(iene, truncamento).arredondamento)
        assertSame(truncamento, BigDecimal("100").emMoeda(iene, truncamento).arredondamento)
        assertSame(MetodoArredondamento.ABNT_NBR_5891, "100".emMoeda(iene).arredondamento)
    }

    @Test
    fun `percentual aplica acrescenta desconta e calcula base por dentro com a politica do receptor ou a informada`() {
        val base = "23.45".reais(truncamento)
        val dezPorCento = 10.porCento()
        assertEquals("2.34", base.aplicar(dezPorCento).valor.toPlainString())
        assertEquals("2.35", base.aplicar(dezPorCento, MetodoArredondamento.FINANCEIRO).valor.toPlainString())
        assertEquals("25.79", base.acrescentar(dezPorCento).valor.toPlainString())
        assertEquals("25.80", base.acrescentar(dezPorCento, MetodoArredondamento.FINANCEIRO).valor.toPlainString())
        assertEquals("21.11", base.descontar(dezPorCento).valor.toPlainString())
        assertEquals("21.10", base.descontar(dezPorCento, MetodoArredondamento.FINANCEIRO).valor.toPlainString())
        assertEquals("26.05", base.basePorDentro(dezPorCento).valor.toPlainString())
        assertEquals("26.06", base.basePorDentro(dezPorCento, MetodoArredondamento.PARA_CIMA).valor.toPlainString())
        assertSame(truncamento, base.aplicar(dezPorCento).arredondamento)
        assertSame(MetodoArredondamento.FINANCEIRO, base.aplicar(dezPorCento, MetodoArredondamento.FINANCEIRO).arredondamento)
    }

    @Test
    fun `calculo financeiro aceita bloco sozinho com arredondamento ou com arredondamento e precisao`() {
        val umTerco: (MathContext) -> BigDecimal = { mc -> BigDecimal.ONE.divide(BigDecimal(3), mc) }
        assertEquals("0.33", calcularReais(bloco = umTerco).valor.toPlainString())
        assertEquals("0.34", calcularReais(MetodoArredondamento.PARA_CIMA, bloco = umTerco).valor.toPlainString())
        assertEquals("0.34", calcularReais(MetodoArredondamento.PARA_CIMA, MathContext.DECIMAL64, umTerco).valor.toPlainString())
        assertEquals("0.33", calcularDolares { mc -> BigDecimal.ONE.divide(BigDecimal(3), mc) }.valor.toPlainString())
        assertEquals(
            "0.34",
            calcularDolares(MetodoArredondamento.PARA_CIMA) { mc -> BigDecimal.ONE.divide(BigDecimal(3), mc) }
                .valor.toPlainString()
        )
        assertEquals("0.33", calcularEuros { mc -> BigDecimal.ONE.divide(BigDecimal(3), mc) }.valor.toPlainString())
        assertEquals(
            "0.34",
            calcularEuros(MetodoArredondamento.PARA_CIMA) { mc -> BigDecimal.ONE.divide(BigDecimal(3), mc) }
                .valor.toPlainString()
        )
        assertEquals(
            "0.33",
            calcularEmMoeda(Moeda.EUR) { mc -> BigDecimal.ONE.divide(BigDecimal(3), mc) }.valor.toPlainString()
        )
        assertEquals(
            "0.34",
            calcularEmMoeda(Moeda.EUR, MetodoArredondamento.PARA_CIMA) { mc -> BigDecimal.ONE.divide(BigDecimal(3), mc) }
                .valor.toPlainString()
        )
        assertEquals(
            "0.3",
            calcularEmMoeda(Moeda.deIso("BRX", 1), MetodoArredondamento.TRUNCAMENTO, MathContext.DECIMAL64) { mc ->
                BigDecimal.ONE.divide(BigDecimal(3), mc)
            }.valor.toPlainString()
        )
    }

    @Test
    fun `apresentacao usa PT_BR e extenso padrao quando omitida`() {
        val valor = "1234.56".reais()
        assertEquals("R$ 1.234,56", valor.formatar())
        assertEquals("1.234,56", valor.formatar(FormatadorMonetario.NUMERO_PT_BR))
        assertEquals("mil duzentos e trinta e quatro reais e cinquenta e seis centavos", valor.porExtenso())
        assertEquals(
            "menos um real",
            "-1.00".reais().porExtenso(ExtensoMonetario.COM_SINAL_MENOS)
        )
    }

    @Test
    fun `leitura usa PT_BR e ABNT quando omitidos`() {
        assertEquals("1234.56".reais(), "R$ 1.234,56".lerReais())
        assertEquals("1234.56".reais(), "1.234,56".lerReais(FormatadorMonetario.NUMERO_PT_BR))
        assertSame(truncamento, "R$ 1,00".lerReais(FormatadorMonetario.PT_BR, truncamento).arredondamento)
        assertEquals("10.00".dolares(), "US$ 10,00".lerDolares())
        assertEquals("10.00".dolares(), "10,00".lerDolares(FormatadorMonetario.NUMERO_PT_BR))
        assertSame(truncamento, "US$ 10,00".lerDolares(FormatadorMonetario.PT_BR, truncamento).arredondamento)
        assertEquals("10.00".euros(), "€ 10,00".lerEuros())
        assertEquals("10.00".euros(), "10,00".lerEuros(FormatadorMonetario.NUMERO_PT_BR))
        assertSame(truncamento, "€ 10,00".lerEuros(FormatadorMonetario.PT_BR, truncamento).arredondamento)
        assertEquals("10.00".reais(), "R$ 10,00".lerMoeda(Moeda.BRL))
        assertEquals("10.00".reais(), "10,00".lerMoeda(Moeda.BRL, FormatadorMonetario.NUMERO_PT_BR))
        assertSame(truncamento, "R$ 10,00".lerMoeda(Moeda.BRL, FormatadorMonetario.PT_BR, truncamento).arredondamento)
    }

    @Test
    fun `leitura SPED e posicional usam ABNT quando a politica e omitida`() {
        assertEquals("1234.56".reais(), "1234,56".lerReaisSped())
        assertSame(truncamento, "1234,56".lerReaisSped(truncamento).arredondamento)
        assertEquals("1234.56".reais(), "000000000123456".lerReaisPosicional(15))
        assertSame(truncamento, "000000000123456".lerReaisPosicional(15, truncamento).arredondamento)
        assertEquals("1234.56".dolares(), "000000000123456".lerDolaresPosicional(15))
        assertSame(truncamento, "000000000123456".lerDolaresPosicional(15, truncamento).arredondamento)
        assertEquals("1234.56".euros(), "000000000123456".lerEurosPosicional(15))
        assertSame(truncamento, "000000000123456".lerEurosPosicional(15, truncamento).arredondamento)
        assertEquals("1234".emMoeda(iene), "0000001234".lerMoedaPosicional(10, iene))
        assertSame(truncamento, "0000001234".lerMoedaPosicional(10, iene, truncamento).arredondamento)
    }

    @Test
    fun `tipos devolvidos pelas funcoes continuam sendo os subtipos canonicos`() {
        val real: Real = "1.00".reais()
        val dolar: Dolar = "1.00".dolares()
        val euro: Euro = "1.00".euros()
        val generico: Dinheiro = "1.00".emMoeda(Moeda.BRL)
        assertEquals(real, generico)
        assertEquals("USD", dolar.moeda.codigo)
        assertEquals("EUR", euro.moeda.codigo)
    }
}
