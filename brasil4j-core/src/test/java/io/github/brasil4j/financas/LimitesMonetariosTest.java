package io.github.brasil4j.financas;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Constantes públicas e regras padrão de {@link LimitesMonetarios} (Spec 015, T029/T050). */
class LimitesMonetariosTest {

    @Test
    void invariantesDeRepresentacaoSaoOsValoresDocumentados() {
        assertEquals(38, LimitesMonetarios.PRECISAO_MAXIMA);
        assertEquals(18, LimitesMonetarios.CASAS_DECIMAIS_MAXIMAS);
        assertEquals(16, LimitesMonetarios.TAMANHO_MAXIMO_CODIGO);
        assertEquals(16, LimitesMonetarios.TAMANHO_MAXIMO_SIMBOLO);
        assertEquals(48, LimitesMonetarios.TAMANHO_MAXIMO_NOME_EXTENSO);
        assertEquals(40, LimitesMonetarios.ESCALA_MAXIMA_PERCENTUAL);
        assertEquals(1_000_000, LimitesMonetarios.TETO_ABSOLUTO_ITENS);
    }

    @ParameterizedTest(name = "itens {0} -> aceito={1}")
    @CsvSource({"0,false", "1,true", "10000,true", "10001,false", "-1,false"})
    void regraPadraoDeItensDeDistribuicaoAceitaDeUmADezMil(int quantidade, boolean aceito) {
        Optional<String> resultado = LimitesMonetarios.REGRA_ITENS_DISTRIBUICAO_PADRAO.verificar(quantidade);
        assertEquals(aceito, !resultado.isPresent());
        if (!aceito) {
            assertEquals(
                    Optional.of("A quantidade de itens da distribuição está fora do limite permitido."), resultado);
        }
    }

    @ParameterizedTest(name = "faixas {0} -> aceito={1}")
    @CsvSource({"0,false", "1,true", "999,true", "1000,false", "-1,false"})
    void regraPadraoDeFaixasAceitaDeUmANovecentosENoventaENove(int quantidade, boolean aceito) {
        Optional<String> resultado = LimitesMonetarios.REGRA_FAIXAS_PADRAO.verificar(quantidade);
        assertEquals(aceito, !resultado.isPresent());
        if (!aceito) {
            assertEquals(
                    Optional.of("A quantidade de faixas da tabela progressiva está fora do limite permitido."), resultado);
        }
    }

    @Test
    void regraPadraoDeSimboloEhARegraDoRepertorio() {
        assertEquals(Optional.empty(), LimitesMonetarios.REGRA_SIMBOLO_PADRAO.verificar("R$"));
        assertEquals(
                Optional.of("O símbolo da moeda contém caractere fora do repertório permitido."),
                LimitesMonetarios.REGRA_SIMBOLO_PADRAO.verificar("​"));
    }
}
