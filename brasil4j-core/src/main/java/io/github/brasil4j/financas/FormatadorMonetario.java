package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;

/**
 * Formatador e leitor monetário imutável, <i>thread-safe</i> e 100% determinístico entre versões do JDK
 * (sem {@code NumberFormat}/{@code DecimalFormat} ou dependência de {@code NBSP} do CLDR).
 *
 * <p>Opera sobre {@link BigInteger} suportando até {@code 38} dígitos significativos e valida a
 * apresentação por moldura exata antes da normalização.
 */
public final class FormatadorMonetario implements ApresentacaoMonetaria, LeitorMonetario {
    private static final int TAMANHO_MAXIMO_LEITURA = 128;

    /** Perfil comercial brasileiro com símbolo e espaço ASCII {@code 0x20} ({@code "R$ 1.234,56"} / {@code "-R$ 1.234,56"}). */
    public static final FormatadorMonetario PT_BR = new FormatadorMonetario(
            ExibicaoSimboloMonetario.SIMBOLO_COM_ESPACO,
            AgrupamentoMilharMonetario.PONTO,
            SeparadorDecimalMonetario.VIRGULA,
            FormatoNegativoMonetario.SINAL_ANTES_DO_SIMBOLO);

    /** Perfil contábil brasileiro com negativos entre parênteses ({@code "R$ 1.234,56"} / {@code "(R$ 1.234,56)"}). */
    public static final FormatadorMonetario CONTABIL_PT_BR = new FormatadorMonetario(
            ExibicaoSimboloMonetario.SIMBOLO_COM_ESPACO,
            AgrupamentoMilharMonetario.PONTO,
            SeparadorDecimalMonetario.VIRGULA,
            FormatoNegativoMonetario.PARENTESES_CONTABIL);

    /** Perfil numérico brasileiro sem símbolo de moeda ({@code "1.234,56"} / {@code "-1.234,56"}). */
    public static final FormatadorMonetario NUMERO_PT_BR = new FormatadorMonetario(
            ExibicaoSimboloMonetario.NENHUM,
            AgrupamentoMilharMonetario.PONTO,
            SeparadorDecimalMonetario.VIRGULA,
            FormatoNegativoMonetario.SINAL_ANTES_DO_SIMBOLO);

    /**
     * Perfil fiscal SPED <b>sem sinal</b>, sem símbolo e sem separador de milhar, com vírgula decimal
     * ({@code "1234,56"}).
     *
     * <p>A regra geral do Guia Prático da EFD-ICMS/IPI veda sinal em campos numéricos com casas decimais
     * (fonte {@code F-22} em {@code docs/fontes.md}). Por isso este perfil rejeita valores negativos em
     * {@link #formatar(Dinheiro)} e qualquer sinal ({@code '-'}, {@code '+'} ou parênteses) em
     * {@link #lerMoeda(String, Moeda, MetodoArredondamento)}, com {@link IllegalArgumentException} de
     * mensagem estática. Para registros que carregam o sinal em campo próprio (por exemplo
     * {@code IND_DC}), formate {@code valor.abs()}. Para sinal algébrico use {@link #NUMERO_PT_BR},
     * {@link #DECIMAL_PONTO} ou um {@link Builder} (o resultado de um {@link Builder} nunca é igual a este perfil).
     */
    public static final FormatadorMonetario SPED = new FormatadorMonetario(
            ExibicaoSimboloMonetario.NENHUM,
            AgrupamentoMilharMonetario.NENHUM,
            SeparadorDecimalMonetario.VIRGULA,
            FormatoNegativoMonetario.SINAL_ANTES_DO_SIMBOLO,
            true);

    /** Perfil técnico com ponto decimal e sem separador de milhar ({@code "1234.56"} / {@code "-1234.56"}). */
    public static final FormatadorMonetario DECIMAL_PONTO = new FormatadorMonetario(
            ExibicaoSimboloMonetario.NENHUM,
            AgrupamentoMilharMonetario.NENHUM,
            SeparadorDecimalMonetario.PONTO,
            FormatoNegativoMonetario.SINAL_ANTES_DO_SIMBOLO);

    private final ExibicaoSimboloMonetario exibicaoSimbolo;
    private final AgrupamentoMilharMonetario agrupamentoMilhar;
    private final SeparadorDecimalMonetario separadorDecimal;
    private final FormatoNegativoMonetario formatoNegativo;
    private final boolean semSinal;

