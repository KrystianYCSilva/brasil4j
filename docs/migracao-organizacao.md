# Migração para `github.com/brasil4j/brasil4j`

Checklist executado pelo mantenedor ([ADR-0012](adr/0012-repositorio-na-organizacao.md)). O repositório oficial passa a ser `brasil4j/brasil4j`, público; o repositório pessoal atual permanece público e será arquivado ao final. Nenhum passo envolve gravar token ou chave em arquivo: use `gh auth login` e o gerenciador de segredos.

A ordem importa: o Central publica `url` e `scm` apontando para a organização ([ADR-0010](adr/0010-publicacao-no-central.md)), então o repositório novo precisa estar público e com as tags **antes** da publicação.

## 1. Preparar

- [ ] Todos os PRs abertos no repositório pessoal estão integrados ou anotados para serem reabertos no novo (issues e PRs não migram com `git push`).
- [ ] Conferir a organização `brasil4j`: dono, 2FA obrigatório e permissão de Actions.
- [ ] Anotar os commits das tags: `git rev-parse v0.1.0^{commit} v0.2.0^{commit} v0.3.0^{commit} v0.3.1^{commit} v0.3.2^{commit}` (esperado `8a6780d`, `8e94704`, `ce84367`, `422f8a3`, `d2fa039`).

## 2. Criar o repositório

- [ ] `gh repo create brasil4j/brasil4j --public --description "Biblioteca de domínio brasileiro para Java e Kotlin."` (sem README, licença nem `.gitignore`, para o primeiro push não conflitar).

## 3. Levar o histórico

Num clone do repositório pessoal, a partir das referências remotas atualizadas (nunca de branches locais, que podem estar defasadas ou nem existir):

```sh
git fetch origin --prune --tags
git remote add org https://github.com/brasil4j/brasil4j.git
git push org refs/remotes/origin/main:refs/heads/main
git push org refs/remotes/origin/develop:refs/heads/develop
```

Antes da primeira tag, executar a configuração do passo 5 a partir da versão revisada do script com destino explícito `-Repo brasil4j/brasil4j`. Conferir na organização a regra ativa `release-tags`: permite criação e impede alteração e exclusão de `v*`. Adiar o PR de teste do passo 5 até a chegada da v0.3.2.

```sh
# Exemplo para a primeira tag. Enviar somente uma por vez.
git push org refs/tags/v0.1.0:refs/tags/v0.1.0
```

- [ ] Conferir no destino: `git ls-remote org refs/heads/main refs/heads/develop` deve mostrar os mesmos commits de `git rev-parse origin/main origin/develop`.

- [ ] Branches de feature ativas (por exemplo, as das Specs 016–030): enviar só as que continuam em uso, com `git push org refs/remotes/origin/feature/NNN-nome:refs/heads/feature/NNN-nome`. Branches `backup/*`, `tmp/*` e as já integradas ficam de fora.
- [ ] Conferir que as tags apontam para os mesmos commits do passo 1: `git ls-remote --tags org`.
- [ ] Disparo do `release.yml` no push de cada tag. O GitHub usa o workflow do commit da tag; confira com `git ls-tree --name-only <tag> .github/workflows/`:

  | Tag | Workflows no commit da tag | Efeito do push |
  | --- | --- | --- |
  | `v0.1.0` | `verify.yml` | Nenhuma Release |
  | `v0.2.0` | `verify.yml` | Nenhuma Release |
  | `v0.3.0`, `v0.3.1` e `v0.3.2` | `release.yml`, `verify.yml` | `release.yml` confere se a tag está em `main` e se a versão do POM bate, e cria a Release com os JARs e a seção do CHANGELOG |

- [ ] Se a execução de qualquer tag com workflow não aparecer em **Actions** ou falhar, não mova nem recrie a tag: corrija a causa (por exemplo, `main` ainda não enviado) e use **Re-run jobs**; se não houver execução, crie a Release à mão como no passo 4, com `--verify-tag`.

## 4. GitHub Releases das tags antigas

