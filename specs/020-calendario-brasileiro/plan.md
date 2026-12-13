# Implementation Plan — Calendário brasileiro

**Branch** `feature/020-calendario-brasileiro` · **Spec** [spec.md](spec.md) · **Revisão** 2026-12-04

**Entrada** [PRD](../../docs/planejamento/v0.4.0/prd.md), [arquitetura](../../docs/planejamento/v0.4.0/arquitetura.md), [mapa de integração](../../docs/planejamento/v0.4.0/mapa-integracao.md) e [pesquisa](research.md).

## Summary

Entregar consultas de calendário nacional fixo, do art. 1º do calendário administrativo federal e de operações financeiras no recorte definido. A aplicação escolhe perfil, edição, direção de ajuste e política de expediente parcial. As edições têm cobertura fechada e origem explícita.

A branch documental foi atualizada para `c1c3c6e`, após o MR #45 em `develop`. A implementação depende de `VigenciaData` da 022, que por sua vez segue a 017. A 020 usa apenas o período civil fechado, seus limites e pertencimento. T001 exige a 022 funcional em `develop` e a conferência de seu contrato público. O desenho exige que `[LocalDate.MAX − 1, LocalDate.MAX]` seja finito, distinguível de `semFim(início)`. Divergências de assinatura ou semântica reabrem o design desta spec antes do RED.

## Technical Context

| Área | Decisão |
|---|---|
| Plataforma | Java 8 e Kotlin com JVM target 1.8 e API explícita. Maven Wrapper e bytecode 52 nos dois JARs. |
| Runtime | `java.time`, coleções JDK e `tempo.VigenciaData` no core. O adaptador usa o core e a stdlib. |
| Testes | JUnit 5, Surefire, Failsafe, ArchUnit, JaCoCo ≥90% linhas e ≥85% ramos por módulo, PIT 90%, japicmp, DocLint e Dokka. |
| Consumidores | Java/Kotlin pelos artefatos empacotados nos JDKs 8 e 21 e exemplos no módulo de testes. |
| Dados | Três perfis, quatro edições iniciais, enum de classes diárias e ocorrências datadas do consumidor. |

## Constitution Check

- [x] **I.1–I.3.** A [spec](spec.md), o [contrato](contracts/api.md), o [modelo](data-model.md) e o [roteiro](quickstart.md) documentam comportamento e impacto aditivo. A revisão do desenho antecede o fechamento de tarefas.
- [x] **II.1–II.2.** Ocorrências e edições imutáveis. A seleção da edição e a política de prazo pertencem ao consumidor.
- [ ] **II.3.** A aresta `calendario → tempo.VigenciaData` fica condicionada ao gate de implementação T001 e à entrada de arquitetura em T002, antes da introdução do pacote, conforme AR-10.
- [x] **III.1–III.3.** RED isolado sobre o último GREEN com a 022 integrada. Registrar falha de API e asserção comportamental quando aplicável, GREEN/refatoração e consumo pelos JARs.
- [x] **IV.1–IV.6.** Gates por JDK e comparação de fonte, binário e comportamento com `v0.3.0` final, `ce84367ebafb22d0b75b4d76978d3bb16efb791a`.
- [x] **V.1–V.6.** Fontes, alcance, datas e limites de aplicação ficam na pesquisa. Os atos e edições pertinentes entram em `docs/fontes.md` na implementação.
- [x] **VII.1–VII.4.** Worktree própria, PR para `develop`, checks e changelog pelo fluxo de release.

### Design Quality Gate

