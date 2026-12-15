# ADR-0003 · Java 8 como plataforma mínima (bytecode 52)

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.1.0 (2026-11-26)

## Contexto

O primeiro caso investigado foi um sistema que ainda roda em Java 8, e boa parte dos sistemas fiscais e de RH brasileiros segue nessa plataforma. A biblioteca precisa rodar neles sem exigir migração.

## Decisão

Compilar com `release 8` e Kotlin com JVM target 1.8. Os JARs têm bytecode 52, conferido por `scripts/check-bytecode.py`. O `clean verify` passa em JDK 8 e JDK 21. O Enforcer e o Maven Wrapper fixam o ambiente de build.

## Alternativas

- **Java 11 ou 17 como mínimo.** Rejeitada: excluiria o público inicial.
- **Multi-release JAR.** Rejeitada: complexidade sem demanda identificada.

## Consequências

- As APIs do Java 9+ ficam fora do núcleo; `java.time` está disponível.
- O CI roda a matriz 8/21 e confere o bytecode de cada JAR.
- O determinismo entre JDK 8 e 21 vira requisito explícito em formatação e arredondamento (Specs 012 e 015).

## Fontes

- Constituição, IV.1; [Spec 001](../../specs/001-fundacao/spec.md); [requisitos](../requisitos.md), RNF-01.
- `.github/workflows/verify.yml` (matriz `8` e `21`, passo de bytecode).
