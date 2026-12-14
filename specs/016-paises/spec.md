# Feature Specification: Países e códigos por leiaute

**Feature Branch**: `feature/016-paises`\
**Created**: 2026-11-28\
**Status**: Planejamento revisado\
**Input**: Identificar países e territórios por códigos estáveis, consultar os DDIs associados e interpretar códigos do eSocial e do Inep preservando a edição e a entrada.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Identificar país ou território (Priority: P1)

Como integrador de cadastros, quero resolver um país por ISO alfa-2, ISO alfa-3 ou número estatístico e exibir seu nome e, quando documentado, seu gentílico em português brasileiro.

**Why this priority**: Os três códigos permitem cruzar registros sem depender de variações de grafia.

**Independent Test**: Busca o Brasil por cada código e verifica a identidade e os rótulos obtidos. Confere a preservação de zeros com Afeganistão, os três gentílicos mínimos e a ausência explícita de gentílico para a Antártida.

**Acceptance Scenarios**:

1. **Given** `BR`, `BRA` e `076`, **When** são consultados em seus respectivos sistemas de códigos, **Then** apontam para o mesmo valor de país, com nome Brasil e gentílico brasileiro.
2. **Given** `004`, **When** o consumidor busca o Afeganistão pelo número estatístico, **Then** encontra `AF`, `AFG` e o número textual `004`. `4` resulta em ausência.
3. **Given** `PT` e `AR`, **When** seus gentílicos são consultados, **Then** retornam `português` e `argentino`, respectivamente.
4. **Given** `AQ`, **When** seus metadados são obtidos na edição inicial, **Then** o nome Antártida e os códigos `AQ`, `ATA` e `010` estão disponíveis e o gentílico está ausente.
5. **Given** `AN`, código retirado antes da edição inicial, **When** o consumidor consulta o alfa-2, **Then** o resultado está ausente.

### User Story 2 - Consultar destinos por DDI (Priority: P2)

Como integrador de dados de contato, quero ler todos os DDIs associados a um país e todos os países associados a um DDI para representar tanto códigos compartilhados quanto múltiplos códigos para o mesmo território.

**Why this priority**: Um DDI pode corresponder a mais de um destino, e um território pode reunir planos de numeração distintos.

**Independent Test**: Consulta `1` e verifica múltiplos destinos. Obtém os DDIs do território `SH` e verifica a busca em ambos os sentidos.

**Acceptance Scenarios**:

1. **Given** o DDI `1`, **When** o consumidor busca os destinos, **Then** a coleção inclui `CA`, `DO` e `US` nessa ordem relativa, sem duplicatas.
2. **Given** `SH`, `247` e `290`, **When** o consumidor consulta o território, **Then** recebe `[247, 290]`, em ordem numérica crescente. Consultar cada DDI inclui `SH` nos resultados.
3. **Given** as consultas por `+1`, pelo DDI sem correspondência `999` e pelos DDIs de `AQ`, **When** cada consulta é feita, **Then** cada resultado é uma coleção vazia.
4. **Given** o valor `212`, **When** consultado como DDI, **Then** resolve `EH` e `MA` nessa ordem na edição inicial.

### User Story 3 - Preservar código de país por edição (Priority: P2)

Como integrador do eSocial ou do Censo da Educação Superior, quero informar os vínculos da edição usada na minha integração e transportar o código recebido junto com o país, quando identificável.

**Why this priority**: Os códigos desses leiautes têm origem e ciclo próprios. A preservação do texto permite reprocessar registros históricos.

**Independent Test**: Configura edições com dados sintéticos e preserva o mesmo código bruto com vínculos diferentes, além de um código ausente na tabela.

**Acceptance Scenarios**:

1. **Given** a edição eSocial S-1.3 consolidada até NT 07/2026 com o vínculo `105` → Brasil fornecido pelo consumidor, **When** o código `105` é interpretado nessa edição, **Then** o resultado contém origem, edição, texto `105` e país Brasil.
2. **Given** duas edições sintéticas com vínculos distintos para `001`, **When** o mesmo texto passa por cada edição, **Then** cada resultado mantém sua edição e seu próprio país.
3. **Given** o texto `000X` sem vínculo na edição selecionada, **When** o consumidor o interpreta, **Then** recebe `000X` intacto, com origem e edição preservadas e país ausente.
4. **Given** um código de origem contendo zeros e espaços, **When** é interpretado, **Then** a busca usa o texto literal e o resultado transporta exatamente o texto recebido.
5. **Given** duas linhas `001` → Brasil e `001` → Portugal na mesma origem e edição de teste, **When** o consumidor configura os vínculos, **Then** a configuração inteira é rejeitada. Se as duas linhas associarem `001` ao Brasil, o vínculo é aceito uma única vez.

