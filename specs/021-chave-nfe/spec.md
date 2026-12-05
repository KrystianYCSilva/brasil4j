# Feature Specification: Chave de acesso NF-e e NFC-e

**Feature Branch** `feature/021-chave-nfe`

**Created** 2026-11-28

**Status** Design revisado com ajustes · confirmação do Claude em andamento

**Input** Interpretar chaves de NF-e e NFC-e com CNPJ de emitente em perfil numérico e alfanumérico e conferir o DV da chave.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Conferir uma chave numérica de NF-e (Priority: P1)

Uma pessoa que importa notas separa os componentes da chave e verifica o dígito do identificador completo.

**Why this priority** Confere a integridade da referência fiscal sem chamada à Sefaz.

**Independent Test** Ler a chave sintética de modelo 55 e, em outra entrada, alterar somente seu último dígito.

**Acceptance Scenarios**

1. **Dado** `35261100012345678978550010000001231000001233`, **quando** o consumidor interpretar no perfil numérico, **então** obtém UF `35`, AAMM `2611`, CNPJ `00012345678978`, modelo `55`, série `001`, número `000000123`, tipo `1`, código `00000123` e DV `3`.
2. **Dada** a mesma entrada com último dígito `4`, **quando** o consumidor conferir a chave, **então** recebe rejeição por DV divergente.
3. **Dada** a chave sintética `35261100012345678979550010000001231000001235` com DV da chave correto e DV do CNPJ incorreto, **quando** conferida, **então** ela é rejeitada por divergência de DV do emitente. Se o DV do emitente e o DV da chave estiverem incorretos, prevalece a indicação de falha no emitente dentro da mesma categoria de DV.

---

### User Story 2 - Conferir o perfil alfanumérico (Priority: P2)

Uma integração migra para o CNPJ alfanumérico e precisa distinguir a base do emitente das parcelas ainda numéricas.

**Why this priority** Permite operar com os dois alfabetos durante a convivência das inscrições.

**Independent Test** Submeter uma chave com letras só no segmento do emitente e depois modificar posição, caixa ou perfil.

**Acceptance Scenarios**

1. **Dado** `35261112ABC34501DE35650010000001231000001238`, **quando** o consumidor escolher o perfil alfanumérico, **então** obtém o modelo `65`, o CNPJ `12ABC34501DE35` e DV da chave `8`.
2. **Dado** a mesma chave, **quando** o consumidor selecionar o perfil numérico ou transferir uma letra para fora da base do emitente, **então** o resultado indica apresentação inválida.

---

### User Story 3 - Usar o campo de chave de um registro fiscal (Priority: P3)

Uma pessoa que processa um trecho de EFD entrega à biblioteca somente o campo extraído do registro C100.

**Why this priority** Mostra a fronteira entre o leiaute da escrituração e a conferência de uma chave isolada.

**Independent Test** Extrair somente o campo 09 de um C100 sintético e conferir o modelo e a chave.

**Acceptance Scenarios**

1. **Dado** um fragmento C100 sintético com `CHV_NFE` numérica, **quando** o consumidor extrair o campo 09 e interpretar seu conteúdo, **então** obtém os componentes da chave, incluindo modelo 55, sem declarar a escrituração válida.

### Edge Cases

- Ausência, comprimento diferente de 44, separadores, espaços, Unicode e minúsculas produzem rejeição. Nunca se remove um prefixo `NFe` de XML implicitamente.
- As posições 7–18 são a base do CNPJ. Mesmo em perfil alfanumérico, as posições 19–20 e as demais parcelas, incluindo o último DV, usam dígitos ASCII.
- Modelo fora de `55` e `65`, CNPJ com DV divergente e chave com DV divergente são inconformidades testáveis.
- AAMM segue textual, sem inferência de século. Os campos UF e mês são expostos sem validar catálogo ou calendário. As regras cadastrais e as relações entre componentes e dados da nota são decididas pelo consumidor.

## Clarifications

### Sessão 2026-12-04

