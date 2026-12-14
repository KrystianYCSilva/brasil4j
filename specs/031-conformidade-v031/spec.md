# Spec 031 — conformidade da base v0.3.1

**Branch** `hotfix/0.3.1` · **Criada em** 14/12/2026 · **Base** `v0.3.0` (`ce84367`)

## Cenários e testes

### US1 — Conferir documentos e aplicar uma política do consumidor (P1)

Quem importa dados cadastrais consegue distinguir apresentação, cálculo de DV e restrição de um campo do eSocial. O aceite independente usa os JARs para conferir CPF no modo estrutural e numérico, CNPJ numérico e alfanumérico e a composição do CPF em Java e Kotlin.

1. Dado o CPF do manual da e-Financeira, o modo numérico aceita o DV publicado. Os dez repetidos satisfazem a fórmula, mas uma regra explícita de exemplo rejeita a lista publicada para `cpfDep` do S-1210, inclusive o valor adicional.
2. Dado um CNPJ com DVs corretos, os modos aceitam as apresentações previstas em seus contratos. Uma alteração isolada no primeiro ou no segundo DV é rejeitada nos modos com cálculo.
3. Dada uma rejeição, o diagnóstico da biblioteca omite a entrada e suas representações. Para exibição em logs, o exemplo aciona a máscara de segurança explicitamente.

### US2 — Identificar a regra e a edição aplicáveis (P2)

Quem processa arquivos históricos e valores consulta a fonte, a edição e o alcance antes de escolher um perfil. O aceite independente coteja o catálogo com os exemplos publicados e com as quatro fronteiras de NIS, CTPS, município e finanças.

### Casos de borda

Separar formato de cadastro, tratar os zeros à esquerda como parte do valor e distinguir a edição que descreve um campo da data de implantação da regra. Os pesos, o módulo e as bifurcações do DV são conferidos contra referências externas e casos negativos.

## Requisitos

- **FR-001** Manter os modos de CPF publicados e demonstrar a política de `cpfDep` com o contrato de regra do consumidor.
- **FR-002** Conferir os dois DVs do CNPJ nas duas classes de base. Preservar a forma canônica de `toString()` e o uso explícito da máscara.
- **FR-003** Registrar fonte, edição, data de referência aplicável, alcance e limitações dos perfis auditados.
- **FR-004** Demonstrar `HALF_EVEN` e `DECIMAL_PONTO` no contexto de uso e preservar a escolha de política da aplicação.
- **FR-005** Exigir rastreabilidade fonte → requisito → vetor para as próximas revisões de design e de código.

## Critérios de sucesso

- **SC-001** Os JARs Java e Kotlin reproduzem os vetores esperados e as rejeições de CPF e CNPJ em JDK 8 e 21.
- **SC-002** A comparação de fonte, binário e comportamento tem como referência a tag v0.3.0.
- **SC-003** Cada atribuição normativa informa a fonte e o escopo. A revisão independente distingue o algoritmo, o campo e a vigência.
