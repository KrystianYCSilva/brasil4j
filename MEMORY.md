# MEMORY.md — brasil4j

Cross-session operational memory for any agent. Read it after `AGENTS.md` and the constitution (`.specify/memory/constitution.md`), which both take precedence. Update it when a spec, release or decision changes the state below. Keep it factual and short: history lives in git, `CHANGELOG.md` and `specs/`; open PRs live on GitHub.

## Current state (2026-12-15)

- Released: **0.3.2** (2026-12-14, d2fa039), tag on `main`. `develop` is at `0.4.0-SNAPSHOT`.
- Specs 001–015 are delivered (007 superseded by 010 before release); each `spec.md` status names its tag. Audit: `docs/auditoria/2026-12-14-alinhamento.md`.
- Integrated on `develop`, unreleased: Spec 018 (#28) and the Maven Central bundles of the released tags (`scripts/central-bundle.py`, `docs/publicacao-central.md`).
- Specs 016, 017 and 019–030 are planned for v0.4.0 (`docs/planejamento/v0.4.0/`); implementation is owned by Codex on `feature/NNN-*`.
- Architecture decisions are recorded retrospectively in `docs/adr/`.

## Known loose ends

- Maven Central namespace `io.github.brasil4j` is verified; nothing is published yet. The maintainer publishes v0.1.0 → v0.3.2 manually (`docs/publicacao-central.md`).
- The official repository moves to `github.com/brasil4j/brasil4j` (public); `KrystianYCSilva/brasil4j` stays public and will be archived after migration. The maintainer runs the migration.
- Spec 018 status line and the v0.4.0 integration map still say "validated locally" although #28 merged it (audit D11, Codex area).

## Next

- Resume Spec 017 at T001 after migration, using v0.3.2 as baseline. Spec 031 shipped in v0.3.1.
- Next spec number: **032**, on a `feature/032-*` branch cut from `develop`, starting with the Spec Kit specify step.

## Durable decisions

- Spec Kit is the only delivery workflow; the approved spec prevails over any planning artifact (PRD, brief) that fed it.
- Spec Kit step skills are installed after each clone, not versioned; the procedure and the `upgrade --force` ban are in `AGENTS.md › Commands`.
- BMAD 7.2.1 (tag `v7.2.1` = `5b9138e`, aligned with the eSocial repositories on 2026-12-14) is optional and planning-only, pinned and pruned to 12 skills; it never implements. Install, prune and contract are in `AGENTS.md › Commands`; drafts in `_bmad-output/` stay local, and what matters is carried into the spec.
- AI review output stays out of git (`.squad-reviews/`); verdicts and how findings were handled go to the spec's `analysis.md` (`.context/workflows/llm-review.md`).
