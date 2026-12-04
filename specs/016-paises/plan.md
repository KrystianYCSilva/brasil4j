# Implementation Plan: Spec 016 — Países e códigos por leiaute

**Branch**: `feature/016-paises` | **Date**: 2026-11-29 | **Spec**: [Requisitos](spec.md)

**Input**: [Spec](spec.md), [pesquisa](research.md), [PRD da v0.4.0](../../docs/planejamento/v0.4.0/prd.md) (R2) e [mapa de integração](../../docs/planejamento/v0.4.0/mapa-integracao.md).

## Summary

Publicar a edição inicial de 249 países e territórios como enum estável, com nome em português, gentílico quando confirmado, identificadores e DDIs por edição. As tabelas declarativas de cada consumidor preservam seu próprio código de origem.

A base da worktree é `79a5702`, com a integração do PR #28 em `develop`. A 016 entrega o catálogo e a seleção de tabelas por edição para o cenário institucional R2. A 029 usa `Pais` no exemplo institucional e o núcleo da 016 tem dependências internas restritas a Geografia.

## Technical Context

**Language/Version**: Java 8 no core, bytecode 52, e Kotlin com API explícita e alvo JVM 1.8. JDK 8 e 21 no Verify.\
**Primary Dependencies**: JDK no core, core e stdlib no Kotlin. CLDR e libphonenumber fornecem dados de entrada da geração offline. O runtime depende somente dos tipos e coleções do JDK.\
**Testing**: JUnit 5, Surefire, Failsafe, ArchUnit, JaCoCo, PIT e japicmp.\
**Target Platform**: JVM. Maven Wrapper e módulos publicados existentes.\
**Project Type**: Biblioteca e módulo test-only `brasil4j-exemplos`.\
**Performance Goals**: Índices construídos na inicialização e consultas por chaves com mapa imutável. A configuração de uma tabela custa uma passagem pelos vínculos.\
**Constraints**: API aditiva, resultado determinístico e exemplos com dados sintéticos ou vetores de fonte.\
**Scale/Scope**: Enum e três valores de edição de leiaute em `geografia`, extensões Kotlin, testes e exemplos. Dados derivados e avisos de licença versionados.

## Constitution Check

**Antes da fase 0.** `setup-plan.ps1 -Json` resolveu a spec existente na worktree atualizada. O roteiro de verificação daqui descreve evidências a produzir durante a implementação.

- [x] **I.1–I.3.** Entrada revisada, contratos e modelo derivados, impacto de API registrado. `speckit-tasks` e a análise de consistência com as tarefas são etapas posteriores.
- [x] **II.1–II.3.** Valores imutáveis, invariantes no tipo responsável e validação de cadastro na aplicação. ISO, número estatístico, DDI e código de leiaute são chaves distintas. A tabela de um leiaute é uma configuração imutável da aplicação.
- [x] **III.1–III.3.** TDD por comportamento com RED observado, GREEN e refatoração. Casos de regressão e consumo dos JARs nas duas linguagens.
- [x] **IV.1–IV.6.** Matriz JDK 8/21, bytecode 52, JaCoCo 90/85, japicmp, PIT no piso da base de integração e DocLint/Dokka.
- [x] **V.1–V.6.** Evidência por versão e escopo. Vetores rastreáveis, convenções delimitadas e diagnósticos que omitem entradas. Registrar fontes novas em `docs/fontes.md` quando as regras forem implementadas.
- [x] **VII.1–VII.4.** Feature em worktree própria, PR futuro para `develop` após os checks. Registrar a mudança na seção da versão no changelog.

### Design Quality Gate (VI — lenses from `.context/standards/review-checklist.md`)

- [x] **VI.1–VI.2.** Responsabilidades, limites e reuso identificados na tabela. Planejar funções pequenas e caminhos de rejeição explícitos.
- [x] **VI.3–VI.4.** Extensão pela aplicação e padrões avaliados para os pontos de variação reais.
- [x] **VI.5–VI.6.** API Java e Kotlin declarada no contrato. Compatibilidade binária, de fonte e de comportamento distintas.
- [x] **VI.7–VI.8.** Arquitetura verificável por ArchUnit, critérios rastreados a unitários, JarITs e exemplos.
- [x] **VI.9.** Claude e Agy revisaram o desenho em duas rodadas. As decisões e a análise das tarefas estão em [analysis.md](analysis.md). A revisão da futura implementação está planejada em T026.

