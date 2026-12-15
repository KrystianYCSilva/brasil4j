# Feature Specification: Juros, equivalência de taxas e amortização (Price e SAC)

- **Identificador da spec** `013-juros-amortizacao`
- **Criada em** 2026-11-28 · **Revisada em** 2026-11-28 (revisão independente do plano, Codex REPROVA, e decisões do mantenedor)
- **Status** Entregue na v0.3.0 (tag `v0.3.0`, `ce84367`). Histórico: especificada (plano e tarefas revisados; implementação sobre `develop` `ab25b44`, com as Specs 012 e 015 integradas e os nomes da API pós-015)
- **Base** [Descoberta financeira F0](../../docs/planejamento/v0.3.0/descoberta/financeiro/recorte.md) (ordem 4), [Spec 008](../008-nucleo-monetario/spec.md), [Spec 010](../010-contratos-documentos/spec.md) (filosofia de regras extensíveis), [Spec 011](../011-calculadora-percentual-faixas/spec.md) e [Constituição v0.6.0](../../.specify/memory/constitution.md).
- **Origem** Rascunho da sessão Antigravity `9afeb0a6`, adotado e corrigido após verificação independente dos vetores (ver [research.md](research.md) D12 e D16 e [analysis.md](analysis.md)).

## Clarifications

### Session 2026-11-28

- Q: Como a taxa equivalente é arredondada? → A: **uma única vez**, sobre o incremento exato `(1 + i)^p - 1`, para `min(P, 38)` dígitos significativos limitados à escala `40` (formato `Percentual`), no `RoundingMode` do contexto. Esse arredondamento é **correto** em todos os modos, inclusive direcionais e empates (`research.md` D3/D4). `12%` a.a. → a.m. rende `0.009488792934582974126355069193493956`.
- Q: Qual taxa os juros monetários usam? → A (decisão do mantenedor): a taxa do prazo **já como `Percentual` publicado**. `jurosCompostos ≡ taxaEquivalente(...).aplicarSobre(capital)`, e o mesmo vale para os juros simples (`taxaProporcional`) e para a série (`taxaAcumulada`). Taxas abaixo da resolução de `Percentual` (`10^-40`) são arredondadas no modo do contexto. Por exemplo, com `i = 10^-40` e `p = 1/1000`, os juros sobre `R$ 1.00` com `TETO` no capital são `R$ 0.00` em `PADRAO` e `R$ 0.01` com `MathContext(34, CEILING)`.
- Q: O que acontece quando a prestação Price arredondada é menor ou igual aos juros do primeiro período (`n > 1`, taxa `> 0`)? → A (decisão do mantenedor): **por padrão é rejeitado**, com `IllegalArgumentException` de mensagem estática, antes de gerar parcelas. A guarda é uma **regra substituível** (`RegraDominio` sobre a primeira parcela, via `SistemaAmortizacao.price(regra)`). O consumidor pode aceitar o caso degenerado ou definir a própria regra, sem editar a biblioteca. Vetores de rejeição padrão: `R$ 0.01` em `3` e `R$ 1.00` em `1200`, ambos a `1%`. Ficam aceitos a taxa zero (rateio exato), `n = 1` e a quitação antecipada válida (`R$ 0.02` em `3`).
- Q: Quais são os limites de prazo? → A (decisão de escopo do mantenedor): por padrão, `Juros` aceita prazos reduzidos com numerador `<= 36600` (`100` anos de `366` dias) e denominador `<= 1000` (cobre `30`, `252`, `360`, `365`, `366` e `1/12`). Motivo: limitar o custo do caminho exato do arredondamento correto. Custos medidos no JDK 21: `c^q` com `q = 100000` levou `10,2 s` e `y^a` com `a = 100000` levou `5,1 s`; nos limites padrão, o pior caso fica em `~0,9 s`, alcançável só por entradas adversárias. O limite é a **regra padrão** e é substituível (`Juros.comRegraPrazo`) até o teto estrutural de `Prazo` (`1000000/100000`), com custo documentado. `Prazo.emPeriodos` foi removido.
- Q: Fator de juros simples `<= 0` (taxa negativa com prazo longo)? → A (decisão do mantenedor): por padrão é **rejeitado** com `IllegalArgumentException` estática. Com isso, para capital positivo, o montante simples nunca é negativo. A regra é substituível (`Juros.comRegraFatorSimples`), por exemplo para aceitar fator negativo. Vetores: `-50%` com `p = 1` dá fator `0.5` (aceito); com `p = 2` dá `0` e com `p = 3` dá `-0.5` (ambos rejeitados).
- Q: Por que limites e rejeições são substituíveis? → A (decisão do mantenedor): todo limite e toda rejeição desta spec são um **padrão seguro, não uma trava**. As regras são `RegraDominio<T>`, a interface funcional componível de `financas` **já publicada pela Spec 015** (reusada, não redefinida), análoga a `ValidationRule` da Spec 010. A regra não reusa `ValidationRule`, porque essa interface fica em `identidade` e `AR-5` proíbe dependência entre contextos. As invariantes universais dos cronogramas (`FR-005`) não são substituíveis: elas definem o que é um cronograma.
- Q: O que é `aplicarSerie`? → A: devolve o **montante** (`capital + juros`), aplicando a `taxaAcumulada` com um único arredondamento monetário.
- Q: A convenção `252` altera o cálculo? → A: não. `ConvencaoDias` só converte uma contagem de dias já apurada pelo consumidor em `Prazo` relativo à periodicidade da taxa. `365` é fixo, inclusive em ano bissexto (`366/365`). A escolha da base e os ajustes de datas são do consumidor (`V.6`).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Calcular juros simples e compostos, inclusive pró-rata, sobre `Dinheiro` tipado (Priority: P1)

