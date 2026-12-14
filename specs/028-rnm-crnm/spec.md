# Feature Specification: Registro Nacional Migratório e Carteira de Registro Nacional Migratório

**Feature Branch**: `feature/028-rnm-crnm`
**Created**: 2026-11-28
**Status** Documentação aprovada. Implementação depende da Spec 022 e aguarda autorização.
**Input**: Representar o RNM em formas compacta e impressa, preservar a validade declarada da CRNM e manter o RNE histórico identificado pela fonte.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Interpretar o RNM (Priority: P1)

Como responsável por importar documentos migratórios, quero ler RNM impresso e compacto e obter o mesmo identificador.

**Why this priority** O MJSP documenta como o número aparece na frente da CRNM. [Pesquisa](research.md#fontes-de-estrutura-e-validade)

**Independent Test** Importar `A001234-Z` e `A001234Z`, comparar os valores e pedir a forma de exibição.

**Acceptance Scenarios**

1. **Dados** `A001234-Z` e `A001234Z` como RNM, **quando** interpretados, **então** representam o mesmo valor compacto e a forma impressa explícita é `A001234-Z`.
2. **Dado** um hífen deslocado, duas ocorrências do hífen ou um caractere fora do alfabeto ASCII previsto, **quando** interpretado, **então** o valor é rejeitado antes de qualquer remoção de separador.

---

### User Story 2 - Registrar a validade da CRNM (Priority: P2)

Como responsável por uma carteira migratória, quero conservar a validade que a carteira declara com o RNM, para consultar a informação sem inferir duração da residência.

**Why this priority** O folheto do MJSP apresenta validade do cartão e prazo de residência em campos diferentes. [Folheto](https://www.gov.br/mj/pt-br/assuntos/seus-direitos/refugio/integracao-local/anexos/220224_folder_crnm_web_paginas_espelhadas.pdf)

**Independent Test** Comparar CRNMs com o mesmo RNM e conferir vigência finita, vigência ausente, vigência expressamente sem fim e limites fornecidos incoerentes.

**Acceptance Scenarios**

1. **Dada** uma CRNM com início e vencimento declarados e residência indeterminada na fonte, **quando** consultada a carteira, **então** o vencimento declarado permanece finito.
2. **Dada** uma CRNM cuja validade se perdeu na importação, **quando** consultada, **então** fica explícita a ausência. Uma declaração expressamente sem fim conserva o início sem término.
3. **Dados** início e fim iguais, **quando** a vigência é registrada, **então** ela inclui só aquele dia. Se houver fim anterior ao início, fim isolado ou início isolado sem indicação expressa de validade sem termo, o consumidor rejeita os limites antes de criar uma CRNM e preserva a linha, sem reproduzir a data.

---

### User Story 3 - Preservar a identificação do RNE antigo (Priority: P3)

Como responsável por uma matrícula ou migração histórica, quero manter o rótulo RNE original mesmo quando seu texto se parece com RNM.

**Why this priority** A CVU/UEM distingue RNE, CRNM e documento provisório na identificação de candidatos estrangeiros. A DAA prevê RNM na matrícula Sisu. [Manual CVU](https://www.vestibular.uem.br/manuais/manual_candidato_62.pdf)

**Independent Test** Importar duas linhas com o mesmo texto sintético e tipos de origem RNM e RNE.

**Acceptance Scenarios**

1. **Dado** o texto `A001234-Z` rotulado como RNE histórico, **quando** migrado no exemplo de consumo, **então** seu tipo e texto são mantidos como fornecidos pela origem. A linha rotulada como RNM segue a gramática própria.
2. **Dados** uma linha DPRNM, uma com rótulo desconhecido e outra sem rótulo, **quando** importadas, **então** o consumidor conserva o literal de todas e o tipo informado ou ausente, sem construir RNM ou CRNM por inferência.

### Edge Cases

- O prefixo exige letra ASCII maiúscula e o sufixo aceita somente dígito ASCII ou letra ASCII maiúscula. Espaços, caixa baixa, dígitos não ASCII e outros separadores são rejeitados.
- Nulo ou vazio indicam ausência do número. Espaços, quebra final, caracteres fora de ASCII, caixa baixa e apresentação inválida produzem erro estrutural. O dígito ou letra final é apenas conferido quanto à forma. A presença de hífen na penúltima posição independe dos zeros iniciais.
- Falta de vigência preserva a ausência. Início isolado sem declaração de validade sem termo, fim isolado, fim anterior ao início, declaração sem termo sem início ou declaração sem termo com fim são incoerentes. A montagem rejeita esses dados sem substituir uma origem incompleta por validade desconhecida.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Interpretar um prefixo de letra ASCII maiúscula, seis dígitos ASCII e um sufixo ASCII alfanumérico maiúsculo. Aceitar exatamente a forma compacta ou um hífen imediatamente antes do sufixo.
- **FR-002** Preservar zeros e oferecer a forma compacta e a apresentação impressa de maneira explícita. Limitar a conferência ao formato.
- **FR-003** Compor a CRNM com o RNM e a vigência declarada opcional. Distinguir ausência, intervalo fechado com os limites inclusivos e início com declaração expressa de validade sem termo. No exemplo, rejeitar antes da composição início isolado sem essa indicação, fim sem início, fim anterior ao início e declaração sem termo sem início ou acompanhada de fim. O diagnóstico omite as datas e limites iguais formam vigência de um dia.
- **FR-004** Demonstrar em um exemplo que o RNE histórico permanece um campo da fonte com tipo e valor originais, sem conversão automática para RNM. O prazo de residência não determina a validade da CRNM. Rótulo ausente, desconhecido ou de documento provisório preserva o texto na aplicação para tratamento próprio.
- **FR-005** Ocultar números e metadados pessoais em representações padrão e nos diagnósticos da biblioteca. Dar acesso à apresentação integral somente por operação explícita.
- **FR-006** Oferecer o mesmo comportamento observável a consumidores Java e Kotlin.

### API Consumers and Extensibility *(include if the change touches public API)*

- Equipes que mantêm cadastros, integram documentos históricos ou precisam consultar validade declarada em aplicações Java e Kotlin.
- O consumidor escolhe o perfil aplicável pela origem e pode acrescentar a própria regra e apresentação explícita. A API é aditiva.

### Key Entities *(include if feature involves data)*

- **Registro Nacional Migratório (Rnm)**. Número do registro em forma compacta e apresentação com hífen.
- **Carteira de Registro Nacional Migratório (Crnm)**. Credencial com RNM e eventual vigência declarada. O Documento Provisório de Registro Nacional Migratório (DPRNM) fica fora do tipo Crnm.
- **RNE histórico**. Rótulo e valor do documento na origem, preservados pela integração de exemplo.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** As duas representações aceitas de um mesmo RNM produzem um valor equivalente e recuperam zeros e letra final.
- **SC-002** Os casos distintos de sufixo dígito e letra são aceitos, e os três casos de hífen a mais, fora de posição ou substituído por outro separador são rejeitados.
- **SC-003** Os três estados de vigência permanecem distinguíveis e limites iguais formam um dia. Rejeitar início isolado sem indicação de validade sem termo, fim isolado e fim anterior ao início sem expor os dados. O prazo de residência indeterminado preserva o vencimento finito da carteira. O exemplo mantém RNE e RNM distintos mesmo com textos iguais e conserva o literal para DPRNM, rótulo desconhecido e rótulo ausente. A inconsistência de datas impede a criação da CRNM.
- **SC-004** Em todos os casos de aceitação e rejeição, a representação padrão e os diagnósticos próprios da biblioteca omitem os dados dos documentos. Uma solicitação explícita recupera o número integral com os zeros preservados.
- **SC-005** Os consumidores Java e Kotlin obtêm os mesmos resultados para um identificador aceito, uma forma rejeitada e uma consulta de vigência declarada, inclusive no vencimento.

## Assumptions

- A origem identifica o tipo de documento. Em caso de ambiguidade, o fluxo consumidor conserva o dado original e pede os metadados de que precisa.
- A consulta temporal usa datas civis explícitas e o contrato compartilhado de [Vigências](../022-vigencias/spec.md). As amostras são sintéticas.
- A interpretação estrutural e a consulta a datas declaradas operam localmente. Autenticidade, status cadastral e aceitação institucional dependem do consumidor.
- O alcance das fontes normativas, técnicas e da demanda institucional está registrado na [pesquisa](research.md).