Para cada versão, executar o envio individual do passo 3, verificar o commit e concluir a Release antes de enviar a próxima tag. Ordem: v0.1.0, v0.2.0, v0.3.0, v0.3.1 e v0.3.2. Os comandos abaixo são exemplos por versão.

- [ ] Conferir a Release de cada tag com workflow criada no passo 3 (ou criá-la como abaixo, com `--verify-tag`).
- [ ] Criar as Releases da `v0.1.0` e da `v0.2.0` sem tocar nas tags, com as notas da seção correspondente do `CHANGELOG.md` de `develop`:

```sh
gh release create v0.1.0 --repo brasil4j/brasil4j --verify-tag --title "brasil4j 0.1.0" --notes-file notas-0.1.0.md
gh release create v0.2.0 --repo brasil4j/brasil4j --verify-tag --title "brasil4j 0.2.0" --notes-file notas-0.2.0.md
```

Gere cada arquivo de notas com o mesmo `awk` do `release.yml` (`index($0, "## " v " ") == 1`). Mantenha sempre `--verify-tag`: sem ele, o `gh` criaria uma tag nova se o nome não existisse. Preservar os anexos originais e comparar seus SHA-256 com os da origem, inclusive o Javadoc e o SHA256SUMS.txt da v0.1.0. Nas versões 0.3.x, o workflow recompila os JARs. Se os hashes divergirem, comparar nomes e conteúdo descompactado de todas as entradas, inclusive o manifesto. Se apenas horários ou compressão do ZIP variarem, registrar os dois hashes e obter o aceite do mantenedor. Se qualquer conteúdo variar, bloquear o avanço até esclarecer a diferença e obter uma decisão explícita. Não substituir anexos automaticamente.

## 5. Configurações e proteção (antes das tags, exceto o PR de teste)

- [ ] `pwsh scripts/github/apply-repo-settings.ps1` (simulação) e depois `pwsh scripts/github/apply-repo-settings.ps1 -Apply`. O padrão do script já é `brasil4j/brasil4j`. Ele aplica os rulesets de `main`, `develop` e tags `v*` e as opções de merge (GF-1, GF-5, GF-6).
- [ ] Conferir em **Settings**: branch padrão `develop`, sem exclusão automática de branches, auto-merge ligado, merge por rebase desligado, Issues ligadas.
- [ ] **Actions**: permitir as ações usadas nos workflows; `GITHUB_TOKEN` com as permissões declaradas nos próprios workflows. O CI não usa outros secrets.
- [ ] **Dependabot**: ligar alertas e atualizações (o `.github/dependabot.yml` já mira `develop`).
- [ ] **Segurança**: secret scanning e push protection ligados.
- [ ] Rodar o CI num PR de teste para `develop` e confirmar os checks `verify (8)`, `verify (21)`, `api-compatibility` (base `v0.3.2`) e `mutation`.

## 6. Integrar esta migração

- [ ] Abrir no repositório novo os PRs pendentes que apontam POM, README e scripts para a organização.
- [ ] Atualizar o remoto local e o das worktrees: `git remote set-url origin https://github.com/brasil4j/brasil4j.git` (as worktrees compartilham o remoto do clone).
- [ ] Avisar os demais agentes e colaboradores do novo endereço.

## 7. Publicar no Central

- [ ] Seguir o [passo a passo do mantenedor](publicacao-central.md#passo-a-passo-do-mantenedor), na ordem 0.1.0 → 0.2.0 → 0.3.0 → 0.3.1 → 0.3.2.

## 8. Arquivar a origem pública

- [ ] Confirmar os cinco pares de coordenadas core e Kotlin em consumidores isolados, as cinco Releases, os checks e os links públicos do POM.
- [ ] Conferir a transferência das pendências. Antes de arquivar, publicar por PR um aviso no README da origem e atualizar a descrição com o endereço novo.
- [ ] O mantenedor arquiva a origem mantendo a visibilidade pública. Conferir acesso público e estado somente leitura.
