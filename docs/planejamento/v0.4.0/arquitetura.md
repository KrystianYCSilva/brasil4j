---
title: "Arquitetura transversal da v0.4.0"
template: arch-spine
status: final
updated: 2026-12-04
---

# Arquitetura transversal da v0.4.0

## Contexto e invariantes

A evolução é aditiva sobre a v0.3.0 final. O núcleo Java mantém runtime JDK-only e bytecode 52. O adaptador Kotlin usa core e stdlib, com API explícita. Os exemplos pertencem ao módulo de consumo. As decisões seguem a [constituição](../../../.specify/memory/constitution.md) e as [regras de arquitetura](../../../.context/patterns/architecture.md).

## Acoplamentos e fronteiras

| Decisão | Alcance | Risco coberto e critério |
|---|---|---|
| AD-1 · Núcleo temporal | A 017 introduz `tempo` como bloco compartilhado sobre java.time. A 022 reutiliza a conversão inteira da 017 e acrescenta períodos civis, mensais e histórico. | A 017 precisa registrar no Design Quality Gate como `tempo` se enquadra em II.3, documentar a decisão e acrescentar a verificação ArchUnit. Se a decisão exigir emenda constitucional, ela passa pelo rito próprio antes da implementação. A 022 amplia os testes dessa fronteira. O bloco depende apenas do JDK e de tipos próprios. |
| AD-2 · Uso da vigência | Calendário e credenciais usam o tipo temporal no core. Adaptadores Kotlin usam o contrato Java. | Os exemplos provam fim inclusivo, lacunas, precedência e revisões com referência explícita. |
| AD-3 · Identidade e apresentação | Reutilizar `DocumentParser`, `ValidationRule` e contratos de formatação quando o perfil pede. Proteger texto padrão e diagnósticos. | Verificar por perfil os formatos explícitos, as políticas opcionais e os limites de DV. Para os novos documentos pessoais, o `toString()` e os diagnósticos omitem o identificador completo e a entrada original. O acesso integral fica nas operações explícitas do contrato. |
| AD-4 · Cadastro e jurisdição | A 023 propõe preservar a sigla de UF declarada no RG. A associação a `Uf` ocorre no consumidor. CIN usa Cpf. CGC usa o parser numérico existente. | Revisar a proposta da 023 contra AR-5 e II.3. A composição de CIN e CGC preserva o isolamento entre `identidade.cpf`, `identidade.cnpj` e `identidade.nis` exigido por AR-6. O exemplo 029 usa `Pais` da 016, com escolha de parser por origem. |
| AD-5 · Dados versionados | Catálogo, edição de calendário ou fonte injetada têm cobertura, origem e escopo declarados. | Consultas sem cobertura têm ausência explícita. O consumidor fornece vínculos cuja redistribuição não esteja confirmada. |
| AD-6 · Compatibilidade | Verificar core e Kotlin frente à release `v0.3.0` no commit `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. | japicmp para fonte/binário, sondas de recompilação e execução com os JARs antigos e novos, e regressão observável nos JDKs 8 e 21. |

## Convenções de validade

A 022 distingue validade declarada, ausência de informação e aceitação por regra de origem. CIN e CRNM admitem ausência, intervalo fechado ou início com fim expressamente sem termo. A CNH com emissão e vencimento usa intervalo fechado. Quando há só emissão, ela é preservada e a validade declarada fica ausente. O passaporte comum representa ausência ou intervalo fechado. O consumidor decide sobre a eficácia de transições legais e prorrogações. RG legado e RNE preservam dados da origem. Campo de validade ausente conserva a condição desconhecida. A revisão do contrato de cada carteira confirma essas diferenças sob os termos de sua spec.

## Contratos, stack e operações

As APIs detalhadas vivem no Spec Kit. Durante a implementação, cada PR executa TDD, JarITs e `clean verify` em JDK 8 e 21, bytecode 52, JaCoCo ≥90% linhas e ≥85% ramos por módulo conforme IV.3, DocLint nos dois JDKs, Dokka no JDK 21, PIT no limiar de [testing.md](../../../.context/standards/testing.md), Maven Enforcer (IV.1) e ArchUnit. Todo pacote novo atualiza a tabela de arquitetura e `ArchitectureTest` para provar a direção das dependências e evitar ciclos. O PR passa por revisão independente (VI.9). Os exemplos exercitam fragmentos sintéticos e decisões do consumidor. As novas regras registram autoridade, edição e alcance em `docs/fontes.md`. Incrementos atribuem IDs de fontes sobre o catálogo vigente na integração.

O uso de modelos neste fluxo se restringe à elaboração e à revisão do planejamento. A biblioteca e os exemplos executam deterministicamente sobre os dados recebidos.

## Decisão em aberto

A 021 prevê reutilizar `Cnpj` na chave fiscal. O `plan.md` da 021 precisa demonstrar uma fronteira compatível com II.3 e com as regras de pacote antes de iniciar a implementação. O desenho aprovado deve manter a conferência do identificador do emitente e do DV da chave. Nenhuma exceção de arquitetura é aprovada por este documento.

Os desdobramentos por incremento seguem no [PRD](prd.md) e no [mapa](mapa-integracao.md).
