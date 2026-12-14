# Research · Spec 015 — Conformidade de contratos antes da v0.3.0

Todas as citações `arquivo:linha` referem-se ao commit `6dd2aef` (`develop`). Caminhos de `brasil4j-core/src/main/java/io/github/brasil4j/` abreviados como `core/`. Os itens marcados **[a reproduzir]** vêm da auditoria e têm tarefa de reprodução em `tasks.md` antes de serem tratados como fato (R1 reproduzido em T006).

## R1 · Determinismo JDK 8/21 (US1)

- **Evidência 1** `core/financas/Moeda.java:83-88`: `fromJdkCurrency` repassa `currency.getSymbol(Locale.ROOT)` a `criarGeral`. O símbolo vem dos dados de locale do JDK. Reproduzido em 2026-11-29 (sonda fora do repositório, Corretto `1.8.0_512` e `21.0.13.1`): `Currency.getInstance("USD").getSymbol(Locale.ROOT)` devolve `"USD"` no JDK 8 e `"US$"` no JDK 21; `BRL` devolve `"BRL"` e `"R$"`; `JPY` devolve `"JPY"` e `"JP¥"`; `EUR` devolve `"EUR"` e `"€"`; `KWD` devolve `"KWD"` nos dois. O Javadoc (`Moeda.java:75-82`) promete "determinismo entre ambientes", o que é falso.
- **Evidência 2** `core/financas/ValidacaoMoeda.java:139-163`: o símbolo é rejeitado por `Character.getType(cp)` igual a `CONTROL`, `FORMAT`, `LINE_SEPARATOR`, `PARAGRAPH_SEPARATOR`, `SURROGATE` ou `UNASSIGNED`. `Character.getType` segue a versão do Unicode do JDK (JDK 8: Unicode 6.2; JDK 21: Unicode 15), portanto a validade de um ponto de código depende do JDK. Reproduzido em 2026-11-29 (mesmas versões): `U+20C0` (⃀, Unicode 14) é `UNASSIGNED` (`0`) no JDK 8 e `CURRENCY_SYMBOL` (`26`) no JDK 21, o que confirma a divergência; `U+20BF` (₿, Unicode 10) é `CURRENCY_SYMBOL` nos dois (o Corretto 8 `8u512` já embute dados Unicode posteriores à 6.2), logo a auditoria acertou o mecanismo, mas o exemplo `U+20BF` não diverge neste JDK 8; os vetores de `MoedaDeterminismoTest` mantêm `U+20BF` por ser fronteira do bloco de moeda e usam `U+20C0` como prova da divergência.
- **Decisão** (`D-01`, `D-02`): (a) símbolo derivado de tabela fixa (canônicas `BRL/USD/EUR` a `2` casas) e, caso contrário, o código; (b) repertório padrão por lista explícita de pontos de código (`data-model.md`, M2), sem `Character.getType`; (c) regra injetável `RegraDominio<String>`.
- **Paridade medida (T027/T033, 2026-11-29)**: `MoedaDeterminismoTest` (101 vetores nomeados com resultado fixo: `36` pontos de código aceitos e `52` rejeitados nas fronteiras `N`/`N+1` de cada faixa de M2, substituto isolado e par inválido, e `10` moedas de `deJdk`: `BRL/2`, `USD/2`, `EUR/2` canônicas, `USD/0`, `BRL/3`, `EUR/0`, `JPY/0`, `JPY/2`, `KWD/3`, `XXX/0` com símbolo igual ao código) passa com os mesmos valores esperados em Corretto `1.8.0_512` e `21.0.13.1`. **RED antes da implementação** (código de `develop`, sem alteração de produção): JDK 21 com `60` falhas e `1` erro de `101`; JDK 8 com `57` falhas e `2` erros de `101`; exemplos: `USD/2` esperado `"US$"` e obtido `"USD"` (JDK 8); `USD/0` esperado `"USD"` e obtido `"US$"` (JDK 21); `U+20C0` aceito em JDK 21 e rejeitado em JDK 8 com `"O símbolo da moeda não pode conter caracteres de controle ou formatação invisível."`. **GREEN** depois de `RepertorioSimbolo` e do `deJdk` por tabela: `101/101` nos dois JDKs.
- **Alternativa rejeitada** exigir símbolo explícito em `deJdk`: duplica `Moeda.de(code, casas, simbolo)` (`DQ-14`) e quebra o uso mais comum.
- **Alternativa rejeitada** fixar o conjunto no Unicode 6.2 por tabela embutida: grande, sem ganho; lista de blocos é suficiente e auditável.

## R2 · Eco em diagnósticos e política de nulos (US2)

**Mensagens que ecoam dados do chamador (`V.4`, `JA-6`)**:

| Local | Eco |
| --- | --- |
| `core/financas/Dinheiro.java:483-484` | `moeda` e `outro.moeda` (códigos) |
| `core/financas/TaxaCambio.java:211-212` | `valor.moeda` e `origemEsperada` |
| `core/financas/TaxaCambio.java:236-238` | `origTaxa`, `destTaxa`, `valor.moeda`, `destinoEsperado` |
| `core/financas/TabelaProgressiva.java:220-221` | `baseCalculo.moeda` e `moeda` |
| `core/financas/TabelaProgressiva.java:306-307` | `limiteSuperior.moeda` e `moeda` |
| `core/financas/QuantiaMonetaria.java:24-25` | `cod` |
| `core/financas/ApuracaoProgressiva.java:113-114` | `casasPercentuais` (inteiro do chamador) |

Os `toString` de `Dinheiro` (`Dinheiro.java:519`), `TaxaCambio` (`TaxaCambio.java:274-276`) e `TabelaProgressiva` (`:247`) mostram valores por desenho (valor monetário não é dado sensível de documento) e ficam fora desta correção.

**Nulo tratado como `IllegalArgumentException` (`JA-5`)**: 47 pontos de `throw new IllegalArgumentException("... nulo/nula ...")`:

