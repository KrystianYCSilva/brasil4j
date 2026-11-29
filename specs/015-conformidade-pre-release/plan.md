# Implementation Plan: Conformidade de contratos antes da v0.3.0

**Branch**: `feature/015-conformidade-pre-release` | **Date**: 2026-11-28 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/015-conformidade-pre-release/spec.md`

## Summary

Fechar, antes da tag `v0.3.0`, as lacunas de arquitetura e design de `io.github.brasil4j.financas` (nunca publicado) e duas adições em `geografia`: determinismo JDK 8/21 de símbolo e `Moeda.deJdk`; mensagens estáticas e `NullPointerException` uniforme; assinaturas fechadas (`Optional`, `FormatoNegativoMonetario.REJEITADO`, nomes `deX`, sobrecargas Kotlin, `AnalisadorMonetario` extraído); extensibilidade (`ConversaoMonetaria`, `CriterioResiduo`, `RegraDominio<String>` para o símbolo, limites classificados e políticas injetáveis); contratos de teste; proveniência e governança; `Uf.fromSigla`. Nenhum código de produção é escrito por este passo de especificação.

## Technical Context

**Language/Version**: Java 8 core (bytecode 52, JDK 8/21) + Kotlin adapter (`-Xexplicit-api=strict`, `jvmTarget = 1.8`)

**Primary Dependencies**: nenhuma em `brasil4j-core` (`AR-1`); `kotlin-stdlib` em `brasil4j-kotlin` (`AR-2`)

**Testing**: JUnit Jupiter, ArchUnit, JaCoCo, PIT (`-Pmutation`, limiar `89`), japicmp, `*JarIT` (`.context/standards/testing.md`)

**Target Platform**: biblioteca JVM (Maven Central)

**Project Type**: library (`brasil4j-core`, `brasil4j-kotlin`, `brasil4j-exemplos`)

**Performance Goals**: N/A; limites e complexidades preservados (`O(n log n)` em rateio)

**Constraints**: `financas` livre para mudar (ausente em `v0.2.0`); `geografia` só aditivo (`JA-10`); `ArchitectureTest` (`financas` depende só do JDK, `AR-5`); PIT global `>= 89%`; sem `java.util.logging`, `System.out` ou reflexão (`AR-8`)

**Scale/Scope**: `io.github.brasil4j.financas` (~35 tipos), `io.github.brasil4j.geografia.Uf`, `trabalhista.ctps.CtpsProfile`, `io.github.brasil4j.kotlin.financas`, testes, `brasil4j-exemplos`, `docs/fontes.md`, `specs/008.../plan.md`

## Constitution Check

*GATE: avaliado antes da pesquisa e reavaliado após o desenho (2026-11-28). Itens de execução são marcados em T073–T076.*

- [x] I. SDD (I.1–I.3): spec, plano, pesquisa, modelo, contrato, tarefas e análise de consistência (relatada no resumo da rodada, sem `analysis.md`); impacto e compatibilidade em `contracts/api.md` §11.
- [x] II. DDD (II.1–II.3): regras permanecem no tipo que detém a invariante (`Moeda`, `Dinheiro`); `financas` não depende de `identidade` (`RegraDominio` é própria).
- [ ] III. TDD (III.1–III.3): ciclos red/green/refactor e caracterização antes de cada refactor planejados em `tasks.md`; marcado na execução.
- [ ] IV. Platform (IV.1–IV.6): JDK 8/21, JaCoCo, japicmp vs `v0.2.0`, PIT, DocLint/Dokka; marcado em T073–T076.
- [x] V. Provenance (V.1–V.6): US6 remove afirmações indevidas (`V.5`); nenhuma regra nova de domínio é criada; `F-24` (DDD) entra como `CONVENCAO_TECNICA`.
- [x] VII. Delivery (VII.1–VII.4): `feature/015-conformidade-pre-release` a partir de `develop`; PR com checks; `CHANGELOG.md` (T069).

### Design Quality Gate (VI — lenses de `.context/standards/review-checklist.md`)

- [x] VI.1 Clean code e SOLID (`DQ-1…DQ-11`): booleano de modo vira enum (`DQ-4`); `null` como sinal vira `Optional` (`DQ-5`); formatador dividido (`DQ-7`); despacho duplicado unificado (`DQ-8`); nomes `deX` (`DQ-1`).
- [x] VI.2 DRY/KISS/YAGNI (`DQ-12…DQ-15`): `CriterioResiduo` reaproveita o laço comum de resíduo (3 usos reais); `ModoApuracaoProgressiva` e métodos de divisor rejeitados (`DP-7`); `arredondarParaMoeda` unifica 4 cópias.
- [x] VI.3 Contratos e extensibilidade (`DQ-16…DQ-18`): `ConversaoMonetaria`, `CriterioResiduo`, `RegraDominio`; `TaxaCambio` e `PoliticaResiduo` as implementam com os mesmos blocos públicos; contratos de teste com consumidor.
- [x] VI.4 Patterns (`DP-1…DP-9`): ver Design Decisions.
- [x] VI.5 API Java (`JA-1…JA-15`): `Optional`, `requireNonNull`, interfaces `@FunctionalInterface` pequenas, `LimitesMonetarios` `final`; `default` de `RegraDominio.e` justificado (`JA-11`).
- [x] VI.6 Kotlin (`KA-1…KA-13`, `KF-1…KF-4`): sobrecargas no lugar de padrões (`KA-6`); adaptador só delega (`KA-1`).
- [x] VI.7 Arquitetura (`AR-1…AR-9`): nenhum pacote novo; `ArchitectureTest` já cobre `financas` só-JDK; `CtpsProfile` continua só JDK + `geografia.Uf` (`AR-9`).
- [x] VI.8 Qualidade de testes (`TQ-1…TQ-11`): 4 contratos abstratos, caracterização do formatador e da aritmética antes da extração, fronteiras `N/N+1`, mensagens exatas, paridade JDK, teste turco com `@ResourceLock`.
- [ ] VI.9 Revisão independente por outro modelo antes do PR (`T077`).

## Design Decisions

| ID | Tópico | Decisão | Alternativas rejeitadas e por quê | Regras |
| --- | --- | --- | --- | --- |
| D-01 | Símbolo em `deJdk` | Tabela fixa (canônicas `BRL/USD/EUR` a `2` casas; senão o código); `deJdk` nomeado `de` + origem | Exigir símbolo explícito (duplica `Moeda.de`); ler `getSymbol(Locale)` (não determinístico, R1) | `DQ-14`, `IV.1` |
| D-02 | Validação de símbolo | Repertório explícito por faixas (data-model M2) + invariantes fixas + `RegraDominio<String>` injetável (`REGRA_SIMBOLO_PADRAO`, componível por `e`); padrão mais estrito que o atual fora dos blocos listados, ampliável pelo consumidor | Manter `Character.getType` (muda com o Unicode do JDK); só lista fechada sem injeção (reduz personalização, viola `DQ-16`) | `VI.3`, `DQ-8`, `DQ-16` |
| D-03 | Nulos | `Objects.requireNonNull(x, "msg estática")` em toda a superfície; `IAE` para o restante; `Moeda.mesmaMoeda` aceita nulo | Helper `Exigir.naoNulo` (reinventa JDK, `DQ-12`); manter `IAE` (contraria `JA-5`) | `JA-5`, `JA-6`, `V.4` |
| D-04 | Nomes | Convenção `deX` para fábricas; lista fechada em `contracts/api.md` §1; constante `ABNT_NBR_5891` mantida (Clarificação Q1; Javadoc "desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14)") | Renomear a constante (130 ocorrências; decisão do mantenedor) | `DQ-1`, `V.5` |
| D-05 | `RegraDominio<T>` | Contrato **idêntico ao da Spec 013** (`Optional<String> verificar(T)`, `de(Predicate, String)`, `aceitarTudo()`, `e(...)`) em `financas`; **definida aqui para a 013 construir sobre ela sem alteração**; usada para símbolo, itens e faixas | `ValidationRule`/`Rejection` de `identidade` (viola `AR-5`); `boolean aceita(T)` (sem mensagem, diverge da 013); `Predicate` direto (não nomeia o papel) | `DQ-10`, `DQ-16`, `AR-5` |
| D-06 | Modo de apuração progressiva | `ModoApuracaoProgressiva` segue enum fechado; resíduo da reconciliação via `CriterioResiduo` | Interface de modo (expõe internos; só duas definições matemáticas) | `DP-7`, `DP-8` |
| D-07 | Kotlin | Sobrecargas explícitas, sem padrões em API pública | `@JvmOverloads` + padrões (mantém `$default`, risco `KA-6`) | `KA-6` |
| D-08 | `ConversaoMonetaria` | Interface funcional `converter(Dinheiro, Moeda destino, MetodoArredondamento)`; o núcleo valida genericamente (nulos, resultado não nulo e da moeda `destino` por código e casas, política retida) e a estratégia valida o par; `TaxaCambio` a implementa mantendo `converter(Dinheiro[, MetodoArredondamento])` e `Dinheiro.converter(TaxaCambio[, ...])` | SAM sem destino (o núcleo não consegue validar a moeda do resultado, achado MUST FIX da revisão); `getMoedaOrigem/Destino` na interface (impõe estrutura a quem calcula por tabela, `DQ-10`) | `DP-1`, `DQ-10`, `DQ-11` |
| D-09 | `CriterioResiduo` | `int[] escolher(BigInteger[] restos, int unidades)` sobre os itens **elegíveis** (fração positiva), índices relativos, cópia defensiva e retorno copiado; escolha livre entre elegíveis, cada item recebe no máximo uma unidade extra; `PoliticaResiduo` o implementa (maiores restos, desempate por posição); cobre `ratear`, `alocar` e `NO_TOTAL` | Passar todos os itens (permite creditar peso zero ou faixa de valor zero); interface só para `ratear`; Strategy por método de divisor (sem demanda, `DP-7`) | `DP-1`, `DQ-12`, `TQ-2` |
| D-10 | Limites | Classificação INV/DER/POL de `research.md` R6 (aceita); `LimitesMonetarios` com 6 invariantes `int` (inclui `TAMANHO_MAXIMO_NOME_EXTENSO`), teto absoluto `1_000_000` e 3 regras padrão (`REGRA_SIMBOLO_PADRAO`, `REGRA_ITENS_DISTRIBUICAO_PADRAO`, `REGRA_FAIXAS_PADRAO`); políticas injetáveis como `RegraDominio` (sobrecargas de `ratear`/`alocar`, `Builder.regraFaixas`). Por que regra e não `int`: mesmo contrato de `Juros.REGRA_*_PADRAO` da 013, composição por `e`, mensagem própria; custo só o boxing | `int maximo` (mais simples, mas inconsistente com a 013 e sem mensagem); injetar tudo (passar configuração por toda a aritmética, `DP-8`); manter tudo fixo (viola a decisão 3 do mantenedor) | `DQ-16`, `JA-1` |
| D-11 | Despacho de arredondamento | `arredondarParaMoeda` (1 ramo) + `modoPadrao` para divisão (1 ramo); restrição de política customizada em Javadoc | Método package-private em `MetodoArredondamento` (interface pública não admite); polimorfismo em `ModoArredondamentoPadrao` apenas (a política customizada precisa do mesmo caminho) | `DQ-8`, `DQ-12` |
| D-12 | Formatador | `FormatoNegativoMonetario.REJEITADO`; `AnalisadorMonetario` package-private com a gramática de leitura, caracterização antes | Subclasses por perfil (herança sem necessidade, `DQ-13`) | `DQ-4`, `DQ-7` |
| D-13 | Extenso | `Optional` nos getters de subunidade; manter `temSubunidade()` | Dois tipos de vocabulário (dobra superfície, `DP-8`) | `DQ-5`, `JA-5` |
| D-14 | Igualdade de `Moeda` | `MoedaPadrao.equals`/`hashCode` por `(código, casas, símbolo)`; a interface `Moeda` documenta que a igualdade é da implementação; compatibilidade aritmética por `(código, casas)` via `ValidacaoMoeda.mesmaMoeda` | Igualdade por `(código, casas)` entre implementações (a decisão Q3 do mantenedor foi outra); manter `moeda.equals` na aritmética (quebraria `"R$"` vs `"BRL"`) | `DQ-9`, `TQ-3` |
| D-15 | Proveniência | Reescrever Javadoc e fichas; separar DDD em `F-24`; adendo do DQ Gate à Spec 008 | Remover a constante `ABNT_NBR_5891` (quebra massiva) | `V.2`, `V.5` |
| D-16 | `geografia` | `Uf.fromSigla` exato; `CtpsProfile` usa o método; teste turco com `@ResourceLock(LOCALE)` | `Uf.valueOf` com `try/catch` (exceção como sinal, `DQ-5`) | `JA-10`, `DQ-12` |
| D-17 | Erros de callback | Retorno inválido de `ConversaoMonetaria`/`CriterioResiduo`/`MetodoArredondamento`/`CalculoFinanceiro` (inclusive `null`) → `IAE` estática (precedente de `LeitorMonetario`, `AritmeticaMonetaria.java:43-49`), em helper distinto do `requireNonNull` de **argumentos** (hoje `exigirBigDecimalPadrao` serve aos dois, `:51-59`); exceções propagadas pelo callback seguem o consumidor | `IllegalStateException` (inconsistente com o precedente, `DQ-1`); `NPE` para retorno nulo (confunde argumento com retorno) | `JA-6` |
| D-18 | Igualdade de valores | `Dinheiro`, `TaxaCambio` e `TabelaProgressiva` comparam moedas por `(código, casas)` via `ValidacaoMoeda.mesmaMoeda` em **todas** as guardas e em `equals` **e `hashCode`**, incluindo `TaxaCambio.de` (`:65`, origem ≠ destino) e `compareTo`; hoje usam `MoedaPadrao.equals` (`Dinheiro.java:482,501,507`, `TabelaProgressiva.java:219,237,242,305`, `TaxaCambio.java:65,210,230,233`), que passa a incluir o símbolo | Manter `moeda.equals` (`QuantiaMonetaria` com `"A"` e `"B"` deixaria de somar e `TaxaCambio.de` aceitaria `BRX/2→BRX/2`); `Dinheiro.equals` incluindo símbolo (ver Clarificações, item a confirmar) | `DQ-9`, `V.4` |
| D-19 | Limites e regras | Faixa aberta **não** conta para `REGRA_FAIXAS`; a regra recebe a quantidade **proposta** e é avaliada antes de mutar o `Builder` (rejeição não altera o estado); `alocar` valida `pesos.size()` antes de `toArray()` e confere o tamanho de novo; `LimitesMonetarios` exporta as `6` `INV` (inclui `TAMANHO_MAXIMO_NOME_EXTENSO`) e o teto; as `DER` ficam em Javadoc | Constante pública para `DER` (cria contrato que o consumidor não precisa); contar a faixa aberta (tabela de `999` limitadas rejeitaria o uso legítimo mais comum) | `DQ-16`, `JA-15` |
| D-20 | Numeração de fontes | A Spec 015 integra primeiro e usa `F-24` (DDD/Anatel, relação UF→DDD); a Spec 013 será renumerada para `F-25`/`F-26` depois (seguimento entre specs, T080; a branch da 013 não é editada aqui) | Reservar `F-24` à 013 (atrasa a 015) | `V.2` |

**Revisão T004 (2026-11-29)**: as Design Decisions foram conferidas contra os 12 lenses de `review-checklist.md`; sem lacuna que exija mudar o plano. Observação de execução (T016, T045): com `TaxaCambio implements ConversaoMonetaria`, a chamada `Dinheiro.converter(taxa, null)` fica ambígua entre `converter(TaxaCambio, MetodoArredondamento)` e `converter(ConversaoMonetaria, Moeda)` (os dois segundos parâmetros são interfaces); os testes de nulo usam cast explícito (`(MetodoArredondamento) null`) e a limitação vale só para o literal `null`, sem efeito em chamadas tipadas.

**Padrões**: aplicados `Strategy` (`ConversaoMonetaria`, `CriterioResiduo`, `RegraDominio`), `Null Object` (`aceitarTudo`), `Static factory` (`deX`), `Builder` (`regraFaixas`, `REJEITADO`); considerados e rejeitados `Template Method` (`DP-5`), `Decorator` para limites (`DP-8`), `Visitor` para o modo progressivo (`DP-7`).

**Extensibilidade (consumidor)**: ver `quickstart.md`; cada papel tem exemplo com menos de `15` linhas e contrato de teste com implementação de consumidor.

## Project Structure

### Documentation (this feature)

```text
specs/015-conformidade-pre-release/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/api.md
├── checklists/requirements.md
├── spec.md
└── tasks.md
```

### Source Code (repository root)

```text
brasil4j-core/src/main/java/io/github/brasil4j/financas/       # Moeda, MoedaPadrao, ValidacaoMoeda, RepertorioSimbolo (novo),
                                                               # RegraDominio, ConversaoMonetaria, CriterioResiduo, LimitesMonetarios (novos),
                                                               # AnalisadorMonetario (novo), AritmeticaMonetaria, Dinheiro, Real, Dolar, Euro,
                                                               # QuantiaMonetaria, TaxaCambio, TabelaProgressiva, ApuracaoProgressiva, Percentual,
                                                               # FormatadorMonetario, FormatadorPosicionalMonetario, ExtensoMonetario,
                                                               # VocabularioMoedaExtenso, FormatoNegativoMonetario, PoliticaResiduo, MetodoArredondamento,
                                                               # CalculadoraFinanceira
