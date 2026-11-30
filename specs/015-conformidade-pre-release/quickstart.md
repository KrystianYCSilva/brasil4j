# Quickstart · Spec 015 — Conformidade de contratos antes da v0.3.0

Exemplos de uso da superfície nova e comandos de verificação. Os trechos Java são compilados como testes em `brasil4j-exemplos` (T068).

## Java 8

```java
// Moeda determinística (mesmo resultado em JDK 8 e 21)
Moeda usd = Moeda.deJdk(Currency.getInstance("USD"), 2);      // Moeda.USD, símbolo "US$"
Moeda iene = Moeda.deJdk(Currency.getInstance("JPY"), 0);     // símbolo "JPY"
Moeda bra = Moeda.de("BRX", 2, "R$");                          // repertório padrão
Moeda outra = Moeda.de("BRX", 2, "BRX");
bra.equals(outra);                                             // false: a igualdade da biblioteca inclui o símbolo
Moeda.mesmaMoeda(bra, outra);                                  // true: compatibilidade aritmética por (código, casas)

// Regra de símbolo do consumidor (aceita emoji); invariantes (1..16 unidades) continuam valendo
RegraDominio<String> aceitaEmoji = RegraDominio.aceitarTudo();   // ou regra própria que devolve Optional.empty()
Moeda moeda = Moeda.de("XCN", 2, "🪙", aceitaEmoji);

// Nulos e mensagens estáticas
Real.de((String) null);                                        // NullPointerException
Real.de("1").somarMesmaMoeda(Dolar.de("1"));                   // IAE "Operação inválida entre moedas distintas."

// Câmbio do consumidor (spread de 1%), sem editar a biblioteca
ConversaoMonetaria comSpread = (valor, destino, arr) ->
        TaxaCambio.umDolarEmReais("5.00").converter(valor, arr).multiplicar(new BigDecimal("0.99"), arr);
Dinheiro reais = Dolar.de("10").converter(comSpread, Moeda.BRL);   // BRL 49.50; o núcleo confere que o resultado é BRL

// Critério de resíduo do consumidor: menores restos primeiro (diferente do padrão); recebe só itens elegíveis
CriterioResiduo menoresRestos = (restos, unidades) -> {
    Integer[] idx = new Integer[restos.length];
    for (int i = 0; i < idx.length; i++) idx[i] = i;
    Arrays.sort(idx, (x, y) -> restos[x].compareTo(restos[y]));
    int[] escolhidos = new int[unidades];
    for (int i = 0; i < unidades; i++) escolhidos[i] = idx[i];
    return escolhidos;
};
List<Real> partes = Real.de("100.00").ratear(3, menoresRestos);

// Limites de política
Real.de("1000000.00").ratear(20_000, PoliticaResiduo.PRIMEIRAS_PARCELAS,
        RegraDominio.de(n -> n <= 25_000, "Parcelas acima do limite do consumidor."));
TabelaProgressiva<Real> tabela = TabelaProgressiva.emReais()
        .regraFaixas(RegraDominio.de(n -> n <= 1_500, "Faixas acima do limite do consumidor."))
        .faixaAte("2000.00", Percentual.de("0")).faixaAcima(Percentual.de("10"));

// SPED sem sinal via enum
FormatadorMonetario sped = FormatadorMonetario.builder()
        .exibicaoSimbolo(ExibicaoSimboloMonetario.NENHUM)
        .agrupamentoMilhar(AgrupamentoMilharMonetario.NENHUM)
        .separadorDecimal(SeparadorDecimalMonetario.VIRGULA)
        .formatoNegativo(FormatoNegativoMonetario.REJEITADO)
        .build();                                              // igual a FormatadorMonetario.SPED

// Extenso: subunidade opcional
VocabularioMoedaExtenso.BRL.getSubunidadeSingular();           // Optional.of("centavo")

// geografia
Uf.fromSigla("SP");                                            // Optional.of(Uf.SP)
Uf.fromSigla("sp");                                            // Optional.empty()
```

> O critério acima tem a forma contratada: recebe só os itens elegíveis (resto positivo), devolve exatamente `unidades` índices distintos relativos a eles e não é retido pelo núcleo; o núcleo rejeita o contrário com `IllegalArgumentException`. A versão testada está em `CriterioResiduoConsumidorContractTest` (T044).

## Kotlin

```kotlin
val a = "10,00".lerReais()                                  // sobrecarga sem argumentos (sem padrão)
val b = "10,00".lerReais(FormatadorMonetario.PT_BR, MetodoArredondamento.FINANCEIRO)
val c = 100.reaisInteiros().aplicar(10.porCento())          // usa o arredondamento do receptor
val d = calcularReais { mc -> BigDecimal.ONE.divide(BigDecimal(3), mc) }
```

## Verificação

```sh
./mvnw -B clean verify                       # JDK 8 e JDK 21 (Corretto)
./mvnw -B -pl brasil4j-core -Dtest=MoedaDeterminismoTest,EcoDiagnosticoTest,PoliticaNuloTest test
./mvnw -B -pl brasil4j-core test -Dtest='*ContractTest'
./mvnw -B -pl brasil4j-core -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage
./mvnw -B test -pl brasil4j-exemplos -am
python scripts/check-bytecode.py
# baseline como em .github/workflows/verify.yml: git archive v0.2.0 -> pasta temporária -> sh ./mvnw -B -ntp -Dmaven.test.skip=true package
python scripts/check-api-compatibility.py <pasta-baseline-v0.2.0-compilada> . <japicmp-0.26.1.jar> ~/.m2/repository   # compara os dois módulos
```

Resultado esperado: sem incompatibilidade `japicmp` vs `v0.2.0`; PIT global `>= 89%`; vetores de `MoedaDeterminismoTest` idênticos nos dois JDKs.
