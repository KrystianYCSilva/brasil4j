# Análise de Consistência · Spec 015 (`015-conformidade-pre-release`)

- **Data:** `2026-11-29`
- **Branch:** `feature/015-conformidade-pre-release`, base `6dd2aef` (`origin/develop`, já com a Spec 012)
- **Escopo:** análise pré-código entre `spec.md`, `plan.md`, `tasks.md`, `contracts/api.md`, `research.md` e a constituição v0.6.0. Nenhum código de produção foi escrito.
- **Origem:** auditorias de arquitetura de `financas` e `geografia` feitas antes da tag v0.3.0, com as decisões do mantenedor tomadas em 2026-11-28 e 2026-11-29.

## 1. Decisões do mantenedor incorporadas

| Tema | Decisão |
| --- | --- |
| Escopo | Bloqueios, contratos e extensibilidade antes da tag. Ficam para a 0.4.0 a base genérica de `Real`/`Dolar`/`Euro`/`QuantiaMonetaria`, `tentarLer`/`*OrNull`, a divisão de `Financas.kt` e `CodigoMunicipio.tryParse`. |
| Nulos | `NullPointerException` em todo o `financas`, com mensagem estática (JA-5). Os demais argumentos inválidos lançam IAE. |
| `RegraDominio<T>` | `Optional<String> verificar(T)`, `de`, `aceitarTudo` e `e`, idêntico ao contrato da Spec 013, que passa a construir sobre ele. |
| `ABNT_NBR_5891` | O nome fica. O Javadoc passa a dizer "desempate para o par, conforme descrito na NBR 5891 (citação pendente, F-14)". |
| Igualdade de `Moeda` | A implementação padrão compara código, casas e símbolo. O consumidor pode definir outra noção na própria implementação. |
| Igualdade de `Dinheiro` (`D-18`) | Por código, casas e valor, coerente com `compararMesmaMoeda`. O símbolo é apresentação. Confirmado em 2026-11-29. |
| Limites | Invariantes de representação e derivados ficam fixos, como constantes públicas em `LimitesMonetarios`. São políticas injetáveis, com padrão seguro: repertório de símbolos, itens de ratear/alocar (10.000) e faixas da tabela (999), todos com teto absoluto de 1.000.000. |
| Determinismo | O símbolo de `Moeda.deJdk` vem de uma tabela fixa. O repertório padrão é uma lista explícita de faixas, e a regra de símbolo é injetável, sem perder customização. |

## 2. Achados

| # | Achado | Gravidade | Situação |
| --- | --- | --- | --- |
| C1 | A JA-6 trata as exceções existentes como contrato, e a 015 troca IAE por NPE. | Média | Justificado: `financas` não existe na v0.2.0. Registrado em Complexity Tracking e no CHANGELOG (T069). |
| C2 | O `GovernancaFontesTest` previsto leria código-fonte, o que viola a TQ-11. | Média | Substituído por busca textual (T059). |
| C3 | As referências de tarefas em `research`, `plan`, `quickstart` e no checklist divergiam da numeração final. | Baixa | Corrigido. |
| C4 | Renomear `Moeda` (T031) quebra os chamadores antes da T035. | Média | T031 e T035 vão no mesmo commit. |
| C5 | Os contratos abstratos existentes (apresentação, leitura e cálculo) passam de IAE para NPE em nulos. | Média | Coberto pela T024. |
| C6 | O repertório de símbolos padrão é mais estrito que o atual. | Média | Mitigado pela regra injetável, pelo inventário da T007 e pela decisão sobre limites. |
| C7 | `Real.paraDolar` e `paraEuro` continuam recebendo só `TaxaCambio`. | Baixa | Registrado em `data-model.md` M5: a inversão de par é específica da taxa. |
| C8 | O critério de resíduo do quickstart estava incorreto. | Baixa | Corrigido. O exemplo compilável está na T044. |
| C9 | Os itens III, IV e VI.9 do Constitution Check só podem ser marcados na execução. | Info | Esperado. São marcados de T073 a T077. |
| C10 | Mutação em `financas` com meta de 88%. O gate global de 89% não muda. | Info | A T072 só eleva o limiar se a medição superar a linha de base. |
| C11 | Mensagens de limite que citam números deixam de citá-los quando o limite é injetável. | Baixa | `contracts/api.md` §5. |
| C12 | A aritmética compara moedas por `MoedaPadrao.equals`, que é por código e casas, em `Dinheiro.java:482,501`, `TabelaProgressiva.java:219,237,305` e `TaxaCambio.java:210,230,233`. Incluir o símbolo em `equals` quebraria soma e comparação. | Alta | Resolvido no plano: esses pontos passam a usar `ValidacaoMoeda.mesmaMoeda` (T056), com caracterização na T010 e `MoedaCompatibilidadeAritmeticaTest` na T054. |
| C13 | A igualdade de `Dinheiro` com símbolos diferentes. | Média | Resolvido pela `D-18`, confirmada. |
| C14 | A regra de símbolo só vale na criação, porque a normalização canônica fixa `R$`/`US$`/`€` para BRL, USD e EUR com 2 casas. | Baixa | O comportamento atual é preservado, documentado e testado. |
| C15 | A Spec 013 também declara `RegraDominio`. | Média | Mitigado: a 013 só tem artefatos, sem código. A 015 entra primeiro e a 013 implementa sobre o tipo já publicado (gates T005/T007 da 013). |
| C16 | A mensagem de uma regra do consumidor vai para a exceção como está. | Baixa | Documentado em `data-model.md` M1. A biblioteca garante a mensagem estática só nas regras padrão. |
| C17 | As edições da ISO 4217 e do IBGE (F-13 e F-08) e o plano de numeração da Anatel (F-24) não foram inventados. | Info | T060 e T061 exigem confirmação na fonte antes da escrita (V.5). |