- `AritmeticaMonetaria.java:35,53,335,373,396,409`; `CalculadoraFinanceira.java:66,241`; `Dinheiro.java:465,480`; `Dolar.java:183,197,319`; `Euro.java:183,197,319`; `Real.java:183,197,319`;
- `ExtensoMonetario.java:122,153,194`; `FormatadorMonetario.java:139,461,475,489,503`; `FormatadorPosicionalMonetario.java:57,83`; `MetodoArredondamento.java:58`; `Moeda.java:85`;
- `Percentual.java:192,206,361,368`; `TabelaProgressiva.java:131,217,303,362`; `TaxaCambio.java:161,191,206,225`; `ValidacaoMoeda.java:62`; `VocabularioMoedaExtenso.java:146`.

**Inventário completo de nulos (revisão independente)**: além da lista acima, tratam nulo hoje como `IllegalArgumentException` ou implicitamente `FormatadorMonetario.lerMoeda:182` (`texto == null` junto de vazio e `> 128`), `ValidacaoMoeda.java:23` (`criarIso`, código nulo), `:120` (`codigoAsciiVisivelInvalido`) e `:140` (`validarSimbolo`), `Real/Dolar/Euro.compareTo` (`:317-320`) e `QuantiaMonetaria.compareTo`. **Não** é nulo: `Dinheiro.equals:494-499` (só `instanceof`; sai da lista de migração), divisor zero (`AritmeticaMonetaria.java:325-327,334-336`), alíquota negativa (`TabelaProgressiva.java:361-363` mistura nulo e negativo: separar), largura inválida e elemento de tipo errado em lista Java bruta (`AritmeticaMonetaria.java:408-410`: nulo → NPE, tipo errado → IAE). `parseDecimalSemLimitesEscala(null)` (`:68`) passa a NPE e `FormatadorPosicionalMonetario.lerMoeda` (`:81-83`) é separado em nulo e largura. O Javadoc de `ApresentacaoMonetaria`, `LeitorMonetario` e `MetodoArredondamento` (e dos demais métodos) é atualizado para declarar `@throws NullPointerException`.

- **Decisão** (`D-03`): `Objects.requireNonNull(x, "mensagem estática")` na primeira linha de cada método público e em cada construtor/validador privado alcançado por parâmetro nulo; um helper package-private `Exigir.naoNulo(x, mensagem)` é rejeitado (`DQ-12`: `requireNonNull` já é o bloco padrão do JDK). Elementos nulos de listas (`AritmeticaMonetaria.java:408-410`) passam a `NullPointerException`.
- **Compatibilidade**: `JA-6` ("tipos e mensagens existentes fazem parte do contrato") vale para API publicada; `financas` não foi publicado, a mudança é documentada no `CHANGELOG.md` e nos testes migrados (`TQ-6`).
- **Impacto de testes**: `51` ocorrências de `IllegalArgumentException` associadas a nulo nos testes de `financas` (levantamento por `grep` em `brasil4j-core/src/test/java/io/github/brasil4j/financas/`), os contratos abstratos `ApresentacaoMonetariaContractTest`/`LeitorMonetarioContractTest`/`CalculoFinanceiroContractTest` (que também são contratos para consumidores) e as expectativas em `FinancasTest.kt`/`FinancasJarIT.kt`.

- **Fechamento do inventário (T018, 2026-11-29)**: executado como `PoliticaNuloTest` (164 casos, um por parâmetro de referência público, com tipo e mensagem exatos) e `EcoDiagnosticoTest` (7 locais de eco, com sentinelas). Mensagens estáticas adotadas para os nulos novos (o texto antigo foi mantido onde já existia): texto decimal `"O texto decimal não pode ser nulo."`, valor decimal `"O valor decimal não pode ser nulo."`, moeda `"A moeda não pode ser nula."`, código e símbolo `"O código da moeda não pode ser nulo."` e `"O símbolo da moeda não pode ser nulo."`, texto de leitura `"O texto monetário não pode ser nulo."`, campo posicional `"O campo posicional não pode ser nulo."`, alíquota `"A alíquota da faixa progressiva não pode ser nula."`, modo e sufixo do extenso em duas mensagens próprias. Separados de nulo (continuam `IllegalArgumentException`): divisor zero (`"O divisor não pode ser zero."`), alíquota negativa, largura inválida e largura divergente do campo, elemento de tipo errado em lista bruta (`"O peso de alocação deve ser um BigDecimal."`) e **retorno** nulo de callback (`"O valor devolvido pelo cálculo ou pela política não pode ser nulo."`, helper `AritmeticaMonetaria.exigirRetornoDecimalPadrao`, distinto de `exigirBigDecimalPadrao` de argumentos, `D-17`); uma `Moeda` de consumidor que devolve código ou símbolo nulo também é retorno de callback (`IAE` estática). Javadoc: `@throws NullPointerException` acrescentado a todos os `@throws IllegalArgumentException` de `financas` (136 linhas ajustadas em 17 arquivos, incluindo `ApresentacaoMonetaria`, `LeitorMonetario` e `MetodoArredondamento`).

## R3 · Assinaturas a fechar (US3)

