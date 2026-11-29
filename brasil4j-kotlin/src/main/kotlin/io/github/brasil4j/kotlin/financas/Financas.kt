package io.github.brasil4j.kotlin.financas

import io.github.brasil4j.financas.ApresentacaoMonetaria
import io.github.brasil4j.financas.CalculadoraFinanceira
import io.github.brasil4j.financas.Dinheiro
import io.github.brasil4j.financas.Dolar
import io.github.brasil4j.financas.Euro
import io.github.brasil4j.financas.ExtensoMonetario
import io.github.brasil4j.financas.FormatadorMonetario
import io.github.brasil4j.financas.FormatadorPosicionalMonetario
import io.github.brasil4j.financas.LeitorMonetario
import io.github.brasil4j.financas.MetodoArredondamento
import io.github.brasil4j.financas.Moeda
import io.github.brasil4j.financas.Percentual
import io.github.brasil4j.financas.QuantiaMonetaria
import io.github.brasil4j.financas.Real
import io.github.brasil4j.financas.TabelaProgressiva
import java.math.BigDecimal
import java.math.MathContext

/**
 * Interpreta este texto decimal canônico como quantia em [Real], aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun String.reais(): Real = Real.de(this)

/**
 * Interpreta este texto decimal canônico como quantia em [Real], aplicando e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun String.reais(arredondamento: MetodoArredondamento): Real = Real.de(this, arredondamento)

/**
 * Converte este [BigDecimal] em quantia de [Real], aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun BigDecimal.reais(): Real = Real.de(this)

/**
 * Converte este [BigDecimal] em quantia de [Real], aplicando e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun BigDecimal.reais(arredondamento: MetodoArredondamento): Real = Real.de(this, arredondamento)

/**
 * Constrói quantia em [Real] a partir de unidades inteiras, aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.reaisInteiros(): Real = Real.deInteiro(this)

/**
 * Constrói quantia em [Real] a partir de unidades inteiras, retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.reaisInteiros(arredondamento: MetodoArredondamento): Real = Real.deInteiro(this, arredondamento)

/**
 * Constrói quantia em [Real] a partir de unidades inteiras, aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Int.reaisInteiros(): Real = Real.deInteiro(this.toLong())

/**
 * Constrói quantia em [Real] a partir de unidades inteiras, retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Int.reaisInteiros(arredondamento: MetodoArredondamento): Real = Real.deInteiro(this.toLong(), arredondamento)

/**
 * Constrói quantia em [Real] a partir do total inteiro de centavos, aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.centavosReais(): Real = Real.deCentavos(this)

/**
 * Constrói quantia em [Real] a partir do total inteiro de centavos, retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.centavosReais(arredondamento: MetodoArredondamento): Real = Real.deCentavos(this, arredondamento)

/**
 * Interpreta este texto decimal canônico como quantia em [Dolar], aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun String.dolares(): Dolar = Dolar.de(this)

/**
 * Interpreta este texto decimal canônico como quantia em [Dolar], aplicando e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun String.dolares(arredondamento: MetodoArredondamento): Dolar = Dolar.de(this, arredondamento)

/**
 * Converte este [BigDecimal] em quantia de [Dolar], aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun BigDecimal.dolares(): Dolar = Dolar.de(this)

/**
 * Converte este [BigDecimal] em quantia de [Dolar], aplicando e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun BigDecimal.dolares(arredondamento: MetodoArredondamento): Dolar = Dolar.de(this, arredondamento)

/**
 * Constrói quantia em [Dolar] a partir de unidades inteiras, aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.dolaresInteiros(): Dolar = Dolar.deInteiro(this)

/**
 * Constrói quantia em [Dolar] a partir de unidades inteiras, retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.dolaresInteiros(arredondamento: MetodoArredondamento): Dolar = Dolar.deInteiro(this, arredondamento)

/**
 * Constrói quantia em [Dolar] a partir de unidades inteiras, aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Int.dolaresInteiros(): Dolar = Dolar.deInteiro(this.toLong())

/**
 * Constrói quantia em [Dolar] a partir de unidades inteiras, retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Int.dolaresInteiros(arredondamento: MetodoArredondamento): Dolar = Dolar.deInteiro(this.toLong(), arredondamento)

/**
 * Constrói quantia em [Dolar] a partir do total inteiro de centavos, aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.centavosDolares(): Dolar = Dolar.deCentavos(this)

/**
 * Constrói quantia em [Dolar] a partir do total inteiro de centavos, retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.centavosDolares(arredondamento: MetodoArredondamento): Dolar = Dolar.deCentavos(this, arredondamento)

/**
 * Interpreta este texto decimal canônico como quantia em [Euro], aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun String.euros(): Euro = Euro.de(this)

/**
 * Interpreta este texto decimal canônico como quantia em [Euro], aplicando e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun String.euros(arredondamento: MetodoArredondamento): Euro = Euro.de(this, arredondamento)

/**
 * Converte este [BigDecimal] em quantia de [Euro], aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun BigDecimal.euros(): Euro = Euro.de(this)

/**
 * Converte este [BigDecimal] em quantia de [Euro], aplicando e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun BigDecimal.euros(arredondamento: MetodoArredondamento): Euro = Euro.de(this, arredondamento)

/**
 * Constrói quantia em [Euro] a partir de unidades inteiras, aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.eurosInteiros(): Euro = Euro.deInteiro(this)

/**
 * Constrói quantia em [Euro] a partir de unidades inteiras, retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.eurosInteiros(arredondamento: MetodoArredondamento): Euro = Euro.deInteiro(this, arredondamento)

/**
 * Constrói quantia em [Euro] a partir de unidades inteiras, aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Int.eurosInteiros(): Euro = Euro.deInteiro(this.toLong())

/**
 * Constrói quantia em [Euro] a partir de unidades inteiras, retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Int.eurosInteiros(arredondamento: MetodoArredondamento): Euro = Euro.deInteiro(this.toLong(), arredondamento)

/**
 * Constrói quantia em [Euro] a partir do total inteiro de centavos, aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.centavosEuros(): Euro = Euro.deCentavos(this)

/**
 * Constrói quantia em [Euro] a partir do total inteiro de centavos, retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Long.centavosEuros(arredondamento: MetodoArredondamento): Euro = Euro.deCentavos(this, arredondamento)

/**
 * Interpreta este valor na [moeda] informada, devolvendo o subtipo canônico de [Dinheiro] e aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun String.emMoeda(moeda: Moeda): Dinheiro = Dinheiro.de(this, moeda)

/**
 * Interpreta este valor na [moeda] informada, devolvendo o subtipo canônico de [Dinheiro] e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun String.emMoeda(moeda: Moeda, arredondamento: MetodoArredondamento): Dinheiro = Dinheiro.de(this, moeda, arredondamento)

/**
 * Interpreta este valor na [moeda] informada, devolvendo o subtipo canônico de [Dinheiro] e aplicando [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun BigDecimal.emMoeda(moeda: Moeda): Dinheiro = Dinheiro.de(this, moeda)

/**
 * Interpreta este valor na [moeda] informada, devolvendo o subtipo canônico de [Dinheiro] e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun BigDecimal.emMoeda(moeda: Moeda, arredondamento: MetodoArredondamento): Dinheiro = Dinheiro.de(this, moeda, arredondamento)

/** Soma dois valores em [Real] preservando a política de arredondamento do receptor. */
public operator fun Real.plus(outro: Real): Real = this.somar(outro)

