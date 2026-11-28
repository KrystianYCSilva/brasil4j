# Feature Specification: Juros, equivalência de taxas e amortização (Price e SAC)

- **Identificador da spec** `013-juros-amortizacao`
- **Criada em** 2026-11-28
- **Status** Especificada (plano e tarefas prontos; implementação após a integração da Spec 012)
- **Base** [Descoberta financeira F0](../../docs/descoberta/financeiro/recorte.md) (ordem 4), [Spec 008](../008-nucleo-monetario/spec.md), [Spec 011](../011-calculadora-percentual-faixas/spec.md) e [Constituição v0.6.0](../../.specify/memory/constitution.md).
- **Origem** Rascunho da sessão Antigravity `9afeb0a6`, adotado e corrigido após verificação independente dos vetores (ver [research.md](research.md) e [analysis.md](analysis.md)).

## Clarifications

### Session 2026-11-28

- Q: A taxa equivalente é calculada como `round(fator) - 1` ou como `round(fatorTrabalho - 1)`? → A: `round(fatorTrabalho - 1)` na precisão do contexto, para não perder dígitos significativos de taxas pequenas (`12%` a.a. → a.m. rende `0.009488792934582974126355069193493956`, 34 dígitos significativos; arredondar o fator antes renderia 31). Os juros monetários usam a mesma taxa efetiva.
- Q: O que acontece quando a prestação Price arredondada é menor ou igual aos juros do período? → A: a amortização do período é `0` (nunca negativa) e a última parcela absorve o saldo residual. Exemplos verificados: `R$ 0.01` em `3` parcelas a `1%` (amortizações `0.00`, `0.00`, `0.01`) e `R$ 1.00` em `1200` parcelas a `1%` (prestação `R$ 0.01` igual aos juros; o saldo só quita na parcela `1200`).
- Q: O que é `aplicarSerie`? → A: devolve o **montante** (`capital + juros`) após aplicar o fator acumulado da série, com um único arredondamento monetário.
- Q: A convenção `252` altera o cálculo? → A: não. `ConvencaoDias` só converte uma contagem de dias (já apurada pelo consumidor) em `Prazo` relativo à periodicidade da taxa; a escolha da base compatível com a taxa é do consumidor (`V.6`).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Calcular juros simples e compostos, inclusive pró-rata, sobre `Dinheiro` tipado (Priority: P1)

Como desenvolvedor de sistemas financeiros e contábeis, quero calcular juros e montantes simples e compostos sobre `Real`, `Dolar`, `Euro` ou `QuantiaMonetaria`, com prazos inteiros ou fracionários (pró-rata, ex.: 45 dias de uma taxa mensal na base 30), sem passar por `double` e com reconciliação exata `montante - capital == juros`.

**Why this priority**: É o bloco elementar de contratos, atualização de débitos e simulações; hoje os consumidores usam `Math.pow(double)` e arredondam no meio do caminho.

**Independent Test**: Vetores sintéticos com resultado conhecido em alta precisão (verificados com `BigDecimal` de 100 dígitos em JDK 8 e 21) para prazos `0`, `1`, `12`, `45/30`, `1/252`, `21/252`, taxas `0%`, positivas e negativas (`> -100%`), em todos os modos padrão de `MetodoArredondamento`.

**Acceptance Scenarios**:

1. **Given** `Real.de("1000.00")`, taxa `1%` ao período e prazo `12` períodos, **When** calculo `Juros.PADRAO.montanteComposto(...)` e `jurosCompostos(...)`, **Then** obtenho `R$ 1126.83` e `R$ 126.83` (fator `1.01^12 = 1.126825030131969720661201`), com `montante == capital + juros` e o subtipo `Real` preservado.
2. **Given** `Real.de("1000.00")`, taxa `1%` ao mês e prazo `Prazo.fracao(45, 30)`, **When** calculo juros compostos pró-rata, **Then** o fator é `1.01^(3/2)` com `34` dígitos significativos (`1.015037437733209917292145756188717`) e o montante é `R$ 1015.04` (juros `R$ 15.04`); em juros simples o fator é `1.015` e o montante `R$ 1015.00`.
3. **Given** taxa `<= -100%`, prazo com denominador `0` ou fora de `0..100000`, capital nulo ou `MathContext` inválido, **When** chamo qualquer operação, **Then** recebo `IllegalArgumentException` com mensagem estática sem eco da entrada (`V.4`); fator fora de `10^-180..10^180` também é rejeitado.

---

### User Story 2 - Converter taxas equivalentes entre periodicidades e bases de contagem (Priority: P1)

