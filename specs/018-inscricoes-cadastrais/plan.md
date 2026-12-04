# Implementation Plan — Inscrições cadastrais

**Branch** `feature/018-inscricoes-cadastrais` · **Data** 2026-12-04 · **Spec** [spec.md](spec.md)

**Etapa** implementação local e revisão do diff após atualização para develop. Resultados vigentes em [analysis.md](analysis.md).

## Summary

Conferência sintética de cadastro fiscal com CNO, CAEPF, CEI e raiz de CNPJ. Os três cadastros ficam em identidade.inscricoes e a raiz fica em identidade.cnpj. Cnpj mantém o contrato publicado.

## Technical Context

| Área | Decisão |
|---|---|
| Plataforma | Java 8, Kotlin com alvo JVM 1.8 e API explícita, Maven Wrapper |
| Runtime | Core com JDK; Kotlin usa o core e stdlib como já previsto |
| Testes | JUnit 5, Surefire, Failsafe, JaCoCo, PIT, ArchUnit |
| Consumidores | Java e Kotlin usando artefatos empacotados em JDK 8 e 21 |
| Pré-requisitos entre incrementos | Nenhuma |

## Constitution Check

- **I.1–I.2, II.1–II.3** · Contratos revisados antes da implementação; valores imutáveis e invariantes na fronteira.
- **III.1–III.3, VI.8** · Ciclos RED/GREEN/REFACTOR independentes e evidência por comportamento. Vetores determinísticos e sintéticos.
- **IV.1–IV.6, VI.5–VI.6** · Alvos JVM, gates e compatibilidade com v0.3.0, conforme [quickstart](quickstart.md).
- **V.2–V.6, VI.3** · Conferir fonte, edição, escopo e reutilização em [research](research.md); preservar proveniência e proteger diagnósticos.
- **VI.9, VII.1** · Revisão independente antes do aceite; PR isolado para develop.

### Design Quality Gate

- **VI.1–VI.4** · Os três cadastros ficam em identidade.inscricoes e a raiz fica em identidade.cnpj. Cnpj mantém o contrato publicado. A API pública tem fábricas explícitas, com a composição feita pelos valores e pelas interfaces existentes quando aplicáveis.
- **VI.5–VI.7** · A API Kotlin delega ao Java. Registrar e testar limites de dependência. Exposição via operações explícitas e tipos imutáveis.
- **VI.8–VI.9** · Conferir cobertura de fronteiras, compatibilidade e documentação e colher parecer individual sobre esta API e suas tarefas.

## Design Decisions

Cno/Caepf/Cei/RaizCnpj expõem getCanonicalValue(); RaizCnpj reutiliza CnpjValidationMode para selecionar somente os alfabetos NUMERIC e ALPHANUMERIC. A forma alfanumérica também aceita raízes numéricas. FORMAT_ONLY pertence ao CNPJ completo e não seleciona um alfabeto da raiz.

**Assinaturas Java planejadas** Cno.parser(), Caepf.parser() e Cei.parser() retornam DocumentParser do tipo correspondente. RaizCnpj.parser(CnpjValidationMode) retorna DocumentParser<RaizCnpj>. RaizCnpj.from(Cnpj) usa getRoot().

**Kotlin** · `public fun String?.toCnoResult(): ValidationResult<Cno>`, `public fun String?.toCaepfResult(): ValidationResult<Caepf>`, `public fun String?.toCeiResult(): ValidationResult<Cei>`, `public fun String?.toRaizCnpjResult(modo: CnpjValidationMode): ValidationResult<RaizCnpj>` e `public fun Cnpj.toRaizCnpj(): RaizCnpj`. As extensões retornam tipos do core e delegam ao parser ou à fábrica Java. O modo é explícito.

Fábrica nomeada seleciona o perfil e Decorator compõe regras do consumidor usando DocumentParser.withRule após a gramática nativa. Rejeitada uma hierarquia de validadores por documento.

### Compatibilidade (I.2, IV.4)

