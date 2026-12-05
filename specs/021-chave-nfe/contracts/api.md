# Contrato Java/Kotlin — Chave de NF-e e NFC-e

## Java

Pacote `io.github.brasil4j.identidade.nfe`. `ChaveNfe` implementa `Document` e é imutável.

```java
// PerfilChaveNfe
NUMERICO, ALFANUMERICO

// ChaveNfe
public static DocumentParser<ChaveNfe> parser(PerfilChaveNfe perfil);
public String getCanonicalValue();
public String getCodigoUf();
public String getAnoMes();
public Cnpj getCnpjEmitente();
public String getModelo();
public String getSerie();
public String getNumero();
public String getTipoEmissao();
public String getCodigoNumerico();
public String getDigitoVerificador();
```

- A API exige um perfil. `NUMERICO` usa `CnpjValidationMode.NUMERIC`. `ALFANUMERICO` usa `CnpjValidationMode.ALPHANUMERIC` e admite base só com dígitos. Perfil nulo gera `NullPointerException("Perfil da chave obrigatório.")`.
- A chave tem 44 posições ASCII na forma contínua. No perfil alfanumérico, as letras A–Z cabem somente nas posições 7–18. Os dois DVs do CNPJ, todos os outros campos e o DV global permanecem numéricos. O modelo deve ser 55 ou 65. Espaços, prefixo XML, máscara, Unicode e minúsculas são formato inválido.
- A conferência segue apresentação, modelo, CNPJ do emitente e DV global. O resultado reaproveita o `Cnpj` produzido pelo parser público daquele perfil. O valor canônico e os getters preservam todas as larguras, incluindo UF, AAMM e modelo como texto. A regra do consumidor via `withRule` roda após essas etapas.
- O DV global confere a posição 44 contra a regra de módulo 11 das primeiras 43. A política de 14 zeros da biblioteca vale no componente CNPJ (F-05). As regras cadastrais, o alcance do modelo e a interpretação civil de AAMM pertencem ao consumidor.
- A igualdade e o hash da chave usam o canônico completo. A mesma chave numérica aceita nos dois perfis tem a mesma identidade. A apresentação padrão omite a chave e o CNPJ. Métodos explícitos, inclusive `DocumentFormatter.canonical()`, expõem os dados quando solicitados.

| Caso de entrada | Categoria | Código simbólico |
|---|---|---|
| Nula ou vazia | `MISSING` | Ausente |
| Forma ou modelo inválido | `INVALID_FORMAT` | Ausente |
| Forma válida, CNPJ reprovado por DV ou pela política de 14 zeros | `INVALID_CHECK_DIGITS` | `DV_EMITENTE` |
| CNPJ aceito, último DV da chave divergente | `INVALID_CHECK_DIGITS` | `DV_CHAVE` |

Se ambos os DVs falham, prevalece `DV_EMITENTE`. Os códigos simbólicos são constantes e podem ser lidos por `Rejection.getCode()`. `parseOrThrow` usa a exceção e a mensagem padrão do contrato, `IllegalArgumentException("Documento inválido.")`. `ValidationResult`, `Rejection`, exceções e `toString()` do valor omitem entrada, chave e CNPJ.

## Kotlin

Pacote `io.github.brasil4j.kotlin.identidade.nfe`, fachada `ChavesNfeKt`. Os tipos e as regras vêm do core.

```kotlin
public fun String?.toChaveNfeResult(perfil: PerfilChaveNfe): ValidationResult<ChaveNfe>
```

O receptor anulável e as duas opções do perfil delegam ao parser Java. A extensão preserva as categorias, os códigos de rejeição e o emitente tipado.

## Fronteira de consumo

O exemplo EFD ICMS/IPI 3.2.2 extrai exclusivamente o campo 09 `CHV_NFE` de C100 e passa seu texto numérico para a API. A seleção de arquivo, o perfil aplicável e a consistência dos outros campos cabem à aplicação.
