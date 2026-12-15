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


## 5. Revisão independente de código (Codex e Claude)

Revisão com dois pareceres (Codex: reprova; Claude Sonnet: aprova com ajustes). Cada achado foi tratado com TDD estrito (teste primeiro, RED pela razão esperada, GREEN, refatoração). O código desta seção foi verificado no commit `0ad06f0`; o último commit que altera código é `30ee3de` (os seguintes só alteram documentação e evidências). O commit `6a2c5f6` sozinho não compila, pois `FormatadorMonetario` ainda chamava o método removido; o `b83a6e6` seguinte corrige isso, e o build completo foi verificado no estado final.

| # | Gravidade | Achado | Decisão | RED (mensagem observada) → GREEN |
| --- | --- | --- | --- | --- |
| 1 | MUST | `SPED` formatava e lia sinal, mas a regra geral do Guia Prático da EFD-ICMS/IPI (PDF p. 19, alínea a) veda sinais em campos numéricos com decimais. | `SPED` rejeita negativos em `formatar` e qualquer sinal (`-`, `+`, parênteses) em `lerMoeda`, com `IllegalArgumentException` estática sem eco. O sinal algébrico fica em `NUMERO_PT_BR`, `DECIMAL_PONTO` e no `Builder`. Novo campo privado `semSinal` entra em `equals`, `hashCode` e `toString`; o `Builder` nunca produz um formatador igual a `SPED`. JavaDoc, KDoc, `F-22`, spec (`FR-003a`, US1, premissas), contrato e quickstart atualizados. | `Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.` (`spedRejeitaValoresNegativosNaFormatacaoSemEcoarOValor`, `spedRejeitaSinalNaLeituraInclusiveMenosEMais`) e `expected: not equal but was: <FormatadorMonetario[simbolo=NENHUM, milhar=NENHUM, decimal=VIRGULA, negativo=SINAL_ANTES_DO_SIMBOLO]>` (`sinalAlgebricoPermaneceDisponivel...`). GREEN: `FormatadorMonetarioTest` 43/43 e `FinancasTest` (Kotlin) com o novo teste de rejeição. |
| 2a | MUST | Revalidação por categoria Unicode do símbolo em `FormatadorMonetario` (`Character.getType`), redundante com `Moeda` e dependente do JDK. | Removida a revalidação por categoria. Mantida, por exigência de `FR-003` (rejeitar `NBSP` e espaços nas bordas), uma lista explícita de espaços (`U+0085`, `U+00A0`, `U+1680`, `U+2000..U+200A`, `U+2028`, `U+2029`, `U+202F`, `U+205F`, `U+3000`) mais espaço ASCII nas bordas. Desvio consciente da instrução literal "remover": sem essa lista, `FR-003` e o teste do `NBSP` seriam violados. | Sem RED observável: o novo teste parametrizado (10 vetores) é de caracterização e passa antes e depois, pois uma diferença de comportamento só aparece em ponto de código não atribuído, que o `Moeda` rejeita na criação em um dos JDKs. Ele protege a troca. GREEN em JDK 8 e 21. |
| 2b | MUST | `VocabularioMoedaExtenso` aceitava `U+20C0` no JDK 21 e rejeitava no JDK 8. | Repertório explícito no código: `A-Z a-z`, `U+00C0..U+00FF` exceto `U+00D7` e `U+00F7`, `U+0100..U+017F`, espaço ASCII (não nas bordas), hífen e apóstrofo. Dígitos, pontuação, combinantes, controles, espaços Unicode, formatação invisível e pontos suplementares são rejeitados. Cada `char` é testado isoladamente (surrogates caem fora). Mudança de contrato mais restritiva documentada em JavaDoc, `contracts/api.md` e `data-model.md`. | 15 falhas `Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.` em `VocabularioMoedaExtensoTest` (entre elas `U+20C0`, `U+1F4B0`, `U+00D7`, `U+00F7`, `U+00BF`, `U+0180`, `U+0301`, `U+00AA`, `a1`, `a_b`, `a.b`, `a,b`, `a/b` e a subunidade). GREEN: 45/45 em JDK 8 e 21. |
| 3 | MUST | Complexidade ciclomática do validador `> 15` (DQ-2). | Separado em `validarComprimento`, `validarBordas`, `validarRepertorio`, `ehCaractereDoRepertorio` e `ehLetraDoRepertorio`; nenhuma passa de 10 decisões. Todos os vetores de rejeição anteriores (vazio, nulo, `> 48`, espaços nas bordas, `NBSP`, `U+202F`, `U+202E`, `U+2028`) seguem rejeitados (testes existentes mais novos). | Refatoração coberta pelos mesmos testes do achado 2b. |
| 4 | SHOULD | `lerReais/lerDolares/lerEuros` faziam cast do resultado de `lerMoeda`. | `AritmeticaMonetaria.exigirResultadoDoLeitor` (pacote) lança `IllegalArgumentException` estática para tipo diferente ou `null`. Contrato e JavaDoc atualizados. | `ClassCastException: class io.github.brasil4j.financas.Dolar cannot be cast to class io.github.brasil4j.financas.Real` e `Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.` (retorno nulo) em `LeitorMonetarioPadroesTest`. GREEN 3/3. |
| 5 | SHOULD | `"zero reais"` sem base normativa. | Comportamento mantido e documentado como convenção da biblioteca no JavaDoc de `ExtensoMonetario`, em `F-23`, `spec.md`, `research.md` e `contracts/api.md`; citada a existência de ambas as grafias (esclarecimento do MEC). Removidas as atribuições a "norma culta", "praxe bancária" e livros de gramática sem localizador. | Documental. |
| 6 | SHOULD | Proveniência de `F-22` e `F-23`. | `F-22`: Guia Prático da EFD v3.1.6 (PDF p. 19, alínea a) e FEBRABAN CNAB 240 v10.11 (campo 20.3A, só como exemplo de largura e escala). `F-23`: sem edições de Bechara, Cegalla e VOLP; texto "convenção adotada pela biblioteca" com o link do MEC. Classificação `CONVENCAO_TECNICA` mantida; nenhum termo "oficial". Só o Guia da EFD foi lido para obter o localizador; os links da FEBRABAN e do MEC foram citados como fornecidos pela revisão, sem leitura do conteúdo. | Documental. |
| 7 | SHOULD | Escala do campo posicional (CNAB). | `FormatadorPosicionalMonetario` guarda só a largura, então não há escala configurada a validar. Decisão: documentar no JavaDoc e no KDoc de `formatarPosicional`/`lerReaisPosicional`, na spec e no contrato, e fixar o comportamento em teste (KWD `12.340` vira `000000000012340` e é lido como `123.40` em BRL). | Teste de caracterização, sem RED (documenta comportamento existente). GREEN. |
| 8 | SHOULD | Exceções do `Builder`. | Confirmado: o pacote `financas` usa `IllegalArgumentException` para argumentos nulos e inválidos (`AritmeticaMonetaria.exigirArredondamento`, `ValidacaoMoeda`, `Moeda.fromJdkCurrency`); `IllegalStateException` só aparece em `TabelaProgressiva.Builder` (estado, linhas 354 e vizinhas), nunca para argumento. Mantido `IllegalArgumentException`; convenção declarada em `contracts/api.md`. Os testes existentes do `Builder` já cobrem nulos. | Documental. |
| 9 | SHOULD | Evidência de paridade JDK 8/21 sem commit e sem vetores. | Programa `evidencias/ParidadeJdk.java` gera linhas de vetores: 5 perfis × 6 valores (formatar e ler, incluindo `-1234.56` rejeitado no `SPED` e `99999999999999999.99`), 38 noves, `JPY/0`, `KWD/3`, 12 símbolos customizados (`R1`, `(X)`, `X-`, `-`, `US$`, `€`, `çã`, `NBSP`, `U+2003`, espaços nas bordas, `U+20C0`), 26 pontos de código no vocabulário (inclui `U+20C0`, `U+1F4B0`, `U+10FFFF`), 15 vetores do extenso em BRL, 6 femininos em GBP (incluindo `2001200`, `2000001`, `2002000`) e 2 do CNAB 15. Executado com Corretto 8 e 21 sobre as mesmas classes de `0ad06f0`: saída idêntica em 144 linhas (SHA-256 `3371093237ff7f6ee2420ba117204a49ff7a4ae2496dab9d45282a1d24ad7a37` nas duas JVMs). As 3 linhas excluídas divergem pela criação de `Moeda` com símbolo `U+20C0` (ver abaixo). | Evidência, sem RED. |
| 10 | SUGESTÃO | Construtor de `FormatadorMonetario`. | Privado; nada no pacote o usava (o `Builder` é classe aninhada). O teste que o citava só usava o tipo do array. | GREEN. |
| 11 | SUGESTÃO | `ExtensoMonetarioTest` monolítico e vetores de conjunção e feminino. | Dividido em 9 testes focados. Novos vetores: `2.001.200` → `dois milhões mil e duzentos reais`; `2.000.001` → `dois milhões e um reais`; `2.001.001`, `2.001.201`, `1.100`, `1.101`; feminino `duas mil libras esterlinas`, `duzentas mil`, `2.000.000` e `2.002.000`. A regra de `F-23` (`" e "` só antes do último grupo não nulo `< 100` ou múltiplo de `100`) é cumprida pela saída atual; nenhum bug. Uma expectativa minha estava errada e foi corrigida: `2.002.000` dá `dois milhões e duas mil libras esterlinas` (o último grupo não nulo é `2`). | `expected: <dois milhões duas mil libras esterlinas> but was: <dois milhões e duas mil libras esterlinas>` (expectativa de teste incorreta, corrigida; a saída segue a regra). |

