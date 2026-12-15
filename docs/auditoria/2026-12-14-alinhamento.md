# Auditoria de alinhamento · 2026-12-14

Comparação da documentação com o código e as tags, feita sobre `develop` em `9f1c4cb`. Escopo: `README.md`, `CHANGELOG.md`, `docs/**`, `.context/**`, `MEMORY.md` e `specs/*/{spec,plan,tasks,analysis}.md`. Links relativos e âncoras foram conferidos por script em todos os `.md` versionados (exceto as camadas de IA instaladas, `.agents/` e `.claude/`).

Severidade: **alta** quando o leitor tira uma conclusão errada sobre o que foi lançado ou publicado; **média** quando o estado registrado está desatualizado; **baixa** para forma e navegação.

## Divergências

| # | Item | Divergência | Evidência | Correção | Sev. |
| --- | --- | --- | --- | --- | --- |
| D1 | Publicação no Central | O README e o git-flow dizem que a publicação depende da verificação do namespace. O namespace `io.github.brasil4j` foi aprovado; nada foi publicado. | `README.md:11`; `.context/workflows/git-flow.md:24` × decisão do mantenedor (2026-12-14) | Registrar namespace verificado e publicação manual pendente, feita pelo mantenedor. | Alta |
| D2 | Status das specs 006–015 | A linha de status parou no estágio de planejamento ("pronta para planejamento", "Ready for implementation"), embora as tarefas estejam 100% marcadas e as entregas estejam na `v0.3.0`. | `specs/010-contratos-documentos/spec.md:5`, `specs/015-conformidade-pre-release/spec.md:5` (e 006, 008, 009, 011–014) × `git ls-tree v0.3.0` (`Nis.java`, `Dinheiro.java`, `CalculadoraFinanceira.java`, `FormatadorMonetario.java`, `Juros.java`, `CtpsProfile.java`, `RegraDominio.java`, `Modulus11.java`, módulo `brasil4j-exemplos`) e `CHANGELOG.md:13` | Status "Entregue na v0.3.0". | Média |
| D3 | Status da Spec 007 | O cabeçalho já avisa a substituição, mas o status diz "Especificada, pronta para planejamento". | `specs/007-composicao-identidade/spec.md:7` × `git ls-tree v0.3.0` sem `identidade/composicao`; `CHANGELOG.md:17` | Status "Substituída pela Spec 010; não lançada". | Média |
| D4 | Status das specs 001–005 | "Approved" não diz se a entrega saiu. | `specs/00{1..5}-*/spec.md:5` × `git ls-tree v0.1.0` (`Cnpj.java`, `Cpf.java`), `v0.2.0` (`geografia/`, perfil `central` no `pom.xml`) | Status com a tag de entrega; a 004 registra que o envio ao Central está pendente. | Baixa |
| D5 | Verificação final | 001–004 não têm `analysis.md`; 005–015 não têm uma seção final que ligue tarefas, tag e CHANGELOG. | `specs/001-fundacao/` (sem `analysis.md`); `specs/015-conformidade-pre-release/analysis.md` termina na evidência de execução | Acrescentar "Verificação final · 2026-12-14" (tag, commit, CHANGELOG, tarefas). | Baixa |
| D6 | Citações a `.tmp/` | Análises citam logs em `.tmp/`, área local ignorada pelo git (`.gitignore:31`) que não existe num clone. | `specs/007-composicao-identidade/analysis.md:19,42,53,70`; `specs/010-contratos-documentos/analysis.md:153,168`; `specs/014-ctps-historica/analysis.md:9,13,27,46,94` | Trocar o caminho por "evidência local arquivada fora do repositório", mantendo hashes e números. | Média |
| D7 | Âncora quebrada | `#engenharia-jvm` era uma seção da constituição v0.5.0; o conteúdo hoje é o princípio VI (VI.3). | `specs/007-composicao-identidade/research.md:5`; `docs/planejamento/v0.3.0/descoberta/010-contratos-documentos/recorte.md:7` × `.specify/memory/constitution.md:43` | Apontar para `#vi-design-and-test-quality` e citar VI.3. | Baixa |
| D8 | Lista de specs do README | A Spec 015 (entregue na v0.3.0) não aparece; as specs 016, 017 e 019–030 também não, sem menção ao planejamento da v0.4.0. | `README.md:15-29` × `specs/015-conformidade-pre-release/`, `CHANGELOG.md:73` | Incluir a 015 e uma linha para as specs planejadas da v0.4.0. | Média |
| D9 | Requisitos sem as Specs 012 e 018 | Não há RF para formatação monetária e extenso (012, lançada) nem para inscrições cadastrais (018, integrada). | `docs/requisitos.md:7-22` × `CHANGELOG.md:43` (012), `CHANGELOG.md:5` (018), `docs/fontes.md:26-27,31-32` (F-22, F-23, F-27, F-28) | Acrescentar RF-14 (012) e RF-15 (018), só com o que já foi entregue. | Média |
| D10 | MEMORY.md | Estado de 2026-12-03: "próxima spec 016" e "sem pendências". Hoje 016–030 estão planejadas em `develop`, a 018 foi integrada (#28) e há migração e publicação pendentes. | `MEMORY.md:5-16` × `git log` (`79a5702` #28, `9f1c4cb` #46) | Atualizar estado, pendências e próxima spec (031 na data original, 032 em 15/12). | Média |
| D11 | Estado da 018 no planejamento da v0.4.0 | O mapa diz "Implementada e validada localmente" e "integração pendente"; a implementação entrou em `develop` no mesmo dia pelo PR #28. O status da spec diz "Implementação revisada localmente". | `docs/planejamento/v0.4.0/mapa-integracao.md:14,22`; `specs/018-inscricoes-cadastrais/spec.md:7` × `79a5702` (2026-12-04) | **Não alterado** (área do Codex). Proposta: status "Integrada em `develop` (#28), não lançada" e mapa atualizado na próxima rodada do planejamento. | Média |
| D12 | Repositório oficial | POM, script de settings e quickstart da 004 apontam para o repositório pessoal, que seria privado pela decisão anterior, substituída pelo arquivamento público em 15/12. | `pom.xml:11-27`; `scripts/github/apply-repo-settings.ps1:16`; `specs/004-publicacao-central/quickstart.md:23` | Parcial. POM, script e README na branch `feature/migracao-org-brasil4j`; tags pelo overlay de metadados do bundle. O README deixa de apontar o quickstart da 004, que fica como registro histórico da spec. | Alta |
| D13 | CHANGELOG nas tags | A `v0.1.0` não tem `CHANGELOG.md` nem `release.yml`; a seção 0.1.0 foi escrita depois. As seções 0.2.0 e 0.3.0 de `develop` são idênticas às das tags. | `git show v0.1.0:CHANGELOG.md` (ausente); `CHANGELOG.md:104,110` | Nenhuma: registro histórico. | Baixa |
| D14 | ADRs | As decisões estão espalhadas em AD-n, AR-n e specs, sem registro único. | `docs/planejamento/v0.*/arquitetura.md`; `.context/patterns/architecture.md` | Criar `docs/adr/` retrospectivo. | Baixa |

Itens conferidos sem divergência: os usos de "oficial" em código e docs seguem V.5 (`F-09` sustenta "nome oficial" das UFs; `NisRules` e `ExtensoMonetario` negam caráter oficial); os pacotes listados em `docs/arquitetura.md:17-35` existem em `brasil4j-core`; o CHANGELOG da 0.3.0 cobre as Specs 006 a 015.

## Specs 016–030

Todas existem em `develop` (a 020 entrou pelo PR #46). Implementação só na 018. As demais têm documentação aprovada e tarefas abertas; o desenvolvimento está com o Codex, em `feature/NNN-*`.

| Spec | Tarefas | Estado | Falta para fechar |
| --- | --- | --- | --- |
| 016 Países | 0/26 | Planejamento revisado | T001–T026; nenhuma dependência. |
| 017 Datas e competências | 0/25 | Pronta para implementação | Introduz `tempo` e o ArchUnit de AR-10 (T020). Bloqueia 022. |
| 018 Inscrições cadastrais | 18/18 | Integrada em `develop` (#28) | Atualizar status e mapa (D11); entra no CHANGELOG da 0.4.0, já registrado em "Não lançado". |
| 019 CNAE e CBO | 0/18 | Planejamento revisado | T001–T018. |
| 020 Calendário | 0/18 | Planejamento aprovado | Depende de 022 (T001) e da aresta AR-10 (T002). |
| 021 Chave de NF-e | 0/18 | Documentação aprovada | Decisão de fronteira de `fiscal.nfe` registrada no mapa como bloqueio do design. |
| 022 Vigências | 0/21 | Documentação aprovada | Depende de 017. Libera 020, 023, 024, 028, 029. |
| 023 RG e CIN | 0/18 | Documentação aprovada | Depende de 022. |
| 024 CNH | 0/18 | Documentação aprovada | Depende de 022. |
| 025 Título de eleitor | 0/18 | Aguarda autorização | Autorização do mantenedor. |
| 026 CGC | 0/18 | Aguarda autorização | Autorização do mantenedor. |
| 027 Processo CNJ | 0/18 | Aguarda autorização | Autorização do mantenedor. |
| 028 RNM e CRNM | 0/18 | Aguarda autorização | Depende de 022. |
| 029 Passaporte | 0/18 | Aguarda autorização | Depende de 022; exemplos dependem de 016. |
| 030 Município e CEP | 0/18 | Aguarda autorização | Autorização do mantenedor. |

Fontes: `specs/0NN-*/spec.md` (linha de status), contagem de `- [x]` em `tasks.md`, `docs/planejamento/v0.4.0/mapa-integracao.md:16-34,60-66`. A branch `feature/015-municipio-cep` é a numeração anterior da 030 e pode ser descartada pelo dono quando conveniente.

## Correções aplicadas nesta rodada

D2–D10 e D14 na branch `feature/docs-alinhamento-adrs`; D1 também em `.context`. D11 fica como proposta. D12 segue nas branches `feature/central-overlay-metadados` e `feature/migracao-org-brasil4j`.

## Não verificado

- O conteúdo dos portais externos (Central, GitHub da organização): a auditoria vê só o repositório.
- A validade das URLs externas citadas em `docs/fontes.md`.
- As evidências arquivadas fora do repositório (`.tmp/`); a auditoria só registra que as análises as citam.

## Revisão independente

Rodada 1 (2026-12-14), sobre as três branches empilhadas:

- **Codex, papel TL:** reprovou com dois MUST FIX e cinco SHOULD FIX. Todos foram reproduzidos na fonte e aceitos: a busca do overlay passou a ser validada pela árvore XML; o envio passou a usar o ZIP já conferido; o roteiro de migração cita o `release.yml` de cada tag; a conferência de `url` e `scm` vale para o POM pai, herdado pelos módulos; os ADRs 0010 e 0012 separam decisão, implementação e estado; o ADR-0004 registra o japicmp em CI desde a v0.2.0 (T010 da Spec 005); o README deixa de apontar o quickstart da 004.
- **Antigravity, papel QA:** não executado. O CLI recusou por cota esgotada (HTTP 429).

Rodada 2 (2026-12-14, última pelo limite de duas rodadas):

- **Codex, papel TL:** reprovou com um MUST FIX e quatro achados menores, todos aceitos depois de conferidos: o envio exige o SHA-256 anotado pelo mantenedor (`--expected-sha256`) e manda os mesmos bytes verificados; POM com elementos reais já corretos fica intacto mesmo com `<url>` em comentário; o checklist da v0.4.0 confere `url` e `scm` antes da tag e suspende a publicação se o bundle aplicar overlay; o roteiro de migração envia `main` e `develop` por refspec a partir de `origin`; o índice dos ADRs reconhece 0010 e 0012 como primeiro registro.
- **Codex, papel QA (no lugar do Antigravity):** reprovou com três MUST FIX e um SHOULD FIX, todos aceitos: teste de `--upload` pelo ponto de entrada (sem Maven, bytes conferidos e nenhuma requisição com hash divergente); teste que fixa a recusa de mudança fora de `url` e `scm`; conferência registrada dos POMs dos módulos nos bundles; recusa com mensagem para `.sha256` ausente, vazio ou inválido.

Não houve terceira rodada. As correções da rodada 2 foram verificadas pelos testes (16 casos) e pelo ensaio dos bundles, sem novo parecer externo.

O registro integral dos pareceres fica fora do git, em `.squad-reviews/`.

## Atualização de 15/12/2026 sobre a base b757cef

A tabela original retrata 9f1c4cb. Para a retomada prevalecem as verificações abaixo. A numeração das linhas corresponde a b757cef.

| Item | Evidência da entrega | Conferência na base | Severidade e encaminhamento |
| --- | --- | --- | --- |
| Conformidade | CHANGELOG.md:19–23, tag v0.3.1 em 422f8a3 | specs/031-conformidade-v031/tasks.md, 9 tarefas marcadas | Média. Registrar 031 como entregue e reservar 032 para a próxima spec nova. |
| Dependências | CHANGELOG.md:13–17, tag v0.3.2 em d2fa039 | pom.xml:44–45,95,165 e brasil4j-core/pom.xml:51 | Alta. Usar v0.3.2 no japicmp. As versões dos PRs #5, #31, #33 e #34 já estão na base. Manter JUnit 5.14.5 conforme IV.1 e docs/planejamento/v0.3.2/validacao.md em vez de integrar #32. |
| Inscrições | CHANGELOG.md:5–7 | specs/018-inscricoes-cadastrais/tasks.md, 18 tarefas marcadas | Média. Integrada em develop, fora da v0.3.2. |
| Continuidade | specs/017-datas-competencias/tasks.md, T001 e T002 | 270 caixas abertas nos tasks.md de 016–030, exceto 018 | Média. Retomar a 017 após a migração. A 020 existe. Não inferir conclusão de implementação por contagem. |
| Migração | Decisão de 15/12 registrada no ADR-0012 | ADR-0010 e GF-7/GF-8 | Alta. Preservar a origem pública, publicar cinco versões em ordem e arquivar a origem após validação. |

### Revisão independente da reconciliação

Em 15/12, Claude TL aprovou com ressalvas os deltas locais b757cef..9f322d4 e 9f322d4..71b65cf (VI.9). A revisão foi estática, anterior aos ajustes abaixo. Não substitui os checks dos PRs.

- ADR-0004, D10 e D12: corrigidas a referência do japicmp e as notas históricas de numeração e visibilidade.
- ADR-0010 e ADR-0012: explicitadas as cinco versões e as referências aos PRs originais.
- Migração: a regra de tags impede atualização e exclusão, mas permite criação. Aplicar após criar as branches e antes de enviar tags. Para JARs reconstruídos, distinguir diferenças de empacotamento de alterações de conteúdo.
- Guia do Central: corrigido o bloco de comandos e delimitado o ensaio histórico. Os 17 testes locais passaram, incluindo os POMs das cinco tags e o transporte simulado. Os ZIPs assinados de 0.3.1 e 0.3.2 ainda exigem ensaio.
- O seletor de URL pressupõe a indentação dos POMs históricos. Mantido por ora porque as cinco tags passam e a ausência da correspondência interrompe o processo. Reavaliar ao mudar o formato do POM.
