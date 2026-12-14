# Contrato público — Município e CEP

## Java

Pacote `io.github.brasil4j.geografia`. As assinaturas abaixo são de adição.

| Elemento | Assinatura | Comportamento |
| --- | --- | --- |
| `Municipio` | `public class Municipio` | Estado de município imutável e extensão pelo consumidor. |
| Criação | `public static Municipio of(CodigoMunicipio codigo, String nome)`, `protected Municipio(CodigoMunicipio codigo, String nome)` | Mesma validação. Código nulo lança `NullPointerException("Código de município obrigatório.")`. Nome nulo lança `NullPointerException("Nome de município obrigatório.")`. Nome vazio ou composto apenas de espaços lança `IllegalArgumentException("Nome de município em branco.")`. |
| Acesso | `public final CodigoMunicipio getCodigo()`, `public final String getNome()`, `public final Optional<Uf> getUf()` | Nome original, sem `trim`. UF delegada ao código. |
| Valor | `public final boolean equals(Object outro)`, `public final int hashCode()`, `public final String toString()` | Igualdade entre instâncias de `Municipio`, incluindo subclasses, pelo código e nome literal. Hash coerente. Texto padrão `Municipio`. |
| `Cep` | `public final class Cep` | Fábricas estáticas. A construção fica encapsulada. |
| Leitura | `public static Optional<Cep> tryParse(String entrada)`, `public static Cep parse(String entrada)` | `tryParse` retorna vazio para entrada nula, vazia ou inválida. `parse` lança `IllegalArgumentException("CEP deve conter oito dígitos ASCII ou corresponder à máscara 00000-000.")` nesses casos. |
| Texto | `public String getCanonicalValue()`, `public String format()`, `public String toString()` | Canônico de oito posições e apresentação `00000-000`. `toString` usa o canônico. A exceção de leitura tem mensagem fixa. Igualdade e hash são pelo canônico. |

O nome em branco compreende os pontos White_Space da edição Unicode fixada em [research.md](../research.md), com NBSP incluído. Nomes aceitos preservam cada ponto de código. CEP aceita dígitos ASCII em sequência ou a máscara completa com hífen ASCII. `00000000` e `99999999` satisfazem o formato. A atribuição do CEP e a escolha do catálogo municipal ficam na aplicação.

## Kotlin

Pacote `io.github.brasil4j.kotlin.geografia`.

```kotlin
public typealias Municipio = io.github.brasil4j.geografia.Municipio
public fun io.github.brasil4j.kotlin.geografia.CodigoMunicipio.toMunicipio(nome: String): Municipio
public val Municipio.ufOrNull: io.github.brasil4j.geografia.Uf?

@JvmInline
public value class Cep private constructor(private val delegate: io.github.brasil4j.geografia.Cep)
// Membros: canonicalValue: String, format(): String, toJava(): JavaCep, toString(): String
// Fábrica internal do companion: fromJava(delegate: io.github.brasil4j.geografia.Cep): Cep
public fun String.toCep(): Cep
public fun String?.toCepOrNull(): Cep?
```

O alias permite usar a classe base também em um subtipo Kotlin. A extensão recebe o wrapper Kotlin `CodigoMunicipio` e usa `toJava()` e a fábrica `Municipio.of`. No alias `Municipio`, a propriedade `codigo` devolve `io.github.brasil4j.geografia.CodigoMunicipio`. O construtor protegido também recebe esse tipo Java. Assim um subtipo Kotlin pode partir do wrapper e fornecer seu código Java. `ufOrNull` converte o resultado opcional sem alterar `getUf`. As duas extensões de CEP chamam as respectivas fábricas Java e convertem o resultado com `Cep.fromJava` no companion `internal`, mantendo o construtor privado. `Cep.toString()` delega ao Java e retorna o canônico. As classes e fachadas efetivamente usadas serão examinadas nos testes pelos JARs.

## Compatibilidade

Aditiva. O código e as UFs da Spec 005 mantêm assinaturas, representação, projeção e erros. A permissão de dependência da máscara fica documentada no plano.
