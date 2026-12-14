# Análise da Spec 031

| Requisito | Tarefas | Aceite |
| --- | --- | --- |
| FR-001 | T003, T005 | SC-001, SC-002 |
| FR-002 | T004, T005 | SC-001, SC-002 |
| FR-003 | T002, T006 | SC-003 |
| FR-004 | T006 | SC-001, SC-003 |
| FR-005 | T007, T009 | SC-003 |
| Compatibilidade e release | T008, T009 | SC-002 |

A análise local encontrou rastreabilidade dos cinco requisitos para os testes ou para os artefatos revisáveis. As pendências de evidência documental estão declaradas na pesquisa. O Claude retornou limite de uso no desenho. O Agy reprovou a primeira rodada documental por lacunas de rastreio. A T003 agora exige privacidade de CPF, a T004 exige variantes isoladas e compatibilidade textual de CNPJ, a T005 exige a lista do campo e a T006 exige vetores de NIS, CTPS, município e desempate monetário. A T008 enumera os gates. Na segunda rodada o Agy aprovou com ajustes. A T003 incluiu comprimento inválido no modo estrutural. A T006 incluiu empates par/ímpar, sinal negativo e rejeições de CTPS e município. A revisão foi documental e sem acesso externo. O Claude também retornou limite de uso na revisão do diff. O Agy aprovou com ajustes. Acrescentamos o empate negativo e a fração acima de 5 nos exemplos. O README passou a apontar a página das releases. A conferência direta da p. 25 da CAIXA ficou pendente após redirecionamentos da origem. Mantivemos a fórmula opcional existente e registramos seu escopo documentado, sem ampliar sua autoridade. O diff foi revisado com os identificadores omitidos do pacote enviado.

## Evidência da candidata

- A caracterização dos DVs, modos e políticas existentes passou sem ajustes no algoritmo. Os cinco conjuntos de testes do Verify somaram 22.561 casos em JDK 8 e em JDK 21, com JaCoCo, ArchUnit, DocLint e Dokka nos escopos do build.
- Bytecode 52 em ambos os JARs e nenhuma diferença de API reportada pelo japicmp 0.26.1 em JDK 21 contra a v0.3.0.
- Em JDK 8 e 21, consumidores foram compilados em Java e Kotlin 2.3.10 contra as duas versões. Os binários da v0.3.0 reproduziram o mesmo resultado com os JARs da candidata.
- A suíte do PR reconfirma os ajustes finais de exemplos e o gate de mutação.

O PIT local ficou em 91% (1.897 de 2.076 mutações). Os cinco checks obrigatórios do [PR #47](https://github.com/KrystianYCSilva/brasil4j/pull/47/checks) passaram no commit final. A tag v0.3.1 aponta para o merge na main. O back-merge preserva 0.4.0-SNAPSHOT, as fichas F-27/F-28 e as alterações já integradas em develop.
