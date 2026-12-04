# Análise · Inscrições cadastrais

### Registro histórico do rascunho

2026-11-28, antes da implementação. FR-001 a FR-003 são verificáveis em T002–T003, FR-004 em T004. T005 fecha a rastreabilidade de V.2–V.6. O plano cobre I.2, I.3, III.1–III.3, IV.1–IV.2 e VI.1–VI.8. Sem conflito entre requisitos, plano e tarefas identificado no recorte.

## Pareceres independentes — 2026-12-04

| Revisor | Papel | Veredito |
|---|---|---|
| Claude | TL | APROVAR COM AJUSTES |
| Antigravity | QA | REPROVAR |

Os dois pareceres válidos vieram na repetição com o mesmo conjunto de anexos. A chamada inicial do Claude terminou em `ECONNRESET`. A chamada inicial do Agy encontrou bloqueio de autenticação e gravação do estado local no sandbox. Os pareceres brutos ficaram na pasta local `.squad-reviews/2026-12-04-spec-018-design/`.

### Consolidação e decisão do principal

- **Aceitos como bloqueadores documentais** · base de compatibilidade, localização dos tipos e dos testes, categorias de falha, cobertura dos vetores e do contrato, e RED de comportamento novo. Ver C1, C2, F1, E1 e E2. Todos os achados de severidade alta foram tratados como pendências, com escopo detalhado abaixo.
- **Aceitos como ajustes do próximo passe** · nomear o decorador `DocumentParser.withRule`, preservar sequências repetidas como entrada estrutural, garantir derivação Kotlin, declarar a falha para argumento nulo de fábrica sem incluir a entrada, registrar execução dos gates e documentar o pacote. Para US2, demonstrar a seleção explícita por metadado de origem. A decisão de privacidade de FR-005 vale para os novos tipos e preserva o contrato já publicado de CNPJ.
- **Verificações que resolvem ressalvas** · `Cnpj.getRoot(): String` existe na tag `v0.3.0`, portanto a derivação por esse método é viável. `Cnpj.toString()` devolve o canônico nessa tag. O builder de `DocumentParsers` classifica nulo e vazio como MISSING na base examinada. A política de caixa da raiz isolada é a da spec, com regressão de CNPJ registrada separadamente. O `analysis.md` já existia na worktree como registro histórico, fora do anexo enviado. A imutabilidade integra o aceite. A suíte concorrente dedicada fica condicionada à introdução de estado compartilhado mutável.
- **Sequência** · corrigir os artefatos e planejar o alinhamento da base de `develop` preservando os protótipos locais. Em seguida, repetir o analyze e devolver os bloqueadores ao mesmo par de revisores.

## Conferência dos artefatos e dos gates — 2026-12-04

**Resultado do `speckit-analyze`** · A spec ainda requer ajustes antes da implementação. A checagem de pré-requisitos do Spec Kit retornou spec, plano, tasks e artefatos auxiliares na worktree `feature/018-inscricoes-cadastrais`. Os hashes de spec, pesquisa e checklist coincidem com o registro da revisão anterior.

