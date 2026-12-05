# Feature Specification: Spec 022 — Vigência e histórico de revisões

**Feature Branch**: `feature/022-vigencias`
**Created**: 2026-11-28
**Status**: Documentação aprovada · implementação condicionada à 017
**Input**: Representar vigência por data e competência, consultar o histórico e preservar revisões ao recortar, substituir ou retirar ocorrências retroativamente.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Delimitar uma vigência (Priority: P1)

Quem confere períodos de apuração ou a validade declarada de um documento precisa representar início certo e fim inclusivo ou sem termo.

**Why this priority**: Os dados de origem têm granularidades distintas e o limite muda o resultado da conferência.

**Independent Test**: Consultar um período civil de um dia e outro de duas competências na virada de ano.

**Acceptance Scenarios**

1. **Dado** uma vigência de data restrita a 29/02/2024, **quando** consultar o próprio dia e as duas datas vizinhas, **então** somente 29/02 deve pertencer à vigência.
2. **Dado** uma vigência de competência de dezembro de 2024 a janeiro de 2025, **quando** consultar 202412 e 202501 após a conversão da Spec 017, **então** as duas competências devem pertencer à vigência.
3. **Dada** uma vigência aberta iniciada em janeiro de 2025 e um período fechado com o mesmo início, **quando** ordenados, **então** o fechado deve vir antes do aberto.
4. **Dados** um período que cobre janeiro a março e um recorte apenas de fevereiro, **quando** feita a interseção e a subtração em competência, **então** a interseção é fevereiro e a diferença são janeiro e março. O mesmo comportamento se aplica aos dias 1 a 3 de um mês quando o dia 2 for recortado.

---

### User Story 2 - Resolver a ocorrência efetiva (Priority: P2)

Quem usa tabelas ou políticas que mudam ao longo do tempo quer consultar uma referência numa revisão conhecida e saber qual ocorrência se aplica.

**Why this priority**: Isso permite aplicar uma regra geral e uma exceção explícita, com resultado estável para o mesmo conjunto de dados.

**Independent Test**: Criar um histórico de uma chave sintética com regra geral, exceção e lacuna. Repetir a consulta em revisões diferentes.

**Acceptance Scenarios**

1. **Dado** uma regra geral de janeiro a abril e uma exceção de prioridade maior apenas em março, **quando** consultar março, **então** a exceção deve vencer e indicar sua origem.
2. **Dado** dois períodos da mesma prioridade que compartilham a competência de abril, **quando** tentar incluir o segundo, **então** a operação deve ser rejeitada e a revisão deve permanecer a mesma.
3. **Dada** a regra geral de janeiro a abril e a exceção de março, **quando** listada a sequência efetiva, **então** a regra geral deve cobrir janeiro a fevereiro e abril, com a exceção em março e ausência em maio.
4. **Dados** dois registros com início e fim idênticos em prioridades diferentes, **quando** listadas as ocorrências registradas, **então** a maior prioridade vem primeiro.

---

### User Story 3 - Corrigir um período retroativamente (Priority: P3)

Quem encontra erro num arquivo já conferido quer substituir ou retirar apenas o trecho atingido e reproduzir a conclusão anterior pela revisão correspondente.

**Why this priority**: Correções precisam de proveniência e as laterais do período podem continuar válidas.

**Independent Test**: Substituir março de um período aberto numa nova revisão. Conferir o mês corrigido, os vizinhos e a revisão original.

**Acceptance Scenarios**

1. **Dado** uma regra de prioridade zero desde janeiro de 2025 na revisão 1, **quando** substituir março na mesma prioridade com origem diferente, **então** a revisão 2 deve devolver a correção em março, preservar fevereiro e abril e conservar a resposta original na revisão 1.
2. **Dadas** uma regra geral de origem A e uma exceção de maior prioridade de origem B para março, **quando** a exceção é retirada com origem C, **então** a ocorrência vigente de março volta a apontar A e a nova revisão registra C.
3. **Dada** uma faixa que só intersecta registros de outras prioridades, **quando** solicitada a alteração na prioridade escolhida, **então** a operação deve ser rejeitada sem nova revisão.
4. **Dado** o único registro vigente para março, **quando** ele é retirado, **então** a consulta mensal na nova revisão retorna ausência e a consulta à revisão recupera a origem da retirada.
5. **Dados** janeiro a fevereiro e abril a maio na mesma prioridade, com lacuna em março, **quando** substituído o período de fevereiro a abril nessa prioridade, **então** a substituição cobre também março e os registros de janeiro e maio conservam suas origens.