Como desenvolvedor de sistemas financeiros e contábeis, quero calcular juros e montantes simples e compostos sobre `Real`, `Dolar`, `Euro` ou `QuantiaMonetaria`, com prazos inteiros ou fracionários (pró-rata, por exemplo 45 dias de uma taxa mensal na base 30). Quero isso sem passar por `double` e com reconciliação exata e auditável: `montante - capital == juros == taxaDoPrazo.aplicarSobre(capital)`.

**Why this priority**: É o bloco elementar de contratos, atualização de débitos e simulações; hoje os consumidores usam `Math.pow(double)` e arredondam no meio do caminho.

**Independent Test**: Vetores verificados em JDK 8 e 21 (`research.md` D3–D5 e D9) para prazos `0`, `1`, `12`, `45/30`, `1/252`, `6/73`, `366/365`, taxas `0%`, positivas e negativas (`> -100%`), em todos os modos de `RoundingMode` do contexto e de `MetodoArredondamento`.

**Acceptance Scenarios**:

1. **Given** `Real.de("1000.00")`, taxa `1%` ao período e prazo `12`, **When** calculo `Juros.PADRAO.montanteComposto(...)` e `jurosCompostos(...)`, **Then** obtenho `R$ 1126.83` e `R$ 126.83`, com `montante == capital + juros`, `juros == taxaEquivalente(...).aplicarSobre(capital)` e o subtipo `Real` preservado.
2. **Given** `Real.de("1000.00")`, `1%` a.m. e `Prazo.fracao(45, 30)`, **When** calculo os juros compostos pró-rata, **Then** a taxa do prazo é `0.01503743773320991729214575618871719` e o montante é `R$ 1015.04`; em juros simples, a taxa proporcional é `1.5%`, o fator é `1.015` e o montante é `R$ 1015.00`.
3. **Given** uma taxa `<= -100%`, um prazo fora da regra configurada (padrão: numerador `<= 36600`, denominador `<= 1000`), `MathContext` inválido ou fator simples `<= 0` com a regra padrão, **When** chamo a operação, **Then** recebo `IllegalArgumentException` com mensagem estática sem eco da entrada (`V.4`); argumento nulo lança `NullPointerException` com mensagem estática. Um fator composto fora de `10^-180..10^180` (inclusive) também é rejeitado.
4. **Given** um `Juros` configurado com regra de prazo ampliada (por exemplo, denominador até `100000`) ou com a regra de fator simples `RegraDominio.aceitarTudo()`, **When** calculo, **Then** o prazo `1/100000` é aceito (taxa `10^-40` → incremento `1E-45`, que vira `0` no formato `Percentual` em `PADRAO`) e `-50%` com `p = 3` produz fator `-0.5` e montante `-R$ 500.00` sobre `R$ 1000.00`.

