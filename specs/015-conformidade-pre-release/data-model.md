# Data Model · Spec 015 — Conformidade de contratos antes da v0.3.0

Tipos novos ou alterados em `io.github.brasil4j.financas` (núcleo) e `io.github.brasil4j.geografia`. Todos os tipos públicos são imutáveis ou interfaces funcionais sem estado. Assinaturas exatas em [contracts/api.md](contracts/api.md).

## M1 · `RegraDominio<T>` (nova, pública, funcional; contrato idêntico ao da Spec 013)

| Membro | Contrato |
| --- | --- |
| `Optional<String> verificar(T valor)` | vazio = aceito; presente = mensagem estática de rejeição; recebe `valor` não nulo (o núcleo garante com `requireNonNull`); exceções lançadas pela regra propagam sem alteração |
| `static <T> RegraDominio<T> de(Predicate<? super T> condicao, String mensagemRejeicao)` | condição verdadeira = aceito; `NullPointerException` com `"A condição da regra não pode ser nula."` ou `"A mensagem de rejeição não pode ser nula."` |
| `static <T> RegraDominio<T> aceitarTudo()` | instância singleton (Null Object) |
| `default RegraDominio<T> e(RegraDominio<? super T> proxima)` | conjunção com curto-circuito (primeira rejeição vence); `NullPointerException` com `"A regra seguinte não pode ser nula."`; razão do `default` (`JA-11`): composição canônica sem estado, como `ValidationRule.and` (`DQ-17`) |

- **Quem lança**: quem aplica a regra (o núcleo) lança `IllegalArgumentException` com a mensagem devolvida. A estática da mensagem é responsabilidade de quem cria a regra (`V.4`); as regras padrão da biblioteca usam textos fixos.
- **Limites**: não conhece `Rejection`/`ValidationRule` de `identidade` (`AR-5`). A Spec 013 usa este tipo sem alteração (sua seção 1 é cópia deste contrato).
- **Contrato (LSP)**: determinística, sem efeitos colaterais, thread-safe; teste abstrato `RegraDominioContractTest<T>` com implementação de consumidor.
- **Usos nesta spec**: símbolo (`RegraDominio<String>`), itens de distribuição e faixas (`RegraDominio<Integer>`).

## M2 · Repertório padrão de símbolo (`RepertorioSimbolo`, package-private)

Fonte única da regra padrão: `RepertorioSimbolo.PADRAO` (package-private), exposta como `LimitesMonetarios.REGRA_SIMBOLO_PADRAO` (`RegraDominio<String>`, componível por `e`), que devolve `"O símbolo da moeda contém caractere fora do repertório permitido."` ao rejeitar; avaliada por ponto de código (`String.codePointAt`), sem `Character.getType` nem `Character.isISOControl`.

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
| Igualdade | `MoedaPadrao.equals` só com `MoedaPadrao`, por `(codigo, casas)` (`MoedaPadrao.java:40-46`) | `MoedaPadrao.equals` só com `MoedaPadrao`, por `(codigo, casas, símbolo)`; `hashCode` = `Objects.hash(codigo, casas, simbolo)` (Q3); `toString` = código, inalterado |
| Compatibilidade aritmética | `moeda.equals(...)` (`Dinheiro.java:482,501`, `TabelaProgressiva.java:219,237,305`, `TaxaCambio.java:210,230,233`) | `ValidacaoMoeda.mesmaMoeda` por `(código, casas)`, em todos esses pontos e em `equals`/`hashCode` de `Dinheiro`, `TaxaCambio` e `TabelaProgressiva` |
| `Moeda.mesmaMoeda` | estático, já por `(código, casas)` (`ValidacaoMoeda.java:92-107`) | mantido; nulo aceito (devolve `false`) |

Contrato (Javadoc de `Moeda`): a igualdade é definida pela implementação; as implementações da biblioteca comparam `(código, casas, símbolo)`; quem precisa de outra noção implementa a sua `Moeda`. A compatibilidade aritmética **não** usa `Moeda.equals`: `Dinheiro` captura um instantâneo `MoedaPadrao` (`ValidacaoMoeda.capturarSnapshot`) e todas as comparações entre valores usam `ValidacaoMoeda.mesmaMoeda` por `(código, casas)`, de modo que `"R$"` e `"BRL"` com o mesmo código e casas permanecem compatíveis em soma, subtração, comparação, conversão e tabela. Consequência registrada (D-18): `Dinheiro.equals`/`hashCode` usam essa mesma noção mais o valor.

