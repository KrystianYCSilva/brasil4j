# Feature Specification: Número único de processo CNJ

**Feature Branch** `feature/027-processo-cnj`

**Created** 2026-11-28

**Status** Documentação aprovada. Implementação aguarda autorização.

**Input** Conferir número único do CNJ e exemplificar a diferença entre o número judicial e a referência de conciliação de 15 posições no S-2500.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Interpretar número judicial com DV (Priority: P1)

Uma pessoa que importa processos aceita a forma compacta ou exatamente a apresentação do CNJ.

**Why this priority** Impede a perda de zeros e a troca de posição dos dígitos ao transferir referências.

**Independent Test** Interpretar o mesmo vetor em ambas as formas e uma variante de DV divergente.

**Acceptance Scenarios**

1. **Dado** `0000123-08.2026.5.02.0001` e `00001230820265020001`, **quando** a pessoa interpretar ambos os campos, **então** ambos produzem o mesmo valor, com DV `08` entre sequência e ano.
2. **Dado** `0000123-00.2026.5.02.0001`, **quando** a pessoa pedir a mesma conferência, **então** recebe rejeição por DV divergente.
3. **Dados** `0000214-98.2026.5.02.0001` e a variante com `01` no DV, **quando** conferidos, **então** somente a forma com `98` é aceita. A equivalência de restos não substitui a comparação com o DV calculado.

---

### User Story 2 - Reutilizar os campos da numeração (Priority: P2)

Uma equipe de conciliação usa a forma completa ou lê os seis agrupamentos sem mudar seus zeros.

**Why this priority** Ajuda a preservar a rastreabilidade ao transferir o número entre sistemas.

**Independent Test** Decompor um vetor e reconstruir a sua apresentação integral.

**Acceptance Scenarios**

1. **Dado** `00001230820265020001`, **quando** o consumidor pedir os campos e a apresentação, **então** recebe sequência `0000123`, DV `08`, ano `2026`, segmento `5`, tribunal `02` e unidade `0001`, e a máscara completa.
2. **Dado** a mesma entrada, **quando** o consumidor registrar somente o diagnóstico padrão, **então** os 20 algarismos não são expostos.

---

### User Story 3 - Distinguir as origens do S-2500 (Priority: P3)

Uma pessoa que importa dados trabalhistas lê o código de origem para decidir se o campo é um número judicial ou uma referência de conciliação.

**Why this priority** Evita submeter a referência de CCP/NINTER ao módulo 97 do CNJ.

**Independent Test** Usar três fragmentos sintéticos do S-2500, um por origem prevista, e um fragmento de controle com código desconhecido.

**Acceptance Scenarios**

1. **Dado** origem `1` (Justiça do Trabalho) ou `3` (Justiça Comum) e `nrProcTrab` com 20 algarismos, **quando** o consumidor processar o fragmento de processo judicial, **então** pode interpretar o campo como número CNJ. O exemplo exige a forma compacta antes de chamar o parser.
2. **Dada** a origem `2` e `nrProcTrab` com 15 algarismos, **quando** o consumidor processar o fragmento de conciliação, **então** conserva o campo literal no fluxo da conciliação. Em um teste de controle, o parser CNJ rejeita essa largura.
3. **Dada** uma origem desconhecida, **quando** o consumidor processar o fragmento de controle, **então** conserva a origem e a referência literais e encaminha para tratamento da aplicação.
4. **Dada** uma origem judicial com campo ausente, pontuado ou com DV incorreto, **quando** o consumidor processar o fragmento, **então** o fluxo judicial devolve a falha correspondente. Origem ausente fica sem classificação para tratamento da aplicação.

### Edge Cases

- Forma canônica de 20 algarismos ou máscara completa. Entrada com supressão de zeros, pontuação parcial, espaços, largura divergente ou dígitos Unicode é rejeitada pelo perfil.
- Um DV de um algarismo é representado com zero inicial na posição original. Uma entrada que desloca os dois dígitos para o fim não recebe rearranjo automático.
- Nulo e vazio representam ausência. Espaços, sinais, dígitos Unicode e quebra de linha final resultam em formato inválido. Divergência de DV em formato aceito produz rejeição própria.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Interpretar 20 algarismos ASCII contínuos ou a máscara exata `NNNNNNN-DD.AAAA.J.TR.OOOO`; preservar zeros e a posição do DV na forma canônica.
- **FR-002** Conferir o DV conforme o Anexo VIII da Resolução CNJ 65/2008, deslocando os dois dígitos para o final com valor `00` para o cálculo de `98 − (base mod 97)`, com dois algarismos de resultado, e comparando com as posições 8–9 originais.
- **FR-003** Expor os seis campos textuais e oferecer a máscara completa mediante solicitação explícita.
- **FR-004** Distinguir ausência, formato inválido e divergência de DV. O formato é conferido antes do DV. Ocultar o identificador no texto padrão e em diagnósticos.
- **FR-005** Demonstrar em Java e Kotlin, com fragmentos S-2500, a decisão por origem. Os códigos `1` e `3` usam a interpretação judicial. A referência de 15 algarismos de CCP/NINTER tem origem `2` e segue um fluxo próprio. Um código desconhecido e a referência correspondente são conservados para decisão da aplicação.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Who consumes it** Integrações jurídicas e trabalhistas, importadores de eventos e sistemas que recebem números de processos, em Java e Kotlin.
- **Extension point** O consumidor pode compor políticas que verificam seus recortes de ramo, tribunal, unidade ou período depois da conferência nativa.
- **Compatibility** Mudança aditiva. Os contratos publicados continuam com os mesmos valores aceitos, rejeições e apresentações.

### Key Entities *(include if feature involves data)*

- Número único de processo CNJ · sequência, DV, ano, segmento, tribunal e unidade de origem.
- Origem de processo no S-2500 · informa ao consumidor se `nrProcTrab` representa processo judicial ou conciliação.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Dois vetores com DVs distintos, incluindo um DV com zero inicial, conservam o mesmo canônico ao serem lidos em suas duas apresentações.
- **SC-002** As variantes de DV divergente, truncamento e máscara parcial recebem a rejeição esperada. Para os pares congruentes `98/01`, `02/99` e `97/00`, o campo com o primeiro DV é aceito e o segundo é rejeitado.
- **SC-003** Os três casos de origem do S-2500 são encaminhados aos respectivos fluxos judicial ou de conciliação. A referência de 15 posições não é interpretada como processo CNJ. Origem desconhecida fica preservada para decisão do consumidor.
- **SC-004** O exemplo judicial preserva os seis campos e recupera a máscara completa mediante solicitação explícita.
- **SC-005** Java e Kotlin apresentam as mesmas categorias para ausência, formato inválido e DV divergente. O texto padrão, o resultado e a mensagem de exceção da biblioteca ocultam a inscrição.

## Assumptions

- O perfil de entrada exige todos os zeros do campo mesmo quando um sistema de consulta pode ocultá-los na exibição.
- O recorte confere apresentação e DV; consulta de existência, listas oficiais de ramos, tribunais e unidades, ou validação completa do S-2500 pertencem à integração.
- A [pesquisa de proveniência e vetores](research.md) registra as versões e o alcance das fontes primárias.
