# Contrato público planejado · Spec 015

Compatibilidade: `financas` nunca foi publicado (ausente em `v0.2.0`), portanto as mudanças abaixo são livres e entram na `v0.3.0` como superfície nova. `geografia` só recebe adição. Convenções de leitura: **antes** = `develop` em `6dd2aef`; **depois** = alvo desta spec; `NPE` = `NullPointerException` com mensagem estática; `IAE` = `IllegalArgumentException` com mensagem estática (`V.4`, sem eco).

## 1. Tabela de renomeações (Java)

Convenção única (`DQ-1`): fábrica a partir de uma origem se chama `deX` (`de`, `deIso`, `deJdk`, `deModoJdk`, `deFator`, `deLargura`, `deInteiro`, `deCentavos`, `dePontosBase`, `deUnidadesMinimas`). Nenhum identificador público de `financas` fica em inglês.

| # | Antes | Depois | Observação |
| --- | --- | --- | --- |
| 1 | `Moeda.of(String, int, String)` | `Moeda.de(String, int, String)` | mais a sobrecarga nova com `RegraDominio<String>` |
| 2 | `Moeda.iso(String, int)` | `Moeda.deIso(String, int)` | Javadoc: "formato ISO 4217" |
| 3 | `Moeda.fromJdkCurrency(Currency, int)` | `Moeda.deJdk(Currency, int)` | símbolo determinístico |
| 4 | `MetodoArredondamento.fromRoundingMode(RoundingMode)` | `MetodoArredondamento.deModoJdk(RoundingMode)` | |
| 5 | `Dinheiro.converter(TaxaCambio)` e `(TaxaCambio, MetodoArredondamento)` | **mantidas**; novas `Dinheiro.converter(ConversaoMonetaria, Moeda)` e `(ConversaoMonetaria, Moeda, MetodoArredondamento)` | parâmetro generalizado; `TaxaCambio` continua aceita |
| 6 | `Dinheiro.ratear(int, PoliticaResiduo)` e subclasses | `ratear(int, CriterioResiduo)` | `PoliticaResiduo implements CriterioResiduo` |
| 7 | `FormatadorMonetario` com `boolean semSinal` privado | sem booleano; `FormatoNegativoMonetario.REJEITADO` | ver §6 |
| 8 | `VocabularioMoedaExtenso.getSubunidadeSingular(): String` (nulo) | `Optional<String>` | também plural e gênero |
| 9 | `Moeda.of(…)` etc. nos exemplos, README, `recorte.md` | renomeados | `TQ-8`: quebra documentada |

Mantidos sem mudança por já seguirem a convenção: `Moeda.mesmaMoeda`, `Dinheiro.de/exato/deInteiro/deUnidadesMinimas/zero`, `Real.deCentavos`, `TaxaCambio.de`, `Percentual.de/deFator/dePontosBase`, `ExtensoMonetario.de/porExtenso`, `FormatadorPosicionalMonetario.deLargura`, `CalculadoraFinanceira.de`.

## 2. Contratos novos em `io.github.brasil4j.financas`

