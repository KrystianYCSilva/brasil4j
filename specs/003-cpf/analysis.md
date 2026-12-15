# Análise · Spec 003

A análise de consistência desta spec foi feita antes de o projeto adotar `analysis.md`; o registro abaixo fecha a spec com a evidência disponível no repositório.

## Verificação final · 2026-12-14

- **Status** Entregue na 0.1.0: a tag `v0.1.0` (`8a6780d`) contém `identidade.cpf` (`Cpf`, DV opcional no modo `NUMERIC`, texto padrão oculto).
- **Tarefas** 6 de 6 marcadas em `tasks.md`.
- **CHANGELOG** Seção `0.1.0` de `CHANGELOG.md` (escrita depois da tag, que não tinha CHANGELOG).
- **Reexecução da tag** Em 2026-12-14, numa worktree destacada da `v0.1.0`, `clean verify` passou em Corretto 8u512 e 21.0.13 sem falhas, e `check-bytecode.py` confirmou bytecode 52 nos JARs do núcleo e do Kotlin.