| Achado | Local | Decisão |
| --- | --- | --- |
| Getters devolvem `null` | `core/financas/VocabularioMoedaExtenso.java:191,200,209` (Javadoc "ou `null`"), `:97` passa `null` ao construtor | `Optional` (`DQ-5`, `JA-5`); tipos separados (`VocabularioComSubunidade`/`SemSubunidade`) rejeitados: dobra a superfície e o mapa do `ExtensoMonetario` sem ganho (`DP-7`, `DP-8`) |
| Booleano de modo `semSinal` | `core/financas/FormatadorMonetario.java:68,83-88,144,190,418,437`; usado só por `SPED` (`:50-56`) | `FormatoNegativoMonetario.REJEITADO` exposto no `Builder` (`DQ-4`) |
| Nomes em inglês | `Moeda.of`/`fromJdkCurrency` (`Moeda.java:70,83`), `MetodoArredondamento.fromRoundingMode` (`:54`) e `Moeda.iso` fora do padrão `deX` | tabela de renomeações em `contracts/api.md` (`D-04`, `DQ-1`) |
| Parâmetros padrão em Kotlin | `Financas.kt:24-121`, `:325-376`, `:442-570` (`arredondamento = MetodoArredondamento.ABNT_NBR_5891`, `leitor = FormatadorMonetario.PT_BR`, `apresentacao = ...`, `precisao = MathContext.DECIMAL128`) | sobrecargas explícitas (`D-07`, `KA-6`) |
| Gramática embutida | `core/financas/FormatadorMonetario.java:181-400` (`lerMoeda`, `extrairUnscaledValidado`, `extrairDigitosParteInteira`, `contarDigitosSignificativos`) em arquivo de `534` linhas que também guarda perfis, `Builder` e igualdade | extrair `AnalisadorMonetario` package-private (`DQ-7`) |

**Contagens de renomeação** (arquivos do repositório que usam `Moeda.of`/`fromJdkCurrency`/`Moeda.iso`, fora de `specs/`): `1` produção (`Moeda.java`), `11` testes de `brasil4j-core`, `2` de `brasil4j-kotlin`, `4` de `brasil4j-exemplos` (3 Java e 1 Kotlin), `brasil4j-exemplos/README.md` e `docs/planejamento/v0.3.0/descoberta/financeiro/recorte.md`. Ocorrências: `Moeda.of(` `28`, `Moeda.iso(` `61`, `fromJdkCurrency` `8`.

## R4 · Papéis extensíveis (US4)

Decisão por papel (`DP-*`, `DQ-14`):

| Papel | Hoje | Decisão | Justificativa |
| --- | --- | --- | --- |
| Conversão cambial | `Dinheiro.converter(TaxaCambio...)` final (`Dinheiro.java:451-468`); `TaxaCambio.converter` (`TaxaCambio.java:189-221`) | **Aceitar** `ConversaoMonetaria` (Strategy, `DP-1`) com **moeda de destino na assinatura** (`D-08`) | Câmbio com *spread*, PTAX por data, triangulação e tabelas do consumidor; sem o destino o núcleo não valida a moeda do resultado (achado da revisão); custo: 1 interface, 1 `implements`, 2 sobrecargas; as sobrecargas com `TaxaCambio` permanecem |
| Resíduo de rateio/alocação | enum fechado `PoliticaResiduo` (`PoliticaResiduo.java`), ramificação por identidade em `AritmeticaMonetaria.java:384-386`; maiores restos fixo em `distribuirUnidadesMaioresRestos` (`:198-216`, reusado em `:189` e `:453`) | **Aceitar** `CriterioResiduo` (Strategy; `PoliticaResiduo` o implementa) | Uma única interface cobre três papéis que hoje compartilham o mesmo algoritmo (`ratear`, `alocar`, reconciliação `NO_TOTAL`); regras de desempate (maior valor, última parcela, ordem do consumidor) são variação real; custo: 1 interface, reaproveita o laço existente (`DQ-12`) |
| Modo de apuração progressiva | enum `ModoApuracaoProgressiva` (`NO_TOTAL`, `POR_FAIXA`) em `TabelaProgressiva.java:127-199` | **Rejeitar** interface (`DP-7`) | Os dois modos são as duas definições matemáticas completas (arredondar o total e reconciliar, ou arredondar cada faixa e somar); um modo do consumidor exigiria expor valores exatos internos e a invariante "total = soma das faixas". A variação legítima (quem recebe o resíduo na reconciliação) é injetável por `CriterioResiduo` |
| Método de arredondamento | `MetodoArredondamento` interface funcional | Já extensível; só contrato e Javadoc (R5) | — |
| Apresentação e leitura | `ApresentacaoMonetaria`, `LeitorMonetario` | Já extensíveis (Spec 012) | — |
| Regra de símbolo | estática privada | **Aceitar** `RegraDominio<String>` | Exigência do mantenedor; reaproveitada pela Spec 013 |
| Alocação ponderada alternativa (Webster, Jefferson, Huntington-Hill) | Hamilton fixo | **Rejeitar** como interface própria | Apenas a escolha de quem recebe os restos é variável nos métodos de maiores restos; métodos por divisor mudam o cálculo das cotas e não têm demanda identificada (`DP-7`); pode ser adicionado depois sem quebrar (`JA-10`) |

**Contrato de `CriterioResiduo`** (esboço em `contracts/api.md`): `int[] escolher(BigInteger[] restos, int unidades)` devolve exatamente `unidades` índices distintos em `[0, restos.length)`. Para `ratear`, os restos são todos iguais (`0`) e o critério decide só por posição: `PRIMEIRAS_PARCELAS` = maiores restos com desempate pelo menor índice, `ULTIMAS_PARCELAS` = desempate pelo maior índice, o que reproduz `AritmeticaMonetaria.java:384-386` (i < resto, i >= parcelas − resto). Para `alocar` e `NO_TOTAL`, os restos são os atuais de Hamilton (`:445-453` e `:183-190`). Equivalência obrigatória por teste de caracterização (T047).

## R5 · Ramificação duplicada de arredondamento (US4)

`instanceof ModoArredondamentoPadrao` em `core/financas/AritmeticaMonetaria.java:133, 146, 237, 315, 337`.

