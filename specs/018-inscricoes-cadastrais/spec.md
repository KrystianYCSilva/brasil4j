# Feature Specification: Inscrições cadastrais

**Feature Branch** `feature/018-inscricoes-cadastrais`

**Created** 2026-11-28

**Status** Implementação revisada localmente

**Input** Conferir CNO, CAEPF, CEI e a raiz do CNPJ como valores distintos ao importar inscrições declaradas.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Interpretar inscrição declarada (Priority: P1)

Uma pessoa que importa dados de estabelecimento ou de obra informa a espécie presente no leiaute e preserva o identificador como texto.

**Why this priority** É o uso central para conciliar arquivos sem perder zeros à esquerda.

**Independent Test** Conferir os três tipos com vetores independentes e testar os comprimentos trocados.

**Acceptance Scenarios**

1. **Dado** uma linha CNO com `001234567890`, **quando** o consumidor pedir a interpretação como CNO, **então** recebe um CNO com os 12 dígitos na ordem original.
2. **Dado** um CAEPF `00012345678901`, **quando** o consumidor ler o campo declarado como CAEPF, **então** recebe as 14 posições originais e o mesmo campo é rejeitado pelo perfil CNO.

---

### User Story 2 - Distinguir uma obra de uma matrícula histórica (Priority: P2)

Uma equipe de migração conserva o tipo indicado pelo documento de origem.

**Why this priority** Evita a identificação de inscrições de espécies distintas apenas pela coincidência numérica.

**Independent Test** Processar uma matrícula CEI de 12 dígitos em uma fonte histórica e comparar com um CNO separado.

**Acceptance Scenarios**

1. **Dado** um CEI e um CNO com `001234567890` em registros distintos, **quando** a equipe interpretar e comparar os valores, **então** os textos coincidem e as inscrições pertencem a tipos distintos.
2. **Dado** um campo de 12 algarismos sem tipo declarado, **quando** o consumidor desejar deduzir CEI ou CNO, **então** a seleção da espécie continua exigida.

---

### User Story 3 - Agrupar estabelecimentos por raiz (Priority: P3)

Uma pessoa que concilia dados de empresa usa a raiz informada ou extrai a raiz de um CNPJ completo já interpretado.

**Why this priority** Permite agrupar entidades sem usar o identificador de estabelecimento como chave.

**Independent Test** Interpretar raízes isoladas nos dois perfis e derivar uma raiz a partir do CNPJ de referência.

**Acceptance Scenarios**

1. **Dado** o CNPJ de referência `12ABC34501DE35`, **quando** a pessoa extrair sua raiz, **então** obtém a mesma raiz que ao interpretar `12ABC345` no perfil alfanumérico.
2. **Dado** a raiz `12ABC345`, **quando** o consumidor informar o perfil numérico, **então** a entrada é rejeitada.

### Edge Cases

- Campos vazios ou ausentes e campos com apresentação inválida têm resultados distintos.
- Espaço, pontuação, caracteres Unicode equivalentes a dígitos e letras minúsculas na raiz alfanumérica são rejeitados.
- Uma raiz numérica pode ser lida em ambos os perfis. O perfil descreve o alfabeto autorizado e os oito caracteres definem a identidade da raiz.
- Um CNPJ completo e uma raiz têm larguras e propósitos distintos. O comprimento de um CAEPF por si só não identifica um CNPJ.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001** Interpretar CNO e CEI com exatamente 12 dígitos ASCII e CAEPF com exatamente 14 dígitos ASCII, em forma contínua e pela espécie escolhida pelo consumidor.
- **FR-002** Preservar todos os caracteres aceitos, inclusive zeros iniciais, e manter igualdade pelo tipo de inscrição e pelo texto; coincidência de texto entre CEI e CNO não caracteriza equivalência cadastral.
- **FR-003** Interpretar a raiz em oito caracteres com perfil explícito numérico (`0–9`) ou alfanumérico (`0–9`, `A–Z`). Raízes numéricas são aceitas no perfil alfanumérico.
- **FR-004** Derivar a mesma raiz das oito primeiras posições de um CNPJ completo já interpretado, preservando os contratos existentes do CNPJ.
- **FR-005** Considerar campo nulo ou vazio como ausente. Texto que contém somente espaços ou que diverge do perfil é formato inválido. A apresentação padrão e os diagnósticos devem ocultar os identificadores. O acesso ao valor aceito é explícito.
- **FR-006** Aplicar somente as regras estruturais descritas, com possibilidade de composição de políticas externas após a aceitação nativa.

### API Consumers and Extensibility *(include if the change touches public API)*

- **Who consumes it** Integrações cadastrais, contabilidade, folha e importação histórica em Java e Kotlin.
- **Extension point** O consumidor seleciona espécie e perfil e pode acrescentar políticas da sua integração sem alterar a interpretação nativa.
- **Compatibility** Mudança aditiva. Os contratos publicados continuam com os mesmos valores aceitos, rejeições e apresentações.

### Key Entities *(include if feature involves data)*

- CNO · inscrição de obra, 12 posições.
- CAEPF · inscrição de atividade econômica da pessoa física, 14 posições.
- CEI · matrícula histórica, 12 posições e espécie própria.
- Raiz CNPJ · oito posições da entidade, sem a ordem do estabelecimento nem os dígitos verificadores.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001** Os três tipos preservam integralmente três vetores sintéticos iniciados por zero.
- **SC-002** Os dois perfis de raiz preservam a mesma entrada numérica, e apenas o alfanumérico aceita a raiz com letras.
- **SC-003** Todos os vetores de largura incorreta, espaço, caracteres não ASCII e pontuação são rejeitados com diagnóstico sem entrada.
- **SC-004** O identificador de 12 dígitos idêntico forma dois valores distintos quando a origem declara CNO e CEI.
- **SC-005** O CNPJ de referência `12ABC34501DE35` produz a raiz `12ABC345` com preservação de texto. Um campo ausente e um campo com apenas espaços têm categorias de rejeição distintas.
- **SC-006** Um valor estruturalmente aceito só é rejeitado pela política externa quando ela for configurada. Nenhum diagnóstico ou apresentação padrão expõe o número testado. Uma solicitação explícita conserva os zeros iniciais.

## Assumptions

- Os tipos e perfis provêm dos campos de origem. Existência, vínculo, migração CEI → CNO/CAEPF e situação cadastral pertencem à integração.
- Os comprimentos são apoiados pelos leiautes pesquisados. A gramática estrita de entrada e a ausência de cálculo de DV fazem parte do perfil estrutural da biblioteca.
- A [pesquisa de proveniência e vetores](research.md) registra as versões e o alcance das fontes primárias.