| ID | Categoria | Severidade | Local | Achado e ajuste |
|---|---|---|---|---|
| C1 | Constituição | Crítica | tasks.md:10,42; plan.md:23–24 | T004 admite caracterização no lugar do RED de um comportamento novo, em conflito com III.1. Exigir RED demonstrado em base isolada sem o protótipo. Reservar caracterização para comportamento que já faz parte da base. |
| C2 | Constituição | Crítica | tasks.md:51–52; quickstart.md:15–17 | IV.4 exige a release vigente. A tag final `v0.3.0` existe em `ce84367`. A worktree em `2e846b8` ainda resolve `v0.2.0` no CI por ancestralidade. Planejar continuação em base de `develop` com a release alcançável e aceitar apenas a comparação final dos dois módulos com `v0.3.0`. Adotar o piso PIT efetivo do POM da base integrada (90% no `origin/develop` examinado, 89% na worktree antiga). Registrar o score e o piso efetivos no candidato. |
| F1 | Inconsistência | Alta | plan.md:75–77; tasks.md:21–43 | O layout documentado concentra os testes em `identidade/cnpj`, enquanto CNO, CAEPF e CEI são cadastros distintos em `identidade/inscricoes`. Nomear arquivos alvo, separar os testes da raiz e registrar a fronteira no ArchUnit (VI.5, VI.7). |
| E1 | Cobertura | Alta | data-model.md:5–19; tasks.md:22,32,42 | Os quatro valores canônicos possuem gramática restrita, mas falta nomear e citar cada campo canônico no modelo e nas tarefas de implementação correspondentes. |
| E2 | Cobertura | Alta | spec.md:56–61,91–96; research.md:15–19; tasks.md:21,31,41 | A cobertura de FR/SC é parcial nos limiares. Fixar três vetores sintéticos distintos com zero inicial, categorias MISSING/INVALID_FORMAT, privacidade de `toString` e diagnósticos nos quatro tipos, minúsculas, Unicode, limites 7/9/14 da raiz, igualdade de raiz entre modos, regra externa chamada apenas após a estrutura e o vetor derivado do CNPJ da spec. Usar o contrato parametrizado de `DocumentParser`. |
| E3 | Cobertura | Média | contracts/api.md:21; tasks.md:23,33,43 | Garantir a mesma API observável no JAR Kotlin, incluindo derivação por `RaizCnpj.from(Cnpj)` e os motivos de rejeição, com reutilização do mesmo núcleo e sem nova dependência. |
| F2 | Inconsistência | Média | contracts/api.md:25; tasks.md:49–52 | O contrato menciona falha de DV fora do perfil desta spec. Remover a menção e tornar verificáveis os passos de bytecode, API, exemplos, proveniência, arquitetura, README e changelog. Registrar a JVM real e o codeSource de cada consumo. |

### Cobertura

| Requisito | Tarefas | Observação |
|---|---|---|
| FR-001 e SC-001 | T003, T005–T007, T014 | Larguras previstas. Terceiro vetor distinto iniciado por zero precisa ser fixado. |
| FR-002 e SC-004 | T005–T010, T014 | Tipos distintos e texto preservado previstos. |
| FR-003 e SC-002 | T011–T013 | Modos previstos. Igualdade de raiz e entrada numérica idêntica em ambos precisam de asserções. |
| FR-004 e SC-005 | T005–T007, T011–T013, T017 | Derivação e presença previstas. Fixar categorias, vetor publicado e paridade Kotlin. |
| FR-005 e SC-003 | T005–T013 | Privacidade e gramática cobertas parcialmente. Explicitar cobertura nos quatro tipos. |
| FR-006 e SC-006 | T005–T007, T011–T013 | Composição prevista no contrato. Especificar validação estrutural, ordem e rejeição por política nos tipos expostos. |

- **Métricas** · 6 FRs, 6 SCs, 18 tarefas abertas, 12/12 critérios associados ao menos a uma tarefa e 2 achados críticos. A contagem inclui 1 ambiguidade de contrato (categorias de rejeição) dentro de E2 e 0 duplicidades materiais. A associação mede rastreabilidade, com lacunas explícitas na tabela.
- **Campos com restrições** · valores canônicos de Cno, Caepf e Cei (data-model.md:5–11, T006), e de RaizCnpj (data-model.md:17–19, T012). Zero de quatro com citação exata no item de implementação.
- **Tarefas transversais** · setup, proveniência, documentação, gate de testes, compatibilidade e registro de evidências têm vínculo com os princípios constitucionais.
- **Execução** · checagens documentais realizadas. Testes, builds e verificações por JAR permanecem como tarefas futuras.


## Rodada 2 — pareceres e speckit-analyze em 2026-12-04

O Claude (TL) e o Agy (QA) devolveram **APROVAR COM AJUSTES** para o mesmo snapshot. Os anexos foram revisados em modo leitura, com lentes BMAD de crítica adversarial, casos de borda e lacunas de verificação. Os pareceres integrais ficam localmente em `.squad-reviews/2026-12-04-spec-018-design-r2/`.

