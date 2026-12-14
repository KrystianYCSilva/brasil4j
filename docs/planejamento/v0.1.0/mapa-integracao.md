---
title: "Mapa de integração da v0.1.0"
template: po-initiative-map
status: final
updated: 2026-12-12
---

# Mapa de integração da v0.1.0

> Registro retrospectivo. As três specs foram integradas no commit inicial `dd4f49b` e publicadas na tag `v0.1.0` (`8a6780d`) em 2026-11-26.

## Base, estado e pré-requisitos

O repositório nasceu nesta release, sem base Git anterior. O Codex foi o único escritor da rodada. A descoberta previu revisão em leitura por Claude e Antigravity sobre o mesmo pacote ([instruções da revisão](descoberta/c1/revisao.md)); os pareceres não foram versionados. A decisão de promover o CNPJ a spec piloto, e não fazer uma correção local no consumidor, está no [C1](descoberta/c1/README.md). A [proposta de spec](descoberta/c1/spec-cnpj-proposta.md) da descoberta foi formalizada como Spec 002.

| Spec | Entrega | Precisa de | Estado na tag |
|---|---|---|---|
| 001 | Fundação JVM | — | Aprovada e publicada |
| 002 | CNPJ | 001 | Aprovada e publicada |
| 003 | CPF | 001 | Aprovada e publicada |

```mermaid
flowchart LR
  S001["001 · Fundação JVM"]
  S002["002 · CNPJ"]
  S003["003 · CPF"]
  S001 --> S002
  S001 --> S003
```

## Sequência e pontos de decisão

- A descoberta C1 comparou correção local, JAR existente com pré-filtro e implementação própria. O pré-filtro reproduziu os 27 resultados em Java 8 e 21. A decisão preliminar manteve o CNPJ como spec piloto e condicionou a implementação própria a ganho compartilhado e à insuficiência das alternativas. A v0.1.0 entregou essa implementação.
- A 001 cria os dois artefatos e os gates de plataforma. A 002 e a 003 são independentes entre si e compartilham só a fundação.
- A adoção nos serviços ficou fora do corte: cada mantenedor decide a partir das diferenças de apresentação registradas na [matriz](descoberta/c1/matriz-cnpj.md).

## Aceite e corte da release

A release reuniu as três entregas do [PRD](prd.md). A evidência do corte são os critérios SC-001 e SC-002 de cada spec, os testes pelos JARs em JDK 8 e 21 e o bytecode 52 conferido pelo workflow `verify.yml`. A publicação no Central ficou para a [v0.2.0](../v0.2.0/mapa-integracao.md).
