# ADR-0012 · Repositório oficial na organização `brasil4j`

- **Status** Aceito, execução pendente (feita pelo mantenedor)
- **Entrou em** 2026-12-14, com atualização em 2026-12-15 sobre o arquivamento

## Contexto

O `groupId` é `io.github.brasil4j`, que corresponde à organização `github.com/brasil4j`, e o namespace foi verificado no Central. O código, porém, está no repositório pessoal do mantenedor, que será arquivado. Os metadados publicados no Central (`url`, `scm`) são imutáveis e precisam apontar para um endereço público e durável.

## Decisão

O repositório oficial passa a ser `github.com/brasil4j/brasil4j`, público. O repositório pessoal permanece público e será arquivado após a migração e a validação das cinco versões no Central. `pom.xml`, README, badges e scripts de configuração apontam para a organização. A migração (criação do repositório, histórico e tags, secrets, rulesets e arquivamento) é executada pelo mantenedor, seguindo o checklist do repositório.

## Alternativas

- **Manter o repositório pessoal como oficial.** Rejeitada pelo mantenedor: o endereço não corresponde ao namespace e será arquivado.
- **Transferir o repositório pessoal para a organização.** Possível pela interface do GitHub e preserva issues e PRs; não adotada porque o mantenedor quer manter o repositório pessoal como arquivo público.

## Consequências

- O histórico e as tags `v*` precisam existir na organização, para o japicmp (ADR-0004), para o `release.yml` e para o `scm.tag` dos POMs publicados (ADR-0010).
- Rulesets e configurações são reaplicados por script (ADR-0009).
- Links antigos para o repositório pessoal continuam disponíveis para consulta. Antes de arquivar, incluir aviso de migração no README.

## Fontes

- **Registro da decisão:** este ADR, a partir da decisão comunicada pelo mantenedor em 2026-12-14 e atualizada em 2026-12-15 para manter a origem pública e arquivada; não há registro versionado anterior.
- **Implementação:** `pom.xml`, README e `scripts/github/apply-repo-settings.ps1` no PR #51 (`feature/migracao-org-brasil4j`); roteiro em `docs/migracao-organizacao.md`.
- **Estado operacional em 2026-12-14:** migração não iniciada.
- `pom.xml` (`groupId`, `url`, `scm`); [publicação no Central](../publicacao-central.md).
