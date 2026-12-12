# Feature Specification: Conformidade de contratos antes da v0.3.0

- **Identificador da spec** `015-conformidade-pre-release`
- **Criada em** 2026-11-28
- **Status** Especificada, com decisões do mantenedor aplicadas (2026-11-29); aguardando análise e implementação
- **Base** [Spec 008](../008-nucleo-monetario/spec.md), [Spec 011](../011-calculadora-percentual-faixas/spec.md), [Spec 012](../012-formatacao-extenso-monetario/spec.md), [Spec 014](../014-ctps-historica/spec.md), [Constituição v0.6.0](../../.specify/memory/constitution.md) e a auditoria de arquitetura e design anterior à tag `v0.3.0`.

## Contexto e decisões vinculantes do mantenedor

A auditoria encontrou lacunas de arquitetura e de design em `io.github.brasil4j.financas` (nunca publicado, livre para mudar) e dois pontos aditivos em `io.github.brasil4j.geografia` (publicado em `v0.1.0` e `v0.2.0`, somente mudanças aditivas). Decisões do mantenedor, tratadas como requisitos:

1. **Escopo** = bloqueadores + contratos + extensibilidade.
2. **Nulos em `financas`** = `NullPointerException` por `Objects.requireNonNull` com mensagem estática em PT-BR (`JA-5`); `IllegalArgumentException` para os demais argumentos inválidos (`JA-6`).
3. **Todo limite ou política é um padrão seguro substituível pelo consumidor** quando for política (`DQ-16`, `DQ-8`); invariantes de representação ficam fixas e documentadas como constantes públicas.
4. **Determinismo JDK 8/21 não pode reduzir a personalização do consumidor**: a validação de símbolo passa a ser um repertório amplo, explícito e documentado como padrão, mais uma regra injetável.
5. **Fora de escopo (0.4.0)**: base package-private genérica para `Real`/`Dolar`/`Euro`/`QuantiaMonetaria`, `tentarLer`/`*OrNull`, divisão de `Financas.kt`, `CodigoMunicipio.tryParse`.

## Clarifications

### Session 2026-11-29 (decisões vinculantes do mantenedor)

- **Q1 · `ABNT_NBR_5891`** → mantém o identificador; o Javadoc passa a dizer "desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14)"; sem renomeação.
- **Q2 · `RegraDominio<T>`** → adota o contrato da Spec 013 sem alteração: `Optional<String> verificar(T)` (vazio = aceito; presente = mensagem estática que quem aplica lança como `IllegalArgumentException`), `de(Predicate, String)`, `aceitarTudo()` e `e(...)` (primeira rejeição vence). Usada para o símbolo da `Moeda` e para as políticas de itens e de faixas.
- **Q3 · Igualdade de `Moeda`** → a igualdade padrão da biblioteca **inclui o símbolo** (`MoedaPadrao`: código, casas, símbolo). A interface `Moeda` documenta que a igualdade é definida pela implementação. A compatibilidade aritmética continua por `(código, casas)` (`Moeda.mesmaMoeda`), de modo que `"R$"` e `"BRL"` com o mesmo código e casas permanecem compatíveis em soma, subtração e comparação.
- **Q4 · Limites** → classificação INV/DER/POL aceita como proposta (`research.md` R6).

### Session 2026-11-29 · revisão independente do plano

O plano foi revisado por outro modelo (`research.md`, "Revisão independente do plano (Codex)"). Decisões de desenho resultantes: (a) `ConversaoMonetaria` recebe a moeda de destino; (b) `CriterioResiduo` recebe só itens elegíveis; (c) a faixa aberta não conta para o limite de faixas e a regra vê a quantidade proposta; (d) retorno nulo de callback continua `IllegalArgumentException`; (e) a ficha de DDD é `F-24` (a Spec 013 será renumerada para `F-25`/`F-26` depois).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Resultados idênticos entre JDK 8 e JDK 21 para moedas e símbolos (Priority: P1)

Como desenvolvedor que roda a mesma aplicação em JDK 8 e JDK 21, quero que construir uma `Moeda` a partir de `java.util.Currency` e validar o símbolo da moeda produza o mesmo resultado nos dois JDKs, sem depender de dados de locale nem de versão do Unicode do JDK, e quero poder substituir a regra de símbolo sem editar a biblioteca.

**Why this priority**: `Moeda.fromJdkCurrency` lê `Currency.getSymbol(Locale.ROOT)` (`Moeda.java:83-88`), que depende dos dados do JDK (a auditoria reporta `"US$"` no JDK 21 e `"USD"` no JDK 8). `ValidacaoMoeda` decide por `Character.getType`/`UNASSIGNED` (`ValidacaoMoeda.java:153-160`), que muda com a versão do Unicode do JDK. Isso viola o determinismo prometido pela Spec 012 e é um bloqueador de release.

