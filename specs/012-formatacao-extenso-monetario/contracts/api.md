# Contrato Público de API · Spec 012 (`io.github.brasil4j.financas` e `io.github.brasil4j.kotlin.financas`)

Entradas nulas, malformadas, negativas onde não suportado ou fora de domínio lançam `IllegalArgumentException`. Essa é a convenção do pacote `financas` (as Specs 008 e 011 também usam `IllegalArgumentException` para argumentos nulos e inválidos, nunca `NullPointerException`); vale inclusive para os métodos do `Builder`. Em conformidade estrita com `V.4`, **nenhuma mensagem de exceção produzida pela biblioteca ecoa o texto de entrada, valor canônico ou saída formatada**.

## 1. Java · `brasil4j-core` (`io.github.brasil4j.financas` — 14 tipos públicos novos, incluindo `FormatadorMonetario.Builder`)

### 1.1. Contratos funcionais públicos (`VI.3`)
- `@FunctionalInterface public interface ApresentacaoMonetaria`:
  - `String formatar(Dinheiro valor)` (pode lançar `IllegalArgumentException` se `valor` for nulo ou estiver fora do domínio da apresentação).
- `@FunctionalInterface public interface LeitorMonetario`:
  - `Dinheiro lerMoeda(String texto, Moeda moeda, MetodoArredondamento arredondamento)`
  - `default Dinheiro lerMoeda(String texto, Moeda moeda)` (`ABNT_NBR_5891`)
  - `default Real lerReais(String texto)` / `default Real lerReais(String texto, MetodoArredondamento arredondamento)`
  - `default Dolar lerDolares(String texto)` / `default Dolar lerDolares(String texto, MetodoArredondamento arredondamento)`
  - `default Euro lerEuros(String texto)` / `default Euro lerEuros(String texto, MetodoArredondamento arredondamento)`
  - Os atalhos `lerReais`, `lerDolares` e `lerEuros` lançam `IllegalArgumentException` (mensagem estática) quando a implementação de `lerMoeda` devolve `null` ou outro tipo de `Dinheiro`, em vez de `ClassCastException`.

### 1.2. Enums de `FormatadorMonetario`
- `public enum ExibicaoSimboloMonetario { NENHUM, SIMBOLO_COM_ESPACO, CODIGO_COM_ESPACO }`
- `public enum AgrupamentoMilharMonetario { NENHUM, PONTO, VIRGULA }`
- `public enum SeparadorDecimalMonetario { VIRGULA, PONTO }`
- `public enum FormatoNegativoMonetario { SINAL_ANTES_DO_SIMBOLO, SINAL_APOS_O_SIMBOLO, PARENTESES_CONTABIL }`

### 1.3. `FormatadorMonetario` (`public final class implements ApresentacaoMonetaria, LeitorMonetario`)
- Constantes: `PT_BR`, `CONTABIL_PT_BR`, `NUMERO_PT_BR`, `SPED`, `DECIMAL_PONTO`.
- `SPED` não admite sinal (`F-22`): `formatar` rejeita negativos e `lerMoeda` rejeita `'-'`, `'+'` e parênteses (`IllegalArgumentException` estática, sem eco). O construtor é privado; um formatador do `Builder` nunca é igual a `SPED`.
- `SIMBOLO_COM_ESPACO` rejeita símbolo com espaço ASCII nas bordas ou espaço Unicode não ASCII de uma lista explícita (sem `Character.getType`, paridade JDK 8/21).
- `public static final class Builder` (`static Builder builder()`, defaults iguais a `PT_BR`):
  - `exibicaoSimbolo(...)`, `agrupamentoMilhar(...)`, `separadorDecimal(...)`, `formatoNegativo(...)`, `FormatadorMonetario build()`.
- Consultas: `getExibicaoSimbolo()`, `getAgrupamentoMilhar()`, `getSeparadorDecimal()`, `getFormatoNegativo()`, `equals`, `hashCode`, `toString`.
- Operações: `formatar(Dinheiro)` e `lerMoeda(String, Moeda, MetodoArredondamento)` (+ atalhos herdados de `LeitorMonetario`).

### 1.4. `FormatadorPosicionalMonetario` (`public final class implements ApresentacaoMonetaria, LeitorMonetario`)
- `static FormatadorPosicionalMonetario deLargura(int largura)` (`1..64`)
- `int getLargura()`, `equals`, `hashCode`, `toString`
- Largura e escala são do chamador: o campo não carrega ponto decimal e a escala vem da moeda do valor ou da leitura (3 casas caberiam na mesma largura e seriam lidas 10 vezes maiores com 2 casas).
- Operações: `formatar(Dinheiro)` e `lerMoeda(String, Moeda, MetodoArredondamento)` (+ atalhos herdados de `LeitorMonetario`).

