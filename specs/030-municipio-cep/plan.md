# Implementation Plan: Spec 030 — Município e CEP

**Branch**: `feature/030-municipio-cep` | **Date**: 2026-11-29 | **Spec**: [Requisitos](spec.md)

**Etapa** Design Quality Gate aprovado pelo Claude. O [relatório](analysis.md) registra o parecer e a análise de consistência.

## Summary

Compor um município a partir do código estrutural da Spec 005 e de um nome fornecido pelo consumidor. Derivar a UF do próprio código. Ler e formatar CEP em duas apresentações exatas usando a máscara compartilhada.

A worktree foi atualizada para `4bdb4d88c6719ccd73e0ce956c9b892147e20859` de `origin/develop`. O identificador da spec é `030-municipio-cep`. A antiga worktree de município/CEP preserva seus protótipos.

## Technical Context

**Language/Version**: Java 8 no core, bytecode 52, e Kotlin com API explícita e alvo JVM 1.8. JDK 8 e 21 no Verify.
**Primary Dependencies**: JDK no core, core e stdlib no Kotlin. Reusar `CodigoMunicipio`, `Uf` e `DocumentMask` existentes. A ligação com a máscara é restrita a `Cep`.
**Testing**: JUnit 5, Surefire, Failsafe, ArchUnit, JaCoCo, PIT e japicmp.
**Target Platform**: JVM. Maven Wrapper e módulos publicados existentes.
**Project Type**: Biblioteca e módulo test-only `brasil4j-exemplos`.
**Performance Goals**: Construção e leitura limitadas ao tamanho da entrada. Resolução de UF conforme a API existente.
**Constraints**: API aditiva, resultado determinístico e exemplos com dados sintéticos ou vetores de fonte.
**Scale/Scope**: `geografia`, adaptador `kotlin.geografia`, exemplos em Java/Kotlin e regra específica de dependência em ArchUnit.

## Constitution Check

**Antes da fase 0.** `setup-plan.ps1 -Json` resolveu a spec pelo diretório explícito. Os requisitos e o checklist anteriores foram relidos após renumeração e atualização de base. Os itens seguintes avaliam o desenho e a estratégia prevista. As evidências de execução ficam na etapa correspondente.

- [x] **I.1–I.3.** Entrada revisada, contratos e modelo derivados, impacto de API registrado. `speckit-tasks` e a análise de consistência com as tarefas são etapas posteriores.
- [x] **II.1–II.3.** Valores imutáveis, invariantes no tipo responsável e validação de cadastro na aplicação. O município compõe o código existente. Catálogo, relacionamento endereço–CEP e atribuição pertencem ao consumidor.
- [x] **III.1–III.3.** TDD por comportamento com RED observado, GREEN e refatoração. Casos de regressão e consumo dos JARs nas duas linguagens.
- [x] **IV.1–IV.6.** Matriz JDK 8/21, bytecode 52, JaCoCo 90/85, japicmp, PIT no piso da base de integração e DocLint/Dokka.
- [x] **V.1–V.6.** Evidência por versão e escopo. Vetores rastreáveis, convenções delimitadas e diagnósticos que omitem entradas. Registrar fontes novas em `docs/fontes.md` quando as regras forem implementadas.
- [x] **VII.1–VII.4.** Feature em worktree própria, PR futuro para `develop` após os checks. Registrar a mudança na seção da versão no changelog.

### Design Quality Gate (VI — lenses from `.context/standards/review-checklist.md`)

- [x] **VI.1–VI.2.** Responsabilidades, limites e reuso identificados na tabela. Planejar funções pequenas e caminhos de rejeição explícitos.
- [x] **VI.3–VI.4.** Extensão pela aplicação e padrões avaliados para os pontos de variação reais.
- [x] **VI.5–VI.6.** API Java e Kotlin declarada no contrato. Compatibilidade binária, de fonte e de comportamento distintas.
- [x] **VI.7–VI.8.** Arquitetura verificável por ArchUnit, critérios rastreados a unitários, JarITs e exemplos.
- [x] **VI.9.** Avaliar este gate com Claude Sonnet somente leitura e revisar de forma independente a futura implementação antes da integração.

## Design Decisions

