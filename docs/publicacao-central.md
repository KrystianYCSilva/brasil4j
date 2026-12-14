# Publicação no Maven Central das versões lançadas

As tags `v0.1.0`, `v0.2.0` e `v0.3.0` já existem como GitHub Releases. Este guia gera o bundle do Maven Central de cada uma sem alterar a tag. A publicação só deve ser acionada depois que o namespace `io.github.brasil4j` estiver **Verified** no Portal (veja o [quickstart da Spec 004](../specs/004-publicacao-central/quickstart.md)).

## Pré-requisitos

- Python 3 (somente biblioteca padrão) e Git, com `origin/main` atualizado (`git fetch origin --tags`).
- `JAVA_HOME` apontando para um **JDK 21**. O perfil `central` exige `[21,22)` e o script recusa outra versão.
- `MAVEN_GPG_KEY` com a chave privada OpenPGP do mantenedor em formato ASCII armored. `MAVEN_GPG_PASSPHRASE` é necessária se a chave tiver senha. Injete os dois pelo ambiente do processo (gerenciador de segredos). Nunca grave a chave em arquivo do repositório, log ou prompt. O script não imprime esses valores.
- A chave pública correspondente deve estar distribuída em um servidor de chaves, para o Central validar as assinaturas.
- Somente para `--upload`: `CENTRAL_TOKEN_USERNAME` e `CENTRAL_TOKEN_PASSWORD`, o *user token* gerado no Portal.

## Gerar o bundle de uma tag

```powershell
python scripts/central-bundle.py --tag v0.3.0
python scripts/central-bundle.py --tag v0.2.0
python scripts/central-bundle.py --tag v0.1.0
```

O script:

1. confere que a tag existe e é ancestral de `origin/main`;
2. exporta a tag com `git archive` para um diretório temporário novo (a árvore de trabalho e as tags não são tocadas);
3. aplica a sobreposição de POMs, se a tag não tiver o perfil `central` (veja abaixo);
4. exige JDK 21 e `MAVEN_GPG_KEY` e executa `mvnw -B -ntp -Pcentral clean deploy` nesse diretório (o perfil fixa `skipUpload=true` e `autoPublish=false`);
5. copia o ZIP para `target/central-bundles/brasil4j-<versão>-central-bundle.zip` (altere com `--out`), grava o SHA-256 em `.sha256` ao lado e lista as entradas.

Opções: `--out DIR`, `--keep-workdir` (mantém o diretório temporário) e `--upload` (abaixo).

Cada bundle contém os três GAVs `io.github.brasil4j:brasil4j` (POM pai), `brasil4j-core` e `brasil4j-kotlin`, na versão da tag, com JAR principal, `-sources` e `-javadoc`, além de `.asc`, `.md5` e `.sha1` por arquivo. O módulo `brasil4j-exemplos` (v0.3.0) fica em um perfil próprio fora do reator padrão, tem `maven.deploy.skip` e é bloqueado por regra do Enforcer quando combinado com `-Pcentral`; ele não entra no bundle.

## Sobreposição de POMs da v0.1.0

O POM da v0.1.0 não tem o perfil `central` (sem fontes, sem JavaDoc anexado, sem assinatura, sem metadados exigidos pelo Central). O commit que introduziu o perfil já contém código de IBGE e UF e está em `0.2.0-SNAPSHOT`, então não serve como fonte fiel da 0.1.0. Por isso o script usa o código exatamente como está na tag e substitui apenas `pom.xml`, `brasil4j-core/pom.xml` e `brasil4j-kotlin/pom.xml` pelos da `v0.2.0`, trocando a versão `0.2.0` por `0.1.0` (inclusive `<scm><tag>`). Regra geral: se o POM raiz da tag não tem o perfil `central`, aplica-se a sobreposição; se a lista de módulos divergir da base ou a versão do POM não corresponder à tag, o script recusa e não improvisa.

A diferença entre os POMs é somente de empacotamento e metadados (perfil `central`, nome, descrição, URL, desenvolvedores, SCM e fase do JavaDoc/Dokka). Dependências, plugins de compilação e testes são os mesmos. O bundle, porém, não é byte a byte o que a tag original construiria: o POM publicado difere do POM da tag. Registre isso ao publicar.

## Envio ao Portal (`--upload`)

```powershell
python scripts/central-bundle.py --tag v0.3.0 --upload --dry-run   # só mostra o que seria enviado
python scripts/central-bundle.py --tag v0.3.0 --upload             # envia de fato
```

O envio faz `POST` multipart (parte `bundle`) para `https://central.sonatype.com/api/v1/publisher/upload?publishingType=USER_MANAGED&name=brasil4j-<versão>`, com `Authorization: Bearer base64(usuário:senha)`, e imprime o identificador do deployment. `USER_MANAGED` significa que o Central valida o bundle e **uma pessoa ainda precisa pressionar Publish** na página Deployments do Portal. A publicação em um repositório Maven é irreversível: não é possível republicar a mesma versão.

## Checklist antes de publicar

- [ ] Namespace `io.github.brasil4j` com status **Verified** no Portal.
- [ ] Chave pública do mantenedor distribuída e usada em `MAVEN_GPG_KEY`.
- [ ] JDK 21 em `JAVA_HOME`; `git fetch origin --tags` feito.
- [ ] Bundle gerado para a tag; SHA-256 conferido.
- [ ] Entradas conferidas: três GAVs na versão da tag, fontes e JavaDoc, `.asc`/`.md5`/`.sha1`, sem `brasil4j-exemplos`.
- [ ] Assinaturas verificadas com a chave pública (`gpg --verify`) e bytecode dos JARs principais em Java 8 (major 52).
- [ ] Para a v0.1.0, sobreposição de POMs registrada e aceita.
- [ ] Envio com `--upload` (tokens no ambiente) e validação do deployment no Portal antes de pressionar Publish.
- [ ] Ordem sugerida: v0.1.0, v0.2.0, v0.3.0, uma de cada vez.
