# Modelo de dados — RG legado e CIN

| Campo | Tipo | Invariante |
| --- | --- | --- |
| <a id="rg-numero"></a>`RgLegado.numero` | `NumeroRgLegado` | `Document` pelo número literal com 2 a 14 caracteres XML 1.0, admitindo conteúdo além de Zs e vedando controles Cc pela UCD 15.0.0. Preserva pontuação, zeros e espaços. |
| <a id="rg-orgao"></a>`RgLegado.orgaoExpedidor` | `Optional<String>` | Ausência independente por nulo. Presença textual literal a partir de um caractere válido, com conteúdo além de Zs e sem controles Cc pela UCD 15.0.0. |
| <a id="rg-uf"></a>`RgLegado.siglaUf` | `Optional<String>` | Ausência independente. Duas letras ASCII com caixa da origem preservada. Consulta de catálogo pertence ao consumidor. |
| <a id="cin-cpf"></a>`Cin.cpf` | `Cpf` | Obrigatório e fornecido como objeto. Identificador nacional da via. |
| <a id="cin-validade"></a>`Cin.validadeDeclarada` | `Optional<VigenciaData>` | Ausência significa declaração desconhecida. Presença distingue período finito inclusivo e fim expressamente sem termo. |
| <a id="transicao-nascimento"></a>`ExemploTransicao.nascimento` | `LocalDate` | Entrada sintética explícita para comparar com 01/03/1962. Dado do exemplo. |
| <a id="transicao-referencia"></a>`ExemploTransicao.referencia` | `LocalDate` | Data de avaliação explícita. Antes de 01/03/2022, o exemplo retorna NAO_AVALIADO. Dado do exemplo. |
| <a id="transicao-fim"></a>`ExemploTransicao.ultimoDiaGeral` | `LocalDate` | Limite inclusivo. 28/02/2032 segue a orientação do MGI. Outro limite só no ensaio sintético. |

A identidade estrutural do registro de RG é a tupla de número tipado, órgão e UF. A identidade do número isolado é o literal. A identidade estrutural da via CIN neste recorte é a dupla de CPF e validade declarada. A aplicação trata emissão física, autenticidade, dados adicionais e aceitação institucional. A data de nascimento e os parâmetros do exemplo permanecem fora dos tipos públicos.