- `:133` `aplicarArredondamentoIntermediario`, `:237` `aplicarArredondamentoSeguro`, `:146` `multiplicarPorFatorValidado` (usado só por `Percentual.java:254`) e `:315` `multiplicarPorDecimal` fazem a mesma coisa: `setScale(casas, roundingMode)` + `validarResultadoMonetario` + `normalizarZero`, ou validação de vizinhos para política customizada. **Extrair** `arredondarParaMoeda(BigDecimal exato, int casas, MetodoArredondamento m)` (uma ramificação).
- `:337` `dividirExato` usa `BigDecimal.divide(denominador, casas, modo)` para as políticas padrão e quociente exato/aproximado para as customizadas; é outra operação. Uma segunda ramificação permanece, num helper `modoPadrao(m)` que devolve `RoundingMode` ou `null` interno (package-private, não é API).
- `multiplicarPorFatorValidado` e `multiplicarPorDecimal` diferem só na validação do fator (`validarLimitesDecimal(fator)` em `:312`); unificar com o novo helper (`DQ-12`: terceira ocorrência).
- **Restrição de política customizada** (a documentar em `MetodoArredondamento`): devolver `BigDecimal` padrão na escala `casasDecimais`, igual a `FLOOR` ou `CEILING` do valor recebido (`AritmeticaMonetaria.java:245-264`); em divisões não terminantes recebe quociente truncado com `34` casas extras e dígito *sticky* (`:353-364`, constante `:23`); o resultado final tem no máximo `38` dígitos (`:262`); a política é chamada uma vez por operação e não pode depender de estado mutável (determinismo).

## R6 · Classificação dos limites rígidos (US4)

Critério: **INV** = invariante de representação (fixa, constante pública em `LimitesMonetarios`); **DER** = derivado de INV (fixo, documentado com a derivação); **POL** = política (padrão seguro e ponto de substituição).

| Limite | Local | Classe | Valor padrão e racional | Custo de mudar / de injetar |
| --- | --- | --- | --- | --- |
| Precisão máxima | `AritmeticaMonetaria.java:15` (`PRECISAO_MAXIMA = 38`), `:109-110` | **INV** | `38` dígitos: cabe em `BigInteger` de `130` bits (`:109`), em campo posicional `64` e em `128` de leitura | Mudar quebra `FormatadorPosicional`, `ExtensoMonetario` (`999` quatrilhões) e vetores; fixo |
| Casas decimais | `ValidacaoMoeda.java:10` (`18`), `:116` | **INV** | `0..18`: `10^18` cabe em `long` para `emUnidadesMinimas` | Mudar altera `Dinheiro.emUnidadesMinimas`; fixo |
| Tamanho do código | `ValidacaoMoeda.java:9` (`16`), `:120` | **INV** | ASCII visível, aparece em moldura de leitura | Fixo |
| Tamanho do símbolo | `ValidacaoMoeda.java:9,140` | **INV** | `1..16` unidades UTF-16 | Fixo; o **conteúdo** é POL |
| Repertório do símbolo | `ValidacaoMoeda.java:139-163` | **POL** | lista explícita ampla (M2) | `RegraDominio<String>` em `Moeda.de(..., regra)`; padrão `LimitesMonetarios.REGRA_SIMBOLO_PADRAO` |
| Nome em extenso | `VocabularioMoedaExtenso.java:10` (`48`), `:107` | **INV** | maior nome de moeda usual `< 40`; texto cru entra na saída | Fixo |
| Texto decimal | `AritmeticaMonetaria.java:14,68` (`64`) | **DER** | `38` dígitos + sinal + ponto `= 40 <= 64` | Fixo |
| Escala e precisão decimal | `:16-17` (`-18..38`), `:107-110` | **DER** | de `38` e `18` | Fixo |
| Intermediários de arredondamento | `:20-22` (`180`, `-60..180`), `:116-125` | **DER** | produto de dois operandos de `38` dígitos (`76`) + `34` casas extras + margem | Fixo; injetar exigiria passar configuração por toda a aritmética (`DP-8`) |
| `MathContext` | `CalculadoraFinanceira.java:22` (`90`), `:68-71` | **DER** | `>= 2 x 38 + 14` para um produto exato seguido de divisão | Fixo |
| Escala de `Percentual` | `Percentual.java:14` (`40`), `:33-50` | **INV** | fator com `38` dígitos e até `40` casas | Fixo |
| Leitura | `FormatadorMonetario.java:15` (`128`) | **DER** | máx. legítimo `~86` = moldura (`2 x 16 + 3`) + `38` dígitos + `12` milhares + `1` decimal | Fixo |
| Largura posicional | `FormatadorPosicionalMonetario.java:22-23` (`1..64`), `:39-41` | **DER** | `>= 38` dígitos; o consumidor já escolhe a largura | Fixo |
| Extenso | `ExtensoMonetario.java:27` (`10^18` exclusivo) | **INV** | tabela de classes até quatrilhão (`:59-66`) | Fixo; vocabulário já injetável |
| Itens de `ratear`/`alocar` | `AritmeticaMonetaria.java:18` (`10_000`), `:368,399` | **POL** | `10_000` protege memória e tempo (`O(n log n)`) | **Injetar** como `RegraDominio<Integer>` (padrão `1..10.000`) em sobrecargas de `ratear`/`alocar`, mais o teto absoluto `LimitesMonetarios.TETO_ABSOLUTO_ITENS = 1_000_000`; custo `2` métodos por papel e boxing |
| Faixas limitadas | `TabelaProgressiva.java:18` (`999`), `:299-301` | **POL** | tabelas reais têm poucas faixas; `999` é guarda | **Injetar** como `RegraDominio<Integer>`: `Builder.regraFaixas(...)` (padrão `1..999`, teto absoluto `1_000_000`); custo `1` método |

