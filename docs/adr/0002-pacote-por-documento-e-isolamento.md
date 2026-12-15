# ADR-0002 · Pacote por documento e contextos isolados

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.1.0 (pacotes `identidade.cnpj` e `identidade.cpf`); isolamento verificado por ArchUnit desde a v0.3.0

## Contexto

Cada documento brasileiro tem invariantes próprias. Contextos diferentes (identidade, geografia, finanças, trabalhista) evoluem em ritmos e fontes diferentes. Dependências cruzadas acoplariam releases e regras.

## Decisão

- Um pacote por documento (`identidade.cpf`, `.cnpj`, `.nis`), sem dependência entre eles.
- Contextos `identidade`, `geografia` e `financas` sem dependência entre si. `trabalhista.ctps` usa só o JDK, os próprios tipos e `geografia.Uf`.
- Blocos compartilhados sem contexto: `verificacao` (dígito verificador) e `mascara` (apresentação).
- Um contexto novo exige demanda identificada e contrato próprio.
- As regras são verificadas no bytecode de produção pelo `ArchitectureTest`.

## Alternativas

- **Pacote único por contexto.** Rejeitada: mistura invariantes de documentos distintos.
- **Utilitários estáticos compartilhados entre contextos.** Rejeitada: cria acoplamento e ciclos; os blocos reutilizáveis ficaram em pacotes sem contexto.

## Consequências

- A regra fica no tipo que detém a invariante (II.1).
- Uma dependência nova entre pacotes exige mudança da tabela de regras e aprovação no plano. A Spec 017 prevê `tempo` como bloco compartilhado sob AR-10, ainda não implementado.

## Fontes

- [Arquitetura da v0.1.0](../planejamento/v0.1.0/arquitetura.md), AD-2; [v0.2.0](../planejamento/v0.2.0/arquitetura.md), AD-1; [v0.3.0](../planejamento/v0.3.0/arquitetura.md), AD-2, AD-3 e AD-5.
- Constituição, II.1 e II.3; regras AR-4 a AR-10 em [`.context/patterns/architecture.md`](../../.context/patterns/architecture.md).