    private FormatadorMonetario(
            ExibicaoSimboloMonetario exibicaoSimbolo,
            AgrupamentoMilharMonetario agrupamentoMilhar,
            SeparadorDecimalMonetario separadorDecimal,
            FormatoNegativoMonetario formatoNegativo) {
        this(exibicaoSimbolo, agrupamentoMilhar, separadorDecimal, formatoNegativo, false);
    }

    private FormatadorMonetario(
            ExibicaoSimboloMonetario exibicaoSimbolo,
            AgrupamentoMilharMonetario agrupamentoMilhar,
            SeparadorDecimalMonetario separadorDecimal,
            FormatoNegativoMonetario formatoNegativo,
            boolean semSinal) {
        this.exibicaoSimbolo = exibicaoSimbolo;
        this.agrupamentoMilhar = agrupamentoMilhar;
        this.separadorDecimal = separadorDecimal;
        this.formatoNegativo = formatoNegativo;
        this.semSinal = semSinal;
    }

    /**
     * Inicia um {@link Builder} pré-configurado com os padrões de {@link #PT_BR}.
     *
     * @return novo builder configurável
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Retorna o modo de exibição do símbolo/código da moeda.
     *
     * @return modo de exibição do símbolo
     */
    public ExibicaoSimboloMonetario getExibicaoSimbolo() {
        return exibicaoSimbolo;
    }

    /**
     * Retorna a estratégia de agrupamento de milhares.
     *
     * @return agrupamento de milhar
     */
    public AgrupamentoMilharMonetario getAgrupamentoMilhar() {
        return agrupamentoMilhar;
    }

    /**
     * Retorna o separador decimal configurado.
     *
     * @return separador decimal
     */
    public SeparadorDecimalMonetario getSeparadorDecimal() {
        return separadorDecimal;
    }

    /**
     * Retorna a convenção de formatação para valores negativos.
     *
     * @return formato de negativos
     */
    public FormatoNegativoMonetario getFormatoNegativo() {
        return formatoNegativo;
    }

    @Override
    public String formatar(Dinheiro valor) {
        if (valor == null) {
            throw new IllegalArgumentException("O valor monetário não pode ser nulo.");
        }
        Moeda moeda = valor.getMoeda();
        int casas = moeda.getCasasDecimais();
        boolean negativo = valor.isNegativo();
        if (negativo && semSinal) {
            throw new IllegalArgumentException("Este perfil não admite sinal: valores negativos são rejeitados.");
        }
        String digitosBrutos = valor.getValor().unscaledValue().abs().toString();

        String digitosAlinhados;
        if (digitosBrutos.length() <= casas) {
            int zerosFaltantes = casas - digitosBrutos.length() + 1;
            StringBuilder sbZeros = new StringBuilder(casas + 1);
            for (int i = 0; i < zerosFaltantes; i++) {
                sbZeros.append('0');
            }
            sbZeros.append(digitosBrutos);
            digitosAlinhados = sbZeros.toString();
        } else {
            digitosAlinhados = digitosBrutos;
        }

        int corteInteiro = digitosAlinhados.length() - casas;
        String parteInteira = digitosAlinhados.substring(0, corteInteiro);
        String parteFracionaria = digitosAlinhados.substring(corteInteiro);
        String inteiroFormatado = aplicarAgrupamentoMilhar(parteInteira);

        String prefixo = negativo ? prefixoNegativo(moeda) : cabecalhoMoeda(moeda);
        String sufixo = (negativo && formatoNegativo == FormatoNegativoMonetario.PARENTESES_CONTABIL) ? ")" : "";

        int capacidade = prefixo.length() + inteiroFormatado.length() + (casas > 0 ? 1 + casas : 0) + sufixo.length();
        StringBuilder saida = new StringBuilder(capacidade);
        saida.append(prefixo).append(inteiroFormatado);
        if (casas > 0) {
            saida.append(separadorDecimal.caractere()).append(parteFracionaria);
        }
        saida.append(sufixo);
        return saida.toString();
    }