## M4 · `LimitesMonetarios` (nova, pública, `final`, construtor privado)

Invariantes de representação (`INV`, constantes `public static final int`, ver `research.md` R6) e as regras padrão das políticas (`POL`):

| Constante | Valor | Quem usa |
| --- | --- | --- |
| `PRECISAO_MAXIMA` | `38` | `AritmeticaMonetaria`, `Percentual`, `FormatadorMonetario`, `FormatadorPosicionalMonetario` |
| `CASAS_DECIMAIS_MAXIMAS` | `18` | `ValidacaoMoeda`, `MetodoArredondamento`, `ApuracaoProgressiva` |
| `TAMANHO_MAXIMO_CODIGO` | `16` | `ValidacaoMoeda` |
| `TAMANHO_MAXIMO_SIMBOLO` | `16` | `ValidacaoMoeda`, `RepertorioSimbolo` |
| `TAMANHO_MAXIMO_NOME_EXTENSO` | `48` | `VocabularioMoedaExtenso` |
| `ESCALA_MAXIMA_PERCENTUAL` | `40` | `Percentual` |
| `TETO_ABSOLUTO_ITENS` | `1_000_000` | teto imposto depois de qualquer regra de itens ou de faixas (invariante de memória) |
| `REGRA_SIMBOLO_PADRAO` | `RegraDominio<String>` (repertório M2) | `Moeda.de` |
| `REGRA_ITENS_DISTRIBUICAO_PADRAO` | `RegraDominio<Integer>`: `1..10.000` | `ratear`/`alocar` sem regra explícita |
| `REGRA_FAIXAS_PADRAO` | `RegraDominio<Integer>`: `1..999` | `TabelaProgressiva.Builder` sem regra explícita |

**Por que regra e não `int` nas políticas** (justificativa pedida pelo mantenedor): o contrato é o mesmo da Spec 013 (`Juros.REGRA_PRAZO_PADRAO`), o consumidor pode compor (`e`) e personalizar a mensagem, e uma regra expressa limites que não são um simples máximo (por exemplo múltiplos de lote). Custo: boxing de um `Integer` por chamada, desprezível frente ao `O(n log n)` do rateio. `int maximo` seria mais simples, mas inconsistente com `Juros` e sem mensagem própria.

Os limites derivados (`DER`: texto decimal `64`, escala e intermediários, `MathContext` `90`, leitura `128`, largura posicional `64`) permanecem privados e documentados em Javadoc, sem constante pública (não são contrato do consumidor); o alcance do extenso (`10^18` exclusivo) é invariante gramatical documentada em `ExtensoMonetario`. Total de constantes `INV` públicas: `6`. Constantes `static final` primitivas são inlined pelo compilador; as invariantes não mudam e o teto absoluto só muda em MAJOR (`JA-8`). A inicialização de `LimitesMonetarios` depende só de `RegraDominio` e `RepertorioSimbolo`, sem ciclo com `Moeda` (`ValidacaoMoeda` mantém o grafo de classes acíclico).

## M5 · `ConversaoMonetaria` (nova, pública, funcional)

`Dinheiro converter(Dinheiro valor, Moeda destino, MetodoArredondamento arredondamento)` (decisão `D-19`: a assinatura carrega a moeda de destino para que o núcleo consiga validar o resultado sem conhecer a estratégia).

| Quem | Valida |
| --- | --- |
| Núcleo (`Dinheiro.converter(conversao, destino[, arredondamento])`) | `conversao`, `destino` e `arredondamento` não nulos (`NullPointerException`); resultado não nulo e da moeda `destino` por `(código, casas)` (`IllegalArgumentException` estática, também para retorno nulo); reaplica a política solicitada com `comArredondamento` (o `Dinheiro` já garante `<= 38` dígitos e a escala de `destino`) |
| Estratégia (por exemplo `TaxaCambio`) | a origem do valor e o par `origem→destino` suportado (`IllegalArgumentException` estática); determinismo; sem efeitos colaterais |

- **`TaxaCambio`** implementa a interface validando origem e destino da taxa e continua com `converter(Dinheiro)` e `converter(Dinheiro, MetodoArredondamento)` (destino implícito = `getMoedaDestino()`); `Dinheiro.converter(TaxaCambio[, MetodoArredondamento])` permanece como atalho. `getMoedaOrigem()`/`getMoedaDestino()` não entram na interface (ISP, `DQ-10`).
- `Real.paraDolar(TaxaCambio)`, `paraEuro(TaxaCambio)` e `converterParBidirecional` ficam em `TaxaCambio` (inversão de par é específica de taxa).
- **Testes**: `ConversaoMonetariaContractTest` verifica moeda e escala do resultado, política retida, rejeições (nulos, destino divergente, origem não suportada, retorno nulo) com `TaxaCambio` e com uma lambda de consumidor.

