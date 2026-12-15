# ADR-0007 · Privacidade no texto padrão e diagnósticos sem eco

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.1.0 (CPF oculto no `toString()`); ampliado na v0.3.0 (NIS, máscara de segurança, diagnósticos)

## Contexto

Documentos pessoais acabam em logs por `toString()` e mensagens de exceção. Isso expõe dados pessoais sem que o consumidor perceba (LGPD).

## Decisão

- CPF e NIS ficam ocultos na representação textual padrão. O acesso integral é por operações explícitas.
- Diagnósticos da biblioteca nunca contêm a entrada, o valor canônico nem a saída formatada.
- A máscara de segurança é configurável (CPF, CNPJ, NIS) e não altera o texto padrão.

## Alternativas

- **`toString()` com o valor e orientação ao consumidor.** Rejeitada: o vazamento é o caminho padrão.
- **Mensagens com a entrada para facilitar depuração.** Rejeitada: o motivo da rejeição em `ValidationResult` cumpre esse papel sem expor o dado.

## Consequências

- Depuração usa motivos de rejeição, não valores.
- Cada ponto de diagnóstico é coberto por teste com sentinela (`EcoDiagnosticoTest`).
- Novos documentos pessoais seguem a mesma regra (AD-3 da v0.4.0).

## Fontes

- [Arquitetura da v0.1.0](../planejamento/v0.1.0/arquitetura.md), AD-5; [v0.3.0](../planejamento/v0.3.0/arquitetura.md), AD-6.
- Constituição, V.4; [Spec 015](../../specs/015-conformidade-pre-release/spec.md), SC-002; [fontes](../fontes.md), F-11 e F-18.