## Design Decisions

| Tópico | Decisão | Alternativa avaliada e custo | Regras |
| --- | --- | --- | --- |
| Catálogo enumerável | Fixar os dados da origem em uma edição por artefato. Constantes alfa-2 estáveis e consultas independentes para alfa-2, alfa-3, número estatístico e DDI. | Converter todos os códigos em um único índice perderia a identidade do sistema de códigos. Catálogo remoto exigiria disponibilidade de serviço. | II.1, DQ-2, DQ-7, JA-9 |
| Fontes de dados | Gerar o catálogo com os blobs pinados e `gentilicos-v1.tsv` versionado. A edição inicial publica só BR, PT e AR com a proveniência individual descrita na pesquisa. Incluir o TSV e seu hash no manifesto. Índices e enum usam o mesmo conjunto derivado. | Incluir bibliotecas CLDR/libphonenumber no runtime aumentaria dependências e ampliaria o escopo para além de metadados. | IV.2, V.1–V.3, AR-1 |
| DDI | O gerador emite os DDIs de cada país em ordem numérica. O núcleo preserva essa ordem na lista imutável e usa a chave alfa-2 para ordenar os destinos no índice inverso. Associação por território e índice reverso preservam compartilhamento. | Uma chave exclusiva por país ou DDI perderia associações como SH e o plano compartilhado do código 1. | DQ-12, DQ-18, V.3 |
| Edição de leiaute | Fábrica recebe origem, edição e coleção de pares literais. O resultado carrega os dados da origem e um país opcional. A fábrica publica o valor somente após verificar todos os vínculos. | Uma tabela embutida misturaria proveniência de edições e exigiria licença integral ainda indeterminada. Um mapa pronto perderia a possibilidade de detectar duas linhas conflitantes. | II.2, VI.3, DQ-5, DQ-11 |
| Padrões aplicados | Enum e value object para identificadores estáveis. Fábrica estática para validar a edição, composição dos vínculos e Adapter para presença opcional no Kotlin. | Repository ou Service global exigiria infraestrutura e misturaria o ciclo de vida do catálogo ao do consumidor. | VI.4, DP-2, DP-7, DP-8 |
| API e evolução | Adições Java e Kotlin. Preservar constantes, ordinais já publicados e significado das três chaves na mesma major. Registrar as mudanças de DDI e gentílicos por edição em manifesto e diff. A adição de constante pode afetar `switch` e `when` exaustivos quando os consumidores recompilam. | Gerar novamente toda a ordem do enum em cada atualização de ISO alteraria os ordinais existentes. DDI conserva sua ordenação própria. | I.2, JA-8–JA-10, KA-1–KA-13 |
| Limite de arquitetura | Isolar carga e índices em helpers package-private dentro de geografia. Modelo Java usado diretamente pelas extensões Kotlin. | Uma abstração de catálogo genérico abriria uma API sem segundo uso concreto. | VI.2, VI.7, AR-1–AR-8 |
| Verificação de dados | Conferir a edição gerada, fontes, avisos, vetores independentes e política de atualização em testes offline. | Comparar o catálogo apenas com a saída do próprio gerador deixaria erros de extração invisíveis. | V.2, VI.8, TQ-4–TQ-11 |
| Contrato Java | Enum estável para identificadores e tipos finais com fábrica, igualdade por campos e diagnósticos fixos para configurações de leiaute. Copiar vínculos antes de expor a edição imutável. | A API de mapa mutável permitiria alterar o significado de códigos já interpretados na edição. | VI.1, VI.5, JA-1–JA-7 |
| Adaptador Kotlin | Extensões de consulta com receptor anulável, `typealias` para os tipos do núcleo e conversão de `Optional` para nulabilidade. | Tipos Kotlin próprios duplicariam identidade e validação. | VI.6, KA-1–KA-3, KF-1–KF-4 |
| Evolução e vigência | O catálogo mantém a resolução dos três identificadores e documenta retiradas por edição. O status de vigência em runtime fica reservado a um caso de uso com fonte e contrato próprios. A ordem de exibição por alfa-2 usa o comparador da chave. | Acrescentar status com a edição inicial ampliaria a API e exigiria fonte e semântica próprias. | I.2, JA-8–JA-10, DQ-16 |
| Curadoria DDI | Fixar no manifesto a revisão e o hash do TSV de agregações e exclusões. Um identificador novo sem classificação interrompe a geração. | Descartar automaticamente qualquer identificador externo ocultaria alterações da fonte que exigem revisão. | V.2, VI.2, TQ-4 |
| Evidência offline | O `verify` usa vetores independentes, gentílicos com evidência, avisos do JAR e um SHA-256 versionado da projeção pública completa. O gate de manutenção reexecuta a geração determinística com insumos locais pinados para comparar a saída. O Verify em JDK 21 roda também as fixtures de manutenção sem rede. | Distribuir os XMLs completos ampliaria o artefato. Derivar as expectativas só da saída gerada deixaria divergências dos insumos invisíveis. | V.2, VI.8, TQ-4, TQ-11 |

