# Pesquisa de Município e CEP

**Consulta** 2026-12-13 · **Requisitos** [Spec 030](spec.md)

| Requisito | Evidência primária | Alcance do contrato |
| --- | --- | --- |
| FR-001, FR-002 | A [Tabela de Códigos dos Municípios do IBGE](https://www.ibge.gov.br/explica/codigos-dos-municipios.php) associa nomes e códigos de sete dígitos e identifica a UF pelos dois primeiros. Registra atualizações por criação, fusão, extinção e mudança de nome. O [Padrão de Registro de Endereços do IBGE](https://www.ibge.gov.br/biblioteca/visualizacao/livros/liv101639.pdf) descreve o campo de código municipal. | A regra de prefixo já é F-08. Preservação do nome indicado, igualdade pelo par e ausência de UF para prefixo desconhecido são escolhas de composição. O contrato tampouco valida o último dígito. |
| FR-004, FR-005 | A seção CEP do [Guia de Endereçamento dos Correios](https://www.correios.com.br/enviar/precisa-de-ajuda/guia-de-enderecamento/guia-de-enderecamento) informa oito dígitos e usa `01311-000`. [Tudo sobre CEP](https://www.correios.com.br/enviar/precisa-de-ajuda/tudo-sobre-cep) explica o papel da atribuição. O [Guia Técnico CEPNet, 27/04/2021](https://www.correios.com.br/enviar/correspondencia/arquivos/nacional/guia-tecnico-cepnet-e-2d-triagem-enderecamento-27-04-2021.pdf) usa oito dígitos numéricos em campos de triagem. | O comprimento e a apresentação têm fonte técnica. Contrato de ASCII estrito, zeros preservados, duas formas exatas e permissão estrutural de `00000000` são da biblioteca. O validador do campo Data Matrix tem escopo próprio e fica fora do CEP estrutural. |
| FR-003, FR-006 | Constituição III.3, V.3, V.4 e VI.6. | Mesma semântica para os dois consumidores, com apresentação validada antes da normalização e diagnósticos sem eco da entrada. |

## Vetores

| Dado | Origem | Resultado esperado |
| --- | --- | --- |
| `3550308` e São Paulo | IBGE e [vetor da Spec 005](../005-municipio-ibge-uf/research.md) | UF SP |
| `0012345` e Exemplo | Sintético | Nome e código preservados, UF ausente |
| `01311-000` | Exemplo do Guia dos Correios | Forma canônica `01311000` |
| `00000000`, `99999999`, `0131-1000`, `０１３１１０００` | Sintéticos para limites da gramática | Os dois primeiros têm forma válida e os dois últimos são rejeitados |


## Fase 0 — decisões para o plano

- **Decisão.** Reutilizar `DocumentMask` com `99999-999` e aceitar exclusivamente as formas oferecidas pela operação `unmask`.
- **Fundamento.** A máscara existente confere slots ASCII e literais e fornece a apresentação. O core permanece JDK-only.
- **Alternativa avaliada.** Regex postal e formatação manual duplicariam a mesma gramática.

- **Decisão.** Manter `Municipio` extensível, com igualdade final pelo código e nome e os valores guardados de forma imutável.
- **Fundamento.** Aplicações podem acrescentar campos sem alterar a interpretação do código. Kotlin reutiliza a mesma classe.
- **Alternativa avaliada.** Classe final com wrapper exigiria composição para toda extensão. O plano mantém a opção solicitada pelo consumidor.

- **Decisão.** Para distinguir nome vazio ou em branco, fixar White_Space Unicode 15.1 em U+0009–000D, U+0020, U+0085, U+00A0, U+1680, U+2000–200A, U+2028–2029, U+202F, U+205F e U+3000. Tratar U+001C, U+180E, U+200B e U+FEFF como conteúdo fora do conjunto, inclusive quando forem o único caractere. A nova conferência dos bytes de PropList retornou o blob Git `777e8a288188e8c5c275ea6367db605b2ed17dfb`. Registrar a fonte e preservar o aviso da licença da Unicode na distribuição do conjunto. [Unicode PropList 15.1, endereço da edição](https://www.unicode.org/Public/15.1.0/ucd/PropList.txt) · [Cópia conferida no repositório da Unicode](https://github.com/unicode-org/unicodetools/blob/main/unicodetools/data/ucd/15.1.0/PropList.txt) · [Unicode License V3](https://www.unicode.org/license.txt)
- **Fundamento.** O mesmo dado precisa ter o mesmo resultado nos dois JDKs e o requisito inclui NBSP. Os nomes aceitos permanecem literais.
- **Alternativa avaliada.** Usar as categorias de cada JVM expedita o código, porém acopla o contrato ao conjunto Unicode de cada JDK.
