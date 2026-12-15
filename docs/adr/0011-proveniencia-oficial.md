# ADR-0011 · "Oficial" só com fonte normativa confirmada

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.3.0 (regra V.5 e nomes dos DVs opcionais do NIS)

## Contexto

Muitas regras de documentos brasileiros circulam como "a regra oficial" sem norma que as sustente, e sistemas diferentes aplicam variantes. Chamar uma convenção de oficial induz o consumidor a tratá-la como obrigatória.

## Decisão

- Uma regra só é chamada de oficial com fonte normativa confirmada (nota técnica, portaria, instrução normativa, manual ou leiaute oficial), com autoridade, versão ou vigência e escopo registrados em `docs/fontes.md`.
- Sem isso, a regra é descrita como fórmula publicada num documento nomeado ou como convenção técnica observada em sistemas nomeados.
- Regras de escopo restrito ou não confirmado são só opção explícita do consumidor, nunca padrão. Exemplo: o NIS é estrutural por padrão; `CAIXA_FGTS_V016` e `LEGACY_MOD11` são opcionais e nomeados pela fonte.

## Alternativas

- **Adotar a regra mais difundida como padrão.** Rejeitada: rejeitaria documentos válidos em outros contextos.

## Consequências

- Cada ficha em `docs/fontes.md` tem classe (`OFICIAL`, `ESTRUTURAL`, `CONVENCAO_TECNICA`).
- Revisões fazem busca textual de "oficial" na documentação e no JavaDoc.

## Fontes

- Constituição, V.2, V.5 e V.6; [arquitetura da v0.3.0](../planejamento/v0.3.0/arquitetura.md), AD-8.
- [Spec 015](../../specs/015-conformidade-pre-release/spec.md), SC-006; [fontes](../fontes.md), F-15 e F-16.
