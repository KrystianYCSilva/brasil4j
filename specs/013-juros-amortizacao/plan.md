# Implementation Plan: Juros, equivalência de taxas e amortização (Price e SAC)

**Branch**: `feature/013-juros-amortizacao` | **Date**: 2026-11-28 (revisado após a revisão Codex e as decisões do mantenedor) | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/013-juros-amortizacao/spec.md`

## Summary

Terceira entrega do contexto `financas` (Spec 013). Tudo fica em `brasil4j-core`:

- `Prazo` e `ConvencaoDias`.
- A regra de domínio substituível `RegraDominio<T>` (existente desde a Spec 015, reusada; não é tipo novo).
- `Juros`: fatores simples e compostos, taxas proporcional e equivalente, fator e taxa acumulados, e aplicação monetária genérica em `<T extends Dinheiro>`.
  - Todo fator e taxa é **corretamente arredondado**, em todos os modos.
  - A aplicação monetária é definida como a taxa `Percentual` publicada aplicada sobre o capital.
- Amortização: o contrato extensível `MotorAmortizacao<T>`, os sistemas `PRICE` e `SAC` e a fábrica `SistemaAmortizacao.price(regra)`.
  - Os valores `ParcelaAmortizacao<T>` e `CronogramaAmortizacao<T>` validam as invariantes universais.
  - A prestação Price é o racional exato, arredondado uma vez.

Os resultados não usam `double`, e o arredondamento correto torna os resultados idênticos em JDK 8 e 21 por construção. Todos os limites e rejeições decididos são **padrões seguros substituíveis** (`research.md` D17). As extensões Kotlin ficam em arquivo novo e os exemplos em `brasil4j-exemplos`. A implementação só começa após a integração das Specs 012 e **015** em `develop` e usa os nomes da API pós-015 (nulos como `NullPointerException` em `financas`, mensagens estáticas, `Moeda` determinística, fábricas `Moeda.de`/`deIso`/`deJdk` e `MetodoArredondamento.deModoJdk`, `RegraDominio` e `LimitesMonetarios` existentes).

## Technical Context

**Language/Version**: Java 8 core (bytecode 52, JDK 8/21) + Kotlin adapter (`-Xexplicit-api=strict`, `jvmTarget = 1.8`)

**Primary Dependencies**: Nenhuma em `brasil4j-core` (`AR-1`); `kotlin-stdlib` em `brasil4j-kotlin` (`AR-2`)

**Testing**: JUnit Jupiter + ArchUnit, JaCoCo (`>= 90%` linhas / `>= 85%` branches), PIT (`-Pmutation`, limiar `90` desde a Spec 015), japicmp contra a última tag de release, `*JarIT` (`.context/standards/testing.md`)

**Target Platform**: JVM library (JDK 8 e JDK 21)

**Project Type**: library (`brasil4j-core`, `brasil4j-kotlin`, `brasil4j-exemplos`)

**Performance Goals**:
- Vetores, propriedades, cronogramas de `1200` parcelas e séries de `10000` taxas decidem na precisão inicial, em milissegundos. A prestação Price exata leva `25–36 ms` no pior `n`.
- O pior caso teórico do caminho exato de arredondamento, só para entradas adversárias, é limitado pela regra de prazo padrão a `~0,9 s`. O custo de ampliar a regra está documentado em `research.md` D2.

**Constraints**:
- Mudança aditiva, compatível em fonte, binário e comportamento com a última tag.
- Sem API do JDK 9+ (`BigDecimal.sqrt`, `List.of`); sem `BigDecimal.pow(int, MathContext)`.
- Zero dependências externas em `brasil4j-core`; `financas` não depende de `identidade` (`AR-5`).

**Scale/Scope**: 7 novos tipos públicos em `io.github.brasil4j.financas` (`Prazo`, `ConvencaoDias`, `Juros`, `MotorAmortizacao`, `SistemaAmortizacao`, `ParcelaAmortizacao`, `CronogramaAmortizacao`), 6 auxiliares pacote-privados e um arquivo Kotlin de extensões

## Constitution Check

- [x] I. SDD (`I.1`–`I.3`):
  - Spec com esclarecimentos, pesquisa, modelo, contrato, plano, tarefas e análise pré-código.
  - Revisão independente do plano (Codex, REPROVA) resolvida e disposição registrada em `research.md` D16; análise reexecutada (`analysis.md`).
  - Impacto aditivo (`I.2`); Design Quality Gate e Design Decisions abaixo (`I.3`).
- [x] II. DDD (`II.1`–`II.3`):
  - Valores imutáveis guardam as invariantes universais (`II.1`).
  - Calendário, feriados, ajustes de datas e índices ficam com o consumidor; limites de negócio são regras substituíveis (`II.2`).
  - Sem contexto novo nem dependência de `identidade` (`II.3`, `AR-5`).
- [x] III. TDD (`III.1`–`III.3`): RED/GREEN por comportamento; vetores congelados só após o gate pré-código repetido (T007); `*JarIT` Java e Kotlin.
- [x] IV. Platform (`IV.1`–`IV.6`):
  - Java 8 + bytecode 52; semente `strictfp` para o JDK 8.
  - Só JDK no runtime; JaCoCo `>= 90/85`; japicmp contra a última tag; PIT `>= 90`; DocLint e Dokka.
- [x] V. Provenance (`V.1`–`V.6`):
  - `F-25`/`F-26` `CONVENCAO_TECNICA`; o localizador B3 é conferido antes de citar e nunca como "oficial" (`V.5`).
  - Limites e rejeições são padrões substituíveis (`V.6`); mensagens sem eco (`V.4`).
  - O eco de moeda preexistente em `Dinheiro.exigirMesmaMoeda` é contornado na 013 e registrado.
- [x] VI. Design and test quality: ver o gate abaixo.
- [x] VII. Delivery (`VII.1`–`VII.4`): branch `feature/013-juros-amortizacao` a partir de `develop`, PR para `develop` com todos os checks, `CHANGELOG.md`.

### Design Quality Gate (VI — lenses from `.context/standards/review-checklist.md`)

- [x] VI.1 Clean code and SOLID (`DQ-1…DQ-11`):
  - Tipos de responsabilidade única: tempo, regra, cálculo, motor, valores.
  - Guardas antes do caminho feliz.
  - Nenhum `boolean` de modo: o caso degenerado é uma regra, não um `boolean aceitarDegenerado`.
  - Sem `switch` por sistema.
- [x] VI.2 DRY / KISS / YAGNI / reuse (`DQ-12…DQ-15`):
  - Monetário = `Percentual.aplicarSobre`/`acrescentarEm`.
  - Prestação = `AritmeticaMonetaria.dividirExato`.
  - Rateio = `ratearEscalado(PRIMEIRAS_PARCELAS)` no SAC e no Price à taxa zero.
  - Validação de `MathContext` extraída e compartilhada com `CalculadoraFinanceira`.
  - Sem Strategy de algoritmo de juros (YAGNI, `D17`).
- [x] VI.3 Contracts and extensibility (`DQ-16…DQ-18`):
  - `MotorAmortizacao<T>`, `RegraDominio<T>` e as fábricas públicas são usadas pelos próprios motores.
  - Toda regra padrão é substituível e tem teste de contrato com o padrão e uma customização de consumidor (`SC-004`).
- [x] VI.4 Patterns (`DP-1…DP-9`): Strategy (motor), Specification/regra componível (`RegraDominio`), static factory, *withers* imutáveis e value object, todos justificados na tabela; Builder mutável e Template Method rejeitados.
- [x] VI.5 Java library API (`JA-1…JA-15`): nulos → `NullPointerException` com mensagem estática (`JA-5`), demais inválidos → `IllegalArgumentException` (`JA-6`); `final`, imutáveis, auxiliares pacote-privados; `default` de `RegraDominio.e` justificado (`JA-11`); Javadoc com limites, padrões e custo; aditiva.
- [x] VI.6 Kotlin API and functional style (`KA-1…KA-13`, `KF-1…KF-4`): delegação; sobrecargas para política explícita e motor do consumidor; evolução só por sobrecarga (`KA-6`); sem `data class`.
- [x] VI.7 Architecture (`AR-1…AR-8`): nada fora de `financas`/`kotlin.financas`; nenhum import de `identidade` (`ValidationRule` não reusada, `D17`); `ArchitectureTest` sem alteração.
- [x] VI.8 Test quality (`TQ-1…TQ-11`):
  - Contrato abstrato do motor, sem regra específica do Price.
  - Contratos de `RegraDominio` e das regras de `Juros`.
  - Propriedades com oráculo independente; vetores nomeados; exceções exatas; caracterização antes da extração (`TQ-2`); `*JarIT`; PIT.
- [x] VI.9 Independent review: revisão do plano feita (Codex, REPROVA → resolvida, D16); revisão de código dedicada antes do merge (T059).

## Design Decisions

| Topic | Decision | Alternatives rejected and why | Rule IDs |
| --- | --- | --- | --- |
| Clean code | Sobrecargas com `MetodoArredondamento`; regras como objetos; guardas no início; constantes nomeadas (`36600`, `1000`, `90`, `10000`, `1200`, `180`) | Flags `boolean`; validação espalhada; números mágicos | `DQ-1…DQ-6` |
| SOLID | Responsabilidades separadas: tempo (`Prazo`/`ConvencaoDias`), regra (`RegraDominio`), matemática (`PotenciaFracionaria`), política de cálculo (`Juros`), motor, regra por parcela, valores | God type `MatematicaFinanceira`; `switch` por sistema | `DQ-7…DQ-11` |
| Correção numérica | Arredondamento correto: envoltória com potências `FLOOR`/`CEILING`, Newton só como candidato verificado, decisão por monotonicidade e comparação exata com `w` dobrando; Price e série por racionais exatos (`research.md` D3, D6, D7) | `6` iterações fixas e um arredondamento final (contraexemplo `10^-40`); `expm1/log1p`; `P/Σv^k` em precisão finita | `IV.1`, `III.2`, `VI.2` |
| No `double` | `double` só na semente e no pré-filtro de magnitude (`strictfp`/`StrictMath`), nunca no resultado | `Math.pow`; `BigDecimal.sqrt` (JDK 9+); `pow(int, MathContext)` | `IV.1`, `JA-7` |
| Determinismo | Consequência do contrato (resultado único); vetores congelados nos dois JDKs | Confiar em iterações fixas e no comportamento de `double` | `IV.1`, `TQ-5` |
| Extensibilidade (decisão do mantenedor) | Limites e rejeições como `RegraDominio` padrão substituível: prazo (`Juros.comRegraPrazo`), fator simples (`comRegraFatorSimples`), Price degenerado (`SistemaAmortizacao.price(regra)`); invariantes universais e tetos de representação fixos | Travas fixas; `boolean`; enum fechado de políticas; reusar `ValidationRule` (acopla `identidade`, `AR-5`) | `DQ-8`, `DQ-16`, `V.6`, `AR-5` |
| DRY / reuse | Monetário pelo `Percentual` publicado; `dividirExato`; `ratearEscalado`; `ValidacaoContexto` compartilhada; laço único `ConstrutorCronograma` | Rota nova em `AritmeticaMonetaria`; duplicar validação de contexto; duplicar laço | `DQ-12…DQ-15` |
| Patterns | **Strategy** (`MotorAmortizacao<T>`); **Specification** componível (`RegraDominio`); **Static factory** (`Prazo.fracao`, `Juros.com`, `SistemaAmortizacao.price`, fábricas de valores); ***Withers* imutáveis** em `Juros`; **Value object** | Builder mutável (três opções independentes, `DQ-14`); Template Method público (`DQ-13`); Decorator de motor (sem demanda) | `DP-1`, `DP-2`, `DP-5`, `DP-7` |
| Reuse decisions | `Percentual` como taxa; `MetodoArredondamento` retido; `PoliticaResiduo.PRIMEIRAS_PARCELAS`; `CalculadoraFinanceira` como caminho de fórmulas do consumidor | Nova hierarquia de taxa; Strategy de algoritmo de juros (YAGNI) | `DQ-15`, `DQ-18` |
| Public API impact | Aditivo: 7 novos tipos públicos (`RegraDominio` é reusada da Spec 015); nenhum tipo publicado muda; `CalculadoraFinanceira` mantém comportamento e mensagens. Compatível em binário, fonte e comportamento com a última tag | Alterar `Dinheiro`/`Percentual`; corrigir a mensagem de `exigirMesmaMoeda` aqui (mudança comportamental da 008, fora do escopo) | `JA-6`, `JA-8…JA-10` |
| Typed arithmetic | Moeda validada primeiro com mensagem estática própria; recriação pelo receptor (`criarMesmoSubtipo`); cast isolado em `OperacoesTipadas` | `somarMesmaMoeda` (eco de moeda e subtipo canônico indireto); tornar `criarMesmoSubtipo` público | `JA-1`, `V.4` |
| Consumer extensibility | Motor próprio via `MotorAmortizacao<T>` + fábricas públicas; regras próprias via `RegraDominio`; `Juros` com `MathContext` e regras injetados | Exigir herdar de classe da biblioteca | `DQ-16`, `VI.3` |
| Kotlin adapter | `JurosAmortizacao.kt`: extensões com `juros: Juros = Juros.PADRAO` e sobrecargas com `arredondamento`; `amortizar(motor, ...)`; evolução só por sobrecarga | Editar `Financas.kt` (conflito com a 012); novos parâmetros com default (`KA-6`) | `KA-1…KA-13` |
| Architecture | Tudo em `io.github.brasil4j.financas`; impacto zero no `ArchitectureTest` | Subpacote `financas.juros`; bloco compartilhado para `RegraDominio` (sem segundo contexto consumidor) | `AR-1…AR-8` |
| Test strategy | Vetores de `research.md`, congelados após T007; contratos abstratos para `MotorAmortizacao` (`PRICE`, `SAC`, Price tolerante, americano) e `RegraDominio`; testes de cada regra padrão + customização; propriedades com oráculo; `*JarIT`; PIT sem `*EquivalenceTest` | Testar só `n = 12`; assertar estado privado | `TQ-1…TQ-11` |
| Provenance | `F-25`/`F-26` `CONVENCAO_TECNICA`; localizador B3 conferido na T056; "convenção", nunca "oficial" | Citar ANBIMA/Bacen/B3 sem documento conferido | `V.2`, `V.5`, `V.6` |
| Delivery order | Implementação após o merge das Specs 012 e 015 e o rebase, com os nomes pós-015; gate pré-código repetido antes de congelar vetores; gates e análise repetidos após a última correção | Implementar em paralelo à 012 | `VII.1`, `VII.2` |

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
├── Prazo.java, ConvencaoDias.java, Juros.java   (RegraDominio.java já existe: Spec 015)
├── MotorAmortizacao.java, SistemaAmortizacao.java
├── ParcelaAmortizacao.java, CronogramaAmortizacao.java
└── (pacote-privados) PotenciaFracionaria.java, ValidacaoContexto.java, MotorPrice.java,
    MotorSac.java, ConstrutorCronograma.java, OperacoesTipadas.java
brasil4j-core/src/test/java/io/github/brasil4j/financas/
brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/financas/JurosAmortizacao.kt
brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/financas/
brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java/JurosAmortizacaoExemplosTest.java
brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin/JurosAmortizacaoKotlinExemplosTest.kt
```

**Structure Decision**: Evolução aditiva de `io.github.brasil4j.financas` e um arquivo novo em `kotlin.financas` (`AR-1`, `AR-2`, `AR-5`).

## Complexity Tracking

Sem violações da constituição. Riscos conhecidos e tratamento:

1. **Complexidade do arredondamento correto (D3)**: o algoritmo é isolado em `PotenciaFracionaria` e dividido em passos testáveis (potência dirigida, raiz verificada, decisão, comparação exata, guarda). O ramo de verificação falha é alcançável por teste e não há ramo inalcançável. A complexidade fica `<= 10` por método.
2. **Custo de pior caso do caminho exato**: limitado pela regra de prazo padrão; o custo de ampliar a regra está documentado (D2).
3. **Cast `unchecked`** em `OperacoesTipadas`: isolado, com recriação pelo receptor e coberto nos quatro subtipos.
4. **Extração de `ValidacaoContexto`**: precedida de caracterização das mensagens de `CalculadoraFinanceira` (`TQ-2`).
5. **Regras do consumidor**: são código externo (exceções propagam e as mensagens são responsabilidade de quem as cria, documentado). As invariantes universais nas fábricas impedem um cronograma inválido, qualquer que seja a regra.
