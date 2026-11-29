package io.github.brasil4j.financas;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinancasJarIT {

    @Test
    void consomeApiMonetariaPeloJarEmpacotado() {
        URL origem = Real.class.getProtectionDomain().getCodeSource().getLocation();
        assertNotNull(origem);
        assertTrue(origem.getPath().endsWith(".jar"), () -> "Esperado JAR empacotado, obtido: " + origem);

        Real total = Real.de("100.00", MetodoArredondamento.ABNT_NBR_5891);
        List<Real> parcelas = total.ratear(3);
        assertEquals(Arrays.asList(Real.de("33.34"), Real.de("33.33"), Real.de("33.33")), parcelas);

        TaxaCambio ptax = TaxaCambio.umDolarEmReais("5.4832");
        Dolar emDolar = Real.de("548.32", MetodoArredondamento.TRUNCAMENTO).paraDolar(ptax);
        assertEquals(Dolar.de("100.00"), emDolar);

        Moeda jpy = Moeda.deIso("JPY", 0);
        Dinheiro ienes = Dinheiro.de("100", jpy);
        assertEquals(
                Arrays.asList(
                        QuantiaMonetaria.de("34", jpy),
                        QuantiaMonetaria.de("33", jpy),
                        QuantiaMonetaria.de("33", jpy)),
                ienes.ratear(3));

        // Spec 011 pelo JAR empacotado: CalculadoraFinanceira, Percentual e TabelaProgressiva
        Real calculado = CalculadoraFinanceira.emReais(MetodoArredondamento.FINANCEIRO, mc ->
                new BigDecimal("1000.00").multiply(new BigDecimal("17"), mc).divide(new BigDecimal("30"), mc));
        assertEquals(Real.de("566.67"), calculado);

        Percentual aliq = Percentual.de("17.5");
        assertEquals(Real.de("1000.00"), aliq.calcularBasePorDentro(Real.de("825.00")));

        TabelaProgressiva<Real> tab = TabelaProgressiva.emReais()
                .faixaAte("1000.00", Percentual.ZERO)
                .faixaAcima(Percentual.de(10L));
        assertEquals(Real.de("50.00"), tab.apurar(Real.de("1500.00")).getValorTotal());

        // Spec 012 pelo JAR empacotado: FormatadorMonetario, FormatadorPosicionalMonetario e ExtensoMonetario
        assertEquals("R$ 1.234,56", FormatadorMonetario.PT_BR.formatar(Real.de("1234.56")));
        assertEquals(Real.de("1234.56"), FormatadorMonetario.SPED.lerReais("1234,56"));
        FormatadorPosicionalMonetario cnab15 = FormatadorPosicionalMonetario.deLargura(15);
        assertEquals("000000000123456", cnab15.formatar(Real.de("1234.56")));
        assertEquals(Real.de("1234.56"), cnab15.lerReais("000000000123456"));
        assertEquals("um milhão de reais", ExtensoMonetario.porExtenso(Real.de("1000000.00")));
    }

    @Test
    void inicializacaoDeClassesIsoladaEConcorrenteSemDeadlockClinit() throws Exception {
        String javaBin = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
        String cp = System.getProperty("java.class.path");

        for (String modo : new String[] {
            "MOEDA", "REAL_ZERO", "DINHEIRO_DE", "ARREDONDAMENTO", "TAXA_CAMBIO",
            "CONCORRENTE_MOEDA_ARRED_1", "CONCORRENTE_MOEDA_ARRED_2"
        }) {
            Process proc = new ProcessBuilder(
                            javaBin, "-cp", cp, ProbeInicializacaoLimpa.class.getName(), modo)
                    .redirectErrorStream(true)
                    .start();
            boolean terminou = proc.waitFor(15, TimeUnit.SECONDS);
            if (!terminou) {
                proc.destroyForcibly();
            }
            String saida = lerTudo(proc.getInputStream());
            assertTrue(terminou, () -> "Timeout/deadlock na inicialização de classes para modo " + modo + ": " + saida);
            assertEquals(0, proc.exitValue(), () -> "Falha em modo " + modo + ": " + saida);
        }
    }

    private static String lerTudo(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    public static final class ProbeInicializacaoLimpa {
        public static void main(String[] args) throws Throwable {
            String modo = args[0];
            if ("MOEDA".equals(modo)) {
                if (!"R$".equals(Moeda.BRL.getSimbolo())) {
                    throw new AssertionError();
                }
            } else if ("REAL_ZERO".equals(modo)) {
                if (!"BRL 0.00".equals(Real.ZERO.toString())) {
                    throw new AssertionError();
                }
            } else if ("DINHEIRO_DE".equals(modo)) {
                if (!"BRL 10.24".equals(Dinheiro.de("10.245", Moeda.BRL).toString())) {
                    throw new AssertionError();
                }
            } else if ("ARREDONDAMENTO".equals(modo)) {
                if (!new BigDecimal("10.24")
                        .equals(MetodoArredondamento.ABNT_NBR_5891.arredondar(new BigDecimal("10.245"), 2))) {
                    throw new AssertionError();
                }
            } else if ("TAXA_CAMBIO".equals(modo)) {
                if (!"1 USD = 5 BRL".equals(TaxaCambio.umDolarEmReais("5.00").toString())) {
                    throw new AssertionError();
                }
            } else if (modo.startsWith("CONCORRENTE_")) {
                CyclicBarrier barreira = new CyclicBarrier(2);
                AtomicReference<Throwable> erro = new AtomicReference<>();
                Thread t1 = new Thread(() -> {
                    try {
                        barreira.await();
                        if (!"BRL".equals(Moeda.BRL.getCodigo())) {
                            throw new AssertionError();
                        }
                    } catch (Throwable t) {
                        erro.compareAndSet(null, t);
                    }
                });
                Thread t2 = new Thread(() -> {
                    try {
                        barreira.await();
                        BigDecimal r = MetodoArredondamento.FINANCEIRO.arredondar(new BigDecimal("1.005"), 2);
                        if (!new BigDecimal("1.01").equals(r)) {
                            throw new AssertionError();
                        }
                    } catch (Throwable t) {
                        erro.compareAndSet(null, t);
                    }
                });
                t1.start();
                t2.start();
                t1.join(10_000L);
                t2.join(10_000L);
                if (erro.get() != null) {
                    throw erro.get();
                }
            }
        }
    }

    @Test
    void consomeExtensoesDeConversaoResiduoEReglasPeloJarEmpacotado() {
        for (Class<?> tipo : Arrays.<Class<?>>asList(
                ConversaoMonetaria.class, CriterioResiduo.class, RegraDominio.class, LimitesMonetarios.class)) {
            URL origem = tipo.getProtectionDomain().getCodeSource().getLocation();
            assertTrue(origem.getPath().endsWith(".jar"), () -> "Esperado JAR empacotado, obtido: " + origem);
        }
        TaxaCambio ptax = TaxaCambio.umDolarEmReais("5.00");
        ConversaoMonetaria comSpread = (valor, destino, arr) ->
                ptax.converter(valor, arr).multiplicar(new BigDecimal("0.99"), arr);
        assertEquals(Real.de("49.50"), Dolar.de("10.00").converter(comSpread, Moeda.BRL));

        CriterioResiduo ultimo = (restos, unidades) -> {
            int[] escolhidos = new int[unidades];
            for (int i = 0; i < unidades; i++) {
                escolhidos[i] = restos.length - 1 - i;
            }
            return escolhidos;
        };
        assertEquals(
                Arrays.asList(Real.de("33.33"), Real.de("33.33"), Real.de("33.34")),
                Real.de("100.00").ratear(3, ultimo));
        RegraDominio<Integer> ate2 = RegraDominio.de(n -> n <= 2, "Muitos itens.");
        assertEquals(2, Real.de("1.00").ratear(2, PoliticaResiduo.PRIMEIRAS_PARCELAS, ate2).size());
        Moeda emoji = Moeda.de("XCN", 2, new String(Character.toChars(0x1FA99)), RegraDominio.aceitarTudo());
        assertEquals("XCN", emoji.getCodigo());
    }
}