---

### User Story 2 - Converter taxas equivalentes entre periodicidades e bases de contagem (Priority: P1)

Como desenvolvedor de renda fixa, crédito e tesouraria, quero converter uma taxa entre periodicidades (anual ↔ mensal ↔ diária) pelas convenções de contagem usuais (`30` dias do mês comercial, `360` do ano comercial, `365` fixo e `252` dias úteis já contados), obtendo um `Percentual` arredondado uma única vez.

**Why this priority**: A equivalência composta exige uma raiz `n`-ésima. Os erros de `double` aparecem a partir da 10ª casa e divergem entre sistemas.

**Independent Test**: `12%` a.a. → a.m.; `13.65%` a.a. (base `252`) → a.d. e de volta; `12%` a.a. em `90/360`, `30/365`, `1/360`, `1/365` e `366/365`; `1%` a.m. → a.a.; `0%`, taxas negativas, casos exatos e empates.

**Acceptance Scenarios**:

1. **Given** `Percentual.de("12")` ao ano, **When** converto com `taxaEquivalente(taxa, Prazo.fracao(1, 12))`, **Then** obtenho o fator `0.009488792934582974126355069193493956`.
2. **Given** `Percentual.de("13.65")` e `ConvencaoDias.ANO_DIAS_UTEIS_252.emDias(1)`, **When** converto, **Then** o fator diário é `0.0005078803732618577986939783524132244` e `(1 + d)^252 = 1.1365` com erro relativo `< 10^-32`.
3. **Given** `Percentual.de("12")` e `ConvencaoDias.ANO_CIVIL_365.emDias(30)`, **When** converto, **Then** obtenho `0.00935820316541351051435634632631843`; com `ANO_COMERCIAL_360.emDias(90)`, obtenho `0.02873734472208028042542138437061005`.
4. **Given** `Percentual.de("56.25")`, `Prazo.fracao(1, 2)` e `Juros.com(new MathContext(1, modo))`, **When** converto, **Then** o empate exato `25%` é decidido pelo modo: `20%` em `HALF_EVEN`, `HALF_DOWN`, `FLOOR` e `DOWN`; `30%` em `HALF_UP`, `CEILING` e `UP`.
5. **Given** uma série de taxas (`1..10000` itens, todas `> -100%`), **When** acumulo, **Then** obtenho `∏(1 + i_k)` (`fatorAcumulado`) e `∏(1 + i_k) - 1` (`taxaAcumulada`), cada um arredondado uma única vez, e `aplicarSerie` devolve o montante (`[1%, 2%, 3%]` sobre `R$ 1000.00` → `R$ 1061.11`).

---

### User Story 3 - Gerar cronogramas de amortização Price e SAC reconciliados ao centavo (Priority: P1)

Como desenvolvedor de financiamentos, quero gerar o cronograma completo (número, saldo inicial, juros, amortização, prestação, saldo final) pelos sistemas Price e SAC. Quero a garantia, por construção, de que a soma das amortizações seja o principal e o saldo final seja zero. Quero também poder trocar a regra do caso Price degenerado ou fornecer o meu próprio motor.

**Why this priority**: Cronogramas com resíduo de centavos no fim são a principal fonte de divergência entre sistemas de crédito.

**Independent Test**: Price e SAC com `R$ 1000.00`, `1%`, `12`, em `HALF_EVEN`, `TETO` e `PISO`; taxa `0%`; `n = 1`; `n = 1200`; principal `R$ 0.01` e `R$ 0.02`; principal `10^30`; moedas de `0` e `3` casas; vetores de rejeição; motor Price com regra substituída; motor americano de consumidor.

