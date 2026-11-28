# Quickstart · Spec 013 — Juros, equivalência de taxas e amortização (Price e SAC)

## Pré-requisitos

- JDK 8 ou JDK 21 e o Maven Wrapper na raiz. Os valores abaixo são vetores sintéticos verificados em `BigDecimal` de 100 dígitos nos JDK 8 e 21 (ver [research.md](research.md)).

## Java

```java
Juros juros = Juros.PADRAO; // DECIMAL128

// 1. Juros compostos e pró-rata (sem double)
Real capital = Real.de("1000.00");
Percentual umPorCento = Percentual.de("1");
juros.montanteComposto(capital, umPorCento, Prazo.periodos(12));     // BRL 1126.83
juros.jurosCompostos(capital, umPorCento, Prazo.periodos(12));       // BRL 126.83
juros.montanteComposto(capital, umPorCento, Prazo.fracao(45, 30));   // BRL 1015.04
juros.montanteSimples(capital, umPorCento, Prazo.fracao(45, 30));    // BRL 1015.00

// 2. Taxa equivalente e série acumulada
juros.taxaEquivalente(Percentual.de("12"), Prazo.fracao(1, 12)).getFator();
// 0.009488792934582974126355069193493956
Percentual diaria = juros.taxaEquivalente(Percentual.de("13.65"), ConvencaoDias.ANO_DIAS_UTEIS_252.emDias(1));
// fator 0.0005078803732618577986939783524132244 (a.d., base 252)
juros.taxaEquivalente(umPorCento, Prazo.periodos(12)).getPontosPercentuais();
// 12.6825030131969720661201
List<Percentual> serie = Arrays.asList(Percentual.de("1"), Percentual.de("2"), Percentual.de("3"));
juros.fatorAcumulado(serie);               // 1.061106
juros.aplicarSerie(capital, serie);        // BRL 1061.11 (montante)

// 3. Cronogramas Price e SAC reconciliados ao centavo
CronogramaAmortizacao<Real> price = SistemaAmortizacao.PRICE.gerar(capital, umPorCento, 12);
price.getParcelas().get(0).getPrestacao();   // BRL 88.85
price.getParcelas().get(11).getPrestacao();  // BRL 88.84 (última parcela absorve o resíduo)
price.getTotalJuros();                       // BRL 66.19
price.getTotalAmortizado();                  // BRL 1000.00 == principal

CronogramaAmortizacao<Real> sac = SistemaAmortizacao.SAC.gerar(capital, umPorCento, 12);
sac.getParcelas().get(0).getAmortizacao();   // BRL 83.34 (4 primeiras) ; demais BRL 83.33
sac.getTotalJuros();                         // BRL 65.00

// 4. Motor do consumidor (sistema americano) validado pelos mesmos tipos
MotorAmortizacao<Real> americano = (principal, taxa, n) -> {
    List<ParcelaAmortizacao<Real>> parcelas = new ArrayList<>();
    for (int k = 1; k <= n; k++) {
        Real juroDoPeriodo = taxa.aplicarSobre(principal);
        Real amortizacao = (k == n) ? principal : Real.deInteiro(0);
        parcelas.add(ParcelaAmortizacao.de(k, principal, juroDoPeriodo, amortizacao));
    }
    return CronogramaAmortizacao.de(principal, taxa, parcelas);
};
```

> O sistema americano acima ilustra o contrato (juros periódicos e principal na última parcela); a versão testada fica em `AmortizacaoAmericanaConsumidorContractTest` e em `JurosAmortizacaoExemplosTest` (tarefas T024 e T035).

## Kotlin

```kotlin
val capital = "1000.00".reais()
val taxa = Percentual.de("1")

capital.montanteComposto(taxa, 12.periodos)            // BRL 1126.83
capital.montanteComposto(taxa, 45L diasEm ConvencaoDias.MES_COMERCIAL_30) // BRL 1015.04
Percentual.de("12").equivalente(Prazo.fracao(1, 12)).fator // 0.009488792934582974126355069193493956
listOf(Percentual.de("1"), Percentual.de("2"), Percentual.de("3")).acumulada() // 6.1106%

val cronograma = capital.amortizar(SistemaAmortizacao.PRICE, taxa, 12)
cronograma.totalJuros                                   // BRL 66.19
```

## Comandos de validação

```powershell
.\mvnw.cmd -B -pl brasil4j-core test -Dtest=JurosTest,PrazoTest,CronogramaAmortizacaoTest
.\mvnw.cmd -B clean verify
```