Resultado (classificação **aceita** pelo mantenedor em 2026-11-29; reconciliada na revisão independente): `6` constantes `INV` públicas (`PRECISAO_MAXIMA`, `CASAS_DECIMAIS_MAXIMAS`, `TAMANHO_MAXIMO_CODIGO`, `TAMANHO_MAXIMO_SIMBOLO`, `TAMANHO_MAXIMO_NOME_EXTENSO`, `ESCALA_MAXIMA_PERCENTUAL`), o teto absoluto e `3` regras padrão (`REGRA_SIMBOLO_PADRAO`, `REGRA_ITENS_DISTRIBUICAO_PADRAO`, `REGRA_FAIXAS_PADRAO`) em `LimitesMonetarios`; as `DER` (texto decimal, intermediários, `MathContext`, leitura, largura) ficam em Javadoc sem constante pública e o alcance do extenso é invariante gramatical. Regra em vez de `int`: contrato único com a Spec 013, mensagem própria e composição por `e`; o `int` seria mais simples, mas inconsistente. `LimitesMonetarios` é `final` com construtor privado (nunca "interface de constantes").

## R7 · Proveniência (US6)

- `core/financas/MetodoArredondamento.java:19-23`: "conforme a norma ABNT NBR 5891" enquanto `docs/fontes.md` `F-14` é `CONVENCAO_TECNICA` com "pendência explícita de proveniência" (`docs/fontes.md:18`). `V.5` proíbe a afirmação de norma como certificação. Reescrever (decisão Q1 do mantenedor) para "desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14)" e manter o identificador `ABNT_NBR_5891` (`130` ocorrências em `src/`).
- `core/financas/Moeda.java:49` ("moeda ISO 4217 validada"): `criarIso` só confere `[A-Z]{3}` (`ValidacaoMoeda.java:17-29`); reescrever "formato ISO 4217".
- `docs/fontes.md:17` `F-13` (`OFICIAL`): vincular cada alegação a escopo, edição/emenda da lista ISO 4217 e evidência confirmada (data de consulta e fonte); escopo: formato `[A-Z]{3}` e casas dos vetores `BRL/USD/EUR/JPY/KWD`; a biblioteca não embute a lista. **[edição a confirmar em T060; se não confirmável, registrar "edição não identificada" e a data de consulta]**.
- `docs/fontes.md:12-13` `F-08`/`F-09`: `F-09` mistura IBGE (nomes, siglas, capitais, BC250 2023) com DDD (lista da Anatel e notícia do MCom). Separar: `F-09` só IBGE com edição (BC250 2023), escopo e evidência; `F-08` com edição da tabela (referência do snapshot de `005`) e escopo "7 dígitos; prefixo de UF de 2 dígitos"; nova **`F-24`** `CONVENCAO_TECNICA` descrevendo a **relação UF→DDD** publicada pela Anatel (consulta de 2026-11-26), sem afirmação normativa; escopo: relação **não é partição** (DDD `61` consta em `GO` e `DF`, `Uf.java` entradas `GO` e `DF`) e um DDD pode cobrir parte de uma UF; promoção a `OFICIAL` só após confirmar plano de numeração e resolução vigentes **[a confirmar em T061; sem número de resolução até então]**. Numeração: a 015 integra primeiro e fica com `F-24`; a 013 será renumerada para `F-25`/`F-26` (T080).
- `F-08` (códigos de município): adicionar edição da tabela (data de referência do snapshot de `005`) e escopo "7 dígitos; prefixo de UF de 2 dígitos"; **[edição a confirmar em T060]**.

## R8 · `geografia` aditivo (US7)

- `core/trabalhista/ctps/CtpsProfile.java:18-19` duplica um índice `UFS_BY_SIGLA` que `Uf` poderia expor; uso em `:53`. `Uf` já possui `fromIbgeCode` (`Uf.java:104`) e `fromName`; falta `fromSigla`.
- Implementação: mapa `POR_SIGLA` na inicialização estática, no mesmo padrão de `POR_CODIGO_IBGE` (`Uf.java:73,170-176`); `HashMap.get(null)` devolve `null`, logo `fromSigla(null)` é `Optional.empty()` sem ramo extra.
- Comportamento de `CtpsProfile` é preservado: `group.uf` nunca é `null` ali (`CtpsProfile.java:34-47` já devolveu `INCOMPLETE`), e `Optional.orElse(null)` mantém `affected.add(Field.UF)`.
- Turco: `normalizarNome` já usa `toUpperCase(Locale.ROOT)` (`Uf.java:165-168`); o teste é de regressão e usa `@ResourceLock(Resources.LOCALE)` e `finally` (`TQ-11`).
- `japicmp`: adicionar método estático a enum público é compatível em binário e em fonte (`JA-10`).

## R9 · Repertório padrão de símbolo e a regra injetável (US1)

- A lista (M2 em `data-model.md`) é a união de: ASCII imprimível; Latin-1 suplementar sem `U+00AD`; Latin Estendido-A/B; Grego e Cirílico; bloco Símbolos de Moeda `U+20A0..U+20CF` (inclui `₿`, `₺`, `⃀` independentemente da versão do JDK); sinais de moeda isolados (`฿ ៛ ৲ ৳ ૱ ௹ ؋ ֏ ﷼ ﹩ ＄ ￠ ￡ ￥ ￦`) e ideogramas `元 円 圓 圆 원`.
- Rejeitados explicitamente: controles C0/C1, `U+00AD`, formatação/bidi (`U+200B..U+200F`, `U+202A..U+202E`, `U+2060..U+206F`, `U+FEFF`), separadores `U+2028/2029`, substitutos isolados, uso privado e não-caracteres. Pontos de código ainda não atribuídos dentro dos blocos aceitos são **aceitos por desenho** (determinismo > curadoria); a regra injetável existe para quem precisa de outra política.
- **Impacto de comportamento**: o repertório atual aceita qualquer ponto de código atribuído que não seja controle/formatação (por exemplo emoji `U+1FA99`); o novo padrão é mais estrito para fora dos blocos listados. Mitigação: `RegraDominio` do consumidor e inventário T007 dos símbolos usados nos testes existentes (`MoedaArredondamentoTest`, `FormatadorMonetarioTest`) antes de fixar a lista.
- `RegraDominio<T>` é definida aqui (`D-05`) com o contrato da Spec 013 (`git show feature/013-juros-amortizacao:specs/013-juros-amortizacao/contracts/api.md`, seção 1): `Optional<String> verificar(T)`, `de(Predicate, String)`, `aceitarTudo()`, `e(...)`; mensagens de `NullPointerException` idênticas às da 013. Não acopla `financas` a `identidade.ValidationRule`/`Rejection` (`AR-5`); quem rejeita é o núcleo, que lança `IllegalArgumentException` com a mensagem devolvida, e a estática da mensagem é responsabilidade de quem cria a regra (`V.4`).
- Ponto de injeção: somente na criação (`Moeda.de(codigo, casas, simbolo, regra)`); o resultado é `MoedaPadrao` já validada, e `ValidacaoMoeda.capturarSnapshot` (`ValidacaoMoeda.java:66-67`) não revalida instâncias de `MoedaPadrao`. Uma implementação própria de `Moeda` é validada com o repertório padrão na captura (`:68-72`); para outro repertório, o consumidor recria a moeda com `Moeda.de(m.getCodigo(), m.getCasasDecimais(), m.getSimbolo(), regra)`.

