# ADR-0010 · Publicação no Central fora do build regular, com overlay de POM

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.2.0 (perfil `central`); bundles das tags lançadas após a v0.3.0; overlay de metadados decidido em 2026-12-14

## Contexto

O Central exige fontes, JavaDoc, assinaturas e metadados (`url`, `scm`, `developers`, licença) e não aceita republicar uma versão. As versões 0.1.0 a 0.3.2 foram lançadas como tags e GitHub Releases. O mantenedor confirmou a verificação do namespace `io.github.brasil4j`. A publicação no Central segue pendente. A `v0.1.0` não tem o perfil `central` nem os metadados. As versões de `v0.2.0` a `v0.3.2` apontam `url` e `scm` para o repositório pessoal, que será arquivado publicamente (ADR-0012).

## Decisão

- O perfil `central` só roda em JDK 21, assina com chave GPG lida de variável de ambiente e gera o bundle com envio desabilitado (`skipUpload`, `autoPublish=false`). O build regular em JDK 8 não muda.
- `scripts/central-bundle.py` gera o bundle de uma tag a partir de `git archive`, sem tocar na tag. Para a `v0.1.0`, os POMs vêm da `v0.2.0` com a versão reescrita.
- Para toda tag, o script reescreve só `url` e `scm` do POM para `github.com/brasil4j/brasil4j`. O código e os demais elementos do POM ficam como na tag.
- O envio é `USER_MANAGED` e feito pelo mantenedor, que confere o deployment no Portal antes de publicar. Ordem: 0.1.0, 0.2.0, 0.3.0, 0.3.1 e 0.3.2.

## Alternativas

| Alternativa | Prós | Contras | Decisão |
| --- | --- | --- | --- |
| Publicar as tags como estão | Nenhuma mudança; POM idêntico ao da tag | `url` e `scm` imutáveis apontando para um repositório arquivado; a `v0.1.0` nem passa na validação sem overlay | Rejeitada |
| Tags novas de publicação (commit só com metadados) | POM publicado igual ao de uma tag | Tags paralelas às releases, histórico confuso, risco de alguém mover tags (contraria GF-5) | Rejeitada |
| Adiar o Central para a 0.4.0 | Nenhum overlay | Versões lançadas ficam fora do Central; consumidores só têm a 0.4.0 em diante | Rejeitada |
| Overlay de metadados no bundle | Código byte a byte da tag; metadados corretos e duráveis; sem tag nova; mesmo mecanismo já usado na 0.1.0 | O POM publicado difere do POM da tag nos metadados; `scm.tag` só resolve se as tags forem migradas | **Adotada** |

## Consequências

- O guia de publicação registra a diferença de POM e o commit da tag de cada bundle.
- Antes de publicar, o repositório da organização precisa estar público e com as tags `v*` (ADR-0012).
- Versões futuras saem com os metadados corretos no próprio POM; o overlay continua sendo executado e, nesse caso, não altera nada.

## Fontes

- [Spec 004](../../specs/004-publicacao-central/spec.md); [arquitetura da v0.2.0](../planejamento/v0.2.0/arquitetura.md), AD-6.
- [Publicação no Central](../publicacao-central.md); `scripts/central-bundle.py`.
- **Registro da decisão:** este ADR. O perfil `central` e o bundle das tags têm registro anterior (Spec 004, AD-6 da v0.2.0, `publicacao-central.md`). A verificação do namespace e a escolha do overlay de metadados entre as alternativas acima foram comunicadas pelo mantenedor em 2026-12-14 e não têm registro versionado anterior a este.
- **Implementação:** `apply_metadata_overlay` em `scripts/central-bundle.py`, no PR #50 (`feature/central-overlay-metadados`).
- **Estado operacional em 2026-12-14:** nenhuma versão publicada.
