# Contrato Java/Kotlin — RG legado e CIN

## RG em Java

Pacote `io.github.brasil4j.identidade.rg`. `NumeroRgLegado` é um `Document` final, com identidade pelo literal. `RgLegado` é um registro final que compõe o número, o órgão e a UF declarados.

```java
// NumeroRgLegado
public static DocumentParser<NumeroRgLegado> parserS2200V25();
public String getCanonicalValue();

// RgLegado
public static ValidationResult<RgLegado> parseS2200V25(String numero, String orgao, String siglaUf);
public static ValidationResult<RgLegado> parseS2200V25(
    String numero, String orgao, String siglaUf, ValidationRule<? super RgLegado> regra);
public NumeroRgLegado getNumero();
public Optional<String> getOrgaoExpedidor();
public Optional<String> getSiglaUf();
```

- `parserS2200V25` aplica exclusivamente o perfil histórico de `nrRg`. Número nulo ou vazio retorna `MISSING` sem código. Comprimento fora de 2 a 14 caracteres de XML 1.0, só separadores `Zs`, controles `Cc` e caracteres fora de XML 1.0 retornam `INVALID_FORMAT` sem código. Um caractere suplementar válido conta uma vez. Par substituto isolado e U+FFFE/U+FFFF são rejeitados. Espaços em texto aceito, pontuação, caixa e zeros permanecem literais.
- As categorias são as da UCD 15.0.0. A [pesquisa](../research.md#formato-histórico-e-identificação) fixa as tabelas Zs e Cc e os vetores de paridade. `NumeroRgLegado` usa o literal em igualdade, hash e formatação explícita por `getCanonicalValue()` ou `DocumentFormatter.canonical()`.
- O registro usa o mesmo parser do número e o executa uma vez por linha. Órgão e UF nulos indicam ausência independente. Órgão informado exige pelo menos um caractere XML 1.0 que não pertença a Zs ou Cc, e recusa qualquer caractere Cc ou inválido em XML 1.0. Uma letra isolada é aceita. Texto vazio ou apenas Zs recebe `ORGAO_EXPEDIDOR_INVALIDO`. A ausência é representada por nulo e o contrato de órgão não tem limite de tamanho adicional. A UF declarada admite exatamente duas letras ASCII e preserva a caixa, inclusive `pr` ou `ZZ`. O consumidor decide se a sigla possui correspondência em catálogo.
- A precedência de rejeição nativa é número, órgão e UF. Órgão e UF inválidos devolvem `INVALID_FORMAT` com os códigos fixos `ORGAO_EXPEDIDOR_INVALIDO` e `UF_DECLARADA_INVALIDA`, respectivamente. A extensão Kotlin conserva as rejeições ordinárias de uma linha. Após o aceite completo, somente a sobrecarga com `ValidationRule` executa a regra sobre o registro. A recusa conserva o `Rejection` da regra. Regra nula é argumento inválido e causa `NullPointerException("Regra obrigatória.")`. Conteúdo e falhas da regra pertencem ao consumidor.
- A igualdade e o hash do registro usam número, órgão e UF literais, inclusive ausências. Representações como `PR` e `pr`, `SSP` e `SSP `, ou expedição combinada e separada permanecem registros diferentes. Deduplicar por número descartaria essa informação. A aplicação reconcilia declarações sobre o documento físico.
- O número usa o marcador fixo de `AbstractDocument` e o registro usa `[RG oculto]`. `parseOrThrow` do parser do número e `ValidationResult.orElseThrow()` do registro usam a mensagem padrão `Documento inválido.`. As representações padrão e rejeições nativas omitem número e metadados.

## CIN em Java

Pacote `io.github.brasil4j.identidade.cin`. `Cin` é uma composição imutável de `Cpf` com a validade declarada da via.

```java
public static Cin of(Cpf cpf);
public static Cin of(Cpf cpf, VigenciaData validadeDeclarada);
public Cpf getCpf();
public Optional<VigenciaData> getValidadeDeclarada();
```

A fábrica de um argumento registra validade desconhecida. A outra preserva o período já construído: `VigenciaData.fechada` registra vencimento inclusivo e `semFim` exige declaração expressa da origem. Os argumentos são obrigatórios em sua sobrecarga. Nulo lança `NullPointerException("Argumento obrigatório.")`. A igualdade estrutural usa CPF e validade declarada. A representação padrão é `[CIN oculta]`.

`getCpf()` devolve a própria instância fornecida. A escolha do modo de validação do texto de CPF precede a composição e cabe à aplicação. O exemplo usa `CpfValidationMode.NUMERIC`. `Cin` representa o dado composto, sem uma segunda forma canônica ou um número de CIN independente. A validade declarada pode ser consultada pelo `contem` do período quando presente.

A adaptação de uma origem com dados parciais ocorre antes das fábricas. O consumidor conserva o registro parcial na origem para tratamento. Uma data final isolada ou a indicação sem termo sem início conhecido ficam no registro recusado, sem conversão para vigência desconhecida. Os exemplos diferenciam os estados: ausência de datas e declaração, as duas datas com fim inclusivo, e início com declaração de fim sem termo. Início isolado sem declaração, fim isolado, combinação de fim com declaração sem termo e intervalo invertido são recusados no exemplo. A biblioteca temporal já rejeita a inversão. As mensagens dessas recusas omitem as datas.

## Kotlin

Fachadas `RgsLegadosKt` em `io.github.brasil4j.kotlin.identidade.rg` e `CinsKt` em `io.github.brasil4j.kotlin.identidade.cin`. `Cpf` na extensão é a classe de valor Kotlin publicada, convertida via `toJava()`. A conversão devolve o mesmo objeto Java contido na classe de valor. `NumeroRgLegado`, `RgLegado` e `Cin` são os tipos Java.

```kotlin
public fun String?.toNumeroRgLegadoResult(): ValidationResult<NumeroRgLegado>
public fun String?.toRgLegadoResult(
    orgaoExpedidor: String? = null,
    siglaUf: String? = null
): ValidationResult<RgLegado>
public fun RgLegado.orgaoExpedidorOuNulo(): String?
public fun RgLegado.siglaUfOuNulo(): String?
public fun Cpf.toCin(validadeDeclarada: VigenciaData? = null): Cin
public fun Cin.validadeDeclaradaOuNulo(): VigenciaData?
```

O fim ausente dentro de `VigenciaData` continua diferente da ausência do período. O adaptador devolve os mesmos valores e resultados Java. O acesso explícito ao CPF ou à vigência devolve os tipos publicados e suas respectivas apresentações.

## Transição demonstrada pelo consumidor

O exemplo usa o aniversário de 60 anos na entrada em vigor em 01/03/2022 e o último dia geral inclusivo de 28/02/2032, conforme orientação do MGI. A data de nascimento e a consulta são entradas explícitas do cenário sintético. A janela de avaliação começa em 01/03/2022. Referência anterior devolve `NAO_AVALIADO` no exemplo. Quando o cenário injeta outro fim apenas para testar a fronteira, o vetor identifica a data como sintética. Essa política local preserva RG e CIN e fica no módulo de exemplos.
