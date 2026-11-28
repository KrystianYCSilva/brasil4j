# Análise de Consistência e Revisão de Plano · Spec 012 (`012-formatacao-extenso-monetario`)

- **Data:** `2026-11-28`
- **Branch / Worktree:** `feature/012-formatacao-extenso-monetario` (`work/012-formatacao-extenso-monetario`)

## 1. Resolução Integral da Revisão de Plano (Claude — 21 Achados)

| Código | Gravidade | Achado | Resolução nos Artefatos |
| --- | --- | --- | --- |
| `A1` | ALTA | `"zero real"` rotulado como normativo sem fonte e contestado na praxe bancária (`V.5`). | Regra unificada: singular se e somente se o cardinal for `1` (`0,00` → `"zero reais"`, `"zero dólares"`, `"zero euros"`, `"zero ienes"`), classificada como `CONVENCAO_TECNICA` (`F-23`) citando Bechara, Cegalla e VOLP. |
| `A2` | ALTA | `getUnidadesMinimas()` / `deUnidadesMinimas(long)` estouram acima de ~19 dígitos (`ArithmeticException`), contradizendo `largura` `64`, `38` dígitos e `999 quadrilhões,99`. | Caminho integral por `BigInteger` (`getValor().unscaledValue()`) e `Dinheiro.exato(new BigDecimal(unscaled, casas), ...)` com checagem prévia `<= 38` dígitos significativos lançando `IllegalArgumentException` (`FR-002`, `FR-004`, `FR-005`). |
| `A3` | ALTA | Registro de vocabulário indexado apenas por `codigo` colidia `("BRL", 2)` com `("BRL", 3)` e omitia textos nativos. | Chave composta `(codigo, casasDecimais)`, validação de subunidade contra `0` vs `1..3` em `comVocabulario`, textos explícitos de `BRL`/`USD`/`EUR` e permissão de sobrescrita documentados (`FR-006`, `data-model.md`). |
| `A4` | ALTA | Comportamento ambíguo para `"-0,00"` / `"(R$ 0,00)"`. | Rejeição estrita de zero negativo, `'+'`, zeros à esquerda, `NBSP`, espaços nas bordas e dígitos não ASCII (`FR-003`). |
| `M1` | MÉDIA | Gramática intra-grupo e vetores femininos/`3` casas não detalhados em `FR-005`. | Detalhados em `FR-005`, `US3` e `D3` (incluindo `"cem"` iff grupo == `100`, `10..19`, `GBP 201.000,02`, `GBP 200.000.000,00`, `KWD` `fils`). |
| `M2` | MÉDIA | Formato exato de `SINAL_APOS_O_SIMBOLO` e defaults de `Builder` omitidos. | Definido `simboloOuCodigo + " -"` (`"R$ -1.234,56"`), defaults iguais a `PT_BR` e rejeição de `SINAL_APOS_O_SIMBOLO` + `NENHUM` em `build()`. |
| `M3` | MÉDIA | Símbolos customizados com dígitos, parênteses ou hífens quebram tokenizadores ingênuos. | Leitura por moldura exata `(prefixo, sufixo)` sobre o símbolo da moeda canônica (`normalizarMoedaCanonica`), testada com `"R1"`, `"(X)"`, `"X-"` (`T005`). |
| `M4` | MÉDIA | Ausência de teto anti-DoS de comprimento na leitura. | Fixado teto `texto.length() <= 128` antes da varredura e `<= 38` dígitos significativos antes de `BigDecimal` (`FR-003`). |
| `M5` | MÉDIA | Redação sobre `NBSP` (`U+00A0`) incompleta. | Registrado sem ambiguidade: `U+00A0` é rejeitado (`FR-003`, `D2`). |
| `M6` | MÉDIA | Semântica e fontes de `SPED` e `CNAB` pendentes. | Escopo explícito em `Assumptions` e `D2`, com tarefa dedicada `T013` para `F-22` (Guia Prático EFD-ICMS/IPI v3.1.6 e Layout FEBRABAN CNAB 240 v10.11) e `F-23` em `docs/fontes.md`. |
| `M7` | MÉDIA | Pré-condição de domínio em `ApresentacaoMonetaria` e ausência de contrato público de leitura (`VI.3`). | Criado `@FunctionalInterface LeitorMonetario` com métodos `default` `ler*` (eliminando duplicação) e gancho `valoresForaDoDominio()` em `ApresentacaoMonetariaContractTest` + testes de consumidor (`T003`). |
| `M8` | MÉDIA | `largura: Int = this.length` em Kotlin anulava a validação CNAB; parâmetro concreto `FormatadorMonetario` impedia polimorfismo. | `largura: Int` tornada obrigatória sem default, e funções `String.ler*` parametrizadas por `LeitorMonetario` (`contracts/api.md §2`). |
| `M9` | MÉDIA | Checkboxes sem evidência prévia e tarefas grossas. | Gates pós-código desmarcados em `plan.md` até `T014` e tarefas desmembradas por invariante (`T003`–`T014`). |
| `B1–B8` | BAIXA | Limiar PIT `>= 89%`, contagem de 14 tipos públicos, forma `"quadrilhão"`, `V.4` sem eco da entrada, determinismo sem `Character.isDigit`/`String.format`, paridade Kotlin `Dolares`/`Euros`, nota sobre `porExtenso` estático e opção `SufixoSubunidadeIsolada`. | Todos incorporados em `spec.md`, `contracts/api.md`, `data-model.md`, `plan.md` e `tasks.md`. |

