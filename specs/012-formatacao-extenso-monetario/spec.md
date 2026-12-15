# Feature Specification: Formatação monetária determinística (pt-BR, SPED, CNAB) e valor por extenso

- **Identificador da spec** `012-formatacao-extenso-monetario`
- **Criada em** 2026-11-28
- **Status** Entregue na v0.3.0 (tag `v0.3.0`, `ce84367`)
- **Base** [Descoberta financeira F0](../../docs/planejamento/v0.3.0/descoberta/financeiro/recorte.md), [Spec 008 — Núcleo monetário](../008-nucleo-monetario/spec.md) e [Constituição v0.6.0](../../.specify/memory/constitution.md).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Formatar e interpretar valores monetários em pt-BR, contábil e SPED com determinismo entre JDK 8 e JDK 21 (Priority: P1)

Como desenvolvedor de aplicações fiscais, contábeis ou financeiras em Java e Kotlin, quero formatar e ler de forma estrita valores de `Dinheiro` (`Real`, `Dolar`, `Euro`, `QuantiaMonetaria`) nos perfis `PT_BR` (`"R$ 1.234,56"` com espaço ASCII `0x20`), `CONTABIL_PT_BR` (`"(R$ 1.234,56)"`), `NUMERO_PT_BR` (`"1.234,56"`), `SPED` (`"1234,56"`, sem separador de milhar) e `DECIMAL_PONTO` (`"1234.56"`), por meio dos contratos públicos injetáveis `ApresentacaoMonetaria` e `LeitorMonetario`, obtendo saída idêntica byte a byte entre JDK 8 e JDK 21.

**Why this priority**: Elimina divergências de `NBSP` (`U+00A0`) entre JDK 8 e JDK 21 e substitui serializadores duplicados em leiautes fiscais e relatórios contábeis.

**Independent Test**: Exercitar formatação e interpretação estrita por moldura exata em `Real`, `Dolar`, `Euro`, `JPY/0`, `KWD/3` e símbolos customizados com dígitos/parênteses/hífens até `38` dígitos significativos em JDK 8 e JDK 21.

**Acceptance Scenarios**:

1. **Given** `Real.de("1234.56")` e `Real.de("-1234.56")`, **When** formatados em `PT_BR`, `CONTABIL_PT_BR`, `NUMERO_PT_BR`, `SPED` e `DECIMAL_PONTO` em JDK 8 e JDK 21, **Then** produzem exatamente `"R$ 1.234,56"` / `"-R$ 1.234,56"`, `"R$ 1.234,56"` / `"(R$ 1.234,56)"`, `"1.234,56"` / `"-1.234,56"`, `"1234,56"` / rejeição de `IllegalArgumentException` (o perfil `SPED` não admite sinal, `F-22`) e `"1234.56"` / `"-1234.56"`, sempre com espaço ASCII `0x20` (e `"R$ -1.234,56"` quando configurado `SINAL_APOS_O_SIMBOLO`).
2. **Given** moedas com `0` casas (`JPY 1234`), `3` casas (`KWD 1234.567`), símbolos customizados especiais (`"R1"`, `"(X)"`, `"X-"`) ou valores de até `38` dígitos significativos, **When** formatados e lidos pelo mesmo `FormatadorMonetario`, **Then** `lerMoeda(formatar(v), v.getMoeda()).equals(v)` vale para todos os casos usando o símbolo canônico da moeda (`normalizarMoedaCanonica`).
3. **Given** textos não canônicos — incluindo zero negativo (`"-R$ 0,00"`, `"(R$ 0,00)"`, `"-0,00"`), sinal `'+'`, zeros à esquerda supérfluos (`"R$ 01,00"`, `"000.123,45"`), espaço `U+00A0` (`NBSP`), espaços nas bordas, dígitos fora de ASCII `'0'..'9'`, agrupamento de milhar irregular (`"R$ 1.23,45"`), casas decimais faltantes/excedentes (`"R$ 10,5"`, `"R$ 10"`), comprimento `> 128` caracteres ou `> 38` dígitos significativos —, **When** submetidos a `lerMoeda`/`lerReais`, **Then** falham com `IllegalArgumentException` sem ecoar a entrada na mensagem (`V.4`).