### Problema pré-existente fora desta spec (não alterado)

`ValidacaoMoeda.validarSimbolo` (`ValidacaoMoeda.java:153-160`, Spec 008) valida o símbolo de `Moeda` por `Character.getType` e rejeita `UNASSIGNED` (linha 160); `Moeda.of("ESP", 2, "U+20C0")` lança `IllegalArgumentException` no JDK 8 e é aceito no JDK 21 (observado em `ParidadeJdk`: `simbolo/U+20C0/len1/cria = IAE` contra `ok`). Viola `IV.1` e deve ser tratado em spec própria com repertório explícito.

### Gates (código em `0ad06f0`)

| Gate | JDK 21 (Corretto 21.0.13) | JDK 8 (Corretto 1.8.0_512) |
| --- | --- | --- |
| `clean verify` | `BUILD SUCCESS`; core 20828 testes e 101 JarITs, Kotlin 59 e 99, exemplos 55 | `BUILD SUCCESS`; mesmas contagens |
| `python scripts/check-bytecode.py` | `Java 8 bytecode verified` (core e Kotlin) | `Java 8 bytecode verified` (core e Kotlin) |

- **PIT (`-pl brasil4j-core -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage`, JDK 21)**: `BUILD SUCCESS`, 1497 de 1672 mutantes mortos (90%), cobertura de linhas 98% (2221/2269), *test strength* 91%, acima do limiar de 89%.
- **japicmp contra `v0.2.0`** (`scripts/check-api-compatibility.py`): aprovado (saída 0). Para `financas` só há classes novas; as modificações listadas pertencem à Spec 010 (develop).

## Verificação final · 2026-12-14

- **Status** Entregue na 0.3.0: a tag `v0.3.0` (`ce84367`) contém `FormatadorMonetario`, `FormatadorPosicionalMonetario` e `ExtensoMonetario`.
- **Tarefas** 14 de 14 marcadas em `tasks.md`.
- **CHANGELOG** Seção `0.3.0` de `CHANGELOG.md`.
- **Reexecução da tag** Em 2026-12-14, numa worktree destacada da `v0.3.0`, `clean verify` passou em Corretto 8u512 e 21.0.13 sem falhas, e `check-bytecode.py` confirmou bytecode 52 nos JARs do núcleo e do Kotlin.
