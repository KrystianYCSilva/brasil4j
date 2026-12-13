# Análise — Município e CEP

## Origem do escopo

A 030 substitui o número de planejamento originalmente atribuído a Município e CEP. A 015 integrada continua sendo a spec de conformidade. A worktree antiga documenta a revisão anterior e conserva seus protótipos. O material desta branch contém somente o desenho de Município e CEP na base atual.

O recorte segue o PRD e o mapa da v0.4.0. A composição de município reutiliza a Spec 005, e CEP compartilha apenas o componente de máscara. A [pesquisa](research.md) distingue a regra de apresentação das políticas de cadastro e reconfirma White_Space Unicode 15.1.

## Gate de design

A revisão independente usa Claude Sonnet em somente leitura e aplica as lentes BMAD de crítica adversarial, casos de fronteira e estrutura. Em 13/12/2026 o Claude Sonnet revisou `bf74594cb76c6d01eebef5370e684e2bb3880611` e registrou **APROVAR COM AJUSTES**, sem bloqueadores de desenho. Foram aplicados os cinco apontamentos. O contrato Kotlin distingue o código de entrada empacotado do getter e do construtor Java. O cronograma confere `CepKt` pelos JARs, restringe a aresta de arquitetura, cobre o conjunto de espaços integral e usa a URL versionada de PropList. A base da worktree foi atualizada após o MR documental da 029.

## Evidências futuras

A implementação, o TDD, os testes de JAR em JDK 8/21 e as comparações com v0.3.0 permanecem planejados.