---

### User Story 2 - Gerar e ler campos posicionais inteiros em unidades mínimas (CNAB / mainframe) (Priority: P1)

Como desenvolvedor de integrações bancárias (CNAB 240/400, cobrança, folha e arrecadação), quero converter valores monetários não negativos (até `38` dígitos significativos) em campos numéricos de largura fixa (`1..64`) preenchidos com `'0'` à esquerda nas unidades mínimas implícitas da moeda (`moeda.getCasasDecimais()`) e ler esses campos de volta com conferência obrigatória de largura.

**Why this priority**: Previne erros de coluna, estouro de `long` acima de 19 dígitos e perda de escala em arquivos posicionais.

**Independent Test**: Testar `FormatadorPosicionalMonetario` (que implementa `ApresentacaoMonetaria` e `LeitorMonetario`) com `0`, `19` noves, `38` noves, `39` dígitos significativos (rejeitado com `IllegalArgumentException`), valores negativos e campos malformados.

**Acceptance Scenarios**:

1. **Given** `FormatadorPosicionalMonetario.deLargura(15)` e `Real.de("1234.56")` (ou `deLargura(64)` com `38` noves), **When** formatado via `BigInteger` e lido de volta, **Then** reconstrói o `Dinheiro` idêntico sem usar `longValueExact()`.
2. **Given** um valor negativo (`Real.de("-0.01")`), montante com mais dígitos que `largura`, campo com `length != largura`, caracteres fora de `'0'..'9'` ou valor com `>= 39` dígitos significativos em largura `64`, **When** processado, **Then** lança `IllegalArgumentException` sem ecoar a entrada (`V.4`).

---

### User Story 3 - Escrever valores monetários por extenso em português brasileiro (Priority: P1)

Como desenvolvedor de recibos, contratos, cheques e relatórios contábeis, quero converter valores monetários (`Real`, `Dolar`, `Euro` e moedas registradas pelo consumidor) para sua grafia cardinal por extenso em português brasileiro minúsculo, com regras explícitas intra-grupo e entre classes até quadrilhões (`999_999_999_999_999_999`).

**Why this priority**: Substitui dezenas de implementações locais divergentes por uma estratégia imutável, auditável e extensível a outras moedas.

**Independent Test**: Exercitar `ExtensoMonetario` de `0` a `999 quadrilhões` (com `,99` sem estouro de `long`), validando intra-grupo, conjunção `"e"` entre classes, preposição `"de"`, concordância de gênero/número, chave `(codigo, casasDecimais)` e opções explícitas para negativos e sufixo `"de <moeda>"` em centavos isolados.

**Acceptance Scenarios**:

1. **Given** valores em `Real` (`0.00`, `0.01`, `0.50`, `1.00`, `1.01`, `100.00`, `101.00`, `1000.00`, `1200.00`, `1234.56`, `1000000.00`, `1000000.01`, `1000100.00`, `1000150.00`, `1001000.00`, `2500000.00`), **When** formatados por `ExtensoMonetario.PADRAO`, **Then** produzem `"zero reais"`, `"um centavo"`, `"cinquenta centavos"`, `"um real"`, `"um real e um centavo"`, `"cem reais"`, `"cento e um reais"`, `"mil reais"`, `"mil e duzentos reais"`, `"mil duzentos e trinta e quatro reais e cinquenta e seis centavos"`, `"um milhão de reais"`, `"um milhão de reais e um centavo"`, `"um milhão e cem reais"`, `"um milhão cento e cinquenta reais"`, `"um milhão e mil reais"` e `"dois milhões e quinhentos mil reais"`.
2. **Given** `ExtensoMonetario.PADRAO` (rejeita negativos e subunidade isolada sem sufixo), `ExtensoMonetario.COM_SINAL_MENOS` e a opção `SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR`, **When** aplicados a `Real.de("-15.00")` e `Real.de("0.50")`, **Then** `PADRAO` rejeita `"-15.00"` com `IllegalArgumentException`, `COM_SINAL_MENOS` gera `"menos quinze reais"` e a opção de recibo gera `"cinquenta centavos de real"`.
3. **Given** moedas registradas por `(codigo, casasDecimais)` via `VocabularioMoedaExtenso` (`GBP/2` feminina, `JPY/0` sem subunidade, `KWD/3` com `fils`), **When** formatadas, **Then** aplicam flexão feminina apenas em unidades e milhares (`"duzentas e uma mil libras esterlinas e dois pence"`, `"duzentos milhões de libras esterlinas"`), `"um milhão de ienes"` e `"um dinar kuwaitiano e duzentos e cinquenta fils"`.

