# Contrato Java e Kotlin — Vigência e histórico de revisões

## Períodos em Java

Pacote `io.github.brasil4j.tempo`. `VigenciaData` e `VigenciaCompetencia` são classes finais. Cada classe implementa `Comparable` do próprio tipo.

| Operação | `VigenciaData` | `VigenciaCompetencia` |
| --- | --- | --- |
| Fábrica fechada | `static VigenciaData fechada(LocalDate inicio, LocalDate fim)` | `static VigenciaCompetencia fechada(YearMonth inicio, YearMonth fim)` |
| Fábrica sem termo | `static VigenciaData semFim(LocalDate inicio)` | `static VigenciaCompetencia semFim(YearMonth inicio)` |
| Limites | `LocalDate getInicio()`, `Optional<LocalDate> getFim()` | `YearMonth getInicio()`, `Optional<YearMonth> getFim()` |
| Pertencimento | `boolean contem(LocalDate referencia)` | `boolean contem(YearMonth referencia)` |
| Interseção | `Optional<VigenciaData> intersecao(VigenciaData outro)` | `Optional<VigenciaCompetencia> intersecao(VigenciaCompetencia outro)` |
| Subtração | `List<VigenciaData> subtrair(VigenciaData recorte)` | `List<VigenciaCompetencia> subtrair(VigenciaCompetencia recorte)` |

As operações usam limites inclusivos na unidade do tipo. Início e fim iguais representam um dia ou mês. `getFim()` vazio representa fim expressamente sem termo. Fim finito em `LocalDate.MAX` ou dezembro do maior ano de `YearMonth` continua presente e vem antes do fim sem termo no empate de início. Igualdade e hash usam tipo e limites, distinguindo essas duas formas. Interseção sem pontos retornará vazio. A subtração devolve lista imutável cronológica de zero, um ou dois períodos, sem criar referência anterior ao mínimo ou posterior ao máximo representável. Na interseção, o fim finito é anterior ao sem termo, inclusive no empate de pontos em máximo. Em particular, `semFim(a).intersecao(fechada(a, maximo))` retorna `fechada(a, maximo)`. Subtrair `fechada(x, maximo)` de `semFim(a)` resulta em vazio se `x <= a`, ou apenas na lateral finita `[a, antecessor(x)]` se `x > a`. Quando existe uma lateral direita, ela conserva a forma do fim original. Esta regra vale para os dois tipos de período.

Início, fim de `fechada`, referência e demais argumentos de período são obrigatórios. Nulo causa `NullPointerException`. Fim anterior ao início causa `IllegalArgumentException`. As mensagens constam na tabela deste contrato. Janeiro de ano inferior a 1000 pode existir como `YearMonth`; a apresentação inteira fica restrita ao perfil da 017. Java usa `Competencia.parseInteiro(int)` e Kotlin usa `Int.toCompetenciaOrNull()`; uma entrada rejeitada interrompe a montagem ou consulta do exemplo antes de chamar o núcleo.

## Histórico em Java

```java
public final class HistoricoVigencias<R, P, T> {
    public static <T> HistoricoVigencias<LocalDate, VigenciaData, T> porData(String chave);
    public static <T> HistoricoVigencias<YearMonth, VigenciaCompetencia, T> porCompetencia(String chave);
    public String getChave();
    public long getRevisaoAtual();
    public Optional<String> origemDaRevisao(long revisao);
    public HistoricoVigencias<R, P, T> incluir(P periodo, int prioridade, T valor, String origem);
    public HistoricoVigencias<R, P, T> substituir(P periodo, int prioridade, T valor, String origem);
    public HistoricoVigencias<R, P, T> retirar(P periodo, int prioridade, String origem);
    public Optional<OcorrenciaVigencia<P, T>> selecionar(R referencia, long revisao);
    public List<OcorrenciaVigencia<P, T>> listarOcorrencias(long revisao);
    public List<TrechoEfetivo<P, T>> listarEfetivas(long revisao);
}
```

As duas fábricas são públicas e fixam a combinação de unidade e período; o construtor é privado. Chave, origem e valor são obrigatórios. Chave e origem são referências textuais opacas, rejeitam a cadeia vazia após `String.trim()` e são preservadas literalmente. Prioridade usa toda a faixa de `int`, com maior número primeiro no desempate de período. `T` é conservado por referência e o consumidor fornece um valor imutável para reproduzir o conteúdo.

