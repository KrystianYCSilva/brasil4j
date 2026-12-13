---
title: "Mapa de integração da v0.3.0"
template: po-initiative-map
status: final
updated: 2026-12-12
---

# Mapa de integração da v0.3.0

> Registro retrospectivo. As specs foram integradas de 2026-11-27 a 2026-11-30 e publicadas na tag `v0.3.0` (`ce84367`), pelo PR `release/0.3.0`.

## Base, estado e pré-requisitos

A base é a [v0.2.0](../v0.2.0/mapa-integracao.md), em `8e94704`. A [matriz NIS](../v0.2.0/descoberta/c1/nis-matriz.md) da C1 abriu a 006. A [trilha financeira](descoberta/financeiro/recorte.md) correu em worktree isolada, em paralelo à identidade. Em 2026-11-28 o projeto adotou o Gitflow (`develop`, `feature/*`, PRs e checks obrigatórios) e a constituição 0.6.0. A partir daí, cada spec entrou por PR em `develop`.

| Spec | Entrega | Depende de (técnica) | Estado na tag |
|---|---|---|---|
| 006 | NIS estrutural | — | Publicada |
| 007 | Composição de identidade | 006 | Substituída pela 010 antes do lançamento |
| 008 | Núcleo monetário | — | Publicada |
| 009 | Exemplos de utilização | 004 (perfil `central`), famílias publicadas | Publicada (módulo só de testes) |
| 010 | Contratos de documento | 006, 007 | Publicada; removeu a composição da 007 |
| 011 | Calculadora, percentuais e faixas | 008 | Publicada |
| 012 | Formatação e extenso | 008 | Publicada |
| 014 | CTPS histórica | 005 (`Uf`) | Publicada |
| 015 | Conformidade pré-release | 005, 008, 009, 011, 012, 014 | Publicada |
| 013 | Juros e amortização | 008, 011, 015; a 010 como referência de desenho | Publicada |

```mermaid
flowchart LR
  S006["006 · NIS estrutural"]
  S007["007 · Composição de identidade"]
  S008["008 · Núcleo monetário"]
  S009["009 · Exemplos"]
  S010["010 · Contratos de documento"]
  S011["011 · Calculadora e faixas"]
  S012["012 · Formatação e extenso"]
  S013["013 · Juros e amortização"]
  S014["014 · CTPS histórica"]
  S015["015 · Conformidade pré-release"]
  S006 --> S007
  S006 --> S010
  S007 -->|substituída| S010
  S008 --> S011
  S008 --> S012
  S008 --> S015
  S011 --> S015
  S012 --> S015
  S014 --> S015
  S009 --> S015
  S010 -.->|referência de desenho| S013
  S008 --> S013
  S011 --> S013
  S015 --> S013
  S006 -.->|exemplos| S009
  S008 -.->|exemplos| S009
```

As dependências de specs da v0.2.0 (004 e 005) não aparecem no diagrama. A 009 recebeu também os exemplos das specs 010 a 014 à medida que foram integradas. A 015 migrou as chamadas dos exemplos para os nomes novos da API e acrescentou `Uf.fromSigla`.

## Sequência e pontos de decisão

- A identidade seguiu 006 → 007 → 010. A 007 entregou um item `DocumentCheck` sobre `Predicate` e `Function`, sem contratos próprios. O [recorte da 010](descoberta/010-contratos-documentos/recorte.md) diagnosticou valores sem contrato comum, validação estática, módulo 11 duplicado, rejeição sem motivo e nenhum meio de o consumidor compor um documento novo. Os contratos polimórficos substituíram a composição, e a remoção entrou em PR próprio antes da release.
- A trilha financeira foi integrada na ordem 008 → 011 → 012, embora a 012 dependa só da 008 e não altere as classes da 011. A 015 consolidou determinismo entre JDKs, diagnósticos e governança antes do corte e elevou o limiar do PIT para 90. A 013 foi implementada depois, sobre `develop` com a 012 e a 015 integradas e os nomes da API pós-015, sem depender de tipos da 012 (FR-010).
- A 014 conferiu CTPS pelo perfil do S-2200 v2.5, usando só a `Uf` da 005 (AR-9). A validação do CPF da CTPS Digital fica com a 003, no fluxo do consumidor, e nenhum pacote depende de `trabalhista`.
- A 009 acompanhou as famílias publicadas e incorporou os exemplos das seguintes à medida que entravam.

## Aceite e corte da release

A release reuniu as entregas do [PRD](prd.md), exceto a composição da 007, substituída. A evidência do corte são os critérios de cada spec e os gates da última integração (Spec 013, `55f1bd7`): `clean verify` com os mesmos números em JDK 8 e 21, JaCoCo do core em 99,5% de linhas e 95,6% de ramos, bytecode 52, PIT global de 91,38% e japicmp contra a v0.2.0 sem incompatibilidade ([análise da 013](../../../specs/013-juros-amortizacao/analysis.md)). O PR `release/0.3.0` datou o CHANGELOG e marcou a versão.
