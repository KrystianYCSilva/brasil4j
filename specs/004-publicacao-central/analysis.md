# Análise · Spec 004

A análise de consistência desta spec foi feita antes de o projeto adotar `analysis.md`; o registro abaixo fecha a spec com a evidência disponível no repositório.

## Verificação final · 2026-12-14

- **Status** Entregue na 0.2.0: a tag `v0.2.0` (`8e94704`) contém o perfil `central` no POM raiz (fontes, JavaDoc, assinatura e bundle sem envio).
- **Tarefas** 5 de 5 marcadas em `tasks.md`.
- **CHANGELOG** Seção `0.2.0` de `CHANGELOG.md`.
- **Reexecução da tag** Em 2026-12-14, numa worktree destacada da `v0.2.0`, `clean verify` passou em Corretto 8u512 e 21.0.13 sem falhas, e `check-bytecode.py` confirmou bytecode 52 nos JARs do núcleo e do Kotlin.
- **Pendente** O envio ao Central é manual e feito pelo mantenedor ([publicação](../../docs/publicacao-central.md)); nenhuma versão foi publicada até esta data.