**Acceptance Scenarios**:

1. **Given** `Real.de("1000.00")`, `1%` e `12` parcelas, **When** gero o Price, **Then** as parcelas `1..11` têm prestação `R$ 88.85`, a parcela `12` tem `R$ 88.84` (amortização `R$ 87.96` = saldo residual + juros `R$ 0.88`), o total de juros é `R$ 66.19` e o saldo final é zero.
2. **Given** os mesmos dados no SAC, **When** gero, **Then** a amortização é `R$ 83.34` nas `4` primeiras parcelas e `R$ 83.33` nas demais, os juros vão de `R$ 10.00` a `R$ 0.83` (total `R$ 65.00`) e o saldo final é zero.
3. **Given** principal `100000` (`0` casas) ou `1000.000` (`3` casas) a `1%` em `3` parcelas, **When** gero o Price, **Then** a prestação é `34002` / `340.022` e a última é `34003` / `340.023` (totais de juros `2007` / `20.067`); com taxa `0%`, Price e SAC coincidem com o rateio exato.
4. **Given** `R$ 0.01` em `3` ou `R$ 1.00` em `1200` a `1%`, **When** gero com `SistemaAmortizacao.PRICE`, **Then** recebo `IllegalArgumentException("A prestação Price não amortiza o principal no primeiro período.")` antes de qualquer parcela; `R$ 0.02` em `3` gera `0.01, 0.01, 0.00`.
5. **Given** `SistemaAmortizacao.price(RegraDominio.aceitarTudo())`, **When** gero `R$ 1.00` em `1200` a `1%`, **Then** obtenho um cronograma válido com amortização `0` até a parcela `1200`, que quita `R$ 1.00` com prestação `R$ 1.01` (`Σ juros = 12.00`).
6. **Given** um `MotorAmortizacao<T>` do consumidor (sistema americano), **When** monta as parcelas com `ParcelaAmortizacao.de(...)` e o cronograma com `CronogramaAmortizacao.de(...)`, **Then** as mesmas invariantes universais são validadas pelos tipos. Violações (saldo não encadeado, numeração não contígua, saldo final ≠ 0, moedas diferentes, amortização negativa ou maior que o saldo, juros negativos, total acima de `38` dígitos) falham com `IllegalArgumentException`.

---

### User Story 4 - Usar extensões Kotlin e consultar exemplos executáveis (Priority: P2)

Como desenvolvedor Kotlin ou visitante do repositório, quero extensões idiomáticas (`capital.montanteComposto(taxa, prazo)`, com sobrecarga de política explícita; `principal.amortizar(SistemaAmortizacao.PRICE, taxa, parcelas)`; `principal.amortizar(motor, taxa, parcelas)`; `taxa.equivalente(prazo)`) e exemplos didáticos em `brasil4j-exemplos`.

**Why this priority**: Mantém a vitrine e o adaptador Kotlin alinhados ao núcleo, sem regra duplicada.

**Independent Test**: `*JarIT` Java e Kotlin contra os JARs empacotados (`codeSource` dos dois JARs) e suítes de exemplos.

**Acceptance Scenarios**:

1. **Given** as extensões Kotlin, **When** executadas em JDK 8 e 21 contra os JARs empacotados, **Then** delegam ao núcleo Java com resultados idênticos.
2. **Given** `brasil4j-exemplos`, **When** `verify` roda, **Then** as suítes de juros e amortização passam (incluindo regra Price substituída e motor de consumidor) sem alterar os exemplos existentes.

---

### Edge Cases

