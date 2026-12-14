# Feature Specification: Spec 020 — Calendário brasileiro

**Feature Branch**: `feature/020-calendario-brasileiro`\
**Created**: 2026-11-28\
**Status**: Planejamento aprovado. Implementação condicionada a T001 e T002\
**Input**: Consultar feriados fixos de âmbito nacional, dias da administração federal e dias úteis de operações financeiras em perfis explícitos. Ajustar datas com cobertura conhecida.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Consultar feriados nacionais fixos (Priority: P1)

Quem mantém um calendário institucional quer saber em que data civil se aplica um feriado nacional fixo, respeitando a vigência da sua lei.

**Why this priority**: A mesma data pode mudar de classificação ao longo dos anos. Um histórico evita aplicar regra nova a arquivo antigo.

**Independent Test**: Consultar 20 de novembro em 2023 e 2024 no perfil nacional fixo.

**Acceptance Scenarios**

1. **Dado** 20 de novembro de 2023 e de 2024, **quando** consultar as duas datas no mesmo perfil nacional fixo, **então** apenas 2024 deve constar como feriado nacional por força da Lei 14.759/2023.
2. **Dada** a data 01/01/2027, **quando** consultada no perfil nacional fixo incluído, **então** o resultado deve informar ausência de cobertura.
3. **Dado** o domingo de 15/11/2026, **quando** consultado no mesmo perfil, **então** a classificação de feriado fixo é preservada.

---

### User Story 2 - Reproduzir o calendário federal por edição (Priority: P2)

Quem trabalha com órgãos e entidades da administração federal quer consultar a edição aplicável e distinguir feriado, ponto facultativo integral e expediente parcial.

**Why this priority**: A publicação anual e as alterações posteriores têm alcance próprio e podem mudar a mesma data.

**Independent Test**: Conferir outubro de 2026 na publicação original e na alteração de 27/10, com uma segunda data de ponto facultativo integral e um expediente parcial.

**Acceptance Scenarios**

1. **Dadas** as edições original e alterada do calendário federal de 2026, **quando** consultar 28 e 30 de outubro em ambas, **então** a edição original aponta o dia 28 e a alterada o dia 30 como ponto facultativo integral. A outra data é ordinária no recorte de cada edição.
2. **Dado** 4 e 5 de junho de 2026 na Portaria MGI 11.460/2025, **quando** consultar seus rótulos federais, **então** ambas as datas devem ser identificadas como ponto facultativo integral.
3. **Dadas** a Quarta-Feira de Cinzas, a véspera de Natal e a véspera de Ano-Novo de 2026, **quando** consultadas no expediente federal, **então** as três indicam ponto facultativo parcial, respectivamente até as 14h, após as 13h e após as 13h.

---

### User Story 3 - Ajustar data num perfil conhecido (Priority: P3)

Quem integra processos financeiros ou administrativos quer ajustar uma data para o dia útil imediatamente anterior ou seguinte, conforme a política do seu processo.

**Why this priority**: A direção e o perfil dependem da obrigação e da edição. A mesma data pode ter efeitos diferentes.

**Independent Test**: Usar 5 de junho de 2026 nos perfis federal e financeiro, e um feriado fixo seguido de fim de semana para testar ambas as direções.

**Acceptance Scenarios**

1. **Dado** 5 de junho de 2026 na edição federal de 2026 e no recorte de operações financeiras do CMN, **quando** classificar a data nos dois perfis, **então** o primeiro deve indicar ponto facultativo e o segundo dia útil nesse recorte.
2. **Dado** 7 de setembro de 2026 no perfil nacional coberto, **quando** pedir o ajuste ao dia útil anterior ou seguinte, **então** as respostas devem ser 4 e 8 de setembro, respectivamente.
3. **Dada** uma busca que sairia da janela da edição sem que a fonte cubra o dia procurado, **quando** solicitado o ajuste, **então** o resultado deve indicar ausência de cobertura.
4. **Dada** a Sexta-Feira da Paixão de 2026, **quando** consultada nos três perfis incluídos, **então** ela deve aparecer como dia sem feriado nacional fixo, feriado na edição federal e dia não útil na edição financeira.
5. **Dado** um dia parcial no caminho de um ajuste, **quando** o consumidor não informar o tratamento de expediente parcial, **então** o resultado deve informar que depende dessa escolha. Com o dia declarado elegível, o ajuste pode selecioná-lo.
6. **Dada** uma edição sintética do consumidor que cobre janeiro de 2027 e marca o dia 11 como ponto facultativo, **quando** consultados 11/01 e 01/02, **então** o primeiro resultado conserva o rótulo, a origem e a edição informados e o segundo indica ausência de cobertura.

---

### Edge Cases

- Sábado e domingo, feriado fixo em fim de semana, ponto facultativo de dia inteiro e ponto facultativo parcial têm classificações observáveis.
- A data já útil permanece na mesma data. No expediente parcial, o consumidor declara se o dia é elegível. Sem essa escolha, um ajuste que alcança esse dia fica indeterminado por expediente parcial. Esse resultado é distinto de ausência de cobertura.
- Calendário federal e calendário financeiro exigem identificação da edição ou fonte e janela de cobertura. Uma atualização preserva resultados de consultas à edição anterior.
- Junho de 2026 e Carnaval demonstram o alcance de cada perfil. Uma consulta de datas de mercado não responde sobre atendimento presencial, serviços essenciais ou compensação de cada instituição.
- Na borda da janela, procurar o dia útil só enquanto houver resposta conhecida para todos os dias percorridos.