| Achado | Decisão e evidência documental |
|---|---|
| Compatibilidade e ancestry (Claude 2, IV.4) | Base fixada em `v0.3.0` (`ce84367ebafb22d0b75b4d76978d3bb16efb791a`). T001/T017, plano e quickstart exigem interrupção em caso de SHA divergente ou tag fora da ancestry. A tag é ancestral do `origin/develop` conferido. T001 ainda está aberta para a branch candidata, após o merge anunciado pelo mantenedor. |
| RED da US2 (Claude 1, Agy 2, III.1) | Igualdade por espécie entra no RED/GREEN de T005/T006. T008/T009 testam e produzem a seleção pelo metadado no exemplo, partindo do GREEN da US1. T004 fixa o último GREEN pertinente, isola o protótipo e exige evidência da falha por comportamento. |
| Paridade (Agy 1 e 3, Claude 5, III.2–III.3, VI.6) | T007/T013 separam testes unitários Kotlin e JarITs. T011 cobre categorias, espaços, equivalência de derivação e ordem/chamadas da regra em ambos os modos. O contrato e T014 explicitam o uso de `parser().withRule` por Kotlin. |
| Privacidade (Agy 4, V.4) | T005/T011 e contrato exigem ausência da entrada e do canônico como substrings em representação, resultado e diagnósticos. |
| Status, fachada e PIT (Claude 3, 4 e 6) | Plano referencia a spec como documento da rodada. O nome `RaizCnpj.kt` segue o padrão local `Cnpj.kt` para extensões (VI.6). O quickstart registra que o comando de mutação replica a configuração do CI, que desativa JaCoCo apenas nesse job (IV.5). |

### Resultado do speckit-analyze após as correções

**Sem bloqueadores documentais identificados.** Pré-requisitos do Spec Kit presentes e nenhuma extensão de análise configurada. Os artefatos revisados preservam os hashes da spec, da pesquisa e do checklist. As cinco assinaturas Kotlin estão iguais no plano e no contrato.

| Cobertura funcional | RED, GREEN e consumo |
|---|---|
| FR-001 e SC-001 · larguras e vetores | T003, T005–T007 |
| FR-002 e SC-004 · igualdade e origem | T005–T010, T014 |
| FR-003 e SC-002 · modos da raiz | T011–T013 |
| FR-004 e SC-005 · derivação, presença e regressão do CNPJ | T005–T007, T011–T013, T017 |
| FR-005 e SC-003 · formato e ocultação | T005–T007, T011–T013 |
| FR-006 e SC-006 · regra externa | T005–T007, T011–T014 |
| `Cno.valorCanonico`, `Caepf.valorCanonico` e `Cei.valorCanonico` | Âncoras canônicas no modelo vinculadas a T006 |
| `RaizCnpj.valorCanonico` | Âncora canônica no modelo vinculada a T012 |

**Métricas** · 6 FRs, 6 SCs, cobertura documental de 12/12, 4/4 campos, 18 tarefas abertas, 0 conflitos constitucionais, 0 ambiguidades impeditivas e 0 duplicidades materiais. A cobertura aqui é rastreabilidade, com resultados de runtime reservados a T016/T017.

A próxima etapa autorizável começa pela T001, depois da atualização de `develop`, e segue a T004 antes de qualquer GREEN. Nenhum teste, build, mudança de código ou atualização de branch fez parte desta rodada.
## Implementação e gates — 2026-12-04

Branch `feature/018-inscricoes-cadastrais` atualizada localmente para `e7b8fb0`, após o PR 25 de develop. A release `v0.3.0` resolve para `ce84367ebafb22d0b75b4d76978d3bb16efb791a` e é sua ancestral. Os seis protótipos ficaram arquivados com os hashes conferidos. A implementação parte de uma extração limpa de `e7b8fb0` e emprega os contratos aprovados, inclusive `CnpjValidationMode` e `DocumentParser.withRule`.

| Ciclo | RED no checkout isolado | GREEN |
|---|---|---|
| T005–T006, CNO/CAEPF/CEI | Maven test com `CnoTest,CaepfTest,CeiTest` falhou pela ausência dos tipos públicos. | 61 casos Java, incluindo contrato reutilizável e identidade por espécie. |
| T007, adaptadores de inscrição | Kotlin test-compile falhou pela ausência de `toCnoResult`, `toCaepfResult` e `toCeiResult`. | Teste unitário das três extensões e consumo empacotado nos dois JDKs. |
| T008–T010, origem declarada | Java test-compile falhou pela ausência da seleção `InscricaoDeclarada` no exemplo, sobre os tipos GREEN da US1. | O exemplo separa CNO/CEI com o mesmo texto e preserva a origem sem espécie. |
| T011–T012, raiz | Maven test falhou pela ausência de `RaizCnpj`, com US1 e US2 preservadas. | Contrato dos dois modos, identidade, derivação, fronteiras e política no GREEN. |
| T013, adaptador da raiz | Kotlin test-compile falhou pela ausência de `toRaizCnpjResult` e `toRaizCnpj`. | Testes unitários e de consumo empacotado nos dois JDKs. |

