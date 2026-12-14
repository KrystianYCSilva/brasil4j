package io.github.brasil4j.kotlin.identidade

import io.github.brasil4j.identidade.cpf.Cpf as JavaCpf
import io.github.brasil4j.identidade.RejectionReason
import io.github.brasil4j.identidade.cpf.CpfValidationMode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.junit.jupiter.api.Test

class CpfJarIT {
    @Test
    fun `consome CPF dos dois JARs do reator`() {
        assertTrue(Cpf::class.java.protectionDomain.codeSource.location.path.endsWith(".jar"))
        assertTrue(JavaCpf::class.java.protectionDomain.codeSource.location.path.endsWith(".jar"))
        assertEquals("28001238938", "280.012.389-38".toCpf(CpfValidationMode.NUMERIC).canonicalValue)
    }

    @ParameterizedTest
    @ValueSource(strings = [
        "00000000000", "11111111111", "22222222222", "33333333333", "44444444444",
        "55555555555", "66666666666", "77777777777", "88888888888", "99999999999"
    ])
    fun `o calculo pelo jar nao rejeita repetidos por politica de campo`(entrada: String) {
        assertEquals(entrada, entrada.toCpf(CpfValidationMode.FORMAT_ONLY).canonicalValue)
        assertEquals(entrada, entrada.toCpf(CpfValidationMode.NUMERIC).canonicalValue)
    }

    @Test
    fun `diagnostico de DV omite a entrada e o CPF canonico`() {
        assertFalse(JavaCpf.parser(CpfValidationMode.FORMAT_ONLY).isValid("2800123893"))
        val entrada = "280.012.389-39"
        val resultado = JavaCpf.parser(CpfValidationMode.NUMERIC).parse(entrada)
        assertEquals(RejectionReason.INVALID_CHECK_DIGITS, resultado.rejection.get().reason)
        assertFalse(resultado.toString().contains(entrada))
        assertFalse(resultado.toString().contains("28001238939"))
    }
}