Como desenvolvedor de renda fixa, crédito e tesouraria, quero converter uma taxa entre periodicidades (anual ↔ mensal ↔ diária) pelas convenções de contagem usuais no Brasil (`30` dias do mês comercial, `360` do ano comercial, `365` do ano civil e `252` dias úteis), obtendo um `Percentual` arredondado de forma explícita.

**Why this priority**: Equivalência composta exige raiz `n`-ésima; erros de `double` aparecem a partir da 10ª casa e divergem entre sistemas.

**Independent Test**: `12%` a.a. → a.m., `13.65%` a.a. (base `252`) → a.d. e de volta, `1%` a.m. → a.a., `0%` e taxas negativas.

**Acceptance Scenarios**:

1. **Given** `Percentual.de("12")` ao ano, **When** converto com `Juros.PADRAO.taxaEquivalente(taxa, Prazo.fracao(1, 12))`, **Then** obtenho `Percentual` de fator `0.009488792934582974126355069193493956` (`34` dígitos significativos, `DECIMAL128`).
2. **Given** `Percentual.de("13.65")` ao ano e `ConvencaoDias.ANO_DIAS_UTEIS_252.emDias(1)`, **When** converto, **Then** o fator diário é `0.0005078803732618577986939783524132244` e reconverter `252` dias úteis recompõe a taxa original até a precisão do contexto (`(1 + d)^252 = 1.1365` com erro relativo `< 10^-32`).
3. **Given** `Percentual.de("1")` ao mês e `Prazo.periodos(12)`, **When** converto, **Then** obtenho exatamente `12.6825030131969720661201%`.
4. **Given** uma série de taxas mensais (`List<Percentual>`, `1..10000` itens, todas `> -100%`), **When** acumulo com `fatorAcumulado` e `taxaAcumulada`, **Then** obtenho `∏(1 + i_k)` e `∏(1 + i_k) - 1`, e `aplicarSerie(capital, taxas)` devolve o montante com um único arredondamento monetário final.

---

### User Story 3 - Gerar cronogramas de amortização Price e SAC reconciliados ao centavo (Priority: P1)

Como desenvolvedor de financiamentos, empréstimos e parcelamentos, quero gerar o cronograma completo (número, saldo inicial, juros, amortização, prestação, saldo final) pelos sistemas Price (prestação constante) e SAC (amortização constante) e garantir por construção que a soma das amortizações seja exatamente o principal e que o saldo final seja zero.

**Why this priority**: Cronogramas com resíduo de centavos no fim são a principal fonte de divergência entre sistemas de crédito.

**Independent Test**: Price e SAC com `R$ 1000.00`, `1%` a.m., `12` parcelas; taxa `0%`; `1` parcela; `1200` parcelas; principal mínimo `R$ 0.01`; moedas de `0` e `3` casas; contrato e implementação estilo consumidor (sistema americano).

**Acceptance Scenarios**:

1. **Given** `Real.de("1000.00")`, `1%` a.m. e `12` parcelas, **When** gero o cronograma Price, **Then** as parcelas `1..11` têm prestação `R$ 88.85`, a parcela `12` tem prestação `R$ 88.84` (amortização `R$ 87.96` = saldo residual), total de juros `R$ 66.19`, `saldoFinal_12 == 0`, `Σ amortização == R$ 1000.00` e `Σ prestação == Σ juros + R$ 1000.00`.
2. **Given** os mesmos dados no SAC, **When** gero o cronograma, **Then** a amortização é `R$ 83.34` nas `4` primeiras parcelas e `R$ 83.33` nas demais (rateio sem perda), juros decrescentes (`R$ 10.00` … `R$ 0.83`, total `R$ 65.00`) e saldo final zero.
3. **Given** principal em moeda de `0` casas (`100000`, `1%`, `3` parcelas) ou de `3` casas (`1000.000`), taxa `0%` ou `1` parcela, **When** gero Price e SAC, **Then** as mesmas invariantes valem (`0` casas: Price prestação `34002`, total de juros `2007`; SAC total de juros `2000`) e, com taxa `0%`, Price e SAC coincidem com o rateio exato do principal.
4. **Given** um `MotorAmortizacao<T>` implementado pelo consumidor (ex.: sistema americano), **When** monta parcelas com `ParcelaAmortizacao.de(...)` e cronograma com `CronogramaAmortizacao.de(...)`, **Then** as mesmas invariantes são validadas pelos tipos e violações (saldo não encadeado, numeração não contígua, saldo final ≠ 0, moedas diferentes, amortização negativa ou maior que o saldo, juros negativos) falham com `IllegalArgumentException`.

---

### User Story 4 - Usar extensões Kotlin e consultar exemplos executáveis (Priority: P2)