**Veredito pré-código:** não há achado crítico. O único alto (C12) está resolvido no plano, e nenhuma pergunta continua aberta para o mantenedor. A análise segue para a revisão independente do plano.

## 2.1 Revisão independente do plano (Codex, 2026-11-29)

O Codex deu o veredito **REPROVA**. Cada ponto foi verificado no código e incorporado em `6907044`, sem rejeição integral. A tabela ponto a ponto está em `research.md`, na seção "Revisão independente do plano (Codex)".

**Pontos aceitos:**
- **Igualdade:** `TaxaCambio.de` e os `hashCode` de `Dinheiro`, `TaxaCambio` e `TabelaProgressiva` entram na D-18. Os testes de coleções usam moeda não canônica. Com isso, C12 foi reaberto e voltou a ser resolvido no plano (T054/T056).
- **Nulos:** inventário completo. Argumento nulo lança NPE. Retorno nulo de callback do consumidor continua lançando IAE estática (FR-027), com helpers separados.
- **`ConversaoMonetaria` (D-08):** a SAM agora recebe a moeda de destino. O núcleo valida os nulos, o resultado e a moeda de destino. A estratégia valida o par.
- **`CriterioResiduo`:**
  - só recebe itens elegíveis, com fração positiva, e cópias defensivas;
  - cada item ganha no máximo uma unidade;
  - `POR_FAIXA` ignora o critério;
  - só `PoliticaResiduo` garante a regra dos maiores restos.
- **Limites (D-19):**
  - seis constantes INV;
  - a faixa aberta fica fora do teto;
  - a regra recebe a quantidade proposta;
  - a rejeição não altera o `Builder`;
  - o tamanho é validado antes de `toArray()`.
- **Commits e ciclos:** RED antes de cada mudança de símbolo e de limite. Ficam quatro commits verdes atômicos: renomeação, `Optional`, enum e igualdade.
- **Proveniência:**
  - F-14 e `docs/planejamento/v0.3.0/descoberta/financeiro/recorte.md:25` param de chamar a NBR 5891 de oficial;
  - F-08, F-09 e F-13 ficam amarradas a escopo, edição e evidência;
  - F-24 passa a registrar a relação UF→DDD.
- **Numeração:** a 015 fica com F-24, e a 013 vai para F-25/F-26 (T080).
- **japicmp:** a T076 replica a baseline do `verify.yml` e compara os dois módulos.

**Veredito pós-revisão:** sem achado crítico ou alto em aberto e sem pergunta pendente para o mantenedor. O mantenedor foi informado de D-08 e D-19. O plano está liberado para a implementação.

## 3. Cobertura

Todos os requisitos FR-001 a FR-026 têm ao menos uma tarefa, e todos os critérios SC-001 a SC-006 têm tarefa de verificação. Toda tarefa de código tem um teste RED antes dela, e todo refactor tem um teste de caracterização antes dele.

## 4. Evidência de execução (2026-11-29)