---

### User Story 4 - Usar extensões Kotlin explícitas e consultar exemplos executáveis (Priority: P2)

Como desenvolvedor Kotlin ou visitante do repositório, quero extensões fluentes com paridade completa (`Real`, `Dolar`, `Euro`, `Dinheiro`, `LeitorMonetario` e posicional com `largura` obrigatória) sob `-Xexplicit-api=strict` e suítes didáticas em `brasil4j-exemplos`.

**Why this priority**: Mantém paridade idiomática Java/Kotlin e exemplos executáveis verificados em CI.

**Independent Test**: Executar suítes Kotlin, `*JarIT`, `ArchitectureTest`, exemplos e mutação PIT em JDK 8 e JDK 21.

**Acceptance Scenarios**:

1. **Given** chamadas Kotlin de formatação, leitura por `LeitorMonetario`, leitura posicional com `largura` obrigatória e valor por extenso, **When** executadas em JDK 8 e JDK 21, **Then** delegam integralmente ao núcleo Java com resultados idênticos.

---

### Edge Cases

- `"-R$ 0,00"`, `"(R$ 0,00)"`, `"-0,00"` e `"+10,00"`: **sempre rejeitados** na leitura estrita com `IllegalArgumentException` (`formatar(ZERO)` nunca produz sinal negativo ou parênteses).
- `Moeda.iso("BRL", 3)` sem vocabulário registrado para `("BRL", 3)`: falha com `IllegalArgumentException` (não reutiliza indevidamente o vocabulário de `("BRL", 2)`).
- Parte inteira `>= 10^18` em `ExtensoMonetario` ou valor com `> 38` dígitos significativos em `FormatadorMonetario`/`FormatadorPosicionalMonetario`: falha com `IllegalArgumentException` (nunca `ArithmeticException`), sem ecoar a entrada na mensagem (`V.4`).
- Combinações degeneradas em `FormatadorMonetario.Builder`: separador de milhar igual ao decimal, ou `SINAL_APOS_O_SIMBOLO` combinado com `ExibicaoSimboloMonetario.NENHUM`, falham em `build()` com `IllegalArgumentException`.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: A biblioteca DEVE expor os contratos públicos `@FunctionalInterface ApresentacaoMonetaria` (`String formatar(Dinheiro valor)`) e `@FunctionalInterface LeitorMonetario` (`Dinheiro lerMoeda(String texto, Moeda moeda, MetodoArredondamento arredondamento)` com atalhos `default` `lerMoeda`, `lerReais`, `lerDolares`, `lerEuros`), documentando que implementações com domínio restrito lançam `IllegalArgumentException` sem ecoar entradas/saídas na mensagem (`V.4`, `VI.3`).
- **FR-002**: `FormatadorMonetario` (implementando `ApresentacaoMonetaria` e `LeitorMonetario`) DEVE ser imutável, *thread-safe* e 100% determinístico entre JDK 8 e JDK 21 sobre `BigInteger` (sem `DecimalFormat`, `String.format`, `Character.isDigit` ou `Locale` implícito), oferecendo `PT_BR`, `CONTABIL_PT_BR`, `NUMERO_PT_BR`, `SPED`, `DECIMAL_PONTO` e `Builder` (padrões iguais a `PT_BR`; rejeitando separadores idênticos ou `SINAL_APOS_O_SIMBOLO` + `NENHUM`). Em `SINAL_APOS_O_SIMBOLO`, o prefixo negativo é `simboloOuCodigo + " -"`.
- **FR-003**: A leitura e a formatação em `FormatadorMonetario` DEVEM operar por moldura exata sobre o símbolo da moeda canônica (`normalizarMoedaCanonica`), rejeitando em `SIMBOLO_COM_ESPACO` símbolos que contenham espaços nas bordas ou espaços Unicode não ASCII de uma lista explícita no código (como `U+00A0` `NBSP`; sem `Character.getType`, para manter a paridade entre JDK 8 e JDK 21), e rejeitando na leitura entradas `> 128` caracteres, `NBSP` (`U+00A0`), espaços nas bordas, `'+'`, zeros à esquerda supérfluos, zero negativo, dígitos não ASCII, agrupamento de milhar fora de `\d{1,3}(sep\d{3})*`, casas decimais diferentes de `moeda.getCasasDecimais()` ou `> 38` dígitos significativos.
- **FR-003a**: O perfil `FormatadorMonetario.SPED` NÃO admite sinal (regra geral de preenchimento de campos numéricos com casas decimais do Guia Prático da EFD-ICMS/IPI, `F-22`): `formatar` DEVE rejeitar valores negativos e `lerMoeda` DEVE rejeitar `'-'`, `'+'` e parênteses, sempre com `IllegalArgumentException` de mensagem estática. O sinal algébrico permanece disponível em `NUMERO_PT_BR`, `DECIMAL_PONTO` e no `Builder` (um formatador do `Builder` nunca é igual a `SPED`).
- **FR-004**: `FormatadorPosicionalMonetario` (implementando `ApresentacaoMonetaria` e `LeitorMonetario`) DEVE formatar e ler campos inteiros sem sinal de largura `1..64` sobre `BigInteger` usando `moeda.getCasasDecimais()` casas implícitas, rejeitando negativos, estouro de `largura`, `campo.length() != largura`, caracteres fora de `'0'..'9'` ou `> 38` dígitos significativos com `IllegalArgumentException`.
- **FR-005**: `ExtensoMonetario` (implementando `ApresentacaoMonetaria`) DEVE suportar parte inteira em `0..999_999_999_999_999_999` (extraída por `BigInteger.divideAndRemainder(10^casas)` sem estouro de `long`) e `casasDecimais` em `0..3`, aplicando:
  - singular se e somente se o número da unidade (ou subunidade) for exatamente `1` (logo `0` produz `"zero reais"`, `"zero dólares"`, `"zero euros"`, `"zero ienes"`; convenção da biblioteca, `F-23`, pois ocorrem tanto `"zero real"` quanto `"zero reais"`);
  - grafia `"quadrilhão"/"quadrilhões"` na classe $10^{15}$, omissão de `"um"` antes de `"mil"`, `"cem"` se e somente se o grupo de 3 dígitos valer exatamente `100` (em qualquer classe) e `"cento"` para `101..199`;
  - dentro de cada grupo de 3 dígitos, conjunção `" e "` entre centena, dezena (`20..90`) e unidade (`1..9`), formas próprias para `10..19`;
  - entre grupos não nulos da parte inteira, separação por espaço simples `" "` sem vírgulas, exceto entre o penúltimo e o último grupo não nulo quando este último grupo valer `< 100` ou múltiplo exato de `100` (`100..900`), caso em que se usa `" e "`;
  - preposição `" de "` antes do nome da moeda se e somente se `inteiro >= 1_000_000` e `inteiro % 1_000_000 == 0`;
  - `ModoNegativoExtenso` (`REJEITAR` em `PADRAO`, `PREFIXO_MENOS` em `COM_SINAL_MENOS`) e `SufixoSubunidadeIsolada` (`NENHUM` por padrão → `"cinquenta centavos"`, `DE_UNIDADE_SINGULAR` opcional → `"cinquenta centavos de real"`).
