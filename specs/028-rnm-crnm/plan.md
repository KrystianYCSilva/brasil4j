# Implementation Plan — RNM e CRNM

**Branch** `feature/028-rnm-crnm` · **Spec** [spec.md](spec.md)

**Etapa** Design Quality Gate aprovado pelo Claude. O [relatório](analysis.md) registra o parecer e a análise de consistência.

## Summary

Interpretar o RNM no perfil compacto ou impresso e compor a CRNM com o período que a fonte declara. O exemplo institucional mantém RNE, DPRNM e outros rótulos na origem. [Pesquisa](research.md)

## Technical Context

| Área | Decisão |
|---|---|
| JVM | Core Java 8 e Kotlin com API explícita, JVM 1.8 e bytecode 52. |
| Runtime | Core depende do JDK. Adaptador depende do core e da Kotlin stdlib. |
| Testes | JUnit 5, Surefire, Failsafe, JaCoCo, PIT, ArchUnit, japicmp, DocLint e Dokka. |
| Consumo | Java e Kotlin pelos JARs em JDK 8 e 21, com exemplos sintéticos. |
| Pré-requisito | Implementação da [Spec 022](../022-vigencias/spec.md) com `io.github.brasil4j.tempo.VigenciaData` em `develop` antes de iniciar a implementação da 028. A documentação da 022 já define a API. |

## Constitution Check

- **I.1–I.3, II.1–II.3** · Identificadores e credenciais são valores imutáveis. Política, autenticidade, residência, elegibilidade e proveniência da linha de importação ficam com o consumidor.
- **III.1–III.3, VI.8** · RED/GREEN por invariante, sem protótipos no checkout. Reutilizar `DocumentParserContractTest<Rnm>`. Consumidores Java/Kotlin usam JARs verificáveis.
- **IV.1–IV.6, VI.5–VI.6** · Superfície aditiva em core e Kotlin. Comparar compatibilidade binária, de fonte e comportamental contra v0.3.0 e reconfirmar a release estável no gate.
- **V.2–V.6, VI.3** · Autoridade, localizador e alcance na pesquisa e, na implementação, em `docs/fontes.md`. Proteger número e datas em diagnósticos.
- **VI.7, VI.9, VII.1–VII.4** · Aprovar a fronteira de pacote, verificar ArchUnit e colher parecer independente. Gitflow em worktree própria.

### Design Quality Gate

| Regra | Aplicação |
|---|---|
| VI.1–VI.2 | `Rnm` estende `AbstractDocument` com único estado e reutiliza `DocumentMask.of("A999999-X")`. Os slots do contrato de máscara são `A` para `[A-Z]`, `9` para `[0-9]` e `X` para `[A-Z0-9]`. A conferência da string inteira precede a remoção do hífen. |
| VI.3–VI.4 | A fábrica nomeada seleciona o perfil invariável. O Decorator aplica critérios da integração depois da estrutura, sem acoplar o parser a um cadastro. A herança de validadores por acervo e uma Strategy local de DV ficam fora do desenho. `DocumentFormatter.canonical()` e `masked()` oferecem composição. `Crnm` compõe `Rnm` e `VigenciaData` com fábricas que distinguem ausência e declaração presente. |
| VI.5–VI.6 | O core oferece o valor e o opcional. Kotlin usa datas e resultados anuláveis na fronteira e delega ao núcleo. Nenhuma regra de validação é duplicada no adaptador. |
| VI.7 | Em Java, autorizar JDK, pacote próprio, raiz exata de identidade e máscara. Somente `Crnm` pode usar a classe exata `VigenciaData`. O restante de `tempo`, outros contextos e dependências de retorno ficam fora. No adaptador, restringir o uso de `VigenciaData` a `CrnmsKt`. Registrar a aresta em `.context/patterns/architecture.md` antes de introduzi-la e testar isolamento conforme II.3 e AR-10. |
| VI.8–VI.9 | Exercitar os três estados de validade, inclusive dia único e fim máximo finito, os limites do alfabeto e a paridade Java/Kotlin. Submeter desenho e tarefas ao Claude. |

## Design Decisions

- **US1 · Forma estrutural.** A configuração de máscara compartilha a mesma gramática para entrada e saída. A aplicação escolhe a interpretação pelo tipo declarado. Um cálculo de DV próprio, uma limpeza permissiva e uma interface pública genérica de normalização ampliariam o recorte ou atribuiriam regras não demonstradas às fontes.
- **US2 · Validade declarada.** Compor `VigenciaData` é suficiente. Duplicar intervalo na credencial ou inferir validade pela residência perderia a distinção entre o dado declarado e a política de aceitação. O exemplo decide a presença e o tipo de declaração antes de montar o período. Um fim ausente em entrada parcial não chega a `vigenciaData(inicio, fim)` nem vira uma CRNM sem período. Um `Crnm` não é um `Document` separado com novo canônico.
- **US3 · Rótulo de origem.** Guardar a linha de RNE no módulo de exemplos. Um alias `Rne = Rnm` ou a classificação pela máscara descartariam a proveniência. DPRNM, tipo desconhecido e tipo não fornecido seguem para a aplicação preservando o literal. A apresentação da linha de exemplo é oculta e o tratamento de datas textuais usa diagnóstico genérico sem incluir causa com entrada.

## Project Structure

### Documentação

Artefatos em `specs/028-rnm-crnm/`. Na implementação, atualizar `docs/fontes.md`, `.context/patterns/architecture.md`, `docs/arquitetura.md` e `CHANGELOG.md`.

### Código e testes previstos

- Java · `brasil4j-core/src/main/java/io/github/brasil4j/identidade/rnm/{Rnm,Crnm}.java`.
- Kotlin · `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/rnm/{Rnms,Crnms}.kt`.
- JARs · `RnmCrnmJarIT.java` em `brasil4j-core` e `RnmCrnmKotlinJarIT.kt` em `brasil4j-kotlin` verificam o contrato dos tipos. Os testes de origem ficam em `MigracaoJavaJarIT` e `MigracaoKotlinJarIT` sob Failsafe em `brasil4j-exemplos`, usando os mesmos recursos. Ativar o Failsafe de exemplos na fase de preparação (T004). Verificar as duas fronteiras com ArchUnit no core e no adaptador, com dependência de teste no adaptador quando necessária.
- Compatibilidade · `scripts/check-api-compatibility.py` e dois consumidores identificados no [quickstart](quickstart.md).

## Complexity Tracking

A nova dependência aponta para o bloco compartilhado `tempo` e fica limitada à vigência declarada da credencial. O parser de RNM e o núcleo temporal permanecem independentes. A versão da 028 depende da entrega da 022.
