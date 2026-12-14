# MEMORY.md — brasil4j

Cross-session operational memory for any agent. Read it after `AGENTS.md` and the constitution (`.specify/memory/constitution.md`), which both take precedence. Update it when a spec, release or decision changes the state below. Keep it factual and short: history lives in git, `CHANGELOG.md` and `specs/`; open PRs live on GitHub.

## Current state (2026-12-03)

- Released: **0.3.0** (2026-11-30), tag on `main`. `develop` is at `0.4.0-SNAPSHOT`.
- Specs 001–015 are merged into `develop`. Unreleased on `develop`: Maven Central bundles for the released tags (`scripts/central-bundle.py`, `docs/publicacao-central.md`).

## Known loose ends

- None.

## Next

- Next spec number: **016**, on a `feature/016-*` branch cut from `develop`, starting with the Spec Kit specify step.

## Durable decisions

- Spec Kit is the only delivery workflow; the approved spec prevails over any planning artifact (PRD, brief) that fed it.
- Spec Kit step skills are installed after each clone, not versioned; the procedure and the `upgrade --force` ban are in `AGENTS.md › Commands`.
- BMAD 7.1.0 is optional and planning-only, pinned and pruned to 12 skills; it never implements. Install, prune and contract are in `AGENTS.md › Commands`; drafts in `_bmad-output/` stay local, and what matters is carried into the spec.
- AI review output stays out of git (`.squad-reviews/`); verdicts and how findings were handled go to the spec's `analysis.md` (`.context/workflows/llm-review.md`).