- **FR-006**: `ExtensoMonetario` DEVE indexar `VocabularioMoedaExtenso` pelo par canônico `(codigo, casasDecimais)`, pré-carregando `("BRL", 2)` (`real/reais`, `centavo/centavos`), `("USD", 2)` (`dólar/dólares`, `centavo/centavos`) e `("EUR", 2)` (`euro/euros`, `centavo/centavos`), permitindo sobrescrita/adição via `comVocabulario(Moeda, VocabularioMoedaExtenso)` com validação imediata da presença de subunidade contra `moeda.getCasasDecimais()` (`0` vs `1..3`) e flexão `FEMININO` restrita aos grupos de unidades e milhares.
- **FR-007**: `brasil4j-kotlin` DEVE expor extensões com paridade completa (`formatar`, `formatarPtBr`, `formatarContabilPtBr`, `formatarSped`, `formatarPosicional`, `porExtenso`, `lerReais/lerDolares/lerEuros/lerMoeda` sobre `LeitorMonetario` e `lerReaisPosicional/lerDolaresPosicional/lerEurosPosicional/lerMoedaPosicional` com `largura: Int` obrigatória) em `-Xexplicit-api=strict`, com suítes de exemplos em `brasil4j-exemplos` e registro de `F-22` e `F-23` em `docs/fontes.md`.

