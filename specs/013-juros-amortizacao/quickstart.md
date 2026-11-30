# Quickstart · Spec 013 — Juros, equivalência de taxas e amortização (Price e SAC)

## Pré-requisitos

- JDK 8 ou JDK 21 e o Maven Wrapper na raiz.
- Os valores abaixo são vetores verificados, com saída idêntica nos JDK 8 e 21 (ver [research.md](research.md)).

## Java

```java
Juros juros = Juros.PADRAO; // DECIMAL128 + regras padrão (prazo 36600/1000, fator simples > 0)

// 1. Juros compostos e pró-rata (sem double); juros == taxa do prazo aplicada sobre o capital
Real capital = Real.de("1000.00");
Percentual umPorCento = Percentual.de("1");
juros.montanteComposto(capital, umPorCento, Prazo.periodos(12));     // BRL 1126.83
juros.jurosCompostos(capital, umPorCento, Prazo.periodos(12));       // BRL 126.83
juros.montanteComposto(capital, umPorCento, Prazo.fracao(45, 30));   // BRL 1015.04
juros.taxaEquivalente(umPorCento, Prazo.fracao(45, 30)).aplicarSobre(capital); // BRL 15.04 (mesmos juros)
juros.montanteSimples(capital, umPorCento, Prazo.fracao(45, 30));    // BRL 1015.00 (taxa proporcional 1.5%)

// 2. Taxas equivalentes e bases de contagem
juros.taxaEquivalente(Percentual.de("12"), Prazo.fracao(1, 12)).getFator();
// 0.009488792934582974126355069193493956
juros.taxaEquivalente(Percentual.de("13.65"), ConvencaoDias.ANO_DIAS_UTEIS_252.emDias(1)).getFator();
// 0.0005078803732618577986939783524132244
juros.taxaEquivalente(Percentual.de("12"), ConvencaoDias.ANO_CIVIL_365.emDias(30)).getFator();
// 0.00935820316541351051435634632631843
List<Percentual> serie = Arrays.asList(Percentual.de("1"), Percentual.de("2"), Percentual.de("3"));
juros.fatorAcumulado(serie);               // 1.061106
juros.aplicarSerie(capital, serie);        // BRL 1061.11 (montante)

// 3. Limites e rejeições padrão (IllegalArgumentException, mensagem estática)
juros.fatorSimples(Percentual.de("-50"), Prazo.periodos(1));        // 0.5 (aceito)
juros.fatorSimples(Percentual.de("-50"), Prazo.periodos(3));        // IAE "O fator de juros simples deve ser positivo."
juros.fatorComposto(umPorCento, Prazo.fracao(1, 100000));           // IAE "O prazo excede os limites de cálculo (...)."

// 4. Customização sem editar a biblioteca (padrões seguros substituíveis)
Juros ampliado = Juros.PADRAO
        .comRegraPrazo(RegraDominio.de(p -> p.getDenominador() <= 100000 && p.getNumerador() <= 36600,
                "O prazo excede os limites de cálculo do contrato."))
        .comRegraFatorSimples(RegraDominio.aceitarTudo());
ampliado.montanteSimples(capital, Percentual.de("-50"), Prazo.periodos(3)); // BRL -500.00
Juros teto = Juros.com(new MathContext(34, RoundingMode.CEILING));
teto.jurosCompostos(Real.de("1.00", MetodoArredondamento.TETO), Percentual.deFator(new BigDecimal("1E-40")), Prazo.fracao(1, 1000)); // BRL 0.01
juros.jurosCompostos(Real.de("1.00", MetodoArredondamento.TETO), Percentual.deFator(new BigDecimal("1E-40")), Prazo.fracao(1, 1000)); // BRL 0.00 (taxa abaixo de 10^-40)

// 5. Cronogramas Price e SAC reconciliados ao centavo
CronogramaAmortizacao<Real> price = SistemaAmortizacao.PRICE.gerar(capital, umPorCento, 12);
price.getParcelas().get(0).getPrestacao();   // BRL 88.85
price.getParcelas().get(11).getPrestacao();  // BRL 88.84 (saldo residual + juros)
price.getTotalJuros();                       // BRL 66.19

CronogramaAmortizacao<Real> sac = SistemaAmortizacao.SAC.gerar(capital, umPorCento, 12);
sac.getTotalJuros();                         // BRL 65.00

// 6. Price degenerado: rejeitado por padrão, aceitável por regra
SistemaAmortizacao.PRICE.gerar(Real.de("1.00"), umPorCento, 1200);
// IAE "A prestação Price não amortiza o principal no primeiro período."
MotorAmortizacao<Real> priceTolerante = SistemaAmortizacao.price(RegraDominio.aceitarTudo());
priceTolerante.gerar(Real.de("1.00"), umPorCento, 1200).getTotalJuros(); // BRL 12.00 (quita na parcela 1200)

// 7. Motor do consumidor (sistema americano): valida o domínio antes de alocar e usa as fábricas públicas
MotorAmortizacao<Real> americano = (principal, taxa, n) -> {
    Objects.requireNonNull(principal, "O principal não pode ser nulo.");
    Objects.requireNonNull(taxa, "A taxa não pode ser nula.");
    if (!principal.isPositivo() || taxa.isNegativo() || n < 1 || n > 1200) {
        throw new IllegalArgumentException("Parâmetros do cronograma americano inválidos.");
    }
    List<ParcelaAmortizacao<Real>> parcelas = new ArrayList<>(n);
    Real zero = Real.deInteiro(0);
    for (int k = 1; k <= n; k++) {
        Real amortizacao = (k == n) ? principal : zero;
        parcelas.add(ParcelaAmortizacao.de(k, principal, taxa.aplicarSobre(principal), amortizacao));
    }
    return CronogramaAmortizacao.de(principal, taxa, parcelas);
};
```

> O sistema americano acima ilustra o contrato: juros periódicos e principal na última parcela. A versão testada fica em `AmortizacaoAmericanaConsumidorContractTest` e em `JurosAmortizacaoExemplosTest`. `Dinheiro.isPositivo()` e `Percentual.isNegativo()` já são API publicada; os nomes seguem a API pós-015 (`Moeda.deIso`, `MetodoArredondamento.deModoJdk`, `RegraDominio` existente).

## Kotlin

```kotlin
val capital = "1000.00".reais()
val taxa = Percentual.de("1")

capital.montanteComposto(taxa, 12.prazoEmPeriodos)                                // BRL 1126.83
capital.montanteComposto(taxa, 45L diasEm ConvencaoDias.MES_COMERCIAL_30)  // BRL 1015.04
capital.montanteComposto(taxa, 12.prazoEmPeriodos, MetodoArredondamento.TETO)     // política explícita (sobrecarga)
Percentual.de("12").equivalente(Prazo.fracao(1, 12)).fator                // 0.009488792934582974126355069193493956

val cronograma = capital.amortizar(SistemaAmortizacao.PRICE, taxa, 12)
cronograma.totalJuros                                                     // BRL 66.19
val tolerante: MotorAmortizacao<Real> = SistemaAmortizacao.price(RegraDominio.aceitarTudo())
"1.00".reais().amortizar(tolerante, taxa, 1200).totalJuros                // BRL 12.00
```

## Comandos de validação

```powershell
.\mvnw.cmd -B -pl brasil4j-core test -Dtest=JurosTest,PrazoTest,CronogramaAmortizacaoTest,PriceTest
.\mvnw.cmd -B clean verify
```