/** Subtrai [outro] deste valor em [Real] preservando a política de arredondamento do receptor. */
public operator fun Real.minus(outro: Real): Real = this.subtrair(outro)

/** Inverte o sinal deste valor em [Real]. */
public operator fun Real.unaryMinus(): Real = this.negar()

/** Multiplica de forma exata este valor em [Real] por [fator] inteiro. */
public operator fun Real.times(fator: Long): Real = this.multiplicar(fator)

/** Multiplica de forma exata este valor em [Real] por [fator] inteiro. */
public operator fun Real.times(fator: Int): Real = this.multiplicar(fator.toLong())

/** Multiplica de forma exata [valor] em [Real] por este inteiro. */
public operator fun Long.times(valor: Real): Real = valor.multiplicar(this)

/** Multiplica de forma exata [valor] em [Real] por este inteiro. */
public operator fun Int.times(valor: Real): Real = valor.multiplicar(this.toLong())

/** Multiplica este valor em [Real] por [fator] decimal usando a política retida na instância. */
public operator fun Real.times(fator: BigDecimal): Real = this.multiplicar(fator)

/** Divide este valor em [Real] por [divisor] inteiro usando a política retida na instância. */
public operator fun Real.div(divisor: Long): Real = this.dividir(divisor)

/** Divide este valor em [Real] por [divisor] inteiro usando a política retida na instância. */
public operator fun Real.div(divisor: Int): Real = this.dividir(divisor.toLong())

/** Aloca proporcionalmente este valor em [Real] pelos [pesos] inteiros informados (Hamilton). */
public fun Real.alocarPorPesos(vararg pesos: Long): List<Real> =
    this.alocar(pesos.map { BigDecimal.valueOf(it) })

/** Soma dois valores em [Dolar] preservando a política de arredondamento do receptor. */
public operator fun Dolar.plus(outro: Dolar): Dolar = this.somar(outro)

/** Subtrai [outro] deste valor em [Dolar] preservando a política de arredondamento do receptor. */
public operator fun Dolar.minus(outro: Dolar): Dolar = this.subtrair(outro)

/** Inverte o sinal deste valor em [Dolar]. */
public operator fun Dolar.unaryMinus(): Dolar = this.negar()

/** Multiplica de forma exata este valor em [Dolar] por [fator] inteiro. */
public operator fun Dolar.times(fator: Long): Dolar = this.multiplicar(fator)

/** Multiplica de forma exata este valor em [Dolar] por [fator] inteiro. */
public operator fun Dolar.times(fator: Int): Dolar = this.multiplicar(fator.toLong())

/** Multiplica de forma exata [valor] em [Dolar] por este inteiro. */
public operator fun Long.times(valor: Dolar): Dolar = valor.multiplicar(this)

