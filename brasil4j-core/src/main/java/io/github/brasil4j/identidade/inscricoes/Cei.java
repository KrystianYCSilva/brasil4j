package io.github.brasil4j.identidade.inscricoes;

import io.github.brasil4j.identidade.AbstractDocument;
import io.github.brasil4j.identidade.DocumentParser;
import io.github.brasil4j.identidade.DocumentParsers;
import io.github.brasil4j.mascara.DocumentMask;

/** Número da matrícula do Cadastro Específico do INSS, com conferência estrutural de 12 dígitos ASCII. */
public final class Cei extends AbstractDocument {
    private static final DocumentParser<Cei> PARSER = DocumentParsers.builder(Cei::new)
            .mask(DocumentMask.of("999999999999"))
            .errorMessage("CEI inválido.")
            .build();

    private Cei(String canonical) {
        super(canonical);
    }

    /**
     * Obtém o interpretador de 12 dígitos ASCII contínuos, preservando zeros iniciais.
     *
     * @return interpretador imutável e reutilizável
     */
    public static DocumentParser<Cei> parser() {
        return PARSER;
    }
}
