# Feature Specification: Spec 017 — Datas e competências

**Feature Branch**: `feature/017-datas-competencias`
**Created**: 2026-11-28
**Status**: Artefatos revisados e prontos para implementação
**Input**: Interpretar e emitir datas civis, competências e anos de referência em formatos exigidos por arquivos brasileiros. Projetar competência para os campos numéricos do MIT.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Conferir datas de arquivo (Priority: P1)

Quem importa uma declaração ou planilha institucional precisa escolher a apresentação da data para aceitar somente datas civis existentes.

**Why this priority**: Os leiautes usam apresentações distintas e uma correção automática pode mudar o significado do registro.

**Independent Test**: Ler e escrever o campo de data de um fragmento sintético de admissão ou docente, sem os demais dados da declaração.

**Acceptance Scenarios**

1. **Dado** a data de 29 de fevereiro de 2024, **quando** ela for lida e emitida nas apresentações AAAA-MM-DD e DDMMAAAA, **então** 2024-02-29 e 29022024 devem representar a mesma data.
2. **Dado** 29022025 no perfil DDMMAAAA, **quando** o consumidor conferir a data, **então** a entrada deve ser rejeitada sem ajuste para outro dia.

---

### User Story 2 - Preservar competência e ano (Priority: P2)

Quem trata apurações e históricos precisa transitar entre o mês de referência e as representações exigidas pelo arquivo.

**Why this priority**: A competência é a unidade compartilhada com vigência e consolidação fiscal.

**Independent Test**: Conferir dois pares de competências na virada de ano, uma no formato com hífen e outra no compacto, e um ano de referência.

**Acceptance Scenarios**

1. **Dado** dezembro de 2024 e janeiro de 2025, **quando** o consumidor ler 2024-12 e 202501 nos perfis correspondentes, **então** a emissão nas apresentações escolhidas deve preservar mês e ano.
2. **Dado** 202501 como inteiro e 202513 como inteiro, **quando** as entradas forem interpretadas, **então** somente a primeira deve produzir uma competência (janeiro de 2025).
3. **Dado** um ano de referência apresentado como 2025, **quando** o consumidor ler e emitir no perfil AAAA, **então** o valor deve preservar 2025.

---

### User Story 3 - Preparar o período do MIT (Priority: P3)

Quem produz dados de apuração fiscal precisa extrair o mês e o ano da competência para os dois campos da declaração.

**Why this priority**: A extração elimina regras duplicadas em exportadores.

**Independent Test**: Usar abril de 2025 para conferir as duas saídas numéricas, fora de qualquer envio.

**Acceptance Scenarios**

1. **Dado** a competência de abril de 2025, **quando** o consumidor projetar os campos do MIT, **então** o mês deve ser 4 e o ano deve ser 2025.

---

### Edge Cases

- Largura fixa, separadores exatos e dígitos ASCII. Entradas com espaço, sinal, apresentação diferente, campo vazio ou ausente são rejeitadas.
- Datas impossíveis, ano zero, anos acima de 9999 e meses fora de 01–12 são rejeitados. 0001 e 9999 pertencem à faixa textual.
- Competência numérica requer seis dígitos. Janeiro de 0001 pode ser emitido como 000101 no perfil textual; a conversão inteira desse período deve ser rejeitada.
- A projeção do MIT exige ano numérico de quatro dígitos. Um valor fora do domínio da apresentação produz erro, sem exposição do campo original.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Disponibilizar leitura e escrita estritas de AAAA-MM-DD e DDMMAAAA para datas válidas no calendário civil.
- **FR-002** Ler e emitir estritamente AAAA-MM e AAAAMM para competência e AAAA para ano de referência. Preservar o mês, o ano e a ordem cronológica após a interpretação.
- **FR-003** Converter competência inteira de seis dígitos nos dois sentidos para anos de 1000 a 9999. Projetar o mês e o ano numéricos para o MIT na mesma faixa de anos.
- **FR-004** Exigir a apresentação escolhida pelo consumidor. Sinalizar entradas inválidas ou ausentes sem inferir formato, completar campo ou ajustar valor. Nenhum diagnóstico reproduz a entrada original ou sua apresentação.
- **FR-005** Entregar os mesmos formatos, resultados e limites para consumidores Java e Kotlin, com uma integração de exemplo para dados de arquivo.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Consumidores.** Importadores e exportadores de cadastros, apurações e registros institucionais em Java e Kotlin.
- **Extensão.** O consumidor escolhe o perfil por campo e compõe as conversões de data e competência na própria integração.
- **Compatibilidade.** Entrega aditiva, preservando os consumidores das funções existentes.

### Key Entities *(include if feature involves data)*

- **Data civil.** Dia, mês e ano em uma apresentação de arquivo.
- **Competência.** Mês e ano de referência, com formas textual e inteira.
- **Ano de referência.** Ano civil separado da competência.
- **Período do MIT.** Mês e ano numéricos separados para o campo de apuração.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Duas apresentações recuperam a mesma data bissexta e rejeitam a data não bissexta correspondente.
- **SC-002** As cinco apresentações voltam ao mesmo valor após leitura e emissão. Pelo menos uma entrada de largura incorreta e uma entrada incompatível são rejeitadas por apresentação.
- **SC-003** Dezembro de 2024 precede janeiro de 2025 em ambas as apresentações de competência. Rejeitar meses 00 e 13, a apresentação abreviada `2025-1` e os inteiros `99912` e `1000000`.
- **SC-004** O exemplo do MIT apresenta o par 4 e 2025 e os exemplos reproduzem os mesmos resultados em ambos os pontos de consumo.

## Assumptions

- O calendário civil usado é o ISO gregoriano proléptico, ano 0001 a 9999 nos textos. O ano mínimo para o inteiro AAAAMM é 1000.
- A correspondência com a vigência por competência será demonstrada na Spec 022.
- Datas, códigos e dados dos exemplos são sintéticos. Hora, fuso, envio da declaração e política tributária pertencem à aplicação.

A [pesquisa](research.md) registra a evidência e o alcance de cada regra.
