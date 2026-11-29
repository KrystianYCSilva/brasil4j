package io.github.brasil4j.kotlin.financas

import io.github.brasil4j.financas.ApresentacaoMonetaria
import io.github.brasil4j.financas.Dinheiro
import io.github.brasil4j.financas.FormatadorMonetario
import io.github.brasil4j.financas.LeitorMonetario
import io.github.brasil4j.financas.MetodoArredondamento
import io.github.brasil4j.financas.Moeda
import io.github.brasil4j.financas.Percentual
import java.lang.reflect.Modifier
import java.math.BigDecimal
import java.math.MathContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * KA-6 (Spec 015, D-07): nenhuma função pública usa argumento padrão; cada combinação é uma sobrecarga
 * explícita, visível também para Java (sem o método sintético `$default`).
 */
class FinancasSobrecargasTest {

    private val fachada: Class<*> = Class.forName("io.github.brasil4j.kotlin.financas.FinancasKt")
    private val ma = MetodoArredondamento::class.java
    private val moeda = Moeda::class.java
    private val bloco = kotlin.jvm.functions.Function1::class.java

    private fun publicas(nome: String) =
        fachada.methods.filter { it.name == nome && Modifier.isStatic(it.modifiers) }

    private fun exigir(nome: String, vararg tipos: Class<*>) {
        val metodo = publicas(nome).firstOrNull { it.parameterTypes.contentEquals(arrayOf(*tipos)) }
        assertNotNull(metodo, "Faltou a sobrecarga $nome(${tipos.joinToString { it.simpleName }})")
    }

    @Test
    fun `nenhuma funcao publica expoe argumento padrao sintetico`() {
        val sinteticos = fachada.declaredMethods.filter { it.name.endsWith("\$default") }.map { it.name }
        assertTrue(sinteticos.isEmpty(), "Métodos \$default restantes: $sinteticos")
    }

    @Test
    fun `criacao oferece sobrecarga sem e com arredondamento`() {
        for (nome in listOf("reais", "dolares", "euros")) {
            exigir(nome, String::class.java)
            exigir(nome, String::class.java, ma)
            exigir(nome, BigDecimal::class.java)
            exigir(nome, BigDecimal::class.java, ma)
        }
        for (nome in listOf("reaisInteiros", "dolaresInteiros", "eurosInteiros")) {
            exigir(nome, Long::class.javaPrimitiveType!!)
            exigir(nome, Long::class.javaPrimitiveType!!, ma)
            exigir(nome, Int::class.javaPrimitiveType!!)
            exigir(nome, Int::class.javaPrimitiveType!!, ma)
        }
        for (nome in listOf("centavosReais", "centavosDolares", "centavosEuros")) {
            exigir(nome, Long::class.javaPrimitiveType!!)
            exigir(nome, Long::class.javaPrimitiveType!!, ma)
        }
        exigir("emMoeda", String::class.java, moeda)
        exigir("emMoeda", String::class.java, moeda, ma)
        exigir("emMoeda", BigDecimal::class.java, moeda)
        exigir("emMoeda", BigDecimal::class.java, moeda, ma)
    }

    @Test
    fun `percentual oferece sobrecarga que usa a politica do receptor e outra com politica explicita`() {
        for (nome in listOf("aplicar", "acrescentar", "descontar", "basePorDentro")) {
            exigir(nome, Dinheiro::class.java, Percentual::class.java)
            exigir(nome, Dinheiro::class.java, Percentual::class.java, ma)
        }
    }

    @Test
    fun `calculo financeiro oferece as tres combinacoes de arredondamento e precisao`() {
        for (nome in listOf("calcularReais", "calcularDolares", "calcularEuros")) {
            exigir(nome, bloco)
            exigir(nome, ma, bloco)
            exigir(nome, ma, MathContext::class.java, bloco)
        }
        exigir("calcularEmMoeda", moeda, bloco)
        exigir("calcularEmMoeda", moeda, ma, bloco)
        exigir("calcularEmMoeda", moeda, ma, MathContext::class.java, bloco)
    }

    @Test
    fun `apresentacao e extenso oferecem sobrecarga sem estrategia e com estrategia`() {
        exigir("formatar", Dinheiro::class.java)
        exigir("formatar", Dinheiro::class.java, ApresentacaoMonetaria::class.java)
        exigir("porExtenso", Dinheiro::class.java)
        exigir("porExtenso", Dinheiro::class.java, ApresentacaoMonetaria::class.java)
    }

    @Test
    fun `leitura oferece os prefixos de argumentos opcionais`() {
        val leitor = LeitorMonetario::class.java
        val s = String::class.java
        for (nome in listOf("lerReais", "lerDolares", "lerEuros")) {
            exigir(nome, s)
            exigir(nome, s, leitor)
            exigir(nome, s, leitor, ma)
        }
        exigir("lerMoeda", s, moeda)
        exigir("lerMoeda", s, moeda, leitor)
        exigir("lerMoeda", s, moeda, leitor, ma)
        exigir("lerReaisSped", s)
        exigir("lerReaisSped", s, ma)
        val inteiro = Int::class.javaPrimitiveType!!
        for (nome in listOf("lerReaisPosicional", "lerDolaresPosicional", "lerEurosPosicional")) {
            exigir(nome, s, inteiro)
            exigir(nome, s, inteiro, ma)
        }
        exigir("lerMoedaPosicional", s, inteiro, moeda)
        exigir("lerMoedaPosicional", s, inteiro, moeda, ma)
    }

    @Test
    fun `sobrecargas sem argumento opcional equivalem aos valores padrao anteriores`() {
        assertEquals("1.00".reais(), "1.00".reais(MetodoArredondamento.ABNT_NBR_5891))
        assertEquals("R$ 1,00".lerReais(), "R$ 1,00".lerReais(FormatadorMonetario.PT_BR))
        assertEquals("R$ 1,00".lerReais(), "R$ 1,00".lerReais(FormatadorMonetario.PT_BR, MetodoArredondamento.ABNT_NBR_5891))
        assertEquals("R$ 1,00", "1.00".reais().formatar())
        assertEquals("R$ 1,00", "1.00".reais().formatar(FormatadorMonetario.PT_BR))
    }
}