Como desenvolvedor Kotlin ou visitante do repositório, quero extensões idiomáticas (`capital.montanteComposto(taxa, prazo)`, `principal.amortizar(SistemaAmortizacao.PRICE, taxa, parcelas)`, `taxa.equivalente(prazo)`) e exemplos didáticos em `brasil4j-exemplos`.

**Why this priority**: Mantém a vitrine e o adaptador Kotlin alinhados ao núcleo, sem regra duplicada.

**Independent Test**: `*JarIT` Java e Kotlin contra os JARs empacotados e suítes de exemplos em `brasil4j-exemplos`.

**Acceptance Scenarios**:

1. **Given** as extensões Kotlin, **When** executadas em JDK 8 e 21 contra os JARs empacotados, **Then** delegam ao núcleo Java com resultados idênticos.
2. **Given** `brasil4j-exemplos`, **When** `verify` roda, **Then** as suítes Java e Kotlin de juros e amortização passam sem alterar os exemplos existentes.

---

### Edge Cases

- Prazo `0` → fator `1`, juros zero, montante igual ao capital.
- Taxa `0%` → Price e SAC coincidem com o rateio exato do principal em `n` cotas (resíduo nas primeiras parcelas) e sem juros.
- Capital negativo em juros (estorno): permitido; o sinal é preservado e a reconciliação vale. Principal de amortização deve ser `> 0`.
- Principal muito pequeno com muitas parcelas: `R$ 0.01` em `3` parcelas a `1%` gera no SAC amortizações `0.01, 0.00, 0.00` e no Price `0.00, 0.00, 0.01` (prestação arredondada `0.00`; a última parcela absorve o saldo). `R$ 0.02` em `3` parcelas quita antes da última no Price (`0.01, 0.01, 0.00`). Saldo nunca negativo; parcelas após a quitação têm todos os campos zero.
- Prestação Price arredondada `<=` juros do período (ex.: `R$ 1.00`, `1%`, `1200` parcelas, prestação `R$ 0.01`): amortização `0` até a última parcela, que quita o saldo (`R$ 1.01`); o cronograma é válido pelas invariantes e o consumidor decide se o aceita (ver `FR-006` e `research.md` D7).
- Política de arredondamento direcional (`TRUNCAMENTO`, `PISO`, `TETO`, `PARA_CIMA`): a prestação e os juros seguem a política retida no principal e a última parcela absorve a diferença; as invariantes continuam valendo.
- Resultado monetário acima de `38` dígitos significativos ou fator com ordem de grandeza fora de `10^-180..10^180` → `IllegalArgumentException`.
- Taxa equivalente com escala acima de `40` (taxas minúsculas): reduzida a `40` casas com o `RoundingMode` do contexto, nunca com erro.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: A biblioteca DEVE expor `Prazo` (valor imutável `numerador/denominador` com `numerador` em `0..100000` e `denominador` em `1..100000`, reduzido por MDC) e `ConvencaoDias` (`MES_COMERCIAL_30`, `ANO_COMERCIAL_360`, `ANO_CIVIL_365`, `ANO_DIAS_UTEIS_252`, com `emDias(long dias)` produzindo `Prazo.fracao(dias, base)`).
- **FR-002**: `Juros` DEVE ser imutável, configurado por um `MathContext` intermediário (padrão `DECIMAL128`; precisão `1..90`; `RoundingMode.UNNECESSARY` rejeitado), e oferecer `fatorSimples(Percentual, Prazo)` = `1 + i·p` e `fatorComposto(Percentual, Prazo)` = `(1 + i)^p`, ambos sem `double` no resultado: potência inteira contextual e raiz `q`-ésima por Newton-Raphson em precisão de trabalho `precisão + 10`, com estimativa inicial determinística (`StrictMath`), número fixo de iterações e arredondamento final ao contexto. O resultado é idêntico em JDK 8 e 21.
- **FR-003**: `Juros` DEVE oferecer `taxaEquivalente(Percentual, Prazo)` → `Percentual` cuja taxa é `(1 + i)^p - 1` calculada na precisão de trabalho e arredondada a `min(precisão, 38)` dígitos significativos e, no máximo, `40` casas; `fatorAcumulado(List<Percentual>)` e `taxaAcumulada(List<Percentual>)` (lista `1..10000`, sem nulos, todas `> -100%`).
- **FR-004**: `Juros` DEVE oferecer operações monetárias genéricas `<T extends Dinheiro>` que preservam o subtipo e usam a política retida no capital (com sobrecarga para política explícita): `jurosSimples`, `montanteSimples`, `jurosCompostos`, `montanteComposto` e `aplicarSerie` (montante da série), com um único arredondamento monetário e reconciliação exata `montante == capital + juros`.
- **FR-005**: A biblioteca DEVE expor o contrato público `@FunctionalInterface MotorAmortizacao<T extends Dinheiro>` (`CronogramaAmortizacao<T> gerar(T principal, Percentual taxaPorPeriodo, int quantidadeParcelas)`), o enum `SistemaAmortizacao` (`PRICE`, `SAC`) com `gerar(...)` genérico e `motor()`, e os valores `ParcelaAmortizacao<T>` e `CronogramaAmortizacao<T>` com fábricas públicas que validam as invariantes (encadeamento de saldos, `prestacao = juros + amortizacao`, `saldoFinal = saldoInicial - amortizacao`, `0 <= amortizacao <= saldoInicial`, `juros >= 0`, numeração `1..n`, saldo final da última parcela zero, mesma moeda). Os motores `PRICE` e `SAC` são construídos com os mesmos blocos públicos que um consumidor usaria.
- **FR-006**: Price DEVE calcular a prestação `P·i / (1 - (1 + i)^-n)` no contexto intermediário com um único arredondamento (política retida no principal), juros de cada período `round(saldo·i)`, amortização `clamp(prestação - juros, 0, saldo)` e, na última parcela, amortização igual ao saldo; com `i = 0`, rateio exato. SAC DEVE amortizar pelo rateio exato do principal em `n` cotas (resíduo nas primeiras parcelas) com juros `round(saldo·i)`. Domínio: principal `> 0`, taxa `>= 0%`, `1 <= n <= 1200`.
- **FR-007**: `brasil4j-kotlin` DEVE expor extensões explícitas (`-Xexplicit-api=strict`) que apenas delegam ao núcleo, e `brasil4j-exemplos` DEVE ganhar suítes Java e Kotlin; `docs/fontes.md` DEVE registrar `F-24` (juros e equivalência) e `F-25` (Price/SAC) como `CONVENCAO_TECNICA`, sem rotular nenhuma regra como oficial (`V.5`).
- **FR-008**: Toda falha de domínio DEVE ser `IllegalArgumentException` com mensagem estática em PT-BR sem eco de entrada; argumentos nulos seguem a política já publicada por `Percentual` e `Dinheiro` (`IllegalArgumentException`).
- **FR-009**: A mudança DEVE ser puramente aditiva em relação à `v0.2.0` (japicmp sem incompatibilidade) e não depender de tipos da Spec 012 (`FormatadorMonetario`, `ExtensoMonetario`).

