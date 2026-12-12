# Implementation Plan — Registro nacional e validade declarada da CNH

**Branch** `feature/024-cnh` · **Revisão** 2026-12-12 · **Spec** [spec.md](spec.md)

## Summary

Interpretar o campo de registro nacional informado pela origem e compor a via com emissão e vencimento declarados. O exemplo usa duas vias do mesmo registro e uma prorrogação historicamente delimitada, sem modificar a carteira.

O desenho segue o [PRD](../../docs/planejamento/v0.4.0/prd.md), a regra de validade documental da [arquitetura da release](../../docs/planejamento/v0.4.0/arquitetura.md) e o [contrato da Spec 022](../022-vigencias/contracts/api.md). A 022 funcional em `develop` é pré-requisito do primeiro RED. A 017 é dependência transitiva da 022. A 023 fornece precedente documental para separar a composição da carteira de seu identificador e fica fora das dependências da 024.

## Technical Context

| Área | Decisão |
| --- | --- |
| Plataforma | Core Java 8, JDK puro. Kotlin com API explícita, target JVM 1.8, core e stdlib. Bytecode 52 nos dois artefatos. |
| Arquitetura | `identidade.cnh` usa JDK, pacote próprio, raiz exata de Identidade, `DocumentMask` e `VigenciaData` por classe. |
| Testes | JUnit 5, Surefire, Failsafe, ArchUnit, JaCoCo ≥90% linhas/≥85% ramos em core e Kotlin, PIT ≥90% no JDK 21. DocLint nas duas JVMs e Dokka no 21. |
| Consumo e compatibilidade | Java e Kotlin pelos JARs em JDK 8 e 21. Compatibilidade com a v0.3.0 final, `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. Caracterização da 022 no SHA de `develop` anterior à implementação. |

## Constitution Check

- [x] **I.1–I.3, II.1–II.3.** Contrato aditivo e valores imutáveis. Dependência de vigência planejada pela regra de AR-10.
- [x] **III.1–III.3, IV.1–IV.6.** TDD por invariante, testes pelos JARs e comparação com a tag no [roteiro](quickstart.md).
- [x] **V.2–V.6.** Fontes e escopo em [research.md](research.md). Os DVs pertencem à forma lida. Preservar zeros e diagnosticar sem eco.
- [x] **VII.1–VII.3.** Worktree própria e futuro PR para `develop`.

### Design Quality Gate

- [x] **VI.1–VI.4.** Fábricas estáticas, composição e Decorator de regras para o registro. Núcleo temporal compartilhado.
- [x] **VI.5–VI.6.** Contrato Java aditivo e adaptador Kotlin que delega ao núcleo.
- [x] **VI.7–VI.8.** Duas linhas de base, rastreio e ArchUnit com arestas exatas e contraprovas.
- [x] **VI.9.** Design e tarefas aprovados pelo Claude na segunda rodada. Revisão futura do diff em T018.

## Design Decisions

| Tema | Decisão | Alternativa considerada | Regras |
| --- | --- | --- | --- |
| Identificador | `RegistroCnh` é `Document` imutável e usa `AbstractDocument` para identidade canônica. Configurar os onze slots ASCII com `DocumentMask` e os contratos de parser publicados. | Reescrever máscara ou DV duplicaria uma regra ou ampliaria o perfil sem evidência. | V.3–V.6, VI.1–VI.4 |
| Proveniência do campo | O consumidor escolhe o campo de registro. O espelho e o formulário Renach são dados de origem. A verificação de forma usa a política opcional do consumidor após aceitação. | Inferir o campo pela largura misturaria estruturas distintas e perderia proveniência. | V.2–V.6, VI.3 |
| Via e prazo | `Cnh` compõe registro, emissão e `Optional<VigenciaData>` finita. Getter de vencimento vem do fim. As fábricas distinguem vencimento inexistente e informado. A emissão inicia a projeção temporal da via por decisão de modelagem, sem representar o início da habilitação. | Usar `semFim` para vencimento desconhecido tornaria o dado parcial indistinguível de uma declaração aberta. Calcular prazo por idade substituiria o dado informado. | II.1–II.3, VI.2 |
| Arestas | Permitir JDK, próprio pacote, raiz exata `identidade`, `DocumentMask` e `VigenciaData` exatas. Apenas `Cnh` usa `VigenciaData`, e `RegistroCnh` fica sem dependência temporal ou de `Cnh`. Demais pacotes do core ficam sem aresta de volta no incremento. T002 declara a aresta antes do RED. | Autorizar os pacotes inteiros reservaria espaço para regras alheias ao consumo atual. | II.3, VI.7, AR-4–AR-10 |
| Exemplo histórico | Aplicar E024-5 em exemplo consumidor com edição opaca, revisão de `HistoricoVigencias`, referência, vencimento e estado externo na data consultada. A revisão é local da aplicação, separada do período efetivo da regra. O resultado é separado da validade declarada e a consulta à carteira é reproduzível. | Incorporar prorrogações e vigências de atos no valor exigiria atualização por edição e dados externos. | II.2, V.5–V.6 |
| Kotlin | Usar sobrecargas explícitas com vencimento não anulável quando fornecido; manter os mesmos tipos de Java e usar os contratos publicados. | Repetir verificações ou criar um segundo calendário divergiria do core. | VI.5–VI.6 |

Linhas de arquitetura a incluir em T002:

| Pacote | Papel | Dependências permitidas |
| --- | --- | --- |
| `identidade.cnh` | Registro nacional e datas da via | JDK, próprio pacote, raiz exata `identidade`, `mascara.DocumentMask` e `tempo.VigenciaData`. Apenas `Cnh` usa o tipo temporal. |
| `kotlin.identidade.cnh` | Fachada do adaptador | JDK, stdlib e tipos publicados do core, incluindo `io.github.brasil4j.tempo.VigenciaData` diretamente. |

T002 prepara as contraprovas de dependência inversa e de acesso temporal por `RegistroCnh`. As asserções do core entram junto ao pacote na implementação. Para o adaptador, T015 verifica dependências de módulo pelo Maven e a fronteira de tipos na revisão do diff. O registro estrutural expõe a extensão `withRule`, conforme V.5–V.6. As notas de API especificam o alcance de apresentação e a responsabilidade do consumidor pelo DV, autenticidade e status.

## Estratégia de testes

| Rastreio | Prova planejada |
| --- | --- |
| FR-001/004, SC-001 | 11 dígitos, zeros iniciais, 11 zeros, repetições, 10/12, Unicode na largura exata, controle, pontuação, prefixo de UF. Campo nomeado no consumidor e regra posterior com contador. |
| FR-002/003, SC-002/003 | Igualdade da via por datas, mesmo registro em vias distintas, duas pontas, fronteiras adjacentes, consulta anterior à emissão da segunda via, dia único, fim máximo finito e validade desconhecida. Nulos por sobrecarga e inversão sem eco. |
| FR-007, SC-006 | Escolha do campo e matriz E024-5 com cada limite de vencimento e publicação, consulta em duas revisões, estado ausente/suspenso/cassado e mudança de resultado externo sem mudança no dado da via. |
| FR-005/006, SC-004/005 | Marcadores, categorias e leitura explícita. JarITs Java/Kotlin com `CodeSource` de registro, via, prazo e fachada, mais exemplos empacotados em JDK 8/21. |

## Project Structure

- Core em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cnh/` e testes no pacote correspondente.
- Adaptador em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/cnh/Cnhs.kt` e testes no pacote correspondente.
- Exemplos em `brasil4j-exemplos`, apoiados por recursos sintéticos. O [contrato](contracts/api.md) e o [modelo](data-model.md) definem os dados acessíveis.

## Complexity Tracking

A validação do registro usa somente sua largura fixa. A construção valida datas uma vez, e o getter temporal devolve o período imutável. Entradas de fonte e política de aceitação ficam no exemplo. O incremental mantém a compatibilidade dos contratos da v0.3.0 e da 022 integrada.
