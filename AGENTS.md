# AGENTS.md — brasil4j

Brazilian domain library for the JVM: immutable value objects and rules for CPF, CNPJ, NIS (Identity), IBGE municipality codes and UFs (Geography) and money, rounding and exchange (Finance). Java 8 core plus an idiomatic Kotlin adapter. Public, Apache-2.0.

## T0 directives

1. Read the [constitution](.specify/memory/constitution.md) before changing code, specs or docs; cite its rule IDs (`VI.4`) in plans and reviews.
2. Open only the `.context` files the task needs (index below). They are authoritative over general knowledge.
3. Spec Kit is the delivery workflow: specify → clarify → plan → tasks → analyze → implement. Plans pass the Design Quality Gate; reviews apply the [review checklist](.context/standards/review-checklist.md).
4. TDD for every behavior; the packaged JARs are tested as Java and Kotlin consumers.
5. Never call a rule "official" without a confirmed normative source in `docs/fontes.md` (V.5).
6. Git flow: work on `feature/*` from `develop`; no direct push to `main` or `develop`; every change goes through a PR with all checks green.
7. AI-facing files are in English; specs, README and `docs/` are in Brazilian Portuguese. Talk to the maintainer in Brazilian Portuguese.
8. Secrets only in environment variables; never in files, logs or prompts.

## Stack

Java 8 (`release 8`, bytecode 52) · Kotlin 2.x (JVM target 1.8, explicit API) · Maven Wrapper 3.10.x · JUnit 5 · JaCoCo · japicmp · PIT · ArchUnit · DocLint · Dokka. Modules: `brasil4j-core` (JDK-only runtime), `brasil4j-kotlin` (core + stdlib), `brasil4j-exemplos` (tests only, not published).

## Commands

```sh
./mvnw -B clean verify                      # tests, JarITs, JaCoCo, DocLint, Dokka (JDK 21); run on JDK 8 and 21
./mvnw -B -pl brasil4j-core test -Dtest=CpfTest
./mvnw -B -pl brasil4j-core -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage
./mvnw -B test -pl brasil4j-exemplos -am    # didactic examples
python3 scripts/check-bytecode.py           # after verify: Java 8 bytecode
python3 scripts/check-api-compatibility.py <baseline> . <japicmp.jar> ~/.m2/repository
```

On Windows use `.\mvnw.cmd`. `*IT` tests run only in `verify` (Failsafe, against the JARs).

After cloning, install the Spec Kit step skills (they are gitignored, not versioned): `specify integration install claude` and `specify integration install codex` (its `.agents/skills` also serves Antigravity). Never run `specify integration upgrade --force`: the plan, spec and tasks templates in `.specify/templates/` are customized; diff them before any upgrade.

BMAD 7.2.1 is optional and planning-only (ideas, PRD, architecture, epics, review lenses, retrospective). Its skills are gitignored too; `skills-lock.json` and `_bmad/config.toml` are versioned. `skills-lock.json` is the installer's record of the full install (26 skills, each with commit and hash); it is not pruned. Requires Node.js (`npx`) and `uv`. To install after cloning, pin both modules (the npm version alone does not pin the skills), prune to the 12 kept skills and check the setup:

```sh
npx -y bmad-method@7.2.1 install -d . -m 'core-tools#v7.2.1,method#v7.2.1' -t claude-code,codex -y --no-telemetry --copy
git diff --exit-code skills-lock.json                   # same commit and hashes as versioned
# remove from .agents/skills and .claude/skills: bmad-agent-dev bmad-build bmad-build-auto bmad-project-context
#   bmad-code-review bmad-walkthrough bmad-qa-generate-e2e-tests bmad-agent-ux-designer bmad-party-mode
#   bmad-brainstorming bmad-customize bmad-shard-pro bmad-ingest bmad-deep-recon
# each destination keeps 12: bmad bmad-advanced-elicitation bmad-agent-analyst bmad-agent-architect bmad-agent-pm
#   bmad-agent-po bmad-facilitate bmad-forge-idea bmad-retrospective bmad-review bmod-core-tools bmod-method
# Expect "problems": [] for each integration.
uv run .agents/skills/bmad/scripts/setup.py --project-root . --skill .agents/skills/bmad --root .agents/skills --status
uv run .claude/skills/bmad/scripts/setup.py --project-root . --skill .claude/skills/bmad --root .claude/skills --status
```

To update, never run a bare `bmad update`: repeat the install with the new version pinned in all three places (npm package and both modules), review `git diff skills-lock.json` in a PR, prune again and check the status.

Contract: BMAD output feeds the Spec Kit specify step and never replaces it; the approved spec prevails. Findings from `bmad-review` or `bmad-retrospective` are proposals: they are recorded in the spec's `analysis.md` or in a new spec, and a change to an approved spec goes back through the Spec Kit steps with the maintainer's approval. BMAD never implements code: decline any offer to install or run `bmad-build`, `bmad-build-auto`, `bmad-agent-dev` or `bmad-project-context` (this file is curated by hand).

## Context index

| File | Use |
| --- | --- |
| [MEMORY.md](MEMORY.md) | Current state, loose ends, durable decisions (read after this file and the constitution) |
| [.context/README.md](.context/README.md) | Task → file map |
| [standards/review-checklist.md](.context/standards/review-checklist.md) | 12 review lenses and gates (plans and reviews) |
| [standards/design-quality.md](.context/standards/design-quality.md) | Clean code, SOLID, DRY/KISS/YAGNI, reuse, contracts |
| [standards/java-library-api.md](.context/standards/java-library-api.md) | Java API shape, compatibility, deprecation |
| [standards/kotlin-library-api.md](.context/standards/kotlin-library-api.md) | Kotlin adapter API and functional style |
| [standards/testing.md](.context/standards/testing.md) | TDD, test quality, mutation, architecture tests |
| [patterns/design-patterns.md](.context/patterns/design-patterns.md) | Patterns in use and the opportunity checklist |
| [patterns/architecture.md](.context/patterns/architecture.md) | Module and package dependency rules |
| [workflows/git-flow.md](.context/workflows/git-flow.md) | Branches, PRs, releases, tags, required checks |
| [workflows/llm-review.md](.context/workflows/llm-review.md) | Independent review by another model |

Product docs (PT-BR): [README](README.md), [architecture](docs/arquitetura.md), [sources](docs/fontes.md), [requirements](docs/requisitos.md), specs in `specs/NNN-*/`.

## Layout

`brasil4j-core/src/main/java/io/github/brasil4j/{identidade,verificacao,mascara,geografia,financas,trabalhista}` · `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/` · `specs/` (Spec Kit artifacts per increment) · `.github/` (CI, rulesets) · `scripts/` (build checks, GitHub settings).