```java
@FunctionalInterface
public interface RegraDominio<T> {                                  // contrato idêntico ao da Spec 013, seção 1
    Optional<String> verificar(T valor);                            // vazio = aceito; presente = mensagem estática (quem aplica lança IAE)
    static <T> RegraDominio<T> de(Predicate<? super T> condicao, String mensagemRejeicao); // NPE: "A condição da regra não pode ser nula." / "A mensagem de rejeição não pode ser nula."
    static <T> RegraDominio<T> aceitarTudo();                       // singleton
    default RegraDominio<T> e(RegraDominio<? super T> proxima);     // primeira rejeição vence; NPE: "A regra seguinte não pode ser nula."
}

@FunctionalInterface
public interface ConversaoMonetaria {
    Dinheiro converter(Dinheiro valor, Moeda destino, MetodoArredondamento arredondamento);
    // O núcleo (Dinheiro.converter) valida: valor, destino e arredondamento nao nulos (NPE); resultado nao nulo e da moeda
    // destino por (codigo, casas) (IAE estatica); reaplica a politica solicitada (comArredondamento). A estrategia e dona do par:
    // origem do valor e destino suportado (IAE estatica). Implementacao: deterministica, <= 38 digitos, sem efeitos colaterais.
}

@FunctionalInterface
public interface CriterioResiduo {
    int[] escolher(BigInteger[] restos, int unidades);
    // restos: fracoes restantes POSITIVAS dos itens ELEGIVEIS (pesos zero e faixas de valor exato zero nunca aparecem), na ordem
    // original, copia defensiva (o criterio pode modifica-la). Devolve exatamente `unidades` indices DISTINTOS relativos a esse
    // array (0 <= i < restos.length). O nucleo copia o retorno, valida (IAE estatica) e mapeia aos itens; cada item recebe no
    // maximo uma unidade extra. Escolha livre entre elegiveis; so PoliticaResiduo garante maiores restos.
}

public final class LimitesMonetarios {                              // construtor privado
    public static final int PRECISAO_MAXIMA = 38;
    public static final int CASAS_DECIMAIS_MAXIMAS = 18;
    public static final int TAMANHO_MAXIMO_CODIGO = 16;
    public static final int TAMANHO_MAXIMO_SIMBOLO = 16;
    public static final int TAMANHO_MAXIMO_NOME_EXTENSO = 48;
    public static final int ESCALA_MAXIMA_PERCENTUAL = 40;
    public static final int TETO_ABSOLUTO_ITENS = 1_000_000;
    public static final RegraDominio<String> REGRA_SIMBOLO_PADRAO;             // repertório explícito (data-model M2)
    public static final RegraDominio<Integer> REGRA_ITENS_DISTRIBUICAO_PADRAO; // 1..10.000
    public static final RegraDominio<Integer> REGRA_FAIXAS_PADRAO;             // 1..999
}
```

`TaxaCambio` passa a `public final class TaxaCambio implements ConversaoMonetaria` (`converter(Dinheiro, Moeda, MetodoArredondamento)` valida origem e destino da taxa; `TaxaCambio.de` rejeita origem e destino da mesma moeda por `(código, casas)` mesmo com símbolos diferentes, `TaxaCambio.java:65`). `PoliticaResiduo` passa a `public enum PoliticaResiduo implements CriterioResiduo` (mesmas constantes, mesma ordem).

## 3. `Moeda`

```java
// antes
Moeda BRL, USD, EUR;
String getCodigo();  int getCasasDecimais();  default String getSimbolo();
static Moeda iso(String codigo, int casasDecimais);
static Moeda of(String codigo, int casasDecimais, String simbolo);
static Moeda fromJdkCurrency(Currency currency, int casasDecimais);
static boolean mesmaMoeda(Moeda a, Moeda b);

// depois
Moeda BRL, USD, EUR;                                                    // inalteradas
String getCodigo();  int getCasasDecimais();  default String getSimbolo();
static Moeda deIso(String codigo, int casasDecimais);                   // IAE: formato [A-Z]{3} ou casas fora de 0..18; nulo de codigo: NPE
static Moeda de(String codigo, int casasDecimais, String simbolo);      // repertório padrão (data-model M2)
static Moeda de(String codigo, int casasDecimais, String simbolo,
                RegraDominio<String> regraSimbolo);                     // invariantes primeiro, regra depois; NPE se nulos
static Moeda deJdk(Currency currency, int casasDecimais);               // NPE se currency nulo
static boolean mesmaMoeda(Moeda a, Moeda b);                            // nulo aceito -> false
```

Mensagens (todas estáticas): código inválido (`"O código da moeda deve conter entre 1 e 16 caracteres ASCII visíveis sem espaços."`, mantida), símbolo (`"O símbolo da moeda deve conter entre 1 e 16 caracteres."`, mantida), símbolo fora do repertório (`"O símbolo da moeda contém caractere fora do repertório permitido."`, nova; substitui as duas mensagens de controle/formatação), substituto isolado (mantida).

Igualdade documentada em `Moeda`: definida pela implementação; as implementações da biblioteca (`MoedaPadrao`) comparam `(código, casas, símbolo)` em `equals`/`hashCode`; `toString` é o código. A compatibilidade aritmética usa `Moeda.mesmaMoeda` / `ValidacaoMoeda.mesmaMoeda` por `(código, casas)` (símbolo ignorado), em `Dinheiro`, `TaxaCambio` e `TabelaProgressiva`, incluindo `equals`/`hashCode` desses tipos (D-18).

