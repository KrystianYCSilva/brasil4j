# Implementation Plan: Spec 017 — Datas e competências

**Branch**: `feature/017-datas-competencias` | **Date**: 2026-12-04 | **Spec**: [Requisitos](spec.md)

**Input**: requisitos preservados do recorte da Spec 017 e [pesquisa](research.md).

## Summary

Ler e emitir campos civis em cinco apresentações fixas com `java.time`. Converter a competência inteira e projetar mês e ano para os campos numéricos do MIT. A aplicação escolhe a apresentação pelo leiaute.

A worktree foi atualizada para `bd3b3c7`, com o [planejamento BMAD da v0.4.0](../../docs/planejamento/v0.4.0/mapa-integracao.md) integrado. A 017 antecede a 022 e cobre os cenários trabalhista, institucional e fiscal. Os quatro protótipos locais foram preservados fora dos artefatos e ficam excluídos do RED.

## Technical Context

**Language/Version**: Java 8 no core, bytecode 52, e Kotlin com API explícita e alvo JVM 1.8. JDK 8 e 21 no Verify.
**Primary Dependencies**: JDK no core, core e stdlib no Kotlin. `java.time` do JDK 8 com formatadores imutáveis. A projeção do MIT usa `YearMonth` e retorna dois inteiros.
**Testing**: JUnit 5, Surefire, Failsafe, ArchUnit, JaCoCo, PIT e japicmp.
**Target Platform**: JVM. Maven Wrapper e módulos publicados existentes.
**Project Type**: Biblioteca e módulo test-only `brasil4j-exemplos`.
**Performance Goals**: Operações locais limitadas à largura dos campos. Reutilizar formatadores pré-construídos e imutáveis.
**Constraints**: API aditiva, resultado determinístico e exemplos com dados sintéticos ou vetores de fonte.
**Scale/Scope**: Pacote `tempo` do core, adaptador `kotlin.tempo`, testes, exemplos e documentação de arquitetura.

## Constitution Check

**Antes da fase 0.** `setup-plan.ps1 -Json` resolveu a spec pelo diretório explícito. O arquivo de requisitos e seu checklist correspondem aos hashes aprovados. Os itens seguintes avaliam o desenho e a estratégia prevista. As evidências de execução ficam na etapa correspondente.

- [x] **I.1–I.3.** Entrada revisada, contratos e modelo derivados, impacto de API registrado. `speckit-tasks` e a análise de consistência com as tarefas são etapas posteriores.
- [x] **II.1–II.3.** O desenho usa valores civis do JDK, com `tempo` como bloco compartilhado na constituição 0.7.0. A [decisão de arquitetura](decisao-arquitetura.md) fixa a direção das dependências; T020 verifica AR-10 no bytecode quando o pacote for introduzido.
- [x] **III.1–III.3.** TDD por comportamento com RED observado, GREEN e refatoração. Casos de regressão e consumo dos JARs nas duas linguagens.
- [x] **IV.1–IV.6.** Matriz JDK 8/21, bytecode 52, JaCoCo 90/85, japicmp, PIT no piso da base de integração e DocLint/Dokka.
- [x] **V.1–V.6.** Evidência por versão e escopo. Vetores rastreáveis, convenções delimitadas e diagnósticos que omitem entradas. Registrar fonte, revisão e alcance em `research.md` e `docs/fontes.md` e conferir a matriz com revisão independente antes do primeiro RED.
- [x] **VII.1–VII.4.** Feature em worktree própria, PR futuro para `develop` após os checks. Registrar a mudança na seção da versão no changelog.

### Design Quality Gate (VI — lenses from `.context/standards/review-checklist.md`)

- [x] **VI.1–VI.2.** Responsabilidades, limites e reuso identificados na tabela. Planejar funções pequenas e caminhos de rejeição explícitos.
- [x] **VI.3–VI.4.** Extensão pela aplicação e padrões avaliados para os pontos de variação reais.
- [x] **VI.5–VI.6.** API Java e Kotlin declarada no contrato. Compatibilidade binária, de fonte e de comportamento distintas.
- [x] **VI.7–VI.8.** Arquitetura verificável por ArchUnit, critérios rastreados a unitários, JarITs e exemplos.
- [x] **VI.9.** Avaliar este gate com Claude e Agy em modo leitura, aplicando as lentes BMAD. Revisar de forma independente o futuro diff de implementação antes da integração.