    @Override
    public Dinheiro lerMoeda(String texto, Moeda moeda, MetodoArredondamento arredondamento) {
        if (texto == null || texto.isEmpty() || texto.length() > TAMANHO_MAXIMO_LEITURA) {
            throw new IllegalArgumentException("Representação textual monetária inválida.");
        }
        MoedaPadrao m = ValidacaoMoeda.normalizarMoedaCanonica(moeda);
        AritmeticaMonetaria.exigirArredondamento(arredondamento);

        String negPref = prefixoNegativo(m);
        String negSuf = formatoNegativo == FormatoNegativoMonetario.PARENTESES_CONTABIL ? ")" : "";
        if (!semSinal && possuiMoldura(texto, negPref, negSuf)) {
            String corpo = extrairCorpo(texto, negPref, negSuf);
            BigInteger unscaled = extrairUnscaledValidado(corpo, m.getCasasDecimais());
            if (unscaled != null) {
                if (unscaled.signum() == 0) {
                    throw new IllegalArgumentException("Zero com sinal negativo ou parênteses não é permitido.");
                }
                return Dinheiro.exato(new BigDecimal(unscaled.negate(), m.getCasasDecimais()), m, arredondamento);
            }
        }

        String posPref = cabecalhoMoeda(m);
        if (possuiMoldura(texto, posPref, "")) {
            String corpo = extrairCorpo(texto, posPref, "");
            BigInteger unscaled = extrairUnscaledValidado(corpo, m.getCasasDecimais());
            if (unscaled != null) {
                return Dinheiro.exato(new BigDecimal(unscaled, m.getCasasDecimais()), m, arredondamento);
            }
        }

        throw new IllegalArgumentException("Representação textual monetária inválida para o formato configurado.");
    }

    private String cabecalhoMoeda(Moeda moeda) {
        switch (exibicaoSimbolo) {
            case SIMBOLO_COM_ESPACO:
                String simbolo = moeda.getSimbolo();
                exigirSimboloSemEspacoAmbiguo(simbolo);
                return simbolo + " ";
            case CODIGO_COM_ESPACO:
                return moeda.getCodigo() + " ";
            case NENHUM:
            default:
                return "";
        }
    }

    /**
     * Garante a moldura exata {@code símbolo + ' '}: o símbolo (já validado por {@link Moeda} na criação)
     * não pode começar ou terminar com espaço ASCII nem conter espaços Unicode não ASCII. A lista é
     * explícita (e não derivada de {@code Character.getType}) para manter paridade entre JDK 8 e 21.
     */
    private static void exigirSimboloSemEspacoAmbiguo(String simbolo) {
        boolean invalido = simbolo.charAt(0) == ' ' || simbolo.charAt(simbolo.length() - 1) == ' ';
        for (int i = 0; !invalido && i < simbolo.length(); i++) {
            invalido = ehEspacoUnicodeNaoAscii(simbolo.charAt(i));
        }
        if (invalido) {
            throw new IllegalArgumentException(
                    "O símbolo da moeda não pode ter espaços nas bordas nem espaços Unicode não ASCII.");
        }
    }

    private static boolean ehEspacoUnicodeNaoAscii(char c) {
        return c == '\u0085'
                || c == '\u00A0'
                || c == '\u1680'
                || (c >= '\u2000' && c <= '\u200A')
                || c == '\u2028'
                || c == '\u2029'
                || c == '\u202F'
                || c == '\u205F'
                || c == '\u3000';
    }

    private String prefixoNegativo(Moeda moeda) {
        String cabecalho = cabecalhoMoeda(moeda);
        switch (formatoNegativo) {
            case SINAL_APOS_O_SIMBOLO:
                return cabecalho + "-";
            case PARENTESES_CONTABIL:
                return "(" + cabecalho;
            case SINAL_ANTES_DO_SIMBOLO:
            default:
                return "-" + cabecalho;
        }
    }

    private static boolean possuiMoldura(String texto, String prefixo, String sufixo) {
        return texto.length() > prefixo.length() + sufixo.length()
                && texto.startsWith(prefixo)
                && texto.endsWith(sufixo);
    }

    private static String extrairCorpo(String texto, String prefixo, String sufixo) {
        return texto.substring(prefixo.length(), texto.length() - sufixo.length());
    }

