package io.github.brasil4j.kotlin.identidade

import io.github.brasil4j.identidade.RejectionReason
import io.github.brasil4j.identidade.cnpj.Cnpj
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode.ALPHANUMERIC
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode.NUMERIC
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode.FORMAT_ONLY
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Test

class RaizCnpjTest {
    @Test
    fun `delega modos ausencias e derivacao ao nucleo`() {
        val ausente: String? = null
        assertEquals(RejectionReason.MISSING, ausente.toRaizCnpjResult(modo = NUMERIC).rejection.get().reason)
        assertEquals(RejectionReason.MISSING, "".toRaizCnpjResult(modo = ALPHANUMERIC).rejection.get().reason)
        val rejeicao = "12ABC345".toRaizCnpjResult(modo = NUMERIC)
        assertFalse(rejeicao.toString().contains("12ABC345"))
        assertFalse(rejeicao.rejection.get().toString().contains("12ABC345"))
        val aceita = "12ABC345".toRaizCnpjResult(modo = ALPHANUMERIC)
        assertFalse(aceita.toString().contains("12ABC345"))
        assertFalse(aceita.document.get().toString().contains("12ABC345"))
        assertThrows<IllegalArgumentException> { "12ABC345".toRaizCnpjResult(modo = FORMAT_ONLY) }
        assertEquals(RejectionReason.INVALID_FORMAT, " ".toRaizCnpjResult(modo = ALPHANUMERIC).rejection.get().reason)
        assertEquals(RejectionReason.INVALID_FORMAT, "12ABC345".toRaizCnpjResult(modo = NUMERIC).rejection.get().reason)
        assertEquals("00012345", "00012345".toRaizCnpjResult(modo = NUMERIC).document.get().canonicalValue)
        assertEquals("04252011", Cnpj.parse("04252011000110", NUMERIC).toRaizCnpj().canonicalValue)
        assertEquals("12ABC345".toRaizCnpjResult(modo = ALPHANUMERIC).document.get(),
            Cnpj.parse("12ABC34501DE35", ALPHANUMERIC).toRaizCnpj())
    }
}