## Design Decisions

| Tópico | Decisão | Alternativa avaliada e custo | Regras |
| --- | --- | --- | --- |
| Leitura estrita | Fixar larguras e separadores com `DateTimeFormatterBuilder`, `ChronoField.YEAR` de quatro posições e resolução `STRICT`. Usar `Locale.ROOT` e `DecimalStyle.STANDARD`, consumir a entrada inteira e validar explicitamente o ano 1–9999 na leitura e na emissão. | Resolução SMART corrigiria dias inexistentes. O locale padrão da máquina faria parte do contrato. | DQ-1–DQ-5, V.3, JA-7 |
| Responsabilidades | Usar `LocalDate`, `YearMonth`, `Year` e uma projeção imutável `PeriodoMit`. Validar a faixa específica antes de escrever cada campo. | Wrappers de data, mês e ano repetiriam comparações e operações do JDK. | II.1, DQ-7, DQ-12–DQ-15 |
| Inteiro AAAAMM | Validar a largura do inteiro e delegar o mês ao parser textual compacto. Para a saída, exigir a faixa 1000–9999 e recompor com `ano * 100 + mês`. | Uma segunda gramática de mês criaria divergências entre texto e inteiro. | V.3, DQ-12, JA-7 |
| Padrões aplicados | Strategy expressa pelos enums dos perfis, fábrica estática para a projeção de MIT e Adapter Kotlin. As decisões de formato ficam fora do relógio da aplicação. | Factory genérica de formatadores, autodetecção e motor de calendário ampliariam o escopo. | VI.3, VI.4, DP-1, DP-7 |
| API e compatibilidade | Tipos novos. `Optional` no Java para entrada inválida ou ausente e extensões Kotlin com resultado anulável. Saída fora da faixa ou nula sinaliza a violação do argumento com mensagem fixa. | Devolver um ano ou data de substituição perderia a fronteira entre campo válido e inválido. | DQ-5, JA-5–JA-10, KA-1–KA-13 |
| Arquitetura | Tratar `tempo` como bloco compartilhado do core, com saída de dependência limitada ao JDK e aos tipos do próprio bloco. A Spec 022 reutiliza o mesmo pacote. Novos consumidores dependem de plano aprovado e de uma entrada na tabela de dependências. ArchUnit e documentos verificam a direção e a ausência de ciclo. Kotlin usa os formatadores do core. | Adicionar um bloco fiscal ao núcleo de datas criaria dependência entre contextos para apenas dois campos. | II.3, VI.7, AR-1–AR-10 |
| Testes | Matrizes de entradas válidas e rejeitadas por apresentação, faixas inteiras, projeção, paridade e carregamento de ambos os JARs. | Comparar apenas texto de saída poderia deixar o tipo de calendário e sua ordenação sem teste. | III.1–III.3, TQ-4–TQ-11 |

A fase 0 registra decisões e fontes em [research.md](research.md). A fase 1 fixa o [modelo](data-model.md), o [contrato Java/Kotlin](contracts/api.md) e a [validação de consumo](quickstart.md). **Reavaliação pós-design.** As faixas de entrada e de saída, os valores ausentes e os diagnósticos têm exemplos de aceitação. A implementação mantém a lógica temporal no core. A projeção limita-se às colunas oficiais já rastreadas na pesquisa. O aceite de execução exige os resultados dos gates abaixo.

### Estratégia de testes

| Requisitos e critérios | Unitários a introduzir em TDD | Evidência nos consumidores |
| --- | --- | --- |
| FR-001, FR-004, SC-001/002 | `DataBrasileiraTest` testa os dias 29/02/2024 e 29/02/2025, 0001 e 9999, anos 0, negativos e 10000. Validar ASCII, larguras, separadores, inexistência de 31/04 e diagnósticos fixos. | `DatasCompetenciasJarIT` em Java/Kotlin usa um campo de admissão AAAA-MM-DD e um de origem institucional DDMMAAAA para a mesma data. |
| FR-002/004, SC-002/003 | `CompetenciaTest` e `AnoReferenciaTest` cobrem round-trip dos três perfis, formato trocado, nulo, vazio, espaços, sinais, Unicode, ano zero, 10000, mês 00/13, largura incorreta `2025-1` e ordenação Dez/Jan. | JarIT Java/Kotlin lê `iniValid=2024-12`, lê janeiro em formato compacto e compara o valor de domínio. Conferir representação estrita anual. |
| FR-003, SC-003/004 | Competência inteira nas bordas `100001` e `999912`, rejeição de `99912`, `1000000`, meses 00/13 e negativo. `PeriodoMitTest` confere 4/2025, limites 1000 e 9999, ano fora da faixa, igualdade e falhas seguras. | Ambos os JARs convertem `202501` e projetam abril de 2025 para `MesApuracao=4` e `AnoApuracao=2025`. |
| FR-005, todos SC | Aplicar a mesma tabela de vetores aos comportamentos expostos, com cobertura de contratos e ArchUnit. | JarIT no Kotlin confirma o core e a fachada `DatasCompetenciasKt`. Exemplos didáticos Java/Kotlin percorrem data, competência e MIT sem framework de serialização. |