- Prazo `0` → fator `1`, taxa `0`, juros zero, montante igual ao capital.
- Taxa `0%` → Price e SAC coincidem com o rateio exato do principal em `n` cotas (resíduo nas primeiras parcelas), sem juros; a regra do Price degenerado não se aplica.
- Capital negativo em juros (estorno): permitido; `montante = capital + juros`. O sinal do montante é garantido só no sentido de `D5`: com capital `> 0`, o montante é `>= 0` (pode zerar por arredondamento). O principal de amortização deve ser `> 0`.
- Principal muito pequeno: no SAC, `R$ 0.01` em `3` gera amortizações `0.01, 0.00, 0.00`. No Price, `R$ 0.01` em `3` é rejeitado por padrão e `R$ 0.02` quita antes da última parcela (`0.01, 0.01, 0.00`). O saldo nunca fica negativo, e as parcelas após a quitação têm todos os campos zero.
- Price degenerado (`n > 1`, taxa `> 0`, prestação arredondada `<=` juros do primeiro período): rejeitado por padrão (`R$ 0.01/3`, `R$ 1.00/1200` e também `R$ 1000.00/1200`, em que a prestação exata `10.0000654…` arredonda para os juros `10.00`). Com regra substituída, a amortização é `0` até a última parcela, que quita o saldo.
- Política direcional (`TRUNCAMENTO`, `PISO`, `TETO`, `PARA_CIMA`): a prestação e os juros seguem a política do principal e a última parcela absorve a diferença (`TETO`: última `88.90`, juros `66.25`; `PISO`: prestação `88.84`, última `88.90`, juros `66.14`). A monotonicidade dos juros vale para os modos padrão. Uma política customizada válida pode alternar entre vizinhos.
- Resultado monetário acima de `38` dígitos significativos (inclusive prestações e totais do cronograma, validados na fábrica) ou fator composto fora de `10^-180..10^180` → `IllegalArgumentException`.
- Taxa do prazo fora do formato `Percentual`: com escala acima de `40` ou mais de `38` dígitos, é arredondada uma única vez no modo do contexto. Com `|taxa| >= 10^38`, lança `IllegalArgumentException`.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: A biblioteca DEVE expor `Prazo` e `ConvencaoDias`.
  - `Prazo` é um valor imutável `numerador/denominador`, reduzido por MDC, com teto estrutural de `0..1000000` para o numerador e `1..100000` para o denominador.
  - `ConvencaoDias` tem as constantes `MES_COMERCIAL_30`, `ANO_COMERCIAL_360`, `ANO_CIVIL_365` (`365` fixo) e `ANO_DIAS_UTEIS_252`, e `emDias(long dias)` produz `Prazo.fracao(dias, base)`.
  - Os limites de custo do cálculo (padrão `36600/1000` sobre a forma reduzida) pertencem à configuração de `Juros` (`FR-002`).
- **FR-002**: `Juros` DEVE ser imutável e configurável sem editar a biblioteca:
  - `MathContext` intermediário (padrão `DECIMAL128`, precisão `1..90`, sem `UNNECESSARY`), validado pelo mesmo auxiliar de `CalculadoraFinanceira` e com as mesmas mensagens publicadas;
  - `RegraDominio<Prazo>`, com padrão numerador `<= 36600` e denominador `<= 1000`;
  - `RegraDominio<BigDecimal>` do fator simples, com padrão fator `> 0`.
  - `fatorSimples = arred((b + i·a)/b)` e `fatorComposto = arred((1 + i)^(a/b))` são **corretamente arredondados** ao contexto, sem `double` no resultado e com resultado idêntico em JDK 8 e 21 (`research.md` D3, D5).
- **FR-003**: `Juros` DEVE oferecer `taxaProporcional(Percentual, Prazo)`, `taxaEquivalente(Percentual, Prazo)`, `fatorAcumulado(List<Percentual>)` e `taxaAcumulada(List<Percentual>)`.
  - Cada taxa sai com um único arredondamento correto para `min(P, 38)` dígitos e escala `<= 40`.
  - A lista de taxas tem `1..10000` itens, sem nulos, todos `> -100%`.
  - Uma taxa não representável em `Percentual` lança `IllegalArgumentException` com a mensagem de `Percentual`.
- **FR-004**: `Juros` DEVE oferecer operações monetárias genéricas `<T extends Dinheiro>` que preservam o subtipo e usam a política retida no capital, com sobrecarga para política explícita, aplicada e retida: `jurosSimples`, `montanteSimples`, `jurosCompostos`, `montanteComposto` e `aplicarSerie` (montante).
  - Cada operação é **definida** como a taxa do prazo correspondente (`FR-003`) aplicada por `Percentual.aplicarSobre`/`acrescentarEm`, com reconciliação exata `montante == capital + juros`.