### Key Entities

- **`ApresentacaoMonetaria` / `LeitorMonetario`**: Contratos funcionais públicos de formatação e interpretação estrita (`VI.3`).
- **`FormatadorMonetario` + 4 enums + `Builder`**: Apresentação e leitura por moldura exata.
- **`FormatadorPosicionalMonetario`**: Apresentação e leitura posicional inteira de largura fixa sobre `BigInteger`.
- **`ExtensoMonetario` / `VocabularioMoedaExtenso` / `GeneroGramatical` / `ModoNegativoExtenso` / `SufixoSubunidadeIsolada`**: Motor gramatical de escrita monetária por extenso.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% dos vetores em `FormatadorMonetario` e `FormatadorPosicionalMonetario` (incluindo `19` e `38` noves, `0` e `3` casas e símbolos com dígitos/parênteses/hífens) são idênticos byte a byte em JDK 8 e JDK 21 e satisfazem `lerMoeda(formatar(v), v.getMoeda()).equals(v)`.
- **SC-002**: 100% dos vetores gramaticais de `ExtensoMonetario` (de `0` a `999_999_999_999_999_999,99`, moedas masculinas/femininas e `0..3` casas) produzem a grafia especificada.
- **SC-003**: `clean verify` em JDK 8 e JDK 21, `ArchitectureTest`, `japicmp` contra `v0.2.0` e teste de mutação PIT (`>= 89%` conforme `brasil4j-core/pom.xml`) aprovam integralmente.

## Assumptions

- Em registros SPED que exigem valor absoluto acompanhado de campo separado `IND_DC` (`D`/`C`), o consumidor invoca `FormatadorMonetario.SPED.formatar(valor.abs())`; o perfil `SPED` rejeita o sinal na formatação e na leitura. Registros que realmente admitam sinal algébrico usam `NUMERO_PT_BR`, `DECIMAL_PONTO` ou um `Builder`.
- `FormatadorPosicionalMonetario` guarda só a largura: a escala vem da moeda do valor ou da leitura. O chamador confere largura e escala contra o leiaute (por exemplo, CNAB 240 campo 20.3A: 15 posições, 2 casas); uma quantia com 3 casas cabe na mesma largura e seria lida 10 vezes maior com 2 casas.
- Capitalização estilística (CAIXA ALTA, Inicial Maiúscula ou preenchimento de cheque com asteriscos) pertence ao consumidor.