| Verificação | JDK 8 | JDK 21 | Evidência prevista |
| --- | --- | --- | --- |
| `clean verify` | Sim | Sim | Unitários, ArchUnit, JaCoCo ≥90% de linhas e ≥85% de branches por módulo, DocLint e relatórios Surefire dos exemplos Java/Kotlin. |
| Failsafe `*JarIT` | Sim | Sim | A classe de domínio que executa a regra vem do JAR core. No consumidor Kotlin conferir também a classe ou fachada carregada do JAR Kotlin. |
| Bytecode | Sim | Sim | `scripts/check-bytecode.py` sobre ambos os JARs, versão 52. |
| Documentação Kotlin | — | Sim | Dokka com contratos, limites e nulabilidade. |
| Compatibilidade binária e de fonte | — | Sim | Job `api-compatibility`, japicmp no core e no Kotlin. |
| Sondas de compatibilidade e regressão | Sim | Sim | Compilar consumidores da API publicada na baseline, executar com os JARs candidatos e recompilar contra esses JARs. |
| Mutação Java core | — | Sim | Job `mutation`, manter cobertura efetiva dos novos ramos e o mínimo de 90% da `origin/develop` consultada. |

O comparador japicmp usa exclusivamente a tag v0.3.2 final, no SHA d2fa03933378d378154d533b6849916729d8b84c. A versão v0.4.0-SNAPSHOT da candidata é comparada nos módulos core e Kotlin.

## Project Structure

### Documentation (this feature)

```text
specs/017-datas-competencias/
├── plan.md
├── research.md
├── data-model.md
├── contracts/api.md
└── quickstart.md
```

### Source Code (repository root)

Java em `brasil4j-core/src/main/java/io/github/brasil4j/tempo/`, com testes correspondentes. Kotlin em `io.github.brasil4j.kotlin.tempo` com `DatasCompetencias.kt` e consumer JarIT em pacote espelho. Exemplos Java e Kotlin em `brasil4j-exemplos`. Registrar o novo bloco no ArchUnit e na arquitetura. Em `docs/fontes.md`, classificar `AAAAMM` como convenção observada em Declarações da UEM, com a evidência pública de `AAAA-MM` e do MIT em entradas distintas.

## Complexity Tracking

A emenda 0.7.0 e AR-10 registram a fronteira de `tempo`. A [decisão de arquitetura](decisao-arquitetura.md) aponta a verificação ArchUnit prevista na T020.

## Conferência das fontes antes da implementação

As referências de S-1000, S-1200 e S-1299 distinguem as restrições do XSD histórico da escolha de perfil pelo leiaute. A edição retificada do MIT ancora o par numérico. As entradas mensais válidas e inválidas e a entrada anual estão mapeadas a T012–T014. O consumidor escolhe o formato pelo campo e pela edição. O código de datas permanece independente de janelas de recepção, conforme II.2 e V.2–V.6.

## Gate da release v0.4.0

Fixar a compatibilidade em v0.3.2 (d2fa03933378d378154d533b6849916729d8b84c), alcançável em develop. Empacotar a tag em diretório isolado e interromper se o SHA ou a ancestralidade divergirem. Usar japicmp no JDK 21 nos dois artefatos, e nos JDKs 8 e 21 recompilar consumidores Java e Kotlin, executar os binários antigos com ambos os pares de JARs e comparar o comportamento. Fechar primeiro a conversão de competência usada pela 022 e a regra de dependências de tempo como bloco JDK. A demonstração do MIT continua no consumidor.
