# Feature Specification: Passaporte brasileiro comum e validade declarada

**Feature Branch**: `feature/029-passaporte`
**Created**: 2026-11-28
**Status** Documentação aprovada. Implementação aguarda autorização e as dependências planejadas.
**Input**: Conferir a forma do passaporte brasileiro comum, representar a vigência declarada e preservar o campo geral de documentos do Censo.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Interpretar o número do passaporte comum (Priority: P1)

Como responsável por importar dados de viagem, quero preservar a série e os seis algarismos na leitura do passaporte brasileiro comum.

**Why this priority** A Polícia Federal descreve a estrutura do número no campo da página de identificação. [Pesquisa](research.md#fontes-de-estrutura-e-validade)

**Independent Test** Interpretar o exemplo sintético `AB001234` e suas variantes com minúsculas, caracteres não ASCII e espaços.

**Acceptance Scenarios**

1. **Dado** `AB001234` como número declarado de passaporte brasileiro comum, **quando** interpretado, **então** a série e todos os zeros permanecem nos mesmos lugares.
2. **Dado** `AB-001234`, `ab001234` ou `AB０01234`, **quando** interpretado, **então** o perfil rejeita a forma sem converter caracteres ou expor o valor.

---

### User Story 2 - Conservar as datas da caderneta (Priority: P2)

Como responsável por registrar uma caderneta, quero conservar a validade declarada, para que a consulta corresponda às datas recebidas.

**Why this priority** A IN DG/PF 173/2020 prevê reduções e exceções. O período do exemplo é aquele declarado na caderneta. [IN PF](https://www.gov.br/pf/pt-br/assuntos/passaporte/legislacao/instrucao-normativa-173)

**Independent Test** Registrar uma caderneta sintética com validade reduzida no exemplo e outra com dados de validade ausentes.

**Acceptance Scenarios**

1. **Dados** início e vencimento declarados, **quando** consultado o vencimento e o dia posterior a ele, **então** o primeiro pertence à validade declarada e o segundo fica fora.
2. **Dada** uma entrada com número e dados de validade desconhecidos, **quando** composta a credencial, **então** a vigência fica explícita como ausente.
3. **Dado** um fim anterior ao início, apenas uma das datas ou uma declaração explícita de validade sem termo, **quando** informada como vigência do passaporte comum, **então** o fluxo rejeita a declaração antes de criar uma credencial e preserva o dado para correção. O diagnóstico omite o dado. Datas iguais formam um intervalo de um dia.

---

### User Story 3 - Preservar o campo de documento do Censo (Priority: P3)

Como responsável por importar o Censo Superior, quero aplicar a gramática brasileira só quando conheço tipo, categoria e país emissor para preservar os outros documentos aceitos no campo geral.

**Why this priority** O Inep prevê documentos diferentes no campo geral de aluno estrangeiro sem CPF. O exemplo usa metadados separados do registro do Censo. [Evidência](research.md#consumo-na-uem-e-no-censo)

**Independent Test** Processar seis entradas sintéticas, com variação de conteúdo e metadados de tipo, categoria e país emissor.

**Acceptance Scenarios**

1. **Dado** um registro de exemplo com tipo passaporte, categoria comum e país emissor Brasil declarados, **quando** processado, **então** o perfil brasileiro é aplicado. Se o número é estruturalmente válido, o exemplo obtém o número tipado. Se é inválido, retorna rejeição de formato e conserva o texto original no registro de origem, sem reproduzi-lo no diagnóstico.
2. **Dados** um passaporte estrangeiro, uma identidade, um passaporte brasileiro de categoria não comum e um campo de tipo ou emissor desconhecido, **quando** importados, **então** o campo genérico é preservado literalmente em cada caso, mesmo quando a forma coincide com a brasileira.

### Edge Cases

- Nulo e vazio indicam ausência. Espaço, quebra final, pontuação, letras acentuadas, minúsculas, dígitos de outros alfabetos e tamanho diverso de oito produzem rejeição de apresentação.
- País emissor não é deduzido do país de origem ou da nacionalidade da pessoa. Um número semelhante por si só não seleciona o perfil.
- O intervalo fornecido registra o que foi declarado. Vencimento desconhecido não recebe prazo padrão e a declaração de vigência não dá autorização de viagem.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Conferir duas letras ASCII maiúsculas seguidas por seis dígitos ASCII no perfil de passaporte brasileiro comum. Preservar o texto canônico e os zeros. Expor série e algarismos como texto.
- **FR-002** Representar a vigência como ausente ou como intervalo finito com início e vencimento inclusivos. Se a fonte tentar declarar vigência com apenas um limite, fim anterior ao início ou sem termo explícito, rejeitar a declaração sem expor o dado. Nenhuma estimativa de vencimento é derivada do número.
- **FR-003** Demonstrar seleção do perfil pela combinação informada de tipo, categoria comum e país emissor Brasil. Preservar literalmente o campo de documento do Censo. Quando o perfil for selecionado e o número estiver ausente ou o formato falhar, devolver a categoria correspondente e conservar a entrada original na origem.
- **FR-004** Restringir o perfil ao passaporte comum brasileiro. Validação do documento estrangeiro, requisitos de viagem e autenticidade pertencem ao fluxo consumidor.
- **FR-005** Ocultar números e metadados pessoais em representações padrão e nos diagnósticos da biblioteca. Dar acesso à apresentação integral somente por operação explícita.
- **FR-006** Oferecer o mesmo comportamento observável a consumidores Java e Kotlin.

### API Consumers and Extensibility *(include if the change touches public API)*

- Equipes que mantêm cadastros, integram documentos históricos ou precisam consultar validade declarada em aplicações Java e Kotlin.
- O consumidor escolhe o perfil aplicável pela origem e pode acrescentar a própria regra e apresentação explícita. A API é aditiva.

### Key Entities *(include if feature involves data)*

- **Número do passaporte comum brasileiro (NumeroPassaporte)**. Série de duas letras e número de seis dígitos.
- **Passaporte (Passaporte)**. Credencial composta pelo número e pela vigência declarada disponível.
- **Documento geral do Censo**. Texto cuja seleção de perfil depende de tipo, categoria e emissor declarados, quando conhecidos.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** O caso válido conserva os oito caracteres e os zeros e permite recuperar série e algarismos. Entradas de caixa, tamanho, separador e alfabeto incorretos são rejeitadas. Letras na parte de dígitos, números em posição de série e um campo só com espaços produzem erro de formato.
- **SC-002** O intervalo finito inclui o próprio vencimento, e a ausência completa mantém a vigência desconhecida. Limites iguais formam um dia. Uma declaração parcial, invertida ou sem termo é rejeitada sem produzir credencial, inclusive quando a indicação sem termo vier sem os dois limites.
- **SC-003** Nos seis casos da demonstração, os dois passaportes comuns brasileiros acionam a conferência. Um produz número tipado e o outro produz rejeição sem perder o campo da origem. O passaporte estrangeiro, a identidade, o passaporte brasileiro de categoria não comum e o campo com metadados desconhecidos conservam o texto sem aplicar o perfil.
- **SC-004** Em todos os casos de aceitação e rejeição, a representação padrão e os diagnósticos próprios da biblioteca omitem os dados dos documentos. Uma solicitação explícita recupera o número integral com os zeros preservados.
- **SC-005** Os consumidores Java e Kotlin obtêm os mesmos resultados para um identificador aceito, uma forma rejeitada e uma consulta de vigência declarada, inclusive no vencimento.

## Assumptions

- O exemplo usa metadados sintéticos que a origem suplementar declara explicitamente. A edição do Censo consultada documenta país de origem do aluno e um campo geral de documento. Em caso de ambiguidade, conserva o campo original.
- A consulta temporal usa datas civis explícitas e o contrato compartilhado de [Vigências](../022-vigencias/spec.md). As amostras são sintéticas.
- A interpretação estrutural e a consulta a datas declaradas operam localmente. Autenticidade, status cadastral e aceitação institucional dependem do consumidor.
- O alcance das fontes normativas, técnicas e da demanda institucional está registrado na [pesquisa](research.md).