    private String aplicarAgrupamentoMilhar(String parteInteira) {
        if (agrupamentoMilhar == AgrupamentoMilharMonetario.NENHUM || parteInteira.length() <= 3) {
            return parteInteira;
        }
        char sep = agrupamentoMilhar.caractere();
        int n = parteInteira.length();
        int separadores = (n - 1) / 3;
        StringBuilder sb = new StringBuilder(n + separadores);
        int primeiroBloco = n % 3;
        if (primeiroBloco == 0) {
            primeiroBloco = 3;
        }
        sb.append(parteInteira, 0, primeiroBloco);
        for (int i = primeiroBloco; i < n; i += 3) {
            sb.append(sep).append(parteInteira, i, i + 3);
        }
        return sb.toString();
    }

    private BigInteger extrairUnscaledValidado(String corpo, int casas) {
        char charDec = separadorDecimal.caractere();
        String parteInteira;
        String parteFracionaria;

        if (casas == 0) {
            if (corpo.indexOf(charDec) >= 0) {
                return null;
            }
            parteInteira = corpo;
            parteFracionaria = "";
        } else {
            int idxDec = corpo.lastIndexOf(charDec);
            if (idxDec <= 0 || corpo.length() - idxDec - 1 != casas) {
                return null;
            }
            parteInteira = corpo.substring(0, idxDec);
            parteFracionaria = corpo.substring(idxDec + 1);
            if (parteInteira.indexOf(charDec) >= 0 || !apenasDigitosAscii(parteFracionaria)) {
                return null;
            }
        }

        StringBuilder digitos = new StringBuilder(corpo.length());
        if (!extrairDigitosParteInteira(parteInteira, digitos)) {
            return null;
        }
        digitos.append(parteFracionaria);

        int sig = contarDigitosSignificativos(digitos);
        if (sig > AritmeticaMonetaria.PRECISAO_MAXIMA) {
            throw new IllegalArgumentException(
                    "O valor monetário excede a precisão máxima suportada (38 dígitos significativos).");
        }
        return sig == 0 ? BigInteger.ZERO : new BigInteger(digitos.toString());
    }

    private boolean extrairDigitosParteInteira(String parteInteira, StringBuilder destino) {
        if (parteInteira.isEmpty()) {
            return false;
        }
        if (agrupamentoMilhar == AgrupamentoMilharMonetario.NENHUM) {
            if (!apenasDigitosAscii(parteInteira)) {
                return false;
            }
            if (parteInteira.length() > 1 && parteInteira.charAt(0) == '0') {
                return false;
            }
            destino.append(parteInteira);
            return true;
        }

        char sep = agrupamentoMilhar.caractere();
        if ("0".equals(parteInteira)) {
            destino.append('0');
            return true;
        }
        char primeiro = parteInteira.charAt(0);
        if (primeiro < '1' || primeiro > '9') {
            return false;
        }
        int inicioGrupo = 0;
        boolean primeiroGrupo = true;
        for (int i = 0; i <= parteInteira.length(); i++) {
            if (i == parteInteira.length() || parteInteira.charAt(i) == sep) {
                int tam = i - inicioGrupo;
                if (primeiroGrupo) {
                    if (tam < 1 || tam > 3) {
                        return false;
                    }
                    primeiroGrupo = false;
                } else if (tam != 3) {
                    return false;
                }
                for (int j = inicioGrupo; j < i; j++) {
                    if (!ehDigitoAscii(parteInteira.charAt(j))) {
                        return false;
                    }
                }
                destino.append(parteInteira, inicioGrupo, i);
                inicioGrupo = i + 1;
            }
        }
        return true;
    }

