# Contrato Java/Kotlin — Registro nacional e CNH

## Java

Pacote `io.github.brasil4j.identidade.cnh`.

```java
// RegistroCnh, final, implementa Document
public static DocumentParser<RegistroCnh> parser();
public String getCanonicalValue();

// Cnh, final
public static Cnh of(RegistroCnh registro, LocalDate emissao);
public static Cnh of(RegistroCnh registro, LocalDate emissao, LocalDate vencimento);
public RegistroCnh getRegistro();
public LocalDate getEmissao();
public Optional<LocalDate> getVencimento();
public Optional<VigenciaData> getValidadeDeclarada();
```

- O parser aceita exatamente 11 dígitos ASCII em forma contínua, inclusive zeros e sequências repetidas. A ausência (nulo ou vazio) devolve `MISSING` sem código. Os demais erros de apresentação devolvem `INVALID_FORMAT` sem código. Espaços, sinal, máscara, dígitos Unicode e tamanho diferente são rejeitados. O consumidor seleciona o campo de origem. O número de espelho ou formulário Renach tem identificação própria nessa fonte.
- O tipo isolado usa igualdade e hash pelo canônico e marcador padrão `[Registro CNH oculto]`. Leitura explícita por getter canônico ou `DocumentFormatter.canonical()`. `parseOrThrow` usa `IllegalArgumentException("Documento inválido.")`. `withRule` é o decorador publicado e só aplica a regra após aceite estrutural, preservando o `Rejection` fornecido. A responsabilidade pelos dados dos códigos do consumidor segue o contrato de `Rejection`.
- A via recebe um registro já interpretado e conserva a emissão. A fábrica de dois argumentos representa vencimento desconhecido, com ambos os getters opcionais vazios. A fábrica de três argumentos delega a coerência das datas a `VigenciaData.fechada`, guarda um período finito e deriva o vencimento do fim do período. O intervalo inclui início e fim, aceita dia único e preserva `LocalDate.MAX` como fim finito. Nenhuma consulta depende de relógio.
- Nulo em qualquer argumento obrigatório lança `NullPointerException("Argumento obrigatório.")`. Fim anterior à emissão lança `IllegalArgumentException("Fim anterior ao início.")`, conforme a Spec 022. Igualdade e hash de `Cnh` usam registro, emissão e vencimento declarado, inclusive ausência. A via tem marcador padrão `[CNH oculta]`. O acesso ao registro, às datas e à validade é explícito. A via é um valor composto; o tipo de documento com canônico é `RegistroCnh`.
- Para a consulta, mapear `getValidadeDeclarada()` com `VigenciaData.contem(referencia)`. Ausência do período produz ausência do resultado. Presença produz verdadeiro ou falso conforme os limites declarados. A data de consulta vem do consumidor.

## Kotlin

Pacote `io.github.brasil4j.kotlin.identidade.cnh`. Fachada `CnhsKt`. Os tipos retornados são os do núcleo Java.

```kotlin
public fun String?.toRegistroCnhResult(): ValidationResult<RegistroCnh>
public fun RegistroCnh.toCnh(emissao: LocalDate, vencimento: LocalDate? = null): Cnh
public fun Cnh.vencimentoOuNulo(): LocalDate?
public fun Cnh.validadeDeclaradaOuNula(): VigenciaData?
```

Vencimento nulo na extensão seleciona explicitamente a fábrica Java de dois argumentos. As extensões convertem os retornos opcionais e delegam a interpretação e a coerência ao core. Java aplica a regra de nulos da sobrecarga escolhida.

## Exemplo consumidor

A prorrogação fica no exemplo, com data de referência e dado externo de suspensão ou cassação fornecidos pela origem. A [matriz histórica](../research.md#vetores-de-consumo) fixa a faixa de vencimentos, a janela de avaliação, os casos excluídos e a insuficiência de dados. A consulta à vigência declarada da via mantém o mesmo resultado antes e depois de avaliar a regra externa.
