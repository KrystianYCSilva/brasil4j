# Quickstart · Spec 012 — Formatação monetária (pt-BR, SPED, CNAB) e valor por extenso

## Java 8 (`brasil4j-core`)

```java
import io.github.brasil4j.financas.ExtensoMonetario;
import io.github.brasil4j.financas.FormatadorMonetario;
import io.github.brasil4j.financas.FormatadorPosicionalMonetario;
import io.github.brasil4j.financas.Real;

Real valor = Real.de("1234.56");
Real estorno = Real.de("-1234.56");

// 1. Perfis determinísticos em JDK 8 e JDK 21 (espaço ASCII 0x20, sem NBSP):
String ptBr = FormatadorMonetario.PT_BR.formatar(valor);                 // "R$ 1.234,56"
String contabil = FormatadorMonetario.CONTABIL_PT_BR.formatar(estorno);  // "(R$ 1.234,56)"
String sped = FormatadorMonetario.SPED.formatar(valor);                  // "1234,56" (SPED não admite sinal: negativos lançam IllegalArgumentException; use valor.abs() com IND_DC)
Real lido = FormatadorMonetario.PT_BR.lerReais("R$ 1.234,56");           // BRL 1234.56

// 2. Campo posicional inteiro em unidades mínimas (CNAB 240/400):
FormatadorPosicionalMonetario cnab15 = FormatadorPosicionalMonetario.deLargura(15);
String campoCnab = cnab15.formatar(valor);                               // "000000000123456"
Real doCnab = cnab15.lerReais(campoCnab);                                // BRL 1234.56

// 3. Valor por extenso em português brasileiro:
String recibo = ExtensoMonetario.porExtenso(valor);
// "mil duzentos e trinta e quatro reais e cinquenta e seis centavos"
String milhao = ExtensoMonetario.porExtenso(Real.de("1000000.00"));
// "um milhão de reais"
```

## Kotlin (`brasil4j-kotlin`)

```kotlin
import io.github.brasil4j.kotlin.financas.*

val valor = "1234.56".reais()
valor.formatarPtBr()          // "R$ 1.234,56"
(-valor).formatarContabilPtBr() // "(R$ 1.234,56)"
valor.formatarSped()          // "1234,56" (negativos são rejeitados: SPED não admite sinal)
valor.formatarPosicional(15)  // "000000000123456"
valor.porExtenso()            // "mil duzentos e trinta e quatro reais e cinquenta e seis centavos"

val doSped = "1234,56".lerReaisSped()
```
