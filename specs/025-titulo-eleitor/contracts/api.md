# Contrato Java/Kotlin — Título de eleitor

## Java

`io.github.brasil4j.identidade.eleitoral.TituloEleitor` é um valor imutável derivado de `AbstractDocument`.

| Operação | Contrato |
|---|---|
| `static DocumentParser<TituloEleitor> parser()` | Aceita 5 a 12 dígitos ASCII com origem eleitoral de 01 a 28. |
| `String getCanonicalValue()` | Retorna o texto aceito, com os zeros e a largura recebidos. |
| `String getSequencia()` | Retorna as 1 a 8 posições anteriores às quatro finais. |
| `String getCodigoOrigem()` | Retorna as duas posições imediatamente anteriores aos verificadores. |
| `String getDigitosVerificadores()` | Retorna as duas últimas posições como recebidas. |
| `String formatar12()` | Preenche a sequência até oito posições e mantém o sufixo. |
| `equals`, `hashCode`, `toString` | Herdam o comportamento de `AbstractDocument`. A igualdade é literal e a apresentação padrão é `[documento oculto]`. |

`DocumentFormatter.canonical()` compõe a apresentação literal. A referência `TituloEleitor::formatar12` compõe a apresentação fixa como `DocumentFormatter<TituloEleitor>`. As duas revelam o identificador mediante pedido explícito. Entradas canônicas distintas podem produzir o mesmo campo fixo. O consumidor decide se usa essa exportação como chave.

## Kotlin

Em `io.github.brasil4j.kotlin.identidade.eleitoral`, `public fun String?.toTituloEleitorResult(): ValidationResult<TituloEleitor>` delega ao parser Java. O valor expõe as propriedades Java e `formatar12()`. Para aplicar regra, o consumidor Kotlin usa `TituloEleitor.parser().withRule(...)`.

## Rejeições e regras

| Entrada ou decisão | Resultado |
|---|---|
| `null` ou string vazia | `MISSING`, sem código. |
| Largura, alfabeto ou origem fora do perfil | `INVALID_FORMAT`, sem código. A gramática avalia a string inteira. Espaços, sinais, quebras de linha e dígitos fora de ASCII são inválidos. |
| Uma `ValidationRule` rejeita o título já aceito | Propaga o `Rejection` da regra. O exemplo usa `POLICY` com código `REGRA_EXEMPLO`. |

Depois do aceite nativo, as regras adicionais seguem a ordem em que foram registradas por `withRule`. Cada etapa alcançada roda uma vez e a primeira rejeição encerra o fluxo. `parseOrThrow` usa `IllegalArgumentException` com a mensagem genérica `Documento inválido.`. Os diagnósticos nativos e a apresentação padrão ocultam a inscrição. O consumidor responde pelos códigos simbólicos de suas regras.

A conferência de estrutura conserva os dois dígitos informados e deixa fora do seu alcance o cálculo do DV, a titularidade, a situação cadastral e o domicílio eleitoral.

## Vetores mínimos

| História | Requisitos | Evidência futura |
|---|---|---|
| US1 | FR-001, FR-002, FR-005, FR-006 | Larguras 5–12, limites 4 e 13, todos os 100 códigos de origem, zeros, rejeições ASCII e diagnósticos. Incluir dígitos árabe-índicos, sinais `+`/`-`, entrada só com espaços e quebra de linha ao fim. |
| US2 | FR-002, FR-003, FR-006 | Saída fixa estável, campos preservados, composição de formatador e duas entradas distintas com a mesma saída. |
| US3 | FR-004, FR-005, FR-006 | Regra aceita ou rejeita, ordem e curto-circuito, nenhuma chamada em rejeição nativa, categoria e código preservados. |