- **Inventário T007 (2026-11-29)**: `grep` de `Moeda.of(`, `Moeda.iso(` e `fromJdkCurrency` em `brasil4j-core/src/test`, `brasil4j-kotlin/src/test`, `brasil4j-exemplos/src`, `docs/` e `README.md`. Símbolos usados e destino sob o repertório M2: ASCII (`A`, `B`, `Reais`, `R$`, `BRL`, `UFIR`, `R1`, `(X)`, `X-`, `-`, `X`) continuam aceitos; `U+0007`, `U+007F`, `U+0085` e `U+202E` continuam rejeitados (agora pela mensagem de repertório) e o substituto isolado `U+D800` continua rejeitado pela invariante de substituto. Únicos símbolos que os testes criam hoje e que passam a ser rejeitados na criação: os espaços Unicode e de borda de `FormatadorMonetarioTest:100,240` (`X`+`U+00A0`+`Y`, `U+1680`, `U+2000`, `U+2003`, `U+200A`, `U+202F`, `U+205F`, `U+3000`, ` X` e `X `, fora das faixas aceitas, exceto os dois de borda que são ASCII e continuam aceitos pela moeda). Decisão: os vetores não ASCII continuam testando a rejeição **no formatador** e passam a ser criados com `RegraDominio.aceitarTudo()` (T032); nenhum outro símbolo existente muda de resultado.

## R10 · Política Kotlin (`KA-6`)

Funções com argumento padrão em `Financas.kt`: `String/BigDecimal.reais|dolares|euros`, `Long/Int.reaisInteiros|dolaresInteiros|eurosInteiros`, `Long.centavos*` (`:24-108`), `String/BigDecimal.emMoeda` (`:114-125`), `aplicar|acrescentar|descontar|basePorDentro` (`:325-345`), `calcularReais|Dolares|Euros|EmMoeda` (`:349-375`), `formatar`, `porExtenso` (`:442,476`), `lerReais|lerDolares|lerEuros|lerMoeda` (`:484-520`) e `lerReaisSped`, `lerReais|Dolares|Euros|MoedaPosicional` (`:525-570`).

- **Decisão** (`D-07`): trocar cada parâmetro com padrão por sobrecargas explícitas com os mesmos nomes e ordem de parâmetros, uma por prefixo de argumentos opcionais (para `lerReais(leitor, arredondamento)`: `()`, `(leitor)`, `(leitor, arredondamento)`). Chamadas com argumento nomeado por omissão continuam resolvendo; chamadas que omitem o primeiro opcional e informam o segundo por nome (`lerReais(arredondamento = x)`) deixam de compilar e viram `lerReais(FormatadorMonetario.PT_BR, x)`; documentado como quebra (somente `financas`).
- **Alternativa rejeitada** manter padrões com `@JvmOverloads`: mantém `$default` sintético e o risco de `KA-6` na primeira evolução.
- `aplicar(percentual)` sem arredondamento delega a `percentual.aplicarSobre(this)` (usa o `arredondamento` do receptor).

## R11 · Plano de mutação (PIT, `TQ-10`)

Linha de base (`.context/standards/testing.md`): `89.5%` global (`826/923`), `financas` `~84-86%`. Estratégia para elevar `financas` sem inflar testes:

1. Testes de fronteira `N`/`N+1` para cada limite (`precisão 38/39`, `casas 18/19`, `código 16/17`, `símbolo 16/17`, `largura 1/64/65`, `leitura 128/129`, `itens 10_000/10_001`, `faixas 999/1000`): matam `CONDITIONALS_BOUNDARY` e `NEGATE_CONDITIONALS`.
2. Mensagens exatas via `assertThrowsExactly` + `assertEquals(mensagem)` nos pontos de R2: matam mutações de retorno em validadores.
3. Contratos abstratos (US5) exercitam ramos de `ModoArredondamentoPadrao`, `MoedaPadrao.equals`/`hashCode` e `TaxaCambio.converterParBidirecional`.
4. A extração de `AnalisadorMonetario` e a unificação de `arredondarParaMoeda` removem ramos duplicados (menos mutantes sobreviventes por duplicação).
5. Meta registrada: `financas >= 88%`; gate global permanece `>= 89` e só sobe (`TQ-10`) se a medição final superar a linha de base.

**Linha de base medida em 2026-11-29 (T003; JDK 21, `-Pmutation`, `develop` em `6dd2aef`, antes de qualquer mudança desta spec)**: global `1495/1672` mortos (`89.4%`), força do teste `90%`, `18` mutantes sem cobertura. Por pacote (mortos/gerados): `financas` `1093/1251` (`87.4%`), `identidade` `119/122` (`97.5%`), `identidade.cnpj` `32/38` (`84.2%`), `identidade.cpf` `20/23` (`87.0%`), `identidade.nis` `21/25` (`84.0%`), `geografia` `22/23` (`95.7%`), `mascara` `67/68` (`98.5%`), `trabalhista.ctps` `38/38` (`100%`), `verificacao` `83/84` (`98.8%`). A linha de `testing.md` (`89.5%`, `826/923`) é anterior à entrada de `financas` no escopo do PIT; a meta de `88%` para `financas` parte de `87.4%`.

