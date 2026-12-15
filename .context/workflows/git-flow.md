# Git flow and delivery (VII)

## Branches

| Branch | From | Merges into | Purpose |
| --- | --- | --- | --- |
| `main` | — | — | Released code only; every commit is tagged `vX.Y.Z` |
| `develop` | `main` | — | Integration; version is the next `X.Y.Z-SNAPSHOT` |
| `feature/NNN-name` | `develop` | `develop` (PR) | One spec or change (`NNN` = spec number) |
| `release/X.Y.Z` | `develop` | `main` (PR), then back to `develop` | Freeze, version bump, CHANGELOG |
| `hotfix/X.Y.Z` | `main` | `main` (PR), then `develop` | Urgent fix on a release |

## Rules

- **GF-1** No direct push to `main` or `develop`; rulesets in `.github/rulesets/` require a PR, all required checks green, an up-to-date branch and resolved conversations. No bypass, including admins.
- **GF-2** Required checks: `verify (8)`, `verify (21)`, `api-compatibility`, `mutation`; PRs into `main` also need `branch-policy`.
- **GF-3** `main` only receives PRs from `release/*` or `hotfix/*`.
- **GF-4** A release: create `release/X.Y.Z` from `develop` → set version `X.Y.Z` → CHANGELOG section → PR to `main` → merge → tag `vX.Y.Z` on `main` → `release.yml` publishes the GitHub Release → back-merge through `chore/back-merge-X.Y.Z` (from `develop`, merge `main` into it, set the next SNAPSHOT) → PR into `develop`. After a minor/major release, `develop` becomes `X.Y+1.0-SNAPSHOT`; after a hotfix `X.Y.Z+1`, the back-merge keeps `develop`'s existing SNAPSHOT version. `release/*` and `hotfix/*` into `main` AND the `chore/back-merge-X.Y.Z` PR into `develop` always use merge commits (never squash) to keep ancestry; feature PRs into `develop` may squash. Delete those branches manually after the back-merge.
- **GF-5** Tags `v*` are protected; never move or delete a published tag.
- **GF-6** Repository settings (default branch `develop`, no automatic branch deletion, auto-merge, no rebase merge) and rulesets are applied with `pwsh scripts/github/apply-repo-settings.ps1 -Apply` (dry run without `-Apply`); edit the JSON, never the GitHub UI.

## Versions

Released: `v0.1.0` (Specs 001–003), `v0.2.0` (Specs 004–005) and `v0.3.0` (Specs 006 and 008–015; 007 was superseded by 010 before release), followed by `v0.3.1` (031) and `v0.3.2` (dependency updates). `develop` carries the next SNAPSHOT; the CHANGELOG tracks what has been integrated since the last release. The next API baseline is the latest tag (`v0.3.2`, `d2fa039`).

## Repository and publication

- **GF-7** The migration target is `github.com/brasil4j/brasil4j` (public), matching the verified Maven Central namespace `io.github.brasil4j`. The maintainer runs the migration from the personal repository ([ADR-0012](../../docs/adr/0012-repositorio-na-organizacao.md)); history and all `v*` tags must be carried over. Keep the source public and archive it after verifying all five releases on Central.
- **GF-8** Maven Central publication is manual and done by the maintainer: `scripts/central-bundle.py` builds the bundle from a tag's `git archive`, the upload is `USER_MANAGED`, and the maintainer presses Publish in the Portal ([docs/publicacao-central.md](../../docs/publicacao-central.md), [ADR-0010](../../docs/adr/0010-publicacao-no-central.md)). Agents never upload, never handle the GPG key or Central token, and never create publication tags: a fix to published metadata goes through the bundle's POM overlay, never through a new or moved tag (GF-5). Published versions are immutable.

## Commits

Conventional commits (`feat`, `fix`, `refactor`, `test`, `docs`, `build`, `ci`, `chore`) with scope (`feat(identidade): …`). One spec step per commit.
