# Implementation Plan: Formatação monetária determinística (pt-BR, SPED, CNAB) e valor por extenso

**Branch**: `feature/012-formatacao-extenso-monetario` | **Date**: 2026-11-28 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/012-formatacao-extenso-monetario/spec.md`

## Summary

Implementar a terceira entrega do contexto `financas` (`Spec 012`): os contratos funcionais públicos `ApresentacaoMonetaria` e `LeitorMonetario`, `FormatadorMonetario` (com `Builder` e leitura por moldura exata sobre `BigInteger` até 38 dígitos significativos), `FormatadorPosicionalMonetario` (largura fixa `1..64` sobre `BigInteger`) e `ExtensoMonetario` (`VocabularioMoedaExtenso` indexado por `(codigo, casasDecimais)`, `GeneroGramatical`, `ModoNegativoExtenso`, `SufixoSubunidadeIsolada`) em `brasil4j-core`, além de extensões Kotlin explícitas e suítes de exemplos em `brasil4j-exemplos`.

## Technical Context

**Language/Version**: Java 8 core (bytecode 52, JDK 8/21) + Kotlin adapter (`-Xexplicit-api=strict`, `jvmTarget = 1.8`)

**Primary Dependencies**: Nenhuma em `brasil4j-core` (`AR-1`); `kotlin-stdlib` em `brasil4j-kotlin` (`AR-2`)

**Testing**: JUnit Jupiter + ArchUnit (`ArchitectureTest`), JaCoCo (`>= 90%` linhas / `>= 85%` branches), PIT mutation (`-Pmutation`, `>= 89%` em `brasil4j-core/pom.xml`), `japicmp`, `*JarIT` (`.context/standards/testing.md`)

**Target Platform**: JVM library (JDK 8 e JDK 21)

**Project Type**: library (`brasil4j-core`, `brasil4j-kotlin`, `brasil4j-exemplos`)

**Performance Goals**: Teto anti-DoS `length <= 128` antes de varredura; zero `DecimalFormat`, `String.format`, `Character.isDigit`, `Locale` implícito ou `Pattern` por chamada

**Constraints**: Mudança puramente aditiva (14 novos tipos públicos incluindo `FormatadorMonetario.Builder`), 100% compatível em fonte, binário e comportamento; zero modificação nas classes de `Spec 008` e `Spec 011` em `brasil4j-core`

**Scale/Scope**: `io.github.brasil4j.financas` e `io.github.brasil4j.kotlin.financas`

## Constitution Check

*Nota: itens de execução de código/build são marcados após verificação final em `T014`.*

- [x] I. SDD (I.1–I.3): spec, pesquisa, modelo, contrato, plano, tarefas e análise pré-código concluídos e revisados pelo Claude.
- [x] II. DDD (II.1–II.3): apresentação e leitura operam sobre contratos públicos de `Dinheiro` e `Moeda` (`AR-5`).
- [x] III. TDD (III.1–III.3): uma invariante por ciclo red/green/refactor + testes pelos JARs empacotados em Java e Kotlin.
- [x] IV. Platform (IV.1–IV.6): Java 8 + bytecode 52, JDK 8/21, JaCoCo >= 90/85, `japicmp` contra `v0.2.0`, PIT `>= 89%`, DocLint e Dokka limpos.
- [x] V. Provenance (V.1–V.6): apresentação validada antes de normalizar (`V.3`), diagnósticos sem entrada/saída (`V.4`), `F-22` e `F-23` registrados em `docs/fontes.md` (`V.5`), opções restritas não ativas por padrão (`V.6`).
- [x] VII. Delivery (VII.1–VII.4): branch `feature/012-formatacao-extenso-monetario`, `CHANGELOG.md` e todos os checks locais verdes.

### Design Quality Gate (VI — lenses from `.context/standards/review-checklist.md`)

- [x] VI.1 Clean code and SOLID (`DQ-1…DQ-11`) — 7 enums semânticos no lugar de booleanos; classes pequenas com responsabilidade única.
- [x] VI.2 DRY / KISS / YAGNI / reuse (`DQ-12…DQ-15`) — sobrecargas `lerReais/lerDolares/lerEuros` consolidadas como `default` em `LeitorMonetario`; construção via `Dinheiro.exato(BigDecimal, Moeda, MetodoArredondamento)`.
- [x] VI.3 Contracts and extensibility (`DQ-16…DQ-18`) — contratos públicos `ApresentacaoMonetaria` e `LeitorMonetario` + `VocabularioMoedaExtenso` injetável.
- [x] VI.4 Patterns (`DP-1…DP-9`) — padrões listados em Design Decisions.
- [x] VI.5 Java library API (`JA-1…JA-15`) — 14 tipos públicos imutáveis (`final`), caminho por `BigInteger` até 38 dígitos sem `ArithmeticException`.
- [x] VI.6 Kotlin API and functional style (`KA-1…KA-13`, `KF-1…KF-4`) — `-Xexplicit-api=strict`, receptor `LeitorMonetario`/`ApresentacaoMonetaria` (`KF-3`), `largura` obrigatória no posicional.
- [x] VI.7 Architecture (`AR-1…AR-8`) — conferido por `ArchitectureTest`.
- [x] VI.8 Test quality (`TQ-1…TQ-11`) — `ApresentacaoMonetariaContractTest` e `LeitorMonetarioContractTest` (incluindo exemplos estilo consumidor), `@ParameterizedTest` e PIT `>= 89%`.
- [x] VI.9 Independent LLM review — Rodada 1 (plano, Claude: 21 achados) e Rodada 2 (código, Codex: 4 achados corrigidos com TDD).

## Design Decisions

> Revisão 5 (Codex e Claude): `SPED` sem sinal, repertório portável em `VocabularioMoedaExtenso`, validação do tipo nos atalhos de `LeitorMonetario`, escala posicional documentada e `"zero reais"` como convenção da biblioteca. Ver `analysis.md`, seção 5.

| Topic | Decision | Alternatives rejected and why | Rule IDs |
| --- | --- | --- | --- |
| Clean code | 7 enums semânticos; verificação ASCII manual `'0' <= c && c <= '9'`; mensagens estáticas sem ecoar entrada (`V.4`) | Booleanos de modo; `Character.isDigit` (aceita dígitos não ASCII); `String.format` dependente de `Locale` | `DQ-1…DQ-6`, `V.4` |
| DRY / KISS / YAGNI / reuse | Centralizar 7 sobrecargas `ler*` como `default` em `LeitorMonetario`; usar `getValor().unscaledValue()` (`BigInteger`) e `Dinheiro.exato(new BigDecimal(unscaled, casas), ...)` | Duplicar 8 métodos `ler*` em cada formatador; usar `deUnidadesMinimas(long)` (estoura acima de 19 dígitos) | `DQ-12…DQ-15` |
| Java OO shape | 4 classes `final` imutáveis + `FormatadorMonetario.Builder` de configuração explícita; `VocabularioMoedaExtenso` indexado por `(codigo, casasDecimais)` | Indexar vocabulário apenas por `codigo` (colidiria `BRL/2` com `BRL/3`) | `JA-1…JA-7` |
| Kotlin adapter and functional style | Parametrizar `String.lerReais/lerDolares/lerEuros/lerMoeda` por `LeitorMonetario` (`KF-3`) e exigir `largura: Int` explícita nas funções `*Posicional` | `largura: Int = this.length` (anulava validação de largura CNAB) ou fixar tipo concreto `FormatadorMonetario` | `KA-1…KA-8`, `KF-1…KF-4` |
| Responsibilities and types | Separar `ApresentacaoMonetaria`, `LeitorMonetario`, `FormatadorMonetario`, `FormatadorPosicionalMonetario` e `ExtensoMonetario` | Classe única acumulada com métodos não aplicáveis (quebrando ISP/LSP) | `DQ-7…DQ-11` |
| Patterns | **Strategy** (`ApresentacaoMonetaria`, `LeitorMonetario`), **Builder** (`FormatadorMonetario.Builder`) | `DecimalFormat` / `NumberFormat` (diverge em `U+00A0` entre JDK 8 e JDK 21) | `DP-1…DP-9` |
| Public API impact | Puramente aditivo: 14 tipos públicos novos em `io.github.brasil4j.financas` (2 interfaces funcionais, 7 enums, 4 classes `final`, 1 `Builder` público) + extensões Kotlin | Alterar tipos ou métodos publicados nas Specs `008` e `011` | `JA-8…JA-14`, `KA-4…KA-12` |
| Consumer extensibility | Consumidor implementa `ApresentacaoMonetaria` / `LeitorMonetario` ou registra/sobrescreve `VocabularioMoedaExtenso` e `SufixoSubunidadeIsolada` | Restringir extenso apenas a `Real` fixo | `DQ-16…DQ-18`, `V.6` |
| Architecture | Integralmente dentro de `io.github.brasil4j.financas` (depende só do JDK) e `io.github.brasil4j.kotlin.financas` | Dependências externas de formatação ou localização | `AR-1…AR-8` |
| Test strategy | `ApresentacaoMonetariaContractTest` (com `valoresForaDoDominio()`) e `LeitorMonetarioContractTest` + implementações de consumidor (`TQ-3`), vetores parametrizados (`TQ-5`), paridade byte a byte JDK 8/21 e PIT `>= 89%` | Omitir vetores de 19/38/39 dígitos ou símbolos com dígitos/parênteses | `TQ-1…TQ-11` |

## Project Structure

### Documentation (this feature)

```text
specs/012-formatacao-extenso-monetario/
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
├── ApresentacaoMonetaria.java
├── LeitorMonetario.java
├── ExibicaoSimboloMonetario.java
├── AgrupamentoMilharMonetario.java
├── SeparadorDecimalMonetario.java
├── FormatoNegativoMonetario.java
├── FormatadorMonetario.java
├── FormatadorPosicionalMonetario.java
├── GeneroGramatical.java
├── ModoNegativoExtenso.java
├── SufixoSubunidadeIsolada.java
├── VocabularioMoedaExtenso.java
└── ExtensoMonetario.java

brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/financas/
└── Financas.kt

brasil4j-exemplos/src/test/
├── java/io/github/brasil4j/exemplos/java/FormatacaoExtensoExemplosTest.java
└── kotlin/io/github/brasil4j/exemplos/kotlin/FormatacaoExtensoKotlinExemplosTest.kt
```

**Structure Decision**: Adição isolada em `io.github.brasil4j.financas` e `Financas.kt` sem tocar nas classes existentes de `Spec 008` e `Spec 011`.
