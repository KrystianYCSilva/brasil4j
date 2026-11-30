package io.github.brasil4j.exemplos.kotlin

import io.github.brasil4j.financas.ConvencaoDias
import io.github.brasil4j.financas.CronogramaAmortizacao
import io.github.brasil4j.financas.Juros
import io.github.brasil4j.financas.MetodoArredondamento
import io.github.brasil4j.financas.MotorAmortizacao
import io.github.brasil4j.financas.ParcelaAmortizacao
import io.github.brasil4j.financas.Percentual
import io.github.brasil4j.financas.Prazo
import io.github.brasil4j.financas.Real
import io.github.brasil4j.financas.RegraDominio
import io.github.brasil4j.financas.SistemaAmortizacao
import io.github.brasil4j.kotlin.financas.acumulada
import io.github.brasil4j.kotlin.financas.amortizar
import io.github.brasil4j.kotlin.financas.aplicarSerie
import io.github.brasil4j.kotlin.financas.diasEm
import io.github.brasil4j.kotlin.financas.equivalente
import io.github.brasil4j.kotlin.financas.montanteComposto
import io.github.brasil4j.kotlin.financas.montanteSimples
import io.github.brasil4j.kotlin.financas.prazoEmPeriodos
import io.github.brasil4j.kotlin.financas.reais
import java.math.BigDecimal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/** Exemplos idiomáticos em Kotlin para juros, equivalência de taxas e amortização (Spec 013). */
@DisplayName("Exemplos Kotlin · Juros, equivalência de taxas e amortização Price/SAC")
class JurosAmortizacaoKotlinExemplosTest {
    private val umPorCento = Percentual.de("1")

    @Test
    @DisplayName("Juros pró-rata com prazos idiomáticos e política explícita")
    fun jurosProRata() {
        val capital = "1000.00".reais()
        assertEquals("1126.83".reais(), capital.montanteComposto(umPorCento, 12.prazoEmPeriodos))
        assertEquals("1015.04".reais(), capital.montanteComposto(umPorCento, 45L diasEm ConvencaoDias.MES_COMERCIAL_30))
        assertEquals("1015.00".reais(), capital.montanteSimples(umPorCento, 45L diasEm ConvencaoDias.MES_COMERCIAL_30))
        assertEquals("1003.32".reais(), capital.montanteComposto(umPorCento, Prazo.fracao(1, 3), MetodoArredondamento.PISO))
    }

    @Test
    @DisplayName("Taxas equivalentes nas bases 252/365/360 e série de índices")
    fun equivalencia() {
        assertEquals(BigDecimal("0.0005078803732618577986939783524132244"),
            Percentual.de("13.65").equivalente(1L diasEm ConvencaoDias.ANO_DIAS_UTEIS_252).fator)
        assertEquals(BigDecimal("0.00935820316541351051435634632631843"),
            Percentual.de("12").equivalente(30L diasEm ConvencaoDias.ANO_CIVIL_365).fator)
        assertEquals(BigDecimal("0.02873734472208028042542138437061005"),
            Percentual.de("12").equivalente(90L diasEm ConvencaoDias.ANO_COMERCIAL_360).fator)
        val indices = listOf(Percentual.de("1"), Percentual.de("2"), Percentual.de("3"))
        assertEquals(BigDecimal("0.061106"), indices.acumulada().fator)
        assertEquals("1061.11".reais(), "1000.00".reais().aplicarSerie(indices))
    }

    @Test
    @DisplayName("Price e SAC; Price tolerante e regra de prazo ampliada")
    fun amortizacao() {
        val principal = "1000.00".reais()
        assertEquals("66.19".reais(), principal.amortizar(SistemaAmortizacao.PRICE, umPorCento, 12).totalJuros)
        assertEquals("65.00".reais(), principal.amortizar(SistemaAmortizacao.SAC, umPorCento, 12).totalJuros)
        assertThrows(IllegalArgumentException::class.java) {
            "1.00".reais().amortizar(SistemaAmortizacao.PRICE, umPorCento, 1200)
        }
        val tolerante: MotorAmortizacao<Real> = SistemaAmortizacao.price(RegraDominio.aceitarTudo())
        assertEquals("12.00".reais(), "1.00".reais().amortizar(tolerante, umPorCento, 1200).totalJuros)
        val contrato = Juros.PADRAO.comRegraPrazo(RegraDominio.de({ p: Prazo -> p.denominador <= 10000 }, "Prazo fora do contrato."))
        assertEquals(BigDecimal("1.000001990068150816611884662128351"), contrato.fatorComposto(umPorCento, Prazo.fracao(1, 5000)))
    }

    @Test
    @DisplayName("Sistema americano do consumidor por conversão SAM")
    fun sistemaAmericano() {
        val americano = MotorAmortizacao<Real> { principal, taxa, n ->
            require(principal.isPositivo && !taxa.isNegativo && n in 1..1200) { "Parâmetros do cronograma americano inválidos." }
            val zero = Real.deInteiro(0)
            CronogramaAmortizacao.de(principal, taxa, (1..n).map { k ->
                ParcelaAmortizacao.de(k, principal, taxa.aplicarSobre(principal), if (k == n) principal else zero)
            })
        }
        val cronograma = "1000.00".reais().amortizar(americano, umPorCento, 12)
        assertEquals("120.00".reais(), cronograma.totalJuros)
        assertEquals("1010.00".reais(), cronograma.parcelas.last().prestacao)
    }
}