**Ciclos TDD:** o RED de cada comportamento está registrado no corpo dos commits.
- **Caracterização** (`ae4d446`): 135 testes no núcleo e 9 em Kotlin, verdes contra o código antigo em JDK 8 e 21.
- **US2** (`3c960dc`):
  - RED: `EcoDiagnosticoTest` falhou em 7 de 7 casos (a mensagem ecoava `ZZZ`/`BRL` e o número de casas) e `PoliticaNuloTest` falhou em 158 de 164 (lançava IAE onde se esperava NPE).
  - GREEN: 171 de 171.
- **US1** (`078424d`):
  - RED: `MoedaDeterminismoTest` (101 vetores) teve 60 falhas no JDK 21 e 57 no JDK 8. Reproduziu a divergência do símbolo de USD (`US$` no 21, `USD` no 8) e a do `U+20C0` (aceito no 21, rejeitado no 8).
  - GREEN: 101 de 101 nos dois JDKs.
- **US3** (`a83336d`, `76a5e32`, `000f383`, `9dc5b50`): RED nos getters `Optional`, em `REJEITADO` (falha de compilação) e nas sobrecargas Kotlin (6 de 7).
- **US4** (`173dd0b`): RED por compilação (68 erros). A caracterização de resíduo T009 continuou verde com o laço novo.
- **US5** (`f8ba4ea`): RED em `igualdadeDaBibliotecaIncluiOSimboloECasas`. Os testes de coleção da D-18 servem de guarda de regressão.
- **US7** (`f817bb2`): RED por compilação (`fromSigla`).
- **Revisão de código** (`c37f2b7`, `40adff4`): RED em cada MUST FIX:
  - `RegraDominio.e`: NPE no lugar de IAE;
  - atalhos de `LeitorMonetario`: 3 falhas;
  - Kotlin: `BRL 999.00` no lugar de `BRL 1.00`;
  - `PoliticaResiduo`: NPE sem mensagem;
  - conversão com moeda mutável.

**Gates em `40adff4`:**

| Gate | Resultado |
| --- | --- |
| `clean verify` JDK 21 e JDK 8 | BUILD SUCCESS e contagens idênticas: core 21.467 unitários + 103 ITs, Kotlin 77 + 100 ITs, exemplos 64 |
| Bytecode | 52 nos dois JARs, nos dois JDKs |
| JaCoCo (JDK 21) | core 99,5% de linhas e 95,3% de branches. Kotlin 98,3% e 100% |
| PIT | global 1.566 de 1.717 (91,2%), força dos testes 92%. `financas` 1.163 de 1.295 (89,8%), contra 87,4% na linha de base. O limiar subiu de 89 para 90 |
| japicmp 0.26.1 vs v0.2.0 | exit 0, sem incompatibilidade. Em `geografia`, só `Uf.fromSigla` (METHOD_ADDED). `financas` é inteiramente novo |

**Revisão independente de código (T077):**
- **Claude Sonnet:** APROVA, sem MUST FIX. Quatro sugestões, todas aplicadas.
- **Codex:** REPROVA, com 4 MUST FIX:
  - resultado nulo de `RegraDominio.e`;
  - argumentos e retorno nos atalhos de `LeitorMonetario`;
  - delegação das sobrecargas Kotlin com arredondamento explícito;
  - validação de `PoliticaResiduo.escolher`.
  Os quatro foram corrigidos com TDD em `c37f2b7`. Dos 2 SHOULD FIX, o instantâneo da moeda de destino na conversão foi aplicado e a F-13 separada das invariantes (`40adff4`). A edição ISO 4217:2015 citada pelo revisor não foi registrada como fato, por não ter sido confirmada em fonte lida (V.5). Nenhum ponto foi rejeitado.

**Seguimento entre specs (T080):** a Spec 013 deve renumerar as fontes para F-25/F-26 e implementar sobre `RegraDominio` e `LimitesMonetarios`, já publicados pela 015.

## Verificação final · 2026-12-14

- **Status** Entregue na 0.3.0: a tag `v0.3.0` (`ce84367`) contém as mudanças de conformidade de `financas` (`RegraDominio`, nomes `deX`, diagnósticos sem eco).
- **Tarefas** 80 de 80 marcadas em `tasks.md`.
- **CHANGELOG** Seção `0.3.0` de `CHANGELOG.md`.
- **Reexecução da tag** Em 2026-12-14, numa worktree destacada da `v0.3.0`, `clean verify` passou em Corretto 8u512 e 21.0.13 sem falhas, e `check-bytecode.py` confirmou bytecode 52 nos JARs do núcleo e do Kotlin.