## 4. Conversão, rateio, alocação e apuração

```java
// Dinheiro (todas final ou abstract como hoje)
public final Dinheiro converter(TaxaCambio taxa);                                                 // inalterada
public final Dinheiro converter(TaxaCambio taxa, MetodoArredondamento novo);                       // inalterada
public final Dinheiro converter(ConversaoMonetaria conversao, Moeda destino);                    // NPE se nulos; usa getArredondamento()
public final Dinheiro converter(ConversaoMonetaria conversao, Moeda destino, MetodoArredondamento novo); // NPE se nulos; IAE se retorno nulo ou de outra moeda
public abstract List<? extends Dinheiro> ratear(int parcelas);                                  // PRIMEIRAS_PARCELAS
public abstract List<? extends Dinheiro> ratear(int parcelas, CriterioResiduo criterio);
public abstract List<? extends Dinheiro> ratear(int parcelas, CriterioResiduo criterio, RegraDominio<Integer> regraParcelas);
public abstract List<? extends Dinheiro> alocar(List<BigDecimal> pesos);                        // PRIMEIRAS_PARCELAS
public abstract List<? extends Dinheiro> alocar(List<BigDecimal> pesos, CriterioResiduo criterio);
public abstract List<? extends Dinheiro> alocar(List<BigDecimal> pesos, CriterioResiduo criterio, RegraDominio<Integer> regraPesos);
```

Subclasses (`Real`, `Dolar`, `Euro`, `QuantiaMonetaria`) sobrescrevem com retorno covariante (`List<Real>` etc.), como hoje. A regra é avaliada com `parcelas` (ou `pesos.size()`); rejeição vira `IAE` com a mensagem da regra; depois da regra o núcleo impõe `1..LimitesMonetarios.TETO_ABSOLUTO_ITENS` (`IAE` estática `"A quantidade de itens excede o teto absoluto permitido."`). Sem regra explícita vale `REGRA_ITENS_DISTRIBUICAO_PADRAO` (mensagem estática `"A quantidade de itens da distribuição está fora do limite permitido."`). Lista de pesos com elemento nulo: NPE; `regraParcelas`/`regraPesos` nula: NPE.

```java
// TabelaProgressiva<T>
public ApuracaoProgressiva<T> apurar(T base);                                        // inalterada
public ApuracaoProgressiva<T> apurar(T base, ModoApuracaoProgressiva modo);          // inalterada
public ApuracaoProgressiva<T> apurar(T base, ModoApuracaoProgressiva modo,
                                     MetodoArredondamento arredondamento);           // inalterada
public ApuracaoProgressiva<T> apurar(T base, ModoApuracaoProgressiva modo,
                                     MetodoArredondamento arredondamento,
                                     CriterioResiduo reconciliacao);                 // nova
// TabelaProgressiva.Builder<T>
public Builder<T> regraFaixas(RegraDominio<Integer> regra);   // nova; padrão REGRA_FAIXAS_PADRAO; NPE se nula; ISE se já houver faixa ou builder selado
```

`ModoApuracaoProgressiva` permanece `enum { NO_TOTAL, POR_FAIXA }` (`D-06`).

## 5. Política de nulos (`D-03`)

Toda a superfície pública de `financas` rejeita `null` em parâmetro de referência com `NPE` (`Objects.requireNonNull(x, "mensagem estática")`). Exceções documentadas: `Moeda.mesmaMoeda(a, b)` (devolve `false`), `equals(Object)`, `compareTo` das classes `Comparable` (NPE padrão do contrato). A mensagem estática é contrato (`TQ-6`).

Classes e métodos afetados (mudam de `IAE` para `NPE`): ver `research.md` R2 (47 pontos). Exemplos: `Dinheiro.somarMesmaMoeda(null)`, `Dinheiro.converter(null)`, `Percentual.somar(null)`, `TaxaCambio.converter(null)`, `TabelaProgressiva.apurar(null)`, `ExtensoMonetario.porExtenso(null)`, `FormatadorMonetario.formatar(null)`, `FormatadorMonetario.Builder.exibicaoSimbolo(null)`, `CalculadoraFinanceira.de(null)`, `MetodoArredondamento.deModoJdk(null)`, `LeitorMonetario.lerMoeda(null, …)`.