## Clarifications

### Sessão 2026-12-04

- O calendário federal reproduz as datas gerais do art. 1º de cada edição. A aplicação fornece fontes adicionais para situações locais, feriados estaduais/municipais e operação de serviços essenciais.
- A edição é escolhida explicitamente. Sua janela de consulta fechada e inclusiva descreve as datas cobertas. A data de publicação identifica a versão da fonte e o consumidor escolhe qual edição reproduzir.
- Uma fonte fornecida representa um calendário completo para a janela declarada. A ausência de ocorrência dentro dela usa o dia da semana. Uma data fora da janela tem cobertura desconhecida. Sábado ou domingo conserva a natureza de eventual ocorrência, com inelegibilidade para ajuste.
- A busca inclui a data-base. Em dia de semana parcial, a política decide aceitar ou prosseguir. Quando a política falta, parar nesse dia e devolver a necessidade de escolha. Uma base fora da cobertura é respondida de imediato.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Oferecer perfis distintos para feriados nacionais fixos, administração federal direta, autárquica e fundacional e operações financeiras do art. 6º da Resolução CMN 4.880/2020.
- **FR-002** Aplicar as datas fixas confirmadas na janela coberta, observando a vigência da lei. No perfil nacional fixo, sábado e domingo são não úteis por convenção do ajuste. Um feriado fixo que cai no fim de semana conserva a classificação de feriado.
- **FR-003** Reproduzir integralmente as datas gerais do art. 1º de cada edição federal. Distinguir feriado, ponto facultativo integral, expediente parcial, fim de semana e expediente ordinário no recorte. Conservar a hora divulgada e o sentido do limite do expediente parcial, como até 14h ou após 13h.
- **FR-004** Classificar como não úteis no perfil financeiro sábados, domingos, feriados de âmbito nacional da edição aplicável, segunda e terça de Carnaval e Corpus Christi. Na edição de 2026, identificar as nove datas fixas como feriado e os dois dias de Carnaval, Corpus Christi e 03/04 como dias não úteis próprios da edição financeira. A [pesquisa](research.md#vetores-completos-para-as-edições-iniciais) separa a autoridade do CMN da evidência operacional de 2026.
- **FR-005** Permitir que o consumidor forneça ocorrências datadas de um perfil, sua origem, sua edição e uma janela de cobertura fechada e inclusiva. Preservar a proveniência e permitir consultas separadas por edição. Recusar datas duplicadas e ocorrências fora da janela.
- **FR-006** Ajustar para o dia útil imediatamente anterior ou seguinte quando a data-base não for útil. Sinalizar ausência de cobertura e a necessidade de escolha quando alcançar expediente parcial sem política de elegibilidade.
- **FR-007** Entregar os mesmos resultados aos consumidores Java e Kotlin, com dados de exemplo sintéticos ou de atos publicados e sem depender de serviço externo em execução.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Consumidores.** Sistemas administrativos, institucionais, fiscais e financeiros em Java e Kotlin que já conhecem a política de prazo aplicável.
- **Extensão.** O consumidor pode fornecer edições datadas de calendário e decidir o tratamento de expediente parcial no seu prazo.
- **Compatibilidade.** Adições sobre a API Java/Kotlin publicada na v0.3.0. O Verify da implementação inclui as regressões do contrato de vigência que a 020 consome na base da 022.

### Key Entities *(include if feature involves data)*

- **Perfil de calendário.** Finalidade, autoridade e população alcançada pela regra.
- **Edição.** Conjunto de datas e vigência de cobertura com referência à publicação ou à fonte fornecida.
- **Classificação diária.** Tipo do dia e, quando publicado, limite de expediente parcial.
- **Ajuste de data.** Data-base, direção e resultado conhecido ou ausência de cobertura.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Os dois vetores de 20 de novembro distinguem corretamente 2023 e 2024. O domingo de 15/11/2026 conserva o rótulo de feriado fixo e 01/01/2027 indica ausência de cobertura.
- **SC-002** As 19 datas especiais do art. 1º da edição federal de 2026 reproduzem a classificação da edição selecionada. Os dias 28 e 30/10 distinguem as duas edições. Os dias 18/02, 24/12 e 31/12 preservam hora e sentido. Os dias 04 e 05/06 são pontos facultativos integrais.
- **SC-003** Os exemplos conferem 03/04 e 05/06 nos perfis aplicáveis, os dois sentidos de ajuste, a data já útil e os resultados distintos para fora de cobertura e expediente parcial indeterminado.
- **SC-004** A edição sintética fornecida pelo consumidor conserva a classificação, a origem e a edição em 11/01/2027 e indica ausência de cobertura em 01/02/2027. Os resultados são reexecutáveis offline e coincidem nos dois pontos de consumo.

## Assumptions

- A janela inclusiva do perfil nacional fixo de referência é de 01/01/2003 a 31/12/2026. Outras datas podem ser tratadas em edições verificadas pelo consumidor.
- As janelas inclusivas das edições iniciais federal e financeira são de 01/01/2026 a 31/12/2026. A federal permite selecionar a publicação de origem e a edição alterada em outubro. A financeira combina o escopo do art. 6º e datas confirmadas no calendário anual.
- Calendários estaduais, municipais, forenses, de atendimento presencial e de vencimentos por obrigação têm fontes próprias. A aplicação escolhe seu perfil e sua política. A pesquisa da Spec 020 será revisada junto com a Spec 022.

A [pesquisa](research.md) registra a evidência e o alcance de cada regra.
