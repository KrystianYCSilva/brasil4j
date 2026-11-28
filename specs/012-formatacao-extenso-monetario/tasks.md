---

description: "Task list for Spec 012 — Formatação monetária determinística e valor por extenso"
---

# Tasks: Formatação monetária determinística (pt-BR, SPED, CNAB) e valor por extenso

**Input**: Design documents from `/specs/012-formatacao-extenso-monetario/`

- [X] T001 Revisar plano e contrato `contracts/api.md` com o Claude e consolidar os 21 achados (`A1`–`A4`, `M1`–`M9`, `B1`–`B8`) nos artefatos da Spec 012 (`2026-11-28`)
- [X] T002 Executar análise pré-código de consistência entre `spec.md`, `plan.md`, `contracts/api.md` e `tasks.md` registrando em `analysis.md` (`2026-11-28`)
- [X] T003 [US1] TDD (`ApresentacaoMonetariaContractTest`, `LeitorMonetarioContractTest`, `ApresentacaoConsumidorContractTest`): contratos públicos, gancho `valoresForaDoDominio()`, verificação `V.4` (sem eco da entrada) e exemplos estilo consumidor (`TQ-3`) (`2026-11-28`)
- [X] T004 [US1] TDD (`FormatadorMonetarioTest`): formatação determinística (ASCII `0x20` byte a byte) nos 5 perfis, `Builder` (incluindo rejeição de combinações degeneradas), moedas de `0`/`2`/`3` casas e `19`/`38` dígitos sobre `BigInteger` (`2026-11-28`)
- [X] T005 [US1] TDD (`FormatadorMonetarioTest`): leitura por moldura exata (incluindo símbolos `"R1"`, `"(X)"`, `"X-"` e moeda canônica), bijeção e rejeição de `-0,00`, `(R$ 0,00)`, `NBSP`, `'+'`, zeros à esquerda, `> 128` chars e `>= 39` dígitos (`2026-11-28`)
- [X] T006 [US2] TDD (`FormatadorPosicionalMonetarioTest`): formatação posicional `1..64` sobre `BigInteger` (`0`, `19` noves, `38` noves) e rejeição de negativos e estouro de largura (`2026-11-28`)
- [X] T007 [US2] TDD (`FormatadorPosicionalMonetarioTest`): leitura posicional estrita validando `largura`, ASCII `'0'..'9'` e rejeição de `>= 39` dígitos significativos com `IllegalArgumentException` (`2026-11-28`)
- [X] T008 [US3] TDD (`ExtensoMonetarioTest`): escrita cardinal intra-grupo (`0..999`, `"cem"` vs `"cento"`, `10..19`) e `"zero reais"`/`"um real"`/`"um centavo"` (`2026-11-28`)
- [X] T009 [US3] TDD (`ExtensoMonetarioTest`): classes até `999 quadrilhões` (com `,99` via `BigInteger`), omissão de `"um"` antes de `"mil"`, regra da conjunção `"e"` entre classes e preposição `"de"` em múltiplos de milhão+ (`2026-11-28`)
- [X] T010 [US3] TDD (`ExtensoMonetarioTest`): `ModoNegativoExtenso`, `SufixoSubunidadeIsolada`, chave `(codigo, casasDecimais)` em `VocabularioMoedaExtenso`, sobrescrita de `EUR` e concordância `FEMININO` (`GBP/2`, `JPY/0`, `KWD/3`) (`2026-11-28`)
- [X] T011 [P] [US4] TDD (`FinancasTest.kt`, `FinancasJarIT.java`, `FinancasJarIT.kt`): extensões Kotlin explícitas (`-Xexplicit-api=strict`) com paridade completa e consumo pelos JARs empacotados em JDK 8 e JDK 21 (`2026-11-28`)
- [X] T012 [P] [US4] Criar `FormatacaoExtensoExemplosTest.java` e `FormatacaoExtensoKotlinExemplosTest.kt` em `brasil4j-exemplos` (`2026-11-28`)
- [X] T013 Registrar `F-22` e `F-23` em `docs/fontes.md` e atualizar `README.md`, `CHANGELOG.md`, `docs/arquitetura.md` e `brasil4j-exemplos/README.md` (`2026-11-28`)
- [X] T014 Executar `clean verify` completo em JDK 8 e JDK 21 (confirmando igualdade byte a byte e bytecode `52`), mutação PIT (`-Pmutation >= 89%`), revisão adversarial de código com o Codex, atualizar `plan.md`/`analysis.md` e commitar em `feature/012-formatacao-extenso-monetario` (`2026-11-28`)
