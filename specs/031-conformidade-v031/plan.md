# Plano da Spec 031 — manutenção da v0.3.1

**Branch** `hotfix/0.3.1` · **Base** `v0.3.0` (`ce84367`) · [Spec](spec.md)

## Resumo e contexto técnico

Conferir as regras em produção antes de rotular comportamentos como oficiais. Java 8 no núcleo, adaptador Kotlin, Maven Wrapper e JUnit. Os testes de aceitação usam os JARs efetivos. A compilação usa JDKs 8 e 21, bytecode 52, JaCoCo, ArchUnit, PIT, japicmp, DocLint e Dokka.

## Constituição e Design Quality Gate

| Decisão | Evidência esperada | Regras |
| --- | --- | --- |
| Escopo e responsabilidades | Perfis publicados ficam nas classes existentes. A política de campo fica no exemplo consumidor e usa `ValidationRule<Cpf>`. | I.1–I.3, II.1–II.3, VI.1–VI.3 |
| Padrões | Composição pelo contrato de regra existente. Um validador de eventos ou um seletor pela data de hoje ampliaria as responsabilidades. | V.6, VI.4 |
| API e arquitetura | Exercitar a API Java e o adaptador Kotlin já publicados. Compatibilidade pelas três dimensões e pelos JARs. | I.2, IV.1–IV.6, VI.5–VI.8 |
| Fontes e privacidade | Vincular campos, algoritmos e testes. A exibição mascarada é explícita e os diagnósticos omitem o valor. | V.2–V.6 |
| Revisões e entrega | Revisão pelo Claude antes dos testes da candidata e antes da integração. PR do hotfix para `main`, tag, GitHub Release e PR de back-merge para `develop`. | VI.9, VII.1–VII.4 |

## Estrutura e estratégia

Adicionar casos aos JarITs de CPF/CNPJ e aos exemplos de contratos existentes. Revisar `docs/fontes.md`, Javadocs pertinentes e os templates de planejamento e tarefas. As decisões e vetores ficam em [research.md](research.md). O incremento caracteriza contratos existentes. Qualquer divergência normativa confirmada inicia um ciclo RED/GREEN isolado. Preservar a implementação quando a caracterização confirma a equivalência.
