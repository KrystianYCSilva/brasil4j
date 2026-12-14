# Contrato Java/Kotlin — Passaporte brasileiro comum

## Java

Pacote `io.github.brasil4j.identidade.passaporte`.

| Operação | Contrato |
|---|---|
| `static DocumentParser<NumeroPassaporte> parserBrasileiroComum()` | Importa o campo numérico da caderneta brasileira comum. Confere a string inteira com dois caracteres `[A-Z]` e seis `[0-9]`. |
| `NumeroPassaporte.getCanonicalValue()`, `getSerie()`, `getAlgarismos()` | Entregam os oito caracteres, a série de duas letras e os seis dígitos, respectivamente. Todos são textos, com zeros preservados. |
| `static Passaporte of(NumeroPassaporte numero)` | Compõe a credencial do perfil com validade desconhecida. |
| `static Passaporte of(NumeroPassaporte numero, VigenciaData validadeDeclarada)` | Compõe a credencial com período finito inclusive, já validado pela 022. |
| `Passaporte.getNumero()` e `getValidadeDeclarada()` | Retornam, respectivamente, `NumeroPassaporte` e `Optional<VigenciaData>`. |

`NumeroPassaporte` é final, usa `AbstractDocument` e herda igualdade por classe e canônico, hash coerente e `[documento oculto]`. `Passaporte` é final, tem igualdade e hash pelo número e pela vigência declarada e usa marcador fixo `[passaporte oculto]`. A credencial não tem outro número canônico. O consumidor pode formatar o número explicitamente com `DocumentFormatter.canonical()` ou decorar a interpretação por `withRule`. O decorador executa as regras na ordem de registro após aceite estrutural e retorna a primeira rejeição. Códigos fornecidos pelo consumidor devem ser simbólicos, conforme o contrato de `Rejection`.

## Falhas, privacidade e datas

| Condição | Desfecho |
|---|---|
| Número nulo ou vazio | `MISSING`, sem código. |
| Número com largura, alfabeto ou apresentação incorreta | `INVALID_FORMAT`, sem código. |
| `parseOrThrow` sobre entrada rejeitada | `IllegalArgumentException("Documento inválido.")`. |
| Número nulo ou período nulo na sobrecarga Java que exige período | `NullPointerException("Argumento obrigatório.")`. A ausência é expressa pela fábrica de um argumento. |
| Período presente sem termo | `IllegalArgumentException("Validade do passaporte exige fim declarado.")`. |
| Período com fim anterior ao início | `VigenciaData.fechada` rejeita com `IllegalArgumentException("Fim anterior ao início.")`. Os limites brutos são tratados pela aplicação antes da fábrica de passaporte. |

Para consulta, a aplicação fornece uma referência civil não nula e usa `getValidadeDeclarada().map(periodo -> periodo.contem(referencia))`. A falta do período gera resultado ausente. Um fim igual ao início representa um dia e `LocalDate.MAX` continua um fim finito. Somente os getters explícitos entregam número ou período. O valor de `VigenciaData` obtido explicitamente segue seu próprio contrato. Diagnósticos e apresentações padrão dos novos tipos, da linha e dos resultados do exemplo omitem os campos. O consumidor que usa o getter obtém deliberadamente o período e deve escolher como apresentá-lo.

No exemplo, ausência dos dois limites sem declaração de validade produz credencial sem período. Data parcial, data textual inválida, inversão ou declaração sem termo impedem a composição e preservam a origem. O diagnóstico omite a entrada e a causa original de parsing textual.

## Kotlin

Pacote `io.github.brasil4j.kotlin.identidade.passaporte`. Tipos retornados do núcleo Java.

```kotlin
public fun String?.toNumeroPassaporteBrasileiroComumResult(): ValidationResult<NumeroPassaporte>
public fun NumeroPassaporte.toPassaporte(validadeDeclarada: VigenciaData? = null): Passaporte
public fun Passaporte.validadeDeclaradaOuNula(): VigenciaData?
```

`NumerosPassaporteKt` adapta o parser. `PassaportesKt` adapta as fábricas e a leitura do período. Nada no adaptador infere limites de datas. Nulo significa vigência desconhecida somente na fronteira da extensão de composição. O exemplo confere dados parciais e rejeita declaração sem termo antes de criar a credencial.