**Independent Test**: Executar a mesma suíte de vetores fixos (`MoedaDeterminismoTest`) em JDK 8 e JDK 21 e comparar byte a byte; provar com `RegraDominio<String>` de consumidor que um símbolo fora do repertório padrão é aceito.

**Acceptance Scenarios**:

1. **Given** `Currency.getInstance("USD")` e `2` casas, **When** `Moeda.deJdk(...)` roda em JDK 8 e em JDK 21, **Then** devolve `Moeda.USD` (símbolo `"US$"`) nos dois; para `JPY/0` e `KWD/3` o símbolo é o código (`"JPY"`, `"KWD"`); o texto não depende de `Locale` nem de dados do JDK.
2. **Given** símbolos `"R$"`, `"US$"`, `"€"`, `"₺"`, `"₿"`, `"元"`, `"kr."` e `"﷼"`, **When** validados pelo repertório padrão, **Then** são aceitos nos dois JDKs; **Given** controle (`U+0000`), formatação invisível (`U+200B`, `U+202E`, `U+FEFF`), separadores de linha (`U+2028`), substitutos isolados e ponto de código privado, **When** validados, **Then** `IllegalArgumentException` com mensagem estática nos dois JDKs.
3. **Given** uma `RegraDominio<String>` do consumidor que aceita emoji (por exemplo `RegraDominio.aceitarTudo()`), **When** `Moeda.de("XCN", 2, "🪙", regra)`, **Then** a moeda é criada e circula por `Dinheiro`, `FormatadorMonetario` e `ExtensoMonetario` como qualquer outra; **Given** símbolo vazio, com mais de `16` unidades UTF-16 ou com substituto isolado, **When** qualquer regra (padrão ou do consumidor) é usada, **Then** a invariante de representação rejeita antes da regra; **Given** uma regra que devolve `Optional.of("mensagem")`, **Then** `IllegalArgumentException` com exatamente essa mensagem.

---

### User Story 2 - Diagnósticos estáticos e política de nulos uniforme (Priority: P1)

Como mantenedor responsável por `V.4` e por `JA-5`/`JA-6`, quero que nenhuma mensagem de exceção de `financas` reproduza código de moeda, símbolo, valor ou inteiro fornecido, e que todo argumento de referência nulo falhe com `NullPointerException` de mensagem estática, deixando `IllegalArgumentException` para argumentos inválidos.

**Why this priority**: As mensagens em `Dinheiro.java:484`, `TaxaCambio.java:212` e `:237`, `TabelaProgressiva.java:221` e `:307`, `QuantiaMonetaria.java:25` e `ApuracaoProgressiva.java:114` ecoam dados do chamador. Cerca de 47 pontos lançam `IllegalArgumentException` para nulo (lista em `research.md`, R2), contra a política `JA-5`.

**Independent Test**: `EcoDiagnosticoTest` provoca cada ponto com valores sentinela e confere que a mensagem exata é estática e não contém a sentinela; `PoliticaNuloTest` percorre os métodos públicos de `financas` com `null` em cada parâmetro de referência e espera `NullPointerException` exata.

**Acceptance Scenarios**:

1. **Given** moedas não canônicas distintas (por exemplo `XAA/2` e `XBB/3`, para que a normalização canônica não esconda o ramo) e `Real.de("1").somarMesmaMoeda(Dolar.de("1"))`, **When** a operação falha em cada local de `research.md` R2 (soma entre moedas distintas, câmbio com origem divergente, par de taxa não correspondente, base e limite de tabela de outra moeda, moeda canônica reservada em `QuantiaMonetaria`), **Then** a mensagem é exatamente a mensagem estática específica daquele local (tabela de `contracts/api.md` §5), sem código de moeda, símbolo, valor ou inteiro do chamador.
2. **Given** `ApuracaoProgressiva.getAliquotaEfetiva(19, m)`, **When** rejeitada, **Then** a mensagem é estática e não contém `19`.
3. **Given** `Dinheiro.de((String) null, Moeda.BRL)`, `Percentual.somar(null)`, `taxa.converter(null)`, `Real.compareTo(null)`, `Moeda.deIso(null, 2)`, `FormatadorMonetario.PT_BR.lerMoeda(null, Moeda.BRL, m)` e `Moeda.deJdk(null, 2)`, **When** chamados, **Then** lançam `NullPointerException` exata com mensagem estática (nulo nunca vira `IllegalArgumentException`, nem mesmo em texto de leitura ou código ISO); **Given** `Moeda.mesmaMoeda(null, x)`, **Then** devolve `false` (nulo aceito e documentado); **Given** um `CalculoFinanceiro`, um `MetodoArredondamento`, uma `ConversaoMonetaria` ou um `CriterioResiduo` de consumidor que **devolve** `null`, **Then** `IllegalArgumentException` estática (retorno nulo de callback não é argumento nulo).
4. **Given** o adaptador Kotlin, **When** Java passa `null` por interoperabilidade, **Then** o resultado é o mesmo `NullPointerException` do núcleo.