- [x] **VI.1–VI.2.** Uma regra de classificação e uma busca limitada aos dias percorridos. A tabela cobre somente as ocorrências do recorte.
- [x] **VI.3–VI.4.** Composição por edição e período civil, fábrica estática para validar invariantes e política explícita para dia parcial.
- [x] **VI.5–VI.6.** Tipos finais, resultados explícitos, Kotlin delega ao Java e converte ausência de classificação em nulabilidade.
- [x] **VI.7–VI.8.** Contratos de pacote verificáveis por ArchUnit e cenários Java/Kotlin fechados em checkpoints cumulativos.
- [ ] **VI.9.** Claude e Agy revisaram o design na primeira rodada. O Claude confirmou o tratamento dos bloqueios na segunda. O Agy confirmou a resolução dos dois bloqueios na terceira rodada e pediu testes explícitos de nulidade nas consultas. T005 e T011 incorporam o ajuste, que aguarda confirmação. O [relatório](analysis.md) registra as rodadas e T018 prevê revisão do diff de implementação.

## Design Decisions

| Tópico | Decisão | Alternativa avaliada | Regras |
|---|---|---|---|
| Reuso de período | Usar `VigenciaData` da 022 com início, fim e pertencimento inclusivos. Uma edição aceita apenas fim finito, inclusive `LocalDate.MAX` declarado como fim. | Uma abstração genérica de intervalo ou um período duplicado quebraria o alinhamento com a 022. | II.3, VI.2, AR-10 |
| Dependência | Autorizar no core apenas `calendario` → JDK, próprio pacote e a classe exata `tempo.VigenciaData`. T002 acrescenta a linha da tabela após a incorporação da 022. No núcleo, os demais pacotes, inclusive `tempo`, ficam sem dependência para `calendario`. A fachada `kotlin.calendario` usa os tipos publicados do core e a stdlib. | O calendário dentro de `tempo` levaria atos e regras de expediente para o bloco comum. | II.3, IV.2, VI.7, AR-10 |
| Edições | Fábricas fixam as duas edições federais de 2026, a financeira de 2026 e a nacional fixa 2003–2026. A fábrica do consumidor valida um `Iterable` de ocorrências antes de guardar o mapa imutável. | Usar um mapa como entrada apagaria duplicidades antes da validação. Seleção por relógio misturaria edição e data coberta. | VI.1, VI.3, JA-2–JA-3 |
| Atualização das edições | Novas referências entram por edição identificada, com ano e revisão na fábrica e fontes verificadas. Cada referência mantém a janela declarada. O consumidor pode fornecer edições adicionais pelo mesmo contrato. | Renovar uma janela automaticamente ocultaria a diferença de cobertura e de proveniência. | I.2, V.2, JA-8–JA-10 |
| Padrões avaliados | Composição de calendário, edição e `VigenciaData`, com fábrica estática e enum para as três decisões de expediente parcial. | Uma Strategy de expediente e um provedor aberto em runtime ampliariam a API. A variação comprovada cabe em três decisões e um snapshot construído pelo consumidor. | VI.2–VI.4 |
| Ocorrência e rotina semanal | O registro da edição determina o rótulo nos dias especiais. Nos demais dias cobertos, o dia da semana determina a natureza. Uma ocorrência em fim de semana conserva a natureza, e o fim de semana segue inelegível para ajuste. | Um booleano perderia forma parcial, hora, sentido e motivo do estado. | VI.1, VI.4, DQ-7 |
| Ajuste e borda | O algoritmo parte da base, verifica cobertura e visita na direção escolhida até encontrar dia elegível, parcial indeterminado ou borda. Examina o limite antes de avançar para proteger `LocalDate.MIN/MAX`. | Usar um calendário vizinho automaticamente faria um ajuste depender de uma edição diferente. | III.2, VI.1, VI.8 |
| Alcance das fontes | Art. 1º federal, arcabouço do art. 6º e as 13 datas publicadas para o recorte financeiro de 2026 e leis nacionais de feriados fixos. O consumidor declara as edições adicionais e suas ocorrências completas. | Generalizar feriados locais, expediente bancário ou regra de vencimento por obrigação confundiria as aplicações. | V.2, V.5–V.6 |
| Kotlin | Extensões sobre o calendário Java delegam consulta e política. As fábricas e estados são os do núcleo. | Um segundo modelo repetiria regras de precedência e de cobertura. | VI.6, KA-1, KA-3–KA-4 |

