# Decisão de arquitetura · bloco temporal

**Contexto** A v0.4.0 precisa que a Spec 022 reutilize a conversão de competência inteira da 017. O [planejamento integrado](../../docs/planejamento/v0.4.0/arquitetura.md) registra essa dependência em AD-1.

**Decisão de arquitetura** Admitir `io.github.brasil4j.tempo` como bloco de valores e formatação civil sobre `java.time`. O código de `tempo` depende somente do JDK e dos tipos do próprio pacote. Em Kotlin, `kotlin.tempo` delega ao core por meio das extensões previstas no [contrato](contracts/api.md). A projeção `PeriodoMit` é um valor imutável com dois campos numéricos. O consumidor compõe o JSON e decide o uso fiscal.

**Enquadramento** II.3 limita a direção das dependências. A regra cobre este bloco sem vínculos com Identidade, Geografia, Finanças ou Trabalhista. A emenda 0.7.0 inclui `tempo` em II.3. [AR-10](../../.context/patterns/architecture.md) e a [arquitetura do projeto](../../docs/arquitetura.md) registram a fronteira. T020 introduz a verificação automatizada com o pacote.

**Alternativas avaliadas** Formatar cada campo dentro do consumidor duplicaria a conferência estrutural nos arquivos previstos e na 022. Introduzir um bloco fiscal para serializar o MIT aumentaria o escopo e criaria dependências além dos dois campos requeridos.

**Verificação planejada** T020 prova pelo ArchUnit que o pacote `tempo` tem apenas dependências para JDK e tipos do próprio pacote, além da regra geral de ausência de ciclos. A 022 reutiliza `Competencia.parseInteiro(int)` e `Competencia.paraInteiro(YearMonth)`, com a faixa de 1000 a 9999. AR-10 limita a saída ao JDK e ao próprio pacote e impede dependências de `verificacao` e `mascara` em `tempo`. A T020 também verifica que nenhum outro pacote do core depende de `tempo` no recorte 017. As regras AR-4 a AR-9 continuam cobertas. A 017 não concede dependência a `trabalhista.ctps`; a 022 e cada consumidor futuro registram os usos autorizados em seus próprios planos. Os JarITs provam paridade nos JDKs 8 e 21.