A fase 0 registra decisões e fontes em [research.md](research.md). A fase 1 fixa o [modelo](data-model.md), o [contrato Java/Kotlin](contracts/api.md) e a [validação de consumo](quickstart.md). **Reavaliação pós-design.** As consultas de catálogo e de leiaute têm suas fronteiras definidas no contrato. As lacunas de licenças e de gentílicos permanecem explícitas e o conjunto mínimo tem fontes conferidas. O aceite de execução exige os resultados dos gates abaixo.

### Estratégia de testes

| Requisitos e critérios | Unitários ou gate de dados planejados | Evidência nos consumidores |
| --- | --- | --- |
| FR-001–003, SC-001/005 | `PaisTest` confere 249 constantes, unicidade e todos os round-trips pelos três índices. Vetores independentes BR, AF, PT, AR, AQ, TW. Testar ausências para AN, XK, agrupamento, minúscula, largura curta, espaços laterais, Unicode e nulo. `PaisProvenienciaTest` compara todos os gentílicos publicados contra o TSV e exige exatamente BR, PT e AR. | `PaisesJarIT` Java/Kotlin confirma BR/BRA/076 e AF/004, gentílico mínimo, ausência explícita e a edição do catálogo. |
| FR-004, SC-002 | Checar vínculos nos dois sentidos, unicidade, ordem e imutabilidade. Cobrir 1, 212 → EH/MA, SH → 247/290, ausência em AQ, +1, 01, vazio, 0, 1234, espaços laterais, Unicode, nulo e 809/999 sem vínculo. A fixture de geração com `10`, `2`, `100` deve produzir `2`, `10`, `100`. Na consulta inversa, uma fixture de evolução deve distinguir a ordem alfa-2 da sequência de declaração. | Ambos os JarITs leem DDI compartilhado e múltiplo preservando ordenação. `Paises.kt` fornece uma fachada com origem verificável no JAR Kotlin. |
| FR-005/006/008, SC-003/004 | `EdicaoTabelaPaisesTest` cobre duplicatas e conflito em ambas as ordens, N códigos para um país, caixa, vazio, espaços, zeros, tabela vazia, código desconhecido, cópia defensiva e `Iterable` de passo único. Verificar igualdade/hash por campos, inclusive equivalência do mesmo mapa após reordenação e repetição idêntica. Asserir ausência de entrada nos diagnósticos, tipos e mensagens exatas para nulos e branco ASCII em origem/edição, inclusive elemento nulo no `Iterable`. Texto só com U+00A0, U+2003, U+0000, U+001C ou U+0085 continua literal. | JarITs e exemplos em cada linguagem consomem 105/Brasil no eSocial e vínculos sintéticos de duas edições do Inep. Conferir resultado literal e ausência sem rede. |
| FR-008, SC-004 | `PaisesKotlinTest` cobre receptor nulo nas quatro extensões de texto, presença/ausência em `gentilicoOrNull` e `paisOrNull`, e proteção das listas inclusive por um consumidor Kotlin. | Ambos os JarITs confirmam resultados das três histórias nos dois JDKs. |
| FR-007/009, SC-004/006 | Teste offline de manutenção valida TSV de gentílicos contra chaves duplicadas, chaves fora do catálogo como AN/XK, evidência incompleta e hash divergente. Exercita território DDI desconhecido, geração determinística e manifesto anterior com retirada, adição ao final preservando ordinais, tentativa rejeitada de reatribuir cada uma das três chaves e uma adição e uma retirada de DDI. A prova com os blobs pinados pertence ao gate de manutenção. | O JarIT Java abre o `JarFile` do `codeSource` de `Pais` e confere as atribuições do CLDR e libphonenumber, os termos Unicode v3 e Apache-2.0 e o aviso da transformação dos dados. Arquivar os hashes, as diferenças e as sondas de compatibilidade. |