---

### User Story 3 - Fechar assinaturas públicas enquanto `financas` é livre (Priority: P1)

Como mantenedor, quero fechar antes da `v0.3.0` as assinaturas que ficariam presas pela compatibilidade: getters que devolvem `null`, booleano de modo, nomes em inglês misturados ao PT-BR, parâmetros padrão em Kotlin e a gramática de leitura embutida no formatador.

**Why this priority**: Depois da `v0.3.0` qualquer correção abaixo é incompatível (`JA-9`, `KA-6`). Fechar agora custa só migração interna.

**Independent Test**: Compilar o conjunto de testes e `brasil4j-exemplos` migrados; `japicmp` não reporta nada para `financas` (ausente em `v0.2.0`); `FormatadorMonetarioCaracterizacaoTest` congela as saídas antes e depois da extração.

**Acceptance Scenarios**:

1. **Given** um `VocabularioMoedaExtenso.semSubunidade(...)`, **When** `getSubunidadeSingular()` é chamado, **Then** devolve `Optional.empty()` (nunca `null`); com `comSubunidade(...)` devolve `Optional.of(...)`.
2. **Given** `FormatadorMonetario.builder().formatoNegativo(FormatoNegativoMonetario.REJEITADO)` com `ExibicaoSimboloMonetario.NENHUM`, `AgrupamentoMilharMonetario.NENHUM` e `SeparadorDecimalMonetario.VIRGULA`, **When** `build()`, **Then** o resultado é igual a `FormatadorMonetario.SPED`; formatar negativo ou ler texto com sinal ou parênteses falha como hoje (`IllegalArgumentException` estática).
3. **Given** a tabela de renomeações de `contracts/api.md`, **When** todo o repositório é compilado, **Then** `Moeda.de`/`deIso`/`deJdk`/`MetodoArredondamento.deModoJdk` substituem `of`/`iso`/`fromJdkCurrency`/`fromRoundingMode` e nenhuma **fábrica** pública de `financas` fica em inglês (a convenção `deX` vale para fábricas; `builder`, `isZero` e similares permanecem).
4. **Given** as funções Kotlin que hoje usam parâmetros padrão, **When** chamadas sem o parâmetro opcional, **Then** resolvem para sobrecargas explícitas (sem argumento padrão em API pública, `KA-6`).
5. **Given** o `FormatadorMonetario` com a gramática de leitura extraída para tipo package-private, **When** a suíte da Spec 012 roda, **Then** todos os vetores mantêm saída e exceções idênticas.

---

### User Story 4 - Pontos de extensão e limites substituíveis (Priority: P1)

Como consumidor com regra própria de câmbio, de resíduo de rateio ou com volumes acima dos limites padrão, quero implementar um contrato público pequeno ou ajustar o limite, em vez de editar a biblioteca, e quero saber quais limites são invariantes de representação.

**Why this priority**: A biblioteca hoje fecha câmbio em `TaxaCambio` (`Dinheiro.java:451-468`), resíduo em `PoliticaResiduo` (enum, ramificação em `AritmeticaMonetaria.java:384`) e limites constantes (`10_000` itens, `999` faixas). `VI.3` e `DQ-8`/`DQ-16` exigem extensão sem edição.

**Independent Test**: Contratos abstratos `ConversaoMonetariaContractTest` e `CriterioResiduoContractTest` estendidos pela implementação da biblioteca e por uma implementação estilo consumidor; teste de limite em `N` e `N+1` para cada política injetável.

**Acceptance Scenarios**:

