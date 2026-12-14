# Implementation Plan — RG legado e CIN

**Branch** `feature/023-rg-cin` · **Revisão** 2026-12-05 · **Spec** [spec.md](spec.md)

## Summary

A 023 atende a duas leituras de cadastro: recuperar o número literal de RG histórico com sua expedição declarada e registrar a CIN como composição de CPF e validade informada. O exemplo trabalhista extrai o campo histórico `nrRg`. A transição de RG antigo é demonstrada como política do consumidor.

O recorte concretiza [PRD](../../docs/planejamento/v0.4.0/prd.md), AD-4 e validade documental da [arquitetura de release](../../docs/planejamento/v0.4.0/arquitetura.md). `VigenciaData` vem do [contrato da 022](../022-vigencias/contracts/api.md). A 017 é dependência transitiva pela 022, e o exemplo usa datas já interpretadas. O CPF e os contratos de documentação existem na `v0.3.0`.

## Technical Context

| Área | Decisão |
| --- | --- |
| Runtime | Core Java 8 e JDK puro. Kotlin delega ao Java com API explícita, core e stdlib, target JVM 1.8. |
| Dependência | `identidade.rg` usa JDK e a raiz exata de Identidade. `identidade.cin` usa JDK, `Cpf` e `VigenciaData` por classe exata. |
| Verificação | JUnit 5, Surefire, Failsafe, ArchUnit, JaCoCo ≥90% linhas/≥85% ramos em core e Kotlin, PIT ≥90% no 21, DocLint e Dokka. |
| Compatibilidade | Aditiva com `v0.3.0` final em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. Caracterizar também o contrato da 022 no SHA de `develop` escolhido em T001. |
| Consumo | Execução Java/Kotlin pelos JARs em JDK 8 e 21, com bytecode 52 nos dois artefatos. |

## Constitution Check

- [x] **I.1–I.3, II.1–II.3.** Especificação e testes planejados antes da implementação. Identidade compõe o bloco temporal pelas arestas explícitas de AR-10.
- [x] **III.1–III.3, IV.1–IV.6.** RED por invariante e consumo empacotado. A matriz do [roteiro](quickstart.md) fixa plataforma e linhas de base.
- [x] **V.1–V.6.** O [conjunto de fontes](research.md) separa norma, referências históricas, práticas observadas e política do consumidor. Entradas e datas pessoais ficam fora dos diagnósticos.
- [x] **VII.1–VII.3.** Worktree própria e integração futura pelo Gitflow.

### Design Quality Gate

- [x] **VI.1–VI.4.** Usar composição, fábrica de parser e as regras publicadas `ValidationRule` e `ValidationResult`. O consumidor interpreta a origem e escolhe a aceitação.
- [x] **VI.5–VI.6.** API Java aditiva e Kotlin com leitura anulável. Fim desconhecido e fim sem termo são escolhas observáveis.
- [x] **VI.7–VI.8.** ArchUnit audita as arestas exatas; gramática, origem, CPF, vigência e transição têm evidência independente.
- [x] **VI.9.** O Claude aprovou desenho e tarefas na segunda rodada. O diff futuro de implementação tem revisão própria.

## Design Decisions

