package io.github.brasil4j.kotlin.identidade

import io.github.brasil4j.identidade.RejectionReason
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode
import io.github.brasil4j.identidade.cnpj.Cnpj as JavaCnpj
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvFileSource
import org.junit.jupiter.params.provider.CsvSource

class CnpjJarIT {
    @ParameterizedTest
    @CsvFileSource(resources = ["/cnpj-c1.csv", "/cnpj-rfb-ascii.csv"], nullValues = ["<null>"], ignoreLeadingAndTrailingWhitespace = false)
    fun `executa os vetores de CNPJ com os dois JARs`(input: String, canonical: String?) {
        assertTrue(Cnpj::class.java.protectionDomain.codeSource.location.path.endsWith(".jar"))
        assertTrue(JavaCnpj::class.java.protectionDomain.codeSource.location.path.endsWith(".jar"))
        when {
            canonical == null -> assertThrows(IllegalArgumentException::class.java) { input.toCnpj() }
            else -> assertEquals(canonical, input.toCnpj().canonicalValue)
        }
    }

    @ParameterizedTest
    @CsvSource(
        "11222333000181,11222333000191,11222333000182,NUMERIC",
        "12ABC34501DE35,12ABC34501DE45,12ABC34501DE36,ALPHANUMERIC"
    )
    fun `confere cada DV e preserva o texto canonico`(
        canonico: String,
        primeiroInvalido: String,
        segundoInvalido: String,
        modo: CnpjValidationMode
    ) {
        assertEquals(canonico, canonico.toCnpj(modo).toString())
        assertEquals(canonico, canonico.toCnpj(CnpjValidationMode.ALPHANUMERIC).canonicalValue)
        for (invalido in listOf(primeiroInvalido, segundoInvalido)) {
            val comMascara = invalido.toCnpj(CnpjValidationMode.FORMAT_ONLY).applyMask()
            assertThrows(IllegalArgumentException::class.java) { comMascara.toCnpj(modo) }
            val rejeitado = JavaCnpj.parser(modo).parse(comMascara)
            assertEquals(RejectionReason.INVALID_CHECK_DIGITS, rejeitado.rejection.get().reason)
            assertFalse(rejeitado.toString().contains(invalido))
            assertFalse(rejeitado.toString().contains(comMascara))
        }
    }
}