### Estratégia de testes

| Rastreio | Prova planejada |
|---|---|
| FR-001/002, SC-001 | Conferir as 8 datas fixas anteriores a 2024 e as 9 a partir de 2024, feriado no domingo, dia comum, dia de fim de semana, limites inclusivos e os dois dias vizinhos fora da janela. T005 exige `NullPointerException` com a mensagem fixa ao criar calendário sem edição ou classificar data nula. |
| FR-001/003, SC-002 | CSV de referência independente para as 19 ocorrências por edição, com 10 feriados, 6 facultativos integrais e 3 parciais. Comparar também os dias ordinários e de fim de semana de 2026 para detectar ocorrências extras. As três horas e seus sentidos passam pela classificação. Conferir os quatro resultados cruzados 28/30 de outubro e a independência das edições. |
| FR-005, SC-004 | Fonte de janeiro de 2027, rótulo e proveniência, `Iterable` vazio ou de passo único que falha na segunda iteração, cópia defensiva e igualdade/hash dos quatro tipos de valor. Cobrir `assertThrowsExactly`, mensagens fixas sem eco, argumentos ou elemento nulos, branco ASCII e Unicode literal, duplicata idêntica ou divergente, fora da janela, fim aberto, `diaInteiro` com natureza ordinária, de fim de semana ou parcial, hora/sentido nulos e matriz de naturezas por perfil. |
| FR-004/006, SC-003 | Comparar 365 dias com o vetor financeiro independente das 13 datas e suas naturezas. Separar 03/04, 04–05/06, 18/02 e 31/12 de expediente administrativo. Testar feriado no fim de semana, base útil, duas direções, base ou passo seguinte parcial com cada política, inclusive em `ANTERIOR`, e parcial em fim de semana sempre inelegível. Conferir estados sem data, base fora, ambas as bordas, janela unitária e bases úteis ou inelegíveis em `LocalDate.MIN/MAX`. T011 exige `NullPointerException` exata e diagnóstico fixo para cada argumento obrigatório nulo nas duas sobrecargas de `ajustar`, inclusive direção ou política nula com data-base fora da cobertura. |
| FR-007, SC-001–004 | Surefire Kotlin prova classificação presente e nula, paridade e política padrão versus explícita. JarIT Java e Kotlin em JDK 8 e 21 verificam tipos e `VigenciaData` no JAR core, a fachada Kotlin em seu JAR e os casos funcionais do [roteiro](quickstart.md). Exemplos com asserções. |
| II.3, III.1, VI.7 | Gate contratual da 022 e prova de finito máximo versus aberto antes do RED. ArchUnit valida saída exclusiva de calendário para sua lista autorizada e veda entradas de outros pacotes no core. AR-2 e o POM cobrem as dependências do artefato Kotlin. RED comportamental sobre API capaz de compilar, com falha de API registrada separadamente. |

## Project Structure

### Documentation (this feature)

`specs/020-calendario-brasileiro/` contém requisitos, decisões, pesquisa, modelo, contrato, roteiro, tarefas e análise.

### Source Code (repository root)

- Core e testes Java em `brasil4j-core/src/main/java/io/github/brasil4j/calendario` e `brasil4j-core/src/test/java/io/github/brasil4j/calendario`.
- Fachada `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/calendario/Calendarios.kt` e testes no pacote correspondente.
- Vetores independentes em `brasil4j-core/src/test/resources/020-calendario-brasileiro/`. Exemplos de consumo Java e Kotlin em `brasil4j-exemplos`.

## Complexity Tracking

A fronteira com `tempo` depende da entrega da 022. T001 verifica a API pública e a distinção entre limite finito e aberto. T002 registra a aresta na tabela antes do código, e T015 verifica as direções e o isolamento no ArchUnit. O item II.3 permanece como gate de implementação enquanto a 022 não estiver disponível em `develop`.