/** Multiplica de forma exata [valor] em [Dolar] por este inteiro. */
public operator fun Int.times(valor: Dolar): Dolar = valor.multiplicar(this.toLong())

/** Multiplica este valor em [Dolar] por [fator] decimal usando a política retida na instância. */
public operator fun Dolar.times(fator: BigDecimal): Dolar = this.multiplicar(fator)

/** Divide este valor em [Dolar] por [divisor] inteiro usando a política retida na instância. */
public operator fun Dolar.div(divisor: Long): Dolar = this.dividir(divisor)

/** Divide este valor em [Dolar] por [divisor] inteiro usando a política retida na instância. */
public operator fun Dolar.div(divisor: Int): Dolar = this.dividir(divisor.toLong())

/** Aloca proporcionalmente este valor em [Dolar] pelos [pesos] inteiros informados (Hamilton). */
public fun Dolar.alocarPorPesos(vararg pesos: Long): List<Dolar> =
    this.alocar(pesos.map { BigDecimal.valueOf(it) })

/** Soma dois valores em [Euro] preservando a política de arredondamento do receptor. */
public operator fun Euro.plus(outro: Euro): Euro = this.somar(outro)

/** Subtrai [outro] deste valor em [Euro] preservando a política de arredondamento do receptor. */
public operator fun Euro.minus(outro: Euro): Euro = this.subtrair(outro)

/** Inverte o sinal deste valor em [Euro]. */
public operator fun Euro.unaryMinus(): Euro = this.negar()

/** Multiplica de forma exata este valor em [Euro] por [fator] inteiro. */
public operator fun Euro.times(fator: Long): Euro = this.multiplicar(fator)

/** Multiplica de forma exata este valor em [Euro] por [fator] inteiro. */
public operator fun Euro.times(fator: Int): Euro = this.multiplicar(fator.toLong())

/** Multiplica de forma exata [valor] em [Euro] por este inteiro. */
public operator fun Long.times(valor: Euro): Euro = valor.multiplicar(this)

/** Multiplica de forma exata [valor] em [Euro] por este inteiro. */
public operator fun Int.times(valor: Euro): Euro = valor.multiplicar(this.toLong())

/** Multiplica este valor em [Euro] por [fator] decimal usando a política retida na instância. */
public operator fun Euro.times(fator: BigDecimal): Euro = this.multiplicar(fator)

/** Divide este valor em [Euro] por [divisor] inteiro usando a política retida na instância. */
public operator fun Euro.div(divisor: Long): Euro = this.dividir(divisor)

/** Divide este valor em [Euro] por [divisor] inteiro usando a política retida na instância. */
public operator fun Euro.div(divisor: Int): Euro = this.dividir(divisor.toLong())

/** Aloca proporcionalmente este valor em [Euro] pelos [pesos] inteiros informados (Hamilton). */
public fun Euro.alocarPorPesos(vararg pesos: Long): List<Euro> =
    this.alocar(pesos.map { BigDecimal.valueOf(it) })

/** Soma duas instâncias de [QuantiaMonetaria] exigindo a mesma moeda. */
public operator fun QuantiaMonetaria.plus(outro: QuantiaMonetaria): QuantiaMonetaria = this.somar(outro)

/** Subtrai [outro] desta [QuantiaMonetaria] exigindo a mesma moeda. */
public operator fun QuantiaMonetaria.minus(outro: QuantiaMonetaria): QuantiaMonetaria = this.subtrair(outro)

/** Inverte o sinal desta [QuantiaMonetaria]. */
public operator fun QuantiaMonetaria.unaryMinus(): QuantiaMonetaria = this.negar()

/** Multiplica de forma exata esta [QuantiaMonetaria] por [fator] inteiro. */
public operator fun QuantiaMonetaria.times(fator: Long): QuantiaMonetaria = this.multiplicar(fator)

/** Multiplica de forma exata esta [QuantiaMonetaria] por [fator] inteiro. */
public operator fun QuantiaMonetaria.times(fator: Int): QuantiaMonetaria = this.multiplicar(fator.toLong())

/** Multiplica de forma exata [valor] por este inteiro. */
public operator fun Long.times(valor: QuantiaMonetaria): QuantiaMonetaria = valor.multiplicar(this)

/** Multiplica de forma exata [valor] por este inteiro. */
public operator fun Int.times(valor: QuantiaMonetaria): QuantiaMonetaria = valor.multiplicar(this.toLong())

/** Multiplica esta [QuantiaMonetaria] por [fator] decimal usando a política retida na instância. */
public operator fun QuantiaMonetaria.times(fator: BigDecimal): QuantiaMonetaria = this.multiplicar(fator)

/** Divide esta [QuantiaMonetaria] por [divisor] inteiro usando a política retida na instância. */
public operator fun QuantiaMonetaria.div(divisor: Long): QuantiaMonetaria = this.dividir(divisor)

/** Divide esta [QuantiaMonetaria] por [divisor] inteiro usando a política retida na instância. */
public operator fun QuantiaMonetaria.div(divisor: Int): QuantiaMonetaria = this.dividir(divisor.toLong())

