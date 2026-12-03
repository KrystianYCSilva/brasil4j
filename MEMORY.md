# MEMORY.md — brasil4j

Cross-session operational memory for any agent. Read it at session start, after `AGENTS.md`; update it when a spec, release or decision changes the state below. Keep it factual and short: history lives in git, `CHANGELOG.md` and `specs/`.

## Current state (2026-12-03)

- Released: **0.3.0** (2026-11-30), tag on `main`. `develop` is at `0.4.0-SNAPSHOT`.
- Specs 001–015 are merged into `develop`. Unreleased on `develop`: Maven Central bundles for the released tags (`scripts/central-bundle.py`, `docs/publicacao-central.md`).
- Open PR: Dependabot bump of `kotlin.version` (2.3.10 → 2.4.21).

## Known loose ends

- Tasks left unchecked although their PRs were merged: 013 T062, 015 T079 (open the PR) and 015 T080 (renumber 013's rules to `F-25`/`F-26` and drop its duplicate T009/T010). T080 still needs doing; the other two only need ticking.

## Next

- Next spec number: **016**. Create it with `speckit-specify` from a `feature/016-*` branch cut from `develop`.

## Durable decisions

- Spec Kit is the only delivery workflow; the approved spec prevails over any planning artifact (PRD, brief) that fed it.
- Spec Kit step skills are installed, not versioned (`/.agents/`, `/.claude/` and `.specify/integration*` are gitignored): after a clone run `specify integration install claude` and `specify integration install codex`.
- `.specify/templates/plan-template.md`, `spec-template.md` and `tasks-template.md` are Spec Kit managed files with project customizations (Design Quality Gate, design-review task): never run `specify integration upgrade --force`; diff them before any upgrade.
- AI review output stays out of git (`.squad-reviews/`); verdicts and how findings were handled go to the spec's `analysis.md` (`.context/workflows/llm-review.md`).
