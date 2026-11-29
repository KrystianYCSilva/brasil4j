package io.github.brasil4j.financas;

import java.math.BigInteger;

/**
 * Gramática numérica monetária: moldura exata, parte inteira com agrupamento, parte fracionária e contagem de
 * dígitos significativos, na leitura, e o corpo numérico (alinhamento, agrupamento e separador decimal), na
 * escrita. O conhecimento do agrupamento fica num só lugar, lido e escrito pela mesma gramática. É um
 * colaborador interno de {@link FormatadorMonetario}, que mantém os perfis, o {@code Builder}, a moldura de
 * símbolo e sinal e a orquestração; aqui não se decide sinal nem moeda.
 *
 * <p>A lista de espaços é explícita (e não derivada de {@code Character.getType}) para manter paridade entre
 * JDK 8 e 21.
 */
final class AnalisadorMonetario {
    private static final String ESPACOS_UNICODE_ISOLADOS =
            "\u0085      　";
    private static final int GRUPO_MILHAR = 3;

    private final AgrupamentoMilharMonetario agrupamentoMilhar;
    private final SeparadorDecimalMonetario separadorDecimal;

    AnalisadorMonetario(AgrupamentoMilharMonetario agrupamentoMilhar, SeparadorDecimalMonetario separadorDecimal) {
        this.agrupamentoMilhar = agrupamentoMilhar;
        this.separadorDecimal = separadorDecimal;
    }

    /**
     * Escreve o corpo numérico de um valor não negativo: completa com zeros à esquerda para existir ao menos um
     * dígito inteiro, agrupa os milhares e insere o separador decimal.
     *
     * @param digitosBrutos unidades mínimas sem sinal
     * @param casas casas decimais da moeda
     * @return corpo numérico (por exemplo {@code "1.234,56"})
     */
    String escreverCorpo(String digitosBrutos, int casas) {
        String digitos = alinharDigitos(digitosBrutos, casas);
        int corte = digitos.length() - casas;
        String inteiro = agruparParteInteira(digitos.substring(0, corte));
        return casas > 0 ? inteiro + separadorDecimal.caractere() + digitos.substring(corte) : inteiro;
    }

    private static String alinharDigitos(String digitosBrutos, int casas) {
        if (digitosBrutos.length() > casas) {
            return digitosBrutos;
        }
        StringBuilder preenchido = new StringBuilder(casas + 1);
        for (int i = casas - digitosBrutos.length() + 1; i > 0; i--) {
            preenchido.append('0');
        }
        return preenchido.append(digitosBrutos).toString();
    }

    private String agruparParteInteira(String parteInteira) {
        int n = parteInteira.length();
        if (agrupamentoMilhar == AgrupamentoMilharMonetario.NENHUM || n <= GRUPO_MILHAR) {
            return parteInteira;
        }
        char separador = agrupamentoMilhar.caractere();
        StringBuilder sb = new StringBuilder(n + (n - 1) / GRUPO_MILHAR);
        int primeiroBloco = n % GRUPO_MILHAR == 0 ? GRUPO_MILHAR : n % GRUPO_MILHAR;
        sb.append(parteInteira, 0, primeiroBloco);
        for (int i = primeiroBloco; i < n; i += GRUPO_MILHAR) {
            sb.append(separador).append(parteInteira, i, i + GRUPO_MILHAR);
        }
        return sb.toString();
    }

    /**
     * Garante a moldura exata {@code símbolo + ' '}: o símbolo (já validado por {@link Moeda} na criação) não
     * pode começar ou terminar com espaço ASCII nem conter espaços Unicode não ASCII.
     */
    static void exigirSimboloSemEspacoAmbiguo(String simbolo) {
        boolean invalido = simbolo.charAt(0) == ' ' || simbolo.charAt(simbolo.length() - 1) == ' ';
        for (int i = 0; !invalido && i < simbolo.length(); i++) {
            invalido = ehEspacoUnicodeNaoAscii(simbolo.charAt(i));
        }
        if (invalido) {
            throw new IllegalArgumentException(
                    "O símbolo da moeda não pode ter espaços nas bordas nem espaços Unicode não ASCII.");
        }
    }

    static boolean ehEspacoUnicodeNaoAscii(char c) {
        return ESPACOS_UNICODE_ISOLADOS.indexOf(c) >= 0 || (c >= ' ' && c <= ' ');
    }

    /**
     * Confere a moldura {@code prefixo + corpo + sufixo} e extrai as unidades mínimas do corpo.
     *
     * @return unidades mínimas não negativas, ou {@code null} se o texto não tiver a moldura ou o corpo não
     *     obedecer à gramática configurada
     * @throws IllegalArgumentException se o corpo exceder a precisão máxima de 38 dígitos significativos
     */
    BigInteger extrairUnscaled(String texto, String prefixo, String sufixo, int casas) {
        if (!possuiMoldura(texto, prefixo, sufixo)) {
            return null;
        }
        return extrairUnscaledValidado(extrairCorpo(texto, prefixo, sufixo), casas);
    }