---

### User Story 4 - Conferir validade declarada e aceitação em separado (Priority: P4)

Quem importa uma carteira quer preservar os dados da via e consultar uma regra de aceitação do modelo com uma data de referência própria.

**Why this priority**: A vigência registrada na carteira pode ser distinta do período de aceitação definido pelo consumidor.

**Independent Test**: Comparar um registro com início conhecido e fim declarado sem termo com outro que não traz informação de validade. Consultar a aceitação por uma regra de exemplo.

**Acceptance Scenarios**

1. **Dados** um período declarado sem termo e outro registro cuja vigência não foi informada, **quando** consultada a validade declarada, **então** o primeiro preserva o início sem fim e o segundo indica ausência de informação.
2. **Dada** uma validade declarada finita, **quando** consultada, **então** são preservados o início e o fim informados.
3. **Dada** a regra de aceitação de exemplo que encerra em 31/12/2025, **quando** consultadas as datas 31/12/2025 e 01/01/2026, **então** o resultado de aceitação muda e a validade declarada continua intacta.

---

### Edge Cases

- Início obrigatório. Fim finito aceita igualdade com início e rejeita inversão. Fim sem termo preserva o início conhecido e permanece distinto de um fim finito mesmo no maior valor representável.
- Datas e competências são usadas em históricos distintos. Uma referência inválida em AAAAMM é rejeitada antes da consulta.
- Uma interseção pode ser vazia, de um único dia ou mês, ou ter fim sem termo. A diferença de períodos pode produzir zero, um ou dois recortes ordenados. No limite representável, nenhum sucessor ou antecessor inexistente é criado.
- A adjacência entre períodos de mesma prioridade é aceita. Compartilhar um limite inclusivo constitui sobreposição. As lacunas retornam ausência.
- Os recortes preservam a identidade, o valor e a origem da ocorrência inicial. Consolidar apenas trechos consecutivos da mesma ocorrência vencedora. Inserções distintas continuam distinguíveis mesmo com valor e origem iguais.
- A revisão inicial é vazia e não tem origem de alteração. Revisões inexistentes são rejeitadas. Dentro do histórico de uma chave, a revisão corrente é a base de qualquer mudança. Revisões anteriores são consultadas como registros imutáveis.

## Clarifications

### Sessão 2026-12-05