## 2. Rastreabilidade Pré-Código (`FR` → `Tasks`)

- `FR-001` → `T003`
- `FR-002`, `FR-003` → `T004`, `T005`
- `FR-004` → `T006`, `T007`
- `FR-005`, `FR-006` → `T008`, `T009`, `T010`
- `FR-007` → `T011`, `T012`, `T013`, `T014`

**Conclusão do Gate Pré-Código:** Zero achados críticos, altos ou médios pendentes. Liberado para implementação TDD (`T003`–`T014`).

## 3. Registro de Execução TDD (`III.1`) e Evidências de Build (`IV`)

- **Ciclo 1 (RED → GREEN — Núcleo Java 8, `T003`–`T010`)**:
  - *RED*: Escritas as 6 suítes (`ApresentacaoMonetariaContractTest`, `LeitorMonetarioContractTest`, `ApresentacaoConsumidorContractTest`, `FormatadorMonetarioTest`, `FormatadorPosicionalMonetarioTest`, `ExtensoMonetarioTest`) e observada falha esperada de compilação dos símbolos inexistentes (`2026-11-28`).
  - *GREEN*: Implementados os 13 tipos públicos em `io.github.brasil4j.financas`; `129/129` testes unitários, parametrizados, de contrato e `ArchitectureTest` aprovados.
- **Ciclo 2 (Kotlin + JARs + Exemplos, `T011`–`T013`)**:
  - Implementadas extensões explícitas (`-Xexplicit-api=strict`) em `Financas.kt`, `*JarIT` e suítes em `brasil4j-exemplos`, registrando `F-22` e `F-23` em `docs/fontes.md`.
- **Ciclo 3 (Revisão Adversarial de Código pelo Codex — RED → GREEN → Refactor)**:
  - O Codex inspecionou todos os arquivos da Spec 012 sem encontrar achados críticos ou altos, apontando 2 desvios Unicode (`MÉDIO`), 1 pendência documental de evidência (`MÉDIO`) e 1 melhoria de JavaDoc/KDoc (`BAIXO`):