### Edge Cases

- Números estatísticos têm três posições e preservam zeros. Códigos alfabéticos distinguem a grafia canônica em maiúsculas ASCII. Agrupamentos regionais M49, códigos ISO reservados ou retirados antes do recorte inicial e extensões internas de fornecedores ficam fora da edição inicial.
- A consulta de DDI interpreta de um a três algarismos ASCII iniciados de 1 a 9 como código internacional, sem inferir se o texto também é um código de área. Formas inválidas, como `+1` ou `01`, e DDIs sem vínculo retornam coleção vazia.
- `TW` usa `158` com a ressalva estatística documentada pela ONU. A presença de países e territórios representa identificadores de interoperabilidade, sem conclusão sobre soberania.
- Edições de origem são identificadas explicitamente. Uma entrada sem vínculo permanece íntegra, inclusive se vazia ou com espaços. Ausência de objeto de entrada, de origem ou de edição é rejeitada.
- Um vínculo por código bruto em cada edição. Vários códigos brutos podem apontar para o mesmo país sem sobrescrever o código recebido.

## Clarifications

### Sessão 2026-12-04

- A edição do catálogo inclui os vínculos DDI da fonte fixada. A preservação de identificadores publicados na mesma versão principal abrange alfa-2, alfa-3 e número estatístico. A relação de DDI pode mudar entre edições com diferença publicada.
- O número estatístico é o numérico do ISO 3166-1 publicado pelo CLDR, com as coincidências com M49 explicadas na pesquisa. A presença do identificador em uma consulta representa reconhecimento pelo catálogo da biblioteca. A vigência do código segue a fonte de autoridade e a documentação da edição.
- Cada tabela do eSocial ou do Inep pertence a uma origem e edição declaradas pelo consumidor. O recorte inicial fornece a interpretação literal e exemplos de configuração por edição. A permissão para redistribuir tabelas completas permanece em aberto.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** O consumidor deve poder consultar um conjunto versionado que contém 249 países e territórios ISO 3166-1 na edição inicial. Cada entrada imutável tem nome curto em português brasileiro, alfa-2, alfa-3 e número estatístico de três dígitos.
- **FR-002** A consulta por cada código canônico deve resolver exatamente a mesma entrada. As três chaves são únicas por catálogo. Ausência e texto fora da forma canônica produzem ausência de associação.
- **FR-003** A edição inicial deve incluir ao menos `BR` → `brasileiro`, `PT` → `português` e `AR` → `argentino`. O rótulo de exibição usa singular masculino em minúsculas, ou a forma comum de dois gêneros quando aplicável, conforme o uso em português brasileiro. Cada forma publicada exige uma evidência pública que associe a palavra ao país ou território, identificação da fonte e do recorte consultado e registro do fundamento de reuso. São admitidas declarações abertas com licença compatível e palavras isoladas selecionadas e conferidas em referências institucionais. Termos sem evidência permanecem ausentes. `AQ` tem ausência declarada na edição inicial.
- **FR-004** O consumidor deve poder consultar os DDIs geográficos de uma entrada e os destinos associados a um DDI. O relacionamento deve preservar zero, um ou vários valores em ambos os sentidos. As coleções são imutáveis e sem duplicatas. Os DDIs são ordenados pelo valor numérico crescente. Os destinos são ordenados pelo ISO alfa-2 em ordem lexicográfica ASCII. A busca com DDI fora da forma canônica ou sem associação retorna coleção vazia.
- **FR-005** O consumidor deve poder informar vínculos entre códigos textuais e países para uma origem e uma edição identificadas. O mapa da edição é um valor imutável e opera por correspondência exata do código. Durante sua configuração, repetições idênticas do mesmo par código–país são consolidadas. O mesmo código associado a países distintos na mesma origem e edição invalida toda a configuração, independentemente da ordem. O escopo inicial inclui eSocial e Inep/Censo da Educação Superior.
- **FR-006** A interpretação de um código deve retornar origem, edição, texto bruto inalterado e país opcional, mesmo quando inexiste vínculo. Vínculos de uma edição são independentes dos de outras. A origem e a edição são obrigatórias, assim como a entrada textual.
- **FR-007** O catálogo geográfico deve registrar as fontes, as versões, critérios de recorte e avisos de redistribuição. A documentação deve apontar as tabelas primárias de eSocial e Inep e exemplificar seu uso por edição. Vínculos que dependam de tabelas sem permissão de reuso confirmada são fornecidos pelo consumidor.
- **FR-008** Consumidores Java e Kotlin devem observar os mesmos identificadores, metadados, associações e comportamentos de ausência, sem necessidade de conexão a serviços externos na execução.
- **FR-009** A edição inicial do catálogo fixa Unicode CLDR `release-48` com os blobs da pesquisa e libphonenumber `v9.0.20`. Atualizações registram a nova edição e a diferença dos dados, incluindo vínculos de DDI acrescentados ou retirados. Na retirada posterior de um código ISO, a mesma versão principal preserva a entrada pública e seus vínculos de alfa-2, alfa-3 e número estatístico. A documentação da edição sinaliza a retirada. Remover ou trocar o destino de qualquer dessas três chaves publicadas exige uma versão principal nova.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Quem consome** Sistemas Java e Kotlin de cadastros, telefonia e integração com arquivos declaratórios.
- **Ponto de extensão** Consumidores podem carregar os vínculos de sua própria edição, preservar códigos históricos e transportar valores ainda sem correspondência.
- **Compatibilidade** Mudança aditiva. A política de retirada de identificadores e de atualização de DDIs segue FR-009.