1. **Given** uma `ConversaoMonetaria` do consumidor (taxa com *spread* por lambda, `(valor, destino, arredondamento) -> ...`), **When** `real.converter(conversao, Moeda.USD)`, **Then** o núcleo valida genericamente que o resultado não é nulo e é da moeda `destino` (compatibilidade por código e casas) e devolve o resultado com o arredondamento solicitado retido; a estratégia é dona da validação do par (origem do valor e destino suportado); `TaxaCambio` implementa a mesma interface (valida origem e destino da taxa) e `real.converter(taxa)` continua válido.
2. **Given** um `CriterioResiduo` do consumidor, **When** `real.ratear(3, criterio)`, `real.alocar(pesos, criterio)` ou `tabela.apurar(base, NO_TOTAL, arredondamento, criterio)`, **Then** o critério recebe apenas os itens elegíveis (resto fracionário positivo: nunca um peso zero nem uma faixa de valor exato zero), devolve índices relativos a eles, e a soma das partes é exatamente o total com cada item recebendo no máximo uma unidade extra; índices repetidos, fora de faixa, em quantidade errada ou retorno nulo falham com `IllegalArgumentException` estática; `PoliticaResiduo` implementa `CriterioResiduo` (maiores restos, desempate por posição) e reproduz bit a bit o comportamento atual; um critério de consumidor pode escolher livremente entre os elegíveis, sem a garantia de maiores restos; `criterio == null` lança `NullPointerException` também com `POR_FAIXA`.
3. **Given** `ratear(20_000, criterio, RegraDominio.de(n -> n <= 25_000, "Parcelas acima do limite do consumidor."))` e `TabelaProgressiva.emReais().regraFaixas(RegraDominio.de(n -> n <= 1_500, "Faixas acima do limite do consumidor."))`, **When** executados, **Then** são aceitos; `ratear(10_001, criterio)` sem regra explícita falha como hoje (`LimitesMonetarios.REGRA_ITENS_DISTRIBUICAO_PADRAO`); uma regra que aceite mais que o teto absoluto `1.000.000` ainda é rejeitada pelo núcleo; a mensagem da regra do consumidor é a da exceção.
4. **Given** a classificação de limites do `research.md` (R6), **When** um limite é invariante de representação (`INV`: precisão `38`, casas `0..18`, código `16`, símbolo `16`, nome em extenso `48`, escala de `Percentual` `40`), **Then** existe constante pública em `LimitesMonetarios` com Javadoc e custo da mudança e nenhum caminho do consumidor altera o valor; os limites **derivados** (`DER`: texto decimal `64`, intermediários `180`, `MathContext` `90`, leitura `128`, largura posicional `64`) ficam documentados em Javadoc sem constante pública, e o alcance do extenso (`999` quatrilhões) é invariante gramatical documentada em `ExtensoMonetario`.
5. **Given** `AritmeticaMonetaria`, **When** inspecionada, **Then** a ramificação `instanceof ModoArredondamentoPadrao` ocorre uma vez para escalar e uma vez para dividir, e a restrição de política customizada (devolver `FLOOR` ou `CEILING` vizinho, escala exata, resultado até `38` dígitos) está no Javadoc de `MetodoArredondamento`.

---

### User Story 5 - Testes de contrato para as interfaces públicas (Priority: P2)

Como mantenedor sob `TQ-3`/`DQ-9`, quero testes abstratos reutilizáveis para `Moeda`, `MetodoArredondamento`, `ConversaoMonetaria` e `CriterioResiduo`, estendidos pela implementação da biblioteca e por uma implementação estilo consumidor, e a igualdade de `Moeda` documentada.

**Independent Test**: Cada contrato tem duas subclasses concretas; mutar a implementação da biblioteca (por exemplo remover a validação de vizinho) derruba o contrato.

**Acceptance Scenarios**:

1. **Given** `MoedaContractTest`, **When** estendido por `MoedaPadraoContractTest` e `MoedaConsumidorContractTest`, **Then** verifica código, casas, símbolo, a igualdade da própria implementação (reflexiva, simétrica, `hashCode` consistente; a biblioteca compara código, casas e símbolo; o consumidor pode definir outra noção), a compatibilidade aritmética por `(codigo, casasDecimais)` via `Moeda.mesmaMoeda` (símbolos diferentes com mesmo código e casas são compatíveis; casas diferentes não) e a captura do instantâneo por `Dinheiro` (soma entre `"R$"` e `"BRL"` do mesmo código e casas funciona).
2. **Given** `MetodoArredondamentoContractTest`, **When** estendido pela biblioteca (`ABNT_NBR_5891`, `FINANCEIRO`, ...) e por uma política de consumidor, **Then** verifica escala igual a `casasDecimais`, vizinho `FLOOR`/`CEILING`, zero normalizado, determinismo e rejeição de `null`.
3. **Given** `ConversaoMonetariaContractTest`, **When** estendido por `TaxaCambio` e por um consumidor (lambda), **Then** verifica moeda e escala do resultado, política de arredondamento retida, rejeição de `null` (`NullPointerException`), de destino divergente e de origem não suportada (`IllegalArgumentException`).

---

### User Story 6 - Proveniência e governança sem afirmações indevidas (Priority: P2)

Como mantenedor responsável por `V.2` e `V.5`, quero que o Javadoc e `docs/fontes.md` não chamem de norma ou de validado o que é convenção técnica ou verificação de formato, e que as fichas de geografia separem IBGE de DDD.

