# ADR-0008 · Exemplos executáveis fora da publicação

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.3.0 (2026-11-30)

## Contexto

Exemplos em documentação envelhecem sem que ninguém perceba. Publicá-los como artefato aumentaria a superfície mantida e mudaria o contrato de publicação da Spec 004.

## Decisão

O módulo `brasil4j-exemplos` contém só testes comentados em Java e Kotlin, roda em `verify` e não é publicado: tem `maven.deploy.skip`, fica fora do perfil `central` e uma regra do Enforcer bloqueia combiná-lo com esse perfil.

## Alternativas

- **Exemplos só no README.** Rejeitada: não são compilados nem executados.
- **Publicar um artefato de exemplos.** Rejeitada: sem demanda e muda o contrato de publicação.

## Consequências

- Uma mudança de API que quebre um exemplo falha o build.
- O bundle do Central contém só os três GAVs (pai, núcleo, Kotlin).

## Fontes

- [Spec 009](../../specs/009-exemplos-utilizacao/spec.md); [arquitetura da v0.3.0](../planejamento/v0.3.0/arquitetura.md), AD-7.
- Regra AR-3 em [`.context/patterns/architecture.md`](../../.context/patterns/architecture.md); [publicação no Central](../publicacao-central.md).
