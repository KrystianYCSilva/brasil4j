package io.github.brasil4j.kotlin.financas

import io.github.brasil4j.financas.ConvencaoDias
import io.github.brasil4j.financas.CronogramaAmortizacao
import io.github.brasil4j.financas.Dinheiro
import io.github.brasil4j.financas.Juros
import io.github.brasil4j.financas.MetodoArredondamento
import io.github.brasil4j.financas.MotorAmortizacao
import io.github.brasil4j.financas.Percentual
import io.github.brasil4j.financas.Prazo
import io.github.brasil4j.financas.SistemaAmortizacao

// Spec 013: extensões de juros, equivalência e amortização. Só delegam ao núcleo (KA-1); cada combinação de
// configuração (Juros) e política explícita é uma sobrecarga, sem argumento padrão (KA-6, Spec 015 D-07).

/** Prazo de [this] períodos inteiros da taxa ([Prazo.periodos]); fora de `0..1000000` lança `IllegalArgumentException`. */
public val Int.prazoEmPeriodos: Prazo get() = Prazo.periodos(this.toLong())

/** Traduz [this] dias já apurados em prazo pela [convencao] ([ConvencaoDias.emDias]). */
public infix fun Long.diasEm(convencao: ConvencaoDias): Prazo = convencao.emDias(this)

/** Juros simples ([Juros.jurosSimples]) com [Juros.PADRAO] e a política retida em [this]. Rejeições do núcleo propagam. */
public fun <T : Dinheiro> T.jurosSimples(taxa: Percentual, prazo: Prazo): T = Juros.PADRAO.jurosSimples(this, taxa, prazo)

/** Juros simples ([Juros.jurosSimples]) com a configuração [juros] e a política retida em [this]. */
public fun <T : Dinheiro> T.jurosSimples(taxa: Percentual, prazo: Prazo, juros: Juros): T =
    juros.jurosSimples(this, taxa, prazo)

/** Juros simples ([Juros.jurosSimples]) com [Juros.PADRAO] e a política [arredondamento], aplicada e retida. */
public fun <T : Dinheiro> T.jurosSimples(taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento): T =
    Juros.PADRAO.jurosSimples(this, taxa, prazo, arredondamento)

/** Juros simples ([Juros.jurosSimples]) com a configuração [juros] e a política [arredondamento]. */
public fun <T : Dinheiro> T.jurosSimples(
    taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento, juros: Juros
): T = juros.jurosSimples(this, taxa, prazo, arredondamento)

/** Montante simples ([Juros.montanteSimples]) com [Juros.PADRAO] e a política retida em [this]. */
public fun <T : Dinheiro> T.montanteSimples(taxa: Percentual, prazo: Prazo): T =
    Juros.PADRAO.montanteSimples(this, taxa, prazo)

/** Montante simples ([Juros.montanteSimples]) com a configuração [juros]. */
public fun <T : Dinheiro> T.montanteSimples(taxa: Percentual, prazo: Prazo, juros: Juros): T =
    juros.montanteSimples(this, taxa, prazo)

/** Montante simples ([Juros.montanteSimples]) com [Juros.PADRAO] e a política [arredondamento]. */
public fun <T : Dinheiro> T.montanteSimples(taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento): T =
    Juros.PADRAO.montanteSimples(this, taxa, prazo, arredondamento)

/** Montante simples ([Juros.montanteSimples]) com a configuração [juros] e a política [arredondamento]. */
public fun <T : Dinheiro> T.montanteSimples(
    taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento, juros: Juros
): T = juros.montanteSimples(this, taxa, prazo, arredondamento)

/** Juros compostos ([Juros.jurosCompostos]) com [Juros.PADRAO] e a política retida em [this]. */
public fun <T : Dinheiro> T.jurosCompostos(taxa: Percentual, prazo: Prazo): T =
    Juros.PADRAO.jurosCompostos(this, taxa, prazo)

/** Juros compostos ([Juros.jurosCompostos]) com a configuração [juros]. */
public fun <T : Dinheiro> T.jurosCompostos(taxa: Percentual, prazo: Prazo, juros: Juros): T =
    juros.jurosCompostos(this, taxa, prazo)

/** Juros compostos ([Juros.jurosCompostos]) com [Juros.PADRAO] e a política [arredondamento]. */
public fun <T : Dinheiro> T.jurosCompostos(taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento): T =
    Juros.PADRAO.jurosCompostos(this, taxa, prazo, arredondamento)

/** Juros compostos ([Juros.jurosCompostos]) com a configuração [juros] e a política [arredondamento]. */
public fun <T : Dinheiro> T.jurosCompostos(
    taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento, juros: Juros
): T = juros.jurosCompostos(this, taxa, prazo, arredondamento)