| Gate | Resultado |
|---|---|
| `mvnw.cmd -B -ntp clean verify` em Corretto 8u512 e 21.0.13.1 | **22.643 testes aprovados por JDK**, dos quais 210 são integrações Failsafe, com 4 JarITs novos da 018. JaCoCo nos dois módulos publicados, ArchUnit, JavaDoc/DocLint nos dois JDKs e Dokka no JDK 21 aprovados. Os exemplos Java e Kotlin executaram no reactor em ambos. |
| Bytecode | Classe 52 em todos os arquivos de classe dos dois pares de JARs. |
| PIT no JDK 21 | **91%**, 1.903 mutações eliminadas de 2.082, acima do piso de 90%. |
| japicmp no JDK 21 | Comparação de core e Kotlin com os JARs empacotados da tag final passou sem incompatibilidade de fonte ou binária. |
| Sondas de consumidores Java/Kotlin | Nos JDKs 8 e 21, recompilação contra candidato, execução de binários da release contra os dois pares de JARs e equivalência dos cinco resultados por combinação. Os testes existentes também conferiram as regressões do reactor. |

Os registros desta execução inicial ficam na área local de evidências.

## Revisão do diff após o PR #27

A branch foi atualizada para `11e222d`, commit de integração do PR #27 em `develop`. A `v0.3.0` final segue como base de compatibilidade (IV.4). A atualização preservou os protótipos e a regra AR-10 já integrada.

| Parecer independente (VI.9) | Ajustes no candidato |
|---|---|
| Claude (TL) · Aprovar com ajustes | O parser de raiz aceita apenas `NUMERIC` e `ALPHANUMERIC`. O CSV sintético passou a ser lido pelos testes parametrizados. ArchUnit delimita as dependências do pacote de inscrições. Os testes cobrem os limites de largura e verificam a origem do JAR do núcleo durante o consumo Kotlin. A derivação explicita a garantia do modelo `Cnpj` e cobre um objeto aceito pelo perfil de formato do CNPJ completo. |
| Agy (QA) · Reprovou a primeira rodada pelo uso de evidências da base anterior | A verificação foi repetida na base atual. Os testes adicionais cobrem Unicode na largura esperada, ausência de dados em Kotlin e sigilo do valor em diagnósticos Java e Kotlin. |
| Agy (QA) · Aprovou com ajustes na segunda rodada | O fechamento registra os gates da base atual. A cobertura adicional verifica a privacidade de `Rejection.toString()` em Java/Kotlin, a entrada com só o último dígito Unicode, a raiz de zeros nos dois modos e as rejeições no JarIT Java da raiz. O contrato de testes compartilhado já verifica a ordem das regras, a classificação de ausências e a mensagem segura de `parseOrThrow`. |

O teste `RaizCnpjTest#recusaModoDeFormatoDoCnpjCompleto` ficou RED antes da correção porque nenhuma `IllegalArgumentException` era lançada. A seleção explícita dos perfis tornou o teste GREEN. O contrato registra a rejeição de `FORMAT_ONLY` e o tratamento de modo nulo.

| Gate na base `11e222d` | Resultado |
|---|---|
| `clean verify` em Java `1.8.0_512` e `21.0.13.1` | **22.662 testes aprovados por JDK**. Passaram JaCoCo, ArchUnit, DocLint, os exemplos em Java/Kotlin e Dokka no JDK 21. |
| Consumo empacotado | Os quatro JarITs da 018 passaram em cada JVM. O `codeSource` aponta para os JARs do núcleo e da fachada Kotlin. Os pares de JARs foram verificados como bytecode 52. |
| PIT no JDK 21 | **92%**, 1.910 mutações eliminadas de 2.082, acima do piso de 90%. Na primeira tentativa, dois casos de tempo máximo em Finanças falharam na coleta de cobertura sob carga. A execução isolada completou o gate. |
| Compatibilidade com a `v0.3.0` | O japicmp passou nos dois módulos publicados. Em cada combinação de Java/Kotlin e JDK 8/21, as fontes consumidoras recompilaram, os binários anteriores executaram com os JARs candidatos e os cinco resultados permaneceram equivalentes. |
| Cobertura acrescentada após a segunda rodada | `verify` focado passou em 135 testes por JDK, incluindo os quatro JarITs e os exemplos Java/Kotlin. Esta execução selecionou as suítes da 018 e dispensou o gate global de cobertura, que já havia passado no `clean verify`. |
