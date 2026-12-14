package io.github.brasil4j.kotlin.identidade

import io.github.brasil4j.identidade.ValidationResult
import io.github.brasil4j.identidade.cnpj.Cnpj
import io.github.brasil4j.identidade.cnpj.CnpjValidationMode
import io.github.brasil4j.identidade.cnpj.RaizCnpj

/** Interpreta as oito posições da raiz no [modo] escolhido, com motivo de rejeição para entrada inválida. */
public fun String?.toRaizCnpjResult(modo: CnpjValidationMode): ValidationResult<RaizCnpj> =
    RaizCnpj.parser(modo).parse(this)

/** Obtém a raiz deste CNPJ já interpretado, preservando suas oito posições iniciais. */
public fun Cnpj.toRaizCnpj(): RaizCnpj = RaizCnpj.from(this)
