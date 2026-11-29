# Data Model · Spec 015 — Conformidade de contratos antes da v0.3.0

Tipos novos ou alterados em `io.github.brasil4j.financas` (núcleo) e `io.github.brasil4j.geografia`. Todos os tipos públicos são imutáveis ou interfaces funcionais sem estado. Assinaturas exatas em [contracts/api.md](contracts/api.md).

## M1 · `RegraDominio<T>` (nova, pública, funcional)

| Membro | Contrato |
| --- | --- |
| `boolean aceita(T valor)` | `true` quando o valor atende à regra; **nunca** lança por causa do conteúdo; recebe `valor` não nulo (o chamador do núcleo garante com `requireNonNull`) |
| `default RegraDominio<T> e(RegraDominio<? super T> outra)` | conjunção com curto-circuito; `NullPointerException` se `outra` for nula; razão do `default` (`JA-11`): composição sem classe utilitária estática (`DQ-17`) |
| `static <T> RegraDominio<T> aceitaTudo()` | instância singleton (Null Object) |
| `static <T> RegraDominio<T> de(Predicate<? super T> condicao)` | adapta `Predicate`; `NullPointerException` se nulo |

- **Quem rejeita**: o núcleo, com `IllegalArgumentException` de mensagem estática. A regra não produz texto; logo não há como ecoar dados (`V.4`).
- **Limites**: não conhece `Rejection`/`ValidationRule` de `identidade` (`AR-5`). A Spec 013 constrói sobre este contrato e pode acrescentar um tipo de motivo sem alterar `RegraDominio`.
- **Contrato (LSP)**: determinística, sem efeitos colaterais, thread-safe quando usada de várias threads; teste abstrato `RegraDominioContractTest<T>` (T-tarefa em US1).

## M2 · Repertório padrão de símbolo (`RepertorioSimbolo`, package-private)

Fonte única da regra padrão: `RegraDominio<String>` constante `RepertorioSimbolo.PADRAO`, avaliada por ponto de código (`String.codePointAt`), sem `Character.getType` nem `Character.isISOControl`.

Aceitos (faixas inclusivas, pontos de código):

| Grupo | Faixas |
| --- | --- |
| ASCII imprimível (inclui espaço interno) | `U+0020..U+007E` |
| Latin-1 suplementar, exceto hífen condicional | `U+00A1..U+00AC`, `U+00AE..U+00FF` |
| Latin estendido-A e B | `U+0100..U+024F` |
| Grego e cirílico | `U+0370..U+03FF`, `U+0400..U+04FF` |
| Armênio (dram), árabe (afegane) | `U+058F`, `U+060B` |
| Bengali, guzerate, tâmil (rúpia), tailandês (baht), khmer (riel) | `U+09F2..U+09F3`, `U+0AF1`, `U+0BF9`, `U+0E3F`, `U+17DB` |
| Símbolos de moeda (bloco inteiro) | `U+20A0..U+20CF` |
| Rial, pequeno cifrão, cifrão e sinais de largura plena | `U+FDFC`, `U+FE69`, `U+FF04`, `U+FFE0..U+FFE1`, `U+FFE5..U+FFE6` |
| Ideogramas de moeda | `U+5143` (元), `U+5186` (円), `U+5706` (圆), `U+5713` (圓), `U+C6D0` (원) |

Rejeitados: tudo o que não está acima, em especial `U+0000..U+001F`, `U+007F..U+00A0`, `U+00AD`, `U+200B..U+200F`, `U+2028..U+202E`, `U+2060..U+206F`, `U+FEFF`, substitutos isolados, uso privado (`U+E000..U+F8FF`) e planos suplementares (emoji incluído, injetáveis por regra do consumidor).

Pontos de código dentro dos blocos aceitos e ainda não atribuídos em alguma versão do Unicode são aceitos (decisão `D-02`: determinismo). A lista só cresce em versões MINOR (adição é compatível, `JA-10`). Os vetores de teste fixam os limites de cada faixa (`U+20CF` aceito, `U+20D0` rejeitado, `U+00AC`/`U+00AD`/`U+00AE`, `U+007E`/`U+007F`).

**Invariantes de representação** (aplicadas antes de qualquer regra, padrão ou injetada): `simbolo` não nulo, `1..16` unidades UTF-16 (`LimitesMonetarios.TAMANHO_MAXIMO_SIMBOLO`), sem substituto isolado. Violação: `IllegalArgumentException` estática.

