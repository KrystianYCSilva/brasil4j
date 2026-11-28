package io.github.brasil4j.financas;

import java.math.BigInteger;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Estratégia imutável e <i>thread-safe</i> para escrita de valores monetários por extenso em
 * português brasileiro (parte inteira de {@code 0} até {@code 999_999_999_999_999_999} — 999 quadrilhões —
 * e moedas de {@code 0} a {@code 3} casas decimais).
 *
 * <p>Implementa {@link ApresentacaoMonetaria} para injeção direta em serviços consumidores e traz
 * pré-registrados os vocabulários de {@code BRL/2}, {@code USD/2} e {@code EUR/2}, extensíveis ou
 * sobrescritos via {@link #comVocabulario(Moeda, VocabularioMoedaExtenso)}.
 *
 * <p><b>Convenção da biblioteca (não é norma oficial):</b> o nome da unidade vai ao singular se e somente
 * se o cardinal for exatamente {@code 1}; para {@code 0} e {@code >= 2} usa-se o plural. Assim,
 * {@code 0,00} sai como {@code "zero reais"}. Ambas as formas, {@code "zero real"} e {@code "zero reais"},
 * ocorrem na prática (um esclarecimento do MEC registra as duas; ver {@code F-23} em
 * {@code docs/fontes.md}); a biblioteca adota {@code "zero reais"} de forma uniforme para todas as
 * moedas e a classifica como {@code CONVENCAO_TECNICA}. Consumidores que exigirem a outra grafia devem
 * pós-processar a saída.
 */
public final class ExtensoMonetario implements ApresentacaoMonetaria {
    private static final BigInteger LIMITE_INTEIRO_EXCLUSIVO = new BigInteger("1000000000000000000");
    private static final BigInteger[] POTENCIAS_DEZ = {
        BigInteger.ONE,
        BigInteger.TEN,
        BigInteger.valueOf(100L),
        BigInteger.valueOf(1000L)
    };

    private static final String[] UNIDADES_MASC = {
        "", "um", "dois", "três", "quatro", "cinco", "seis", "sete", "oito", "nove",
        "dez", "onze", "doze", "treze", "quatorze", "quinze", "dezesseis", "dezessete", "dezoito", "dezenove"
    };

    private static final String[] UNIDADES_FEM = {
        "", "uma", "duas", "três", "quatro", "cinco", "seis", "sete", "oito", "nove",
        "dez", "onze", "doze", "treze", "quatorze", "quinze", "dezesseis", "dezessete", "dezoito", "dezenove"
    };

    private static final String[] DEZENAS = {
        "", "", "vinte", "trinta", "quarenta", "cinquenta", "sessenta", "setenta", "oitenta", "noventa"
    };

    private static final String[] CENTENAS_MASC = {
        "", "cento", "duzentos", "trezentos", "quatrocentos", "quinhentos",
        "seiscentos", "setecentos", "oitocentos", "novecentos"
    };

    private static final String[] CENTENAS_FEM = {
        "", "cento", "duzentas", "trezentas", "quatrocentas", "quinhentas",
        "seiscentas", "setecentas", "oitocentas", "novecentas"
    };

    private static final String[] ESCALA_SINGULAR = {
        "", "mil", "milhão", "bilhão", "trilhão", "quadrilhão"
    };

    private static final String[] ESCALA_PLURAL = {
        "", "mil", "milhões", "bilhões", "trilhões", "quadrilhões"
    };

    private static final Map<String, VocabularioMoedaExtenso> VOCABULARIOS_BASE = criarBase();

    /** Estratégia padrão: rejeita valores negativos e exibe subunidades isoladas sem sufixo ({@code "cinquenta centavos"}). */
    public static final ExtensoMonetario PADRAO = new ExtensoMonetario(
            ModoNegativoExtenso.REJEITAR, SufixoSubunidadeIsolada.NENHUM, VOCABULARIOS_BASE);

    /** Estratégia que prefixa valores negativos com {@code "menos "}. */
    public static final ExtensoMonetario COM_SINAL_MENOS = new ExtensoMonetario(
            ModoNegativoExtenso.PREFIXO_MENOS, SufixoSubunidadeIsolada.NENHUM, VOCABULARIOS_BASE);

    private final ModoNegativoExtenso modoNegativo;
    private final SufixoSubunidadeIsolada sufixoSubunidadeIsolada;
    private final Map<String, VocabularioMoedaExtenso> vocabularios;

    private ExtensoMonetario(
            ModoNegativoExtenso modoNegativo,
            SufixoSubunidadeIsolada sufixoSubunidadeIsolada,
            Map<String, VocabularioMoedaExtenso> vocabularios) {
        this.modoNegativo = modoNegativo;
        this.sufixoSubunidadeIsolada = sufixoSubunidadeIsolada;
        this.vocabularios = vocabularios;
    }

    private static Map<String, VocabularioMoedaExtenso> criarBase() {
        Map<String, VocabularioMoedaExtenso> m = new HashMap<>();
        m.put(chave("BRL", 2), VocabularioMoedaExtenso.BRL);
        m.put(chave("USD", 2), VocabularioMoedaExtenso.USD);
        m.put(chave("EUR", 2), VocabularioMoedaExtenso.EUR);
        return Collections.unmodifiableMap(m);
    }

    private static String chave(String codigo, int casas) {
        return codigo + "/" + casas;
    }

    /**
     * Obtém uma instância configurada com a política de negativos informada e sufixo padrão {@link SufixoSubunidadeIsolada#NENHUM}.
     *
     * @param modoNegativo política para valores negativos não nula
     * @return instância imutável
     */
    public static ExtensoMonetario de(ModoNegativoExtenso modoNegativo) {
        return de(modoNegativo, SufixoSubunidadeIsolada.NENHUM);
    }

    /**
     * Obtém uma instância configurada com as opções de sinal negativo e de qualificação de subunidade isolada.
     *
     * @param modoNegativo política para negativos não nula
     * @param sufixoSubunidadeIsolada opção de sufixo para parte inteira zero não nula
     * @return instância imutável
     */
    public static ExtensoMonetario de(
            ModoNegativoExtenso modoNegativo, SufixoSubunidadeIsolada sufixoSubunidadeIsolada) {
        if (modoNegativo == null || sufixoSubunidadeIsolada == null) {
            throw new IllegalArgumentException("As opções de configuração do extenso monetário não podem ser nulas.");
        }
        if (sufixoSubunidadeIsolada == SufixoSubunidadeIsolada.NENHUM) {
            return modoNegativo == ModoNegativoExtenso.REJEITAR ? PADRAO : COM_SINAL_MENOS;
        }
        return new ExtensoMonetario(modoNegativo, sufixoSubunidadeIsolada, VOCABULARIOS_BASE);
    }

    /**
     * Conveniência estática equivalente a {@code ExtensoMonetario.PADRAO.formatar(valor)}.
     * Em componentes de domínio, prefira injetar {@link #PADRAO} via {@link ApresentacaoMonetaria}.
     *
     * @param valor montante não nulo e não negativo
     * @return valor por extenso em minúsculas
     */
    public static String porExtenso(Dinheiro valor) {
        return PADRAO.formatar(valor);
    }

    /**
     * Devolve uma nova instância imutável com {@code vocabulario} associado ao par canônico
     * {@code (moeda.getCodigo(), moeda.getCasasDecimais())}.
     *
     * @param moeda moeda alvo ({@code 0..3} casas decimais)
     * @param vocabulario vocabulário compatível com as casas decimais da moeda
     * @return nova instância de {@link ExtensoMonetario}
     * @throws IllegalArgumentException se a moeda tiver mais de 3 casas ou se a presença de subunidade divergir
     */
    public ExtensoMonetario comVocabulario(Moeda moeda, VocabularioMoedaExtenso vocabulario) {
        MoedaPadrao m = ValidacaoMoeda.normalizarMoedaCanonica(moeda);
        if (vocabulario == null) {
            throw new IllegalArgumentException("O vocabulário da moeda não pode ser nulo.");
        }
        int casas = m.getCasasDecimais();
        if (casas > 3) {
            throw new IllegalArgumentException(
                    "A escrita por extenso suporta moedas de 0 a 3 casas decimais.");
        }
        if (casas == 0 && vocabulario.temSubunidade()) {
            throw new IllegalArgumentException(
                    "Moedas com 0 casas decimais devem usar VocabularioMoedaExtenso.semSubunidade.");
        }
        if (casas > 0 && !vocabulario.temSubunidade()) {
            throw new IllegalArgumentException(
                    "Moedas com casas decimais exigem VocabularioMoedaExtenso.comSubunidade.");
        }
        Map<String, VocabularioMoedaExtenso> copia = new HashMap<>(vocabularios);
        copia.put(chave(m.getCodigo(), casas), vocabulario);
        return new ExtensoMonetario(modoNegativo, sufixoSubunidadeIsolada, Collections.unmodifiableMap(copia));
    }

    /**
     * Retorna política configurada para valores negativos.
     *
     * @return política configurada para valores negativos
     */
    public ModoNegativoExtenso getModoNegativo() {
        return modoNegativo;
    }

    /**
     * Retorna política configurada para subunidade isolada.
     *
     * @return política configurada para subunidade isolada
     */
    public SufixoSubunidadeIsolada getSufixoSubunidadeIsolada() {
        return sufixoSubunidadeIsolada;
    }

    @Override
    public String formatar(Dinheiro valor) {
        if (valor == null) {
            throw new IllegalArgumentException("O valor monetário não pode ser nulo.");
        }
        Moeda m = valor.getMoeda();
        int casas = m.getCasasDecimais();
        if (casas > 3) {
            throw new IllegalArgumentException("A escrita por extenso suporta moedas de 0 a 3 casas decimais.");
        }
        VocabularioMoedaExtenso vocab = vocabularios.get(chave(m.getCodigo(), casas));
        if (vocab == null) {
            throw new IllegalArgumentException(
                    "Não há vocabulário por extenso registrado para a moeda e escala informadas.");
        }
        boolean negativo = valor.isNegativo();
        if (negativo && modoNegativo == ModoNegativoExtenso.REJEITAR) {
            throw new IllegalArgumentException(
                    "Valores negativos são rejeitados na política padrão de escrita por extenso.");
        }

        BigInteger[] qr = valor.getValor().unscaledValue().abs().divideAndRemainder(POTENCIAS_DEZ[casas]);
        BigInteger inteiroBig = qr[0];
        if (inteiroBig.compareTo(LIMITE_INTEIRO_EXCLUSIVO) >= 0) {
            throw new IllegalArgumentException(
                    "A parte inteira excede o limite suportado para escrita por extenso (999 quadrilhões).");
        }
        long inteiro = inteiroBig.longValue();
        int subunidade = qr[1].intValue();

        if (inteiro == 0L && subunidade == 0) {
            return "zero " + vocab.getUnidadePlural();
        }

        StringBuilder sb = new StringBuilder(64);
        if (negativo) {
            sb.append("menos ");
        }

        if (inteiro > 0L) {
            escreverParteInteiraComMoeda(sb, inteiro, vocab);
        }

        if (subunidade > 0) {
            if (inteiro > 0L) {
                sb.append(" e ");
            }
            escreverGrupo999(sb, subunidade, vocab.getGeneroSubunidade());
            sb.append(' ')
                    .append(subunidade == 1 ? vocab.getSubunidadeSingular() : vocab.getSubunidadePlural());
            if (inteiro == 0L && sufixoSubunidadeIsolada == SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR) {
                sb.append(" de ").append(vocab.getUnidadeSingular());
            }
        }

        return sb.toString();
    }

    private static void escreverParteInteiraComMoeda(
            StringBuilder sb, long inteiro, VocabularioMoedaExtenso vocab) {
        int[] grupos = new int[6];
        int[] indicesNaoNulos = new int[6];
        int qtdNaoNulos = 0;

        long temp = inteiro;
        for (int k = 0; k < 6; k++) {
            grupos[k] = (int) (temp % 1000L);
            temp /= 1000L;
        }
        for (int k = 5; k >= 0; k--) {
            if (grupos[k] > 0) {
                indicesNaoNulos[qtdNaoNulos++] = k;
            }
        }

        for (int idx = 0; idx < qtdNaoNulos; idx++) {
            int k = indicesNaoNulos[idx];
            int val = grupos[k];
            if (idx > 0) {
                if (idx == qtdNaoNulos - 1 && (val < 100 || val % 100 == 0)) {
                    sb.append(" e ");
                } else {
                    sb.append(' ');
                }
            }
            if (k == 1 && val == 1) {
                sb.append("mil");
            } else {
                GeneroGramatical generoGrupo = (k <= 1) ? vocab.getGeneroUnidade() : GeneroGramatical.MASCULINO;
                escreverGrupo999(sb, val, generoGrupo);
                if (k == 1) {
                    sb.append(" mil");
                } else if (k >= 2) {
                    sb.append(' ').append(val == 1 ? ESCALA_SINGULAR[k] : ESCALA_PLURAL[k]);
                }
            }
        }

        if (inteiro >= 1_000_000L && (inteiro % 1_000_000L) == 0L) {
            sb.append(" de ");
        } else {
            sb.append(' ');
        }
        sb.append(inteiro == 1L ? vocab.getUnidadeSingular() : vocab.getUnidadePlural());
    }

    private static void escreverGrupo999(StringBuilder sb, int valor, GeneroGramatical genero) {
        if (valor == 100) {
            sb.append("cem");
            return;
        }
        boolean fem = genero == GeneroGramatical.FEMININO;
        int c = valor / 100;
        int resto = valor % 100;
        if (c > 0) {
            sb.append(fem ? CENTENAS_FEM[c] : CENTENAS_MASC[c]);
            if (resto == 0) {
                return;
            }
            sb.append(" e ");
        }
        if (resto < 20) {
            sb.append(fem ? UNIDADES_FEM[resto] : UNIDADES_MASC[resto]);
            return;
        }
        int d = resto / 10;
        int u = resto % 10;
        sb.append(DEZENAS[d]);
        if (u > 0) {
            sb.append(" e ").append(fem ? UNIDADES_FEM[u] : UNIDADES_MASC[u]);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ExtensoMonetario)) {
            return false;
        }
        ExtensoMonetario outro = (ExtensoMonetario) obj;
        return modoNegativo == outro.modoNegativo
                && sufixoSubunidadeIsolada == outro.sufixoSubunidadeIsolada
                && Objects.equals(vocabularios, outro.vocabularios);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modoNegativo, sufixoSubunidadeIsolada, vocabularios);
    }

    @Override
    public String toString() {
        return "ExtensoMonetario[modoNegativo="
                + modoNegativo
                + ", sufixoSubunidadeIsolada="
                + sufixoSubunidadeIsolada
                + ", moedas="
                + vocabularios.size()
                + "]";
    }
}
