# Feature Specification: Título de eleitor

**Feature Branch** `feature/025-titulo-eleitor`

**Created** 2026-11-28

**Status** Documentação aprovada. Implementação aguarda autorização.

**Input** Conferir a estrutura do título eleitoral com origem do TSE, preservar os zeros de entrada e exportar explicitamente 12 posições.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Interpretar número de inscrição eleitoral (Priority: P1)

Uma integração de matrícula recebe uma inscrição com sequência de largura variável e conserva o texto recebido. O fluxo se inspira na coleta de dados do título descrita em manual da UEM, com dados sintéticos no exemplo.

**Why this priority** Resolve a importação sem preencher ou remover zeros silenciosamente.

**Independent Test** Ler representações de 5 e 12 posições, conferir partes e testar códigos-limite de origem.

**Acceptance Scenarios**

1. **Dado** a inscrição sintética `0072891`, **quando** a pessoa interpretar o texto, **então** a sequência é `007`, a origem é `28` (Exterior), os dois dígitos informados são `91` e o texto aceito permanece idêntico.
2. **Dado** uma inscrição com código `00` ou `29`, **quando** a pessoa interpretar o texto, **então** recebe rejeição estrutural.

---

### User Story 2 - Gerar campo de largura fixa (Priority: P2)

Uma pessoa responsável por exportação precisa de um campo com 12 posições.

**Why this priority** A conversão atende campos de largura fixa, como o campo descrito na edição consultada do manual do Sisen.

**Independent Test** Exportar uma entrada curta e outra com 12 posições.

**Acceptance Scenarios**

1. **Dado** a sequência informada `007`, origem `28` e dígitos informados `91`, **quando** o consumidor solicitar largura fixa, **então** recebe `000000072891` sem modificar o objeto interpretado.
2. **Dado** um título já recebido com 12 posições, **quando** o consumidor pedir o mesmo formato, **então** obtém o texto sem alteração.
3. **Dadas** as entradas distintas `0072891` e `000000072891`, **quando** o consumidor comparar os valores, **então** cada um conserva sua identidade literal, mesmo com a mesma saída fixa.

---

### User Story 3 - Aplicar política externa facultativa (Priority: P3)

Uma integração precisa de critérios próprios para títulos já estruturalmente aceitos.

**Why this priority** Permite aplicar exigências locais e manter o contrato interoperável.

**Independent Test** Compor uma política sintética que rejeita os DVs informados iguais a `00`.

**Acceptance Scenarios**

1. **Dado** uma inscrição de forma válida com sufixo `00`, **quando** o consumidor interpretar com e sem a política explícita, **então** a conferência estrutural aceita o campo e a regra configurada pode rejeitá-lo.
2. **Dado** uma entrada ausente ou malformada, **quando** a pessoa aplicar o mesmo fluxo com a política, **então** a entrada é rejeitada antes da política e sem exposição do texto.

### Edge Cases

- Sequência mínima de um dígito e máxima de oito. Quatro posições não bastam e 13 excedem o máximo.
- Códigos `01` e `28` são aceitos, inclusive Exterior em `28`. `00` e `29` são rejeitados. Uma sequência formada por zeros permanece estruturalmente aceita quando o sufixo satisfaz a gramática.
- Separadores, espaços, caracteres fora de ASCII e letras são rejeitados. O código de origem usa a tabela eleitoral, independente da codificação do IBGE.
- Textos de larguras diferentes podem produzir a mesma saída fixa, e cada representação canônica conserva a largura que recebeu.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Interpretar de cinco a doze dígitos ASCII contínuos, com sequência de 1 a 8 posições, origem de duas posições à esquerda dos dois dígitos verificadores e códigos TSE `01–28`.
- **FR-002** Expor sequência, código de origem e dígitos verificadores informados e preservar todos os zeros e a largura da sequência na forma canônica.
- **FR-003** Oferecer uma apresentação explícita com 12 posições, preenchendo com zeros somente à esquerda da sequência e preservando origem e dígitos informados.
- **FR-004** Conferir a estrutura sem calcular ou garantir os dígitos verificadores. Permitir uma política optativa do consumidor após a conferência estrutural.
- **FR-005** Distinguir ausência, formato inválido e rejeição de política configurada, com diagnóstico e apresentação padrão ocultos.
- **FR-006** Entregar as mesmas decisões de estrutura, leitura das partes e apresentação solicitada para consumidores Java e Kotlin.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Who consumes it** Integrações com formulários de inscrição eleitoral e importadores de bases que recebem texto ou exportam campos de largura fixa, em Java e Kotlin.
- **Extension point** O consumidor pode compor critérios adicionais formalizados para sua fonte após a interpretação estrutural.
- **Compatibility** Mudança aditiva. Os contratos publicados continuam com os mesmos valores aceitos, rejeições e apresentações.

### Key Entities *(include if feature involves data)*

- Título de eleitor · número de inscrição textual, com sequência, código de origem e dois dígitos informados.
- Código eleitoral de origem · área de origem da inscrição conforme a tabela eleitoral, inclusive Exterior.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Os 28 códigos do art. 36 são aceitos em entradas de largura válida e todos os demais códigos de dois dígitos são rejeitados.
- **SC-002** Cada largura de 5 a 12 produz uma saída solicitada de 12 posições e conserva a representação original. As larguras 4 e 13 são rejeitadas. Duas entradas diferentes com a mesma saída fixa permanecem valores distintos.
- **SC-003** Nulo e vazio indicam ausência. Espaço, dígito Unicode, separador e origem inválida indicam erro de formato. Uma política pode rejeitar uma entrada aceita. Nenhum diagnóstico nativo expõe o texto.
- **SC-004** Consumidores Java e Kotlin recuperam as mesmas partes da inscrição aceita e obtêm a mesma apresentação de 12 posições e a mesma categoria de rejeição.

## Assumptions

- A emissão do título despreza zeros à esquerda da sequência. O perfil de importação conserva o texto aceito. A largura fixa é uma apresentação explícita de interoperabilidade.
- O domicílio eleitoral atual, a titularidade, a regularidade e a situação cadastral estão fora do alcance da conferência.
- A [pesquisa de proveniência e vetores](research.md) registra as versões e o alcance das fontes primárias.
