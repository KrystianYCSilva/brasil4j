# Implementation Plan — Vigência e histórico de revisões

**Branch** `feature/022-vigencias` · **Revisão** 2026-12-05 · **Spec** [spec.md](spec.md)

## Summary

A 022 oferece períodos inclusivos por dia e competência, leitura em uma revisão explícita e correções retroativas com origem. O recorte do eSocial usa duas ocorrências adjacentes de rubrica, conversão de competência da 017 e uma correção sintética para mostrar as duas leituras. Um segundo exemplo separa validade declarada de aceitação documental.

O desenho aplica [PRD](../../docs/planejamento/v0.4.0/prd.md), [AD-1 e AD-2](../../docs/planejamento/v0.4.0/arquitetura.md) e [mapa](../../docs/planejamento/v0.4.0/mapa-integracao.md). A 017 já formalizou `tempo` em II.3/AR-10. A 022 depende da 017 funcional para a conversão inteira na entrada. A 020 usa apenas `VigenciaData` e suas fronteiras, inclusive fim finito em `LocalDate.MAX`. As Specs 023, 024, 028 e 029 aplicam os mesmos tipos temporais conforme a forma de validade de cada documento.

## Technical Context

| Área | Decisão |
| --- | --- |
| Plataforma e runtime | Core Java 8 com `java.time` e coleções JDK. Kotlin delega ao core, com stdlib, API explícita e JVM 1.8. |
| Testes | JUnit 5, Surefire, Failsafe, ArchUnit, JaCoCo ≥90% linhas e ≥85% ramos em core e Kotlin, PIT 90% no JDK 21, DocLint e Dokka. |
| Consumo | Java/Kotlin pelos JARs em JDK 8 e 21, bytecode 52 para core e adaptador. Exemplos reprodutíveis sem rede nem relógio. |
| Compatibilidade | Mudança aditiva frente à `v0.3.0` final em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`. Para regressão temporal, caracterizar a conversão da 017 no SHA de `develop` registrado em T001, após sua implementação. A v0.3.0 antecede essa API. |

## Constitution Check

- [x] **I.1–I.3, II.1–II.3.** Comportamento especificado antes da implementação. Sem aresta de saída de `tempo` para contextos. Regras de aceitação vêm do consumidor.
- [x] **III.1–III.3.** RED pequeno no último GREEN pertinente, sem protótipo. Casos de fronteira testados pelos JARs nas duas linguagens.
- [x] **IV.1–IV.6.** Conferência por JVM e comparação com a tag final, conforme [quickstart](quickstart.md).
- [x] **V.2–V.6.** Autoridade, edição e alcance na [pesquisa](research.md). As políticas de precedência e revisão são da biblioteca. Diagnósticos omitem referências do consumidor.
- [x] **VII.1–VII.3.** Worktree própria, integração futura por PR para `develop`.

### Design Quality Gate

- [x] **VI.1–VI.4.** Fábricas por unidade e composição com mecanismo interno comum. Cada operação preserva uma fonte de verdade para inclusão, recorte e precedência.
- [x] **VI.5–VI.6.** API pública tipada e aditiva. O Kotlin conserva os tipos Java.
- [x] **VI.7–VI.8.** A fronteira AR-10 e a matriz requisito–teste são verificáveis. Casos pequenos com oráculo independente e casos extremos.
- [x] **VI.9.** O Claude aprovou o desenho e as tarefas na segunda rodada. A revisão do futuro diff de implementação pertence a T021.

## Design Decisions

| Tema | Decisão | Alternativa avaliada | Gate |
| --- | --- | --- | --- |
| Períodos civis | Tipos distintos para `LocalDate` e `YearMonth`, com fábricas nomeadas. A composição interna compartilha a política de limite e o cálculo de sucessor/antecessor quando houver espaço representável. | Uma interface pública de intervalo genérico ampliaria a API e aceitaria semânticas fora das duas unidades civis. | II.3, VI.2–VI.5 |
| Fim sem termo | Separar ausência de fim do maior valor finito em igualdade, ordenação e projeções. Testar extremidades antes de chamar `plus` ou `minus`. | Usar o máximo como sentinela perderia a distinção exigida pela 020 e poderia estourar ao calcular sucessor. | VI.5, VI.8 |
| Histórico | Fábricas fixam `R` e `P`. Uma cadeia interna de revisões imutáveis compartilha os nós anteriores. Cada mudança guarda só o snapshot estrutural resultante e a sua origem. A identidade de ocorrência usa a revisão que a criou. O payload acompanha a referência fornecida. Histórico e resultados usam igualdade de objeto. A paridade de consumidores usa os campos do contrato. | Um registro global por chave, UUID ou relógio criaria estado externo sem demanda. Duplicar o histórico por granularidade repetiria as regras. | II.2, VI.1–VI.4 |
| Custo de revisão | Compartilhar revisões e ocorrências intactas. A leitura de uma revisão antiga pode percorrer a distância até ela. Cada nova revisão materializa sua lista imutável de ocorrências. Consultar precedência na referência pode varrer essa lista. | Índices persistentes e cache global aumentariam o custo do primeiro incremento. Escalas maiores devem ser medidas com uso real. | VI.1–VI.2, VI.8 |
| Sequência efetiva | Varrer fronteiras ordenadas de início e de saída imediatamente após fim finito. Aplicar saídas e entradas da mesma posição antes de escolher o vencedor. Fim finito máximo e fim sem termo não criam sucessor fora da faixa. O trecho final segue o fim do vencedor. Ordenar prioridades com comparação inteira, sem subtração. Consolidar somente trechos adjacentes com a mesma `revisaoDeOrigem` na linhagem consultada. | Percorrer todos os dias ou competências tornaria os extremos inviáveis. Renovar a identidade em cada recorte perderia proveniência. | VI.1–VI.2, VI.8 |
| Validade documental | Compor no exemplo presença ou ausência de `VigenciaData` com histórico separado de aceitação. Data, revisão e edição vêm da aplicação. | Um cadastro de legislações ou uma categoria global de credencial entraria no domínio das specs consumidoras. | II.2–II.3, V.5–V.6 |
| Fronteira da 017 | Converter via `Competencia.parseInteiro(int)` e `Int.toCompetenciaOrNull()` na entrada do exemplo. O domínio aceita toda a faixa de `java.time`. | Uma segunda interpretação de AAAAMM repetiria as mesmas regras e confundiria a faixa do perfil de arquivo com a do tipo. | VI.2, AR-10 |

### Estratégia de verificação

| Rastreio | Prova planejada |
| --- | --- |
| FR-001/002, SC-001 | A mesma matriz nas duas unidades. Valores únicos, inversão, interseção vazia ou pontual, recorte em 0/1/2 partes, inclusividade, adjacência, finito máximo e sem termo, igualdade e ordem, bissexto e virada de ano. |
| FR-003/004/006, SC-002/004/005 | Revisão zero, inválida e corrente, prioridade extrema e empate de limites, lacuna, snapshots imutáveis. Verificar seleção e sequência efetiva contra um oráculo pontual em janela pequena e uma lista esperada em janela que vai de mínimo a máximo. |
| FR-003/005/006, SC-003/004 | Substituição com várias ocorrências e lacuna, retirada com revelação ou lacuna, origem da retirada, preservação de laterais, identidade de sobras e revisão anterior. Falhas deixam o receptor igual. Provar isolamento de ramificações e numeração por linhagem. |
| FR-007/008, SC-005/006 | Converter AAAAMM pela 017, demonstrar a mesma competência em duas revisões, provar três estados da validade declarada e consulta separada de aceitação. Mesmos vetores com Java e Kotlin, inclusive nos JARs. |

Para testar a meta de custo de fronteiras, a prova principal combina revisão de algoritmo e casos de intervalo praticamente impossível de enumerar em ambas as unidades. Oráculo por ponto fica restrito ao recorte pequeno de teste. Cobrir eventos simultâneos, saída em máximo e identidade de ocorrências distintas com dados iguais.

AD-1 prevê o histórico como responsabilidade compartilhada de `tempo`. T018 atualiza a linha do pacote para incluir períodos e histórico, mantendo AR-10 e verificando ausência de arestas de saída para contextos. Cada consumidor posterior declara sua dependência na própria spec e na tabela. Linhagem local, prioridade `int` e identidade de origem são decisões deste plano.

## Project Structure

- Core Java em `brasil4j-core/src/main/java/io/github/brasil4j/tempo`. Os tipos de apoio ficam internos ao pacote ou à classe, sem alterar a fronteira da 017.
- Adaptador `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/tempo/Vigencias.kt`.
- Testes e JarITs nos pacotes correspondentes aos dois módulos. Exemplos de competência e carteira em `brasil4j-exemplos`.
- A [API](contracts/api.md) define assinaturas e falhas. O [modelo](data-model.md) vincula campos às tarefas.

## Complexity Tracking

O mecanismo interno comum evita repetir o tratamento de fronteiras e revisões. Cada passagem para sequência efetiva processa até duas fronteiras por ocorrência e mantém prioridades ativas, com custo de ordenação O(n log n) e espaço O(n) para n registros da revisão. A falta de sucessor do maior valor é um caso explícito da varredura. A operação interna testável `proximaRevisao(long)` verifica o incremento e traduz o esgotamento para a exceção do contrato, sem fábrica pública artificial. Localizar uma revisão antiga custa O(r) no pior caso para r revisões. As listas imutáveis retêm O(soma dos registros por revisão), até O(r × n) se n for o máximo de registros por snapshot, com objetos intactos e revisões anteriores compartilhados. T001 condiciona o início de implementação à 017 funcional em `develop`.
