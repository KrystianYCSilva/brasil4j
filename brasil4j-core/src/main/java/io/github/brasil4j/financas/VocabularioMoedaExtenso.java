package io.github.brasil4j.financas;

import java.util.Objects;

/**
 * Vocabulário imutável (nomes no singular/plural e gênero gramatical da unidade principal e da
 * eventual subunidade) utilizado por {@link ExtensoMonetario}.
 */
public final class VocabularioMoedaExtenso {
    private static final int TAMANHO_MAXIMO_NOME = 48;

    /** Vocabulário padrão do Real brasileiro ({@code "real"}/{@code "reais"}, {@code "centavo"}/{@code "centavos"}). */
    public static final VocabularioMoedaExtenso BRL = comSubunidade(
            "real", "reais", GeneroGramatical.MASCULINO, "centavo", "centavos", GeneroGramatical.MASCULINO);

    /** Vocabulário padrão do Dólar americano ({@code "dólar"}/{@code "dólares"}, {@code "centavo"}/{@code "centavos"}). */
    public static final VocabularioMoedaExtenso USD = comSubunidade(
            "dólar", "dólares", GeneroGramatical.MASCULINO, "centavo", "centavos", GeneroGramatical.MASCULINO);

    /** Vocabulário brasileiro padrão do Euro ({@code "euro"}/{@code "euros"}, {@code "centavo"}/{@code "centavos"}). */
    public static final VocabularioMoedaExtenso EUR = comSubunidade(
            "euro", "euros", GeneroGramatical.MASCULINO, "centavo", "centavos", GeneroGramatical.MASCULINO);

    private final String unidadeSingular;
    private final String unidadePlural;
    private final GeneroGramatical generoUnidade;
    private final String subunidadeSingular;
    private final String subunidadePlural;
    private final GeneroGramatical generoSubunidade;

    private VocabularioMoedaExtenso(
            String unidadeSingular,
            String unidadePlural,
            GeneroGramatical generoUnidade,
            String subunidadeSingular,
            String subunidadePlural,
            GeneroGramatical generoSubunidade) {
        this.unidadeSingular = unidadeSingular;
        this.unidadePlural = unidadePlural;
        this.generoUnidade = generoUnidade;
        this.subunidadeSingular = subunidadeSingular;
        this.subunidadePlural = subunidadePlural;
        this.generoSubunidade = generoSubunidade;
    }

    /**
     * Cria um vocabulário completo para moedas com {@code 1..3} casas decimais.
     *
     * <p>Cada nome deve possuir entre {@code 1} e {@code 48} caracteres, sem espaços nas bordas e
     * sem caracteres de controle, formatação invisível/bidirecional ({@code FORMAT}), quebras de
     * linha ou separadores de espaço diferentes do espaço ASCII {@code 0x20}.
     *
     * @param unidadeSingular nome singular da unidade principal ({@code 1..48} caracteres, ex.: {@code "real"})
     * @param unidadePlural nome plural da unidade principal ({@code 1..48} caracteres, ex.: {@code "reais"})
     * @param generoUnidade gênero gramatical da unidade principal
     * @param subunidadeSingular nome singular da subunidade ({@code 1..48} caracteres, ex.: {@code "centavo"})
     * @param subunidadePlural nome plural da subunidade ({@code 1..48} caracteres, ex.: {@code "centavos"})
     * @param generoSubunidade gênero gramatical da subunidade
     * @return instância imutável
     * @throws IllegalArgumentException se qualquer argumento for nulo, vazio, exceder 48 caracteres ou contiver pontos de código proibidos
     */
    public static VocabularioMoedaExtenso comSubunidade(
            String unidadeSingular,
            String unidadePlural,
            GeneroGramatical generoUnidade,
            String subunidadeSingular,
            String subunidadePlural,
            GeneroGramatical generoSubunidade) {
        validarTextoVisivelSemBordaEspaco(unidadeSingular, TAMANHO_MAXIMO_NOME);
        validarTextoVisivelSemBordaEspaco(unidadePlural, TAMANHO_MAXIMO_NOME);
        exigirGenero(generoUnidade);
        validarTextoVisivelSemBordaEspaco(subunidadeSingular, TAMANHO_MAXIMO_NOME);
        validarTextoVisivelSemBordaEspaco(subunidadePlural, TAMANHO_MAXIMO_NOME);
        exigirGenero(generoSubunidade);
        return new VocabularioMoedaExtenso(
                unidadeSingular, unidadePlural, generoUnidade, subunidadeSingular, subunidadePlural, generoSubunidade);
    }

