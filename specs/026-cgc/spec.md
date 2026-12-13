# Feature Specification: Cadastro Geral de Contribuintes histórico

**Feature Branch** `feature/026-cgc`

**Created** 2026-11-28

**Status** Documentação aprovada. Implementação aguarda autorização.

**Input** Guardar a inscrição histórica do CGC e o contexto do cartão, com interpretação numérica de CNPJ explicitamente solicitada.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Preservar a inscrição histórica (Priority: P1)

Uma pessoa que digitaliza cadastros guarda o número exatamente como vem no campo completo já extraído, como o CGC da instituição no leiaute histórico do Banco Central.

**Why this priority** Permite representar o dado documental antes da sua aplicação a regras atuais.

**Independent Test** Interpretar dois vetores de 14 dígitos, um com divergência perante o CNPJ moderno.

**Acceptance Scenarios**

1. **Dado** o CGC sintético `00012345678979`, **quando** a pessoa interpretá-lo como campo histórico, **então** os 14 dígitos são preservados, inclusive os zeros iniciais.
2. **Dado** o texto alfanumérico `12ABC34501DE35`, **quando** a pessoa importar o campo como CGC, **então** a entrada é rejeitada pelo formato histórico numérico.
3. **Dados** um campo nulo, um campo vazio e um campo com somente espaços, **quando** interpretados, **então** os dois primeiros produzem ausência e o terceiro produz formato inválido. Os diagnósticos omitem a entrada.

---

### User Story 2 - Solicitar conversão para CNPJ (Priority: P2)

Uma pessoa que reconcilia acervos históricos submete o mesmo número à verificação numérica do CNPJ.

**Why this priority** Permite distinguir compatibilidade matemática da preservação histórica.

**Independent Test** Comparar ao resultado do CNPJ numérico para dois vetores que diferem apenas no DV.

**Acceptance Scenarios**

1. **Dado** o CGC sintético `00012345678978`, **quando** a pessoa solicitar interpretação como CNPJ numérico, **então** recebe um CNPJ com os mesmos 14 dígitos.
2. **Dado** o CGC `00012345678979` de estrutura aceita, **quando** a pessoa solicitar a mesma conversão, **então** recebe a divergência de DV e conserva o valor histórico.

---

### User Story 3 - Preservar a proveniência e as datas declaradas (Priority: P3)

Uma pessoa que mantém o acervo liga o CGC à fonte e às datas de emissão e vencimento informadas no cartão ou na evidência de origem.

**Why this priority** Separa o identificador de uma condição histórica que depende da fonte.

**Independent Test** Comparar registros da mesma inscrição com datas informadas e ausentes, inclusive após a transição cadastral.

**Acceptance Scenarios**

1. **Dado** um cartão digitalizado com data inicial e data final conhecidas, **quando** a pessoa guardar os metadados, **então** a origem e cada data são recuperáveis e o número permanece idêntico.
2. **Dado** um registro com data final anterior à inicial, **quando** a pessoa tentar registrar o intervalo, **então** a inconsistência de metadados é rejeitada separadamente do número.
3. **Dado** um cartão com somente a data de emissão informada, **quando** a pessoa guardá-lo no acervo, **então** a data declarada permanece e o vencimento continua desconhecido.

### Edge Cases

- São rejeitados os campos com letras, dígitos Unicode, separadores, espaços ou largura diferente de 14.
- Um campo aceito estruturalmente, inclusive 14 zeros, pode falhar na interpretação como CNPJ numérico. A falha carrega o motivo do interpretador de CNPJ sem expor o número.
- Quando uma ou ambas as datas documentais são desconhecidas elas permanecem ausentes. Datas iguais são admitidas como intervalo de um dia.
- Datas de origem são informadas pelo consumidor, jamais deduzidas do número.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Interpretar o CGC como 14 dígitos ASCII contínuos, com preservação de todos os dígitos e zeros iniciais.
- **FR-002** Aceitar o CGC pelo formato descrito sem aplicar por padrão a conferência do CNPJ. Campo nulo ou vazio representa ausência. Um campo com somente espaços ou fora da forma numérica representa formato inválido. Aceitar 14 zeros no perfil estrutural.
- **FR-003** Oferecer conversão explicitamente solicitada pelo consumidor com resultado exatamente equivalente à interpretação em modo numérico de CNPJ sobre os mesmos 14 dígitos.
- **FR-004** Representar a origem e as datas declaradas do cartão ou registro em separado do número. A origem é obrigatória. Rejeitar origem vazia ou constituída apenas de espaços e controles ASCII até U+0020. Preservar a origem aceita sem alteração. Cada data é opcional. A data final, quando ambas existem, precisa ser igual ou posterior à inicial. Uma data isolada é preservada como metadado.
- **FR-005** Ocultar inscrição, origem e datas na apresentação padrão dos novos valores e nos diagnósticos. Expor os dados por acesso explícito. A conversão aceita entrega o tipo CNPJ publicado.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Who consumes it** Acervos fiscais, saneamento documental e conciliações históricas cujos consumidores operam em Java ou Kotlin.
- **Extension point** A camada consumidora decide o tratamento das origens documentais, vigências e regras específicas de acervos.
- **Compatibility** Mudança aditiva. Os contratos publicados continuam com os mesmos valores aceitos, rejeições e apresentações.

### Key Entities *(include if feature involves data)*

- CGC · número histórico, em 14 posições.
- Registro documental de CGC · número, origem e datas informadas do cartão ou fonte.
- CNPJ numérico · possível resultado de uma interpretação explícita do texto histórico.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Os vetores sintéticos com final 78, com final 79 e com 14 zeros são preservados. A conversão reproduz o aceite do primeiro e a rejeição dos outros dois pelo parser numérico de CNPJ.
- **SC-002** Os quatro arranjos de presença ou ausência das datas são expressáveis, e o intervalo invertido é rejeitado.
- **SC-003** Nenhuma interpretação ou conversão exige consulta cadastral ou deduz vigência da inscrição.
- **SC-004** Campo nulo e vazio são ausência. Campo com apenas espaços resulta em formato inválido. A origem documental vazia ou composta apenas de espaços impede registrar a proveniência, preservando o identificador estrutural já aceito.

## Assumptions

- O marco de 1º de julho de 1998 contextualiza o cadastro histórico. A aceitação histórica do modelo de cartão tem evidência própria. O consumidor informa datas do registro, sem preenchimento automático pelo marco da transição ou pelo prazo legal.
- A fonte do art. 214 sustenta a manutenção do número na transição e não fixa, isoladamente, a gramática de importação do acervo. A largura numérica de 14 posições é o perfil coberto.
- Existência, vínculo, titularidade e confirmação da migração individual pertencem ao consumidor.
- A [pesquisa de proveniência e vetores](research.md) registra as versões e o alcance das fontes primárias.
