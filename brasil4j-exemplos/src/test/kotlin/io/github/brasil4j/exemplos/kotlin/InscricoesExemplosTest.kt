package io.github.brasil4j.exemplos.kotlin

import io.github.brasil4j.identidade.Document
import io.github.brasil4j.identidade.RejectionReason
import io.github.brasil4j.identidade.ValidationRule
import io.github.brasil4j.identidade.cnpj.Cnpj
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode.ALPHANUMERIC
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode.NUMERIC
import io.github.brasil4j.identidade.inscricoes.Cno
import io.github.brasil4j.kotlin.identidade.toCaepfResult
import io.github.brasil4j.kotlin.identidade.toCeiResult
import io.github.brasil4j.kotlin.identidade.toCnoResult
import io.github.brasil4j.kotlin.identidade.toRaizCnpj
import io.github.brasil4j.kotlin.identidade.toRaizCnpjResult
import io.github.brasil4j.identidade.Rejection
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class InscricoesExemplosTest {
    @Test
    fun `escolhe pela especie informada na origem`() {
        val numero = "001234567890"
        val cno = interpretar("CNO", numero)
        val cei = interpretar("CEI", numero)
        assertEquals(numero, cno?.canonicalValue)
        assertEquals(numero, cei?.canonicalValue)
        assertNotEquals(cno, cei)
        assertNull(interpretar(null, numero))
        assertEquals("00012345678901", interpretar("CAEPF", "00012345678901")?.canonicalValue)
    }

    @Test
    fun `compoe politica local e agrupa por raiz`() {
        val regraDaIntegracao = ValidationRule.of<Cno>(
            { cadastro -> cadastro.canonicalValue.startsWith("001") },
            Rejection.of(RejectionReason.POLICY)
        )
        val resultado = Cno.parser().withRule(regraDaIntegracao).parse("009876543210")
        assertEquals(RejectionReason.POLICY, resultado.rejection.get().reason)
        val raiz = Cnpj.parse("12ABC34501DE35", ALPHANUMERIC).toRaizCnpj()
        assertEquals(raiz, "12ABC345".toRaizCnpjResult(modo = ALPHANUMERIC).document.get())
        val numerica = Cnpj.parse("04252011000110", NUMERIC).toRaizCnpj()
        assertEquals(numerica, "04252011".toRaizCnpjResult(modo = NUMERIC).document.get())
    }

    private fun interpretar(especie: String?, numero: String): Document? = when (especie) {
        "CNO" -> numero.toCnoResult().document.orElse(null)
        "CEI" -> numero.toCeiResult().document.orElse(null)
        "CAEPF" -> numero.toCaepfResult().document.orElse(null)
        else -> null
    }
}
