# ADR-0004 · japicmp contra a última tag como gate

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.2.0: conferência local na entrega e, pela T010 da Spec 005, passo no job JDK 21 do `verify.yml` contra a `v0.1.0` fixada por commit. Desde a v0.3.0, job próprio `api-compatibility`, obrigatório nos rulesets, com a referência resolvida como a última tag ancestral

## Contexto

Uma biblioteca pública não pode quebrar consumidores numa versão menor. A revisão manual não detecta com segurança incompatibilidade binária ou de fonte.

## Decisão

Comparar os JARs com os da última tag de release ancestral de `HEAD`, por módulo, com critérios binário e de fonte. O job `api-compatibility` do CI reconstrói a referência com `git archive` da tag e roda `scripts/check-api-compatibility.py` com o japicmp fixado por versão e SHA-256. É check obrigatório.

## Alternativas

- **Comparar com artefatos do Central.** Rejeitada enquanto não houver publicação; a tag é a referência disponível e imutável.
- **Revisão manual de API.** Rejeitada como única defesa; continua nas lentes de revisão.

## Consequências

- Remoção ou mudança de assinatura pública só com depreciação em etapas (VI.5).
- O gate depende das tags `v*` estarem no repositório; a migração de repositório precisa levá-las (ADR-0012).
- Na preparação da v0.4.0, a última tag ancestral em 15/12/2026 é `v0.3.2` (`d2fa039`). Recalcular se houver outra release intermediária.

## Fontes

- [Arquitetura da v0.2.0](../planejamento/v0.2.0/arquitetura.md), AD-5; [v0.4.0](../planejamento/v0.4.0/arquitetura.md), AD-6.
- [Tarefas da Spec 005](../../specs/005-municipio-ibge-uf/tasks.md), T010; `git show v0.2.0:.github/workflows/verify.yml` (passo "Check API compatibility against v0.1.0").
- Constituição, IV.4; `.github/workflows/verify.yml`, job `api-compatibility`; [git flow](../../.context/workflows/git-flow.md), GF-2.
