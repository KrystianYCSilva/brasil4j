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

## Evidências futuras

A implementação e a execução dos gates permanecem planejadas. Os protótipos preexistentes são preservados em isolamento.
