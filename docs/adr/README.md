# Registros de decisão de arquitetura (ADRs)

Estes ADRs são **retrospectivos**: registram, num formato único, decisões já tomadas e documentadas nas specs, na [constituição](../../.specify/memory/constitution.md), nas regras [AR-n](../../.context/patterns/architecture.md) e nas decisões AD-n do [planejamento](../planejamento/). Nenhum deles decide algo novo. Cada um cita a fonte e a versão em que a decisão entrou. Os ADRs 0010 (na parte do overlay de metadados) e 0012 são o primeiro registro versionado de decisões que o mantenedor comunicou em 2026-12-14; eles dizem isso nas próprias fontes.

Formato: MADR curto, com contexto, decisão, alternativas, consequências e fontes. Uma decisão nova segue o fluxo do Spec Kit e ganha o próximo número quando a spec for aprovada. Um ADR substituído não é apagado: recebe o status "Substituído por ADR-NNNN".

| ADR | Decisão | Entrou em | Status |
| --- | --- | --- | --- |
| [0001](0001-dois-artefatos-java-kotlin.md) | Dois artefatos: núcleo Java e adaptador Kotlin | v0.1.0 | Aceito |
| [0002](0002-pacote-por-documento-e-isolamento.md) | Pacote por documento e contextos isolados | v0.1.0, ampliado na v0.3.0 | Aceito |
| [0003](0003-java-8-bytecode-52.md) | Java 8 como plataforma mínima (bytecode 52) | v0.1.0 | Aceito |
| [0004](0004-japicmp-como-gate.md) | japicmp contra a última tag como gate | v0.2.0, job obrigatório na v0.3.0 | Aceito |
| [0005](0005-contratos-de-documento.md) | Contratos de documento no lugar da composição da 007 | v0.3.0 | Aceito |
| [0006](0006-financas-arredondamento-explicito.md) | Finanças exatas com arredondamento explícito | v0.3.0 | Aceito |
| [0007](0007-privacidade-e-diagnosticos-sem-eco.md) | Privacidade no texto padrão e diagnósticos sem eco | v0.1.0, ampliado na v0.3.0 | Aceito |
| [0008](0008-exemplos-fora-da-publicacao.md) | Exemplos executáveis fora da publicação | v0.3.0 | Aceito |
| [0009](0009-gitflow-e-rulesets.md) | Gitflow com rulesets versionados | v0.3.0 | Aceito |
| [0010](0010-publicacao-no-central.md) | Publicação no Central fora do build regular, com overlay de POM | v0.2.0, ampliado após a v0.3.0 | Aceito |
| [0011](0011-proveniencia-oficial.md) | "Oficial" só com fonte normativa confirmada | v0.3.0 | Aceito |
| [0012](0012-repositorio-na-organizacao.md) | Repositório oficial na organização `brasil4j` | 2026-12-14 (após a v0.3.0) | Aceito, execução pendente |
