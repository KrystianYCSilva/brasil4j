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

- O parser aceita exatamente 11 dígitos ASCII em forma contínua, inclusive zeros e sequências repetidas. A ausência (nulo ou vazio) devolve `MISSING` sem código. Os demais erros de apresentação devolvem `INVALID_FORMAT` sem código. Espaços, inclusive texto somente com espaços, sinal, máscara, dígitos Unicode e tamanho diferente produzem `INVALID_FORMAT`. O consumidor seleciona o campo de origem. O número de espelho ou formulário Renach tem identificação própria nessa fonte.
- O tipo isolado usa igualdade e hash pelo canônico e marcador padrão `[Registro CNH oculto]`. Leitura explícita por getter canônico ou `DocumentFormatter.canonical()`. `parseOrThrow` usa `IllegalArgumentException("Documento inválido.")`. `withRule` é o decorador publicado e só aplica a regra após aceite estrutural, preservando o `Rejection` fornecido. A responsabilidade pelos dados dos códigos do consumidor segue o contrato de `Rejection`.
- A via recebe um registro já interpretado e conserva a emissão. A fábrica de dois argumentos representa vencimento desconhecido, com ambos os getters opcionais vazios. A fábrica de três argumentos delega a coerência das datas a `VigenciaData.fechada`, guarda um período finito e deriva o vencimento do fim do período. O intervalo inclui início e fim, aceita dia único e preserva `LocalDate.MAX` como fim finito. Nenhuma consulta depende de relógio.
- Nulo em qualquer argumento obrigatório, inclusive vencimento na fábrica de três argumentos, lança `NullPointerException("Argumento obrigatório.")`. Fim anterior à emissão lança `IllegalArgumentException("Fim anterior ao início.")`, conforme a Spec 022. Igualdade e hash de `Cnh` usam registro, emissão e vencimento declarado, inclusive ausência. A via tem marcador padrão `[CNH oculta]`. O acesso ao registro, às datas e à validade é explícito. A via representa registro e datas declaradas. Dois espelhos físicos com esses mesmos dados produzem valores iguais. O tipo com canônico é `RegistroCnh`.
- Para a consulta, mapear `getValidadeDeclarada()` com `VigenciaData.contem(referencia)`. Ausência do período produz ausência do resultado. Presença produz verdadeiro ou falso conforme os limites declarados. A data de consulta vem do consumidor. O período é a projeção civil da via, começando na emissão daquela via. Uma consulta antes da emissão retorna falso quando o período está presente. O resultado descreve a via.

## Kotlin

Pacote `io.github.brasil4j.kotlin.identidade.cnh`. Fachada `CnhsKt`. Os tipos retornados são os do núcleo Java.

```kotlin
public fun String?.toRegistroCnhResult(): ValidationResult<RegistroCnh>
public fun RegistroCnh.toCnh(emissao: LocalDate): Cnh
public fun RegistroCnh.toCnh(emissao: LocalDate, vencimento: LocalDate): Cnh
public fun Cnh.vencimentoOuNulo(): LocalDate?
public fun Cnh.validadeDeclaradaOuNula(): VigenciaData?
```

A sobrecarga Kotlin sem vencimento representa ausência. Na outra, o vencimento é obrigatório e não anulável. As extensões convertem os retornos opcionais e delegam interpretação e coerência ao núcleo. Usam `io.github.brasil4j.tempo.VigenciaData` diretamente. Os consumidores Java usam as fábricas `Cnh.of` para o contrato de falhas Java. A fachada Kotlin oferece parâmetros obrigatórios não anuláveis.

## Exemplo consumidor

A prorrogação fica no exemplo, com edição, revisão e referência explícitas. A situação externa de suspensão ou cassação na referência vem da origem. A [matriz histórica](../research.md#vetores-de-consumo) fixa a faixa de vencimentos, a janela de avaliação, os casos excluídos e a insuficiência de dados. A consulta à vigência declarada da via mantém o mesmo resultado antes e depois de avaliar a regra externa.
