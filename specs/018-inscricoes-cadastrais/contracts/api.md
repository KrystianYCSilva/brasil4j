# Contrato Java/Kotlin — Inscrições cadastrais

## Java

- `Cno.parser(): DocumentParser<Cno>`, `Caepf.parser(): DocumentParser<Caepf>` e `Cei.parser(): DocumentParser<Cei>` em `identidade.inscricoes`. A aplicação escolhe o tipo informado na origem.
- `RaizCnpj.parser(CnpjValidationMode): DocumentParser<RaizCnpj>` e `RaizCnpj.from(Cnpj): RaizCnpj` em `identidade.cnpj`. A fábrica usa `Cnpj.getRoot(): String` existente na v0.3.0. `NUMERIC` e `ALPHANUMERIC` selecionam o alfabeto da raiz. A raiz aceita conserva a mesma igualdade nos dois modos quando o texto coincide. `FORMAT_ONLY` é um modo de CNPJ completo e é rejeitado pelo parser da raiz com `IllegalArgumentException`.
- O acesso integral usa `getCanonicalValue(): String`. A gramática e a igualdade estão no [modelo](../data-model.md).

## Kotlin

`public fun String?.toCnoResult(): ValidationResult<Cno>`, `public fun String?.toCaepfResult(): ValidationResult<Caepf>`, `public fun String?.toCeiResult(): ValidationResult<Cei>`, `public fun String?.toRaizCnpjResult(modo: CnpjValidationMode): ValidationResult<RaizCnpj>` e `public fun Cnpj.toRaizCnpj(): RaizCnpj`. As extensões retornam tipos do core e delegam ao parser ou à fábrica Java. O modo é explícito.

## Falhas, extensibilidade e apresentação

- Os quatro parsers retornam `MISSING` para nulo ou vazio e `INVALID_FORMAT` para texto em branco ou fora da gramática. As sequências repetidas são aceitas quando satisfazem a estrutura.
- `DocumentParser.withRule` avalia a regra externa apenas após o aceite estrutural. Em Kotlin, use o parser do core com `Cno.parser().withRule(regra).parse(entrada)` ou o parser de outro tipo. Os testes usam uma `ValidationRule` de exemplo que devolve `POLICY` quando rejeita.
- `RaizCnpj.parser(null)` e `RaizCnpj.from(null)` lançam `NullPointerException` com diagnóstico sem identificadores. Kotlin exige modo e receptor não nulos nessas operações.
- `toString()` e diagnósticos protegem os quatro identificadores. Testes verificam que a entrada bruta e o valor canônico ficam ausentes do texto de `toString()`, `ValidationResult` e de cada diagnóstico, inclusive exceções de fábrica quando aplicável. O acesso ao canônico fica explícito. O contrato de apresentação do CNPJ existente é preservado.

Os exemplos e casos por linguagem estão no [quickstart](../quickstart.md).