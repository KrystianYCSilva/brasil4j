# Changelog

## Não lançado

### Inscrições cadastrais (Spec 018)

- Tipos estruturais de CNO, CAEPF, CEI e raiz de CNPJ em Java e Kotlin. Preservam zeros iniciais e ocultam os valores na apresentação padrão. A espécie e o modo da raiz são escolhas explícitas do consumidor, que pode compor regras após a conferência estrutural.

### Publicação

- `scripts/central-bundle.py` gera, a partir de um `git archive` da tag, o bundle do Maven Central das versões 0.1.0, 0.2.0, 0.3.0, 0.3.1 e 0.3.2 sem alterar as tags publicadas. Para a 0.1.0, que não tinha o perfil `central`, os POMs do pai e dos módulos vêm da 0.2.0 com a versão reescrita. O envio é opcional e `USER_MANAGED`: a publicação final continua manual no Portal. Veja [publicação no Central](docs/publicacao-central.md).

## 0.3.2 — 2026-12-14

- Atualiza Maven Enforcer para 3.7.0, Maven Javadoc Plugin para 3.12.0, Maven Failsafe para 3.6.1 e Kotlin para 2.4.21.
- Atualiza o JUnit BOM para 5.14.5, linha compatível com o Java 8, a partir da análise do PR [#32](https://github.com/KrystianYCSilva/brasil4j/pull/32).
- Mantém as regras de domínio da v0.3.1. O adaptador passa a trazer a stdlib Kotlin 2.4.21. A [verificação de consumo](docs/planejamento/v0.3.2/validacao.md) cobre recompilação com Kotlin 2.3.10 e execução de consumidores pré-compilados em JDK 8 e 21.

## 0.3.1 — 2026-12-14

- Conferência dos DVs de CPF e CNPJ pelos JARs Java e Kotlin com vetores publicados e alterações isoladas nos dígitos. Os exemplos compõem a política do campo `cpfDep` do eSocial e mostram como mascarar o CNPJ em logs.
- Proveniência por edição e escopo para CNPJ, NIS, CTPS e código municipal. Os exemplos de campos XML decimais usam `DECIMAL_PONTO`, com teste de desempate para o par.
- A revisão de fontes passa a exigir rastreio entre autoridade, vigência, requisito e teste antes da implementação. As assinaturas, os modos e o texto canônico de CNPJ permanecem compatíveis com a v0.3.0.

## 0.3.0 — 2026-11-30

### NIS e composição de documentos (Specs 006 e 007)

> A composição `DocumentCheck` da Spec 007 foi substituída pelos contratos da Spec 010 (`DocumentParser`, `ValidationResult`, `DocumentFormatter`) antes de ser lançada. Ela não consta da v0.2.0 nem da v0.3.0.

- Inscrição estrutural de NIS, PIS, Pasep e NIT em Java e Kotlin. A API confere exatamente 11 dígitos ASCII, preserva zeros iniciais e oculta o valor na saída padrão. A verificação de arquivos históricos cobre o campo `nisTrab` do S-2200 v2.5.
- `NisValidator` oferece verificação estrutural booleana e política opcional do consumidor. `NisFormatter` usa uma função de apresentação explícita. Kotlin delega aos mesmos contratos.

### Núcleo monetário (Spec 008)

- Pacote `financas` com moedas abertas (`Moeda`, `BRL`, `USD`, `EUR`, `Moeda.deIso`) e `Dinheiro` imutável em hierarquia selada (`Real`, `Dolar`, `Euro`, `QuantiaMonetaria`).
- Políticas de arredondamento explícitas (`MetodoArredondamento`: `ABNT_NBR_5891`, `FINANCEIRO`, `TRUNCAMENTO`, `PARA_CIMA`, `TETO`, `PISO`), sem arredondamento implícito.
- Parcelamento sem perda de centavos (`ratear`, com `PoliticaResiduo`) e alocação proporcional por pesos (`alocar`, maiores restos).
- `TaxaCambio` exata e involutiva (`inverter()`).
- Divisões terminantes entregam o quociente decimal exato à política customizada.
- Kotlin: construtores fluentes (`.reais()`, `.dolares()`, `.euros()`, `.emMoeda(...)`) e operadores aritméticos sobre os tipos monetários.

### Módulo de exemplos (Spec 009)

- `brasil4j-exemplos`: suítes de teste comentadas em Java e Kotlin para identidade, geografia, finanças, contratos, CTPS e cenários integrados. O módulo roda em `verify`, não é publicado e mantém os exemplos sincronizados com a API.

### Contratos de documento (Spec 010)

- `Document`, `MaskedDocument`, `SecurityMaskedDocument`, `CheckDigitDocument` e `AbstractDocument`, adotados por CPF, CNPJ e NIS.
- Interpretadores injetáveis `Cpf.parser(mode)`, `Cnpj.parser(mode)` e `Nis.parser(mode)`, cujo `ValidationResult` informa o motivo da rejeição sem lançar exceção.
- Regras componíveis (`ValidationRule`) e políticas com código (`withPolicy`).
- `DocumentParsers.builder` para o consumidor criar os próprios documentos no mesmo padrão.
- Blocos reutilizáveis `verificacao.Modulus11` (equivalência com os cálculos anteriores conferida em 10 000 bases por documento) e `mascara.DocumentMask`.
- `Modulus11` aceita alfabetos reduzidos. O `build()` avalia o mapeamento do resto para os restos de 0 a 10 e lança `IllegalArgumentException` para resultado nulo ou fora de 0 a 9 e, com vários DVs, para dígito fora do alfabeto. O builder também recusa menos pesos fixos que DVs e valores negativos para caracteres do alfabeto.
- `ValidationRule.checkDigits` converte base fora do domínio em `INVALID_FORMAT` tanto com `InvalidBaseException` quanto com qualquer `IllegalArgumentException`, pela convenção de argumento inadequado. Defeitos de configuração sinalizados com `IllegalStateException` se propagam.
- Máscara de segurança em CPF (`***.345.678-**`), CNPJ (`**.ABC.345/01DE-**`) e NIS (`***3456789*`), com `*` padrão e caractere configurável, e apresentações reutilizáveis em `DocumentFormatter`. A representação textual padrão não muda.
- NIS com validadores de DV opcionais nomeados pela fonte: `CAIXA_FGTS_V016` (fórmula publicada pela Caixa para PIS/Pasep no FGTS), `LEGACY_MOD11` (convenção de Declarações/UEM) e a guarda `NisRules.repeatedDigits()` (SIPREV RV_03). O padrão continua estrutural.
- Listas heterogêneas de CPF, CNPJ, NIS e documentos do consumidor usam o contrato `Document` e `ValidationResult<? extends Document>`. A política do negócio entra por `withPolicy`/`withRule` e a apresentação por `DocumentFormatter`. Isso substitui a composição `DocumentCheck` da Spec 007, removida antes do lançamento.
- Kotlin: `toCpfOrNull`, `toCnpjOrNull`, `toNisOrNull`, `DocumentParser.parseOrNull`, `toNis(mode)`, `hasValidCheckDigits()` em `Cpf` e `Cnpj` e `applySecurityMask()`.

### Calculadora financeira, percentuais e tabela progressiva (Spec 011)

- `CalculoFinanceiro` e `CalculadoraFinanceira` para expressões compostas em `MathContext.DECIMAL128` (ou precisão `1..90`) com arredondamento monetário final único para `Real`, `Dolar`, `Euro` ou `Moeda`.
- `Percentual` imutável (`de`, `deFator`, `dePontosBase`), incidência genérica preservando o subtipo monetário (`aplicarSobre`, `acrescentarEm`, `descontarDe`) e cálculo por dentro (`calcularBasePorDentro`) com reversibilidade exata nos sete modos padrão.
- `TabelaProgressiva<T>` parametrizada pelo consumidor com modos `NO_TOTAL` (reconciliado por maiores restos sobre partes fracionárias) e `POR_FAIXA`, memória auditável (`FaixaProgressiva`, `FaixaApurada`, `ApuracaoProgressiva`), parcela a deduzir exata e alíquota efetiva.
- Kotlin: `.porCento()`, `.pontosBase()`, operadores `+`/`-` entre percentuais, `aplicar`, `acrescentar`, `descontar`, `basePorDentro`, `calcularReais` e DSL `tabelaProgressivaReais`.

### Formatação monetária e valor por extenso (Spec 012)

- Contratos públicos injetáveis `ApresentacaoMonetaria` e `LeitorMonetario`.
- `FormatadorMonetario` determinístico entre JDK 8 e JDK 21 (sem `NBSP` do CLDR) com perfis `PT_BR`, `CONTABIL_PT_BR`, `NUMERO_PT_BR`, `SPED`, `DECIMAL_PONTO`, `Builder` e leitura estrita por moldura exata até 38 dígitos significativos.
- `FormatadorPosicionalMonetario` (`deLargura(1..64)`) sobre `BigInteger` para campos inteiros sem sinal em unidades mínimas (CNAB).
- `ExtensoMonetario` em português brasileiro de `0` a `999 quadrilhões` com `VocabularioMoedaExtenso` indexado por `(codigo, casasDecimais)` e concordância `MASCULINO`/`FEMININO`.
- Kotlin: `formatar`, `formatarPtBr`, `formatarContabilPtBr`, `formatarSped`, `formatarPosicional`, `porExtenso`, `lerReais/lerDolares/lerEuros/lerMoeda`, `lerReaisSped` e `ler*Posicional`.
- Fontes registradas em `docs/fontes.md` como F-22 (formatação e leitura) e F-23 (valor por extenso).

### Juros, equivalência e amortização (Spec 013)

- `Prazo` (fração reduzida, teto `10^6/10^5`) e `ConvencaoDias` (`MES_COMERCIAL_30`, `ANO_COMERCIAL_360`, `ANO_CIVIL_365`, `ANO_DIAS_UTEIS_252`), que traduzem contagens de dias já apuradas pelo consumidor.
- `Juros` imutável: `fatorSimples`, `fatorComposto`, `taxaProporcional`, `taxaEquivalente`, `fatorAcumulado` e `taxaAcumulada` corretamente arredondados uma única vez em todos os modos (inclusive empates), sem `double` no resultado e idênticos em JDK 8 e 21; juros e montantes simples e compostos e `aplicarSerie` genéricos em `<T extends Dinheiro>`, definidos pela taxa do prazo publicada em `Percentual`.
- Padrões seguros substituíveis (`RegraDominio`): `Juros.REGRA_PRAZO_PADRAO` (`36600/1000`, `comRegraPrazo`), `Juros.REGRA_FATOR_SIMPLES_PADRAO` (`> 0`, `comRegraFatorSimples`) e `SistemaAmortizacao.PRIMEIRA_PARCELA_AMORTIZA` (`price(regra)`).
- Amortização: contrato `MotorAmortizacao<T>`, `SistemaAmortizacao.PRICE` e `SAC` e valores `ParcelaAmortizacao<T>`/`CronogramaAmortizacao<T>` com invariantes universais validadas nas fábricas; o Price degenerado é rejeitado por padrão.
- Kotlin: `jurosSimples`, `montanteSimples`, `jurosCompostos`, `montanteComposto`, `aplicarSerie`, `equivalente`, `proporcional`, `acumulada`, `amortizar(sistema|motor)`, `Int.prazoEmPeriodos` e `diasEm`, com sobrecargas explícitas.
- Fontes registradas em `docs/fontes.md` como F-25 (juros e equivalência) e F-26 (Price e SAC), ambas `CONVENCAO_TECNICA`.

### CTPS histórica (Spec 014)

- Perfil de CTPS histórica do S-2200 v2.5 (`trabalhista.ctps`, `CtpsProfile.ESOCIAL_S2200_V2_5`) em Java e Kotlin (`checkCtps`), com validação estrutural, proveniência declarada e diagnósticos que ocultam número, série e UF.
- A vitrine inclui exemplos de registros físicos, projeções legadas e identificação digital via CPF.

### Conformidade de contratos antes da v0.3.0 (Spec 015)

> O pacote `financas` nunca foi publicado (ausente da v0.2.0): as mudanças abaixo compõem a superfície nova da v0.3.0 e não quebram usuários de versões publicadas. `geografia` recebe só uma adição.

- **Determinismo JDK 8 e 21:** `Moeda.deJdk` usa símbolo fixo (as constantes canônicas de `BRL`, `USD` e `EUR` a 2 casas, senão o código) e o símbolo é validado por um repertório explícito de pontos de código, sem `Character.getType`. O repertório é substituível por uma `RegraDominio<String>` em `Moeda.de(código, casas, símbolo, regra)`. `RegraDominio<T>` e `LimitesMonetarios` (invariantes públicas, teto absoluto e regras padrão) são novos.
- **Nomes `deX`:** `Moeda.of` virou `Moeda.de`, `Moeda.iso` virou `Moeda.deIso`, `fromJdkCurrency` virou `deJdk` e `MetodoArredondamento.fromRoundingMode` virou `deModoJdk`.
- **Nulos e diagnósticos:** todo parâmetro de referência nulo da superfície pública de `financas` lança `NullPointerException` de mensagem estática; as demais violações seguem `IllegalArgumentException`. As mensagens deixam de ecoar códigos de moeda e inteiros do chamador. O retorno nulo de um callback do consumidor continua `IllegalArgumentException`.
- **Extensibilidade:** `ConversaoMonetaria` (câmbio do consumidor; `TaxaCambio` a implementa; `Dinheiro.converter(conversao, destino[, política])`), `CriterioResiduo` (quem recebe o resíduo em `ratear`, `alocar` e na reconciliação da tabela progressiva; `PoliticaResiduo` o implementa) e limites substituíveis: `ratear` e `alocar` aceitam uma `RegraDominio<Integer>` de quantidade (padrão `1..10.000`) e `TabelaProgressiva.Builder.regraFaixas` (padrão `1..999`), sempre com o teto absoluto de `1.000.000`.
- **Assinaturas:** getters de subunidade de `VocabularioMoedaExtenso` devolvem `Optional`; `FormatoNegativoMonetario.REJEITADO` substitui o booleano interno do perfil `SPED`; `AnalisadorMonetario` (interno) separa a gramática do `FormatadorMonetario`; `Moeda` documenta que a igualdade é da implementação (a da biblioteca inclui o símbolo) e a compatibilidade aritmética é por código e casas.
- **Kotlin:** as funções de extensão de `financas` usam sobrecargas explícitas no lugar de argumentos padrão. Chamadas que omitem o primeiro argumento opcional e informam o segundo por nome passam a informar ambos.
- **Geografia:** `Uf.fromSigla` busca pela sigla exata; `CtpsProfile` o utiliza, sem mudança de comportamento.
- **Proveniência:** o Javadoc de `ABNT_NBR_5891` descreve o desempate para o par "conforme descrito na NBR 5891 (citação pendente)"; `docs/fontes.md` ganha escopo e edição das fichas F-08, F-09 e F-13 e a ficha F-24 para a relação UF e DDD.

### Build e CI

- Gitflow aplicado como código: rulesets de `main`, `develop` e tags `v*` em `.github/rulesets/`, aplicados por `scripts/github/apply-repo-settings.ps1`, com checks obrigatórios `verify (8)`, `verify (21)`, `api-compatibility`, `mutation` e `branch-policy` (PRs para `main`).
- Pipeline `verify.yml` com JDK 8 e 21, ArchUnit, JaCoCo, DocLint, Dokka, conferência de bytecode 52, japicmp contra a última tag e mutação com PIT.
- `release.yml` publica a GitHub Release com os JARs e a seção do CHANGELOG ao receber a tag `vX.Y.Z` em `main`. A publicação no Maven Central segue pendente da aprovação do namespace.
- Dependências atualizadas: Maven Wrapper 3.10.2, JaCoCo 0.8.16, maven-resources-plugin 3.5.0, Dokka 2.3.0 e as ações `actions/checkout` v7, `actions/setup-java` v6 e `actions/upload-artifact` v7. O Kotlin permanece em 2.3.10.
- Kotlin com *explicit API mode* ativado no adaptador.

### Deprecados

- Sem mudança de comportamento: `CpfValidator`, `CpfFormatter`, `CnpjValidator`, `CnpjFormatter`, `NisValidator` e `NisFormatter`. Use os interpretadores `parser(mode)` e as apresentações de `DocumentFormatter`. Remoção prevista para a 1.0.

## 0.2.0 — 2026-11-26

- Código estrutural de município do IBGE, com preservação do texto, resolução de UF por prefixo e comparação explícita.
- As 27 UFs incluem nome oficial, sigla, código IBGE, capital, DDDs imutáveis e busca por nome.
- A API Kotlin delega ao núcleo Java, com representação textual canônica e compatibilidade Java 8.

## 0.1.0 — 2026-11-26

- Núcleo Java para CNPJ numérico e alfanumérico, com validação de apresentação, dígitos verificadores e formatação. Modos `ALPHANUMERIC` (padrão), `NUMERIC` e `FORMAT_ONLY`.
- CPF com validação de formato por padrão e conferência opcional de dígitos verificadores no modo `NUMERIC`. A representação padrão em texto oculta todos os dígitos.
- Objetos de valor imutáveis em Java, com forma canônica, máscara e igualdade pelo documento. Value classes e extensões Kotlin delegam às mesmas regras do núcleo.
- Compatibilidade com Java 8. O módulo `brasil4j-core` depende apenas do JDK, e `brasil4j-kotlin` acrescenta a API idiomática para Kotlin.

[Exemplos em Java e Kotlin](README.md#uso-dos-documentos) · [Fontes das regras](docs/fontes.md)
