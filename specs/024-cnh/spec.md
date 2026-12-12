# Feature Specification: Registro nacional e validade declarada da CNH

**Feature Branch**: `feature/024-cnh`
**Created**: 2026-11-28
**Status**: Documentação aprovada · implementação condicionada à 022
**Input**: Interpretar o número de registro da CNH e conservar as datas declaradas da credencial.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Importar o registro nacional (Priority: P1)

Como responsável por importar habilitações, quero distinguir o número do condutor dos códigos da via ou do formulário, para conciliar as emissões do mesmo registro.

**Why this priority** A Resolução CONTRAN nº 1.020/2025, art. 10, identifica cada campo e seu alcance. [Resolução](https://www.gov.br/transportes/pt-br/assuntos/transito/conteudo-contran/resolucoes/Resolucao10202025.pdf)

**Independent Test** Interpretar `00123456789` como registro e tentar interpretar um formulário Renach iniciado pela UF.

**Acceptance Scenarios**

1. **Dado** o campo declarado como registro com `00123456789`, **quando** interpretado, **então** são preservados os 11 dígitos e os dois zeros à esquerda.
2. **Dado** o campo `PR123456789` ou um número com dez dígitos, **quando** informado no perfil de registro, **então** o perfil rejeita o formato sem sugerir conversão de Renach ou espelho.

---

### User Story 2 - Registrar as datas da via (Priority: P2)

Como responsável por comparar duas vias, quero manter emissão e vencimento declarados para dar a cada via o próprio intervalo.

**Why this priority** A validade da habilitação está ligada ao exame. A UEM também admite a CNH em fluxos de identificação. [Pesquisa](research.md#fontes-de-estrutura-e-validade)

**Independent Test** Montar duas vias sintéticas do mesmo registro e conferir a data exata de término e a ausência em uma fonte parcial.

**Acceptance Scenarios**

1. **Dados** o mesmo registro e vias com emissões e vencimentos diferentes, **quando** comparadas, **então** o registro coincide e as datas de cada via são preservadas.
2. **Dada** a emissão em 05/06/2025 e vencimento em 04/06/2028, **quando** consultada em 04/06/2025, 05/06/2025, 04/06/2028 e 05/06/2028, **então** a véspera e o dia seguinte ficam fora e as duas pontas ficam dentro.
3. **Dada** somente a data de emissão, **quando** consultada a vigência na véspera, no dia da emissão ou no dia seguinte, **então** a informação de intervalo declarado permanece ausente nos três casos. A data de emissão continua disponível.
4. **Dado** vencimento anterior à emissão ou emissão ausente, **quando** composta a CNH, **então** a entrada é rejeitada sem expor as datas.

---

### User Story 3 - Distinguir registro, vigência e aceitação (Priority: P3)

Como responsável por aceitar documentos de identificação, quero tratar forma e datas declaradas como dados de entrada para aplicar os critérios do meu processo.

**Why this priority** O Manual da CVU exige foto e condições próprias de apresentação para a prova. [Evidência](research.md#consumo-na-uem)

**Independent Test** Conferir um número correto pela forma e uma via com data fora do intervalo, sem inferir situação do condutor.

**Acceptance Scenarios**

1. **Dada** uma CNH estruturalmente aceita e uma data posterior ao vencimento declarado, **quando** consultada a vigência, **então** o resultado informa que a data está fora. A decisão sobre aceitar o documento em um processo ou permitir dirigir continua com o consumidor.
2. **Dadas** vias sintéticas na faixa da Deliberação CONTRAN 279/2026, **quando** consultadas as bordas da janela do ato com estado externo explícito, **então** a política do exemplo distingue aplicação, exclusão e insuficiência de dados. O vencimento declarado permanece igual.

### Edge Cases

- Nulo, campo vazio, tamanhos 10 e 12, espaço, sinal, pontuação, letra ou dígito Unicode ficam fora do perfil.
- Emissão igual ao vencimento representa um único dia. Informação de vencimento anterior à emissão é incoerente e gera erro sem expor as datas.
- Um campo numérico de 11 posições só recebe o tratamento quando a origem o identifica como registro nacional. Eventual recuperação de zeros perdidos exige evidência da fonte e é decisão do consumidor.

## Clarifications

### Sessão 2026-12-12

- Interpretar o campo identificado pela origem como registro nacional. O perfil estrutural aceita repetições, incluindo onze zeros, e conserva os dois DVs informados como parte do texto.
- Emissão sem vencimento mantém a validade declarada desconhecida. Duas datas produzem vigência fechada, inclusive quando o vencimento é o máximo representável.
- A prorrogação é exercitada em um histórico do consumidor com edição, data e revisão explícitas. A situação externa é a da data consultada.
- A vigência da via usa emissão como início por decisão de modelagem das datas declaradas. Uma consulta anterior à emissão daquela via fica fora do intervalo da via.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Aceitar exatamente 11 dígitos ASCII no perfil do registro nacional. Preservar zeros e conferir exclusivamente a estrutura.
- **FR-002** Compor a CNH com o registro e a data de emissão declarada. Guardar vencimento quando informado, com limites inclusivos, e rejeitar intervalo invertido.
- **FR-003** Representar vencimento desconhecido como ausência de intervalo declarado em qualquer data consultada. Conservar a data de emissão sem estimar prazo por idade ou exame.
- **FR-004** Manter registro nacional, espelho e formulário Renach como campos distintos de origem. Neste incremento o valor estruturado corresponde ao registro nacional.
- **FR-005** Ocultar números e metadados pessoais em representações padrão e nos diagnósticos da biblioteca. Dar acesso à apresentação integral somente por operação explícita.
- **FR-006** Oferecer o mesmo comportamento observável a consumidores Java e Kotlin.
- **FR-007** Demonstrar a prorrogação de uma edição determinada na aplicação consumidora, com data de referência e dados externos explícitos. Preservar as datas e a validade declarada durante a avaliação.

### API Consumers and Extensibility *(include if the change touches public API)*

- Equipes que mantêm cadastros, integram documentos históricos ou precisam consultar validade declarada em aplicações Java e Kotlin.
- O consumidor escolhe o perfil aplicável pela origem e pode acrescentar a própria regra e apresentação explícita. A API é aditiva.

### Key Entities *(include if feature involves data)*

- **Registro nacional (RegistroCnh)**. Identifica o prontuário, com 11 dígitos ASCII no perfil adotado.
- **Carteira Nacional de Habilitação (Cnh)**. Via que contém registro, emissão e eventual vencimento declarado.
- **Número do espelho e número do formulário Renach**. Identificadores distintos de entrada, fora do perfil de registro nacional.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** O campo aceito preserva os 11 dígitos. Texto só com espaços é formato inválido. São rejeitados os casos com dez e doze posições, formulário Renach com sigla, letra, sinal ou dígito não ASCII.
- **SC-002** As quatro consultas na véspera, no primeiro dia, no último e no dia posterior dão dois resultados dentro e dois fora. Um intervalo com datas iguais contém apenas um dia. Um intervalo invertido ou sem emissão é rejeitado.
- **SC-003** O caso de prazo declarado inferior a dez anos preserva exatamente o vencimento recebido, e as três consultas com emissão e sem vencimento devolvem ausência de intervalo declarado.
- **SC-004** Em todos os casos de aceitação e rejeição, a representação padrão e os diagnósticos próprios da biblioteca omitem os dados dos documentos. Uma solicitação explícita recupera o número integral com os zeros preservados.
- **SC-005** Os consumidores Java e Kotlin obtêm os mesmos resultados para um identificador aceito, uma forma rejeitada e uma consulta de vigência declarada, inclusive no vencimento.

- **SC-006** Em Java e Kotlin, a consulta na revisão com o ato em 09/12/2026 de uma via com vencimento declarado em 08/12/2026 e sem suspensão ou cassação entra no recorte da prorrogação e continua fora da validade declarada. Consultas e vencimentos nas bordas, estado ausente, suspensão e cassação seguem a matriz de pesquisa.

## Fora do escopo

O perfil cobre apresentação do registro e datas da via. Cálculo de DV, autenticidade, situação cadastral e direito de dirigir pertencem a outros processos. A regra opcional do consumidor pode complementar a verificação estrutural.

## Assumptions

- A origem identifica o tipo de documento. Em caso de ambiguidade, o fluxo consumidor conserva o dado original e pede os metadados de que precisa.
- A consulta temporal usa datas civis explícitas e o contrato compartilhado de [Vigências](../022-vigencias/spec.md). As amostras são sintéticas.
- A interpretação estrutural e a consulta a datas declaradas operam localmente. Autenticidade, status cadastral e aceitação institucional dependem do consumidor.
- O alcance das fontes normativas, técnicas e da demanda institucional está registrado na [pesquisa](research.md).
