# Análise — Chave de NF-e e NFC-e

**Data** 2026-12-04 · **Branch** `feature/021-chave-nfe` · **Base** `da92fb2dba5e78934dc7fef05775f57b6d9e582a`

A worktree avançou de `2e846b8` até a integração da 019 pelo MR #30. Os três protótipos em `fiscal/nfe` foram preservados por hash e ficaram fora dos commits documentais. A tag ancestral `v0.3.0`, `ce84367ebafb22d0b75b4d76978d3bb16efb791a`, é a base de compatibilidade.

## BMAD e Spec Kit

O desenho aplica [PRD](../../docs/planejamento/v0.4.0/prd.md), [arquitetura](../../docs/planejamento/v0.4.0/arquitetura.md) e [mapa](../../docs/planejamento/v0.4.0/mapa-integracao.md) ao recorte R3. As lentes BMAD são `adversarial`, `edge-case-hunter` e `verification-gap`. O Spec Kit resolveu os templates da feature com `resolve-template.ps1`, `setup-plan.ps1` e `setup-tasks.ps1`.

A decisão 021 → CNPJ é composição em `identidade.nfe`. A 021 usa `Cnpj` e `CnpjValidationMode` da v0.3.0. A [regra de pacote](plan.md#design-decisions) permite apenas esses dois tipos em `identidade.cnpj` e veda a dependência inversa. No núcleo, a 021 é independente de 017–020 e 022. A composição com inscrições e classificações ocorre no fluxo de consumo R3 da release.

## Revisão de design · Claude/TL

A primeira chamada com o material local foi bloqueada pela revisão automática. A chamada com os arquivos já públicos no GitHub, conferidos por hash, concluiu sobre `b6ec88c` com **APROVAR COM AJUSTES**. O parecer integral está na worktree em `.squad-reviews/021-design/`. Na rodada 2, o Claude verificou os 11 achados no commit `6da1f19` e retornou **APROVAR**, com cinco observações sem bloqueio.

| Achados | Decisão aplicada |
| --- | --- |
| 1 e 3 · códigos e rejeições do CNPJ | A tag confirma `Cnpj.parser(CnpjValidationMode)`, `Rejection.of(reason, code)` e `getCode()`. O contrato mapeia o DV interno para `DV_EMITENTE` e demais motivos para formato sem código. T005/T008 caracterizam os segmentos sob as gramáticas publicadas. |
| 2 · regra de arquitetura | O plano registra a allowlist por classe, a raiz de Identidade exata e a ausência de dependência reversa. T006 documenta a regra e verifica as duas direções no ArchUnit. T015 confere. |
| 4 e 6 · ciclos e perfis | T005/T006 e T008/T009 intercalam RED/GREEN por invariante no checkout sem protótipos. O perfil ALFANUMERICO entra em US2. |
| 5, 8 e 10 · CPF fora do recorte, privacidade e Unicode | Dois vetores de origem CPF documentam a rejeição e a coincidência. O contrato especifica o sigilo do diagnóstico nativo e a apresentação do `Cnpj` após acesso explícito. Foram previstas rejeições para dígito árabe-índico, letra de largura cheia e par substituto. |
| 7, 9 e 11 · nomes, C100 e isolamento | O plano nomeia a convenção de API. A pesquisa congela três fragmentos C100 com oráculos independentes. T001 exige protótipos fora do índice e do checkout de execução. |

A checagem local de DQ-13 identificou que o `Cnpj` retido é estado derivado além do canônico. O plano adota a implementação direta do contrato `Document`. `DocumentMask` e `Modulus11.builder()` atendem aos parâmetros do plano e permanecem compartilhados.

As observações da rodada 2 foram incorporadas em 2026-12-05. O contrato usa «aplicabilidade fiscal» para separar a seleção de modelos da regra de 55/65. A tag v0.3.0 confirma `INVALID_CHECK_DIGITS` para 14 zeros nos dois perfis estritos, com caracterização explicitada em T005/T008. A pesquisa descreve o extrator de C100 com campos até 09. O plano fecha VI.9 para o design e T006 registra o uso de `Document` direto por DQ-13.

A conferência do POM de exemplos separou a execução didática por Surefire da prova de consumo empacotado por Failsafe em T013. As duas suítes usam os mesmos casos. O comando `test -pl brasil4j-exemplos -am` continua previsto para a execução dos exemplos fora de `verify`.

## speckit-analyze

`check-prerequisites.ps1 -Json -RequireSpec -RequireTasks -IncludeTasks` resolveu os artefatos da 021. A análise de consistência examinou a matriz abaixo, 18 tarefas únicas em aberto, 10 âncoras do modelo, links locais, nove somas de referência, dois casos sintéticos de origem CPF e três fragmentos C100. Resultado documental sem bloqueadores.

| Rastreio | Cobertura planejada |
| --- | --- |
| FR-001/002, SC-001 | T005–T010, formatos, nove parcelas, modos, modelos e fronteiras Unicode. |
| FR-003/004, SC-002 | T005–T010, CNPJ estrito, precedência, restos do módulo 11 e dois DVs independentes. |
| FR-005, SC-002 | T005–T010, códigos nativos, sigilo, contrato compartilhado e composição de regras. |
| FR-006, SC-003 | T011–T014, três fragmentos C100 EFD 3.2.2 com extração do campo 09 nos exemplos Java/Kotlin. |
| Constituição III, IV e VI | T001–T004 e T015–T018, independência do RED, Java/Kotlin pelos JARs nos JDKs 8/21, bytecode 52, qualidade e v0.3.0 final. |

A revisão documental não executa a matriz de build e testes. A implementação e seus gates de execução são tarefas futuras.
