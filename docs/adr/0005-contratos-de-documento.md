# ADR-0005 · Contratos de documento no lugar da composição da 007

- **Status** Aceito (retrospectivo)
- **Entrou em** v0.3.0 (2026-11-30)

## Contexto

A Spec 007 entregou a composição `DocumentCheck<T>` sobre `Predicate` e `Function` do JDK e rejeitou contratos próprios. O objetivo do projeto, registrado na constituição v0.5.0, é outro: contratos públicos, polimorfismo e composição, de modo que o consumidor crie seus próprios documentos no mesmo padrão da biblioteca.

## Decisão

Adotar em `identidade` os contratos `Document`, `DocumentParser`, `ValidationResult`, `ValidationRule` e `DocumentFormatter`, usados por CPF, CNPJ e NIS, com `DocumentParsers.builder` para o consumidor. Remover `identidade.composicao` antes do lançamento. Os validadores e formatadores antigos ficam depreciados, sem mudança de comportamento, com remoção prevista para a 1.0.

## Alternativas

- **Manter a composição da 007.** Rejeitada: não oferece extensão ao consumidor no mesmo padrão.
- **Superinterface nos objetos de valor sem interpretador.** Rejeitada: o motivo da rejeição precisa ser um resultado, não uma exceção.

## Consequências

- `DocumentCheck` nunca foi publicado; nenhum usuário de versão lançada foi quebrado.
- Novos documentos (Specs 018 e seguintes) reutilizam os contratos.
- Os testes antigos passaram sem mudança de asserções e o japicmp não acusou quebra.

## Fontes

- [Spec 010](../../specs/010-contratos-documentos/spec.md); [Spec 007](../../specs/007-composicao-identidade/spec.md), marcada como substituída.
- [Arquitetura da v0.3.0](../planejamento/v0.3.0/arquitetura.md), AD-1; constituição, VI.3.
- `CHANGELOG.md`, seção 0.3.0.