## M6 · `CriterioResiduo` (nova, pública, funcional) e `PoliticaResiduo`

`int[] escolher(BigInteger[] restos, int unidades)` (decisão `D-20`).

- **Elegibilidade**: o núcleo monta o array só com os itens de resto fracionário **positivo** (em `alocar`, peso `> 0` e fração `> 0`; em `NO_TOTAL`, faixa com valor exato `> 0` e fração `> 0`; em `ratear`, todos têm fração `r/n > 0` quando há resíduo). Peso zero, faixa de valor exato zero e itens já exatos nunca são vistos pelo critério, logo nunca são creditados, e cada item elegível fica em `{piso, teto}` da cota exata.
- **Escolha**: livre entre os elegíveis. O critério recebe `restos` (cópia defensiva) e devolve exatamente `unidades` índices distintos relativos a esse array; `unidades <= restos.length` é garantido pelo núcleo e `unidades == 0` não invoca o critério. O núcleo copia o retorno (nenhuma referência ao array do consumidor é retida), valida (`null`, tamanho, faixa, repetição → `IllegalArgumentException` estática) e mapeia aos itens originais.
- **Efeito sobre Hamilton**: `PoliticaResiduo` é o método dos maiores restos com desempate por posição (`PRIMEIRAS_PARCELAS`: menor índice; `ULTIMAS_PARCELAS`: maior índice). Um critério de consumidor define sua própria sobra e **não** herda a propriedade de maiores restos; a soma exata e a faixa `{piso, teto}` por item são garantidas pelo núcleo.
- **`POR_FAIXA`** não invoca o critério; `criterio == null` continua `NullPointerException` mesmo nesse modo.
- **Equivalência** com o comportamento atual: em `ratear`, `PRIMEIRAS_PARCELAS` reproduz `i < resto` e `ULTIMAS_PARCELAS` reproduz `i >= parcelas - resto`; em `alocar`/`NO_TOTAL`, `PRIMEIRAS_PARCELAS` reproduz `distribuirUnidadesMaioresRestos` (`AritmeticaMonetaria.java:198-216`); itens de resto zero nunca recebem unidade hoje, o que a elegibilidade apenas explicita.

| Constante (`PoliticaResiduo`) | Semântica |
| --- | --- |
| `PRIMEIRAS_PARCELAS` | maiores restos; empate → menor índice (padrão de `ratear`, `alocar` e `NO_TOTAL`) |
| `ULTIMAS_PARCELAS` | maiores restos; empate → maior índice |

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

`TabelaProgressiva.Builder.regraFaixas(RegraDominio<Integer>)` (padrão `LimitesMonetarios.REGRA_FAIXAS_PADRAO`, `1..999`) conta apenas as faixas **limitadas** (a faixa aberta de `faixaAcima` não conta; o total pode chegar a `limite + 1`); é avaliada em cada `faixaAte` com a quantidade **proposta** (`faixas atuais + 1`) **antes** de alterar o estado, de modo que uma rejeição deixa o `Builder` inalterado e reutilizável; o teto absoluto `1.000.000` é imposto depois da regra; `IllegalStateException` se chamada após a primeira faixa. `apurar(T, ModoApuracaoProgressiva, MetodoArredondamento, CriterioResiduo)` (a sobrecarga de `3` parâmetros usa `PoliticaResiduo.PRIMEIRAS_PARCELAS`). `ModoApuracaoProgressiva` inalterado (`D-06`). `POR_FAIXA` ignora o critério (soma dos arredondamentos individuais, sem reconciliação).

## M11 · `AritmeticaMonetaria` (package-private)

`arredondarParaMoeda(BigDecimal exato, int casas, MetodoArredondamento)` concentra o despacho; `modoPadrao(MetodoArredondamento)` serve a divisão. `distribuirUnidadesMaioresRestos` passa a receber um `CriterioResiduo`. Todas as validações de nulo usam `Objects.requireNonNull` com mensagem estática (`D-03`).

## M12 · `geografia.Uf`

`public static Optional<Uf> fromSigla(String sigla)`; índice privado `POR_SIGLA` (chave `uf.name()`); `null` e qualquer texto fora das `27` siglas exatas devolvem `Optional.empty()`.
