package io.github.brasil4j.exemplos.kotlin

import io.github.brasil4j.financas.ConversaoMonetaria
import io.github.brasil4j.financas.CriterioResiduo
import io.github.brasil4j.financas.Moeda
import io.github.brasil4j.financas.PoliticaResiduo
import io.github.brasil4j.financas.RegraDominio
import io.github.brasil4j.financas.TaxaCambio
import io.github.brasil4j.kotlin.financas.dolares
import io.github.brasil4j.kotlin.financas.reais
import java.math.BigDecimal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Extensibilidade do módulo monetário em Kotlin (Spec 015, KF-3): lambdas SAM e uma regra compartilhada. */
class ExtensibilidadeKotlinExemplosTest {

    @Test
    fun `cambio com spread como lambda SAM de ConversaoMonetaria`() {
        val ptax = TaxaCambio.umDolarEmReais("5.00")
        val comSpread = ConversaoMonetaria { valor, _, arredondamento ->
            ptax.converter(valor, arredondamento).multiplicar(BigDecimal("0.99"), arredondamento)
        }
        assertEquals("49.50".reais(), "10.00".dolares().converter(comSpread, Moeda.BRL))
    }

    @Test
    fun `criterio de residuo como lambda SAM escolhe o ultimo elegivel`() {
        val ultimo = CriterioResiduo { restos, unidades -> IntArray(unidades) { restos.size - 1 - it } }
        assertEquals(
            listOf("33.33".reais(), "33.33".reais(), "33.34".reais()),
            "100.00".reais().ratear(3, ultimo)
        )
        assertEquals("100.00".reais().ratear(3, PoliticaResiduo.ULTIMAS_PARCELAS), "100.00".reais().ratear(3, ultimo))
    }

    @Test
    fun `regra de dominio compartilhada entre rateio e simbolo de moeda`() {
        val ateCem = RegraDominio.de<Int>({ it <= 100 }, "Mais de cem itens.")
        assertEquals(50, "100.00".reais().ratear(50, PoliticaResiduo.PRIMEIRAS_PARCELAS, ateCem).size)
        val erro = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException::class.java) {
            "100.00".reais().ratear(101, PoliticaResiduo.PRIMEIRAS_PARCELAS, ateCem)
        }
        assertEquals("Mais de cem itens.", erro.message)
    }
}
