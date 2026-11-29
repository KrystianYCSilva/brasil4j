package io.github.brasil4j.financas;

import java.util.Objects;

/**
 * Validações e fábricas de {@link Moeda} isoladas em classe sem supertipos, garantindo um grafo
 * acíclico estrito de inicialização de classes ({@code ValidacaoMoeda -> Moeda -> MoedaPadrao})
 * sem possibilidade de deadlock entre múltiplas threads (JLS §12.4.2).
 */
final class ValidacaoMoeda {
    private static final int CASAS_DECIMAIS_PADRAO = 2;

    private ValidacaoMoeda() {
    }

    static Moeda criarConstanteInicial(String codigo, String simbolo) {
        validarCodigoAsciiVisivel(codigo);
        validarInvariantesSimbolo(simbolo);
        aplicarRegraSimbolo(RepertorioSimbolo.PADRAO, simbolo);
        return new MoedaPadrao(codigo, CASAS_DECIMAIS_PADRAO, simbolo);
    }

    static Moeda criarIso(String codigo, int casasDecimais) {
        Objects.requireNonNull(codigo, "O código da moeda não pode ser nulo.");
        if (codigo.length() != 3) {
            throw new IllegalArgumentException(
                    "O código ISO 4217 deve conter exatamente 3 letras maiúsculas ASCII.");
        }
        for (int i = 0; i < 3; i++) {
            char c = codigo.charAt(i);
            if (c < 'A' || c > 'Z') {
                throw new IllegalArgumentException(
                        "O código ISO 4217 deve conter exatamente 3 letras maiúsculas ASCII.");
            }
        }
        validarCasasDecimais(casasDecimais);
        Moeda padraoBrl = Moeda.BRL;
        if (casasDecimais == CASAS_DECIMAIS_PADRAO) {
            switch (codigo) {
                case "BRL":
                    return padraoBrl;
                case "USD":
                    return Moeda.USD;
                case "EUR":
                    return Moeda.EUR;
                default:
                    break;
            }
        }
        return new MoedaPadrao(codigo, casasDecimais, codigo);
    }

    static MoedaPadrao criarGeral(String codigo, int casasDecimais, String simbolo) {
        return criarGeral(codigo, casasDecimais, simbolo, RepertorioSimbolo.PADRAO);
    }

    static MoedaPadrao criarGeral(
            String codigo, int casasDecimais, String simbolo, RegraDominio<String> regraSimbolo) {
        Objects.requireNonNull(regraSimbolo, "A regra de símbolo não pode ser nula.");
        validarCodigoAsciiVisivel(codigo);
        validarCasasDecimais(casasDecimais);
        validarInvariantesSimbolo(simbolo);
        aplicarRegraSimbolo(regraSimbolo, simbolo);
        @SuppressWarnings("unused")
        Moeda init = Moeda.BRL;
        return new MoedaPadrao(codigo, casasDecimais, simbolo);
    }

    static MoedaPadrao capturarSnapshot(Moeda moeda) {
        Objects.requireNonNull(moeda, "A moeda não pode ser nula.");
        @SuppressWarnings("unused")
        Moeda init = Moeda.BRL;
        if (moeda instanceof MoedaPadrao) {
            return (MoedaPadrao) moeda;
        }
        String cod = moeda.getCodigo();
        int casas = moeda.getCasasDecimais();
        String simb = moeda.getSimbolo();
        if (cod == null || simb == null) {
            throw new IllegalArgumentException("A moeda informada devolveu código ou símbolo nulo.");
        }
        return criarGeral(cod, casas, simb);
    }

    static MoedaPadrao normalizarMoedaCanonica(Moeda moeda) {
        MoedaPadrao snap = capturarSnapshot(moeda);
        if (snap.getCasasDecimais() == CASAS_DECIMAIS_PADRAO) {
            String cod = snap.getCodigo();
            if ("BRL".equals(cod)) {
                return (MoedaPadrao) Moeda.BRL;
            }
            if ("USD".equals(cod)) {
                return (MoedaPadrao) Moeda.USD;
            }
            if ("EUR".equals(cod)) {
                return (MoedaPadrao) Moeda.EUR;
            }
        }
        return snap;
    }