## M3 · `Moeda` e `MoedaPadrao`

| Item | Antes | Depois |
| --- | --- | --- |
| Fábrica geral | `of(codigo, casas, simbolo)` | `de(codigo, casas, simbolo)` e `de(codigo, casas, simbolo, RegraDominio<String>)` |
| Fábrica ISO | `iso(codigo, casas)` | `deIso(codigo, casas)` |
| Fábrica JDK | `fromJdkCurrency(currency, casas)` com símbolo do locale | `deJdk(currency, casas)` com símbolo determinístico (constantes canônicas ou o código) |
| Igualdade | `MoedaPadrao.equals` só com `MoedaPadrao` (`MoedaPadrao.java:40`) | por `(getCodigo(), getCasasDecimais())` com **qualquer** `Moeda` (Q3); `hashCode` = `Objects.hash(codigo, casas)`; símbolo fora da igualdade |
| `mesmaMoeda` | estático | mantido; nulo aceito (devolve `false`) |

Contrato de igualdade para implementações do consumidor (documentado no Javadoc de `Moeda`): `equals` e `hashCode` por `(codigo, casas)`, sem considerar símbolo nem classe concreta; implementações que o ignorarem continuam corretas dentro da biblioteca, porque `Dinheiro` captura um instantâneo `MoedaPadrao` (`ValidacaoMoeda.capturarSnapshot`).

## M4 · `LimitesMonetarios` (nova, pública, `final`, construtor privado)

Somente constantes `public static final int` de invariantes de representação (`INV`, ver `research.md` R6):

| Constante | Valor | Quem usa |
| --- | --- | --- |
| `PRECISAO_MAXIMA` | `38` | `AritmeticaMonetaria`, `Percentual`, `FormatadorMonetario`, `FormatadorPosicionalMonetario` |
| `CASAS_DECIMAIS_MAXIMAS` | `18` | `ValidacaoMoeda`, `MetodoArredondamento`, `ApuracaoProgressiva` |
| `TAMANHO_MAXIMO_CODIGO` | `16` | `ValidacaoMoeda` |
| `TAMANHO_MAXIMO_SIMBOLO` | `16` | `ValidacaoMoeda`, `RepertorioSimbolo` |
| `ESCALA_MAXIMA_PERCENTUAL` | `40` | `Percentual` |
| `TETO_ABSOLUTO_ITENS` | `1_000_000` | teto das políticas injetáveis de itens e faixas |
| `MAXIMO_PADRAO_ITENS_DISTRIBUICAO` | `10_000` | padrão de `ratear`/`alocar` |
| `MAXIMO_PADRAO_FAIXAS` | `999` | padrão de `TabelaProgressiva.Builder` |

Os dois últimos são **padrões** de política (substituíveis), expostos para documentação; os cinco primeiros são invariantes fixas. Os limites derivados (`DER`) permanecem privados e documentados em Javadoc.

Nota de compatibilidade: constantes `static final` primitivas são inlined pelo compilador; alterar valor depois de publicado é mudança de comportamento (`JA-8`). As invariantes não mudam; os padrões podem ser mudados só em MAJOR.

## M5 · `ConversaoMonetaria` (nova, pública, funcional)

`Dinheiro converter(Dinheiro valor, MetodoArredondamento arredondamento)`.

- **Obrigações do chamador (núcleo)**: `valor` e `arredondamento` não nulos (`NullPointerException`).
- **Obrigações da implementação**: devolver `Dinheiro` não nulo, com até `38` dígitos, determinístico e sem efeitos colaterais. O núcleo (`Dinheiro.converter`) valida o retorno: nulo → `IllegalArgumentException("A conversão monetária devolveu um valor ausente.")`.
- **`TaxaCambio`** implementa a interface; `getMoedaOrigem()`/`getMoedaDestino()` continuam exclusivos de `TaxaCambio` (ISP: a interface não os exige, `DQ-10`).
- `Real.paraDolar(TaxaCambio)`, `paraEuro(TaxaCambio)` e `converterParBidirecional` ficam em `TaxaCambio` (inversão de par é específica de taxa).

## M6 · `CriterioResiduo` (nova, pública, funcional) e `PoliticaResiduo`

