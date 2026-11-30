package io.github.brasil4j.exemplos.java;

import io.github.brasil4j.financas.ConvencaoDias;
import io.github.brasil4j.financas.CronogramaAmortizacao;
import io.github.brasil4j.financas.Juros;
import io.github.brasil4j.financas.MotorAmortizacao;
import io.github.brasil4j.financas.ParcelaAmortizacao;
import io.github.brasil4j.financas.Percentual;
import io.github.brasil4j.financas.Prazo;
import io.github.brasil4j.financas.Real;
import io.github.brasil4j.financas.RegraDominio;
import io.github.brasil4j.financas.SistemaAmortizacao;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Exemplos em Java 8 para juros, taxas equivalentes e amortização (Spec 013). Taxas e prazos são parâmetros ilustrativos
 * do consumidor; as convenções de dias são técnicas e a biblioteca não conta dias úteis nem embarca índices.
 */
@DisplayName("Exemplos Java · Juros, equivalência de taxas e amortização Price/SAC")
class JurosAmortizacaoExemplosTest {
    private static final Percentual UM_POR_CENTO = Percentual.de("1");

    @Test
    @DisplayName("Juros compostos e simples pró-rata: juros == taxa do prazo publicada aplicada sobre o capital")
    void jurosProRata() {
        Real capital = Real.de("1000.00");
        Prazo quarentaECincoDias = ConvencaoDias.MES_COMERCIAL_30.emDias(45);
        assertEquals(Real.de("1015.04"), Juros.PADRAO.montanteComposto(capital, UM_POR_CENTO, quarentaECincoDias));
        assertEquals(Juros.PADRAO.taxaEquivalente(UM_POR_CENTO, quarentaECincoDias).aplicarSobre(capital),
                Juros.PADRAO.jurosCompostos(capital, UM_POR_CENTO, quarentaECincoDias));
        assertEquals(Real.de("1015.00"), Juros.PADRAO.montanteSimples(capital, UM_POR_CENTO, quarentaECincoDias));
    }

    @Test
    @DisplayName("Taxas equivalentes nas bases 252, 365 e 360 e série de índices")
    void equivalenciaEBases() {
        Percentual anual = Percentual.de("12");
        assertEquals(new BigDecimal("0.0005078803732618577986939783524132244"), Juros.PADRAO
                .taxaEquivalente(Percentual.de("13.65"), ConvencaoDias.ANO_DIAS_UTEIS_252.emDias(1)).getFator());
        assertEquals(new BigDecimal("0.00935820316541351051435634632631843"),
                Juros.PADRAO.taxaEquivalente(anual, ConvencaoDias.ANO_CIVIL_365.emDias(30)).getFator());
        assertEquals(new BigDecimal("0.02873734472208028042542138437061005"),
                Juros.PADRAO.taxaEquivalente(anual, ConvencaoDias.ANO_COMERCIAL_360.emDias(90)).getFator());
        List<Percentual> indices = Arrays.asList(Percentual.de("1"), Percentual.de("2"), Percentual.de("3"));
        assertEquals(Real.de("1061.11"), Juros.PADRAO.aplicarSerie(Real.de("1000.00"), indices));
    }

    @Test
    @DisplayName("Price e SAC reconciliados ao centavo; Price degenerado rejeitado por padrão e aceito por regra")
    void priceESac() {
        Real principal = Real.de("1000.00");
        CronogramaAmortizacao<Real> price = SistemaAmortizacao.PRICE.gerar(principal, UM_POR_CENTO, 12);
        assertEquals(Real.de("88.85"), price.getParcelas().get(0).getPrestacao());
        assertEquals(Real.de("88.84"), price.getParcelas().get(11).getPrestacao());
        assertEquals(Real.de("66.19"), price.getTotalJuros());
        assertEquals(Real.de("65.00"), SistemaAmortizacao.SAC.gerar(principal, UM_POR_CENTO, 12).getTotalJuros());

        assertThrows(IllegalArgumentException.class,
                () -> SistemaAmortizacao.PRICE.gerar(Real.de("1.00"), UM_POR_CENTO, 1200));
        MotorAmortizacao<Real> tolerante = SistemaAmortizacao.price(RegraDominio.aceitarTudo());
        assertEquals(Real.de("12.00"), tolerante.gerar(Real.de("1.00"), UM_POR_CENTO, 1200).getTotalJuros());
    }

    @Test
    @DisplayName("Regra de prazo ampliada pelo consumidor, sem editar a biblioteca")
    void regraDePrazoAmpliada() {
        Juros contrato = Juros.PADRAO.comRegraPrazo(RegraDominio.de(
                p -> p.getNumerador() <= 36600 && p.getDenominador() <= 10000, "Prazo fora do contrato."));
        assertThrows(IllegalArgumentException.class,
                () -> Juros.PADRAO.fatorComposto(UM_POR_CENTO, Prazo.fracao(1, 5000)));
        assertEquals(new BigDecimal("1.000001990068150816611884662128351"),
                contrato.fatorComposto(UM_POR_CENTO, Prazo.fracao(1, 5000)));
    }

    @Test
    @DisplayName("Sistema americano do consumidor com as fábricas públicas (validação antes de alocar)")
    void sistemaAmericanoDoConsumidor() {
        MotorAmortizacao<Real> americano = (principal, taxa, n) -> {
            Objects.requireNonNull(principal, "O principal não pode ser nulo.");
            Objects.requireNonNull(taxa, "A taxa não pode ser nula.");
            if (!principal.isPositivo() || taxa.isNegativo() || n < 1 || n > 1200) {
                throw new IllegalArgumentException("Parâmetros do cronograma americano inválidos.");
            }
            List<ParcelaAmortizacao<Real>> parcelas = new ArrayList<>(n);
            for (int k = 1; k <= n; k++) {
                Real amortizacao = k == n ? principal : Real.deInteiro(0);
                parcelas.add(ParcelaAmortizacao.de(k, principal, taxa.aplicarSobre(principal), amortizacao));
            }
            return CronogramaAmortizacao.de(principal, taxa, parcelas);
        };
        CronogramaAmortizacao<Real> cronograma = americano.gerar(Real.de("1000.00"), UM_POR_CENTO, 12);
        assertEquals(Real.de("120.00"), cronograma.getTotalJuros());
        assertEquals(Real.de("1010.00"), cronograma.getParcelas().get(11).getPrestacao());
        assertThrows(IllegalArgumentException.class, () -> americano.gerar(Real.de("1000.00"), UM_POR_CENTO, 100000));
    }
}