- **FR-005**: A biblioteca DEVE expor:
  - o contrato `@FunctionalInterface MotorAmortizacao<T extends Dinheiro>`;
  - o enum `SistemaAmortizacao` (`PRICE`, `SAC`), com `gerar(...)` e `motor()`;
  - a fábrica `SistemaAmortizacao.price(RegraDominio<? super ParcelaAmortizacao<?>>)`, que cria um motor Price com regra substituível para a primeira parcela;
  - os valores `ParcelaAmortizacao<T>` e `CronogramaAmortizacao<T>`, cujas fábricas públicas validam as **invariantes universais** (não substituíveis): encadeamento, `prestacao = juros + amortizacao`, `saldoFinal = saldoInicial - amortizacao`, `0 <= amortizacao <= saldoInicial`, `juros >= 0`, numeração `1..n`, saldo final zero, mesma moeda (mensagem estática) e todos os valores e totais com até `38` dígitos (calculados na fábrica).
  - Os motores nativos são construídos com os mesmos blocos públicos que um consumidor usaria.
- **FR-006**: O Price DEVE calcular a prestação como o racional exato `P·i·(1+i)^n / ((1+i)^n - 1)`, arredondado uma vez na política do principal.
  - Juros de cada período: `taxa.aplicarSobre(saldo)`.
  - Amortização: `clamp(prestação - juros, 0, saldo)`; na última parcela, a amortização é o saldo, e a prestação é saldo + juros.
  - Com `i = 0`, rateio exato.
  - `SistemaAmortizacao.PRICE` usa a regra padrão `SistemaAmortizacao.PRIMEIRA_PARCELA_AMORTIZA`. Com `n > 1` e `i > 0`, a primeira parcela calculada deve ter amortização `> 0`; caso contrário, lança `IllegalArgumentException` estática antes de gerar as demais. Uma regra substituta é aplicada no mesmo ponto.
  - O SAC DEVE amortizar pelo rateio exato (`PRIMEIRAS_PARCELAS`), com os mesmos juros.
  - Domínio dos motores nativos: principal `> 0`, taxa `>= 0%`, `1 <= n <= 1200`, validados antes de alocar ou iterar.
- **FR-007**: Todos os limites e rejeições configuráveis desta spec DEVEM usar a `@FunctionalInterface RegraDominio<T>` existente (Spec 015: `Optional<String> verificar(T)`, `de(Predicate, mensagemEstática)`, `aceitarTudo()`, `e(...)`), aplicada pelo mesmo auxiliar de `financas` (`AplicacaoRegra`): rejeição vira `IllegalArgumentException` com a mensagem da regra, e um `Optional` nulo devolvido pela regra vira `IllegalArgumentException` de mensagem estática. A 013 não cria nem altera `RegraDominio` nem `LimitesMonetarios`; reusa `LimitesMonetarios.PRECISAO_MAXIMA` e `ESCALA_MAXIMA_PERCENTUAL`. A mensagem de rejeição é responsabilidade de quem cria a regra e não deve conter entrada (`V.4`).
- **FR-008**: `brasil4j-kotlin` DEVE expor extensões explícitas que apenas delegam ao núcleo, com sobrecargas (não novos parâmetros) para evolução (`KA-6`). `brasil4j-exemplos` DEVE ganhar suítes Java e Kotlin. `docs/fontes.md` DEVE registrar `F-25` e `F-26` como `CONVENCAO_TECNICA`, sem rótulo "oficial" (`V.5`).
- **FR-009**: Toda falha de domínio com argumento não nulo DEVE ser `IllegalArgumentException` com mensagem estática em PT-BR, sem eco de entrada. Argumento nulo, inclusive item nulo de lista, DEVE lançar `NullPointerException` via `Objects.requireNonNull` com mensagem estática em PT-BR (`JA-5`). É decisão do mantenedor para todo o pacote `financas`, alinhada a `identidade`; a Spec 015 migra o código existente das Specs 008/011/012.
- **FR-010**: A mudança DEVE ser puramente aditiva em relação à última tag de release (hoje `v0.2.0`), com japicmp sem incompatibilidade. A extração da validação de `MathContext` preserva o comportamento de `CalculadoraFinanceira`. A mudança não depende de tipos da Spec 012.

