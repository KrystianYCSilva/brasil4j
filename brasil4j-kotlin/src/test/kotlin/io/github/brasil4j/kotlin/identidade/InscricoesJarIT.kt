package io.github.brasil4j.kotlin.identidade

import io.github.brasil4j.identidade.Document
import io.github.brasil4j.identidade.RejectionReason
import io.github.brasil4j.identidade.inscricoes.Caepf
import io.github.brasil4j.identidade.inscricoes.Cei
import io.github.brasil4j.identidade.inscricoes.Cno
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class InscricoesJarIT {

    @Test
    fun `consome as extensoes e os tres valores empacotados`() {
        assertTrue(Cno::class.java.protectionDomain.codeSource.location.path.matches(Regex(".*brasil4j-core-[^/]+\\.jar")))
        assertTrue(Caepf::class.java.protectionDomain.codeSource.location.path.matches(Regex(".*brasil4j-core-[^/]+\\.jar")))
        assertTrue(Cei::class.java.protectionDomain.codeSource.location.path.matches(Regex(".*brasil4j-core-[^/]+\\.jar")))
        val extensoes = Class.forName("io.github.brasil4j.kotlin.identidade.InscricoesKt")
        assertTrue(extensoes.protectionDomain.codeSource.location.path.matches(Regex(".*brasil4j-kotlin-[^/]+\\.jar")))
        val entrada = "001234567890"
        val cno: Document = entrada.toCnoResult().document.get()
        val cei: Document = entrada.toCeiResult().document.get()
        assertEquals(entrada, cno.canonicalValue)
        assertEquals(entrada, cei.canonicalValue)
        val caepf = "00012345678901".toCaepfResult().document.get()
        assertEquals("00012345678901", caepf.canonicalValue)
        assertNotEquals(cno, cei)
        assertEquals(cno.hashCode(), entrada.toCnoResult().document.get().hashCode())
        assertFalse(cno.toString().contains(entrada))
        assertFalse(cei.toString().contains(entrada))
        assertFalse(caepf.toString().contains(caepf.canonicalValue))
        assertEquals(RejectionReason.MISSING, (null as String?).toCnoResult().rejection.get().reason)
        assertEquals(RejectionReason.INVALID_FORMAT, " ".toCeiResult().rejection.get().reason)
        assertEquals(RejectionReason.POLICY, Caepf.parser().withPolicy { false }
            .parse("00012345678901").rejection.get().reason)
    }
}