**Independent Test**: Revisão contra `V.5` (nenhum "norma"/"oficial"/"validada" sem fonte confirmada) e busca textual (`grep`) do Javadoc de `MetodoArredondamento.ABNT_NBR_5891` e de `Moeda` registrada em T059 (teste que lê código-fonte violaria `TQ-11`).

**Acceptance Scenarios**:

1. **Given** `MetodoArredondamento.ABNT_NBR_5891`, **When** lido o Javadoc, **Then** diz "desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14)", sem afirmar certificação de conformidade nem chamar a regra de oficial; o identificador não muda; `docs/planejamento/v0.3.0/descoberta/financeiro/recorte.md:25` (que classifica a NBR como `OFICIAL`/`NORMA_TECNICA`) e `F-14` são revisados no mesmo sentido.
2. **Given** `Moeda.deIso`, **When** lido o Javadoc, **Then** diz "formato ISO 4217" (três letras ASCII maiúsculas) e não "validada"; `F-13` registra edição/emenda e escopo (formato e casas dos vetores).
3. **Given** `docs/fontes.md`, **When** lido, **Then** `F-08` e `F-09` cobrem só IBGE (códigos, nomes, siglas, capitais, BC250 2023, com edição e escopo) e os DDDs ficam em ficha própria `F-24` sem alegação normativa, com o escopo "relação UF→DDD, não partição" (o `61` consta em GO e DF).
4. **Given** `specs/008-nucleo-monetario/plan.md`, **When** lido, **Then** contém o adendo retroativo do Design Quality Gate com achados e a Spec que os fecha.

---

### User Story 7 - `Uf.fromSigla` aditivo e remoção de duplicação em CTPS (Priority: P2)

Como consumidor de `geografia`, quero obter uma `Uf` pela sigla exata sem duplicar o índice, e como mantenedor quero que `CtpsProfile` use esse método.

**Independent Test**: `UfTest` cobre `fromSigla`; `CtpsProfileTest`/`CtpsFacetsTest` passam sem alteração; `UfTurcoTest` roda `fromName` com `Locale` padrão turco.

**Acceptance Scenarios**:

1. **Given** `Uf.fromSigla("SP")`, **When** chamado, **Then** `Optional.of(Uf.SP)`; `"sp"`, `" SP"`, `"SP "`, `""`, `"XX"` e `null` devolvem `Optional.empty()` (exato, sem trim nem caixa).
2. **Given** `CtpsProfile`, **When** inspecionado, **Then** não há `UFS_BY_SIGLA`; mensagens, `Status` e campos afetados são idênticos aos testes existentes.
3. **Given** `Locale.setDefault(new Locale("tr", "TR"))`, **When** `Uf.fromName("Piauí")`, `("pará")`, `("SÃO PAULO")` e `("Rio de Janeiro")`, **Then** resolvem para a mesma `Uf` que com `Locale.ROOT` (o locale padrão é restaurado no `finally`).

---

### Edge Cases