/** Aloca proporcionalmente esta [QuantiaMonetaria] pelos [pesos] inteiros informados (Hamilton). */
public fun QuantiaMonetaria.alocarPorPesos(vararg pesos: Long): List<QuantiaMonetaria> =
    this.alocar(pesos.map { BigDecimal.valueOf(it) })

/** Soma dois valores polimórficos de [Dinheiro] exigindo a mesma moeda contábil. */
public operator fun Dinheiro.plus(outro: Dinheiro): Dinheiro = this.somarMesmaMoeda(outro)

/** Subtrai [outro] deste [Dinheiro] exigindo a mesma moeda contábil. */
public operator fun Dinheiro.minus(outro: Dinheiro): Dinheiro = this.subtrairMesmaMoeda(outro)

/** Inverte o sinal deste [Dinheiro]. */
public operator fun Dinheiro.unaryMinus(): Dinheiro = this.negar()

/** Multiplica de forma exata este [Dinheiro] por [fator] inteiro. */
public operator fun Dinheiro.times(fator: Long): Dinheiro = this.multiplicar(fator)

/** Multiplica de forma exata este [Dinheiro] por [fator] inteiro. */
public operator fun Dinheiro.times(fator: Int): Dinheiro = this.multiplicar(fator.toLong())

/** Multiplica de forma exata [valor] de [Dinheiro] por este inteiro. */
public operator fun Long.times(valor: Dinheiro): Dinheiro = valor.multiplicar(this)

/** Multiplica de forma exata [valor] de [Dinheiro] por este inteiro. */
public operator fun Int.times(valor: Dinheiro): Dinheiro = valor.multiplicar(this.toLong())

/** Multiplica este [Dinheiro] por [fator] decimal usando a política retida na instância. */
public operator fun Dinheiro.times(fator: BigDecimal): Dinheiro = this.multiplicar(fator)

/** Divide este [Dinheiro] por [divisor] inteiro usando a política retida na instância. */
public operator fun Dinheiro.div(divisor: Long): Dinheiro = this.dividir(divisor)

/** Divide este [Dinheiro] por [divisor] inteiro usando a política retida na instância. */
public operator fun Dinheiro.div(divisor: Int): Dinheiro = this.dividir(divisor.toLong())

/** Aloca proporcionalmente este [Dinheiro] pelos [pesos] inteiros informados (Hamilton). */
public fun Dinheiro.alocarPorPesos(vararg pesos: Long): List<Dinheiro> =
    this.alocar(pesos.map { BigDecimal.valueOf(it) })

/** Interpreta este texto decimal em pontos percentuais como [Percentual] (ex.: `"17.5".porCento()` = `17.5%`). */
public fun String.porCento(): Percentual = Percentual.de(this)

/** Converte este [BigDecimal] em pontos percentuais para [Percentual]. */
public fun BigDecimal.porCento(): Percentual = Percentual.de(this)

/** Constrói um [Percentual] a partir de pontos percentuais inteiros (ex.: `18.porCento()` = `18%`). */
public fun Int.porCento(): Percentual = Percentual.de(this.toLong())

/** Constrói um [Percentual] a partir de pontos percentuais inteiros (ex.: `18L.porCento()` = `18%`). */
public fun Long.porCento(): Percentual = Percentual.de(this)

/** Constrói um [Percentual] a partir de pontos-base inteiros (`1 bp = 0.01%`, ex.: `1750.pontosBase()` = `17.5%`). */
public fun Int.pontosBase(): Percentual = Percentual.dePontosBase(this.toLong())

/** Constrói um [Percentual] a partir de pontos-base inteiros (`1 bp = 0.01%`, ex.: `1750L.pontosBase()` = `17.5%`). */
public fun Long.pontosBase(): Percentual = Percentual.dePontosBase(this)

/** Soma dois [Percentual]s de forma exata. */
public operator fun Percentual.plus(outro: Percentual): Percentual = this.somar(outro)

/** Subtrai [outro] deste [Percentual] de forma exata. */
public operator fun Percentual.minus(outro: Percentual): Percentual = this.subtrair(outro)

/** Inverte o sinal deste [Percentual]. */
public operator fun Percentual.unaryMinus(): Percentual = this.negar()

