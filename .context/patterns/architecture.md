# Architecture rules (II.3, IV.2, VI.7)

AR-4…AR-9 are enforced by `ArchitectureTest` (ArchUnit) in `brasil4j-core`; AR-1…AR-3 by the module POMs and review. Spec 017 task T020 adds the ArchUnit enforcement for AR-10 when `tempo` is implemented. Human overview: [docs/arquitetura.md](../../docs/arquitetura.md). Rationale: [ADR-0001](../../docs/adr/0001-dois-artefatos-java-kotlin.md) (AR-1, AR-2), [ADR-0008](../../docs/adr/0008-exemplos-fora-da-publicacao.md) (AR-3), [ADR-0002](../../docs/adr/0002-pacote-por-documento-e-isolamento.md) (AR-4…AR-10).

## Modules

- **AR-1** `brasil4j-core`: Java only, no runtime dependencies besides the JDK.
- **AR-2** `brasil4j-kotlin`: depends only on `brasil4j-core` and the Kotlin stdlib; adapters only, no rule logic (KA-1).
- **AR-3** `brasil4j-exemplos`: test-only, never published.

## Packages (`io.github.brasil4j`)

| Package | Role | May depend on |
| --- | --- | --- |
| `verificacao` | Check-digit algorithms | JDK only |
| `mascara` | Declarative masks | JDK only |
| `tempo` | Shared civil date and competence formats (Spec 017) | JDK and its own package |
| `kotlin.tempo` | Kotlin adapter (Spec 017) | `tempo`, JDK and Kotlin stdlib |
| `identidade` | Document contracts and parsers | `verificacao`, `mascara` |
| `identidade.cpf`, `.cnpj`, `.nis` | Document types | `identidade`, `verificacao`, `mascara` |
| `identidade.inscricoes` | Structural CNO, CAEPF and CEI | JDK, `identidade` contracts and `mascara` |
| `geografia` | IBGE codes and UFs | JDK only |
| `financas` | Money, rounding, exchange | JDK only |
| `trabalhista.ctps` | Historical CTPS layout profiles | JDK and `geografia.Uf` |

- **AR-4** `verificacao` and `mascara` depend on no bounded context.
- **AR-5** `identidade`, `geografia` and `financas` do not depend on each other.
- **AR-6** `identidade.cpf`, `.cnpj` and `.nis` do not depend on each other.
- **AR-7** No package cycles.
- **AR-8** Core production code does not use `java.util.logging`, `System.out`/`System.err` or `java.lang.reflect`.
- **AR-9** `trabalhista.ctps` uses only the JDK, its own types and `geografia.Uf`. Other core packages do not depend on it.

- **AR-10** `tempo` depends only on the JDK and its own package. `verificacao` and `mascara` do not depend on `tempo`. Other packages may depend on `tempo` only when their consuming plan is approved and this table authorizes the dependency. The existing package restrictions still apply.

A package or context introduction must include its documented dependency rule and ArchUnit coverage. An approved plan may state the rule in advance; enforcement lands with the package.
