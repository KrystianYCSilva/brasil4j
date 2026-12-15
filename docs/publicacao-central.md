# Publicação no Maven Central das versões lançadas

As cinco tags de `v0.1.0` a `v0.3.2` já existem como GitHub Releases. Este guia gera o bundle do Maven Central de cada uma sem alterar a tag. O namespace `io.github.brasil4j` está **Verified** no Portal desde 2026-12 e nenhuma versão foi publicada ainda. A publicação é feita pelo mantenedor, à mão, seguindo o [passo a passo](#passo-a-passo-do-mantenedor). A decisão e as alternativas estão no [ADR-0010](adr/0010-publicacao-no-central.md).

## Pré-requisitos

- Python 3 (somente biblioteca padrão) e Git, com `origin/main` atualizado (`git fetch origin --tags`).
- `JAVA_HOME` apontando para um **JDK 21**. O perfil `central` exige `[21,22)` e o script recusa outra versão.
- `MAVEN_GPG_KEY` com a chave privada OpenPGP do mantenedor em formato ASCII armored. `MAVEN_GPG_PASSPHRASE` é necessária se a chave tiver senha. Injete os dois pelo ambiente do processo (gerenciador de segredos). Nunca grave a chave em arquivo do repositório, log ou prompt. O script não imprime esses valores.
- A chave pública correspondente deve estar distribuída em um servidor de chaves, para o Central validar as assinaturas.
- Somente para `--upload`: `CENTRAL_TOKEN_USERNAME` e `CENTRAL_TOKEN_PASSWORD`, o *user token* gerado no Portal.

## Gerar o bundle de uma tag

```powershell
python scripts/central-bundle.py --tag v0.1.0
python scripts/central-bundle.py --tag v0.2.0
python scripts/central-bundle.py --tag v0.3.0
python scripts/central-bundle.py --tag v0.3.1
python scripts/central-bundle.py --tag v0.3.2
```

O script:

1. confere que a tag existe e é ancestral de `origin/main`;
2. exporta a tag com `git archive` para um diretório temporário novo (a árvore de trabalho e as tags não são tocadas);
3. aplica a sobreposição de POMs, se a tag não tiver o perfil `central` (veja abaixo);
4. aplica a sobreposição de metadados em toda tag (veja abaixo) e imprime o commit da tag que será construído;
5. exige JDK 21 e `MAVEN_GPG_KEY` e executa `mvnw -B -ntp -Pcentral clean deploy` nesse diretório (o perfil fixa `skipUpload=true` e `autoPublish=false`);
6. copia o ZIP para `target/central-bundles/brasil4j-<versão>-central-bundle.zip` (altere com `--out`), grava o SHA-256 em `.sha256` ao lado e lista as entradas.

Opções: `--out DIR`, `--keep-workdir` (mantém o diretório temporário) e `--upload` (abaixo). Gerar e enviar são execuções separadas: o envio nunca reconstrói o bundle.

Cada bundle contém os três GAVs `io.github.brasil4j:brasil4j` (POM pai), `brasil4j-core` e `brasil4j-kotlin`, na versão da tag, com JAR principal, `-sources` e `-javadoc`, além de `.asc`, `.md5` e `.sha1` por arquivo. O módulo `brasil4j-exemplos` (v0.3.0) fica em um perfil próprio fora do reator padrão, tem `maven.deploy.skip` e é bloqueado por regra do Enforcer quando combinado com `-Pcentral`; ele não entra no bundle.

## Sobreposição de POMs da v0.1.0

O POM da v0.1.0 não tem o perfil `central` (sem fontes, sem JavaDoc anexado, sem assinatura, sem metadados exigidos pelo Central). O commit que introduziu o perfil já contém código de IBGE e UF e está em `0.2.0-SNAPSHOT`, então não serve como fonte fiel da 0.1.0. Por isso o script usa o código exatamente como está na tag e substitui apenas `pom.xml`, `brasil4j-core/pom.xml` e `brasil4j-kotlin/pom.xml` pelos da `v0.2.0`, trocando a versão `0.2.0` por `0.1.0` (inclusive `<scm><tag>`). Regra geral: se o POM raiz da tag não tem o perfil `central`, aplica-se a sobreposição; se a lista de módulos divergir da base ou a versão do POM não corresponder à tag, o script recusa e não improvisa.

A diferença entre os POMs é somente de empacotamento e metadados (perfil `central`, nome, descrição, URL, desenvolvedores, SCM e fase do JavaDoc/Dokka). Dependências, plugins de compilação e testes são os mesmos. O bundle, porém, não é byte a byte o que a tag original construiria: o POM publicado difere do POM da tag. Registre isso ao publicar.

## Sobreposição de metadados (todas as tags)

As tags de `v0.2.0` a `v0.3.2` apontam `url` e `scm` para o repositório pessoal do mantenedor, que será arquivado e permanecerá público; a `v0.3.0` ainda registra `<scm><tag>HEAD</tag>`. O POM publicado no Central é imutável, então o script reescreve, só no POM raiz do diretório temporário:

- `<url>` do projeto para `https://github.com/brasil4j/brasil4j`;
- `<scm>`: `connection`, `developerConnection` e `url` para o mesmo repositório, e `tag` para o nome da tag (`v0.1.0`, `v0.2.0`, `v0.3.0`, `v0.3.1`, `v0.3.2`).

Os `developers` (perfil do mantenedor, que continua público), as dependências, os plugins e o código ficam exatamente como na tag. O script recusa o bundle se o POM não tiver `<scm>` ou se sobrar alguma referência ao repositório antigo. Depois da troca, o script confere o resultado na árvore XML: `url` e os quatro filhos de `scm` são únicos e têm os valores esperados, e nenhum outro elemento mudou; um `<url>` em comentário não conta. O teste `python3 scripts/tests/test_central_bundle.py` cobre essas regras.

Os POMs de `brasil4j-core` e `brasil4j-kotlin` não declaram `url` nem `scm`: herdam do POM pai (`brasil4j`), que vai no mesmo bundle. A conferência é feita no POM pai, e nos POMs dos módulos basta confirmar que não há referência ao repositório antigo.

Consequência: o POM publicado difere do POM da tag nos metadados acima (e, na 0.1.0, também pela sobreposição de POMs). As tags não mudam e nenhuma tag nova é criada ([ADR-0010](adr/0010-publicacao-no-central.md)). Como `scm.tag` aponta para a tag, o repositório da organização precisa estar público e com as tags `v*` antes da publicação ([ADR-0012](adr/0012-repositorio-na-organizacao.md)).

## Envio ao Portal (`--upload`)

```powershell
python scripts/central-bundle.py --tag v0.3.0 --upload --expected-sha256 <sha256 conferido> --dry-run   # só mostra o que seria enviado
python scripts/central-bundle.py --tag v0.3.0 --upload --expected-sha256 <sha256 conferido>             # envia de fato

```

Com `--upload`, o script não roda o Maven: pega `brasil4j-<versão>-central-bundle.zip` em `--out`, lê o arquivo uma única vez, calcula o SHA-256 desses bytes e recusa o envio se ele diferir do `.sha256` gravado na geração ou do valor informado em `--expected-sha256`, que é o hash anotado pelo mantenedor na conferência. Os mesmos bytes verificados vão na requisição. Assim, nem um ZIP regenerado depois da conferência, junto com um `.sha256` novo, chega ao Portal. Gere outro bundle e confira de novo se precisar refazê-lo.

O envio faz `POST` multipart (parte `bundle`) para `https://central.sonatype.com/api/v1/publisher/upload?publishingType=USER_MANAGED&name=brasil4j-<versão>`, com `Authorization: Bearer base64(usuário:senha)`, e imprime o identificador do deployment. `USER_MANAGED` significa que o Central valida o bundle e **uma pessoa ainda precisa pressionar Publish** na página Deployments do Portal. A publicação em um repositório Maven é irreversível: não é possível republicar a mesma versão.

## Checklist antes de publicar

- [ ] Namespace `io.github.brasil4j` com status **Verified** no Portal.
- [ ] Repositório `github.com/brasil4j/brasil4j` público, com `main`, `develop` e a tag em publicação no mesmo commit da origem.
- [ ] Chave pública do mantenedor distribuída e usada em `MAVEN_GPG_KEY`.
- [ ] JDK 21 em `JAVA_HOME`; `git fetch origin --tags` feito.
- [ ] Bundle gerado para a tag; SHA-256 conferido.
- [ ] Entradas conferidas: três GAVs na versão da tag, fontes e JavaDoc, `.asc`/`.md5`/`.sha1`, sem `brasil4j-exemplos`.
- [ ] Assinaturas verificadas com a chave pública (`gpg --verify`) e bytecode dos JARs principais em Java 8 (major 52).
- [ ] Para a v0.1.0, sobreposição de POMs registrada e aceita.
- [ ] POM pai (`brasil4j-<versão>.pom`) com `url` e `scm` da organização e `scm.tag` igual à tag; POMs dos módulos sem `url`/`scm` próprios (herdam do pai) e sem referência ao repositório antigo.
- [ ] Envio com `--upload` (tokens no ambiente) e validação do deployment no Portal antes de pressionar Publish.
- [ ] Ordem sugerida: v0.1.0, v0.2.0, v0.3.0, v0.3.1, v0.3.2, uma de cada vez.

## Passo a passo do mantenedor

Executado pelo mantenedor, uma versão por vez, na ordem 0.1.0 → 0.2.0 → 0.3.0 → 0.3.1 → 0.3.2. Nenhum valor secreto vai para arquivo, histórico do shell ou log: injete-os pelo gerenciador de segredos na sessão.

Variáveis de ambiente esperadas (só os nomes):

| Variável | Uso |
| --- | --- |
| `JAVA_HOME` | JDK 21 |
| `MAVEN_GPG_KEY` | Chave privada OpenPGP em ASCII armored |
| `MAVEN_GPG_PASSPHRASE` | Senha da chave, se houver |
| `CENTRAL_TOKEN_USERNAME` | Usuário do *user token* do Portal (só no envio) |
| `CENTRAL_TOKEN_PASSWORD` | Senha do *user token* do Portal (só no envio) |

1. Atualize as referências: `git fetch origin --tags` e confira `git rev-parse v0.1.0^{commit} v0.2.0^{commit} v0.3.0^{commit} v0.3.1^{commit} v0.3.2^{commit}` (esperado `8a6780d`, `8e94704`, `ce84367`, `422f8a3`, `d2fa039`).
2. Gere o bundle: `python scripts/central-bundle.py --tag v0.1.0` (exige `JAVA_HOME` e `MAVEN_GPG_KEY`). Confira a linha "metadata overlay" e o commit impresso.
3. Confira o ZIP em `target/central-bundles/`: SHA-256 do `.sha256`, três GAVs na versão, `-sources` e `-javadoc`, `.asc`, `.md5` e `.sha1`, sem `brasil4j-exemplos`, `url`/`scm` da organização nos POMs, `gpg --verify` das assinaturas e bytecode 52.
4. Anote o SHA-256 conferido no passo 3 e simule o envio: `python scripts/central-bundle.py --tag v0.1.0 --upload --expected-sha256 <sha256> --dry-run`.
5. Envie: `python scripts/central-bundle.py --tag v0.1.0 --upload --expected-sha256 <sha256>` (exige os dois tokens). O script envia o ZIP conferido, sem reconstruí-lo. Anote o identificador do deployment.
6. No Portal, abra **Deployments**, espere **Validated**, confira os arquivos e pressione **Publish**. Espere **Published** antes da próxima versão.
7. Repita os passos 2 a 6 com `v0.2.0`, `v0.3.0`, `v0.3.1` e `v0.3.2`. Antes de avançar, valide a resolução dos artefatos da versão anterior em consumidores Java e Kotlin com cache vazio.
8. Confira em `https://repo1.maven.org/maven2/io/github/brasil4j/` que as cinco versões aparecem (pode levar algumas horas) e registre a data no `CHANGELOG.md` por PR.

Se o Portal rejeitar um deployment, descarte-o no Portal, corrija a causa num PR e gere o bundle de novo. Nunca mova nem recrie a tag.

## Ensaio de 2026-12-14

O ensaio histórico abaixo não incluiu v0.3.1 e v0.3.2. Para essas versões, a verificação dos POMs exportados não substitui a conferência do ZIP assinado e do consumo. Repetir o ensaio antes da publicação.

Feito com uma chave OpenPGP descartável, criada só para o ensaio e apagada depois; nada foi enviado ao Portal. Com JDK 21, o script gerou os bundles das três tags:

| Conferência | v0.1.0 | v0.2.0 | v0.3.0 |
| --- | --- | --- | --- |
| Artefatos (3 POMs, 3 JARs principais, `-sources` e `-javadoc` dos módulos) | 9 | 9 | 9 |
| `.asc`, `.md5` e `.sha1` faltando | 0 | 0 | 0 |
| Entradas de `brasil4j-exemplos` | 0 | 0 | 0 |
| POM pai: `url` e `scm` em `github.com/brasil4j/brasil4j`, `scm.tag` | `v0.1.0` | `v0.2.0` | `v0.3.0` |
| POMs dos módulos: pai `io.github.brasil4j:brasil4j` na versão, sem `url`/`scm` próprios, sem o repositório antigo | sim | sim | sim |
| Bytecode dos JARs principais | 52 | 52 | 52 |
| `gpg --verify` das assinaturas dos JARs principais | válido | válido | válido |

O envio a seco (`--upload --expected-sha256 … --dry-run`) usou o ZIP conferido e recusou um ZIP alterado. O bundle do mantenedor terá SHA-256 diferente do ensaio, porque as assinaturas são outras.
