package io.github.brasil4j.identidade.inscricoes;

import io.github.brasil4j.identidade.AbstractDocument;
import io.github.brasil4j.identidade.DocumentParser;
import io.github.brasil4j.identidade.DocumentParsers;
import io.github.brasil4j.mascara.DocumentMask;

/** Número do Cadastro Nacional de Obras, com conferência estrutural de 12 dígitos ASCII. */
public final class Cno extends AbstractDocument {
    private static final DocumentParser<Cno> PARSER = DocumentParsers.builder(Cno::new)
            .mask(DocumentMask.of("999999999999"))
            .errorMessage("CNO inválido.")
            .build();

    private Cno(String canonical) {
        super(canonical);
    }

    /**
     * Obtém o interpretador de 12 dígitos ASCII contínuos, preservando zeros iniciais.
     *
     * @return interpretador imutável e reutilizável
     */
    public static DocumentParser<Cno> parser() {
        return PARSER;
    }
}
