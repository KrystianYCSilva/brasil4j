# Contrato público — Países e edições

## Java

Pacote `io.github.brasil4j.geografia`.

```java
// Enum Pais
public String getNome();
public String getIsoAlfa2();
public String getIsoAlfa3();
public String getNumeroEstatistico();
public Optional<String> getGentilico();
public List<String> getDdis();
public static String getEdicaoCatalogo();
public static Optional<Pais> fromIsoAlfa2(String entrada);
public static Optional<Pais> fromIsoAlfa3(String entrada);
public static Optional<Pais> fromNumeroEstatistico(String entrada);
public static List<Pais> fromDdi(String entrada);

// Valor final VinculoPais
public static VinculoPais of(String codigo, Pais pais);
public String getCodigo();
public Pais getPais();

// Valor final EdicaoTabelaPaises
public static EdicaoTabelaPaises of(String origem, String edicao, Iterable<VinculoPais> vinculos);
public String getOrigem();
public String getEdicao();
public CodigoPaisInterpretado interpretar(String codigo);

// Resultado final CodigoPaisInterpretado
public String getOrigem();
public String getEdicao();
public String getCodigoOriginal();
public Optional<Pais> getPais();
```

- Alfa-2 e alfa-3 aceitam a forma canônica exata em maiúsculas ASCII. O número estatístico é o campo numérico ISO 3166-1 no CLDR, com três dígitos ASCII, incluindo `004`. `TW` usa `158`, também admitido pela ONU para finalidade estatística. Uma divergência entre os sistemas é tratada pela origem e edição, e a consulta do catálogo conserva a chave numérica ISO publicada. Código desconhecido, texto fora da forma ou nulo produzem `Optional.empty()`.
- A edição inicial é identificada por `"cldr-48+libphonenumber-9.0.20+gentilicos-1"`. A lista de DDIs do país é imutável e tem ordem numérica. A busca inversa por DDI usa de um a três dígitos ASCII, primeiro de 1 a 9, ordem dos destinos pelo ISO alfa-2 e retorno vazio para falta de correspondência ou entrada inválida, inclusive nula. O código é sempre lido como DDI. O mapa da fonte associa 212 a MA e EH. A ordem EH, MA vem da brasil4j.
- Campos de metadados da tabela são guardados literalmente. Origem e edição vazias ou compostas apenas de U+0020 e U+0009–U+000D lançam `IllegalArgumentException` com `"Origem da tabela em branco."` ou `"Edição da tabela em branco."`.
- Nulos em `EdicaoTabelaPaises.of` lançam `NullPointerException` com `"Origem da tabela obrigatória."`, `"Edição da tabela obrigatória."`, `"Vínculos da tabela obrigatórios."` ou `"Vínculo de país obrigatório."`, conforme o parâmetro ou elemento faltante. Nulos em `VinculoPais.of` usam `"Código de país obrigatório."` ou `"País do vínculo obrigatório."` e `interpretar(null)` lança `NullPointerException("Código de país obrigatório.")`.
- Chaves de vínculo e consulta são textos não nulos, com preservação de vazio, espaços, caixa e zeros. Uma edição pode associar explicitamente qualquer chave literal recebida. Duas linhas com o mesmo país para a mesma chave se consolidam. Países distintos para a mesma chave lançam `IllegalArgumentException("Código associado a países distintos na mesma edição.")`. Nenhuma tabela parcial é disponibilizada.
- A fábrica aceita uma coleção vazia e percorre o `Iterable` apenas uma vez, produzindo uma cópia imutável dos vínculos. Origem e edição identificam a tabela informada em cada configuração. A escolha da tabela de referência cabe à aplicação.
- A interpretação é local e produz resultado mesmo sem associação. `VinculoPais` compara pelo par literal–país. `EdicaoTabelaPaises` compara por origem, edição e conteúdo do mapa, independentemente da ordem dos vínculos e da repetição de pares idênticos. O resultado compara por origem, edição, texto e país opcional. O hash de cada valor é coerente com os campos da igualdade. Mensagens e representação padrão dos valores de leiaute omitem o código de entrada, os identificadores de origem e edição fornecidos e o conteúdo do mapa.

## Kotlin

Pacote `io.github.brasil4j.kotlin.geografia` e fachada `PaisesKt`.

```kotlin
public typealias Pais = io.github.brasil4j.geografia.Pais
public typealias VinculoPais = io.github.brasil4j.geografia.VinculoPais
public typealias EdicaoTabelaPaises = io.github.brasil4j.geografia.EdicaoTabelaPaises
public typealias CodigoPaisInterpretado = io.github.brasil4j.geografia.CodigoPaisInterpretado
public fun String?.toPaisPorIsoAlfa2OrNull(): Pais?
public fun String?.toPaisPorIsoAlfa3OrNull(): Pais?
public fun String?.toPaisPorNumeroEstatisticoOrNull(): Pais?
public fun String?.paisesDoDdi(): List<Pais>
public val Pais.gentilicoOrNull: String?
public val CodigoPaisInterpretado.paisOrNull: Pais?
```

As extensões delegam ao core. Em Kotlin, configurar a tabela com `EdicaoTabelaPaises.of` e chamar `interpretar` como em Java. As listas públicas expõem leitura, com a mesma proteção de mutabilidade do core.

## Compatibilidade e evolução

Os tipos são novos. As constantes iniciais seguem ordem alfa-2. Em edição posterior, manter constantes e ordinais existentes e acrescentar novos identificadores ao final. Para ordenar por alfa-2 entre edições, comparar explicitamente `getIsoAlfa2()`. A ordem alfabética da busca reversa de DDI segue essa chave. Preservar durante a versão principal a resolução de alfa-2, alfa-3 e número estatístico já publicados, inclusive depois de retirada ISO. A resolução identifica a entrada na edição publicada, com retiradas registradas na documentação da edição. A exigência de alteração major para remover um destino publicado abrange as consultas ISO e de número estatístico. Vínculos DDI seguem a edição do JAR e podem ser acrescidos ou retirados em minor com diferença documentada. O mesmo versionamento identifica a revisão independente de gentílicos. Novas constantes do enum são compatíveis no binário e podem exigir um novo caso em `switch` e `when` exaustivos ao recompilar. As tabelas de órgão são escolhidas explicitamente pelo consumidor.
