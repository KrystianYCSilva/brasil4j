package io.github.brasil4j.identidade.inscricoes;

import io.github.brasil4j.identidade.AbstractDocument;
import io.github.brasil4j.identidade.DocumentParser;
import io.github.brasil4j.identidade.DocumentParsers;
import io.github.brasil4j.mascara.DocumentMask;

/** Número do Cadastro de Atividade Econômica da Pessoa Física, com conferência estrutural de 14 dígitos ASCII. */
public final class Caepf extends AbstractDocument {
    private static final DocumentParser<Caepf> PARSER = DocumentParsers.builder(Caepf::new)
            .mask(DocumentMask.of("99999999999999"))
            .errorMessage("CAEPF inválido.")
            .build();

    private Caepf(String canonical) {
        super(canonical);
    }

    /**
     * Obtém o interpretador de 14 dígitos ASCII contínuos, preservando zeros iniciais.
     *
     * @return interpretador imutável e reutilizável
     */
    public static DocumentParser<Caepf> parser() {
        return PARSER;
    }
}