`int[] escolher(BigInteger[] restos, int unidades)`: `restos[i]` é o resto não negativo da parcela `i` numa escala comum (para `ratear` todos iguais); devolve exatamente `unidades` índices distintos em `[0, restos.length)` que recebem uma unidade mínima adicional; ordem do retorno irrelevante.

Validação pelo núcleo (`IllegalArgumentException` estática): retorno nulo, tamanho diferente de `unidades`, índice fora de faixa ou repetido. Invariante preservada: soma das partes = total.

| Constante (`PoliticaResiduo`) | Semântica |
| --- | --- |
| `PRIMEIRAS_PARCELAS` | maiores restos; empate → menor índice (padrão de `ratear`, `alocar` e `NO_TOTAL`) |
| `ULTIMAS_PARCELAS` | maiores restos; empate → maior índice |

Equivalência com o comportamento atual: em `ratear`, os restos são todos iguais, logo as constantes reproduzem `i < resto` e `i >= parcelas - resto`; em `alocar`/`NO_TOTAL`, `PRIMEIRAS_PARCELAS` reproduz `distribuirUnidadesMaioresRestos` (`AritmeticaMonetaria.java:198-216`).

## M7 · `FormatoNegativoMonetario` e `FormatadorMonetario`

`FormatoNegativoMonetario` ganha `REJEITADO` (valores negativos rejeitados em `formatar`; qualquer sinal `'-'`, `'+'` ou parênteses rejeitado em `lerMoeda`). `FormatadorMonetario`:

- remove `private final boolean semSinal` e o construtor de `5` parâmetros;
- `SPED = new FormatadorMonetario(NENHUM, NENHUM, VIRGULA, REJEITADO)`;
- `Builder.build()` devolve a constante `SPED` quando equivalente (como já faz com `PT_BR`), removendo a nota "o resultado de um Builder nunca é igual a este perfil";
- `toString`/`equals`/`hashCode` sem o campo `semSinal` (o valor do enum já participa).

## M8 · `AnalisadorMonetario` (package-private, `final`)

Move, sem alterar comportamento: `extrairUnscaledValidado`, `extrairDigitosParteInteira`, `apenasDigitosAscii`, `ehDigitoAscii`, `contarDigitosSignificativos`, `possuiMoldura`, `extrairCorpo`, `ehEspacoUnicodeNaoAscii` e `exigirSimboloSemEspacoAmbiguo` (gramática de leitura e validação de borda). `FormatadorMonetario` mantém perfis, `Builder`, formatação, igualdade e a orquestração `lerMoeda`. Alvo: `FormatadorMonetario` abaixo de `330` linhas; complexidade por método `<= 10` (`DQ-2`).

## M9 · `VocabularioMoedaExtenso`

`getSubunidadeSingular(): Optional<String>`, `getSubunidadePlural(): Optional<String>`, `getGeneroSubunidade(): Optional<GeneroGramatical>`; campos internos continuam anuláveis e privados; `equals`/`hashCode`/`toString` inalterados.

## M10 · `TabelaProgressiva` e `ApuracaoProgressiva`

`TabelaProgressiva.Builder`: `maximoFaixas(int)` (`1..TETO_ABSOLUTO_ITENS`, padrão `999`; aceito antes da primeira faixa, `IllegalStateException` depois) e `apurar(T, ModoApuracaoProgressiva, MetodoArredondamento, CriterioResiduo)` (a sobrecarga de `3` parâmetros usa `PoliticaResiduo.PRIMEIRAS_PARCELAS`). `ModoApuracaoProgressiva` inalterado (`D-06`). `POR_FAIXA` ignora o critério (soma dos arredondamentos individuais, sem reconciliação).

## M11 · `AritmeticaMonetaria` (package-private)

`arredondarParaMoeda(BigDecimal exato, int casas, MetodoArredondamento)` concentra o despacho; `modoPadrao(MetodoArredondamento)` serve a divisão. `distribuirUnidadesMaioresRestos` passa a receber um `CriterioResiduo`. Todas as validações de nulo usam `Objects.requireNonNull` com mensagem estática (`D-03`).

## M12 · `geografia.Uf`

`public static Optional<Uf> fromSigla(String sigla)`; índice privado `POR_SIGLA` (chave `uf.name()`); `null` e qualquer texto fora das `27` siglas exatas devolvem `Optional.empty()`.