A comparação obrigatória usa a tag `v0.3.0` no commit `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. A branch candidata precisa alcançar a tag a partir de `develop` antes do primeiro RED. Os protótipos locais ficam isolados do RED. O projeto atualiza o piso PIT pela configuração já vigente no POM da base integrada.

| Módulo | Binária | Fonte | Comportamento |
|---|---|---|---|
| Core | japicmp e binários Java antigos | Recompilar aplicações Java da release | Mesmos valores, falhas e apresentações de CPF, CNPJ, NIS, CTPS e casos preexistentes |
| Kotlin | japicmp e binários Kotlin antigos | Recompilar chamadas Kotlin e verificar resolução de extensões preexistentes | Mesmas decisões das extensões publicadas e dos valores delegados |

A T001 interrompe o fluxo se o SHA divergir ou se a tag não for ancestral da candidata.

O [quickstart](quickstart.md) fixa JDK 8 e 21 nas sondas de consumo e japicmp no JDK 21.

### Fase 0 — decisões sobre as alternativas

| Decisão | Fundamento | Alternativa descartada |
|---|---|---|
| Núcleo específico e imutável | Os três cadastros ficam em identidade.inscricoes e a raiz fica em identidade.cnpj. Cnpj mantém o contrato publicado. | Criar fachada genérica para todos os sistemas consumidores |
| Aplicação interpreta o contexto de origem | O cenário de consumo exige dados ou decisões além do valor individual | Inferir o campo pelo formato do texto ou consultar serviços em runtime |
| Usar as fontes revisadas e seus limites | O recorte e suas ressalvas estão documentados em [research.md](research.md) | Extrapolar edições e regras para outros perfis |

### US1 — Interpretar inscrições cadastrais (P1)

Cno, Cei e Caepf expõem parser() no contrato DocumentParser e valor canônico textual. Cno e Cei têm 12 dígitos ASCII e Caepf tem 14. Os zeros e as sequências de dígitos permanecem intactos.

### US2 — Distinguir inscrição de obra e matrícula legada (P2)

Cno e Cei têm igualdade por tipo, mesmo com dígitos idênticos. O exemplo escolhe o parser pelo campo de origem e mantém o tipo no resultado.

### US3 — Trabalhar com a raiz do CNPJ (P3)

RaizCnpj.parser(CnpjValidationMode) usa o alfabeto definido para cada modo em oito posições. RaizCnpj.from(Cnpj) deriva os oito caracteres do valor canônico validado. A raiz não atesta a existência de inscrição.

## Project Structure

### Documentation (this feature)

- [spec.md](spec.md) e [research.md](research.md) · recorte de referência desta rodada.
- [data-model.md](data-model.md) e [contracts/api.md](contracts/api.md) · tipos, fronteiras e contrato planejado.
- [quickstart.md](quickstart.md) e [tasks.md](tasks.md) · testes de consumo, execução e rastreabilidade.

### Source Code (repository root)

- Core Java em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/inscricoes` para CNO, CAEPF e CEI, e em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/cnpj` para a raiz.
- API explícita do adaptador em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade`.
- Testes unitários e do JAR em `brasil4j-core/src/test/java/io/github/brasil4j/identidade/inscricoes`, `brasil4j-core/src/test/java/io/github/brasil4j/identidade/cnpj` e `brasil4j-kotlin/src/test/kotlin/io/github/brasil4j/kotlin/identidade`.
- Exemplos em `brasil4j-exemplos/src/test/java/io/github/brasil4j/exemplos/java` e `brasil4j-exemplos/src/test/kotlin/io/github/brasil4j/exemplos/kotlin`.

## Complexity Tracking

Os três cadastros ficam em identidade.inscricoes e a raiz fica em identidade.cnpj. Cnpj mantém o contrato publicado. Alterações previstas são aditivas. A 018 preserva as regras AR-4 a AR-8 e os limites de runtime IV.2. A arquitetura permanece sem exceções novas.
