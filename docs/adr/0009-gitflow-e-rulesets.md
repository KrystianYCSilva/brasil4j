# ADR-0009 · Gitflow com rulesets versionados

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.3.0 (rulesets e CI introduzidos em 2026-11-28)

## Contexto

Vários agentes e o mantenedor trabalham em paralelo. Sem regras aplicadas pela plataforma, um push direto ou um check ignorado chega a uma release.

## Decisão

- Gitflow: `feature/*` a partir de `develop`; `release/X.Y.Z` e `hotfix/X.Y.Z` para `main`; tag `vX.Y.Z` em `main`; back-merge para `develop`.
- Nada entra em `main` ou `develop` sem PR e sem os checks obrigatórios `verify (8)`, `verify (21)`, `api-compatibility`, `mutation` e, para `main`, `branch-policy`. Sem bypass, nem para administradores.
- Tags `v*` protegidas: nunca movidas nem apagadas.
- Rulesets e configurações do repositório ficam em `.github/rulesets/` e são aplicados por `scripts/github/apply-repo-settings.ps1`, nunca pela interface.
- `release.yml` cria a GitHub Release a partir da seção do CHANGELOG ao receber a tag.

## Alternativas

- **Trunk-based.** Rejeitada: o projeto precisa de um ponto de integração (`develop`) separado do código lançado.
- **Configuração manual no GitHub.** Rejeitada: não é revisável nem reproduzível.

## Consequências

- Toda mudança, inclusive documental, passa por PR com checks verdes.
- A migração de repositório (ADR-0012) reaplica os rulesets pelo script.
- Uma correção de publicação nunca reescreve uma tag lançada (ADR-0010).

## Fontes

- Constituição, VII.1 a VII.4; [git flow](../../.context/workflows/git-flow.md), GF-1 a GF-6.
- `.github/rulesets/`, `.github/workflows/verify.yml` e `release.yml`; `CHANGELOG.md`, seção 0.3.0, "Build e CI".