/**
 * Aplica [percentual] sobre este valor monetário, preservando o subtipo [T] e a política de arredondamento do receptor. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun <T : Dinheiro> T.aplicar(percentual: Percentual): T = percentual.aplicarSobre(this)

/**
 * Aplica [percentual] sobre este valor monetário, preservando o subtipo [T] e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun <T : Dinheiro> T.aplicar(percentual: Percentual, arredondamento: MetodoArredondamento): T = percentual.aplicarSobre(this, arredondamento)

/**
 * Acrescenta [percentual] a este valor monetário (`this + aplicar(percentual)`), preservando o subtipo [T] e a política de arredondamento do receptor. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun <T : Dinheiro> T.acrescentar(percentual: Percentual): T = percentual.acrescentarEm(this)

/**
 * Acrescenta [percentual] a este valor monetário (`this + aplicar(percentual)`), preservando o subtipo [T] e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun <T : Dinheiro> T.acrescentar(percentual: Percentual, arredondamento: MetodoArredondamento): T = percentual.acrescentarEm(this, arredondamento)

/**
 * Desconta [percentual] deste valor monetário (`this - aplicar(percentual)`), preservando o subtipo [T] e a política de arredondamento do receptor. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun <T : Dinheiro> T.descontar(percentual: Percentual): T = percentual.descontarDe(this)

/**
 * Desconta [percentual] deste valor monetário (`this - aplicar(percentual)`), preservando o subtipo [T] e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun <T : Dinheiro> T.descontar(percentual: Percentual, arredondamento: MetodoArredondamento): T = percentual.descontarDe(this, arredondamento)

/**
 * Calcula a base "por dentro" (*gross-up*: `this / (1 - fator)`) para [percentual] em `[0%, 100%)`, preservando o subtipo [T] e a política de arredondamento do receptor. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun <T : Dinheiro> T.basePorDentro(percentual: Percentual): T = percentual.calcularBasePorDentro(this)

/**
 * Calcula a base "por dentro" (*gross-up*: `this / (1 - fator)`) para [percentual] em `[0%, 100%)`, preservando o subtipo [T] e retendo [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun <T : Dinheiro> T.basePorDentro(percentual: Percentual, arredondamento: MetodoArredondamento): T = percentual.calcularBasePorDentro(this, arredondamento)

/**
 * Avalia [bloco] no [MathContext] padrão ([MathContext.DECIMAL128]) e entrega [Real] arredondado com [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularReais(bloco: (MathContext) -> BigDecimal): Real = CalculadoraFinanceira.PADRAO.calcularReais { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] padrão ([MathContext.DECIMAL128]) e entrega [Real] arredondado com [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularReais(arredondamento: MetodoArredondamento, bloco: (MathContext) -> BigDecimal): Real = CalculadoraFinanceira.de(arredondamento).calcularReais { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] informado e entrega [Real] arredondado com [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularReais(
    arredondamento: MetodoArredondamento,
    precisao: MathContext,
    bloco: (MathContext) -> BigDecimal
): Real = CalculadoraFinanceira.de(arredondamento, precisao).calcularReais { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] padrão ([MathContext.DECIMAL128]) e entrega [Dolar] arredondado com [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularDolares(bloco: (MathContext) -> BigDecimal): Dolar = CalculadoraFinanceira.PADRAO.calcularDolares { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] padrão ([MathContext.DECIMAL128]) e entrega [Dolar] arredondado com [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularDolares(arredondamento: MetodoArredondamento, bloco: (MathContext) -> BigDecimal): Dolar = CalculadoraFinanceira.de(arredondamento).calcularDolares { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] informado e entrega [Dolar] arredondado com [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularDolares(
    arredondamento: MetodoArredondamento,
    precisao: MathContext,
    bloco: (MathContext) -> BigDecimal
): Dolar = CalculadoraFinanceira.de(arredondamento, precisao).calcularDolares { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] padrão ([MathContext.DECIMAL128]) e entrega [Euro] arredondado com [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularEuros(bloco: (MathContext) -> BigDecimal): Euro = CalculadoraFinanceira.PADRAO.calcularEuros { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] padrão ([MathContext.DECIMAL128]) e entrega [Euro] arredondado com [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularEuros(arredondamento: MetodoArredondamento, bloco: (MathContext) -> BigDecimal): Euro = CalculadoraFinanceira.de(arredondamento).calcularEuros { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] informado e entrega [Euro] arredondado com [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularEuros(
    arredondamento: MetodoArredondamento,
    precisao: MathContext,
    bloco: (MathContext) -> BigDecimal
): Euro = CalculadoraFinanceira.de(arredondamento, precisao).calcularEuros { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] padrão ([MathContext.DECIMAL128]) e entrega o subtipo canônico de [Dinheiro] para [moeda], arredondado com [MetodoArredondamento.ABNT_NBR_5891]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularEmMoeda(moeda: Moeda, bloco: (MathContext) -> BigDecimal): Dinheiro = CalculadoraFinanceira.PADRAO.calcularMoeda(moeda) { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] padrão ([MathContext.DECIMAL128]) e entrega o subtipo canônico de [Dinheiro] para [moeda], arredondado com [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularEmMoeda(
    moeda: Moeda,
    arredondamento: MetodoArredondamento,
    bloco: (MathContext) -> BigDecimal
): Dinheiro = CalculadoraFinanceira.de(arredondamento).calcularMoeda(moeda) { mc -> bloco(mc) }

/**
 * Avalia [bloco] no [MathContext] informado e entrega o subtipo canônico de [Dinheiro] para [moeda], arredondado com [arredondamento]. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun calcularEmMoeda(
    moeda: Moeda,
    arredondamento: MetodoArredondamento,
    precisao: MathContext,
    bloco: (MathContext) -> BigDecimal
): Dinheiro = CalculadoraFinanceira.de(arredondamento, precisao).calcularMoeda(moeda) { mc -> bloco(mc) }

/** Marcador de escopo para o DSL Kotlin de [TabelaProgressiva]. */
@DslMarker
public annotation class FinancasDsl

