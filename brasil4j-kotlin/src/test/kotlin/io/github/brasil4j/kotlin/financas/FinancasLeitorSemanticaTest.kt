package io.github.brasil4j.kotlin.financas

import io.github.brasil4j.financas.Dinheiro
import io.github.brasil4j.financas.Dolar
import io.github.brasil4j.financas.Euro
import io.github.brasil4j.financas.LeitorMonetario
import io.github.brasil4j.financas.MetodoArredondamento
import io.github.brasil4j.financas.Moeda
import io.github.brasil4j.financas.Real
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * As sobrecargas que recebem o leitor e omitem a política delegam à assinatura de política explícita (com
 * `ABNT_NBR_5891`), como antes da migração para sobrecargas: um leitor cujas assinaturas se comportam de modo
 * diferente não pode mudar o resultado (Spec 015, revisão independente).
 */
class FinancasLeitorSemanticaTest {

    /** Só a assinatura de política explícita devolve 1,00; os atalhos sobrescritos devolvem 999,00. */
    private val leitor =
        object : LeitorMonetario {
            override fun lerMoeda(texto: String, moeda: Moeda, arredondamento: MetodoArredondamento): Dinheiro =
                Dinheiro.de("1.00", moeda)

            override fun lerMoeda(texto: String, moeda: Moeda): Dinheiro = Dinheiro.de("999.00", moeda)

            override fun lerReais(texto: String): Real = Real.de("999.00")

            override fun lerDolares(texto: String): Dolar = Dolar.de("999.00")

            override fun lerEuros(texto: String): Euro = Euro.de("999.00")
        }

    @Test
    fun `sobrecargas sem politica usam a assinatura com ABNT explicita`() {
        assertEquals(Real.de("1.00"), "x".lerReais(leitor))
        assertEquals(Dolar.de("1.00"), "x".lerDolares(leitor))
        assertEquals(Euro.de("1.00"), "x".lerEuros(leitor))
        assertEquals(Dinheiro.de("1.00", Moeda.BRL), "x".lerMoeda(Moeda.BRL, leitor))
    }
}