    /**
     * Cria um vocabulário para moedas sem casas decimais ({@code 0} casas, como {@code JPY}).
     *
     * @param unidadeSingular nome singular da unidade principal ({@code 1..48} caracteres, ex.: {@code "iene"})
     * @param unidadePlural nome plural da unidade principal ({@code 1..48} caracteres, ex.: {@code "ienes"})
     * @param generoUnidade gênero gramatical da unidade principal
     * @return instância imutável
     * @throws IllegalArgumentException se qualquer argumento for nulo, exceder 48 caracteres ou contiver pontos de código proibidos
     */
    public static VocabularioMoedaExtenso semSubunidade(
            String unidadeSingular, String unidadePlural, GeneroGramatical generoUnidade) {
        validarTextoVisivelSemBordaEspaco(unidadeSingular, TAMANHO_MAXIMO_NOME);
        validarTextoVisivelSemBordaEspaco(unidadePlural, TAMANHO_MAXIMO_NOME);
        exigirGenero(generoUnidade);
        return new VocabularioMoedaExtenso(unidadeSingular, unidadePlural, generoUnidade, null, null, null);
    }

    static void validarTextoVisivelSemBordaEspaco(String texto, int tamanhoMaximo) {
        if (texto == null || texto.isEmpty() || texto.length() > tamanhoMaximo) {
            throw new IllegalArgumentException("O texto monetário informado possui comprimento inválido.");
        }
        int primeiroCp = texto.codePointAt(0);
        int ultimoCp = texto.codePointBefore(texto.length());
        if (primeiroCp == ' ' || ultimoCp == ' ' || Character.isWhitespace(primeiroCp) || Character.isWhitespace(ultimoCp)) {
            throw new IllegalArgumentException("O texto monetário não pode conter espaços no início ou no fim.");
        }
        for (int i = 0; i < texto.length(); ) {
            int cp = texto.codePointAt(i);
            int tipo = Character.getType(cp);
            if (Character.isISOControl(cp)
                    || (Character.isWhitespace(cp) && cp != ' ')
                    || (tipo == Character.SPACE_SEPARATOR && cp != ' ')
                    || tipo == Character.LINE_SEPARATOR
                    || tipo == Character.PARAGRAPH_SEPARATOR
                    || tipo == Character.FORMAT
                    || tipo == Character.SURROGATE
                    || tipo == Character.PRIVATE_USE
                    || tipo == Character.UNASSIGNED) {
                throw new IllegalArgumentException(
                        "O texto monetário contém ponto de código invisível, de controle ou separador proibido.");
            }
            i += Character.charCount(cp);
        }
    }

    private static void exigirGenero(GeneroGramatical genero) {
        if (genero == null) {
            throw new IllegalArgumentException("O gênero gramatical não pode ser nulo.");
        }
    }

    /**
     * Retorna nome singular da unidade principal.
     *
     * @return nome singular da unidade principal
     */
    public String getUnidadeSingular() {
        return unidadeSingular;
    }

    /**
     * Retorna nome plural da unidade principal.
     *
     * @return nome plural da unidade principal
     */
    public String getUnidadePlural() {
        return unidadePlural;
    }

    /**
     * Retorna gênero gramatical da unidade principal.
     *
     * @return gênero gramatical da unidade principal
     */
    public GeneroGramatical getGeneroUnidade() {
        return generoUnidade;
    }

    /**
     * Retorna {@code true} se este vocabulário define subunidade fracionária.
     *
     * @return {@code true} se este vocabulário define subunidade fracionária
     */
    public boolean temSubunidade() {
        return subunidadeSingular != null;
    }

    /**
     * Retorna nome singular da subunidade, ou {@code null} quando {@link #temSubunidade()} for {@code false}.
     *
     * @return nome singular da subunidade, ou {@code null} quando {@link #temSubunidade()} for {@code false}
     */
    public String getSubunidadeSingular() {
        return subunidadeSingular;
    }

    /**
     * Retorna nome plural da subunidade, ou {@code null} quando {@link #temSubunidade()} for {@code false}.
     *
     * @return nome plural da subunidade, ou {@code null} quando {@link #temSubunidade()} for {@code false}
     */
    public String getSubunidadePlural() {
        return subunidadePlural;
    }

    /**
     * Retorna gênero gramatical da subunidade, ou {@code null} quando {@link #temSubunidade()} for {@code false}.
     *
     * @return gênero gramatical da subunidade, ou {@code null} quando {@link #temSubunidade()} for {@code false}
     */
    public GeneroGramatical getGeneroSubunidade() {
        return generoSubunidade;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof VocabularioMoedaExtenso)) {
            return false;
        }
        VocabularioMoedaExtenso outro = (VocabularioMoedaExtenso) obj;
        return Objects.equals(unidadeSingular, outro.unidadeSingular)
                && Objects.equals(unidadePlural, outro.unidadePlural)
                && generoUnidade == outro.generoUnidade
                && Objects.equals(subunidadeSingular, outro.subunidadeSingular)
                && Objects.equals(subunidadePlural, outro.subunidadePlural)
                && generoSubunidade == outro.generoSubunidade;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                unidadeSingular,
                unidadePlural,
                generoUnidade,
                subunidadeSingular,
                subunidadePlural,
                generoSubunidade);
    }

    @Override
    public String toString() {
        return "VocabularioMoedaExtenso[" + unidadeSingular + "/" + unidadePlural + "]";
    }
}