### Key Entities

- **`Prazo`, `ConvencaoDias`**: Prazo relativo à periodicidade da taxa.
- **`RegraDominio<T>`** (existente, Spec 015): Regra de domínio substituível e componível; os padrões seguros da 013 são publicados como constantes em `Juros` e `SistemaAmortizacao`.
- **`Juros`**: Motor configurável (contexto, regras) de fatores, taxas e aplicação monetária.
- **`MotorAmortizacao<T>`, `SistemaAmortizacao`, `ParcelaAmortizacao<T>`, `CronogramaAmortizacao<T>`**: Contrato, estratégias nativas (com regra Price substituível) e valores do cronograma.

## Success Criteria *(mandatory)*

- **SC-001**: 100% dos vetores de fator, taxa e equivalência são o valor exato corretamente arredondado (todos os modos, inclusive empates e casos exatos), idênticos em JDK 8 e 21.
- **SC-002**: Em propriedades sobre `n` em `1..1200`, taxas `0..10%`, principais de `0.01` a `10^9`, moedas de `0/2/3` casas e os sete modos padrão, todo cronograma gerado satisfaz as invariantes do `FR-005`. O Price padrão rejeita exatamente os casos em que um oráculo independente (prestação racional arredondada `<=` juros do primeiro período, `n > 1`, `i > 0`) indica degeneração, e o Price com `RegraDominio.aceitarTudo()` aceita todos.
- **SC-003**: `clean verify` em JDK 8 e 21, `ArchitectureTest`, japicmp contra a última tag e PIT no limiar vigente de `brasil4j-core/pom.xml` (`90`, elevado pela Spec 015) aprovados.
- **SC-004**: Cada ponto de extensão tem teste de contrato cobrindo o padrão e ao menos uma customização de consumidor: regra Price aceitando o degenerado, regra de prazo ampliada, regra de fator simples substituída, motor americano de consumidor. Todos passam sem alterar a biblioteca.

## Assumptions

- O calendário de dias úteis (feriados) e os ajustes de datas são responsabilidade do consumidor: a biblioteca recebe a contagem de dias já apurada.
- Tabelas legais (Selic, IPCA, CDI) e regras normativas de correção não são embarcadas; o consumidor fornece a série de taxas.
- IOF, seguros, TAC e CET ficam fora do escopo; o consumidor pode compô-los a partir dos blocos públicos, inclusive `CalculadoraFinanceira` (Spec 011) para cálculos próprios.
- As convenções `30/360/365/252` são convenções técnicas. O localizador B3 (*Caderno de Fórmulas — Notas Comerciais*, §3.3.1.1, escopo notas comerciais) ainda será conferido. Nenhuma fonte normativa foi confirmada, portanto as convenções são descritas como `CONVENCAO_TECNICA` (`V.5`).
- A implementação parte da API pós-015 em `develop` (`ab25b44`): nulos como `NullPointerException` com mensagem estática, mensagens sem eco, `Moeda` determinística com fábricas `Moeda.de`/`deIso`/`deJdk`, `MetodoArredondamento.deModoJdk`, igualdade de `Dinheiro` por `(código, casas)`, `RegraDominio`, `LimitesMonetarios`, `ConversaoMonetaria` e `CriterioResiduo`/`PoliticaResiduo`. A proveniência da 013 é `F-25`/`F-26`, porque `F-24` passou a pertencer à Spec 015 (UF → DDD).
- Price e SAC são cronogramas matemáticos padrão e não representam regra de contrato, produto ou tributo (`V.6`). Os limites e rejeições adotados são padrões seguros substituíveis.
