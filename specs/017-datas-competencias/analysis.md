# Análise de consistência da Spec 017

## Registros históricos anteriores ao PR #26

| Requisitos | Tarefas | Evidência esperada |
|---|---|---|
| FR-001 e FR-004 | T002 | Formatos fixos, ano bissexto e caracteres inválidos |
| FR-002 a FR-004 | T003 | Round-trip de competência e ano, limites e virada de ano |
| FR-003 | T004 | Mês e ano numéricos do MIT, sem serialização |
| FR-005 | T005–T006 | Argumentos e resultados iguais nos JARs Java/Kotlin em ambos os JDKs |

Análise pré-código de 2026-11-28. Contrato, histórias e tarefas cobrem os campos pedidos. Sem mudança nos formatos existentes. Design Quality Gate registrado no plano.

## Conferência transversal BMAD + Spec Kit — 2026-12-04

Branch local em 2e846b8. Spec, plano, tarefas, pesquisa, modelo, contrato, quickstart e checklist localizados. Inventário: 5 requisitos funcionais, 4 critérios de sucesso, 25 tarefas sem IDs repetidos. 2 entradas locais de módulos em git status.

Foram ajustados o protocolo de RED, a referência de develop e o gate da v0.3.0 após a estabilização da tag. Fechar primeiro a conversão de competência usada pela 022 e a regra de dependências de tempo como bloco JDK. A demonstração do MIT continua no consumidor.

O aceite desta atualização documental aguarda revisão individual da squad e analyze sem bloqueadores antes da implementação. Os gates de execução permanecem futuros.

## Revisão de design e análise · 2026-12-04

A Spec 017 foi retomada no commit `bd3b3c7`, que integra o PR #26. O [mapa BMAD](../../docs/planejamento/v0.4.0/mapa-integracao.md) vincula a 017 à 022. Os quatro protótipos foram preservados e permanecem fora destas entregas documentais. O texto da spec aprovada e o checklist de requisitos permanecem iguais ao recorte de referência.

### Pareceres independentes

| Revisor | Parecer sobre o desenho enviado | Tratamento |
|---|---|---|
| Claude · TL | Aprovar com ajustes | Aceitos: enquadramento constitucional de `tempo`, verificação de fronteiras, baseline final, resolução civil estrita, uso Kotlin da saída inteira e diagnóstico de `PeriodoMit`. A projeção pública permanece a do escopo aprovado de FR-003, restrita aos dois campos numéricos. |
| Antigravity · QA | Reprovar | O conflito de baseline e as lacunas de TDD e JarIT foram corrigidos. A formalização de II.3 permanece um bloqueador antes do RED. |

O contrato passou a deixar explícito o uso Kotlin da API Java para emissão inteira. As tasks agora cobrem séculos, anos fora da faixa, nulos, mensagens fixas, igualdade e caminhos negativos nos JARs. A consulta à CAIXA confirmou `DDMMAAAA` na data de nascimento do registro 40 e a Receita Federal confirmou os dois campos numéricos na edição retificada do MIT, conforme [pesquisa](research.md).

### Resultado do speckit-analyze

| ID | Severidade | Resultado |
|---|---|---|
| C1 · Constituição | Crítica | A [decisão de arquitetura](decisao-arquitetura.md) propõe incluir `tempo` entre os blocos compartilhados em II.3 e registrar AR-10. A T002 bloqueia o primeiro RED até a decisão constitucional. A T020 cobre a futura prova da fronteira. |
| F1 · Compatibilidade | Resolvido | Plano, tasks e roteiro fixam a tag v0.3.0 final com SHA `ce84367ebafb22d0b75b4d76978d3bb16efb791a`; conferida como ancestral da branch atual. |
| E1 · Cobertura e campos | Resolvido | Seis campos canônicos com citações nas respectivas tarefas, entradas inválidas em Java/Kotlin e acesso aos JARs nos dois JDKs. |

| Requisitos e critérios | Tarefas |
|---|---|
| FR-001, FR-004 · SC-001/002 | T003–T007, T022–T023 |
| FR-002, FR-004 · SC-002/003 | T008–T014, T022–T023 |
| FR-003 · SC-003/004 | T008–T009, T012–T019, T024 |
| FR-005 · paridade dos SCs | T005–T007, T012–T014, T017–T019, T022–T024 |
| Data civil, dois perfis de competência, ano e dois campos MIT | T004, T009, T011 e T016 |

Pré-requisitos e links conferidos. São cinco FRs e quatro SCs rastreados, seis campos ligados a tarefas de implementação e 25 tarefas abertas. **Implementação bloqueada por C1.** Depois da decisão constitucional, conferir novamente o gate de design e executar o analyze na base atualizada. Nenhum código, teste ou protótipo foi alterado nesta rodada.

## Emenda II.3 e análise final de design · 2026-12-04

Claude e Agy emitiram **APROVAR COM AJUSTES** para a constituição **0.7.0** e para o alinhamento documental da 017. Os ajustes abaixo foram incorporados. Os pareceres integrais permanecem na área local de revisão.

| Achado | Tratamento |
|---|---|
| Escopo e versão da emenda | II.3 passa a incluir `tempo` como bloco compartilhado, limitado ao JDK e ao próprio pacote. O aumento é MINOR e preserva a data de ratificação. |
| Verificação da entrada e da saída de `tempo` | AR-10 exige plano aprovado e entrada na tabela para cada consumidor. A T020 verifica a saída para JDK/próprio pacote e que nenhum outro pacote do core depende de `tempo` no recorte 017. AR-4 a AR-9 permanecem cobertas. |
| Coerência documental | A regra AR-10 consta na lista em português, com a adoção por ArchUnit prevista na T020. A tabela usa os mesmos termos de II.3, o estado do plano foi alinhado e a documentação geral referencia a decisão da 017. |

**Resultado da análise após a emenda.** C1, o bloqueio constitucional anterior, está resolvido na branch da 017. Os cinco FRs, quatro SCs e seis campos canônicos continuam ligados a 25 tarefas ainda abertas. O checklist de requisitos segue sem pendências e a tag v0.3.0 é ancestral da base. O Design Quality Gate está concluído para a futura implementação.

A T020 continua sendo trabalho de implementação. Os testes, os JarITs, a cobertura, a mutação, o japicmp da entrega e a evidência de RED/GREEN ficam para a execução das tarefas. Nenhum arquivo de código ou de teste foi alterado nesta emenda.
