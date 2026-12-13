# Análise — Município e CEP

## Origem do escopo

A 030 substitui o número de planejamento originalmente atribuído a Município e CEP. A 015 integrada continua sendo a spec de conformidade. A worktree antiga documenta a revisão anterior e conserva seus protótipos. O material desta branch contém somente o desenho de Município e CEP na base atual.

O recorte segue o PRD e o mapa da v0.4.0. A composição de município reutiliza a Spec 005, e CEP compartilha apenas o componente de máscara. A [pesquisa](research.md) distingue a regra de apresentação das políticas de cadastro e reconfirma White_Space Unicode 15.1.

## Gate de design

A revisão independente usa Claude Sonnet em somente leitura e aplica as lentes BMAD de crítica adversarial, casos de fronteira e estrutura. Em 13/12/2026 o Claude Sonnet revisou `bf74594cb76c6d01eebef5370e684e2bb3880611` e registrou **APROVAR COM AJUSTES**, sem bloqueadores de desenho. Foram aplicados os cinco apontamentos. O contrato Kotlin distingue o código de entrada empacotado do getter e do construtor Java. O cronograma confere `CepKt` pelos JARs, restringe a aresta de arquitetura, cobre o conjunto de espaços integral e usa a URL versionada de PropList. A base da worktree foi atualizada após o MR documental da 029.

A segunda revisão do Claude Sonnet, em `59c57c93bfa78e1bf17270e711308ac62b9684c2`, confirmou os cinco ajustes e pediu que T017 identificasse o relatório como destino da evidência integral de compatibilidade. A confirmação final examinou `3b594d65e1ed3aa19143810a7b6ddba07a7e396b` e registrou **APROVAR**. A avaliação é documental.

## Speckit Analyze

Seis requisitos e quatro critérios são cobertos por 18 tarefas. A matriz indica a evidência futura.

| Requisito ou critério | Tarefas | Evidência prevista |
|---|---|---|
| FR-001, FR-002, SC-001 | T005–T007, T012 | Nome literal, Unicode 15.1, UF derivada com ausência e igualdade/hash entre subtipos. |
| FR-003, SC-004 | T007, T012, T015, T016 | Paridade da composição e da consulta municipal pelos JARs Java/Kotlin. |
| FR-004, FR-005, SC-002, SC-003 | T008–T012 | Apresentação estrita, oito dígitos, zeros, igualdade e erros fixos. |
| FR-006, SC-004 | T005, T009–T012, T015, T016 | Semântica e diagnósticos equivalentes nas duas linguagens, com consumo empacotado. |

A análise confirmou os nove artefatos, a ordem das tarefas, a cobertura de FR/SC e os links locais. Os contratos de `CodigoMunicipio`, `Uf` e `DocumentMask` foram conferidos na base atual. O blob Git do PropList 15.1 foi recalculado a partir dos bytes. Os caminhos usam a numeração 030 e a referência de compatibilidade está atualizada. A tag final v0.3.0 e sua ancestralidade foram verificadas. O diff da 030 contém apenas Markdown. A worktree 015 antiga conserva os protótipos. Sem bloqueadores documentais.

## Evidências futuras

A implementação, o TDD, os testes de JAR em JDK 8/21 e as comparações com v0.3.0 permanecem planejados.
