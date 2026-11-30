# Data Model · Spec 012 — Formatação monetária e valor por extenso

## 1. Contratos funcionais públicos (`VI.3`)
- **`ApresentacaoMonetaria`** (`@FunctionalInterface`): `String formatar(Dinheiro valor)` (lança `IllegalArgumentException` para `null` ou valor fora do domínio da implementação, sem ecoar entrada/saída).
- **`LeitorMonetario`** (`@FunctionalInterface`): `Dinheiro lerMoeda(String texto, Moeda moeda, MetodoArredondamento arredondamento)` + métodos `default` `lerMoeda(texto, moeda)`, `lerReais(...)`, `lerDolares(...)`, `lerEuros(...)`.

## 2. `FormatadorMonetario` + `Builder` e enums (imutáveis)
- `ExibicaoSimboloMonetario`: `NENHUM`, `SIMBOLO_COM_ESPACO`, `CODIGO_COM_ESPACO`.
- `AgrupamentoMilharMonetario`: `NENHUM`, `PONTO`, `VIRGULA`.
- `SeparadorDecimalMonetario`: `VIRGULA`, `PONTO`.
- `FormatoNegativoMonetario`: `SINAL_ANTES_DO_SIMBOLO` (`"-R$ 1,00"`), `SINAL_APOS_O_SIMBOLO` (`"R$ -1,00"`), `PARENTESES_CONTABIL` (`"(R$ 1,00)"`).
- `Builder` (valores iniciais iguais a `PT_BR`):
  - Rejeita `PONTO`+`PONTO`, `VIRGULA`+`VIRGULA`, ou `SINAL_APOS_O_SIMBOLO`+`ExibicaoSimboloMonetario.NENHUM`.
- Limites de leitura: `texto.length() <= 128`, apenas dígitos ASCII `'0'..'9'`, até `38` dígitos significativos via `BigInteger`.

## 3. `FormatadorPosicionalMonetario` (imutável, implementa `ApresentacaoMonetaria` e `LeitorMonetario`)
- `largura`: `int` em `1..64`.
- Opera sobre `BigInteger` (`valor.getValor().unscaledValue()`) com `moeda.getCasasDecimais()` casas implícitas, até `38` dígitos significativos.

## 4. `ExtensoMonetario`, `VocabularioMoedaExtenso` e enums (imutáveis)
- `GeneroGramatical`: `MASCULINO`, `FEMININO`.
- `ModoNegativoExtenso`: `REJEITAR`, `PREFIXO_MENOS`.
- `SufixoSubunidadeIsolada`: `NENHUM` (`"cinquenta centavos"`), `DE_UNIDADE_SINGULAR` (`"cinquenta centavos de real"`).
- `VocabularioMoedaExtenso` (`final` imutável):
  - `BRL` (`("BRL", 2)`): `("real", "reais", MASCULINO, "centavo", "centavos", MASCULINO)`.
  - `USD` (`("USD", 2)`): `("dólar", "dólares", MASCULINO, "centavo", "centavos", MASCULINO)`.
  - `EUR` (`("EUR", 2)`): `("euro", "euros", MASCULINO, "centavo", "centavos", MASCULINO)`.
  - Nomes de `1..48` caracteres, sem espaço ASCII nas bordas, restritos ao repertório portável definido no código (letras ASCII, Latim-1 Suplemento `U+00C0..U+00FF` exceto `U+00D7`/`U+00F7`, Latim Estendido-A `U+0100..U+017F`, espaço, hífen e apóstrofo), idêntico em JDK 8 e JDK 21.
- `ExtensoMonetario` (`final` imutável, implementa `ApresentacaoMonetaria`):
  - Mapa imutável indexado por `(codigo, casasDecimais)` (permitindo sobrescrever `BRL`/`USD`/`EUR` ou registrar novas moedas com `casasDecimais` em `0..3`).
  - Constantes: `PADRAO` (`REJEITAR`, `SufixoSubunidadeIsolada.NENHUM`) e `COM_SINAL_MENOS` (`PREFIXO_MENOS`, `SufixoSubunidadeIsolada.NENHUM`).
