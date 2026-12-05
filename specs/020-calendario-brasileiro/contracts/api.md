# Contrato Java/Kotlin — Calendário brasileiro

## Java

Pacote `io.github.brasil4j.calendario`. `VigenciaData` é o valor civil fechado da Spec 022, no pacote `tempo`.

```java
// EdicaoCalendario
public static EdicaoCalendario nacionalFixo2003A2026();
public static EdicaoCalendario federal2026Original();
public static EdicaoCalendario federal2026ComAlteracaoOutubro();
public static EdicaoCalendario operacoesFinanceiras2026();
public static EdicaoCalendario of(PerfilCalendario perfil, String id, String fonte,
                                VigenciaData cobertura, Iterable<OcorrenciaCalendario> ocorrencias);
public PerfilCalendario getPerfil();
public String getId();
public String getFonte();
public VigenciaData getCobertura();

// OcorrenciaCalendario
public static OcorrenciaCalendario diaInteiro(LocalDate data, NaturezaDia natureza, String rotulo);
public static OcorrenciaCalendario expedienteParcial(LocalDate data, String rotulo,
                                                    LocalTime horaLimite, SentidoLimite sentido);
public LocalDate getData();
public NaturezaDia getNatureza();
public String getRotulo();
public Optional<LocalTime> getHoraLimite();
public Optional<SentidoLimite> getSentidoLimite();

// CalendarioBrasileiro
public static CalendarioBrasileiro de(EdicaoCalendario edicao);
public EdicaoCalendario getEdicao();
public Optional<ClassificacaoDia> classificar(LocalDate data);
public AjusteDiaUtil ajustar(LocalDate data, DirecaoAjuste direcao);
public AjusteDiaUtil ajustar(LocalDate data, DirecaoAjuste direcao, PoliticaDiaParcial politica);

// ClassificacaoDia
public LocalDate getData();
public DayOfWeek getDiaDaSemana();
public NaturezaDia getNatureza();
public EdicaoCalendario getEdicao();
public Optional<OcorrenciaCalendario> getOcorrencia();

// AjusteDiaUtil
public EstadoAjusteDiaUtil getEstado();
public Optional<LocalDate> getData();
```

### Vocabulário e construção

| Tipo | Valores planejados |
|---|---|
| `PerfilCalendario` | `NACIONAL_FIXO`, `ADMINISTRACAO_FEDERAL`, `OPERACOES_FINANCEIRAS` |
| `NaturezaDia` | `DIA_ORDINARIO`, `FIM_DE_SEMANA`, `FERIADO`, `PONTO_FACULTATIVO_INTEGRAL`, `PONTO_FACULTATIVO_PARCIAL`, `DIA_NAO_UTIL_FINANCEIRO` |
| `SentidoLimite` | `ATE`, `APOS` |
| `DirecaoAjuste` | `ANTERIOR`, `SEGUINTE` |
| `PoliticaDiaParcial` | `ELEGIVEL`, `INELEGIVEL`, `INDEFINIDA` |
| `EstadoAjusteDiaUtil` | `ENCONTRADO`, `FORA_DE_COBERTURA`, `POLITICA_PARCIAL_NECESSARIA` |

