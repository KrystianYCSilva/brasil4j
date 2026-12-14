package io.github.brasil4j.exemplos.kotlin

import io.github.brasil4j.financas.ExtensoMonetario
import io.github.brasil4j.financas.FormatadorMonetario
import io.github.brasil4j.kotlin.financas.formatar
import io.github.brasil4j.kotlin.financas.formatarContabilPtBr
import io.github.brasil4j.kotlin.financas.formatarPosicional
import io.github.brasil4j.kotlin.financas.formatarPtBr
import io.github.brasil4j.kotlin.financas.formatarSped
import io.github.brasil4j.kotlin.financas.lerReais
import io.github.brasil4j.kotlin.financas.lerReaisPosicional
import io.github.brasil4j.kotlin.financas.lerReaisSped
import io.github.brasil4j.kotlin.financas.porExtenso
import io.github.brasil4j.kotlin.financas.reais
import io.github.brasil4j.kotlin.financas.unaryMinus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Exemplos idiomáticos em Kotlin para formatação monetária (`pt-BR`, contábil, `SPED`, `CNAB`) e valor por extenso.
 */
@DisplayName("Exemplos Kotlin · Formatação Monetária e Valor por Extenso")
class FormatacaoExtensoKotlinExemplosTest {

    @Test
    @DisplayName("Extensões fluentes de formatação, leitura estrita e valor por extenso")
    fun exemploFormatacaoLeituraEExtensoEmKotlin() {
        val total = "1234.56".reais()
        val estorno = -total

        assertEquals("R$ 1.234,56", total.formatarPtBr())
        assertEquals("(R$ 1.234,56)", estorno.formatarContabilPtBr())
        assertEquals("1234,56", total.formatarSped())
        assertEquals("1234.56", total.formatar(FormatadorMonetario.DECIMAL_PONTO))
        assertEquals("000000000123456", total.formatarPosicional(15))

        assertEquals(total, "R$ 1.234,56".lerReais())
        assertEquals(estorno, "(R$ 1.234,56)".lerReais(FormatadorMonetario.CONTABIL_PT_BR))
        assertEquals(total, "1234,56".lerReaisSped())
        assertEquals(total, "000000000123456".lerReaisPosicional(15))

        assertEquals(
            "mil duzentos e trinta e quatro reais e cinquenta e seis centavos",
            total.porExtenso()
        )
        assertEquals(
            "menos mil duzentos e trinta e quatro reais e cinquenta e seis centavos",
            estorno.porExtenso(ExtensoMonetario.COM_SINAL_MENOS)
        )
    }

    @Test
    @DisplayName("Desempate para o par antes da escrita de um campo xs:decimal")
    fun `formata campo decimal XML`() {
        val decimalXml = FormatadorMonetario.DECIMAL_PONTO
        assertEquals("1.00", "1.005".reais().formatar(decimalXml))
        assertEquals("1.02", "1.015".reais().formatar(decimalXml))
        assertEquals("-1.02", "-1.015".reais().formatar(decimalXml))
        assertEquals("-1.00", "-1.005".reais().formatar(decimalXml))
        assertEquals("1.01", "1.0051".reais().formatar(decimalXml))
    }
}
