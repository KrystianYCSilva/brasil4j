# Contrato Java/Kotlin — RG legado e CIN

## RG em Java

Pacote `io.github.brasil4j.identidade.rg`. `RgLegado` é final e implementa `Document`.

```java
public static DocumentParser<RgLegado> parser();
public static DocumentParser<RgLegado> parser(String orgaoExpedidor, String siglaUf);
public String getCanonicalValue();
public Optional<String> getOrgaoExpedidor();
public Optional<String> getSiglaUf();
```

- A primeira fábrica configura um parser sem metadados. Na segunda, cada metadado pode ser nulo de forma independente. A fábrica recusa metadados informados fora de seu contrato com `IllegalArgumentException("Dados de expedição inválidos.")`, antes de interpretar um número. Nenhuma entrada aparece na exceção.
- Órgão informado deve ter conteúdo além de separadores Unicode `Zs`, caracteres XML 1.0 válidos e nenhum controle `Cc`. O texto permanece literal. A sigla informada admite exatamente duas letras ASCII, em qualquer caixa, e preserva a caixa. O núcleo trata o código textual como dado declarado. Assim, `ZZ` é preservado e o consumidor pode verificar sua correspondência em um catálogo de UF.
- Número nulo ou vazio retorna `MISSING`, sem código. Comprimento fora de 2 a 14 caracteres Unicode, texto apenas de separadores `Zs`, controles `Cc` ou caracteres fora de XML 1.0 retornam `INVALID_FORMAT`, sem código. Um caractere suplementar válido conta uma vez. Par substituto isolado e U+FFFE/U+FFFF são rejeitados. Espaços em texto não branco, pontuação e zeros ficam como informados. A unidade é ponto de código, inclusive em sequências com marcas combinantes.
- A gramática do número produz o `RgLegado` completo com os metadados configurados. Só depois o decorador publicado `withRule` chama a regra do consumidor. Uma regra pode consultar a UF textual e decidir a política aplicável. Uma recusa adicional devolve o `Rejection` fornecido pela regra. O contrato de `Rejection` atribui ao consumidor os dados em seus códigos.
- `parseOrThrow` preserva a mensagem padrão `Documento inválido.` para rejeições. A representação padrão de `RgLegado` é `[RG oculto]`. Resultados e rejeições nativas omitem número e metadados. A leitura do número literal usa `getCanonicalValue()` ou `DocumentFormatter.canonical()`. Igualdade e hash usam número, órgão e UF, inclusive as respectivas ausências. A forma canônica representa o número dentro da origem declarada. O mesmo número pode ocorrer em origens distintas.

## CIN em Java

Pacote `io.github.brasil4j.identidade.cin`. `Cin` é uma composição imutável de `Cpf` com a validade declarada da via.

```java
public static Cin of(Cpf cpf);
public static Cin of(Cpf cpf, VigenciaData validadeDeclarada);
public Cpf getCpf();
public Optional<VigenciaData> getValidadeDeclarada();
```

A fábrica de um argumento registra validade desconhecida. A outra preserva o período já construído: `VigenciaData.fechada` registra vencimento inclusivo e `semFim` exige declaração expressa da origem. Os argumentos são obrigatórios em sua sobrecarga. Nulo lança `NullPointerException("Valor da CIN obrigatório.")`. A igualdade estrutural usa CPF e validade declarada. A representação padrão é `[CIN oculta]`.

`getCpf()` devolve a própria instância fornecida. A escolha do modo de validação do texto de CPF precede a composição e cabe à aplicação. O exemplo usa `CpfValidationMode.NUMERIC`. `Cin` representa o dado composto, sem uma segunda forma canônica ou um número de CIN independente. A validade declarada pode ser consultada pelo `contem` do período quando presente.

A adaptação de uma origem com dados parciais ocorre antes das fábricas. Os exemplos diferenciam os estados: ausência de datas e declaração, as duas datas com fim inclusivo, e início com declaração de fim sem termo. Início isolado sem declaração, fim isolado, combinação de fim com declaração sem termo e intervalo invertido são recusados no exemplo. A biblioteca temporal já rejeita a inversão. As mensagens dessas recusas omitem as datas.

## Kotlin

Fachadas `RgsLegadosKt` em `io.github.brasil4j.kotlin.identidade.rg` e `CinsKt` em `io.github.brasil4j.kotlin.identidade.cin`. `Cpf` na extensão é a classe de valor Kotlin publicada, convertida via `toJava()`. `RgLegado` e `Cin` são os tipos Java.

```kotlin
public fun String?.toRgLegadoResult(
    orgaoExpedidor: String? = null,
    siglaUf: String? = null
): ValidationResult<RgLegado>
public fun RgLegado.orgaoExpedidorOuNulo(): String?
public fun RgLegado.siglaUfOuNulo(): String?
public fun Cpf.toCin(validadeDeclarada: VigenciaData? = null): Cin
public fun Cin.validadeDeclaradaOuNulo(): VigenciaData?
```

O fim ausente dentro de `VigenciaData` continua diferente da ausência do período. O adaptador devolve os mesmos valores e resultados Java.

## Transição demonstrada pelo consumidor

O exemplo usa o aniversário de 60 anos na entrada em vigor em 01/03/2022 e o último dia geral inclusivo de 28/02/2032, conforme orientação do MGI. A data de nascimento e a consulta são entradas explícitas do cenário sintético. A janela de avaliação começa em 01/03/2022. Quando o cenário injeta outro fim apenas para testar a fronteira, o vetor identifica a data como sintética. Essa política local preserva RG e CIN e fica no módulo de exemplos.
