# Análise — Processo CNJ

## Origem do escopo

A 027 parte da entrega de documentos da v0.4.0. A [pesquisa](research.md) confere a redação oficial do CNJ e o recorte do S-2500. Dois pontos da revisão anterior foram incorporados ao desenho. A comparação exige o DV exato mesmo quando o resto é congruente. O controle de Justiça Comum usa `8.16`, documentado pelo TJPR, em lugar do tribunal sintético indefinido.

## Gate de design

Em 13/12/2026, o Claude Sonnet examinou `ddefa0ed31f4739496b71f33a6155eb5b48d0b7e` com as lentes BMAD de crítica adversarial, casos de fronteira e estrutura. O resultado foi **APROVAR COM AJUSTES**, sem achado de severidade alta. O parecer confirmou os sete vetores e a diferença entre os três pares de verificadores congruentes.

| Achado | Resolução |
|---|---|
| Formato judicial no exemplo | O despacho por origem precede o parser. Entradas judiciais precisam estar compactas. A suíte distingue apresentação, ausência, DV inválido, origem ausente e origem desconhecida. |
| Pacote e isolamento | O plano justifica `identidade.cnj` como identidade documental e distingue a worktree com protótipos do checkout futuro de TDD. |
| Reprodução | T017 e o quickstart exigem código integral das sondas, hashes, classpaths e comandos dos dois JDKs no relatório. |
| Critério de aceite | SC-002 passa a exigir os três pares de DVs congruentes. |
| Precisão | A pesquisa explicita que a base completa inclui os dois zeros e excede `Long.MAX_VALUE`. |

A segunda rodada examinou `7641717b3fec89cb1b990b5e06721b3b13444d69` e confirmou os cinco ajustes. O resultado foi **APROVAR COM AJUSTES**. A documentação passa a identificar os dois JarITs em `brasil4j-exemplos`, com Failsafe e confirmação de `codeSource` em ambos os JDKs. As tarefas exigem os seis campos e a máscara nos exemplos judiciais, controles negativos específicos da origem 2 e execução do binário compilado na base antes de recompilar no candidato.

Na terceira rodada, o Claude Sonnet conferiu os quatro ajustes em `534908f32a0b9e11027ab709fe6118456874c211` e apontou uma pendência de ordem. A ativação do Failsafe precisava preceder o primeiro ciclo de testes dos exemplos. T012 foi ajustada, e T014 passou a exigir a contagem real por classe em cada JDK. Na confirmação final, em 13/12/2026, o Claude revisou `ac11f11a4ed0696c42cd5f60faccb1b4bec1a2bb` e registrou **APROVAR**. Os pareceres examinaram os anexos documentais. A execução dos testes, POMs atualizados e relatórios Failsafe ficam para a implementação.

## Speckit Analyze

A conferência confirmou cinco requisitos, cinco critérios e 18 tarefas. A matriz cobre as seguintes evidências futuras.

| Requisito ou critério | Tarefas | Verificação prevista |
|---|---|---|
| FR-001, FR-002, SC-001, SC-002 | T003, T005–T007 | Duas apresentações exatas, zeros, DV interno, três pares congruentes e base acima de `Long.MAX_VALUE`. |
| FR-003, SC-004 | T009, T010, T012, T013 | Seis campos textuais, máscara explícita e igualdade entre apresentações. |
| FR-004, SC-005 | T005–T007, T010, T011 | Ausência, formato, DV, privacidade e política adicional após aceite. |
| FR-005, SC-003 | T003, T012–T014, T016 | Quatro fragmentos e controles do S-2500, roteamento por origem e preservação. Rodar nos JARs Java/Kotlin em JDK 8 e 21. |

A análise conferiu a ordem dos checkpoints, a fronteira em T008, os nove artefatos e a rastreabilidade dos dez IDs de requisitos e critérios. Os sete vetores e os três contraexemplos foram recalculados por aritmética inteira. A referência v0.3.0 e sua ancestralidade foram identificadas. Os três protótipos foram conferidos por SHA-256 contra o backup e o diff tem apenas nove Markdown da spec. T017 separa a execução do binário antigo da recompilação. A fase documental terminou sem bloqueadores.

## Evidências futuras

A implementação e a execução dos gates permanecem planejadas. Os protótipos preexistentes são preservados em isolamento.
