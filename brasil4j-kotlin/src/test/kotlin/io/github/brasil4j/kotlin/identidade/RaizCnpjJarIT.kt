package io.github.brasil4j.kotlin.identidade

import io.github.brasil4j.identidade.RejectionReason
import io.github.brasil4j.identidade.cnpj.Cnpj
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode.ALPHANUMERIC
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode.NUMERIC
import io.github.brasil4j.identidade.cnpj.RaizCnpj
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class RaizCnpjJarIT {

    @Test
    fun `consome os modos e a derivacao pelos dois jars`() {
        assertTrue(RaizCnpj::class.java.protectionDomain.codeSource.location.path.matches(Regex(".*brasil4j-core-[^/]+\\.jar")))
        assertTrue(Cnpj::class.java.protectionDomain.codeSource.location.path.matches(Regex(".*brasil4j-core-[^/]+\\.jar")))
        val extensoes = Class.forName("io.github.brasil4j.kotlin.identidade.RaizCnpjKt")
        assertTrue(extensoes.protectionDomain.codeSource.location.path.matches(Regex(".*brasil4j-kotlin-[^/]+\\.jar")))
        val raiz = "12ABC345"
        val valor = Cnpj.parse("12ABC34501DE35", ALPHANUMERIC).toRaizCnpj()
        assertEquals(raiz, valor.canonicalValue)
        assertEquals(valor, raiz.toRaizCnpjResult(modo = ALPHANUMERIC).document.get())
        assertEquals("04252011", Cnpj.parse("04252011000110", NUMERIC).toRaizCnpj().canonicalValue)
        assertFalse(valor.toString().contains(raiz))
        assertEquals(RejectionReason.MISSING, (null as String?).toRaizCnpjResult(modo = NUMERIC).rejection.get().reason)
        assertEquals(RejectionReason.INVALID_FORMAT, " ".toRaizCnpjResult(modo = ALPHANUMERIC).rejection.get().reason)
        assertEquals(RejectionReason.INVALID_FORMAT, raiz.toRaizCnpjResult(modo = NUMERIC).rejection.get().reason)
        assertEquals(RejectionReason.POLICY, RaizCnpj.parser(ALPHANUMERIC).withPolicy { false }
            .parse(raiz).rejection.get().reason)
    }
}
