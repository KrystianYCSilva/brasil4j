# Tarefas da Spec 031

## Preparação

- [x] T001 Abrir `hotfix/0.3.1` em worktree isolada na v0.3.0.
- [x] T002 Conferir o recorte, fontes e gates com Claude e registrar em `analysis.md`.

## US1 — CPF e CNPJ

- [x] T003 [US1] Caracterizar CPF oficial, zeros à esquerda e os dez repetidos nos dois modos, além de comprimento inválido no modo estrutural. Conferir a omissão do identificador canônico ou formatado no diagnóstico em `CpfJarIT.java` e `CpfJarIT.kt`. Se houver divergência, executar RED/GREEN isolado.
- [x] T004 [US1] Cobrir mutação isolada de cada DV nas duas classes de CNPJ, modos explícitos, texto canônico compatível e diagnóstico sem o identificador em `CnpjJarIT.java` e `CnpjJarIT.kt`.
- [x] T005 [US1] Demonstrar `ValidationRule<Cpf>` com os dez repetidos e o valor adicional de `cpfDep` e o uso da máscara de CNPJ em `ContratosExemplosTest.java` e `ContratosKotlinExemplosTest.kt`.

## US2 — Proveniência e uso

- [x] T006 [US2] Atualizar `docs/fontes.md` e a documentação de finanças, com cenários Java/Kotlin de `DECIMAL_PONTO` e `HALF_EVEN` com empates par/ímpar e sinal negativo. Conferir entradas inválidas de CTPS e município. Conferir os JarITs existentes de NIS (resto 1), CTPS (comprimento mínimo e UF) e município (zero inicial e UF ausente) e completar se faltarem vetores.
- [x] T007 [US2] Atualizar o checklist de revisão e templates do Spec Kit com gate de fonte, alcance e vigência.

## Gates e entrega

- [x] T008 Executar Verify em JDK 8/21, conferir consumo pelos JARs, bytecode 52, ArchUnit, JaCoCo, PIT, DocLint e Dokka. Executar japicmp no JDK 21 e sondas de fonte, binário e comportamento em JDK 8/21 contra v0.3.0.
- [x] T009 Solicitar revisão ao Claude, consolidar o parecer do Agy, atualizar o changelog e entregar pelo Gitflow com back-merge por PR.