- `Moeda.deJdk(Currency.getInstance("XXX"), 0)` e códigos ISO fora da lista conhecida: símbolo é o código (formato, não pertencimento à lista ISO).
- Regra de símbolo do consumidor que lança `RuntimeException`: a exceção propaga sem ser engolida nem reescrita.
- Regra de símbolo que aceita espaço nas bordas: `FormatadorMonetario` continua rejeitando bordas ambíguas (`exigirSimboloSemEspacoAmbiguo`), pois é invariante de apresentação.
- `ConversaoMonetaria` que devolve `null` ou moeda diferente de `destino`: `IllegalArgumentException` estática (o núcleo não confia no consumidor); resultado com política diferente da solicitada: o núcleo reaplica a política solicitada (`comArredondamento`).
- Peso zero ou faixa de valor exato zero: nunca elegível, nunca recebe resíduo, mesmo com critério de consumidor; `alocar` com `pesos.size()` acima do teto absoluto é rejeitado **antes** de `pesos.toArray()` (e o tamanho é conferido de novo depois da cópia).
- Regra de faixas: conta só as faixas limitadas (a faixa aberta não conta), recebe a quantidade **proposta** (após a nova faixa) e uma rejeição deixa o `Builder` inalterado e reutilizável.
- Retorno nulo de callback (`CalculoFinanceiro`, política de arredondamento): `IllegalArgumentException` estática; mensagens e exceções propagadas de callbacks seguem o contrato do consumidor.
- `CriterioResiduo` chamado com `unidades == 0`
- `ratear` com quantidade fora da regra de itens (padrão ou do consumidor) ou acima do teto absoluto `1.000.000`: `IllegalArgumentException` (mensagem da regra ou estática do teto).
- `Moeda` de consumidor com `getCodigo()` inválido: `Dinheiro` rejeita na captura do instantâneo; `Moeda.mesmaMoeda` devolve `false`.
- `FormatoNegativoMonetario.REJEITADO` com `ExibicaoSimboloMonetario` diferente de `NENHUM`: permitido (`"R$ 1.234,56"` sem sinal); a combinação com `SINAL_APOS_O_SIMBOLO` deixa de existir porque o valor do enum é único.
- Kotlin chamado com `null` por Java: `NullPointerException` do núcleo (intrínsecos do Kotlin geram `NullPointerException` em parâmetros não nulos em API pública).
- Duas `QuantiaMonetaria` com o mesmo código e casas e símbolos diferentes: somam e comparam; `Dinheiro.equals` é verdadeiro para o mesmo valor (noção `(código, casas)`), embora as `Moeda` sejam diferentes por `equals`.
- `Dinheiro.de("1", Moeda.de("BRL", 2, "X"))` normaliza para o `Real` canônico (símbolo `"R$"`); o símbolo personalizado só sobrevive em moedas não canônicas.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** `Moeda.deJdk(Currency, int)` MUST derivar o símbolo sem consultar dados de locale do JDK: a constante canônica para `BRL/2`, `USD/2`, `EUR/2` e o código nos demais casos; MUST lançar `NullPointerException` para `currency` nulo.
- **FR-002** O repertório padrão de símbolo MUST ser uma lista explícita de pontos de código (`data-model.md`, M2), documentada no Javadoc, sem `Character.getType`, e produzir o mesmo resultado em JDK 8 e 21.
- **FR-003** `RegraDominio<T>` MUST ser definida em `io.github.brasil4j.financas` com o contrato idêntico ao da Spec 013: `Optional<String> verificar(T valor)` (vazio = aceito; presente = mensagem estática lançada por quem aplica a regra como `IllegalArgumentException`), `static de(Predicate<? super T>, String)`, `static aceitarTudo()` e `default e(RegraDominio<? super T>)` (primeira rejeição vence); argumentos nulos MUST gerar `NullPointerException` com mensagem estática; sem dependência de outro pacote; a Spec 013 MUST construir sobre ela sem alteração.
- **FR-004** `Moeda.de(String, int, String, RegraDominio<String>)` MUST aplicar primeiro as invariantes de representação (comprimento `1..16`, UTF-16 bem formado) e depois a regra; a regra injetada substitui apenas o repertório padrão (`LimitesMonetarios.REGRA_SIMBOLO_PADRAO`, componível por `e`); uma rejeição vira `IllegalArgumentException` com a mensagem devolvida pela regra; exceções lançadas pela regra propagam.
- **FR-005** Nenhuma mensagem de exceção **gerada pelo núcleo** em `financas` MUST conter código de moeda, símbolo, valor, texto de entrada ou inteiro do chamador; os pontos de `research.md` R2 MUST passar a mensagens estáticas específicas por local. Mensagens e exceções que propagam de callbacks do consumidor (regra, critério, conversão, política, cálculo) seguem o contrato do consumidor e não são reescritas.
- **FR-006** Todo parâmetro de referência de método público de `financas` (inclusive texto de leitura, código ISO, símbolo, `compareTo`) MUST ser rejeitado com `NullPointerException` (`Objects.requireNonNull(x, "mensagem estática")`), exceto `Moeda.mesmaMoeda` e `equals`; elementos nulos dentro de `List<BigDecimal>` MUST gerar `NullPointerException`; elemento de tipo errado em lista Java bruta, divisor zero, alíquota negativa e largura inválida MUST continuar `IllegalArgumentException`.
- **FR-027** O retorno nulo de callback do consumidor (`CalculoFinanceiro.calcular`, `MetodoArredondamento.arredondar`, `ConversaoMonetaria.converter`, `CriterioResiduo.escolher`, `LeitorMonetario.lerMoeda`) MUST continuar `IllegalArgumentException` de mensagem estática, distinto de `NullPointerException` por argumento nulo.
- **FR-007** Argumentos inválidos não nulos MUST continuar a lançar `IllegalArgumentException`; configuração inválida de builder MUST continuar a lançar `IllegalStateException` onde já ocorre.
- **FR-008** `VocabularioMoedaExtenso.getSubunidadeSingular()`, `getSubunidadePlural()` e `getGeneroSubunidade()` MUST devolver `Optional`; `temSubunidade()` permanece.
- **FR-009** `FormatoNegativoMonetario` MUST ganhar `REJEITADO`; o campo booleano `semSinal` de `FormatadorMonetario` MUST ser removido; `SPED` MUST ser definido com `REJEITADO`; o `Builder` MUST aceitar `REJEITADO`.
- **FR-010** As **fábricas** públicas de `financas` MUST seguir a tabela de renomeações de `contracts/api.md` (convenção única `deX`); a convenção não renomeia `builder`, predicados `isX` nem constantes.
- **FR-011** As funções públicas de `Financas.kt` MUST usar sobrecargas explícitas em vez de argumentos padrão (`KA-6`), preservando nomes e a semântica de cada combinação.
- **FR-012** A gramática e a extração numérica de leitura de `FormatadorMonetario` MUST ser movidas para tipo package-private (`AnalisadorMonetario`) sem alterar comportamento observável.
- **FR-013** `ConversaoMonetaria` MUST ser interface funcional pública `Dinheiro converter(Dinheiro valor, Moeda destino, MetodoArredondamento arredondamento)`; `TaxaCambio` MUST implementá-la validando origem e destino da taxa (as sobrecargas existentes `TaxaCambio.converter(Dinheiro[, MetodoArredondamento])` e `Dinheiro.converter(TaxaCambio[, MetodoArredondamento])` permanecem); `Dinheiro.converter(ConversaoMonetaria, Moeda[, MetodoArredondamento])` MUST validar genericamente argumentos não nulos, resultado não nulo e da moeda `destino` por código e casas, e MUST reter a política solicitada; a validação do par suportado é da estratégia.
- **FR-014** `CriterioResiduo` MUST ser interface funcional pública que recebe os restos fracionários positivos dos itens **elegíveis** (cópia defensiva; o núcleo não retém o array devolvido) e devolve exatamente `unidades` índices distintos relativos a eles; `PoliticaResiduo` MUST implementá-la (maiores restos, desempate por posição); `ratear`, `alocar` e `TabelaProgressiva.apurar` (modo `NO_TOTAL`) MUST aceitá-la; o núcleo MUST validar o resultado e garantir que cada item receba no máximo uma unidade extra e que itens de peso zero ou de valor exato zero nunca sejam creditados.
- **FR-015** `ModoApuracaoProgressiva` MUST permanecer enum fechado (decisão `D-06`, justificativa em `plan.md`).
- **FR-016** `LimitesMonetarios` MUST expor como constantes públicas as invariantes `INV` de `research.md` R6 (`PRECISAO_MAXIMA`, `CASAS_DECIMAIS_MAXIMAS`, `TAMANHO_MAXIMO_CODIGO`, `TAMANHO_MAXIMO_SIMBOLO`, `TAMANHO_MAXIMO_NOME_EXTENSO`, `ESCALA_MAXIMA_PERCENTUAL`) e `TETO_ABSOLUTO_ITENS`; os limites `DER` ficam em Javadoc. As políticas MUST ser `RegraDominio` padrão substituível: repertório de símbolo (`REGRA_SIMBOLO_PADRAO`), itens de `ratear`/`alocar` (`REGRA_ITENS_DISTRIBUICAO_PADRAO`, `1..10.000`, sobrecarga com `RegraDominio<Integer>` que recebe `parcelas`/`pesos.size()`) e faixas (`REGRA_FAIXAS_PADRAO`, `1..999`, `Builder.regraFaixas`, que recebe a quantidade **proposta** de faixas limitadas e não conta a faixa aberta); o núcleo MUST impor o teto absoluto `1.000.000` depois de qualquer regra e validar o tamanho antes de copiar a lista de pesos.
- **FR-017** `AritmeticaMonetaria` MUST ter uma única ramificação de despacho de arredondamento para escalar e uma para dividir; o Javadoc de `MetodoArredondamento` MUST documentar a restrição de política customizada.
- **FR-018** `MoedaContractTest`, `MetodoArredondamentoContractTest`, `ConversaoMonetariaContractTest` e `CriterioResiduoContractTest` MUST existir como classes abstratas com subclasses da biblioteca e de consumidor.
- **FR-019** `Moeda` MUST documentar que a igualdade é definida pela implementação e que as implementações da biblioteca comparam `(código, casas, símbolo)`; `MoedaPadrao.equals`/`hashCode` MUST incluir o símbolo.
- **FR-026** A compatibilidade aritmética (soma, subtração, comparação, `compareTo`, conversão, bases de tabela e limites de faixa) e a **distinção de moedas em `TaxaCambio.de`** (origem diferente de destino) MUST usar `(código, casas)` e MUST NOT depender de `Moeda.equals`; `Dinheiro`, `TaxaCambio` e `TabelaProgressiva` MUST comparar moedas por essa noção (`ValidacaoMoeda.mesmaMoeda`) em **todas** as guardas e em `equals` **e `hashCode`**, de modo que quantias da mesma moeda contábil se comportem como a mesma chave em `HashMap`/`HashSet`/`TreeSet`; `Moeda.mesmaMoeda` permanece pública e devolve `false` para nulo.
- **FR-020** O Javadoc de `MetodoArredondamento.ABNT_NBR_5891` ("desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14)"), de `Moeda` e a ficha `F-13`/`F-14` MUST ser reescritos conforme US6; `F-08`/`F-09` MUST ser separadas de DDD (`F-24`).
- **FR-021** `specs/008-nucleo-monetario/plan.md` MUST receber o adendo retroativo do Design Quality Gate.
- **FR-022** `Uf.fromSigla(String)` MUST ser público, exato, `Optional`, aceitando `null` como ausência (política de `geografia`, igual a `fromName`/`fromIbgeCode`).
- **FR-023** `CtpsProfile` MUST usar `Uf.fromSigla` e remover `UFS_BY_SIGLA`, preservando `Status`, campos afetados e mensagens.
- **FR-024** Teste de paridade com `Locale` turco MUST proteger `Uf.fromName`.
- **FR-025** O `japicmp` contra `v0.2.0` MUST permanecer sem incompatibilidade; `geografia` e `identidade` só recebem adições; `financas` está ausente de `v0.2.0`.

