package io.github.brasil4j.exemplos.java;

import io.github.brasil4j.financas.AgrupamentoMilharMonetario;
import io.github.brasil4j.financas.ApresentacaoMonetaria;
import io.github.brasil4j.financas.Dinheiro;
import io.github.brasil4j.financas.Dolar;
import io.github.brasil4j.financas.Euro;
import io.github.brasil4j.financas.ExibicaoSimboloMonetario;
import io.github.brasil4j.financas.ExtensoMonetario;
import io.github.brasil4j.financas.FormatadorMonetario;
import io.github.brasil4j.financas.FormatadorPosicionalMonetario;
import io.github.brasil4j.financas.FormatoNegativoMonetario;
import io.github.brasil4j.financas.GeneroGramatical;
import io.github.brasil4j.financas.ModoNegativoExtenso;
import io.github.brasil4j.financas.Moeda;
import io.github.brasil4j.financas.Real;
import io.github.brasil4j.financas.SeparadorDecimalMonetario;
import io.github.brasil4j.financas.SufixoSubunidadeIsolada;
import io.github.brasil4j.financas.VocabularioMoedaExtenso;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Exemplos didáticos em Java 8 para {@link FormatadorMonetario} ({@code PT_BR}, contábil, {@code SPED}),
 * {@link FormatadorPosicionalMonetario} (CNAB 240/400) e {@link ExtensoMonetario} (português brasileiro).
 */
@DisplayName("Exemplos Java · Formatação Monetária (pt-BR, SPED, CNAB) e Valor por Extenso")
class FormatacaoExtensoExemplosTest {

    @Test
    @DisplayName("Perfis pt-BR, contábil e SPED com leitura estrita simétrica")
    void exemploPerfisFormatadorMonetarioELeituraEstrita() {
        Real receita = Real.de("125430.75");
        Real glosa = Real.de("-1450.20");

        // Determinismo byte a byte entre JDK 8 e JDK 21 (espaço ASCII 0x20, sem NBSP):
        assertEquals("R$ 125.430,75", FormatadorMonetario.PT_BR.formatar(receita));
        assertEquals("-R$ 1.450,20", FormatadorMonetario.PT_BR.formatar(glosa));
        assertEquals("(R$ 1.450,20)", FormatadorMonetario.CONTABIL_PT_BR.formatar(glosa));
        assertEquals("125.430,75", FormatadorMonetario.NUMERO_PT_BR.formatar(receita));
        assertEquals("125430,75", FormatadorMonetario.SPED.formatar(receita));
        assertEquals("125430.75", FormatadorMonetario.DECIMAL_PONTO.formatar(receita));

        // Leitura estrita: exige exatamente o formato configurado (sem truncamento silencioso)
        assertEquals(receita, FormatadorMonetario.PT_BR.lerReais("R$ 125.430,75"));
        assertEquals(glosa, FormatadorMonetario.CONTABIL_PT_BR.lerReais("(R$ 1.450,20)"));
        assertEquals(receita, FormatadorMonetario.SPED.lerReais("125430,75"));
        assertThrows(IllegalArgumentException.class, () -> FormatadorMonetario.PT_BR.lerReais("R$ 125.430,759"));

        // Builder customizado para relatório internacional ("USD -1,250.50")
        FormatadorMonetario relatorioIntl = FormatadorMonetario.builder()
                .exibicaoSimbolo(ExibicaoSimboloMonetario.CODIGO_COM_ESPACO)
                .agrupamentoMilhar(AgrupamentoMilharMonetario.VIRGULA)
                .separadorDecimal(SeparadorDecimalMonetario.PONTO)
                .formatoNegativo(FormatoNegativoMonetario.SINAL_APOS_O_SIMBOLO)
                .build();
        assertEquals("USD -1,250.50", relatorioIntl.formatar(Dolar.de("-1250.50")));
    }

    @Test
    @DisplayName("Integração bancária CNAB 240/400 com FormatadorPosicionalMonetario")
    void exemploCampoPosicionalCnab() {
        // No CNAB 240 (segmento P/J), valores em Reais ocupam tipicamente 15 posições (9(13)V99):
        FormatadorPosicionalMonetario cnab15 = FormatadorPosicionalMonetario.deLargura(15);

        Real boleto = Real.de("1234.56");
        String campoRemessa = cnab15.formatar(boleto);
        assertEquals("000000000123456", campoRemessa);

        // Retorno bancário valida tamanho exato de 15 dígitos ASCII:
        Real liquidado = cnab15.lerReais(campoRemessa);
        assertEquals(boleto, liquidado);
        assertThrows(IllegalArgumentException.class, () -> cnab15.formatar(Real.de("-10.00")));
    }

    @Test
    @DisplayName("Recibos, contratos e moedas customizadas por extenso em português")
    void exemploValorPorExtensoERegistroDeMoedas() {
        assertEquals("zero reais", ExtensoMonetario.porExtenso(Real.ZERO));
        assertEquals(
                "mil duzentos e trinta e quatro reais e cinquenta e seis centavos",
                ExtensoMonetario.porExtenso(Real.de("1234.56")));
        assertEquals("um milhão de reais", ExtensoMonetario.porExtenso(Real.de("1000000.00")));
        assertEquals(
                "um milhão de reais e cinquenta centavos",
                ExtensoMonetario.porExtenso(Real.de("1000000.50")));
        assertEquals(
                "dois euros e vinte e cinco centavos",
                ExtensoMonetario.porExtenso(Euro.de("2.25")));

        // Opção de recibo para qualificar centavos isolados ("cinquenta centavos de real")
        ApresentacaoMonetaria extensoRecibo = ExtensoMonetario.de(
                ModoNegativoExtenso.REJEITAR, SufixoSubunidadeIsolada.DE_UNIDADE_SINGULAR);
        assertEquals("cinquenta centavos de real", extensoRecibo.formatar(Real.de("0.50")));

        // Extensão imutável pelo consumidor para Libra Esterlina (gênero feminino):
        Moeda gbp = Moeda.deIso("GBP", 2);
        ApresentacaoMonetaria extensoComLibra = ExtensoMonetario.PADRAO.comVocabulario(
                gbp,
                VocabularioMoedaExtenso.comSubunidade(
                        "libra esterlina",
                        "libras esterlinas",
                        GeneroGramatical.FEMININO,
                        "penny",
                        "pence",
                        GeneroGramatical.MASCULINO));
        assertEquals(
                "duzentas e uma mil libras esterlinas e dois pence",
                extensoComLibra.formatar(Dinheiro.exato("201000.02", gbp)));
    }

    @Test
    @DisplayName("Desempate para o par antes da escrita de um campo xs:decimal")
    void formataCampoDecimalXmlComEscalaEArredondamentoEscolhidos() {
        FormatadorMonetario decimalXml = FormatadorMonetario.DECIMAL_PONTO;
        assertEquals("1.00", decimalXml.formatar(Real.de("1.005")));
        assertEquals("1.02", decimalXml.formatar(Real.de("1.015")));
        assertEquals("-1.02", decimalXml.formatar(Real.de("-1.015")));
        assertEquals("-1.00", decimalXml.formatar(Real.de("-1.005")));
        assertEquals("1.01", decimalXml.formatar(Real.de("1.0051")));
    }
}
