package io.github.brasil4j.kotlin.financas

import io.github.brasil4j.financas.ConvencaoDias
import io.github.brasil4j.financas.Juros
import io.github.brasil4j.financas.MotorAmortizacao
import io.github.brasil4j.financas.Percentual
import io.github.brasil4j.financas.Prazo
import io.github.brasil4j.financas.Real
import io.github.brasil4j.financas.RegraDominio
import io.github.brasil4j.financas.SistemaAmortizacao
import java.math.BigDecimal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Spec 013, T053: consumidor Kotlin de juros e amortização contra os dois JARs empacotados (TQ-7). */
class JurosAmortizacaoJarIT {

    @Test
    fun consomeExtensoesDeJurosEAmortizacaoPelosJars() {
        val fachada = Class.forName("io.github.brasil4j.kotlin.financas.JurosAmortizacaoKt")
        assertTrue(fachada.protectionDomain.codeSource.location.path.endsWith(".jar"))
        assertTrue(Juros::class.java.protectionDomain.codeSource.location.path.endsWith(".jar"))

        val capital = "1000.00".reais()
        val taxa = Percentual.de("1")
        assertEquals("1126.83".reais(), capital.montanteComposto(taxa, 12.prazoEmPeriodos))
        assertEquals(Juros.PADRAO.montanteComposto(capital, taxa, Prazo.fracao(3, 2)),
            capital.montanteComposto(taxa, 45L diasEm ConvencaoDias.MES_COMERCIAL_30))
        assertEquals(BigDecimal("0.009488792934582974126355069193493956"),
            Percentual.de("12").equivalente(Prazo.fracao(1, 12)).fator)
        assertEquals("66.19".reais(), capital.amortizar(SistemaAmortizacao.PRICE, taxa, 12).totalJuros)
        val tolerante: MotorAmortizacao<Real> = SistemaAmortizacao.price(RegraDominio.aceitarTudo())
        assertEquals("12.00".reais(), "1.00".reais().amortizar(tolerante, taxa, 1200).totalJuros)
    }
}
