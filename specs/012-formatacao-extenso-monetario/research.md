# Research · Spec 012 — Formatação monetária determinística e valor por extenso

## D1 · Contratos públicos `ApresentacaoMonetaria` e `LeitorMonetario` e caminho por `BigInteger`

- **Decision**:
  1. Expor `@FunctionalInterface ApresentacaoMonetaria` (`String formatar(Dinheiro valor)`) e `@FunctionalInterface LeitorMonetario` (`Dinheiro lerMoeda(String texto, Moeda moeda, MetodoArredondamento arredondamento)` com métodos `default` `lerMoeda`, `lerReais`, `lerDolares`, `lerEuros`). Ambos documentam que implementações com domínio restrito lançam `IllegalArgumentException` sem ecoar entrada ou saída na mensagem (`V.4`).
  2. Operar toda a formatação e leitura sobre `valor.getValor().unscaledValue()` (`BigInteger`) e `Dinheiro.exato(new BigDecimal(unscaled, casas), moeda, arredondamento)`, sem jamais passar por `longValueExact()`, suportando até `38` dígitos significativos (incluindo largura `64` no posicional e `999.999.999.999.999.999,99` no extenso) e rejeitando `>= 39` dígitos significativos com `IllegalArgumentException`.
  3. Proibir `DecimalFormat`, `NumberFormat`, `String.format`, `Character.isDigit` e `Pattern` compilado por chamada para garantir determinismo byte a byte entre Corretto 8 e Corretto 21.
- **Rationale**: Atende `VI.3` (contratos injetáveis para formatação e parsing), elimina duplicação das 7 sobrecargas `ler*` (`VI.2`) e impede estouro de `long` acima de 19 dígitos (`A2`).
- **Alternatives considered**: Delegar a `Dinheiro.deUnidadesMinimas(long)` — rejeitado por limitar valores posicionais a 18–19 dígitos e lançar `ArithmeticException`.

## D2 · Leitura por moldura exata, rejeição de formas não canônicas e fontes SPED/CNAB (`F-22`)

- **Decision**:
  1. Em `FormatadorMonetario`, usar o símbolo da moeda canônica (`ValidacaoMoeda.normalizarMoedaCanonica(moeda)`). Em `SINAL_APOS_O_SIMBOLO`, o prefixo negativo é `simboloOuCodigo + " -"` (ex.: `"R$ -1.234,56"`); combinar `SINAL_APOS_O_SIMBOLO` com `ExibicaoSimboloMonetario.NENHUM` é rejeitado em `Builder.build()`.
  2. Na leitura (`lerMoeda`), impor teto `length <= 128` antes de qualquer varredura e comparar a string contra as molduras exatas `(prefixoPos, sufixoPos)` e `(prefixoNeg, sufixoNeg)`, funcionando inclusive para símbolos com dígitos, parênteses ou hífens (`"R1"`, `"(X)"`, `"X-"`). Rejeitar `NBSP` (`U+00A0`), espaços nas bordas, `'+'`, zero negativo (`"-R$ 0,00"`, `"(R$ 0,00)"`, `"-0,00"`), zeros à esquerda (`"01,00"`, `"000.123,45"`), dígitos não ASCII e casas diferentes de `moeda.getCasasDecimais()`.
  3. Registrar `F-22` (`CONVENCAO_TECNICA`) em `docs/fontes.md` referenciando o Guia Prático da EFD-ICMS/IPI v3.1.6 (página 19 do PDF, alínea a): campos numéricos com casas decimais sem separador de milhar nem sinais) e o Layout Padrão FEBRABAN CNAB 240 v10.11 (campo 20.3A como exemplo: 15 posições, 2 casas decimais implícitas).
  4. O perfil `SPED` não admite sinal (revisão 5, achado 1): `formatar` rejeita negativos e `lerMoeda` rejeita `'-'`, `'+'` e parênteses. O sinal algébrico fica nos perfis genéricos (`NUMERO_PT_BR`, `DECIMAL_PONTO`) ou no `Builder`.
  5. O campo posicional não carrega escala: o chamador confere largura e escala contra o leiaute (revisão 5, achado 7).
- **Rationale**: Garante bijeção estrita (`formatar` ↔ `lerMoeda`) e conformidade integral com `V.3`, `V.4` e `V.5`.
- **Alternatives considered**: Tolerar `NBSP` ou casas variáveis por padrão — rejeitado por violar `V.3` e `V.6`.

## D3 · Convenção gramatical do valor por extenso em português brasileiro (`F-23`)

- **Decision**:
  1. Classificar as escolhas como `CONVENCAO_TECNICA` (`F-23` em `docs/fontes.md`): são convenção adotada pela biblioteca, sem norma oficial e sem fonte gramatical com localizador verificável (a revisão 5 removeu as citações de edições de Bechara, Cegalla e VOLP e a referência à "norma culta" e à "praxe bancária"):
     - **Concordância de número**: singular se e somente se o cardinal da unidade (ou da subunidade) for exatamente `1`; para `0` e `>= 2` usa-se o plural (`0,00` → `"zero reais"`, `"zero dólares"`, `"zero euros"`, `"zero ienes"`). É uma convenção da biblioteca: ocorrem tanto `"zero real"` quanto `"zero reais"`, e um esclarecimento do MEC (https://www.gov.br/mec/pt-br/licitacoes/licitacoes-2023/arquivos/ESCLARECIMENTO4PREGO12023.pdf) registra as duas formas.
     - **Intra-grupo (`1..999`)**: `"cem"` se e somente se o grupo valer exatamente `100` (em qualquer classe); `"cento"` para `101..199`; formas próprias para `10..19`; conjunção `" e "` entre centena, dezena e unidade (`"duzentos e trinta e quatro"`).
     - **Entre classes**: espaço simples sem vírgula entre grupos não nulos, exceto `" e "` antes do último grupo não nulo quando este valer `< 100` ou múltiplo exato de `100` (`100..900`); omissão de `"um"` antes de `"mil"`; preposição `" de "` antes da moeda se e somente se `inteiro >= 1_000_000` e `inteiro % 1_000_000 == 0`.
  2. Indexar `VocabularioMoedaExtenso` por `(codigo, casasDecimais)` e validar na chamada de `comVocabulario(Moeda, VocabularioMoedaExtenso)` que `casasDecimais == 0` corresponde a vocabulário sem subunidade e `1..3` a vocabulário com subunidade.
  3. Oferecer opção explícita `SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR` (não padrão, conforme `V.6`) para recibos que desejem `"cinquenta centavos de real"` quando a parte inteira é zero.
- **Rationale**: Elimina todas as ambiguidades apontadas na revisão do plano e impede colisão entre `("BRL", 2)` e `("BRL", 3)`.
- **Alternatives considered**: Indexar vocabulário apenas por `codigo` — rejeitado por corromper subunidades quando uma moeda ISO usa escala distinta.
