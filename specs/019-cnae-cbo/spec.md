# Feature Specification: Classificações CNAE e CBO

**Feature Branch** `feature/019-cnae-cbo`

**Created** 2026-11-28

**Status** Planejamento revisado

**Input** Representar os códigos de atividade econômica e de ocupação, incluindo a aplicação do CBO em uma ficha de Atenção Primária à Saúde.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Conferir uma subclasse CNAE (Priority: P1)

Uma equipe integra dados econômicos com códigos em texto contínuo ou com a pontuação usada em tabelas.

**Why this priority** Permite conciliar as duas apresentações sem descartar zeros.

**Independent Test** Interpretar as duas formas de um código e comparar com uma forma parcial.

**Acceptance Scenarios**

1. **Dado** `0111301` e `0111-3/01`, **quando** o consumidor interpretar as duas entradas, **então** ambas representam os mesmos sete dígitos e podem ser exibidas como `0111-3/01`.
2. **Dado** `0111-301`, **quando** o consumidor interpretar o código, **então** a apresentação incompleta é rejeitada.
3. **Dado** `cnaePrep` com `0111301` em um fragmento sintético de S-1005, **quando** a integração interpretar esse campo, **então** ela recebe o mesmo canônico para a conferência estrutural e aplica as regras do evento na aplicação.

---

### User Story 2 - Conferir a ocupação em saúde (Priority: P2)

Uma pessoa que importa a Ficha de Atendimento Individual do e-SUS APS confere o campo de ocupação do profissional separadamente da identificação da pessoa atendida.

**Why this priority** Prova o valor do contrato além de folha e RH.

**Independent Test** Processar um fragmento sintético de ficha com um código de ocupação e uma forma pontuada.

**Acceptance Scenarios**

1. **Dada** uma ficha individual com CBO `225142`, **quando** o consumidor interpretar o campo pelo perfil numérico da biblioteca, **então** preserva `225142` e continua responsável pela classificação e regras da ficha.
2. **Dado** uma fonte contendo `2251-42`, **quando** o consumidor pedir interpretação pelo perfil de seis dígitos, **então** a entrada é rejeitada até que a fonte forneça a forma contínua.

---

### User Story 3 - Conservar metadados de CNAE (Priority: P3)

Uma pessoa responsável por um catálogo associa descrição, seção ou edição informadas pela fonte que mantém.

**Why this priority** Evita que dados de apresentação sejam incorporados ao identificador.

**Independent Test** Comparar registros de catálogo com metadados presentes e ausentes para o mesmo código.

**Acceptance Scenarios**

1. **Dado** um CNAE `0111301` e a edição `2.3`, **quando** a pessoa adicionar essa edição ao seu registro, **então** a edição consta como informada e o código continua `0111301`.
2. **Dado** um código sem descrição, seção ou edição na entrada, **quando** a pessoa consultar esses campos, **então** cada campo ausente é indicado como ausente.

### Edge Cases

- CNAE com máscara parcial, símbolos fora das posições, espaços ou algarismos Unicode é rejeitado antes de remover pontuação.
- CBO com zeros iniciais é preservado. CBO com letra, hífen, espaço ou largura diferente de seis é rejeitado por este perfil.
- CNAE vazio e CNAE em apresentação inválida geram diagnósticos distintos, sem repetir o campo original.

## Clarifications

### Sessão 2026-12-04

- A edição CNAE-Subclasses 2.3 fundamenta a máscara e o vetor de origem. A edição gravada em `Cnae` representa o registro descritivo do consumidor. O recorte segue R3 do PRD e permite usar o CNAE do estabelecimento com outros campos fiscais.
- O CBO representa a ocupação no perfil numérico contínuo. O cenário de saúde usa o campo de identificação do profissional na Ficha de Atendimento Individual. A existência da ocupação e a elegibilidade no leiaute são decisões da aplicação.
- A forma sintética composta só por zeros exercita os limites do perfil estrutural dos dois códigos. No registro descritivo, ausência significa nulo, vazio ou texto composto só pelo espaço U+0020. Os demais textos são preservados literalmente.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Interpretar Código CNAE de subclasse em sete dígitos ASCII, tanto na forma contínua como na máscara completa `0000-0/00`, com saída canônica na forma contínua.
- **FR-002** Oferecer a apresentação CNAE com máscara completa apenas quando solicitada; a comparação entre apresentações usa o mesmo valor.
- **FR-003** Interpretar Código CBO no perfil numérico estrito de seis dígitos ASCII e preservar zeros iniciais. A aceitação exclusiva da forma contínua é uma convenção do perfil.
- **FR-004** Permitir descrição, seção e edição opcionais junto ao Código CNAE. Metadado omitido, vazio ou composto apenas do espaço U+0020 fica ausente. Os metadados presentes são preservados literalmente e distinguem valores descritivos com o mesmo código.
- **FR-005** Conferir a apresentação sem procurar o código em tabelas, validar dígitos de controle ou determinar vigência, pertinência da atividade ou habilitação profissional.
- **FR-006** Para Código CNAE e Código CBO, classificar campo nulo ou vazio como ausência e campo formado só por espaços ou fora da gramática como formato inválido. Emitir diagnósticos sem reproduzir a entrada. Demonstrar o consumo de ambos, incluindo o perfil numérico no e-SUS APS.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Who consumes it** Importadores cadastrais e econômicos, sistemas de RH, sistemas de saúde e consumidores de dados ocupacionais em Java ou Kotlin.
- **Extension point** Catálogos e regras versionados são instalados ou aplicados pelo consumidor, inclusive regras de existência e vigência.
- **Compatibility** Mudança aditiva. Os contratos publicados continuam com os mesmos valores aceitos, rejeições e apresentações.

### Key Entities *(include if feature involves data)*

- Código CNAE · sete dígitos da subclasse econômica.
- CNAE · código com metadados descritivos opcionais e independentes.
- Código CBO · código de ocupação no perfil numérico considerado.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** As duas apresentações da mesma subclasse produzem um único valor de sete dígitos e a exibição solicitada coincide com a máscara publicada.
- **SC-002** O exemplo da APS conserva integralmente o CBO do profissional; três entradas com hífen, caractere Unicode ou comprimento divergente são rejeitadas pelo perfil.
- **SC-003** Os oito arranjos de presença dos três metadados conservam o código e cada valor ou ausência. Um metadado vazio e outro composto apenas de espaços resultam em ausência. Duas descrições diferentes mantêm o mesmo código e distinguem os valores descritivos.
- **SC-004** Para os dois códigos, entrada nula ou vazia indica ausência. Uma entrada com somente espaços indica formato inválido, assim como `2251-42` para o CBO. Nenhum caso exige consulta a catálogo ou reproduz a entrada no diagnóstico.

## Assumptions

- A edição de referência da apresentação é CNAE-Subclasses 2.3. A edição guardada nos metadados é da fonte do consumidor.
- As tabelas descritivas das edições são dados da aplicação. A 019 fornece os tipos que preservam os códigos e os metadados.
- O perfil CBO é numérico. Extensões locais de sistemas de saúde e a seleção de ocupações elegíveis por ficha têm alcance próprio.
- A [pesquisa de proveniência e vetores](research.md) registra as versões e o alcance das fontes primárias.
