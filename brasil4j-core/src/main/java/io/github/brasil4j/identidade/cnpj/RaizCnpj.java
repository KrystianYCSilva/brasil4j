package io.github.brasil4j.identidade.cnpj;

import io.github.brasil4j.identidade.AbstractDocument;
import io.github.brasil4j.identidade.DocumentParser;
import io.github.brasil4j.identidade.DocumentParsers;
import io.github.brasil4j.mascara.DocumentMask;

import java.util.Objects;

/** As oito posições da raiz do CNPJ, com conferência apenas estrutural. */
public final class RaizCnpj extends AbstractDocument {
    private static final DocumentParser<RaizCnpj> NUMERIC = createParser("99999999");
    private static final DocumentParser<RaizCnpj> ALPHANUMERIC = createParser("XXXXXXXX");

    private RaizCnpj(String canonical) {
        super(canonical);
    }

    /**
     * Obtém a raiz de um CNPJ já interpretado, preservando as oito posições canônicas de origem.
     * Todo perfil de CNPJ completo valida a gramática da base, inclusive FORMAT_ONLY.
     *
     * @param cnpj CNPJ de origem
     * @return raiz do CNPJ
     * @throws NullPointerException se o CNPJ for nulo
     */
    public static RaizCnpj from(Cnpj cnpj) {
        return new RaizCnpj(Objects.requireNonNull(cnpj, "CNPJ obrigatório.").getRoot());
    }

    /**
     * Seleciona o interpretador pelo alfabeto da raiz. O modo alfanumérico também aceita só dígitos.
     *
     * @param mode alfabeto, selecionado por NUMERIC ou ALPHANUMERIC
     * @return interpretador estrutural reutilizável
     * @throws NullPointerException se o modo for nulo
     * @throws IllegalArgumentException se o modo não selecionar um alfabeto da raiz
     */
    public static DocumentParser<RaizCnpj> parser(CnpjValidationMode mode) {
        switch (Objects.requireNonNull(mode, "Modo da raiz do CNPJ obrigatório.")) {
            case NUMERIC:
                return NUMERIC;
            case ALPHANUMERIC:
                return ALPHANUMERIC;
            default:
                throw new IllegalArgumentException("Modo da raiz do CNPJ deve ser NUMERIC ou ALPHANUMERIC.");
        }
    }

    private static DocumentParser<RaizCnpj> createParser(String pattern) {
        return DocumentParsers.builder(RaizCnpj::new)
                .mask(DocumentMask.of(pattern))
                .errorMessage("Raiz de CNPJ inválida.")
                .build();
    }
}
