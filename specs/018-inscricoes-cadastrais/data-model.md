# Modelo de dados — Inscrições cadastrais

Os quatro tipos são valores imutáveis do core. A propriedade canônica de cada tipo é acessada explicitamente por `getCanonicalValue()`. Igualdade e hash consideram espécie e texto canônico.

## Campos canônicos

<a id="cno-valorcanonico"></a>

### Cno.valorCanonico

Texto obrigatório, exatamente 12 caracteres ASCII de 0 a 9. Preserva zeros e repetições.

<a id="caepf-valorcanonico"></a>

### Caepf.valorCanonico

Texto obrigatório, exatamente 14 caracteres ASCII de 0 a 9. Preserva zeros e repetições.

<a id="cei-valorcanonico"></a>

### Cei.valorCanonico

Texto obrigatório, exatamente 12 caracteres ASCII de 0 a 9. Preserva zeros e repetições. A coincidência de texto com CNO preserva os dois tipos distintos.

<a id="raizcnpj-valorcanonico"></a>

### RaizCnpj.valorCanonico

Texto obrigatório, exatamente oito caracteres. O modo numérico permite 0 a 9 em ASCII. O alfanumérico permite também A a Z em ASCII. A igualdade independe do modo de interpretação e preserva os zeros. A derivação usa as oito posições de `Cnpj.getRoot()`.

Consulte o [contrato Java/Kotlin](contracts/api.md) para regras de falha, política e apresentação.