    private static boolean possuiMoldura(String texto, String prefixo, String sufixo) {
        return texto.length() > prefixo.length() + sufixo.length()
                && texto.startsWith(prefixo)
                && texto.endsWith(sufixo);
    }

    private static String extrairCorpo(String texto, String prefixo, String sufixo) {
        return texto.substring(prefixo.length(), texto.length() - sufixo.length());
    }

    static boolean ehDigitoAscii(char c) {
        return c >= '0' && c <= '9';
    }

    static int contarDigitosSignificativos(CharSequence digitos) {
        int n = digitos.length();
        int idx = 0;
        while (idx < n && digitos.charAt(idx) == '0') {
            idx++;
        }
        return n - idx;
    }

    /**
     * Extrai as unidades mínimas do corpo (sem a moldura de símbolo e sinal); {@code null} se o corpo não
     * obedecer à gramática configurada.
     */
    private BigInteger extrairUnscaledValidado(String corpo, int casas) {
        String[] partes = separarParteInteiraEFracionaria(corpo, casas);
        if (partes == null) {
            return null;
        }
        StringBuilder digitos = new StringBuilder(corpo.length());
        if (!extrairDigitosParteInteira(partes[0], digitos)) {
            return null;
        }
        digitos.append(partes[1]);

        int significativos = contarDigitosSignificativos(digitos);
        if (significativos > AritmeticaMonetaria.PRECISAO_MAXIMA) {
            throw new IllegalArgumentException(
                    "O valor monetário excede a precisão máxima suportada (38 dígitos significativos).");
        }
        return significativos == 0 ? BigInteger.ZERO : new BigInteger(digitos.toString());
    }

    private String[] separarParteInteiraEFracionaria(String corpo, int casas) {
        char caractereDecimal = separadorDecimal.caractere();
        if (casas == 0) {
            return corpo.indexOf(caractereDecimal) >= 0 ? null : new String[] {corpo, ""};
        }
        int indiceDecimal = corpo.lastIndexOf(caractereDecimal);
        if (indiceDecimal <= 0 || corpo.length() - indiceDecimal - 1 != casas) {
            return null;
        }
        String parteInteira = corpo.substring(0, indiceDecimal);
        String parteFracionaria = corpo.substring(indiceDecimal + 1);
        if (parteInteira.indexOf(caractereDecimal) >= 0 || !apenasDigitosAscii(parteFracionaria)) {
            return null;
        }
        return new String[] {parteInteira, parteFracionaria};
    }

    private boolean extrairDigitosParteInteira(String parteInteira, StringBuilder destino) {
        if (parteInteira.isEmpty()) {
            return false;
        }
        if (agrupamentoMilhar == AgrupamentoMilharMonetario.NENHUM) {
            return extrairSemAgrupamento(parteInteira, destino);
        }
        return "0".equals(parteInteira) ? append(destino, "0") : extrairComAgrupamento(parteInteira, destino);
    }

    private static boolean append(StringBuilder destino, String texto) {
        destino.append(texto);
        return true;
    }

    private static boolean extrairSemAgrupamento(String parteInteira, StringBuilder destino) {
        boolean zeroAEsquerda = parteInteira.length() > 1 && parteInteira.charAt(0) == '0';
        if (zeroAEsquerda || !apenasDigitosAscii(parteInteira)) {
            return false;
        }
        return append(destino, parteInteira);
    }

    private boolean extrairComAgrupamento(String parteInteira, StringBuilder destino) {
        char primeiro = parteInteira.charAt(0);
        if (primeiro < '1' || primeiro > '9') {
            return false;
        }
        char separador = agrupamentoMilhar.caractere();
        int inicioGrupo = 0;
        for (int i = 0; i <= parteInteira.length(); i++) {
            if (i == parteInteira.length() || parteInteira.charAt(i) == separador) {
                if (!grupoValido(parteInteira, inicioGrupo, i)) {
                    return false;
                }
                destino.append(parteInteira, inicioGrupo, i);
                inicioGrupo = i + 1;
            }
        }
        return true;
    }

    /** O primeiro grupo tem de 1 a 3 dígitos; os demais têm exatamente 3; todos são dígitos ASCII. */
    private static boolean grupoValido(String texto, int inicio, int fim) {
        int tamanho = fim - inicio;
        boolean primeiro = inicio == 0;
        boolean tamanhoValido = primeiro ? tamanho >= 1 && tamanho <= GRUPO_MILHAR : tamanho == GRUPO_MILHAR;
        if (!tamanhoValido) {
            return false;
        }
        for (int j = inicio; j < fim; j++) {
            if (!ehDigitoAscii(texto.charAt(j))) {
                return false;
            }
        }
        return true;
    }

    private static boolean apenasDigitosAscii(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!ehDigitoAscii(s.charAt(i))) {
                return false;
            }
        }
        return !s.isEmpty();
    }
}