| Tema | Decisão | Alternativa avaliada | Regras |
| --- | --- | --- | --- |
| Literal histórico | Preservar a largura de `nrRg` por caracteres XML 1.0 e manter pontuação e espaços. Recusar controles e números integralmente Zs pela UCD 15.0.0 como política documentada do perfil. | Coagir a número, normalizar Unicode ou inferir DV perderia dados e misturaria gramáticas estaduais. | V.3–V.6, VI.1 |
| Expedição e regra | O parser do número é reutilizável. O registro retorna `ValidationResult<RgLegado>` por linha e recebe `ValidationRule` opcional por sobrecarga. A regra vê todos os campos aceitos e metadados inválidos têm códigos fixos. | Aplicar a regra antes de enriquecer o número impediria escolher política por origem. Inferir UF pelo texto combinado exigiria heurística de aplicação. | VI.3–VI.5, DQ-13 |
| RG e geografia | Somente `NumeroRgLegado` implementa `Document`, com identidade canônica. `RgLegado` compõe o número e origens literais. Isso permite a composição do parser publicado sem usar o número como chave global de expedição. O consumidor pode consultar a própria tabela de UF. | Fazer o registro implementar `Document` violaria a identidade canônica do contrato publicado. A base `AbstractDocument` atende somente ao número. Compor `Uf` no core cruzaria AR-5. | II.3, VI.2–VI.4, AR-5 |
| CIN e vigência | `Cin` compõe o `Cpf` fornecido e a declaração temporal opcional. A aplicação escolhe o modo público de CPF na origem. Ausente usa fábrica distinta e fim sem termo usa `VigenciaData.semFim`. | Uma subclasse de CPF ou um segundo identificador confundiria via e cadastro. Calcular prazo pela idade substituiria o dado declarado. | II.2–II.3, V.5, VI.2 |
| Arestas | Registrar `rg` → JDK, pacote próprio e raiz exata `identidade`; `cin` → JDK, pacote próprio, `Cpf` e `VigenciaData` exatos. Core externo aos dois pacotes fica sem aresta de volta, salvo decisão explícita de consumo futura. Autorizar `cin` → `VigenciaData` na tabela antes do código. | Uma abertura aos pacotes inteiros de CPF/tempo permitiria dependências fora do contrato. | II.3, VI.7, AR-5–AR-10 |
| Transição e validade | Exemplo recebe nascimento, referência e limite. A orientação MGI fornece 28/02/2032 ao vetor geral. Vencimento declarado da CIN é outra informação. | Uma fábrica que consultasse relógio ou regra jurídica a cada parse mudaria resultados conforme o contexto. | II.2, III.1, V.5–V.6 |

## Estratégia de testes

| Rastreio | Evidência planejada |
| --- | --- |
| FR-001/002, SC-001/002 | Limites 1/2/14/15 com caracteres suplementares; forma literal, Unicode combinado, Zs, controles, FFFE/FFFF e substituto isolado. Exercitar U+180E, reclassificado entre as versões Unicode dos JDKs alvo. Metadados independentes, erro fora de gramática, sigla desconhecida e regra posterior vendo a origem. |
| FR-003, SC-003 | CPF sem reinterpretação, períodos ausente/finito/sem termo, pontas, dia único e extremo máximo declarado. Importação didática recusa datas parciais e preserva a causa sem eco. |
| FR-004, SC-004 | Transição com idade exatamente 60 em 01/03/2022 e data de nascimento no dia seguinte. Conferir 28/02, 29/02 e 01/03/2032. Outro limite é vetor sintético, e o exemplo usa uma consulta anterior à vigência para provar a fronteira de avaliação. |
| FR-005/006, SC-005/006 | Marcadores fixos e mensagens sem entrada. Formatação explícita, igualdade e uso de `Cpf`/período tipados. JarITs provam origem de classes e paridade entre Java/Kotlin. |

## Project Structure

- Core em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/rg` e `identidade/cin`, com testes correspondentes.
- Fachadas em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/rg/RgsLegados.kt` e `identidade/cin/Cins.kt`.
- Fixtures sintéticas e fluxo histórico/documental em `brasil4j-exemplos`. O [contrato](contracts/api.md) fixa assinaturas. O [modelo](data-model.md) liga campos às tarefas.

## Complexity Tracking

Uma passagem pelo número verifica ponto de código e preserva o literal. O número reutiliza `DocumentParser.withRule` para regras sobre o literal. O registro usa `ValidationRule` após validar todos os campos. O reconhecimento de XML e os atos de aceitação ficam na fonte consumidora. O registro aplica uma cadeia fixa de validação e devolve rejeição por linha. T002 registra a tabela e a direcionalidade antes do primeiro RED. T001 condiciona o primeiro RED à 022 funcional em `develop`. O gate arquitetural verifica que somente a CIN usa `VigenciaData` neste incremento.
