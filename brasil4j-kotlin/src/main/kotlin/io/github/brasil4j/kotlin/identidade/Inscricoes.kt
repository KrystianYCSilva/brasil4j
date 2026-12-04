package io.github.brasil4j.kotlin.identidade

import io.github.brasil4j.identidade.ValidationResult
import io.github.brasil4j.identidade.inscricoes.Caepf
import io.github.brasil4j.identidade.inscricoes.Cei
import io.github.brasil4j.identidade.inscricoes.Cno

/** Interpreta 12 dígitos ASCII como CNO, com motivo de rejeição para entrada ausente ou inválida. */
public fun String?.toCnoResult(): ValidationResult<Cno> = Cno.parser().parse(this)

/** Interpreta 14 dígitos ASCII como CAEPF, com motivo de rejeição para entrada ausente ou inválida. */
public fun String?.toCaepfResult(): ValidationResult<Caepf> = Caepf.parser().parse(this)

/** Interpreta 12 dígitos ASCII como CEI, com motivo de rejeição para entrada ausente ou inválida. */
public fun String?.toCeiResult(): ValidationResult<Cei> = Cei.parser().parse(this)