Retorno nulo de callback (**não** é argumento nulo): `CalculoFinanceiro.calcular`, `MetodoArredondamento.arredondar`, `ConversaoMonetaria.converter`, `CriterioResiduo.escolher` e `LeitorMonetario.lerMoeda` que devolvem `null` continuam `IAE` estática (helper distinto do `requireNonNull` de argumentos; hoje compartilham `AritmeticaMonetaria.exigirBigDecimalPadrao`, `:51-59`). Mensagens e exceções propagadas de callbacks seguem o contrato do consumidor.

Mensagens estáticas novas (substituem as que ecoavam dados):

| Local | Antes | Depois |
| --- | --- | --- |
| `Dinheiro.exigirMesmaMoeda` | `"Operação inválida entre moedas distintas: " + a + " e " + b + "."` | `"Operação inválida entre moedas distintas."` |
| `TaxaCambio.converter` | `"A moeda do valor (X) diverge da moeda de origem da taxa (Y)."` | `"A moeda do valor diverge da moeda de origem da taxa."` |
| `TaxaCambio.converterParBidirecional` | `"A taxa de câmbio (A->B) não corresponde ao par (C->D)."` | `"A taxa de câmbio não corresponde ao par de moedas informado."` |
| `TabelaProgressiva.exigirBaseValida` | `"A moeda da base (X) diverge da moeda da tabela (Y)."` | `"A moeda da base diverge da moeda da tabela."` |
| `TabelaProgressiva.Builder.faixaAte` | `"A moeda do limite (X) diverge da moeda da tabela (Y)."` | `"A moeda do limite diverge da moeda da tabela."` |
| `QuantiaMonetaria.exigirMoedaNaoReservada` | `"Use Real, Dolar, Euro ou Dinheiro.de para moedas dedicadas (BRL/2)."` | `"Use Real, Dolar, Euro ou Dinheiro.de para moedas dedicadas."` |
| `ApuracaoProgressiva.getAliquotaEfetiva` | `"A quantidade de casas percentuais deve estar entre 0 e 18: 19"` | `"A quantidade de casas percentuais deve estar entre 0 e 18."` |

Mensagens que citam o **limite fixo** da biblioteca (`"... entre 1 e 10.000."`, `"... no máximo 999 faixas ..."`) não ecoam dado do chamador, mas passam a ser genéricas porque o limite é uma `RegraDominio` substituível: `"A quantidade de itens da distribuição está fora do limite permitido."` e `"A quantidade de faixas da tabela progressiva está fora do limite permitido."`; a mensagem da regra do consumidor é usada como está.

## 6. Apresentação e leitura

```java
// FormatoNegativoMonetario
SINAL_ANTES_DO_SIMBOLO, SINAL_APOS_O_SIMBOLO, PARENTESES_CONTABIL,
REJEITADO            // novo: formatar rejeita negativo; lerMoeda rejeita '-', '+' e parênteses

// FormatadorMonetario
public static final FormatadorMonetario SPED;     // NENHUM, NENHUM, VIRGULA, REJEITADO (igualdade com Builder equivalente)
public Builder.formatoNegativo(FormatoNegativoMonetario f)   // aceita REJEITADO; NPE se nulo
// removido: qualquer referência pública ou privada a boolean semSinal
```

Validações do `Builder.build()` inalteradas, mais: `REJEITADO` é compatível com qualquer exibição, agrupamento e separador.

## 7. Extenso

```java
// VocabularioMoedaExtenso
public Optional<String> getSubunidadeSingular();
public Optional<String> getSubunidadePlural();
public Optional<GeneroGramatical> getGeneroSubunidade();
public boolean temSubunidade();                       // mantido (açúcar para isPresent)
```

## 8. `MetodoArredondamento`

```java
MetodoArredondamento ABNT_NBR_5891;   // identificador mantido; Javadoc: "desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14)"
static MetodoArredondamento deModoJdk(RoundingMode modo);    // NPE se nulo; IAE para UNNECESSARY
BigDecimal arredondar(BigDecimal valor, int casasDecimais);  // Javadoc ganha "Restrição de política customizada" (research R5)
```

