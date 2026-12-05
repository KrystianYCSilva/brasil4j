# Implementation Plan — Chave de NF-e e NFC-e

**Branch** `feature/021-chave-nfe` · **Spec** [spec.md](spec.md) · **Revisão** 2026-12-04

## Summary

Interpretar um identificador documental fiscal 4.00 na sua forma contínua. O tipo fica em `identidade.nfe` e compõe um `Cnpj` validado. O módulo de exemplos demonstra a extração do campo 09 do C100. A integração mais ampla do cenário R3 pertence ao aceite da release.

A worktree parte de `da92fb2`, após o MR #30. O recorte responde à decisão em aberto da [arquitetura v0.4.0](../../docs/planejamento/v0.4.0/arquitetura.md#decisão-em-aberto) e segue o [mapa](../../docs/planejamento/v0.4.0/mapa-integracao.md). `Cnpj`, seus modos estritos, `Rejection.of(reason, code)`, `Rejection.getCode()` e o cálculo compartilhado já existem na v0.3.0. A 021 usa o CNPJ inteiro. A representação `RaizCnpj` da 018 e as Specs 017, 019, 020 e 022 ficam fora da cadeia de dependências do núcleo da 021.

## Technical Context

| Área | Decisão |
|---|---|
| Plataforma | Core Java 8, Kotlin com API explícita e target JVM 1.8, Maven Wrapper, bytecode 52 nos dois artefatos. |
| Runtime | JDK no core. Kotlin usa core e stdlib. Reutilizar os contratos de documento, CNPJ, máscara e módulo 11 já publicados. |
| Verificação | JUnit 5, Failsafe, ArchUnit, JaCoCo ≥90/85, PIT 90%, japicmp, DocLint e Dokka. |
| Consumo | Java/Kotlin pelos JARs em JDK 8/21. Exemplos em `brasil4j-exemplos`. |

## Constitution Check

- [x] **I.1–I.3.** Contrato aditivo de tipo, perfil e resultados, com cobertura prevista antes da implementação.
- [x] **II.1–II.3.** O tipo é uma chave documental de Identidade. A composição intracontexto preserva o parser/vínculo do emitente. A aplicação lê o arquivo e interpreta validade fiscal.
- [x] **III.1–III.3.** RED por invariante em checkout isolado de protótipos e consumo nos JARs Java/Kotlin.
- [x] **IV.1–IV.6.** Matriz no [roteiro](quickstart.md) e compatibilidade com a `v0.3.0` final em `ce84367ebafb22d0b75b4d76978d3bb16efb791a`.
- [x] **V.1–V.6.** Autoridade, edição, escopo e vetores na [pesquisa](research.md). Forma antes do DV, zeros preservados e diagnóstico fixo.
- [x] **VII.1–VII.4.** Worktree própria e futuro PR de implementação para `develop` com checks do Gitflow.

### Design Quality Gate

- [x] **VI.1–VI.2.** Identificar, interpretar e validar em etapas com um único parser CNPJ por entrada e uma única regra de DV global.
- [x] **VI.3–VI.4.** Reaproveitar `Document`, `DocumentParser`, `ValidationRule`, `DocumentFormatter` e os blocos existentes. Padrões e alternativas estão explicitados.
- [x] **VI.5–VI.6.** API Java mínima, perfil obrigatório e fachada Kotlin que delega ao Java.
- [x] **VI.7–VI.8.** Fronteiras ArchUnit e casos com vetores independentes para os dois DVs. JARs em duas JVMs.
- [x] **VI.9.** Design aprovado pelo Claude na rodada 2. A revisão do diff de implementação pertence a T018.

## Design Decisions