- Revisão 0 tem origem ausente e listas vazias. Todas as leituras exigem revisão existente no objeto receptor; número negativo ou futuro causa `IllegalArgumentException`. Apenas a falta de ocorrência numa revisão existente resulta em ausência de seleção.
- Uma mudança aceita retorna outro histórico com as revisões anteriores consultáveis e a próxima revisão `long`. Cada alteração parte da revisão corrente do receptor. Duas alterações no mesmo receptor formam históricos independentes e podem produzir o mesmo número local. A aplicação escolhe a linhagem corrente por chave. Esgotar `Long.MAX_VALUE` causa `IllegalStateException`, sem nova revisão.
- Inclusão em conflito com a mesma prioridade e correção sem interseção na prioridade indicada causam `IllegalArgumentException`. Inclusão em outra prioridade pode coexistir. Substituição recorta a prioridade indicada, mantém as laterais com a mesma proveniência e cria uma ocorrência para todo o trecho pedido. Retirada recorta a prioridade indicada e registra a origem da mudança. Recorte até o máximo sobre ocorrência sem termo deixa somente a lateral anterior, quando existe. Valores, origens e períodos de outras prioridades são preservados. Em incluir e substituir, o mesmo argumento `origem` alimenta a nova ocorrência e a nova revisão. Em retirar, ele alimenta a revisão e as sobras conservam a origem anterior.
- `OcorrenciaVigencia<P,T>` é final, com `P getPeriodo()`, `int getPrioridade()`, `T getValor()`, `String getOrigem()` e `long getRevisaoDeOrigem()`. O identificador dentro da linhagem é a revisão de criação da ocorrência. Sobras mantêm esse identificador; uma nova ocorrência recebe o número da revisão que a criou, mesmo que valor e origem coincidam. O período da ocorrência é o registro armazenado na revisão selecionada, inclusive um recorte anterior.
- `TrechoEfetivo<P,T>` é final, com `P getPeriodo()` e `OcorrenciaVigencia<P,T> getOcorrencia()`. Seu período é o da vitória, que pode ser menor que o período da ocorrência. `selecionar` retorna a ocorrência armazenada vencedora. `listarEfetivas` omite lacunas e consolida somente trechos adjacentes com a mesma `revisaoDeOrigem` na linhagem consultada.
- As listas são snapshots imutáveis. A ordem registrada usa início crescente, fim finito crescente, fim sem termo por último no empate de início e prioridade decrescente no empate de período. Os trechos efetivos vêm em ordem cronológica. A API preserva as formas finita e sem termo até no fim máximo.
- Histórico, ocorrência e trecho efetivo têm igualdade e hash de identidade de objeto. Para reproduzir resultados entre linguagens ou construções independentes, comparar período, revisão de origem, prioridade, valor e origem pelos getters. A identidade de domínio para consolidação é a revisão de origem dentro da linhagem. O `toString()` desses três tipos usa marcadores fixos `[histórico de vigências]`, `[ocorrência de vigência]` e `[trecho efetivo]`. A leitura de chave, origem e payload ocorre pelos métodos explícitos.

| Rejeição nativa | Tipo de exceção | Mensagem Java |
| --- | --- | --- |
| Argumento obrigatório nulo | `NullPointerException` | `Argumento obrigatório.` |
| Fim anterior ao início | `IllegalArgumentException` | `Fim anterior ao início.` |
| Chave ou origem vazia após `String.trim()` | `IllegalArgumentException` | `Referência obrigatória.` |
| Inclusão sobreposta na mesma prioridade | `IllegalArgumentException` | `Vigência sobreposta na prioridade.` |
| Substituição ou retirada sem interseção na prioridade informada | `IllegalArgumentException` | `Nenhuma ocorrência atingida na prioridade.` |
| Revisão inexistente | `IllegalArgumentException` | `Revisão inexistente.` |
| Número da revisão esgotado | `IllegalStateException` | `Limite de revisões atingido.` |

O teste de branco usa o resultado de `String.trim()`, incluindo caracteres até U+0020 nas bordas. Um NBSP (U+00A0) é aceito, e valores com conteúdo mantêm todos os caracteres originais.

## Kotlin

Pacote `io.github.brasil4j.kotlin.tempo`, fachada `VigenciasKt`. Assinaturas retornam os tipos Java; `R`, `P` e `T` têm limites não anuláveis. As fábricas de histórico Java também são consumíveis diretamente no Kotlin.

```kotlin
public typealias VigenciaData = io.github.brasil4j.tempo.VigenciaData
public typealias VigenciaCompetencia = io.github.brasil4j.tempo.VigenciaCompetencia
public typealias HistoricoVigencias<R, P, T> = io.github.brasil4j.tempo.HistoricoVigencias<R, P, T>
public typealias OcorrenciaVigencia<P, T> = io.github.brasil4j.tempo.OcorrenciaVigencia<P, T>
public typealias TrechoEfetivo<P, T> = io.github.brasil4j.tempo.TrechoEfetivo<P, T>

public fun vigenciaData(inicio: LocalDate, fim: LocalDate?): VigenciaData
public fun vigenciaCompetencia(inicio: YearMonth, fim: YearMonth?): VigenciaCompetencia
public fun VigenciaData.fimOuNulo(): LocalDate?
public fun VigenciaCompetencia.fimOuNulo(): YearMonth?
public fun VigenciaData.intersecaoOuNulo(outro: VigenciaData): VigenciaData?
public fun VigenciaCompetencia.intersecaoOuNulo(outro: VigenciaCompetencia): VigenciaCompetencia?
public fun <R : Any, P : Any, T : Any> HistoricoVigencias<R, P, T>.origemDaRevisaoOuNulo(revisao: Long): String?
public fun <R : Any, P : Any, T : Any> HistoricoVigencias<R, P, T>.selecionarOuNulo(
    referencia: R,
    revisao: Long
): OcorrenciaVigencia<P, T>?
```

O argumento de fim é explícito. Nulo nele significa sem termo. Lacuna, fim ausente, interseção vazia e origem em revisão zero retornam nulo na extensão correspondente. Revisão inexistente conserva o erro da API Java. As extensões delegam todo o comportamento ao core.

## Validade documental

Os exemplos compõem `Optional<VigenciaData>` em Java ou `VigenciaData?` em Kotlin com um histórico independente de aceitação. Ausência do período declarado é informação desconhecida. Presença de `semFim` é declaração com início conhecido. No exemplo, a aplicação escolhe a edição por uma chave opaca que combina modelo e edição, como `modelo-A/edicao-E1`. Dentro desse histórico, a consulta recebe data e revisão explícitas. A demonstração usa transição sintética. As futuras credenciais definem quais formas declaradas cada documento admite.