- As duas granularidades preservam fim finito máximo e fim sem termo como informações distintas. Nenhuma operação cria dia ou mês fora da faixa representável. Na interseção de sem termo com fim máximo finito, o fim resultante é finito. Recortar até o máximo consome o trecho atingido sem produzir uma sobra além do máximo.
- As sobras de uma correção carregam a identidade da ocorrência criada originalmente e a sua origem. A revisão guarda a origem da mudança em separado da origem dos registros remanescentes. Inclusão e substituição registram a origem fornecida também na nova ocorrência. Retirada registra uma origem de revisão mesmo sem vencedor.
- Cada mudança parte de uma cópia corrente, sem modificar seus snapshots. Alterações independentes sobre o mesmo receptor podem receber o mesmo número em linhagens diferentes. A aplicação seleciona a sequência corrente para a chave.
- A referência de ocorrência e o trecho efetivo são distintos. A consulta por ponto devolve a ocorrência registrada que venceu. A sequência efetiva devolve os recortes efetivos em ordem cronológica.
- Validade declarada e aceitação são compostas no exemplo. A biblioteca representa períodos e revisões, e a aplicação escolhe a regra e a edição por data explícita.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Representar períodos civis e mensais separadamente, com início obrigatório e inclusivo e fim inclusivo opcional. Oferecer pertencimento, interseção e subtração.
- **FR-002** Ordenar por início, depois por fim, com fim sem termo por último no empate de início.
- **FR-003** Manter revisões imutáveis em sequência para cada chave definida pelo consumidor. A revisão zero é vazia. Toda alteração aceita parte da revisão corrente, incrementa a sequência e registra uma origem consultável pelo número da nova revisão, inclusive quando a retirada produz lacuna.
- **FR-004** Rejeitar sobreposição em uma mesma prioridade durante a inclusão. Aceitar sobreposição entre prioridades distintas, resolvendo pela maior prioridade informada.
- **FR-005** Substituir e retirar em uma prioridade explícita. Exigir interseção com ao menos uma ocorrência dessa prioridade. Preservar porções externas. Substituir deve preencher todo o trecho informado, inclusive lacunas dentro dele. Retirar deve deixar aparecer a prioridade inferior ou uma lacuna.
- **FR-006** Consultar ocorrência efetiva por referência e revisão, com a origem da ocorrência. Listar os registros por início, fim finito crescente, fim sem termo por último e, em caso de limites iguais, maior prioridade primeiro. Listar também a sequência efetiva cronológica sem sobreposição. Nas lacunas a consulta de ocorrência retorna ausência.
- **FR-007** Manter a validade declarada da carteira, a ausência de informação e a validade legal de um modelo como dados distintos. O consumidor informa a edição, as regras e a referência de consulta.
- **FR-008** Demonstrar entrada inteira via Spec 017 e os mesmos resultados de consulta em Java e Kotlin.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Consumidores.** Cadastros, sistemas fiscais, arquivos históricos e sistemas administrativos em Java e Kotlin.
- **Extensão.** A aplicação escolhe a chave, as ocorrências, prioridades, fontes e o tipo de valor de cada histórico.
- **Compatibilidade.** A entrega adiciona operações de vigência e usa as datas e competências já oferecidas para consumo.

### Key Entities *(include if feature involves data)*

- **Vigência civil ou mensal.** Período com início e, quando declarado, fim.
- **Ocorrência.** Valor, prioridade explícita, período e origem da informação.
- **Revisão.** Registro imutável de mudanças para uma chave. Inclui a origem da mudança, também quando a operação for uma retirada.
- **Trecho efetivo.** Subperíodo em que uma ocorrência vence, com sua proveniência.
- **Validade documental.** Período declarado ou informação ausente. Aceitação legal é uma consulta a outra regra.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Fronteiras inclusivas, sem termo, interseção e recorte são demonstrados nas duas granularidades, com um dia bissexto e uma virada de ano.
- **SC-002** Uma regra geral e uma exceção produzem três trechos efetivos ordenados. A consulta posterior à data final retorna ausência.
- **SC-003** A mesma competência reproduz valor e origem distintos antes e depois de uma substituição. Os registros laterais conservam valor e origem. A substituição de fevereiro a abril cobre a lacuna de março no cenário previsto.
- **SC-004** Inclusão em conflito e alteração sem interseção preservam a revisão. A retirada revela uma ocorrência inferior com sua origem preservada ou ausência, e em ambos os casos mantém consultável a origem da retirada.
- **SC-005** Os exemplos nas duas linguagens produzem as mesmas escolhas, períodos efetivos e origens sob a mesma referência e revisão. Na lista de ocorrências de limites idênticos, a maior prioridade vem primeiro.
- **SC-006** O exemplo de carteira preserva um período declarado fechado, um período declarado sem termo e a ausência de informação. A consulta a uma regra de aceitação separada muda em 01/01/2026 e conserva o período registrado.

## Assumptions

- A aplicação escolhe uma sequência corrente por chave. As revisões são ordinais locais. Uma alteração de outra cópia pertence a outra linhagem. Valores imutáveis são fornecidos pelo consumidor quando a reprodução exigir congelar também o conteúdo.
- Para períodos de competência inteira, a validação de largura e mês é da Spec 017. Para dados de carteira, o modelo decide se o fim sem termo foi efetivamente declarado.
- Origem representa uma referência fornecida pelo consumidor. Relógio, persistência, transmissão de obrigações e prevalência inferida de normas ficam no sistema consumidor.

A [pesquisa](research.md) registra a evidência e o alcance de cada regra.