| Tópico | Decisão | Alternativa avaliada | Regras |
|---|---|---|---|
| Fronteira CNPJ | Colocar `ChaveNfe` e seu perfil em `io.github.brasil4j.identidade.nfe`. O tipo identifica um documento e conserva o emitente como `Cnpj`. O recorte C100 permanece na aplicação/exemplo. | Um contexto `fiscal.nfe` dependendo de `identidade.cnpj` pediria exceção a II.3. Entregar o emitente como texto e duplicar regras de CNPJ diminuiria a paridade com o parser publicado. | II.1–II.3, VI.2, AR-5 |
| Direção das dependências | Autorizar JDK, pacote próprio, raiz exata `identidade`, `mascara`, `verificacao` e somente as classes `Cnpj` e `CnpjValidationMode` em `identidade.cnpj`. Bloquear o uso de `identidade.nfe` de volta pelos demais pacotes do core. Em T006, documentar a regra específica do pacote na tabela de arquitetura e verificar as duas direções por ArchUnit. A raiz `identidade` é correspondência exata, sem subpacotes. A regra pertence ao mesmo incremento que o pacote. | Uma abertura ao pacote inteiro de CNPJ permitiria acoplamento a formatadores legados, raiz de inscrição e detalhes internos. | II.3, VI.7, AR-4–AR-8 |
| Perfil e composição | Uma fábrica de `DocumentParser` recebe `PerfilChaveNfe`. A chave primeiramente confere gramática e modelo, passa o segmento completo ao `Cnpj.parser` estrito uma vez e conserva o objeto obtido. `ChaveNfe` é um valor final que implementa `Document` por composição, com canônico e emitente já interpretado. Conserva igualdade e hash canônicos e marcador de apresentação oculto. `withRule` usa o decorador existente. | Aceitar `CnpjValidationMode` na chave exporia `FORMAT_ONLY`. Usar o builder de documento com regra de CNPJ e construir o objeto pela segunda vez acrescentaria interpretação duplicada. Herdar de `AbstractDocument` com um `Cnpj` retido se afastaria da restrição DQ-13 à base esquelética sem estado adicional. | VI.1–VI.4, V.3–V.4 |
| DVs | Reusar `DocumentMask` sem literais para a gramática por posição. Configurar o `Modulus11.builder()` já publicado com um DV, pesos cíclicos 2–9, ASCII menos 48 e mapeamento 0/1 → 0. O parser do emitente conserva a sua política e seus dois DVs. | Uma segunda fórmula no pacote criaria duplicação. Usar o preset `cnpj()` no valor completo calcularia dois DVs e trataria posição 43 como DV. | VI.2, V.2–V.6 |
| Diagnóstico | Reutilizar `MISSING`, `INVALID_FORMAT` e `INVALID_CHECK_DIGITS`. A rejeição do CNPJ por DV recebe `DV_EMITENTE`; os demais motivos nativos do parser interno mapeiam para `INVALID_FORMAT` sem código. A chave usa `DV_CHAVE` para seu DV próprio. | Uma nova categoria por etapa fragmentaria o contrato compartilhado. Diagnósticos com o identificador completo exporiam dados. | V.4, VI.3, JA-5–JA-6 |
| Nomes | Tipos, perfis e getters específicos usam os termos brasileiros do domínio, como nas APIs de inscrições. `parser` e `getCanonicalValue` conservam os nomes dos contratos compartilhados. | Duplicar o canônico em um getter em português criaria dois acessos para a mesma informação. | VI.5, DQ-1, JA-2 |
| Kotlin | A extensão anulável recebe perfil explícito e devolve o contrato Java. | Duplicar tipos ou fórmulas no adaptador ampliaria a superfície sem uma regra Kotlin própria. | VI.6, KA-1, KA-3–KA-4 |

### Estratégia de testes

| Rastreio | Prova planejada |
|---|---|
| FR-001/002, SC-001 | Todos os nove campos, ambos os modelos em ambos os perfis, tamanhos 43/45, prefixo XML, máscara, espaços, nulo, vazio, Unicode na largura exata (dígito árabe-índico, letra de largura cheia e par substituto), caixa e letras em posições 7/18 e fora da base. Vetor que mantém UF e AAMM fora de catálogo como texto. |
| FR-003/004, SC-002 | CNPJ válido com DV global errado, CNPJ inválido com DV global certo, falha dupla e bloqueio F-05 de 14 zeros mesmo com DV global certo. Vetores independentes para restos 0, 1 e ≥2, pesos reiniciados e conversão de letras. Verificar diagnóstico por etapa, prioridade da gramática/modelo e as duas saídas de uma entrada sintética de origem CPF. |
| FR-005, SC-002 | `DocumentParserContractTest` para os dois perfis. Igualdade entre perfis quando o canônico é igual. Rejeição, resultado, exceção e `toString` da chave com sigilo. Conferir a apresentação publicada do `Cnpj` após acesso explícito. Regra externa com zero chamadas sobre rejeição nativa e uma chamada após o aceite. Kotlin cobre receptor nulo e campos/DVs. |
| FR-006, SC-003 | Vetores C100 da edição fixada em um recurso independente. Usar o campo 09 em exemplos Java/Kotlin, com asserções de formato e DV. Os exemplos rodam em Surefire. Uma verificação Failsafe reproduz os mesmos casos e comprova a origem nos JARs em JDK 8 e 21. |

## Project Structure

- Documentação em `specs/021-chave-nfe/`.
- Core e testes em `brasil4j-core/src/main/java/io/github/brasil4j/identidade/nfe/` e `brasil4j-core/src/test/java/io/github/brasil4j/identidade/nfe/`.
- Kotlin em `brasil4j-kotlin/src/main/kotlin/io/github/brasil4j/kotlin/identidade/nfe/ChavesNfe.kt`, com testes no pacote correspondente.
- Consumo C100 em `brasil4j-exemplos`. Os protótipos preexistentes em `fiscal/nfe` são evidência local para o futuro TDD isolado.

## Complexity Tracking

A composição proposta é intracontexto e usa dois tipos publicados de CNPJ. Documentar a regra no início de T006 e conferir sua aplicação por ArchUnit no gate de implementação. A mudança pública é aditiva e a evidência de regressão usa os parsers da v0.3.0.