- A chave representa um identificador documental e compõe o `Cnpj` inteiro já interpretado. A validação do emitente usa o perfil correspondente do parser de CNPJ publicado, incluindo a rejeição de 14 zeros da política da biblioteca. O DV global aplica a regra própria da chave.
- A escolha do perfil da chave é obrigatória. Cada perfil valida os dois DVs do emitente e o DV global. O perfil alfanumérico aceita também o vetor de base numérica já coberto pelo parser de CNPJ.
- Uma rejeição por DV mantém a categoria compartilhada. O código simbólico `DV_EMITENTE` ou `DV_CHAVE` indica qual etapa falhou sem transportar o campo de origem.
- A conferência da chave é local. O C100 da EFD 3.2.2 é um exemplo numérico de extração do campo e preserva o recorte do guia, que inclui validações adicionais da escrituração.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Exigir exatamente 44 posições ASCII na forma contínua. O perfil numérico exige que todas sejam dígitos; o alfanumérico permite `A–Z` também nas posições 7–18. Ambos aceitam bases numéricas nessas posições.
- **FR-002** Expor, na ordem do leiaute: UF (2), AAMM (4), CNPJ (14), modelo (2), série (3), número (9), tipo de emissão (1), código numérico (8) e DV próprio (1). Preservar os componentes como informados e limitar os modelos a 55 e 65.
- **FR-003** Após conferir a apresentação e o modelo, interpretar o CNPJ do emitente no perfil selecionado e conferir seus dois dígitos verificadores. Rejeitar CNPJ inválido mesmo quando o DV da chave estiver correto. A conferência do emitente precede a do DV da chave.
- **FR-004** Conferir separadamente o último DV da chave mediante módulo 11 da NF-e sobre as primeiras 43 posições, pesos 2 a 9 da direita para a esquerda com reinício e conversão ASCII menos 48. Restos 0 e 1 produzem DV 0; os demais, 11 menos resto.
- **FR-005** Distinguir ausência, formato inválido e divergência de DV. Divergências do emitente e da chave usam a mesma categoria de DV e os códigos simbólicos fixos `DV_EMITENTE` e `DV_CHAVE`, respectivamente. Uma rejeição do parser de CNPJ por motivo diferente de DV é reportada como apresentação inválida, sem código. A primeira falha na ordem de verificação decide a rejeição. Ocultar a chave e o emitente em diagnósticos e na apresentação padrão. O acesso aos componentes é explícito.
- **FR-006** Demonstrar o uso com o campo `CHV_NFE` de um fragmento numérico C100. O exemplo trata a extração como responsabilidade do consumidor.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Who consumes it** Importadores de documentos fiscais e de escrituração que recebem o campo chave em Java ou Kotlin.
- **Extension point** O consumidor pode compor suas verificações de consistência com a data, o modelo e outros campos da nota já interpretada.
- **Compatibility** Mudança aditiva. Os contratos publicados continuam com os mesmos valores aceitos, rejeições e apresentações.

### Key Entities *(include if feature involves data)*

- Chave de acesso NF-e/NFC-e · nove parcelas, 44 posições e um DV próprio.
- CNPJ do emitente · componente de 14 posições, com DV próprio do cadastro.
- Perfil de chave · controla o alfabeto aceito no componente emitente.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Dois vetores independentes, um de cada modelo, são interpretados com os componentes e DVs esperados.
- **SC-002** As variantes com último dígito alterado e a chave com DV global correto e DV de CNPJ incorreto são rejeitadas com a mesma categoria de divergência de DV e seus códigos simbólicos distintos. A variante com erro nos dois níveis indica a falha do emitente. Letra fora do campo, minúscula ou modelo divergente produzem rejeição por formato.
- **SC-003** O exemplo de C100 extrai o campo 09 e o interpreta sem depender de acesso à Sefaz.

## Assumptions

- O recorte se restringe às chaves de NF-e e NFC-e no perfil escolhido para emitente CNPJ. A interpretação não deduz CPF pela série nem por zeros dentro do campo. O bloco do emitente segue a conferência de CNPJ mesmo que a origem tenha preenchido um CPF com zeros. Uma coincidência de estrutura e DVs não determina qual identificação a origem informou. Outros tipos de DF-e, leitura de XML e validação de registros SPED completos pertencem ao consumidor.
- O exemplo EFD usa um vetor numérico e serve para ilustrar a fronteira de leitura do campo, sem antecipar suporte de uma versão de EFD a chaves alfanuméricas.
- A [pesquisa de proveniência e vetores](research.md) registra as versões e o alcance das fontes primárias.
