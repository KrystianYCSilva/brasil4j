package io.github.brasil4j.kotlin.identidade

import io.github.brasil4j.identidade.RejectionReason
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class InscricoesTest {
    @Test
    fun `preserva os tres valores e classifica a ausencia`() {
        val ausente: String? = null
        assertEquals("001234567890", "001234567890".toCnoResult().document.get().canonicalValue)
        assertEquals("00012345678901", "00012345678901".toCaepfResult().document.get().canonicalValue)
        assertEquals("009876543210", "009876543210".toCeiResult().document.get().canonicalValue)
        assertEquals(RejectionReason.MISSING, ausente.toCnoResult().rejection.get().reason)
        assertEquals(RejectionReason.MISSING, ausente.toCaepfResult().rejection.get().reason)
        assertEquals(RejectionReason.MISSING, ausente.toCeiResult().rejection.get().reason)
        assertEquals(RejectionReason.MISSING, "".toCnoResult().rejection.get().reason)
        assertEquals(RejectionReason.MISSING, "".toCaepfResult().rejection.get().reason)
        assertEquals(RejectionReason.MISSING, "".toCeiResult().rejection.get().reason)
        val cno = "001234567890".toCnoResult()
        val caepf = "00012345678901".toCaepfResult()
        val cei = "009876543210".toCeiResult()
        for (resultado in listOf(cno, caepf, cei)) {
            val documento = resultado.document.get()
            assertFalse(resultado.toString().contains(documento.canonicalValue))
            assertFalse(documento.toString().contains(documento.canonicalValue))
        }
        assertEquals(RejectionReason.INVALID_FORMAT, "   ".toCnoResult().rejection.get().reason)
        assertEquals(RejectionReason.INVALID_FORMAT, " ".toCaepfResult().rejection.get().reason)
        assertEquals(RejectionReason.INVALID_FORMAT, " ".toCeiResult().rejection.get().reason)
        val entradaInvalida = "0001234567890A"
        for (resultado in listOf(entradaInvalida.toCnoResult(), entradaInvalida.toCaepfResult(), entradaInvalida.toCeiResult())) {
            val rejeicao = resultado.rejection.get()
            assertEquals(RejectionReason.INVALID_FORMAT, rejeicao.reason)
            assertFalse(resultado.toString().contains(entradaInvalida))
            assertFalse(rejeicao.toString().contains(entradaInvalida))
        }
    }
}