/** Montante composto ([Juros.montanteComposto]) com [Juros.PADRAO] e a política retida em [this]. */
public fun <T : Dinheiro> T.montanteComposto(taxa: Percentual, prazo: Prazo): T =
    Juros.PADRAO.montanteComposto(this, taxa, prazo)

/** Montante composto ([Juros.montanteComposto]) com a configuração [juros]. */
public fun <T : Dinheiro> T.montanteComposto(taxa: Percentual, prazo: Prazo, juros: Juros): T =
    juros.montanteComposto(this, taxa, prazo)

/** Montante composto ([Juros.montanteComposto]) com [Juros.PADRAO] e a política [arredondamento]. */
public fun <T : Dinheiro> T.montanteComposto(taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento): T =
    Juros.PADRAO.montanteComposto(this, taxa, prazo, arredondamento)

/** Montante composto ([Juros.montanteComposto]) com a configuração [juros] e a política [arredondamento]. */
public fun <T : Dinheiro> T.montanteComposto(
    taxa: Percentual, prazo: Prazo, arredondamento: MetodoArredondamento, juros: Juros
): T = juros.montanteComposto(this, taxa, prazo, arredondamento)

/** Montante da série ([Juros.aplicarSerie]) com [Juros.PADRAO] e a política retida em [this]. */
public fun <T : Dinheiro> T.aplicarSerie(taxas: List<Percentual>): T = Juros.PADRAO.aplicarSerie(this, taxas)

/** Montante da série ([Juros.aplicarSerie]) com a configuração [juros]. */
public fun <T : Dinheiro> T.aplicarSerie(taxas: List<Percentual>, juros: Juros): T = juros.aplicarSerie(this, taxas)

/** Montante da série ([Juros.aplicarSerie]) com [Juros.PADRAO] e a política [arredondamento]. */
public fun <T : Dinheiro> T.aplicarSerie(taxas: List<Percentual>, arredondamento: MetodoArredondamento): T =
    Juros.PADRAO.aplicarSerie(this, taxas, arredondamento)

/** Montante da série ([Juros.aplicarSerie]) com a configuração [juros] e a política [arredondamento]. */
public fun <T : Dinheiro> T.aplicarSerie(
    taxas: List<Percentual>, arredondamento: MetodoArredondamento, juros: Juros
): T = juros.aplicarSerie(this, taxas, arredondamento)

/** Taxa equivalente no [prazo] ([Juros.taxaEquivalente]) com [Juros.PADRAO]. */
public fun Percentual.equivalente(prazo: Prazo): Percentual = Juros.PADRAO.taxaEquivalente(this, prazo)

/** Taxa equivalente no [prazo] ([Juros.taxaEquivalente]) com a configuração [juros]. */
public fun Percentual.equivalente(prazo: Prazo, juros: Juros): Percentual = juros.taxaEquivalente(this, prazo)

/** Taxa proporcional no [prazo] ([Juros.taxaProporcional]) com [Juros.PADRAO]. */
public fun Percentual.proporcional(prazo: Prazo): Percentual = Juros.PADRAO.taxaProporcional(this, prazo)

/** Taxa proporcional no [prazo] ([Juros.taxaProporcional]) com a configuração [juros]. */
public fun Percentual.proporcional(prazo: Prazo, juros: Juros): Percentual = juros.taxaProporcional(this, prazo)

/** Taxa acumulada desta série ([Juros.taxaAcumulada]) com [Juros.PADRAO]. */
public fun List<Percentual>.acumulada(): Percentual = Juros.PADRAO.taxaAcumulada(this)

/** Taxa acumulada desta série ([Juros.taxaAcumulada]) com a configuração [juros]. */
public fun List<Percentual>.acumulada(juros: Juros): Percentual = juros.taxaAcumulada(this)

/** Cronograma de [this] pelo [sistema] nativo ([SistemaAmortizacao.gerar]); rejeições do núcleo propagam. */
public fun <T : Dinheiro> T.amortizar(
    sistema: SistemaAmortizacao, taxaPorPeriodo: Percentual, parcelas: Int
): CronogramaAmortizacao<T> = sistema.gerar(this, taxaPorPeriodo, parcelas)

/** Cronograma de [this] por um [motor] (nativo, `SistemaAmortizacao.price(regra)` ou do consumidor, via SAM). */
public fun <T : Dinheiro> T.amortizar(
    motor: MotorAmortizacao<T>, taxaPorPeriodo: Percentual, parcelas: Int
): CronogramaAmortizacao<T> = motor.gerar(this, taxaPorPeriodo, parcelas)