    /** Compatibilidade aritmética de instantâneos: mesmo {@code (código, casas)}, símbolo ignorado (D-18). */
    static boolean mesmaMoeda(MoedaPadrao a, MoedaPadrao b) {
        return a.getCasasDecimais() == b.getCasasDecimais() && a.getCodigo().equals(b.getCodigo());
    }

    /** {@code hashCode} coerente com {@link #mesmaMoeda(MoedaPadrao, MoedaPadrao)}. */
    static int hashMoeda(MoedaPadrao moeda) {
        return 31 * moeda.getCodigo().hashCode() + moeda.getCasasDecimais();
    }

    static boolean mesmaMoeda(Moeda a, Moeda b) {
        if (a == null || b == null) {
            return false;
        }
        String codA = a.getCodigo();
        int casasA = a.getCasasDecimais();
        String codB = b.getCodigo();
        int casasB = b.getCasasDecimais();
        if (codigoAsciiVisivelInvalido(codA)
                || casasDecimaisInvalidas(casasA)
                || codigoAsciiVisivelInvalido(codB)
                || casasDecimaisInvalidas(casasB)) {
            return false;
        }
        return casasA == casasB && codA.equals(codB);
    }

    static void validarCasasDecimais(int casasDecimais) {
        if (casasDecimaisInvalidas(casasDecimais)) {
            throw new IllegalArgumentException("As casas decimais devem estar entre 0 e 18.");
        }
    }

    private static boolean casasDecimaisInvalidas(int casasDecimais) {
        return casasDecimais < 0 || casasDecimais > LimitesMonetarios.CASAS_DECIMAIS_MAXIMAS;
    }

    private static boolean codigoAsciiVisivelInvalido(String codigo) {
        if (codigo == null || codigo.isEmpty() || codigo.length() > LimitesMonetarios.TAMANHO_MAXIMO_CODIGO) {
            return true;
        }
        for (int i = 0; i < codigo.length(); i++) {
            char c = codigo.charAt(i);
            if (c < 0x21 || c > 0x7E) {
                return true;
            }
        }
        return false;
    }

    private static void validarCodigoAsciiVisivel(String codigo) {
        Objects.requireNonNull(codigo, "O código da moeda não pode ser nulo.");
        if (codigoAsciiVisivelInvalido(codigo)) {
            throw new IllegalArgumentException(
                    "O código da moeda deve conter entre 1 e 16 caracteres ASCII visíveis sem espaços.");
        }
    }

    /** Invariantes de representação do símbolo, aplicadas antes de qualquer regra (padrão ou injetada). */
    private static void validarInvariantesSimbolo(String simbolo) {
        Objects.requireNonNull(simbolo, "O símbolo da moeda não pode ser nulo.");
        if (simbolo.isEmpty() || simbolo.length() > LimitesMonetarios.TAMANHO_MAXIMO_SIMBOLO) {
            throw new IllegalArgumentException("O símbolo da moeda deve conter entre 1 e 16 caracteres.");
        }
        for (int i = 0; i < simbolo.length(); ) {
            char ch = simbolo.charAt(i);
            if (Character.isSurrogate(ch)) {
                boolean parValido = Character.isHighSurrogate(ch)
                        && i + 1 < simbolo.length()
                        && Character.isLowSurrogate(simbolo.charAt(i + 1));
                if (!parValido) {
                    throw new IllegalArgumentException("O símbolo da moeda contém surrogate Unicode isolado inválido.");
                }
            }
            i += Character.charCount(simbolo.codePointAt(i));
        }
    }

    /** Aplica a regra de símbolo: rejeição vira {@link IllegalArgumentException} com a mensagem da regra. */
    private static void aplicarRegraSimbolo(RegraDominio<String> regra, String simbolo) {
        AplicacaoRegra.exigir(regra, simbolo, "A regra de símbolo devolveu um resultado nulo.");
    }
}
