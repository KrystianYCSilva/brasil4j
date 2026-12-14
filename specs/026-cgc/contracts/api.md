# Contrato Java/Kotlin — CGC

## API Java

Pacote `io.github.brasil4j.identidade.cgc`. Os dois tipos são finais e imutáveis.

| Operação | Resultado |
|---|---|
| `Cgc.parser(): DocumentParser<Cgc>` | Lê exatamente 14 dígitos ASCII contínuos. O valor herda `getCanonicalValue()`, igualdade por tipo e canônico e a apresentação `[documento oculto]` de `AbstractDocument`. |
| `Cgc.paraCnpj(): ValidationResult<Cnpj>` | Retorna o resultado de `Cnpj.parser(CnpjValidationMode.NUMERIC).parse(getCanonicalValue())`. Mantém o número integral e o resultado do parser reaproveitado, inclusive motivo e código quando houver. |
| `RegistroCgc.of(Cgc, String, Optional<LocalDate>, Optional<LocalDate>)` | Cria um registro com inscrição, origem, emissão e vencimento, nessa ordem. As datas são declarações independentes e podem estar ausentes. |
| `RegistroCgc.getCgc()`, `getOrigem()`, `getEmissao()`, `getVencimento()` | Retornam a inscrição, a origem literal e os dois `Optional<LocalDate>`. |
| `RegistroCgc.equals`, `hashCode`, `toString` | Igualdade pelos quatro campos, hash coerente com a igualdade e apresentação constante `[registro de CGC oculto]`. |

`DocumentFormatter.canonical()` permite exportar a inscrição em operação explícita. Regras do consumidor podem decorar o parser por `withRule`, após o aceite estrutural. A conversão usa o valor já aceito e mantém intacto o registro documental. O resultado genérico oculta os dados. A extração explícita de um `Cnpj` aceito entrega o tipo publicado, inclusive o comportamento de apresentação próprio dele.

## Falhas

| Caso | Desfecho |
|---|---|
| Campo de inscrição nulo ou vazio | `MISSING`, sem código. |
| Comprimento inválido, máscara, ASCII fora de `0–9` ou dígitos Unicode | `INVALID_FORMAT`, sem código. A conferência usa o texto inteiro. |
| `Cgc.parser().parseOrThrow` sobre entrada rejeitada | `IllegalArgumentException` com `CGC inválido.` |
| Conversão de `00012345678979` ou `00000000000000` | `INVALID_CHECK_DIGITS`, sem código, conforme o modo numérico publicado. O parser de CGC aceita ambas estruturalmente. |
| Argumento Java nulo na fábrica de registro | `NullPointerException` com mensagem genérica do campo, sem dado. A ausência de data usa `Optional.empty()`. |
| Origem vazia ou em branco | `IllegalArgumentException` com `Origem documental obrigatória.`. Considerar em branco texto que fica vazio em `String.trim()` (caracteres até U+0020). Uma origem aceita é mantida sem ajuste, inclusive um texto composto só por U+00A0. |
| Emissão posterior ao vencimento, quando ambos presentes | `IllegalArgumentException` com `Datas documentais em ordem inválida.` |

A fábrica verifica argumentos nulos na ordem da assinatura, depois conteúdo da origem e por fim a ordem das datas. O `toString()` do resultado de uma conversão aceita também é oculto. A origem e as datas informadas permanecem no acervo do consumidor. Os diagnósticos da biblioteca ocultam o canônico, a origem e as datas. Ausência de vencimento indica dado desconhecido. Não há cálculo de prazo, de situação cadastral ou de validade legal do cartão.

## API Kotlin

Em `io.github.brasil4j.kotlin.identidade.cgc`, a fachada `CgcsKt` expõe:

```kotlin
public fun String?.toCgcResult(): ValidationResult<Cgc>
public fun Cgc.toRegistroCgc(
    origem: String,
    emissao: LocalDate? = null,
    vencimento: LocalDate? = null
): RegistroCgc
```

O adaptador converte datas nulas para `Optional.empty()` na fábrica Java e usa o mesmo núcleo para rejeições e valores. Kotlin acessa `paraCnpj()` e as propriedades Java diretamente.