**Medição final em 2026-11-29 (T072; JDK 21, `-Pmutation`, depois das US1 a US7)**: global `1549/1700` mortos (`91.1%`; baseline `89.4%`), força do teste `92%`, `13` sem cobertura. `financas` `1146/1278` (`89.7%`; baseline `87.4%`; meta `88%` atingida; `132` sobreviventes, concentrados em `AritmeticaMonetaria` `36`, `AnalisadorMonetario` `17`, `ValidacaoMoeda` `11` e os subtipos `Real`/`Dolar`/`Euro` `7` cada, sobretudo mutações de limites internos e de mensagens em caminhos de validação defensivos que já têm teste de comportamento). Demais pacotes sem regressão: `geografia` `23/24`, `identidade` `119/122`, `identidade.cnpj` `32/38`, `identidade.cpf` `20/23`, `identidade.nis` `21/25`, `mascara` `67/68`, `trabalhista.ctps` `38/38`, `verificacao` `83/84`. `pitest.mutationThreshold` sobe de `89` para `90` (nunca baixa).

## R12 · Adendo retroativo do Design Quality Gate da Spec 008 (US6)

Texto a acrescentar ao fim de `specs/008-nucleo-monetario/plan.md` (T062):

> ## Adendo retroativo do Design Quality Gate (Spec 015, 2026-11-28)
>
> A Spec 008 foi planejada antes da constituição `v0.6.0`. A auditoria de 2026-11-28 aplicou os lenses de `review-checklist.md` ao código entregue. Estado por lens e fechamento:
>
> | Lens | Achado | Fechamento |
> | --- | --- | --- |
> | 1 Correção / determinismo | símbolo dependente de locale e de Unicode do JDK (`VI.1`, `IV.1`) | Spec 015 US1 |
> | 2 Clean code | booleano de modo e getters nulos (`DQ-4`, `DQ-5`) | Spec 015 US3 |
> | 3 SOLID | `instanceof` repetido `x5`; enum fechado de resíduo (`DQ-8`) | Spec 015 US4 |
> | 5 Contratos e extensibilidade | câmbio e resíduo fechados (`DQ-16`, `DQ-17`) | Spec 015 US4 |
> | 7 API Java | nulo como `IllegalArgumentException`, eco em mensagens (`JA-5`, `JA-6`, `V.4`) | Spec 015 US2 |
> | 8 Kotlin | argumentos padrão (`KA-6`) | Spec 015 US3 |
> | 10 Testes | sem contratos para `Moeda`/`MetodoArredondamento` (`TQ-3`) | Spec 015 US5 |
> | 11 Proveniência | "norma ABNT NBR 5891" e "ISO 4217 validada" (`V.5`) | Spec 015 US6 |
>
> Os lenses 4, 6, 9 e 12 não apresentaram achados adicionais (não há mudança de pacote, o padrão Strategy já existe em `MetodoArredondamento`).

## R13 · Igualdade de `Moeda` e compatibilidade aritmética (decisão Q3)

Verificação do código atual (`6dd2aef`):

- `MoedaPadrao.equals`/`hashCode` usam `(codigo, casasDecimais)` (`core/financas/MoedaPadrao.java:40-52`), sem símbolo.
- `Dinheiro.exigirMesmaMoeda` (`Dinheiro.java:478-486`) compara `moeda.equals(outro.moeda)`, e `Dinheiro.equals`/`hashCode` (`:493-508`) também; o mesmo em `TabelaProgressiva.java:219,237,305` e `TaxaCambio.java:210,230,233` (e nos `equals`/`hashCode` de `TaxaCambio`). **Nenhum usa `Moeda.mesmaMoeda`**, que é um auxiliar público já por `(código, casas)` (`Moeda.java:100`, `ValidacaoMoeda.java:92-107`).
- Efeito de incluir o símbolo em `MoedaPadrao.equals` sem outras mudanças: duas `QuantiaMonetaria` com mesmo código e casas e símbolos diferentes deixariam de somar, comparar e de ser iguais; `Real`, `Dolar` e `Euro` não são afetados porque `normalizarMoedaCanonica` (`ValidacaoMoeda.java:80-90`) devolve a constante canônica para `BRL/USD/EUR` com `2` casas.
- **Decisão**: `MoedaPadrao.equals`/`hashCode` por `(código, casas, símbolo)`; todos os pontos acima passam a usar `ValidacaoMoeda.mesmaMoeda(MoedaPadrao, MoedaPadrao)` por `(código, casas)` (tarefa T056). `Dinheiro.equals` e `hashCode` seguem a noção de compatibilidade (`D-18`), mantendo a coerência com `compararMesmaMoeda`. O símbolo personalizado de `Dinheiro.de(..., Moeda.de("BRL", 2, "X"))` continua descartado pela normalização canônica (comportamento atual, agora testado).
- **Testes**: `MoedaContractTest` cobre as duas noções (igualdade da implementação e `mesmaMoeda`) com implementação da biblioteca e de consumidor; `MoedaCompatibilidadeAritmeticaTest` cobre soma, subtração, comparação, conversão e tabela entre símbolos diferentes.

## Clarificações do mantenedor (2026-11-29)

Q1 a Q4 foram respondidas e estão registradas em `spec.md` e `plan.md` (seção Clarifications). Pendência: confirmar `Dinheiro.equals` pela noção `(código, casas)` (`D-18`).

## Revisão independente do plano (Codex)

Veredito do revisor: REPROVA (estática, sem executar gates). Cada ponto foi verificado no código; "aceito" = procedente e incorporado, "parcial" = procedente com ajuste, "rejeitado" = improcedente ou fora do papel desta rodada.