### Key Entities *(include if feature involves data)*

- **País ou território** Entrada enumerável de identificação internacional, com nome, gentílico opcional, alfa-2, alfa-3, número estatístico e coleção de DDIs.
- **DDI** Código geográfico de chamada internacional, compartilhável por mais de uma entrada. O vínculo representa o prefixo E.164 geográfico.
- **Edição de tabela** Origem, identificador da edição e associações fornecidas pelo consumidor.
- **Código de país de origem** Texto literal, origem, edição e associação opcional com um país ou território.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** As 249 entradas da edição inicial têm nome curto e três códigos únicos. Cada código resolve sua entrada na respectiva consulta, inclusive códigos estatísticos com zeros iniciais.
- **SC-002** Consultas preservam os vínculos DDI da edição em ambas as direções. Os vetores `1`, `247`, `290` e `212` exercitam compartilhamento, ordenação e multiplicidade. A consulta por `212` devolve `EH` e `MA`, em ordem de alfa-2. `+1`, `999` e os DDIs de `AQ` resultam em coleções vazias.
- **SC-003** Em 100% dos cenários de edição, origem, edição e texto bruto são recuperáveis sem perda. Códigos ausentes no mapa resultam em país ausente. O conflito entre dois destinos para `001` rejeita a configuração inteira e a repetição idêntica conserva um vínculo.
- **SC-004** Todas as fontes que contribuírem dados publicados têm edição e permissões registradas, e os dois públicos consumidores obtêm resultados equivalentes para as três histórias.
- **SC-005** Os três gentílicos mínimos são recuperáveis na forma documentada e rastreáveis às evidências em [research.md](research.md). A consulta a `AQ` retorna ausência de gentílico.
- **SC-006** Na revisão de duas edições, todo vínculo de DDI adicionado ou retirado aparece na diferença publicada. Um cenário de retirada ISO mantém a entrada, os dois códigos ISO e o código estatístico publicados na mesma versão principal. Os vínculos DDI seguem a edição consultada.

## Assumptions

- O recorte de 249 valores inclui países e territórios com ISO 3166-1 corrente na edição inicial. Os nomes seguem as convenções de exibição do CLDR para português brasileiro. O código numérico vem do campo ISO no CLDR. Para Taiwan, `158` coincide com o uso estritamente estatístico descrito pela ONU.
- Um gentílico é uma escolha linguística de exibição. O recorte preserva a ausência quando inexiste uma forma verificável e redistribuível. O levantamento de provedores e limites está na [pesquisa](research.md).
- Apenas códigos geográficos do plano internacional E.164 entram nos vínculos DDI. Discagem de números completos, prefixos de operadora e validação de assinante pertencem à integração do consumidor.
- Para os leiautes declaratórios, o consumidor indica a edição, fornece os vínculos e decide sobre vigência e validação no órgão. A interpretação estrutural independe de busca de rede e do calendário de entrega.