    static boolean ehDigitoAscii(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean apenasDigitosAscii(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!ehDigitoAscii(s.charAt(i))) {
                return false;
            }
        }
        return !s.isEmpty();
    }

    static int contarDigitosSignificativos(CharSequence digitos) {
        int n = digitos.length();
        int idx = 0;
        while (idx < n && digitos.charAt(idx) == '0') {
            idx++;
        }
        return n - idx;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FormatadorMonetario)) {
            return false;
        }
        FormatadorMonetario outro = (FormatadorMonetario) obj;
        return exibicaoSimbolo == outro.exibicaoSimbolo
                && agrupamentoMilhar == outro.agrupamentoMilhar
                && separadorDecimal == outro.separadorDecimal
                && formatoNegativo == outro.formatoNegativo
                && semSinal == outro.semSinal;
    }

    @Override
    public int hashCode() {
        return Objects.hash(exibicaoSimbolo, agrupamentoMilhar, separadorDecimal, formatoNegativo, semSinal);
    }

    @Override
    public String toString() {
        return "FormatadorMonetario[simbolo="
                + exibicaoSimbolo
                + ", milhar="
                + agrupamentoMilhar
                + ", decimal="
                + separadorDecimal
                + ", negativo="
                + formatoNegativo
                + ", semSinal="
                + semSinal
                + "]";
    }

    /**
     * Construtor configurável para {@link FormatadorMonetario} (valores iniciais idênticos a {@link #PT_BR}).
     */
    public static final class Builder {
        private ExibicaoSimboloMonetario exibicaoSimbolo = ExibicaoSimboloMonetario.SIMBOLO_COM_ESPACO;
        private AgrupamentoMilharMonetario agrupamentoMilhar = AgrupamentoMilharMonetario.PONTO;
        private SeparadorDecimalMonetario separadorDecimal = SeparadorDecimalMonetario.VIRGULA;
        private FormatoNegativoMonetario formatoNegativo = FormatoNegativoMonetario.SINAL_ANTES_DO_SIMBOLO;

        Builder() {
        }

        /**
         * Define o modo de exibição do símbolo ou código da moeda.
         *
         * @param exibicaoSimbolo opção não nula
         * @return este builder
         */
        public Builder exibicaoSimbolo(ExibicaoSimboloMonetario exibicaoSimbolo) {
            if (exibicaoSimbolo == null) {
                throw new IllegalArgumentException("A exibição de símbolo não pode ser nula.");
            }
            this.exibicaoSimbolo = exibicaoSimbolo;
            return this;
        }

        /**
         * Define o agrupamento de milhares da parte inteira.
         *
         * @param agrupamentoMilhar opção não nula
         * @return este builder
         */
        public Builder agrupamentoMilhar(AgrupamentoMilharMonetario agrupamentoMilhar) {
            if (agrupamentoMilhar == null) {
                throw new IllegalArgumentException("O agrupamento de milhar não pode ser nulo.");
            }
            this.agrupamentoMilhar = agrupamentoMilhar;
            return this;
        }

        /**
         * Define o caractere separador decimal.
         *
         * @param separadorDecimal opção não nula
         * @return este builder
         */
        public Builder separadorDecimal(SeparadorDecimalMonetario separadorDecimal) {
            if (separadorDecimal == null) {
                throw new IllegalArgumentException("O separador decimal não pode ser nulo.");
            }
            this.separadorDecimal = separadorDecimal;
            return this;
        }

        /**
         * Define a convenção de formatação para valores negativos.
         *
         * @param formatoNegativo opção não nula
         * @return este builder
         */
        public Builder formatoNegativo(FormatoNegativoMonetario formatoNegativo) {
            if (formatoNegativo == null) {
                throw new IllegalArgumentException("O formato negativo não pode ser nulo.");
            }
            this.formatoNegativo = formatoNegativo;
            return this;
        }

        /**
         * Valida a consistência dos separadores e da moldura de sinal e devolve o {@link FormatadorMonetario} imutável.
         *
         * @return instância imutável configurada
         * @throws IllegalArgumentException se o separador de milhar coincidir com o decimal ou se {@code SINAL_APOS_O_SIMBOLO} for combinado com {@code NENHUM}
         */
        public FormatadorMonetario build() {
            if (agrupamentoMilhar != AgrupamentoMilharMonetario.NENHUM
                    && agrupamentoMilhar.caractere() == separadorDecimal.caractere()) {
                throw new IllegalArgumentException(
                        "O separador de milhar não pode ser idêntico ao separador decimal.");
            }
            if (formatoNegativo == FormatoNegativoMonetario.SINAL_APOS_O_SIMBOLO
                    && exibicaoSimbolo == ExibicaoSimboloMonetario.NENHUM) {
                throw new IllegalArgumentException(
                        "SINAL_APOS_O_SIMBOLO exige exibição de símbolo ou código de moeda.");
            }
            FormatadorMonetario candidato =
                    new FormatadorMonetario(exibicaoSimbolo, agrupamentoMilhar, separadorDecimal, formatoNegativo);
            if (PT_BR.equals(candidato)) {
                return PT_BR;
            }
            return candidato;
        }
    }
}