/**
 * Escopo de configuração declarativa de faixas para [TabelaProgressiva] em Kotlin.
 *
 * @param T subtipo monetário da tabela
 */
@FinancasDsl
public class EscopoTabelaProgressiva<T : Dinheiro> internal constructor(
    private val builder: TabelaProgressiva.Builder<T>
) {
    private var concluida: TabelaProgressiva<T>? = null

    /** Adiciona uma faixa limitada `(limiteAnterior, limiteSuperior]` com a [aliquota] informada. */
    public fun faixaAte(limiteSuperior: T, aliquota: Percentual): Unit {
        exigirEscopoAberto()
        builder.faixaAte(limiteSuperior, aliquota)
    }

    /** Adiciona uma faixa limitada interpretando [limiteSuperior] no modo `exato` da moeda da tabela. */
    public fun faixaAte(limiteSuperior: String, aliquota: Percentual): Unit {
        exigirEscopoAberto()
        builder.faixaAte(limiteSuperior, aliquota)
    }

    /** Encerra a tabela com a faixa aberta `(ultimoLimite, +infinito)` usando [aliquotaFinal]. */
    public fun faixaAcima(aliquotaFinal: Percentual): Unit {
        exigirEscopoAberto()
        concluida = builder.faixaAcima(aliquotaFinal)
    }

    private fun exigirEscopoAberto() {
        require(concluida == null) {
            "faixaAcima(aliquota) deve ser a última instrução e chamada exatamente uma vez no bloco da tabela progressiva."
        }
    }

    internal fun construir(): TabelaProgressiva<T> =
        requireNotNull(concluida) {
            "O bloco de configuração da tabela progressiva deve encerrar chamando faixaAcima(aliquota)."
        }
}

/** Constrói uma [TabelaProgressiva] em [Real] por meio do DSL declarativo. */
public fun tabelaProgressivaReais(bloco: EscopoTabelaProgressiva<Real>.() -> Unit): TabelaProgressiva<Real> =
    EscopoTabelaProgressiva(TabelaProgressiva.emReais()).apply(bloco).construir()

/** Constrói uma [TabelaProgressiva] em [Dolar] por meio do DSL declarativo. */
public fun tabelaProgressivaDolares(bloco: EscopoTabelaProgressiva<Dolar>.() -> Unit): TabelaProgressiva<Dolar> =
    EscopoTabelaProgressiva(TabelaProgressiva.emDolares()).apply(bloco).construir()

/** Constrói uma [TabelaProgressiva] em [Euro] por meio do DSL declarativo. */
public fun tabelaProgressivaEuros(bloco: EscopoTabelaProgressiva<Euro>.() -> Unit): TabelaProgressiva<Euro> =
    EscopoTabelaProgressiva(TabelaProgressiva.emEuros()).apply(bloco).construir()

/** Constrói uma [TabelaProgressiva] para [moeda] por meio do DSL declarativo. */
public fun tabelaProgressivaEmMoeda(
    moeda: Moeda,
    bloco: EscopoTabelaProgressiva<Dinheiro>.() -> Unit
): TabelaProgressiva<Dinheiro> =
    EscopoTabelaProgressiva(TabelaProgressiva.paraMoeda(moeda)).apply(bloco).construir()

/**
 * Formata este [Dinheiro] no perfil [FormatadorMonetario.PT_BR] (`"R$ 1.234,56"`). Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Dinheiro.formatar(): String = FormatadorMonetario.PT_BR.formatar(this)

/**
 * Formata este [Dinheiro] com a estratégia [apresentacao] informada. Um `null` vindo de Java falha com `NullPointerException` (verificação do parâmetro ou do núcleo).
 */
public fun Dinheiro.formatar(apresentacao: ApresentacaoMonetaria): String = apresentacao.formatar(this)

/** Formata este [Dinheiro] no perfil comercial brasileiro [FormatadorMonetario.PT_BR] (`"R$ 1.234,56"`). */
public fun Dinheiro.formatarPtBr(): String = FormatadorMonetario.PT_BR.formatar(this)

/** Formata este [Dinheiro] no perfil contábil brasileiro [FormatadorMonetario.CONTABIL_PT_BR] (`"(R$ 1.234,56)"`). */
public fun Dinheiro.formatarContabilPtBr(): String = FormatadorMonetario.CONTABIL_PT_BR.formatar(this)

/**
 * Formata este [Dinheiro] no perfil fiscal [FormatadorMonetario.SPED] (`"1234,56"`), que não admite sinal.
 *
 * @throws IllegalArgumentException se este valor for negativo (use `abs()` com campo de sinal próprio ou outro perfil)
 */
public fun Dinheiro.formatarSped(): String = FormatadorMonetario.SPED.formatar(this)

