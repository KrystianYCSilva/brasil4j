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
     * (fonte {@code F-22} em {@code docs/fontes.md}). Por isso este perfil usa
     * {@link FormatoNegativoMonetario#REJEITADO}: rejeita valores negativos em {@link #formatar(Dinheiro)} e
     * qualquer sinal ({@code '-'}, {@code '+'} ou parênteses) em
     * {@link #lerMoeda(String, Moeda, MetodoArredondamento)}, com {@link IllegalArgumentException} de
     * mensagem estática. Para registros que carregam o sinal em campo próprio (por exemplo
     * {@code IND_DC}), formate {@code valor.abs()}. Para sinal algébrico use {@link #NUMERO_PT_BR},
     * {@link #DECIMAL_PONTO} ou um {@link Builder}. Um {@link Builder} equivalente devolve esta mesma constante.
     */
    public static final FormatadorMonetario SPED = new FormatadorMonetario(
            ExibicaoSimboloMonetario.NENHUM,
            AgrupamentoMilharMonetario.NENHUM,
            SeparadorDecimalMonetario.VIRGULA,
            FormatoNegativoMonetario.REJEITADO);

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
    private final AnalisadorMonetario analisador;

    private FormatadorMonetario(
            ExibicaoSimboloMonetario exibicaoSimbolo,
            AgrupamentoMilharMonetario agrupamentoMilhar,
            SeparadorDecimalMonetario separadorDecimal,
            FormatoNegativoMonetario formatoNegativo) {
        this.exibicaoSimbolo = exibicaoSimbolo;
        this.agrupamentoMilhar = agrupamentoMilhar;
        this.separadorDecimal = separadorDecimal;
        this.formatoNegativo = formatoNegativo;
        this.analisador = new AnalisadorMonetario(agrupamentoMilhar, separadorDecimal);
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
        Objects.requireNonNull(valor, "O valor monetário não pode ser nulo.");
        Moeda moeda = valor.getMoeda();
        int casas = moeda.getCasasDecimais();
        boolean negativo = valor.isNegativo();
        if (negativo && formatoNegativo == FormatoNegativoMonetario.REJEITADO) {
            throw new IllegalArgumentException("Este perfil não admite sinal: valores negativos são rejeitados.");
        }
        String corpo = analisador.escreverCorpo(valor.getValor().unscaledValue().abs().toString(), casas);
        String prefixo = negativo ? prefixoNegativo(moeda) : cabecalhoMoeda(moeda);
        String sufixo = (negativo && formatoNegativo == FormatoNegativoMonetario.PARENTESES_CONTABIL) ? ")" : "";
        return prefixo + corpo + sufixo;
    }

    @Override
    public Dinheiro lerMoeda(String texto, Moeda moeda, MetodoArredondamento arredondamento) {
        Objects.requireNonNull(texto, "O texto monetário não pode ser nulo.");
        if (texto.isEmpty() || texto.length() > TAMANHO_MAXIMO_LEITURA) {
            throw new IllegalArgumentException("Representação textual monetária inválida.");
        }
        MoedaPadrao m = ValidacaoMoeda.normalizarMoedaCanonica(moeda);
        AritmeticaMonetaria.exigirArredondamento(arredondamento);

        Dinheiro negativo = lerComSinalOuParenteses(texto, m, arredondamento);
        if (negativo != null) {
            return negativo;
        }
        Dinheiro positivo = lerSemSinal(texto, m, arredondamento);
        if (positivo != null) {
            return positivo;
        }
        throw new IllegalArgumentException("Representação textual monetária inválida para o formato configurado.");
    }

    /** Lê a moldura negativa do perfil; {@code null} se o texto não a tiver (ou se o perfil rejeita sinal). */
    private Dinheiro lerComSinalOuParenteses(String texto, MoedaPadrao moeda, MetodoArredondamento arredondamento) {
        if (formatoNegativo == FormatoNegativoMonetario.REJEITADO) {
            return null;
        }
        String prefixo = prefixoNegativo(moeda);
        String sufixo = formatoNegativo == FormatoNegativoMonetario.PARENTESES_CONTABIL ? ")" : "";
        BigInteger unscaled = analisador.extrairUnscaled(texto, prefixo, sufixo, moeda.getCasasDecimais());
        if (unscaled == null) {
            return null;
        }
        if (unscaled.signum() == 0) {
            throw new IllegalArgumentException("Zero com sinal negativo ou parênteses não é permitido.");
        }
        return Dinheiro.exato(new BigDecimal(unscaled.negate(), moeda.getCasasDecimais()), moeda, arredondamento);
    }

    /** Lê a moldura positiva; {@code null} se o texto não a tiver. */
    private Dinheiro lerSemSinal(String texto, MoedaPadrao moeda, MetodoArredondamento arredondamento) {
        BigInteger unscaled = analisador.extrairUnscaled(texto, cabecalhoMoeda(moeda), "", moeda.getCasasDecimais());
        if (unscaled == null) {
            return null;
        }
        return Dinheiro.exato(new BigDecimal(unscaled, moeda.getCasasDecimais()), moeda, arredondamento);
    }

    private String cabecalhoMoeda(Moeda moeda) {
        if (exibicaoSimbolo == ExibicaoSimboloMonetario.CODIGO_COM_ESPACO) {
            return moeda.getCodigo() + " ";
        }
        if (exibicaoSimbolo == ExibicaoSimboloMonetario.NENHUM) {
            return "";
        }
        String simbolo = moeda.getSimbolo();
        AnalisadorMonetario.exigirSimboloSemEspacoAmbiguo(simbolo);
        return simbolo + " ";
    }

    private String prefixoNegativo(Moeda moeda) {
        String cabecalho = cabecalhoMoeda(moeda);
        if (formatoNegativo == FormatoNegativoMonetario.SINAL_APOS_O_SIMBOLO) {
            return cabecalho + "-";
        }
        return formatoNegativo == FormatoNegativoMonetario.PARENTESES_CONTABIL ? "(" + cabecalho : "-" + cabecalho;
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
                && formatoNegativo == outro.formatoNegativo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(exibicaoSimbolo, agrupamentoMilhar, separadorDecimal, formatoNegativo);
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
            this.exibicaoSimbolo = Objects.requireNonNull(exibicaoSimbolo, "A exibição de símbolo não pode ser nula.");
            return this;
        }

        /**
         * Define o agrupamento de milhares da parte inteira.
         *
         * @param agrupamentoMilhar opção não nula
         * @return este builder
         */
        public Builder agrupamentoMilhar(AgrupamentoMilharMonetario agrupamentoMilhar) {
            this.agrupamentoMilhar = Objects.requireNonNull(agrupamentoMilhar, "O agrupamento de milhar não pode ser nulo.");
            return this;
        }

        /**
         * Define o caractere separador decimal.
         *
         * @param separadorDecimal opção não nula
         * @return este builder
         */
        public Builder separadorDecimal(SeparadorDecimalMonetario separadorDecimal) {
            this.separadorDecimal = Objects.requireNonNull(separadorDecimal, "O separador decimal não pode ser nulo.");
            return this;
        }

        /**
         * Define a convenção de formatação para valores negativos.
         *
         * @param formatoNegativo opção não nula
         * @return este builder
         */
        public Builder formatoNegativo(FormatoNegativoMonetario formatoNegativo) {
            this.formatoNegativo = Objects.requireNonNull(formatoNegativo, "O formato negativo não pode ser nulo.");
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
            if (SPED.equals(candidato)) {
                return SPED;
            }
            return candidato;
        }
    }
}
