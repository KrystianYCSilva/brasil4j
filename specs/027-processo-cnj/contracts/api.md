# Contrato Java/Kotlin — Número de processo CNJ

## Java

`io.github.brasil4j.identidade.cnj.NumeroProcessoCnj` é final, estende `AbstractDocument` e implementa `MaskedDocument`.

| Operação | Resultado |
|---|---|
| `static DocumentParser<NumeroProcessoCnj> parser()` | Aceita exatamente 20 dígitos ASCII ou a máscara completa `NNNNNNN-DD.AAAA.J.TR.OOOO`, com DV calculado. |
| `String getCanonicalValue()` | Os 20 dígitos compactos com DV nas posições 8–9 e zeros preservados. |
| `String getSequencial()`, `getDigitoVerificador()`, `getAno()`, `getSegmento()`, `getTribunal()`, `getUnidadeOrigem()` | Os seis campos com larguras 7, 2, 4, 1, 2 e 4. |
| `String applyMask()` | Apresentação completa, solicitada explicitamente. |
| `equals`, `hashCode`, `toString` | Comportamento herdado de `AbstractDocument`, com marcador padrão `[documento oculto]`. |

`DocumentFormatter.canonical()` e `DocumentFormatter.masked()` permitem compor apresentações. O valor e o resultado padrão ocultam o identificador. `withRule` usa o contrato existente para aplicar políticas do consumidor depois de formato e DV. As regras seguem a ordem de registro e a primeira rejeição é devolvida.

## Rejeições

| Entrada | Resultado |
|---|---|
| Nulo ou vazio | `MISSING`, sem código. |
| Largura, alfabeto ou pontuação fora das duas formas | `INVALID_FORMAT`, sem código. A conferência cobre a string inteira. |
| Dois dígitos diferentes do DV obtido pelo Anexo VIII | `INVALID_CHECK_DIGITS`, sem código, mesmo quando congruentes com os esperados. |

A forma estrita `parseOrThrow` usa `IllegalArgumentException` com a mensagem `Número de processo CNJ inválido.`. As operações explícitas de obtenção e formatação expõem o texto solicitado. A validação nativa cobre apresentação e DV, sem consultar catálogos, datas, ramo ou existência. A origem S-2500 e o roteamento permanecem no exemplo.

## Kotlin

Em `io.github.brasil4j.kotlin.identidade.cnj`, fachada `NumerosProcessoCnjKt`, `public fun String?.toNumeroProcessoCnjResult(): ValidationResult<NumeroProcessoCnj>` delega ao parser Java. O consumidor Kotlin usa as mesmas propriedades e o mesmo método `applyMask()`.