/**
 * Formata este [Dinheiro] não negativo em campo posicional inteiro de [largura] dígitos (`1..64`, CNAB).
 *
 * A largura e a escala são responsabilidade do chamador: o campo não carrega ponto decimal e a escala vem
 * das casas decimais da moeda deste valor. Uma quantia com 3 casas cabe na mesma largura e seria lida 10
 * vezes maior com 2 casas; confira ambas contra o leiaute (por exemplo, campo 20.3A do CNAB 240: 15
 * posições, 2 casas).
 *
 * @throws IllegalArgumentException se [largura] estiver fora de `1..64`, se este valor for negativo ou se exceder [largura]
 */
public fun Dinheiro.formatarPosicional(largura: Int): String =
    FormatadorPosicionalMonetario.deLargura(largura).formatar(this)

/**
 * Escreve este [Dinheiro] por extenso em português com [ExtensoMonetario.PADRAO].
 *
 * @throws IllegalArgumentException se o valor for negativo, se não houver vocabulário registrado para `(codigo, casasDecimais)` ou se a parte inteira exceder 999 quadrilhões
 *
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun Dinheiro.porExtenso(): String = ExtensoMonetario.PADRAO.formatar(this)

/**
 * Escreve este [Dinheiro] por extenso em português usando [apresentacao].
 *
 * @throws IllegalArgumentException se a estratégia rejeitar negativos (como [ExtensoMonetario.PADRAO]), se não houver vocabulário registrado para `(codigo, casasDecimais)` ou se a parte inteira exceder 999 quadrilhões
 *
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun Dinheiro.porExtenso(apresentacao: ApresentacaoMonetaria): String = apresentacao.formatar(this)

/**
 * Interpreta estritamente esta string como [Real] com [FormatadorMonetario.PT_BR] e [MetodoArredondamento.ABNT_NBR_5891].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerReais(): Real = FormatadorMonetario.PT_BR.lerReais(this)

/**
 * Interpreta estritamente esta string como [Real] usando [leitor] e [MetodoArredondamento.ABNT_NBR_5891].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerReais(leitor: LeitorMonetario): Real = leitor.lerReais(this, MetodoArredondamento.ABNT_NBR_5891)

/**
 * Interpreta estritamente esta string como [Real] usando [leitor] e retendo [arredondamento].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerReais(leitor: LeitorMonetario, arredondamento: MetodoArredondamento): Real = leitor.lerReais(this, arredondamento)

/**
 * Interpreta estritamente esta string como [Dolar] com [FormatadorMonetario.PT_BR] e [MetodoArredondamento.ABNT_NBR_5891].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerDolares(): Dolar = FormatadorMonetario.PT_BR.lerDolares(this)

/**
 * Interpreta estritamente esta string como [Dolar] usando [leitor] e [MetodoArredondamento.ABNT_NBR_5891].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerDolares(leitor: LeitorMonetario): Dolar = leitor.lerDolares(this, MetodoArredondamento.ABNT_NBR_5891)

/**
 * Interpreta estritamente esta string como [Dolar] usando [leitor] e retendo [arredondamento].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerDolares(leitor: LeitorMonetario, arredondamento: MetodoArredondamento): Dolar = leitor.lerDolares(this, arredondamento)

/**
 * Interpreta estritamente esta string como [Euro] com [FormatadorMonetario.PT_BR] e [MetodoArredondamento.ABNT_NBR_5891].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerEuros(): Euro = FormatadorMonetario.PT_BR.lerEuros(this)

/**
 * Interpreta estritamente esta string como [Euro] usando [leitor] e [MetodoArredondamento.ABNT_NBR_5891].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerEuros(leitor: LeitorMonetario): Euro = leitor.lerEuros(this, MetodoArredondamento.ABNT_NBR_5891)

/**
 * Interpreta estritamente esta string como [Euro] usando [leitor] e retendo [arredondamento].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerEuros(leitor: LeitorMonetario, arredondamento: MetodoArredondamento): Euro = leitor.lerEuros(this, arredondamento)

/**
 * Interpreta estritamente esta string em [moeda] com [FormatadorMonetario.PT_BR] e [MetodoArredondamento.ABNT_NBR_5891].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerMoeda(moeda: Moeda): Dinheiro = FormatadorMonetario.PT_BR.lerMoeda(this, moeda)

/**
 * Interpreta estritamente esta string em [moeda] usando [leitor] e [MetodoArredondamento.ABNT_NBR_5891].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerMoeda(moeda: Moeda, leitor: LeitorMonetario): Dinheiro =
    leitor.lerMoeda(this, moeda, MetodoArredondamento.ABNT_NBR_5891)

/**
 * Interpreta estritamente esta string em [moeda] usando [leitor] e retendo [arredondamento].
 *
 * @throws IllegalArgumentException se o texto não obedecer exatamente ao formato esperado
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerMoeda(moeda: Moeda, leitor: LeitorMonetario, arredondamento: MetodoArredondamento): Dinheiro = leitor.lerMoeda(this, moeda, arredondamento)

/**
 * Interpreta estritamente esta string no perfil fiscal [FormatadorMonetario.SPED] como [Real], com [MetodoArredondamento.ABNT_NBR_5891].
 *
 * @throws IllegalArgumentException se a string violar o formato SPED (`1234,56`) ou trouxer sinal (`-` ou `+`)
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerReaisSped(): Real = FormatadorMonetario.SPED.lerReais(this)

/**
 * Interpreta estritamente esta string no perfil fiscal [FormatadorMonetario.SPED] como [Real], retendo [arredondamento].
 *
 * @throws IllegalArgumentException se a string violar o formato SPED (`1234,56`) ou trouxer sinal (`-` ou `+`)
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerReaisSped(arredondamento: MetodoArredondamento): Real = FormatadorMonetario.SPED.lerReais(this, arredondamento)

/**
 * Interpreta estritamente este campo posicional de [largura] exata (`1..64`) como [Real] (2 casas), com [MetodoArredondamento.ABNT_NBR_5891]. A largura e a escala são responsabilidade do chamador.
 *
 * @throws IllegalArgumentException se [largura] estiver fora de `1..64`, `length != largura`, houver caracteres não ASCII `0..9` ou mais de 38 dígitos significativos
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerReaisPosicional(largura: Int): Real = FormatadorPosicionalMonetario.deLargura(largura).lerReais(this)

/**
 * Interpreta estritamente este campo posicional de [largura] exata (`1..64`) como [Real] (2 casas), retendo [arredondamento]. A largura e a escala são responsabilidade do chamador.
 *
 * @throws IllegalArgumentException se [largura] estiver fora de `1..64`, `length != largura`, houver caracteres não ASCII `0..9` ou mais de 38 dígitos significativos
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerReaisPosicional(largura: Int, arredondamento: MetodoArredondamento): Real = FormatadorPosicionalMonetario.deLargura(largura).lerReais(this, arredondamento)

/**
 * Interpreta estritamente este campo posicional de [largura] exata (`1..64`) como [Dolar] (2 casas), com [MetodoArredondamento.ABNT_NBR_5891]. A largura e a escala são responsabilidade do chamador.
 *
 * @throws IllegalArgumentException se [largura] estiver fora de `1..64`, `length != largura`, houver caracteres não ASCII `0..9` ou mais de 38 dígitos significativos
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerDolaresPosicional(largura: Int): Dolar = FormatadorPosicionalMonetario.deLargura(largura).lerDolares(this)

/**
 * Interpreta estritamente este campo posicional de [largura] exata (`1..64`) como [Dolar] (2 casas), retendo [arredondamento]. A largura e a escala são responsabilidade do chamador.
 *
 * @throws IllegalArgumentException se [largura] estiver fora de `1..64`, `length != largura`, houver caracteres não ASCII `0..9` ou mais de 38 dígitos significativos
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerDolaresPosicional(largura: Int, arredondamento: MetodoArredondamento): Dolar = FormatadorPosicionalMonetario.deLargura(largura).lerDolares(this, arredondamento)

/**
 * Interpreta estritamente este campo posicional de [largura] exata (`1..64`) como [Euro] (2 casas), com [MetodoArredondamento.ABNT_NBR_5891]. A largura e a escala são responsabilidade do chamador.
 *
 * @throws IllegalArgumentException se [largura] estiver fora de `1..64`, `length != largura`, houver caracteres não ASCII `0..9` ou mais de 38 dígitos significativos
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerEurosPosicional(largura: Int): Euro = FormatadorPosicionalMonetario.deLargura(largura).lerEuros(this)

/**
 * Interpreta estritamente este campo posicional de [largura] exata (`1..64`) como [Euro] (2 casas), retendo [arredondamento]. A largura e a escala são responsabilidade do chamador.
 *
 * @throws IllegalArgumentException se [largura] estiver fora de `1..64`, `length != largura`, houver caracteres não ASCII `0..9` ou mais de 38 dígitos significativos
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerEurosPosicional(largura: Int, arredondamento: MetodoArredondamento): Euro = FormatadorPosicionalMonetario.deLargura(largura).lerEuros(this, arredondamento)

/**
 * Interpreta estritamente este campo posicional de [largura] exata (`1..64`) na [moeda] informada, com [MetodoArredondamento.ABNT_NBR_5891].
 *
 * @throws IllegalArgumentException se [largura] estiver fora de `1..64`, `length != largura`, houver caracteres não ASCII `0..9` ou mais de 38 dígitos significativos
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerMoedaPosicional(largura: Int, moeda: Moeda): Dinheiro = FormatadorPosicionalMonetario.deLargura(largura).lerMoeda(this, moeda)

/**
 * Interpreta estritamente este campo posicional de [largura] exata (`1..64`) na [moeda] informada, retendo [arredondamento].
 *
 * @throws IllegalArgumentException se [largura] estiver fora de `1..64`, `length != largura`, houver caracteres não ASCII `0..9` ou mais de 38 dígitos significativos
 * @throws NullPointerException se um `null` vindo de Java chegar ao núcleo
 */
public fun String.lerMoedaPosicional(largura: Int, moeda: Moeda, arredondamento: MetodoArredondamento): Dinheiro = FormatadorPosicionalMonetario.deLargura(largura).lerMoeda(this, moeda, arredondamento)
