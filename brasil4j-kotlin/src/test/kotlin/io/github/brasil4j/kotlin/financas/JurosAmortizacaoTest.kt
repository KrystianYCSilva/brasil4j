package io.github.brasil4j.kotlin.financas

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
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Spec 013, T051: extensões Kotlin de juros e amortização apenas delegam ao núcleo (KA-1, KA-6). */
class JurosAmortizacaoTest {
    private val capital = "1000.00".reais()
    private val taxa = Percentual.de("1")
    private val teto = Juros.com(MathContext(34, RoundingMode.CEILING))

    @Test
    fun `prazos idiomaticos`() {
        assertEquals(Prazo.periodos(12), 12.prazoEmPeriodos)
        assertEquals(Prazo.fracao(3, 2), 45L diasEm ConvencaoDias.MES_COMERCIAL_30)
        assertEquals(Prazo.fracao(366, 365), 366L diasEm ConvencaoDias.ANO_CIVIL_365)
    }

    @Test
    fun `juros e montantes delegam ao nucleo com e sem configuracao e politica`() {
        val p = Prazo.fracao(1, 3)
        val pol = MetodoArredondamento.TETO
        assertEquals(Juros.PADRAO.jurosSimples(capital, taxa, p), capital.jurosSimples(taxa, p))
        assertEquals(teto.jurosSimples(capital, taxa, p), capital.jurosSimples(taxa, p, teto))
        assertEquals(Juros.PADRAO.jurosSimples(capital, taxa, p, pol), capital.jurosSimples(taxa, p, pol))
        assertEquals(teto.jurosSimples(capital, taxa, p, pol), capital.jurosSimples(taxa, p, pol, teto))
        assertEquals(Juros.PADRAO.montanteSimples(capital, taxa, p), capital.montanteSimples(taxa, p))
        assertEquals(teto.montanteSimples(capital, taxa, p), capital.montanteSimples(taxa, p, teto))
        assertEquals(Juros.PADRAO.montanteSimples(capital, taxa, p, pol), capital.montanteSimples(taxa, p, pol))
        assertEquals(teto.montanteSimples(capital, taxa, p, pol), capital.montanteSimples(taxa, p, pol, teto))
        assertEquals(Juros.PADRAO.jurosCompostos(capital, taxa, p), capital.jurosCompostos(taxa, p))
        assertEquals(teto.jurosCompostos(capital, taxa, p), capital.jurosCompostos(taxa, p, teto))
        assertEquals(Juros.PADRAO.jurosCompostos(capital, taxa, p, pol), capital.jurosCompostos(taxa, p, pol))
        assertEquals(teto.jurosCompostos(capital, taxa, p, pol), capital.jurosCompostos(taxa, p, pol, teto))
        assertEquals("1126.83".reais(), capital.montanteComposto(taxa, 12.prazoEmPeriodos))
        assertEquals("1015.04".reais(), capital.montanteComposto(taxa, 45L diasEm ConvencaoDias.MES_COMERCIAL_30))
        assertEquals(teto.montanteComposto(capital, taxa, p), capital.montanteComposto(taxa, p, teto))
        val comPolitica: Real = capital.montanteComposto(taxa, p, MetodoArredondamento.PISO)
        assertEquals("1003.32".reais(), comPolitica)
        assertSame(MetodoArredondamento.PISO, comPolitica.arredondamento)
        assertEquals(teto.montanteComposto(capital, taxa, p, pol), capital.montanteComposto(taxa, p, pol, teto))
    }

    @Test
    fun `series e taxas`() {
        val serie = listOf(Percentual.de("1"), Percentual.de("2"), Percentual.de("3"))
        assertEquals("1061.11".reais(), capital.aplicarSerie(serie))
        assertEquals(teto.aplicarSerie(capital, serie), capital.aplicarSerie(serie, teto))
        assertEquals("1061.10".reais(), capital.aplicarSerie(serie, MetodoArredondamento.PISO))
        assertEquals(teto.aplicarSerie(capital, serie, MetodoArredondamento.PISO),
            capital.aplicarSerie(serie, MetodoArredondamento.PISO, teto))
        assertEquals(BigDecimal("0.009488792934582974126355069193493956"),
            Percentual.de("12").equivalente(Prazo.fracao(1, 12)).fator)
        assertEquals(teto.taxaEquivalente(taxa, Prazo.fracao(1, 3)), taxa.equivalente(Prazo.fracao(1, 3), teto))
        assertEquals(Percentual.de("1.5"), taxa.proporcional(Prazo.fracao(45, 30)))
        assertEquals(teto.taxaProporcional(taxa, Prazo.fracao(1, 3)), taxa.proporcional(Prazo.fracao(1, 3), teto))
        assertEquals(Juros.PADRAO.taxaAcumulada(serie), serie.acumulada())
        assertEquals(teto.taxaAcumulada(serie), serie.acumulada(teto))
    }

    @Test
    fun `amortizacao por sistema regra substituida e motor do consumidor`() {
        val price: CronogramaAmortizacao<Real> = capital.amortizar(SistemaAmortizacao.PRICE, taxa, 12)
        assertEquals("66.19".reais(), price.totalJuros)
        assertEquals("65.00".reais(), capital.amortizar(SistemaAmortizacao.SAC, taxa, 12).totalJuros)
        val tolerante: MotorAmortizacao<Real> = SistemaAmortizacao.price(RegraDominio.aceitarTudo())
        assertEquals("12.00".reais(), "1.00".reais().amortizar(tolerante, taxa, 1200).totalJuros)
        val americano = MotorAmortizacao<Real> { principal, i, n ->
            val zero = Percentual.ZERO.aplicarSobre(principal)
            CronogramaAmortizacao.de(principal, i, (1..n).map { k ->
                ParcelaAmortizacao.de(k, principal, i.aplicarSobre(principal), if (k == n) principal else zero)
            })
        }
        assertEquals("120.00".reais(), capital.amortizar(americano, taxa, 12).totalJuros)
    }

    @Test
    fun `rejeicoes do nucleo propagam`() {
        val erro = assertThrows(IllegalArgumentException::class.java) {
            "1.00".reais().amortizar(SistemaAmortizacao.PRICE, taxa, 1200)
        }
        assertEquals("A prestação Price não amortiza o principal no primeiro período.", erro.message)
        assertThrows(IllegalArgumentException::class.java) { capital.montanteSimples(Percentual.de("-50"), 3.prazoEmPeriodos) }
    }

    @Test
    fun `sem argumento padrao sintetico`() {
        val fachada = Class.forName("io.github.brasil4j.kotlin.financas.JurosAmortizacaoKt")
        assertTrue(fachada.declaredMethods.none { it.name.endsWith("\$default") })
        assertEquals(4, fachada.methods.count { it.name == "montanteComposto" })
        assertEquals(2, fachada.methods.count { it.name == "amortizar" })
    }
}