| Ponto | Verificação no código | Resultado |
| --- | --- | --- |
| `TaxaCambio.de` e todos os `hashCode` na mudança de igualdade | `TaxaCambio.java:65` usa `orig.equals(dest)`; `TabelaProgressiva.java:242`, `Dinheiro.java:506` e o `hashCode` de `TaxaCambio` usam `moeda` | **Aceito** (`D-18`, T054, T056; testes `HashMap`/`HashSet`/`TreeSet`/`compareTo` com moeda não canônica) |
| Inventário de nulos: `FormatadorMonetario.lerMoeda:182`, `ValidacaoMoeda:23,120,140` | confirmados | **Aceito** (R2, T018) |
| `Dinheiro.equals:494-499` não é caso de nulo | só `instanceof` | **Aceito** (removido da lista) |
| `compareTo` com NPE e mensagem estática; Javadoc de `ApresentacaoMonetaria`/`LeitorMonetario`/`MetodoArredondamento` | `Real.java:317-320` lança `IAE` | **Aceito** (FR-006, T018, T023) |
| Retorno nulo de callbacks deve seguir `IAE` | `CalculadoraFinanceira.java:244` e `AritmeticaMonetaria.java:252` passam pelo mesmo `exigirBigDecimalPadrao` que passaria a lançar NPE | **Aceito** (FR-027, `D-17`, T019) |
| Mensagens específicas por local e sentinelas que acionem cada ramo | tabela de `contracts/api.md` §5 já é por local | **Aceito** (US2.1, T017) |
| Símbolos: vetores `FormatadorMonetarioTest:100,240`, `XCN` sem vocabulário, `REJEITADO` com símbolos `-`/`(X)` | `:100` e `:240` criam símbolos com NBSP e espaço de borda; `ExtensoMonetario.java:202` rejeita moeda sem vocabulário | **Aceito** (T007, T032, T038) |
| `ConversaoMonetaria` sem destino impede validação genérica | a SAM antiga só recebe valor e arredondamento | **Aceito**: destino entra na SAM (`D-08`, `data-model.md` M5); estratégia valida o par; escala e política retida testadas |
| `CriterioResiduo` credita peso zero ou faixa zero | Hamilton atual só credita resto positivo; a interface livre permitiria mais | **Aceito**: só itens elegíveis (resto positivo), cópia defensiva, `POR_FAIXA` ignora e NPE para critério nulo (`D-09`, `data-model.md` M6) |
| Limites: conciliar constantes públicas, faixa aberta, quantidade proposta, estado do `Builder`, tamanho antes de `toArray`, fronteiras `40/41` etc. | `AritmeticaMonetaria.java:398-399` chama `toArray()` antes de validar o tamanho; `faixaAcima` adiciona a faixa aberta sem passar pelo teto de `999` (`TabelaProgressiva.java:343-353`) | **Aceito** (`D-19`, T046, T048, T050) |
| Commits: separar o preservado do que muda, RED antes de símbolo e limite, commits verdes atômicos | T010 congelava a igualdade antiga; T050 vinha depois da implementação | **Aceito** (plano de testes, T010, T050, dependências) |
| Registrar ciclos em `analysis.md` e reabrir C12 | `analysis.md` é do passo seguinte (a sessão principal) | **Parcial**: ciclos serão registrados pela sessão principal; este passo não cria `analysis.md` |
| Proveniência: F-14 e `recorte.md:25` classificam a NBR como oficial | `docs/planejamento/v0.3.0/descoberta/financeiro/recorte.md:25` diz `OFICIAL / NORMA_TECNICA` para a NBR 5891 | **Aceito** (T058, T059, US6) |
| F-08/F-09/F-13 com escopo, edição e evidência; F-24 = relação UF→DDD com `61` em GO e DF; busca abrangendo documentação e `Uf.getNome/getCapital` | confirmado em `Uf.java` (`GO` e `DF` com `61`) | **Aceito** (R7, T059–T061) |
| Colisão `F-24` com a Spec 013 e tarefas duplicadas T009/T010 da 013 | a 013 reserva F-24 em sua branch | **Parcial**: a 015 fica com `F-24`; renumeração da 013 e remoção das duplicadas são seguimento entre specs (T080); a branch da 013 não é editada |
| japicmp: o comando passa a tag, o script recebe diretório compilado | `verify.yml:58-75` baixa `v0.2.0` por `git archive`, empacota com `mvnw`, usa `japicmp-0.26.1` com `sha256` e compara os dois módulos | **Aceito** (T076, quickstart) |
| `CHANGELOG.md:16` usa `Moeda.iso`; README de exemplos; contrato histórico da Spec 009; limitar a promessa `deX` | `CHANGELOG.md:16` confirmado | **Aceito** (T035, T068, FR-010) |
| Kotlin: NPE de interoperabilidade documentada, chamadas Java, argumentos nomeados migrados, KDoc | — | **Aceito** (T041, T069) |
| Paridade: delimitar a `Currency` já construída; vetores com resultado fixo por JDK; fallback para casas ≠ 2; pares UTF-16 | `Currency.getInstance` depende do catálogo do JDK no chamador | **Aceito** (R1, T027) |
| Extensões em JARs Java e Kotlin com `codeSource` (`TQ-7`); propriedade dos arrays; PIT com contagem | — | **Aceito** (T052, T053, T072; propriedade em `contracts/api.md` §2) |
| SUGGESTION: manter rejeições (`D-06`, divisor, base genérica); critério de consumidor com desempate diferente; `fromSigla` parametrizado com 27 siglas | — | **Aceito** (quickstart usa critério de menores restos; T063 parametrizado) |

Nenhum ponto foi integralmente rejeitado; os dois parciais acima têm motivo (`analysis.md` é do passo seguinte; renumeração da 013 é de outra branch).
