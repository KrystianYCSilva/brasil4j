# Implementation Plan: Juros, equivalência de taxas e amortização (Price e SAC)

**Branch**: `feature/013-juros-amortizacao` | **Date**: 2026-11-28 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/013-juros-amortizacao/spec.md`

## Summary

Implementar a terceira entrega do contexto `financas` (`Spec 013`): `Prazo` e `ConvencaoDias`, `Juros` (fatores simples e compostos, taxa equivalente, fator e taxa acumulados, aplicação monetária genérica em `<T extends Dinheiro>`), e amortização com o contrato extensível `MotorAmortizacao<T>`, os sistemas `PRICE` e `SAC` (`SistemaAmortizacao`) e os valores `ParcelaAmortizacao<T>` e `CronogramaAmortizacao<T>` que validam as invariantes de reconciliação ao centavo. Tudo em `brasil4j-core` sem `double` nos resultados (raiz `q`-ésima por Newton-Raphson sobre `BigDecimal`, compatível com Java 8), extensões Kotlin em `brasil4j-kotlin` (arquivo novo) e suítes de exemplos em `brasil4j-exemplos`. A implementação começa só depois da integração da Spec 012 em `develop` (numeração `F-24`/`F-25` e arquivos de documentação compartilhados).

## Technical Context

**Language/Version**: Java 8 core (bytecode 52, JDK 8/21) + Kotlin adapter (`-Xexplicit-api=strict`, `jvmTarget = 1.8`)

**Primary Dependencies**: Nenhuma em `brasil4j-core` (`AR-1`); `kotlin-stdlib` em `brasil4j-kotlin` (`AR-2`)

**Testing**: JUnit Jupiter + ArchUnit, JaCoCo (`>= 90%` linhas / `>= 85%` branches), PIT (`-Pmutation`, limiar `89`), `japicmp` contra `v0.2.0`, `*JarIT` (`.context/standards/testing.md`)

**Target Platform**: JVM library (JDK 8 e JDK 21)

**Project Type**: library (`brasil4j-core`, `brasil4j-kotlin`, `brasil4j-exemplos`)

**Performance Goals**: Cronograma de `1200` parcelas e série de `10000` taxas em milissegundos; guardas `O(1)` de magnitude antes de iterar a raiz; sem custo dependente de dado (`6` iterações fixas)

**Constraints**: Mudança aditiva (compatível em fonte, binário e comportamento com `v0.2.0`); sem API do JDK 9+ (`BigDecimal.sqrt`, `List.of`); zero dependências externas em `brasil4j-core`; resultados idênticos em JDK 8 e 21

**Scale/Scope**: 7 novos tipos públicos em `io.github.brasil4j.financas` (`Prazo`, `ConvencaoDias`, `Juros`, `MotorAmortizacao`, `SistemaAmortizacao`, `ParcelaAmortizacao`, `CronogramaAmortizacao`), 5 auxiliares pacote-privados e um arquivo Kotlin de extensões

## Constitution Check

- [x] I. SDD (`I.1`–`I.3`): spec com esclarecimentos, pesquisa, modelo, contrato, plano, tarefas e análise pré-código; impacto e compatibilidade registrados (aditivo, `I.2`); Design Quality Gate e Design Decisions abaixo (`I.3`).
- [x] II. DDD (`II.1`–`II.3`): `Prazo`, `Juros`, `ParcelaAmortizacao` e `CronogramaAmortizacao` são objetos de valor imutáveis que guardam a própria invariante (`II.1`); calendário, feriados e tabelas de índices ficam com o consumidor (`II.2`); nenhum contexto novo, `financas` depende só do JDK (`II.3`, `AR-5`).
- [x] III. TDD (`III.1`–`III.3`): um teste vermelho por invariante, vetores congelados, fronteiras e entradas inválidas; `*JarIT` Java e Kotlin contra os JARs; evidência red/green/refactor em `analysis.md`.
- [x] IV. Platform (`IV.1`–`IV.6`): Java 8 + bytecode 52, `clean verify` em JDK 8 e 21 (`IV.1`); só JDK no runtime (`IV.2`); JaCoCo `>= 90/85` (`IV.3`); japicmp contra `v0.2.0` (`IV.4`); PIT `>= 89` (`IV.5`); Javadoc/DocLint e Dokka limpos (`IV.6`).
- [x] V. Provenance (`V.1`–`V.6`): `F-24` e `F-25` como `CONVENCAO_TECNICA` com vetores verificados (`V.2`); nenhuma regra chamada "oficial" (`V.5`); convenções `30/360/365/252` e cronogramas Price/SAC são opções do consumidor, nunca regra de contrato ou tributo (`V.6`); erros sem eco de entrada (`V.4`).
- [x] VI. Design and test quality: ver o gate abaixo.
- [x] VII. Delivery (`VII.1`–`VII.4`): branch `feature/013-juros-amortizacao` a partir de `develop`, PR para `develop` com todos os checks obrigatórios, entrada no `CHANGELOG.md`.

### Design Quality Gate (VI — lenses from `.context/standards/review-checklist.md`)

- [x] VI.1 Clean code and SOLID (`DQ-1…DQ-11`) — tipos pequenos de responsabilidade única (prazo, convenção, motor de juros, regra de amortização, valores); guardas antes do caminho feliz; nenhum parâmetro booleano (sobrecarga com `MetodoArredondamento`, enum `SistemaAmortizacao`); sem `switch` por sistema (`DQ-8`).
- [x] VI.2 DRY / KISS / YAGNI / reuse (`DQ-12…DQ-15`) — reuso de `AritmeticaMonetaria` (arredondamento e limites), `Dinheiro.ratear`/`somarMesmaMoeda`/`subtrairMesmaMoeda`, `Percentual.aplicarSobre`/`deFator`; esqueleto único `ConstrutorCronograma` para Price e SAC; nenhum calendário, indexador ou CET (YAGNI).
- [x] VI.3 Contracts and extensibility (`DQ-16…DQ-18`) — `@FunctionalInterface MotorAmortizacao<T>` e fábricas públicas `ParcelaAmortizacao.de`/`CronogramaAmortizacao.de` usadas pelos próprios `PRICE` e `SAC`; teste de contrato abstrato estendido por `PRICE`, `SAC` e um sistema americano de consumidor; `Prazo`/`Percentual`/`MathContext` no lugar de primitivos (`DQ-18`).
- [x] VI.4 Patterns (`DP-1…DP-9`) — Strategy, static factory e esqueleto de construção justificados na tabela abaixo; Builder e Template Method rejeitados.
- [x] VI.5 Java library API (`JA-1…JA-15`) — classes `final` e imutáveis, fábricas estáticas, auxiliares pacote-privados, Javadoc completo com limites, Java 8 puro, mudança aditiva.
- [x] VI.6 Kotlin API and functional style (`KA-1…KA-13`, `KF-1…KF-4`) — apenas delegação, `-Xexplicit-api=strict`, sem `data class`, sem estado global, KDoc.
- [x] VI.7 Architecture (`AR-1…AR-8`) — nada fora de `io.github.brasil4j.financas` e `io.github.brasil4j.kotlin.financas`; `ArchitectureTest` sem alteração; sem `java.lang.reflect`, logging ou `System.out` (`AR-8`).
- [x] VI.8 Test quality (`TQ-1…TQ-11`) — contrato abstrato (`TQ-3`), propriedades `n` em `1..1200` (`TQ-5`), vetores nomeados (`TQ-5`), exceções exatas (`TQ-6`), `*JarIT` (`TQ-7`), exemplos (`TQ-8`), PIT (`TQ-10`); sem relógio, sono ou rede (`TQ-11`).
- [x] VI.9 Independent review — tarefa dedicada (T045) com a checklist de 12 lentes por outro modelo, antes do merge.

## Design Decisions

| Topic | Decision | Alternatives rejected and why | Rule IDs |
| --- | --- | --- | --- |
| Clean code | Sobrecargas com `MetodoArredondamento` em vez de flag; enum `SistemaAmortizacao`; guardas de domínio no início de cada operação pública; constantes nomeadas para limites (`100000`, `90`, `10000`, `1200`, `180`) | `boolean pro_rata`/`boolean composto`; validação espalhada; números mágicos | `DQ-1…DQ-6` |
| SOLID | Seis responsabilidades separadas: tempo (`Prazo`/`ConvencaoDias`), matemática (`PotenciaFracionaria`), política de cálculo (`Juros`), motor (`MotorAmortizacao`), regra por parcela e valores validados | Uma classe `MatematicaFinanceira` com tudo (God type); `switch` por sistema | `DQ-7…DQ-11` |
| DRY / reuse | `taxaEfetiva` única alimenta fator, taxa equivalente e juros; `ConstrutorCronograma` único para Price e SAC; `ratear(PRIMEIRAS_PARCELAS)` no SAC; `AritmeticaMonetaria` para limites e arredondamento; soma/subtração via `somarMesmaMoeda` | Reimplementar arredondamento e rateio; duplicar o laço de parcelas em Price e SAC | `DQ-12…DQ-15` |
| No `double` | Todo resultado é `BigDecimal`; potência inteira por `BigDecimal.pow(int, MathContext)`; raiz `q`-ésima por Newton-Raphson; `double`/`StrictMath` só na estimativa inicial interna | `Math.pow` (inexato e não reprodutível); `BigDecimal.sqrt` (JDK 9+); biblioteca externa (`IV.2`) | `IV.1`, `IV.2`, `JA-7` |
| Java 8 e determinismo | `6` iterações fixas, estimativa por decomposição `10^floor(t)·10^frac(t)` com `StrictMath`; vetores congelados rodam em JDK 8 e 21 (`SC-001`) | Parada por convergência (ramo inalcançável, dependente do dado); `Math.pow` (pode variar entre JVMs) | `IV.1`, `TQ-5` |
| Patterns | **Strategy** (`MotorAmortizacao<T>`; `SistemaAmortizacao` como catálogo de estratégias nativas; regra de amortização por parcela interna); **Static factory** (`Prazo.fracao`, `Juros.com`, `ParcelaAmortizacao.de`, `CronogramaAmortizacao.de`); **Value object** imutável | Builder de cronograma (YAGNI, `DP-7`); Template Method com herança (`DQ-13`, preferir Strategy); Decorator sobre motor (sem demanda) | `DP-1`, `DP-2`, `DP-5`, `DP-7` |
| Reuse decisions | `Percentual` como taxa (já canônico, `> -100%` validado aqui); `MetodoArredondamento` retido no capital/principal; `Moeda` aberta; `PoliticaResiduo.PRIMEIRAS_PARCELAS` do rateio | Nova hierarquia de taxa; nova política de arredondamento; `double` para taxa | `DQ-15`, `DQ-18` |
| Public API impact | Aditivo: 7 novos tipos públicos; nenhum tipo publicado muda. Classe de compatibilidade: binária, fonte e comportamental **compatíveis** com `v0.2.0` | Alterar `Dinheiro` ou `Percentual` (gancho público `criarMesmoSubtipo`) | `JA-8…JA-10`, `DP-9` |
| Typed arithmetic | `Dinheiro` é selado por pacote; soma/subtração de `T` por `somarMesmaMoeda`/`subtrairMesmaMoeda` com cast `unchecked` isolado em `OperacoesTipadas` | Tornar `criarMesmoSubtipo` público; copiar o valor para `QuantiaMonetaria` (perde o subtipo) | `JA-1`, `VI.5` |
| Consumer extensibility | O consumidor implementa `MotorAmortizacao<T>` e valida o resultado pelas mesmas fábricas; usa `Juros.com(MathContext)`, `MetodoArredondamento` e `Moeda` próprios | Enum fechado sem contrato; motor exigindo herdar de classe da biblioteca | `DQ-16`, `VI.3` |
| Kotlin adapter | Arquivo novo `JurosAmortizacao.kt` com extensões puras e parâmetro `juros: Juros = Juros.PADRAO`; sem `data class`; nomes que não sombreiam membros Java | Editar `Financas.kt` (conflito com a Spec 012); reimplementar fórmulas em Kotlin (`KA-1`) | `KA-1…KA-13`, `KF-1…KF-4` |
| Architecture | Tudo em `io.github.brasil4j.financas` (só JDK): **impacto zero no `ArchitectureTest`**; nenhum pacote novo; `docs/arquitetura.md` só atualiza a linha de `financas` | Subpacote `financas.juros` (exigiria atualizar tabela e ArchUnit sem ganho) | `AR-1…AR-8` |
| Test strategy | Vetores congelados de `research.md`; contrato abstrato `MotorAmortizacaoContractTest` estendido por `PRICE`, `SAC` e o sistema americano do consumidor; propriedades em `n` `1..1200`, taxas `0..10%`, principais `0.01..10^9`; `*JarIT` Java e Kotlin; PIT sem suítes de equivalência pesadas | Testar só `n = 12`; assertar campos privados; `Thread.sleep`/relógio | `TQ-1…TQ-11` |
| Provenance | `F-24` (juros/equivalência) e `F-25` (Price/SAC) `CONVENCAO_TECNICA`; texto público diz "convenção" e nunca "oficial"; calendário e índices ficam com o consumidor | Citar ANBIMA/Bacen sem documento confirmado | `V.2`, `V.5`, `V.6` |
| Delivery order | Implementação só após o merge da Spec 012 em `develop` e rebase da branch; arquivos novos separados (`JurosAmortizacao.kt`, testes próprios) para minimizar conflito; `README`, `CHANGELOG`, `docs/*` recebem blocos acrescentados | Implementar em paralelo com a 012 e resolver conflitos de documentação duas vezes | `VII.1`, `VII.2` |

## Project Structure

### Documentation (this feature)

```text
specs/013-juros-amortizacao/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/api.md
├── checklists/requirements.md
├── tasks.md
└── analysis.md
```

### Source Code (repository root)

```text
brasil4j-core/src/main/java/io/github/brasil4j/financas/
├── Prazo.java, ConvencaoDias.java, Juros.java
├── MotorAmortizacao.java, SistemaAmortizacao.java
├── ParcelaAmortizacao.java, CronogramaAmortizacao.java
└── (pacote-privados) PotenciaFracionaria.java, MotorPrice.java, MotorSac.java,
    ConstrutorCronograma.java, OperacoesTipadas.java
brasil4j-core/src/test/java/io/github/brasil4j/financas/
brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/financas/JurosAmortizacao.kt
brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/financas/
brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/JurosAmortizacaoExemplosTest.java
brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/JurosAmortizacaoKotlinExemplosTest.kt
```

**Structure Decision**: Evolução aditiva do pacote `io.github.brasil4j.financas` e de um arquivo novo em `kotlin.financas`, mantendo a dependência única para os consumidores (`AR-1`, `AR-2`, `AR-5`).

## Complexity Tracking

Sem violações da constituição. Riscos conhecidos e tratados: (1) cast `unchecked` em `OperacoesTipadas`, isolado e coberto por testes; (2) convergência da raiz `q`-ésima, demonstrada em `research.md` D3 e testada com resíduo `x^q ≈ z`; (3) cronograma Price degenerado quando a prestação arredondada não excede os juros, aceito e documentado (questão aberta ao mantenedor, `research.md` D7).