| Tópico | Decisão | Alternativa avaliada e custo | Regras |
| --- | --- | --- | --- |
| Responsabilidades | `Municipio` guarda código e nome e delega a UF a `CodigoMunicipio.getUf()`. `Cep` guarda oito dígitos textuais. | Uma classe única de endereço imporia dados opcionais e vincularia responsabilidades com ciclos distintos. | II.1, DQ-2, DQ-7 |
| Extensibilidade e igualdade | `Municipio` tem fábrica estática, construtor protegido e comportamento de valor final. Subtipos acrescentam contexto, com igualdade simétrica pelo par código–nome. | Classe final limitaria a extensão pedida para cadastro institucional. Igualdade por subtipo alteraria o significado do par. | DQ-9, DQ-13, JA-2, JA-3 |
| Leitura e apresentação | `Cep.tryParse` delega a `DocumentMask.of("99999-999").unmask`. `Cep.parse` expõe a variante com exceção. `format()` usa a mesma máscara. | Remover pontuação antes de conferir a apresentação permitiria separadores mal posicionados. Um parser de documentos introduziria um vínculo de contexto. | V.3, DQ-5, DQ-12, DQ-15 |
| Padrões aplicados | Composição para reutilizar a projeção da UF, fábrica estática para encapsular invariantes, valor imutável e Adapter no Kotlin. | Strategy para CEP ofereceria um ponto de variação sem demanda. A classificação de endereço pertence ao consumidor. | VI.4, DP-1, DP-7 |
| API e compatibilidade | Adições em Java e Kotlin. `Municipio` Kotlin aponta para a mesma classe extensível e usa extensões tipadas. `Cep` usa value class e `toJava`. | Duplicar a classe municipal no Kotlin criaria uma segunda fronteira de igualdade e ocultaria a extensão disponível no core. | I.2, JA-8–JA-10, KA-1–KA-4 |
| Política de texto | Nome em branco usa o conjunto White_Space fixado na pesquisa, incluindo NBSP. Preservar cada caractere do nome aceito. Diagnósticos fixos. | Trim do nome perderia o texto da origem. As categorias Unicode do JDK podem variar conforme a versão. | V.3, V.4, JA-5–JA-7 |
| Arquitetura | Permitir `geografia.Cep → mascara.DocumentMask` na documentação e no ArchUnit. O ajuste está na entrada de geografia da tabela de pacotes, em `docs/arquitetura.md` e no ArchUnit. AR-5 mantém as restrições entre contextos. | Liberar geografia para todo o pacote identidade enfraqueceria o limite de contexto. | II.3, IV.2, AR-4–AR-9 |
| Testes | Usar a mesma matriz de casos de contrato nos pontos de consumo. O módulo de exemplos roda sob Failsafe ativado na preparação e verifica CodeSource dos tipos que utiliza. Caracterizar as projeções e rejeições das APIs existentes. | Mockar a saída de máscara ou carregar apenas `target/classes` deixaria sem evidência os caminhos que o consumidor usa. | III.2, III.3, TQ-2–TQ-9 |

A fase 0 registra decisões e fontes em [research.md](research.md). A fase 1 fixa o [modelo](data-model.md), o [contrato Java/Kotlin](contracts/api.md) e a [validação de consumo](quickstart.md). **Reavaliação pós-design.** O contrato define a exceção limitada de arquitetura e de extensibilidade. Os critérios da spec são rastreados abaixo. O protótipo local da rodada anterior tem `Municipio` final. A extensibilidade vem do plano aprovado da v0.4.0. Depois de publicar a classe, torná-la final quebra compatibilidade (JA-9). O desenho aceito é o que será implementado em um ciclo próprio. O aceite de execução exige os resultados dos gates abaixo.

### Estratégia de testes

| Requisitos e critérios | Unitários a introduzir em TDD | Evidência nos consumidores |
| --- | --- | --- |
| FR-001–003, SC-001/004 | `MunicipioTest` com código e nome obrigatórios, nome vazio, cada ponto White_Space, casos aceitos U+001C, U+180E, U+200B e U+FEFF, preservação exata, UF conhecida ou ausente, igualdade/hash entre objeto base e subclasse. | `LocalidadePostalJarIT` Java e Kotlin compõem Maringá com o código de referência da Spec 005, verificam valor e subclasse e exercitam prefixo desconhecido. |
| FR-004–006, SC-002–004 | `CepTest` parametrizado com as duas formas, zeros, noves, Unicode, espaços, sinais, apresentação parcial, controle, vazio e nulo. Cobrir as duas formas de sinalização e o diagnóstico fixo. | Os dois `LocalidadePostalJarIT` comparam canônico e máscara, preservam zeros e verificam rejeição. Os dois exemplos didáticos repetem a composição de um endereço sintético com município e CEP. |
| Regressão e dependências | Rodar as suítes publicadas de `CodigoMunicipio`, `Uf` e máscara. ArchUnit verifica dependência estreita e ausência de ciclo. | Compilar sondas Java/Kotlin da Spec 005 com a API da base e executá-las com os JARs candidatos nos dois JDKs. |