## 9. Kotlin (`io.github.brasil4j.kotlin.financas`, `Financas.kt`)

Política (`D-07`, `KA-6`): nenhuma função pública usa argumento padrão; cada combinação vira sobrecarga explícita com o mesmo nome. Representante por grupo (as demais seguem o mesmo molde):

```kotlin
// antes
public fun String.reais(arredondamento: MetodoArredondamento = MetodoArredondamento.ABNT_NBR_5891): Real
// depois
public fun String.reais(): Real = Real.de(this)
public fun String.reais(arredondamento: MetodoArredondamento): Real = Real.de(this, arredondamento)
```

| Grupo | Funções | Sobrecargas depois |
| --- | --- | --- |
| Criação | `String/BigDecimal.reais`, `dolares`, `euros`; `Long/Int.reaisInteiros`, `dolaresInteiros`, `eurosInteiros`; `Long.centavosReais`, `centavosDolares`, `centavosEuros` | `()` e `(arredondamento)` |
| Moeda genérica | `String/BigDecimal.emMoeda(moeda)` | `(moeda)` e `(moeda, arredondamento)` |
| Percentual | `T.aplicar`, `acrescentar`, `descontar`, `basePorDentro` | `(percentual)` (usa o arredondamento do receptor) e `(percentual, arredondamento)` |
| Cálculo | `calcularReais`, `calcularDolares`, `calcularEuros` | `(bloco)`, `(arredondamento, bloco)`, `(arredondamento, precisao, bloco)` |
| Cálculo genérico | `calcularEmMoeda` | `(moeda, bloco)`, `(moeda, arredondamento, bloco)`, `(moeda, arredondamento, precisao, bloco)` |
| Apresentação | `Dinheiro.formatar`, `Dinheiro.porExtenso` | `()` e `(apresentacao)` |
| Leitura | `String.lerReais`, `lerDolares`, `lerEuros` | `()`, `(leitor)`, `(leitor, arredondamento)` |
| Leitura genérica | `String.lerMoeda(moeda, …)` | `(moeda)`, `(moeda, leitor)`, `(moeda, leitor, arredondamento)` |
| SPED e posicional | `lerReaisSped`, `lerReaisPosicional(largura, …)`, `lerDolaresPosicional`, `lerEurosPosicional`, `lerMoedaPosicional(largura, moeda, …)` | prefixos sem e com `arredondamento` |

Adições Kotlin: `Dinheiro.converter(conversao: ConversaoMonetaria)` não precisa de extensão (membro Java); `Moeda.de`, `Moeda.deIso` e `Moeda.deJdk` são membros estáticos do núcleo usados diretamente. Quebra de chamadas que omitem o primeiro opcional e informam o segundo por nome é documentada (`research.md` R10). `FinancasJarIT.kt` e `FinancasTest.kt` migram junto.

## 10. `geografia` e `trabalhista.ctps` (aditivo)

```java
// io.github.brasil4j.geografia.Uf
public static Optional<Uf> fromSigla(String sigla);   // exato; nulo -> Optional.empty(); sem trim e sem caixa
```

`CtpsProfile` (`io.github.brasil4j.trabalhista.ctps`): remove o campo `private static final Map<String, Uf> UFS_BY_SIGLA` e usa `Uf.fromSigla(ufCode).orElse(null)`; mensagens, `Status` e campos afetados idênticos. Nenhuma assinatura pública muda.

## 11. Compatibilidade (`I.2`, `JA-8`)

| Classe | Binária | Fonte | Comportamento |
| --- | --- | --- | --- |
| `financas` (todo) | n/a (ausente em `v0.2.0`) | n/a | muda: nulos, mensagens, nomes, símbolo |
| `Dinheiro`/`TaxaCambio`/`TabelaProgressiva` `equals` | n/a | n/a | por `(código, casas)` e valor (D-18); `Moeda.equals` inclui símbolo |
| `Uf.fromSigla` | compatível (`METHOD_ADDED_TO_PUBLIC_CLASS`) | compatível | novo |
| `CtpsProfile` | compatível (campo privado) | compatível | idêntico |
| Demais `geografia`/`identidade`/`verificacao`/`mascara` | inalterados | inalterados | inalterado |

`japicmp` contra `v0.2.0` deve terminar sem incompatibilidade (`IV.4`).