### Key Entities

- **`Prazo`, `ConvencaoDias`**: Prazo relativo à periodicidade da taxa.
- **`Juros`**: Motor configurável de fatores, equivalência e aplicação monetária.
- **`MotorAmortizacao<T>`, `SistemaAmortizacao`, `ParcelaAmortizacao<T>`, `CronogramaAmortizacao<T>`**: Contrato, estratégias nativas e valores do cronograma.

## Success Criteria *(mandatory)*

- **SC-001**: 100% dos vetores de fator e equivalência coincidem com o valor algébrico de referência nos `34` dígitos de `DECIMAL128`, idênticos em JDK 8 e 21.
- **SC-002**: 100% dos cronogramas gerados (incluindo propriedades sobre `n` em `1..1200`, taxas `0..10%` e principais de `0.01` a `10^9`) satisfazem as invariantes do FR-005.
- **SC-003**: `clean verify` em JDK 8 e 21, `ArchitectureTest`, `japicmp` contra `v0.2.0` e PIT `>= 89%` aprovados.
- **SC-004**: Um `MotorAmortizacao` de consumidor (sistema americano) estende o teste de contrato abstrato junto com `PRICE` e `SAC` e passa sem alterar a biblioteca.

## Assumptions

- Calendário de dias úteis (feriados) é responsabilidade do consumidor: a biblioteca recebe a contagem de dias já apurada.
- Tabelas legais (Selic, IPCA, CDI) e regras normativas de correção não são embarcadas; o consumidor fornece a série de taxas.
- IOF, seguros, TAC e CET ficam fora do escopo; podem ser compostos pelo consumidor a partir dos blocos públicos.
- As convenções `30/360/365/252` são convenções técnicas observadas em sistemas de crédito e renda fixa; nenhuma fonte normativa foi confirmada, portanto são descritas como `CONVENCAO_TECNICA` (`V.5`).
- Price e SAC são cronogramas matemáticos padrão (anuidade e amortização constante); não representam regra de contrato, produto ou tributo específico (`V.6`).