### API Consumers and Extensibility

- **Who consumes it**: consumidores Java 8+ e Kotlin de `financas` (fiscal, folha, contabilidade, integrações CNAB/SPED) e de `geografia`.
- **Extension point**: `ConversaoMonetaria` (câmbio), `CriterioResiduo` (rateio, alocação, reconciliação de faixas), `MetodoArredondamento` (já existente), `RegraDominio` (símbolo, itens e faixas; base da Spec 013), `ApresentacaoMonetaria`/`LeitorMonetario` (Spec 012) e `VocabularioMoedaExtenso`.
- **Compatibility**: `financas` sofre mudanças incompatíveis permitidas porque nunca foi publicado (`JA-9` vale para tipos publicados); `geografia` é puramente aditivo (`JA-10`); o `CHANGELOG.md` registra a nova superfície como adição da `v0.3.0`.

### Key Entities

- **`RegraDominio<T>`**: regra injetável com mensagem de rejeição estática (contrato da Spec 013), usada para símbolo, itens e faixas.
- **`ConversaoMonetaria`**: papel "converter `Dinheiro` entre moedas"; `TaxaCambio` é a implementação padrão.
- **`CriterioResiduo`**: papel "decidir quem recebe as unidades mínimas restantes"; `PoliticaResiduo` são os critérios padrão.
- **`LimitesMonetarios`**: constantes públicas das invariantes de representação.
- **`AnalisadorMonetario`** (package-private): gramática e extração numérica de leitura.
- **`Uf.fromSigla`**: busca exata por sigla.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Os vetores de `MoedaDeterminismoTest` (no mínimo `30`: símbolos aceitos e rejeitados, `deJdk` para `BRL`, `USD`, `EUR`, `JPY`, `KWD`, `XXX`) têm resultado idêntico em JDK 8 e JDK 21.
- **SC-002** `EcoDiagnosticoTest` cobre `100%` dos pontos de R2 e nenhuma mensagem contém a sentinela; `PoliticaNuloTest` cobre `100%` dos parâmetros de referência públicos de `financas`.
- **SC-003** `japicmp` contra `v0.2.0` reporta `0` incompatibilidades; `brasil4j-exemplos` compila e passa após a migração documentada.
- **SC-004** Um consumidor implementa `ConversaoMonetaria` e `CriterioResiduo` em menos de `15` linhas cada (exemplo em `quickstart.md`), sem tocar a biblioteca.
- **SC-005** `clean verify` verde em JDK 8 e 21, JaCoCo `>= 90%` linhas e `>= 85%` branches por módulo, bytecode 52, PIT global `>= 89%` e pacote `financas` `>= 88%` (meta; os gates continuam os da constituição).
- **SC-006** Nenhum Javadoc ou ficha usa "norma"/"oficial"/"validada" sem fonte confirmada (`V.5`).

## Assumptions

- `financas` nunca foi publicado em Central: a `v0.2.0` não contém o pacote, logo mudanças incompatíveis entre `develop` e `v0.3.0` não violam `JA-9`.
- A Spec 013 ainda não foi implementada e passa a depender de `RegraDominio<T>` definida aqui.
- Os JDKs de verificação são Corretto 8 e 21 (como nas Specs 008 e 012).
- A mensagem "Operação inválida entre moedas distintas." e as demais mensagens estáticas são contrato testado (`TQ-6`).
- Exemplos em `brasil4j-exemplos` mudam apenas pelas renomeações e pela política de nulos, documentadas como quebra (`TQ-8`).
