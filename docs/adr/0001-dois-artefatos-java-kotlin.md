# ADR-0001 · Dois artefatos: núcleo Java e adaptador Kotlin

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.1.0 (2026-11-26)

## Contexto

A biblioteca atende consumidores Java 8 e Kotlin. Uma dependência da biblioteca padrão do Kotlin em quem usa só Java seria custo sem benefício, e duas implementações da mesma regra divergiriam com o tempo.

## Decisão

Publicar `brasil4j-core`, em Java e sem dependências de runtime além do JDK, e `brasil4j-kotlin`, que depende só do núcleo e da biblioteca padrão do Kotlin. O adaptador Kotlin oferece value classes, extensões e DSLs que delegam ao núcleo, sem lógica de regra.

## Alternativas

- **Um artefato só, em Kotlin.** Rejeitada: impõe a stdlib do Kotlin a consumidores Java.
- **Um artefato só, em Java.** Rejeitada: o consumidor Kotlin perde nulidade explícita, operadores e construtores idiomáticos.
- **Implementações paralelas.** Rejeitada: duas fontes para cada regra.

## Consequências

- Cada regra tem uma única fonte, no núcleo. Testes de paridade Java/Kotlin cobrem modos, forma canônica e representação segura.
- Os JARs são testados como consumidores Java e Kotlin (III.3).
- Toda API nova exige a fachada Kotlin correspondente, em modo de API explícita.

## Fontes

- [Arquitetura da v0.1.0](../planejamento/v0.1.0/arquitetura.md), AD-1 e AD-4.
- Constituição, IV.2 e VI.6; regras AR-1 e AR-2 em [`.context/patterns/architecture.md`](../../.context/patterns/architecture.md).
- [Spec 001](../../specs/001-fundacao/spec.md).
