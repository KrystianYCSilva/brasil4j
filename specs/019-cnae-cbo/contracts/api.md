# Contrato Java/Kotlin — CNAE e CBO

## Java

Pacote `io.github.brasil4j.identidade.classificacao`. Os três tipos são finais e imutáveis.

```java
// CodigoCnae implements MaskedDocument
public static DocumentParser<CodigoCnae> parser();
public String getCanonicalValue();
public String applyMask();

// CodigoCbo implements Document
public static DocumentParser<CodigoCbo> parser();
public String getCanonicalValue();

// Cnae
public static Cnae of(CodigoCnae codigo, String descricao, String secao, String edicao);
public CodigoCnae getCodigo();
public Optional<String> getDescricao();
public Optional<String> getSecao();
public Optional<String> getEdicao();
```

- `CodigoCnae` aceita `[0-9]{7}` e `[0-9]{4}-[0-9]/[0-9]{2}` como entradas inteiras. As formas compacta e mascarada do mesmo código têm canônico, igualdade e hash iguais. `applyMask()` e o preset `DocumentFormatter.masked()` produzem a apresentação completa da subclasse.
- `CodigoCbo.parser()` designa o perfil numérico contínuo de ocupação, com `[0-9]{6}` em toda a entrada. Essa semântica integra o contrato público do método. Seu canônico preserva cada posição, e o preset `DocumentFormatter.canonical()` o apresenta sem pontuação.
- Para ambos, nulo e vazio retornam `MISSING`. Espaços, largura, pontuação e caracteres fora das formas previstas retornam `INVALID_FORMAT`. `parseOrThrow` usa `IllegalArgumentException` com as mensagens fixas `Código CNAE inválido.` e `Código CBO inválido.`. Sequências repetidas, inclusive só zeros, são aceitas pela gramática de ambos. Regras de pertinência e de catálogo podem ser anexadas via `withRule` após a aceitação estrutural.
- A igualdade dos códigos compara tipo concreto e canônico. Diagnósticos produzidos pela biblioteca e `toString()` omitem o código, a entrada bruta e a forma mascarada. O consumidor acessa o valor integral pelas operações explícitas.
- `Cnae.of` exige código interpretado. Nulo lança `NullPointerException` com mensagem fixa `Código CNAE obrigatório.`. Os três metadados são independentes. Nulo, vazio ou texto só com U+0020 representa ausência. Se houver outro caractere, guardar o texto inteiro, inclusive espaços nas bordas, caixa e caracteres Unicode.
- `Cnae` compara código e os três metadados normalizados para valor presente ou ausente, com hash coerente. `toString()` omite o canônico, a máscara e os três metadados. O consumidor decide a procedência, a associação do código com a descrição/seção e a vigência da edição.

## Kotlin

Pacote `io.github.brasil4j.kotlin.identidade.classificacao`, fachada `ClassificacoesKt`. As extensões expõem os tipos Java e o mesmo `ValidationResult`.

```kotlin
public fun String?.toCodigoCnaeResult(): ValidationResult<CodigoCnae>
public fun String?.toCodigoCboResult(): ValidationResult<CodigoCbo>
public fun CodigoCnae.comMetadados(descricao: String?, secao: String?, edicao: String?): Cnae
```

`canonicalValue`, `applyMask()` e os getters de metadados vêm do core. O adaptador delega a nulabilidade de entrada, as rejeições, a normalização e a igualdade. A API é aditiva em ambos os artefatos.