| Verificação | JDK 8 | JDK 21 | Evidência prevista |
| --- | --- | --- | --- |
| `clean verify` | Sim | Sim | Unitários, ArchUnit, JaCoCo ≥90% de linhas e ≥85% de branches por módulo, DocLint e relatórios Failsafe dos exemplos Java/Kotlin. |
| Failsafe `*JarIT` | Sim | Sim | A classe de domínio que executa a regra vem do JAR core. No consumidor Kotlin conferir também a classe ou fachada carregada do JAR Kotlin. |
| Bytecode | Sim | Sim | `scripts/check-bytecode.py` sobre ambos os JARs, versão 52. |
| Documentação Kotlin | — | Sim | Dokka com contratos, limites e nulabilidade. |
| Compatibilidade binária e de fonte | — | Sim | Job `api-compatibility`, japicmp no core e no Kotlin. |
| Sondas de compatibilidade e regressão | Sim | Sim | Compilar consumidores da API publicada na baseline, executar com os JARs candidatos e recompilar contra esses JARs. |
| Mutação Java core | — | Sim | Job `mutation`, manter cobertura efetiva dos novos ramos e o mínimo de 90% da `origin/develop` consultada. |

A base fixa é a versão final `v0.3.0`. O gate reconfirma a última tag estável e, se diferente, executa a comparação binária, de fonte e de comportamento também contra ela. O job de compatibilidade isolado executa no JDK 21. As sondas são executadas nos dois JDKs conforme o [quickstart](quickstart.md).

## Project Structure

### Documentation (this feature)

```text
specs/030-municipio-cep/
├── plan.md
├── research.md
├── data-model.md
├── contracts/api.md
└── quickstart.md
```

### Source Code (repository root)

Tipos Java novos em `brasil4j-core/src/main/java/io/github/brasil4j/geografia/` e testes da feature no pacote espelho. Adaptadores `Municipio.kt` e `Cep.kt` e testes Kotlin em `io.github.brasil4j.kotlin.geografia`. O JarIT Kotlin verifica `MunicipioKt`, `CepKt`, o wrapper `Cep` e os tipos Java usados. Exemplos `LocalidadePostalJavaJarIT.java` e `LocalidadePostalKotlinJarIT.kt` em `brasil4j-exemplos`, separados dos JarITs de contrato nos módulos core e Kotlin. Empacotar o aviso e os termos Unicode em `META-INF/NOTICE` e `META-INF/licenses/Unicode-3.0.txt` do core. `LocalidadePostalJarIT` abre o JAR efetivamente carregado e confere os dois recursos e a referência ao conjunto White_Space 15.1. As mudanças de arquitetura e fontes acompanham a implementação.

## Complexity Tracking

| Exceção ou ajuste | Motivo | Limite verificável |
| --- | --- | --- |
| JA-2 e DQ-13, classe `Municipio` extensível | A entrega pede subtipos de consumidor sem perder invariantes de valor. | Campos finais privados. Construtor protegido com validação. Getters, igualdade, hash e texto padrão finais. O estado adicional do subtipo fica fora da semântica de município. |
| Limite de pacotes `geografia → JDK` na base atual | A capacidade de máscara já existe em um bloco sem contexto. | Ajustar documentação e ArchUnit para permitir só `Cep → DocumentMask`. Manter a proibição das demais dependências entre contextos. Testar em isolamento a falha de outra classe da geografia para a máscara ou de `Cep` para outro tipo de máscara. |

## Gate da release v0.4.0

Fixar a compatibilidade em v0.3.0 (ce84367ebafb22d0b75b4d76978d3bb16efb791a), alcançável em develop. Empacotar a tag em diretório isolado e interromper se o SHA ou a ancestralidade divergirem. Usar japicmp no JDK 21 nos dois artefatos, e nos JDKs 8 e 21 recompilar consumidores Java e Kotlin, executar os binários antigos com ambos os pares de JARs e comparar o comportamento. A 030 reutiliza a Spec 005 publicada e independe das demais specs novas, inclusive a 022.