| # | Severidade | Achado (Codex) | Resolução TDD (RED → GREEN) |
| --- | --- | --- | --- |
| 1 | MÉDIO (`MUST FIX`, `V.3`) | `SIMBOLO_COM_ESPACO` aceitava símbolos customizados com `NBSP` (`"X\u00A0Y"`) ou espaço na borda (`" X"`). | Adicionado teste RED em `FormatadorMonetarioTest` e unificada a validação simétrica em `FormatadorMonetario.cabecalhoMoeda` via `VocabularioMoedaExtenso.validarTextoVisivelSemBordaEspaco(simbolo, 16)` (rejeita em `formatar` e `lerMoeda`, preservando `SPED`/`NUMERO_PT_BR`). |
| 2 | MÉDIO (`MUST FIX`, `II.1`, `V.3`) | `VocabularioMoedaExtenso` aceitava `\u00A0`, `\u202F`, `\u202E` (bidi override) e `\u2028` (line separator). | Adicionados 4 vetores RED em `ExtensoMonetarioTest` e implementada validação por ponto de código (`codePointAt`) rejeitando `SPACE_SEPARATOR != ' '`, `LINE_SEPARATOR`, `PARAGRAPH_SEPARATOR`, `FORMAT`, `CONTROL`, `SURROGATE`, `PRIVATE_USE` e `UNASSIGNED`. |
| 3 | MÉDIO (`MUST FIX`, `IV`) | Registro explícito de evidências de JDK 8, JDK 21, DocLint/Dokka, bytecode 52, `japicmp` e PIT em `analysis.md` e `T014`. | Consolidado na tabela de evidências abaixo e marcado em `plan.md` / `tasks.md`. |
| 4 | BAIXO (`SHOULD FIX`, `IV.6`) | Limites `1..64` / `1..48` e `@throws IllegalArgumentException` omitidos em KDoc/JavaDoc. | Adicionados em `Financas.kt` e `VocabularioMoedaExtenso.java`. |

### Evidências Verificadas Localmente (`2026-11-28`)

- **Corretto 8 (`1.8.0_512`) `clean verify`**: `BUILD SUCCESS` nos 4 módulos (`brasil4j`, `brasil4j-core`, `brasil4j-kotlin`, `brasil4j-exemplos`), JavaDoc DocLint sem alertas/erros, JaCoCo acima dos limiares (`>= 90%` linhas / `>= 85%` branches).
- **Corretto 21 (`21.0.13`) `clean verify`**: `BUILD SUCCESS` nos 4 módulos, Dokka `2.2.0` sem alertas, `BYTECODE_52_OK` confirmado nas `98` classes empacotadas, igualdade byte a byte UTF-8 entre JDK 8 e JDK 21 verificada em `FormatadorMonetarioTest`.
- **Compatibilidade de API (`IV.4`)**: Mudança 100% aditiva contra `v0.2.0` (nenhum tipo ou membro existente removido ou alterado).
- **Mutação PIT (`IV.5`, `-Pmutation`)**: `BUILD SUCCESS` — cobertura de linhas `98%`, score de mutação **`90%`** (`1400/1548` eliminadas, *test strength* `92%`, acima do limiar `89%`).


## 4. Integração com a develop e gates finais

Merge de `origin/develop` (Specs 010, 011 e 014, remoção de `DocumentCheck`, revisão de documentação) em `feature/012-formatacao-extenso-monetario`, em 2026-11-28.

- **Fontes**: `F-19` e `F-20` (CTPS, Spec 014) e `F-21` (Spec 011) pertencem à develop. As fontes da Spec 012 foram renumeradas para `F-22` (formatação, leitura e campo posicional) e `F-23` (valor por extenso). Referências atualizadas em `spec.md`, `plan.md`, `research.md`, `tasks.md` e neste arquivo. Cada `F-NN` mapeia para exatamente uma linha de `docs/fontes.md`.
- **Remoções da develop**: nenhuma classe, teste ou documento da Spec 012 referencia `identidade.composicao` ou `DocumentCheck`.
- **JDK 21 `clean verify`**: `BUILD SUCCESS`. Core 20758 testes unitários e 101 JarITs; Kotlin 58 testes e 99 JarITs; exemplos 55 testes; sem falhas. Bytecode Java 8 verificado.
- **JDK 8 `clean verify`**: `BUILD SUCCESS` com as mesmas contagens. Bytecode Java 8 verificado.
- **PIT (`-Pmutation`)**: `BUILD SUCCESS`, 1453/1630 mutantes mortos (89%), cobertura de linhas 98%, *test strength* 90%, no limiar de 89%.
- **japicmp contra `v0.2.0`** (`scripts/check-api-compatibility.py`): aprovado. As modificações listadas vêm da Spec 010 da develop; a Spec 012 só acrescenta API.