brasil4j-core/src/main/java/io/github/brasil4j/geografia/Uf.java
brasil4j-core/src/main/java/io/github/brasil4j/trabalhista/ctps/CtpsProfile.java
brasil4j-core/src/test/java/io/github/brasil4j/{financas,geografia,trabalhista/ctps}/
brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/financas/Financas.kt
brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/financas/
brasil4j-exemplos/src/test/{java,kotlin}/io/github/brasil4j/exemplos/
docs/fontes.md · specs/008-nucleo-monetario/plan.md · CHANGELOG.md · .context/standards/testing.md
```

**Structure Decision**: nenhum pacote ou módulo novo; todas as mudanças ficam nos pacotes existentes (`AR-1…AR-9` intactos).

## Estratégia de testes e mutação

Ver `research.md` R11. Ordem: caracterização **somente do que se preserva** (T005–T015; a antiga igualdade de `Moeda` não é congelada, entra como RED em T054/T056) → RED explícito antes de cada mudança de símbolo (T027) e de limite (T050) → contratos abstratos (US5) → migração mecânica → extensões → refatorações com a rede de segurança → proveniência.

Commits verdes e atômicos (cada um passa `verify` nos dois JDKs): (1) renomeação com **todos** os chamadores (T031+T035); (2) `Optional` com `ExtensoMonetarioTest:269-271` (T036+T037); (3) `REJEITADO` com `FormatadorMonetarioTest:147-148` e a ida e volta (T038+T039); (4) igualdade de `Moeda` com todas as guardas, `TaxaCambio.de` e **todos** os `hashCode` (T054+T056); (5) demais por tarefa. Os ciclos red/green/refactor são registrados no `analysis.md` pela sessão principal (este passo não o cria).

## Clarifications

### Session 2026-11-29 (decisões vinculantes; substituem as perguntas Q1–Q4)

- **Q1** `ABNT_NBR_5891` é mantida; Javadoc reescrito como "desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14)" (`D-04`).
- **Q2** `RegraDominio<T>` adota o contrato da Spec 013 sem alteração (`D-05`); é usada para o símbolo (`Moeda.de(código, casas, símbolo, RegraDominio<String>)`) e, por consistência com `Juros.REGRA_*_PADRAO`, para os limites de itens e de faixas (`RegraDominio<Integer>`, justificativa em `D-10`).
- **Q3** `MoedaPadrao` compara código, casas e símbolo; a interface `Moeda` documenta que a igualdade é da implementação; a compatibilidade aritmética permanece por `(código, casas)` (`D-14`, `D-18`). Verificação do estado atual: `Dinheiro.exigirMesmaMoeda` usa `MoedaPadrao.equals` (`Dinheiro.java:482`), não `Moeda.mesmaMoeda` (`Moeda.java:100`, já por código e casas); logo mudar `equals` exige trocar os pontos listados em `D-18`.
- **Q4** Classificação de limites aceita (`research.md` R6).
- **Revisão independente do plano (2026-11-29)**: ver `research.md`, seção "Revisão independente do plano (Codex)"; pontos aceitos e rejeitados com motivo; decisões `D-08`, `D-09`, `D-17` a `D-20` revisadas ou novas.
- **Confirmado pelo mantenedor (2026-11-29)**: `Dinheiro.equals`/`hashCode` por `(código, casas)` e valor (`D-18`), coerente com `compararMesmaMoeda`; o símbolo é apresentação.

## Complexity Tracking

Sem violações da constituição. Nota de governança: `JA-6` ("exceções existentes são contrato") é aplicada só a API publicada; `financas` não foi publicado, e a quebra é registrada no `CHANGELOG.md` e nos testes migrados.
