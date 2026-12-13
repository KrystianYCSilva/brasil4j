# Feature Specification: Município e CEP

**Feature Branch**: `feature/030-municipio-cep`
**Created**: 2026-11-28
**Status** Documentação aprovada. Implementação aguarda autorização.
**Input**: Compor um município a partir de código IBGE e nome e representar o CEP em suas duas formas textuais.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Compor um município (Priority: P1)

Como integrador de cadastros, quero reunir o código municipal e o nome de uma fonte que escolhi, com a UF deduzida do código, para usar o mesmo valor ao ler e preparar endereços.

**Why this priority**: A mesma composição atende cadastros de origens diferentes e mantém a UF coerente com o código.

**Independent Test**: Compõe e inspeciona municípios a partir de dois códigos estruturais, um com prefixo conhecido e um com prefixo sem correspondência.

**Acceptance Scenarios**:

1. **Dado** o código `3550308` e o nome `São Paulo`, **quando** o consumidor compõe o município, **então** obtém o código, o nome e a UF SP.
2. **Dado** o código estrutural sintético `0012345` e o nome `Exemplo`, **quando** o consumidor compõe o município, **então** o código e o nome permanecem iguais aos informados e a UF está ausente.
3. **Dados** dois municípios com o mesmo código e o mesmo nome, **quando** são comparados, **então** são equivalentes. Uma alteração em qualquer dos dois campos muda a igualdade.
4. **Dado** um código ou nome ausente ou um nome vazio ou só com espaços, **quando** o consumidor tenta compor o município, **então** recebe uma rejeição sem os campos originais no diagnóstico.

### User Story 2 - Ler e apresentar CEP (Priority: P1)

Como integrador de endereços, quero aceitar o CEP com ou sem o hífen na posição exata, preservar os zeros iniciais e escolher a saída adequada ao campo de destino.

**Why this priority**: A leitura e a apresentação são frequentes em formulários, integrações e importações.

**Independent Test**: Interpreta os dois textos que representam o exemplo dos Correios, formata novamente o valor e exercita casos inválidos.

**Acceptance Scenarios**:

1. **Dado** `01311000` e `01311-000`, **quando** o consumidor lê as duas entradas, **então** obtém valores equivalentes com texto canônico `01311000` e apresentação solicitada `01311-000`.
2. **Dado** `00000000`, **quando** o consumidor lê e formata o campo, **então** obtém `00000-000` como apresentação estrutural.
3. **Dado** `1311000`, `0131-1000`, `01311.000`, `０１３１１０００` e ` 01311000`, **quando** o consumidor tenta ler cada entrada, **então** todas são rejeitadas sem o texto original no diagnóstico.

### Edge Cases

- Código de município com prefixo desconhecido conserva os sete dígitos e produz UF ausente. Um prefixo conhecido apenas projeta a UF.
- Nomes com acentos, caixa e espaços periféricos são preservados quando há conteúdo. Nomes vazios ou compostos só por espaços, inclusive espaço sem quebra, são rejeitados.
- CEP com todos os zeros e CEP com todos os noves passam na conferência de forma. Sequências com sinal, espaços, caracteres de controle, largura Unicode alternativa ou pontuação fora da máscara são rejeitadas. Entrada nula ou vazia também é rejeitada.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** O consumidor deve poder compor um município imutável a partir de um código municipal estrutural e de um nome textual. Código e nome são obrigatórios. O nome rejeita vazio e texto constituído apenas por pontos da propriedade White_Space do Unicode 15.1, inclusive NBSP. O nome aceito preserva o texto informado.
- **FR-002** O município deve projetar sua UF pelo prefixo do código. Um prefixo desconhecido produz ausência de UF. A igualdade por valor usa código e nome, inclusive entre objeto base e subtipo criado pelo consumidor.
- **FR-003** O consumo em Java e Kotlin deve observar a mesma composição, projeção, ausência e igualdade.
- **FR-004** O CEP deve aceitar exatamente oito dígitos ASCII em sequência ou cinco dígitos ASCII, um hífen simples e três dígitos ASCII. A apresentação deve ser verificada antes de retirar o hífen. Ausência e entrada inválida não produzem valor.
- **FR-005** O CEP deve guardar os oito dígitos como texto, preservar zeros iniciais, comparar valores pelos dígitos e oferecer a apresentação `00000-000` sob solicitação.
- **FR-006** O consumo em Java e Kotlin deve observar as mesmas formas aceitas, preservação, igualdade e apresentação. Os diagnósticos de município e CEP devem omitir as entradas.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Quem consome** Aplicações Java e Kotlin que transportam campos municipais e postais.
- **Ponto de extensão** O consumidor escolhe seu catálogo municipal ou postal, quando necessário, e fornece o nome do município a partir da fonte que preferir.
- **Compatibilidade** Mudança aditiva. O código municipal estrutural e a busca atual de UF preservam seu contrato.

### Key Entities *(include if feature involves data)*

- **Município** Associação imutável entre código e nome recebido, com UF derivada.
- **Código municipal** Valor estrutural de sete dígitos, com prefixo de UF conforme a Spec 005.
- **CEP** Valor estrutural de oito dígitos com forma canônica textual e uma apresentação com hífen.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Os quatro cenários municipais aceitam ou rejeitam integralmente os dados conforme os resultados descritos, inclusive preservação de nome e ausência de UF.
- **SC-002** As duas apresentações válidas do CEP convergem para um único valor de oito dígitos. A apresentação canônica de oito dígitos e a com hífen conservam todos os zeros do exemplo.
- **SC-003** Todos os casos-limite de CEP especificados têm resultado determinístico. As entradas rejeitadas estão ausentes dos diagnósticos.
- **SC-004** As duas histórias são reproduzíveis com resultados equivalentes pelos dois públicos consumidores.

## Assumptions

- A referência de prefixos é a da Spec 005. O IBGE documenta sete dígitos e o prefixo federativo de dois dígitos.
- Os Correios documentam oito dígitos e exemplificam o hífen após o quinto. ASCII, aceitação das duas formas exatas, política de espaços e igualdade são escolhas de contrato. A [pesquisa](research.md) distingue a evidência de cada escolha.
- Atribuição, existência, vigência, dígito verificador municipal e conferência do vínculo entre município, CEP e endereço pertencem aos catálogos escolhidos pelo consumidor.