| Verificação | JDK 8 | JDK 21 | Evidência prevista |
| --- | --- | --- | --- |
| `clean verify` | Sim | Sim | Unitários, ArchUnit, JaCoCo ≥90% de linhas e ≥85% de branches por módulo, DocLint e relatórios Surefire dos exemplos Java/Kotlin. |
| Failsafe `*JarIT` | Sim | Sim | A classe de domínio que executa a regra vem do JAR core. No consumidor Kotlin conferir também a classe ou fachada carregada do JAR Kotlin. |
| Bytecode | Sim | Sim | `scripts/check-bytecode.py` sobre ambos os JARs, versão 52. |
| Documentação Kotlin | — | Sim | Dokka com contratos, limites e nulabilidade. |
| Compatibilidade binária e de fonte | — | Sim | Job `api-compatibility`, japicmp no core e no Kotlin. |
| Sondas de compatibilidade e regressão | Sim | Sim | Compilar consumidores da API publicada na baseline, executar com os JARs candidatos e recompilar contra esses JARs. |
| Mutação Java core | — | Sim | Job `mutation`, manter cobertura efetiva dos novos ramos e o mínimo de 90% da `origin/develop` consultada. |
| Fixtures de manutenção | — | Sim | Executar a suíte Python no job `verify (21)`. Usar somente fixtures de teste e checar a produção do digest e a evolução de chaves e vínculos. |

O CI usa a última tag ancestral disponível para japicmp. A referência desta base é a `v0.3.0` final, commit `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. A comparação local usa essa mesma release. As sondas de regressão incluem comportamentos da API publicada e compilação de consumidores nos JDKs 8 e 21. O job de compatibilidade isolado executa no JDK 21. Exemplos Surefire e testes de JAR têm relatórios próprios.

## Project Structure

### Documentation (this feature)

```text
specs/016-paises/
├── plan.md
├── research.md
├── data-model.md
├── contracts/api.md
└── quickstart.md
```

### Source Code (repository root)

Java no pacote `io.github.brasil4j.geografia`, Kotlin em `io.github.brasil4j.kotlin.geografia` com arquivo `Paises.kt`. A 029 usa `Pais` no módulo `brasil4j-exemplos`. A implementação atualiza a descrição de Geografia e verifica em ArchUnit a fronteira JDK-only dos novos tipos. O gerador offline fica em `scripts/`, com testes Python de manutenção em `scripts/tests/`. O TSV canônico de gentílicos fica em `brasil4j-core/src/test/resources/io/github/brasil4j/geografia/paises/gentilicos-v1.tsv`. O caminho explícito permite ao gerador e ao teste JVM usar a mesma versão, sem duplicar o TSV. Curadoria de DDI e manifesto ficam em `scripts/dados/paises/`. Avisos e licenças acompanham o JAR core em `META-INF/NOTICE` e `META-INF/licenses/`. O JarIT Java confere os recursos pelo JAR carregado. A implementação registra o catálogo e os perfis em `docs/fontes.md`.

## Complexity Tracking

Sem exceção arquitetural. Geração e conferência da edição acontecem na manutenção do catálogo. Os contratos de runtime usam os componentes existentes da plataforma.

## Gate da release v0.4.0

Fixar a compatibilidade em v0.3.0 (ce84367ebafb22d0b75b4d76978d3bb16efb791a), alcançável em develop. Empacotar a tag em diretório isolado e interromper se o SHA ou a ancestralidade divergirem. Usar japicmp no JDK 21 nos dois artefatos, e nos JDKs 8 e 21 recompilar consumidores Java e Kotlin, executar os binários antigos com ambos os pares de JARs e comparar o comportamento. Conferir licença e retenção de dados por origem e por edição. Conferir catálogo e preservação do código externo antes de aceitar as histórias de mapeamento.
