# Contrato Java/Kotlin — RNM e CRNM

## Java

Pacote `io.github.brasil4j.identidade.rnm`.

| Tipo e operação | Contrato |
|---|---|
| `Rnm.parser(): DocumentParser<Rnm>` | Fábrica estática do perfil estrutural. Aceita a letra inicial ASCII maiúscula, seis dígitos ASCII e um sufixo ASCII de letra maiúscula ou dígito. Entre bloco e sufixo pode haver um hífen ASCII na forma impressa. |
| `Rnm.getCanonicalValue()` e `applyMask()` | Retornam a forma compacta de oito posições ou a forma impressa de nove. O tipo é final, usa `AbstractDocument` e implementa `MaskedDocument`. A igualdade e o hash usam classe e canônico. |
| `Crnm.of(Rnm)` | Fábrica estática para validade desconhecida, construída com registro já aceito. |
| `Crnm.of(Rnm, VigenciaData)` | Fábrica estática que compõe a vigência já validada pela 022 e preserva seus limites e sua forma. |
| `Crnm.getRnm()` e `getValidadeDeclarada(): Optional<VigenciaData>` | Expõem explicitamente os dados declarados. O opcional vazio indica que não se conhece a vigência. Um período presente sem fim representa ausência de termo expressamente declarada com início conhecido. |
| `Crnm.equals`, `hashCode`, `toString` | Tipo final, igualdade por RNM e vigência, inclusive presença e ausência. Hash coerente. Marcador fixo `[CRNM oculta]`. |

`Rnm.toString()` herda `[documento oculto]`. `DocumentFormatter.canonical()` e `DocumentFormatter.masked()` disponibilizam as apresentações para uso explícito. `withRule` executa regras locais na ordem de registro após o aceite estrutural e propaga a primeira rejeição recebida. O código simbólico fornecido pela aplicação segue o contrato de `Rejection`.

## Falhas e validade

- Entrada de RNM nula ou vazia produz `MISSING` sem código. Espaços, outros hífens, caixa baixa, largura e alfabeto fora do perfil produzem `INVALID_FORMAT` sem código. Não há ajuste de caixa ou remoção parcial de separador. `parseOrThrow` usa `IllegalArgumentException("Documento inválido.")`.
- As fábricas de CRNM rejeitam parâmetros Java obrigatórios nulos com `NullPointerException("Argumento obrigatório.")`. A sobrecarga sem período representa ausência. A interface pública de CRNM recebe `VigenciaData`, e a montagem dos campos de origem é demonstrada no consumidor.
- Antes de compor, o consumidor rejeita dados parciais, limites invertidos e indicação sem termo sem início ou acompanhada de fim. Preserva a linha e o RNM já aceito para correção, sem criar uma CRNM. Se ler datas textuais, devolve mensagem genérica e omite a causa e os dados da exceção de leitura. A fábrica `VigenciaData.fechada` já rejeita inversão com `Fim anterior ao início.`.
- A consulta recebe `LocalDate` não nula escolhida pelo consumidor e usa `getValidadeDeclarada().map(periodo -> periodo.contem(referencia))`. Resultado ausente expressa desconhecimento. Um dia dentro de período declarado produz verdadeiro. Fim finito, inclusive `LocalDate.MAX`, permanece distinto do fim sem termo. A consulta descreve os limites declarados. O acesso explícito ao período devolve o próprio tipo da 022 e segue seu contrato de apresentação. `Crnm.toString()` não chama a apresentação desse período.

## Kotlin

Pacote `io.github.brasil4j.kotlin.identidade.rnm`. As extensões devolvem os tipos Java.

```kotlin
public fun String?.toRnmResult(): ValidationResult<Rnm>
public fun Rnm.toCrnm(validadeDeclarada: VigenciaData? = null): Crnm
public fun Crnm.validadeDeclaradaOuNula(): VigenciaData?
```

A fachada `RnmsKt` contém a interpretação de RNM. A fachada `CrnmsKt` adapta a criação e a leitura da CRNM. O `null` no argumento Kotlin escolhe a fábrica de validade desconhecida. Um objeto `VigenciaData.semFim(inicio)` conserva a declaração explícita. No exemplo, decidir a declaração sem termo antes de chamar `VigenciaData.semFim(inicio)`. A extensão `vigenciaData(inicio, fim)` da 022 interpreta nulo como sem termo. Ela não recebe um vencimento simplesmente ausente na origem. A consulta usa `validadeDeclaradaOuNula()?.contem(referencia)`. Datas, situação cadastral e decisão de aceitar o documento ficam com o consumidor.
