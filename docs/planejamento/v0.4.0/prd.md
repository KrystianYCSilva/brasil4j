---
title: "PRD da brasil4j v0.4.0"
template: prd
status: final
updated: 2026-12-04
---

# PRD da brasil4j v0.4.0

## Problema e usuários

Desenvolvedores Java e Kotlin que mantêm sistemas de pessoal, instituições de ensino, cadastro e contabilidade precisam conferir campos brasileiros preservando zeros, espécie, origem e edição. A v0.4.0 concentra essas regras em valores reutilizáveis que também servem a integrações fora dos exemplos.

## Resultados e medidas

| Resultado | Aceite verificável |
|---|---|
| R1 · Dados trabalhistas | Exemplo sintético interpreta fragmentos do S-2200 histórico, distingue a referência judicial do S-2500 e reproduz a mesma competência em revisões distintas. |
| R2 · Dados institucionais | Exemplo sintético combina município, país e código original por edição, datas e escolha de parser documental pelo tipo e país informados no recorte do Censo Superior. |
| R3 · Dados fiscais | Exemplo sintético combina inscrições, CNAE, competência do MIT e chave NF-e no campo CHV_NFE de um C100. |
| R4 · Base comum estável | Consumidores Java/Kotlin executam pelos JARs em JDK 8 e 21. Os dois artefatos passam nos gates de compatibilidade com a tag v0.3.0 final. |

## Escopo e limites

A release agrega cadastro, tempo e documentos atuais e legados. Cada incremento comprova seus critérios próprios em testes e consumo empacotado, além dos fluxos integrados de R1 a R3. A aplicação extrai os campos, fornece dados de origem e decide sobre existência, aceitação e transmissão. Redistribuir tabelas exige confirmação da permissão de reuso e da edição de origem. A biblioteca preserva códigos externos sem correspondência e limita cada regra ao perfil sustentado pela spec. O tempo usa java.time e recortes brasileiros de apresentação, competência e vigência.

Permanecem fora do recorte os fluxos completos de declarações, cadastros remotos, persistência de históricos, autorização de viagem ou direção, alterações financeiras avulsas e perfis genéricos de texto e calendário. Novos perfis estaduais, CIB, CNS e outras chaves fiscais são candidatos posteriores com demanda demonstrada.

## Invariantes e conceitos compartilhados

- Valores são imutáveis. Perfis de entrada explícitos preservam os dados relevantes da origem.
- Uma competência, uma janela de vigência e a aceitação legal de uma carteira têm contratos distintos.
- A API Java fornece o comportamento. Kotlin delega ao mesmo núcleo.
- A spec aprovada define os critérios de seu incremento. Os fluxos sintéticos demonstram a composição dos tipos em uma aplicação.

## Mapa de épicos

| Incremento | Resultado |
|---|---|
| 017 · Datas e competências | Leitura e escrita estritas de datas, meses, competências inteiras e anos, com projeção para os campos do MIT. |
| 022 · Vigências | Períodos civis e mensais inclusivos, histórico imutável por revisão, precedência e correções retroativas. |
| 016 · Países | Catálogo versionado com identificadores, gentílicos apoiados por evidência, DDI e códigos externos por origem e edição. |
| 030 · Município e CEP | Município extensível compõe o `CodigoMunicipio` já publicado e preserva sua API. A UF é derivada do código. CEP tem oito dígitos ASCII, zeros preservados e apresentação explícita. |
| 018 · Inscrições cadastrais | CNO, CAEPF, CEI e raiz de CNPJ estrutural, preservando tipo, texto e zeros. |
| 019 · CNAE e CBO | Códigos de subclasse CNAE e CBO, com máscara explícita no CNAE e metadados por edição. |
| 021 · Chave de NF-e/NFC-e | Chave de 44 posições para modelos 55 e 65 com CNPJ numérico ou alfanumérico e DV da chave. |
| 025 · Título de eleitor | Inscrição estrutural com origem eleitoral, zeros preservados e apresentação explícita em 12 posições. |
| 026 · CGC | Registro histórico numérico e conversão explícita para CNPJ numérico com origem preservada. |
| 027 · Número de processo CNJ | Numeração de 20 dígitos, máscara e DV Módulo 97, com uso no S-2500 conforme a origem da referência. |
| 020 · Calendário brasileiro | Perfis nacionais fixo, federal por edição e financeiro, com cobertura explícita e ajuste de dia útil. |
| 023 · RG legado e CIN | RG literal no perfil histórico e CIN com CPF e validade declarada. |
| 024 · CNH | Registro nacional estrutural com datas declaradas e prazo de aceitação tratado pelo consumidor. |
| 028 · RNM e CRNM | RNM estrutural nos perfis compacto e impresso, CRNM com validade declarada e RNE preservado na origem. |
| 029 · Passaporte brasileiro | Perfil comum brasileiro com validade declarada finita quando presente e seleção do parser por metadados no Censo. |

## Riscos e decisões adiadas

A arquitetura da 021 e a revisão do contrato de RG na 023 ficam no Spec Kit. Redistribuição de dados, regra de DV e limites de edição de calendários exigem evidência conforme o perfil. A [arquitetura transversal](arquitetura.md) define os limites e o [mapa de integração](mapa-integracao.md) registra o estado de cada incremento.
