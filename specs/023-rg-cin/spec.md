# Feature Specification: RG histórico e Carteira de Identidade Nacional

**Feature Branch**: `feature/023-rg-cin`
**Created**: 2026-11-28
**Status**: Documentação aprovada · implementação condicionada à 022
**Input**: Preservar o número de RG histórico com emissor e UF opcionais, representar a CIN com CPF e conservar a validade declarada.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Importar um RG histórico (Priority: P1)

Como responsável por migrar um cadastro, quero preservar o número literal e os metadados recebidos para distinguir documentos de origens diferentes.

**Why this priority** O RG histórico aparece em cadastros de RH e na identificação para provas da UEM. O edital do PDE/UEM também o prevê na matrícula desse programa. [Evidência](research.md#consumo-na-uem)

**Independent Test** Importar o texto sintético ` 00.123-X ` e comparar todos os caracteres e as duas origens declaradas.

**Acceptance Scenarios**

1. **Dado** o texto ` 00.123-X ` acompanhado do órgão `SSP` e da UF `PR`, **quando** importado, **então** o número mantém os espaços, a pontuação e os zeros, e os dois metadados permanecem disponíveis.
2. **Dados** dois registros com o mesmo número e UF declarada diferente, **quando** comparados, **então** eles permanecem distinguíveis. Se o órgão ou a UF não vierem da origem, a respectiva informação fica ausente.
3. **Dado** um RG estrutural que falha no perfil escolhido pelo consumidor, **quando** conferido com e sem esse perfil, **então** a rejeição adicional aparece somente com o perfil selecionado.

---

### User Story 2 - Registrar uma CIN (Priority: P2)

Como responsável por um cadastro de identidade, quero associar o CPF à validade declarada pela CIN, para distinguir o número nacional e o período da via.

**Why this priority** O art. 3º do Decreto nº 10.977/2022 estabelece o CPF como registro geral nacional da CIN. [Decreto](https://www.planalto.gov.br/ccivil_03/_ato2019-2022/2022/decreto/d10977.htm)

**Independent Test** Compor a CIN com um CPF sintético previamente aceito e conferir três estados de validade declarada.

**Acceptance Scenarios**

1. **Dados** um CPF e uma validade com início e fim, **quando** a CIN é consultada nessas duas datas, **então** ambas estão no intervalo declarado. O CPF permanece o mesmo.
2. **Dadas** uma CIN sem dados de validade e outra com validade expressamente sem fim, **quando** consultadas, **então** a primeira conserva a ausência de declaração e a segunda conserva o início sem data de término.
3. **Dada** uma declaração com fim isolado, fim anterior ao início, fim junto de marcação sem termo ou início isolado sem indicação expressa de validade sem termo, **quando** a origem tenta registrar a vigência, **então** a composição é rejeitada sem reproduzir a data. Se as datas são iguais, a vigência contém apenas aquele dia.

---

### User Story 3 - Aplicar a política de aceitação de RG antigo (Priority: P3)

Como responsável por um fluxo de matrícula, quero consultar a política aplicável ao RG antigo sem alterar os dados importados da CIN ou do RG.

**Why this priority** A validade de transição depende da idade do titular em uma data fixa e a UEM estabelece critérios próprios de apresentação para cada processo. [Transição do RG](research.md#aceitação-e-transição) · [Consumo na UEM](research.md#consumo-na-uem)

**Independent Test** Executar um exemplo com duas datas de nascimento em torno do limiar de 60 anos em 01/03/2022. Comparar janeiro e abril de 2032 e verificar a virada de fevereiro com o limite do MGI e com um limite de teste sintético.

**Acceptance Scenarios**

1. **Dado** um RG no modelo anterior e titular nascido em 02/03/1962, **quando** o consumidor consulta 15/01/2032 e 15/04/2032 no exemplo do prazo geral de dez anos, **então** janeiro fica dentro e abril fica fora da transição.
2. **Dado** um RG no modelo anterior e titular nascido em 01/03/1962, **quando** o consumidor aplica o mesmo exemplo, **então** classifica a validade como indeterminada, pois a pessoa completou 60 anos em 01/03/2022.
3. **Dado** um titular sujeito ao prazo geral, **quando** consultadas 28/02/2032, 29/02/2032 e 01/03/2032 com a orientação do MGI, **então** somente 28/02 permanece dentro. No ensaio sintético que injeta 01/03/2032 como fim, 29/02 e 01/03 ficam dentro da janela ilustrativa.

### Edge Cases

- RG ausente, em branco, com controle, caractere incompatível com XML 1.0 ou fora de 2 a 14 pontos de código Unicode gera rejeição sem eco. Uma sequência como `AB` é aceitável pelo perfil literal.
- No início e no fim da transição, o resultado da política considera a idade em 01/03/2022. A idade na consulta e a data de emissão não substituem essa referência.
- A ausência de órgão, UF ou vigência é preservada. Vigência declarada sem fim só se aplica quando informada explicitamente com início conhecido. O consumidor preserva a fonte de declarações parciais recusadas.

## Clarifications

### Sessão 2026-12-05

- As categorias Cc e Zs são fixadas na UCD 15.0.0 para obter o mesmo resultado nos dois JDKs. O número de RG tem representação canônica literal. O registro compõe o número com a expedição declarada e tem igualdade estrutural pelos três campos. A sigla de UF informada é textual, de duas letras ASCII, sem inferência de catálogo. A regra do consumidor, quando escolhida, recebe o registro com expedição após a conferência estrutural dos campos. Metadados fora da forma do perfil são rejeições de linha.
- A CIN recebe um objeto CPF cuja interpretação pertence ao consumidor. Validade desconhecida é distinta do fim expressamente sem termo. A leitura de campos parciais e a escolha da política de transição pertencem aos exemplos.
- O corte geral de 28/02/2032 segue o MGI. O exemplo usa data de avaliação explícita na janela iniciada em 01/03/2022. Consultar antes da janela retorna `NAO_AVALIADO` no exemplo.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Preservar literalmente o RG histórico de 2 a 14 caracteres XML 1.0 no perfil derivado do leiaute eSocial 2.5, de alcance histórico. Rejeitar texto ausente, composto só por caracteres da categoria `Space_Separator` da UCD 15.0.0 ou contendo caracteres `Control` dessa mesma edição. Tratar órgão e UF como metadados opcionais independentes. Preservar cada valor aceito. Expedição malformada retorna rejeição estrutural sem eco.
- **FR-002** Permitir que o consumidor aplique uma regra de perfil apenas depois que o RG passar pelo perfil estrutural. Manter o percurso padrão sem cálculo de dígito verificador.
- **FR-003** Compor a CIN com o CPF que a origem tiver interpretado pelo contrato de CPF. A vigência pode estar ausente, ter início e fim inclusivos ou ter início e declaração expressa de que não há fim. Demonstrar no consumidor a recusa de início isolado sem essa indicação, fim sem início, fim junto de marcação sem termo e fim anterior ao início, sem expor as datas.
- **FR-004** Manter a decisão de aceitação jurídica fora dos valores. Demonstrar a transição do RG antigo em um exemplo de consumo que usa o prazo geral e o critério de idade do art. 25 e a data inicial do art. 28. Usar 28/02/2032 como último dia geral inclusivo no vetor de referência do MGI e manter um limite distinto apenas no ensaio sintético.
- **FR-005** Ocultar números e metadados pessoais em representações padrão e nos diagnósticos da biblioteca. Dar acesso à apresentação integral somente por operação explícita.
- **FR-006** Oferecer o mesmo comportamento observável a consumidores Java e Kotlin.

### API Consumers and Extensibility *(include if the change touches public API)*

- Equipes que mantêm cadastros, integram documentos históricos ou precisam consultar validade declarada em aplicações Java e Kotlin.
- O consumidor escolhe o perfil aplicável pela origem e pode acrescentar a própria regra e apresentação explícita. A API é aditiva.

### Key Entities *(include if feature involves data)*

- **RG histórico (RgLegado)**. Número literal, acompanhado de órgão e UF quando vierem do cadastro.
- **Carteira de Identidade Nacional (Cin)**. Via identificada pelo CPF, com validade declarada opcional.
- **Política de aceitação da origem**. Decisão contextual do consumidor que pode receber data de avaliação e dados externos ao identificador.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Os quatro casos de limite de tamanho (1, 2, 14 e 15) produzem respectivamente rejeição, aceitação, aceitação e rejeição.
- **SC-002** A leitura explícita recupera número, órgão e UF do exemplo conforme a origem, inclusive cada caractere do número. A mesma entrada é aceita sem o perfil adicional e rejeitada com a regra escolhida.
- **SC-003** Os três estados de vigência ficam distinguíveis. O intervalo fechado inclui as pontas e, com datas iguais, contém um dia. Início isolado sem indicação de validade sem termo, fim isolado e fim anterior ao início são rejeitados sem expor datas.
- **SC-004** Para o titular sujeito ao prazo geral, o exemplo inclui 15/01/2032 e exclui 15/04/2032. Para quem tinha 60 anos completos na entrada em vigor, a validade permanece indeterminada. O vetor do MGI inclui 28/02/2032 e exclui 29/02 e 01/03. O limite ilustrativo distinto inclui os dois últimos dias. Consulta anterior a 01/03/2022 retorna `NAO_AVALIADO`.
- **SC-005** Em todos os casos de aceitação e rejeição, a representação padrão e os diagnósticos próprios da biblioteca omitem os dados dos documentos. Uma solicitação explícita recupera o número integral com os zeros preservados.
- **SC-006** Os consumidores Java e Kotlin obtêm os mesmos resultados para um identificador aceito, uma forma rejeitada e uma consulta de vigência declarada, inclusive no vencimento.

## Assumptions

- A origem identifica o tipo de documento. Em caso de ambiguidade, o fluxo consumidor conserva o dado original e pede os metadados de que precisa.
- A consulta temporal usa datas civis explícitas e o contrato compartilhado de [Vigências](../022-vigencias/spec.md). As amostras são sintéticas.
- A interpretação estrutural e a consulta a datas declaradas operam localmente. Autenticidade, status cadastral e aceitação institucional dependem do consumidor.
- O leiaute histórico e o XSD do ZIP oficial sustentam as facetas do número. O campo combinado de expedição e a data eventual de emissão permanecem na origem. [Pesquisa](research.md)