- `diaInteiro` aceita `FERIADO`, `PONTO_FACULTATIVO_INTEGRAL` e `DIA_NAO_UTIL_FINANCEIRO`. `expedienteParcial` exige hora civil e sentido juntos, com natureza parcial. O marco preserva a informação publicada, sem calcular horário de atendimento ou incorporar fuso.
- `EdicaoCalendario.of` recebe um recorte completo e inclusivo, mesmo quando a lista de ocorrências estiver vazia. Percorre o `Iterable` uma vez e copia os registros. Rejeita qualquer data duplicada, inclusive repetição idêntica, ou fora da cobertura. As naturezas permitidas são feriado no nacional fixo, feriado e ambos os pontos facultativos no federal, feriado e dia não útil financeiro no perfil financeiro.
- Metadados de origem e edição e rótulo da ocorrência são textos obrigatórios, com pelo menos um caractere que não seja branco ASCII (U+0020 ou U+0009–U+000D). O texto presente é preservado. Argumentos e elementos obrigatórios nulos lançam `NullPointerException`. Texto vazio ou só branco ASCII, cobertura aberta, duplicidade, data fora da cobertura e natureza incompatível lançam `IllegalArgumentException` com diagnóstico fixo. Resultados de consulta vazios são reservados às datas fora da cobertura.
- `EdicaoCalendario`, `OcorrenciaCalendario`, `ClassificacaoDia` e `AjusteDiaUtil` são valores imutáveis, com igualdade e hash pelos campos do modelo. A igualdade das ocorrências dentro da edição usa o mapa por data e independe da ordem fornecida.
- Em `of`, a edição e a fonte fornecidas são referências declaradas pelo consumidor. A janela é coberta por inteiro. Um dia ordinário no nacional fixo informa somente a ausência de feriado fixo nacional no recorte.
- As fábricas de referência selecionam snapshots explícitos. A edição financeira usa `FERIADO` para as nove datas nacionais fixas e `DIA_NAO_UTIL_FINANCEIRO` para Carnaval (dois dias), Corpus Christi e 03/04. `getFonte()` dessa edição retorna `Resolução CMN 4.880/2020, art. 6º. Calendário bancário Febraban 2026, 13/01/2026.` A ocorrência de 03/04 tem rótulo `Sexta-Feira da Paixão`. A fonte individual de cada regra consta da [tabela de proveniência](../research.md#vetores-completos-para-as-edições-iniciais).

| Entrada inválida isolada | Exceção | Diagnóstico |
|---|---|---|
| Argumento obrigatório ou elemento nulo | `NullPointerException` | Argumento obrigatório do calendário. |
| ID, fonte ou rótulo em branco ASCII | `IllegalArgumentException` | Texto obrigatório do calendário. |
| Cobertura com fim aberto | `IllegalArgumentException` | Cobertura de calendário deve ter fim finito. |
| Ocorrência fora da janela | `IllegalArgumentException` | Ocorrência fora da cobertura. |
| Data repetida | `IllegalArgumentException` | Mais de uma ocorrência na data. |
| Ocorrência incompatível com perfil | `IllegalArgumentException` | Natureza incompatível com o perfil. |
| Natureza imprópria em `diaInteiro` | `IllegalArgumentException` | Natureza incompatível com ocorrência de dia inteiro. |

### Consultas e ajustes

1. `classificar` devolve ausência fora da cobertura. Dentro da janela devolve a ocorrência datada, quando houver. Nos demais dias devolve `FIM_DE_SEMANA` para sábado e domingo e `DIA_ORDINARIO` de segunda a sexta. A classificação sempre guarda a edição consultada e o próprio dia da semana, inclusive quando uma ocorrência coincide com fim de semana.
2. Após validar argumentos obrigatórios, `ajustar` começa na data-base e usa apenas a edição selecionada. Base fora da cobertura devolve `FORA_DE_COBERTURA` de imediato. Dia ordinário elegível devolve a própria data, em qualquer direção.
3. Sábados, domingos, feriados, facultativos integrais e dias não úteis financeiros são rejeitados para ajuste. Em dia de semana com expediente parcial, `ELEGIVEL` devolve esse dia, `INELEGIVEL` continua a busca e `INDEFINIDA` interrompe com `POLITICA_PARCIAL_NECESSARIA`. A sobrecarga com dois argumentos usa `INDEFINIDA`.
4. A busca usa a direção explícita. Antes de avançar, verifica a borda na direção escolhida. Atravessar a borda devolve `FORA_DE_COBERTURA` sem somar ou subtrair no extremo de `LocalDate`. Somente `ENCONTRADO` contém uma data.

## Kotlin

Pacote `io.github.brasil4j.kotlin.calendario`, fachada `CalendariosKt`. As fábricas e tipos são os do Java.

```kotlin
public fun CalendarioBrasileiro.classificarOuNulo(data: LocalDate): ClassificacaoDia?
public fun CalendarioBrasileiro.ajustarDiaUtil(
    data: LocalDate,
    direcao: DirecaoAjuste,
    politicaParcial: PoliticaDiaParcial = PoliticaDiaParcial.INDEFINIDA
): AjusteDiaUtil
```

O adaptador converte o `Optional` de classificação em nulabilidade e delega o ajuste e seus estados ao núcleo. A assinatura Kotlin e seu parâmetro padrão integram a API da fachada. Futuras variantes usam novos métodos ou sobrecargas de assinatura distinta, sem `@JvmOverloads` nesta extensão. JARs e exemplos demonstram os mesmos resultados em JDK 8 e 21.