### 1.5. `ExtensoMonetario`, `VocabularioMoedaExtenso` e enums
- `public enum GeneroGramatical { MASCULINO, FEMININO }`
- `public enum ModoNegativoExtenso { REJEITAR, PREFIXO_MENOS }`
- `public enum SufixoSubunidadeIsolada { NENHUM, DE_UNIDADE_SINGULAR }`
- `public final class VocabularioMoedaExtenso`:
  - Constantes: `BRL`, `USD`, `EUR`
  - `static VocabularioMoedaExtenso comSubunidade(String unidadeSingular, String unidadePlural, GeneroGramatical generoUnidade, String subunidadeSingular, String subunidadePlural, GeneroGramatical generoSubunidade)`
  - `static VocabularioMoedaExtenso semSubunidade(String unidadeSingular, String unidadePlural, GeneroGramatical generoUnidade)`
  - Nomes de `1..48` caracteres, sem espaço ASCII nas bordas, no repertório portável definido no código: letras ASCII `A-Z a-z`, Latim-1 Suplemento `U+00C0..U+00FF` (exceto `U+00D7` e `U+00F7`), Latim Estendido-A `U+0100..U+017F`, espaço ASCII, hífen e apóstrofo. Dígitos, pontuação, combinantes, controles, espaços Unicode, formatação invisível e pontos de código suplementares são rejeitados (`IllegalArgumentException`).
  - Consultas (`getUnidadeSingular()`, `getUnidadePlural()`, `getGeneroUnidade()`, `temSubunidade()`, `getSubunidadeSingular()`, `getSubunidadePlural()`, `getGeneroSubunidade()`), `equals`, `hashCode`, `toString`
- `public final class ExtensoMonetario implements ApresentacaoMonetaria`:
  - Constantes: `PADRAO` (`REJEITAR`, `NENHUM`), `COM_SINAL_MENOS` (`PREFIXO_MENOS`, `NENHUM`)
  - `static ExtensoMonetario de(ModoNegativoExtenso modoNegativo)`
  - `static ExtensoMonetario de(ModoNegativoExtenso modoNegativo, SufixoSubunidadeIsolada sufixoSubunidadeIsolada)`
  - `ExtensoMonetario comVocabulario(Moeda moeda, VocabularioMoedaExtenso vocabulario)`
  - `"zero reais"` é convenção da biblioteca (`F-23`); o JavaDoc de `ExtensoMonetario` documenta que ambas as grafias ocorrem.
  - `String formatar(Dinheiro valor)` e conveniência `static String porExtenso(Dinheiro valor)` (JavaDoc recomendando injeção de `PADRAO` via `ApresentacaoMonetaria`)
  - `getModoNegativo()`, `getSufixoSubunidadeIsolada()`, `equals`, `hashCode`, `toString`

---

## 2. Kotlin · `brasil4j-kotlin` (`io.github.brasil4j.kotlin.financas`, `-Xexplicit-api=strict`)

- Formatação em `Dinheiro`:
  - `public fun Dinheiro.formatar(apresentacao: ApresentacaoMonetaria = FormatadorMonetario.PT_BR): String`
  - `public fun Dinheiro.formatarPtBr(): String`
  - `public fun Dinheiro.formatarContabilPtBr(): String`
  - `public fun Dinheiro.formatarSped(): String` (rejeita negativos: `SPED` não admite sinal)
  - `public fun Dinheiro.formatarPosicional(largura: Int): String`
  - `public fun Dinheiro.porExtenso(apresentacao: ApresentacaoMonetaria = ExtensoMonetario.PADRAO): String`
- Leitura estrita em `String` sobre `LeitorMonetario` (`KF-3`) e posicional com `largura` obrigatória (`M8`, `B6`):
  - `public fun String.lerReais(leitor: LeitorMonetario = FormatadorMonetario.PT_BR, arredondamento: MetodoArredondamento = MetodoArredondamento.ABNT_NBR_5891): Real`
  - `public fun String.lerDolares(leitor: LeitorMonetario = FormatadorMonetario.PT_BR, arredondamento: MetodoArredondamento = MetodoArredondamento.ABNT_NBR_5891): Dolar`
  - `public fun String.lerEuros(leitor: LeitorMonetario = FormatadorMonetario.PT_BR, arredondamento: MetodoArredondamento = MetodoArredondamento.ABNT_NBR_5891): Euro`
  - `public fun String.lerMoeda(moeda: Moeda, leitor: LeitorMonetario = FormatadorMonetario.PT_BR, arredondamento: MetodoArredondamento = MetodoArredondamento.ABNT_NBR_5891): Dinheiro`
  - `public fun String.lerReaisSped(arredondamento: MetodoArredondamento = MetodoArredondamento.ABNT_NBR_5891): Real`
  - `public fun String.lerReaisPosicional(largura: Int, arredondamento: MetodoArredondamento = MetodoArredondamento.ABNT_NBR_5891): Real`
  - `public fun String.lerDolaresPosicional(largura: Int, arredondamento: MetodoArredondamento = MetodoArredondamento.ABNT_NBR_5891): Dolar`
  - `public fun String.lerEurosPosicional(largura: Int, arredondamento: MetodoArredondamento = MetodoArredondamento.ABNT_NBR_5891): Euro`
  - `public fun String.lerMoedaPosicional(largura: Int, moeda: Moeda, arredondamento: MetodoArredondamento = MetodoArredondamento.ABNT_NBR_5891): Dinheiro`
