package io.github.brasil4j.financas;

import java.util.Objects;
import java.util.Optional;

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
     * <p>Cada nome deve possuir entre {@code 1} e {@code 48} caracteres, sem espaço ASCII nas bordas, e
     * usar somente o repertório portável definido no código (idêntico em JDK 8 e JDK 21): letras
     * ASCII {@code A-Z a-z}, letras do Latim-1 Suplemento ({@code U+00C0..U+00FF}, exceto
     * {@code U+00D7} e {@code U+00F7}), letras do Latim Estendido-A ({@code U+0100..U+017F}), espaço
     * ASCII {@code 0x20}, hífen {@code '-'} e apóstrofo {@code U+0027}. Dígitos, pontuação, símbolos,
     * combinantes, controles, espaços Unicode, formatação invisível/bidirecional e pontos de código
     * suplementares são rejeitados.
     *
     * @param unidadeSingular nome singular da unidade principal ({@code 1..48} caracteres, ex.: {@code "real"})
     * @param unidadePlural nome plural da unidade principal ({@code 1..48} caracteres, ex.: {@code "reais"})
     * @param generoUnidade gênero gramatical da unidade principal
     * @param subunidadeSingular nome singular da subunidade ({@code 1..48} caracteres, ex.: {@code "centavo"})
     * @param subunidadePlural nome plural da subunidade ({@code 1..48} caracteres, ex.: {@code "centavos"})
     * @param generoSubunidade gênero gramatical da subunidade
     * @return instância imutável
     * @throws NullPointerException se qualquer argumento for nulo
     * @throws IllegalArgumentException se algum texto for vazio, exceder 48 caracteres ou contiver caracteres fora do repertório
     */
    public static VocabularioMoedaExtenso comSubunidade(
            String unidadeSingular,
            String unidadePlural,
            GeneroGramatical generoUnidade,
            String subunidadeSingular,
            String subunidadePlural,
            GeneroGramatical generoSubunidade) {
        validarNome(unidadeSingular);
        validarNome(unidadePlural);
        exigirGenero(generoUnidade);
        validarNome(subunidadeSingular);
        validarNome(subunidadePlural);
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
     * @throws NullPointerException se qualquer argumento for nulo
     * @throws IllegalArgumentException se algum texto exceder 48 caracteres ou contiver caracteres fora do repertório
     */
    public static VocabularioMoedaExtenso semSubunidade(
            String unidadeSingular, String unidadePlural, GeneroGramatical generoUnidade) {
        validarNome(unidadeSingular);
        validarNome(unidadePlural);
        exigirGenero(generoUnidade);
        return new VocabularioMoedaExtenso(unidadeSingular, unidadePlural, generoUnidade, null, null, null);
    }

    private static void validarNome(String texto) {
        validarComprimento(texto);
        validarBordas(texto);
        validarRepertorio(texto);
    }

    private static void validarComprimento(String texto) {
        Objects.requireNonNull(texto, "O texto monetário não pode ser nulo.");
        if (texto.isEmpty() || texto.length() > TAMANHO_MAXIMO_NOME) {
            throw new IllegalArgumentException("O texto monetário informado possui comprimento inválido.");
        }
    }

    private static void validarBordas(String texto) {
        if (texto.charAt(0) == ' ' || texto.charAt(texto.length() - 1) == ' ') {
            throw new IllegalArgumentException("O texto monetário não pode conter espaços no início ou no fim.");
        }
    }

    private static void validarRepertorio(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!ehCaractereDoRepertorio(texto.charAt(i))) {
                throw new IllegalArgumentException(
                        "O texto monetário contém caractere fora do repertório permitido (letras latinas, espaço, hífen e apóstrofo).");
            }
        }
    }

    /**
     * Repertório fixo definido no código (sem {@code Character.getType}, cujas tabelas variam entre JDKs):
     * letras ASCII, letras do Latim-1 Suplemento ({@code U+00C0..U+00FF} exceto {@code U+00D7} e
     * {@code U+00F7}), Latim Estendido-A ({@code U+0100..U+017F}), espaço ASCII, hífen e apóstrofo.
     * Cada {@code char} é testado isoladamente; qualquer {@code surrogate} (par suplementar) fica fora.
     */
    private static boolean ehCaractereDoRepertorio(char c) {
        return ehLetraDoRepertorio(c) || c == ' ' || c == '-' || c == '\'';
    }

    private static boolean ehLetraDoRepertorio(char c) {
        return (c >= 'a' && c <= 'z')
                || (c >= 'A' && c <= 'Z')
                || (c >= '\u00C0' && c <= '\u00FF' && c != '\u00D7' && c != '\u00F7')
                || (c >= '\u0100' && c <= '\u017F');
    }

    private static void exigirGenero(GeneroGramatical genero) {
        Objects.requireNonNull(genero, "O gênero gramatical não pode ser nulo.");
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
     * Retorna o nome singular da subunidade.
     *
     * @return nome singular da subunidade; vazio quando {@link #temSubunidade()} for {@code false} (nunca {@code null})
     */
    public Optional<String> getSubunidadeSingular() {
        return Optional.ofNullable(subunidadeSingular);
    }

    /**
     * Retorna o nome plural da subunidade.
     *
     * @return nome plural da subunidade; vazio quando {@link #temSubunidade()} for {@code false} (nunca {@code null})
     */
    public Optional<String> getSubunidadePlural() {
        return Optional.ofNullable(subunidadePlural);
    }

    /**
     * Retorna o gênero gramatical da subunidade.
     *
     * @return gênero gramatical da subunidade; vazio quando {@link #temSubunidade()} for {@code false} (nunca {@code null})
     */
    public Optional<GeneroGramatical> getGeneroSubunidade() {
        return Optional.ofNullable(generoSubunidade);
    }

    /** Nome da subunidade para {@code quantidade}; só chamado quando {@link #temSubunidade()} for {@code true}. */
    String nomeDaSubunidadePara(int quantidade) {
        return quantidade == 1 ? subunidadeSingular : subunidadePlural;
    }

    /** Gênero da subunidade; só chamado quando {@link #temSubunidade()} for {@code true}. */
    GeneroGramatical generoDaSubunidade() {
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
