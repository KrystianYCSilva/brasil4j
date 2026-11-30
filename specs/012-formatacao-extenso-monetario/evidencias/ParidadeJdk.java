import io.github.brasil4j.financas.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Gera linhas de vetores (formatador, extenso, vocabulário, símbolos) e o SHA-256 do conjunto. */
public class ParidadeJdk {
    static StringBuilder out = new StringBuilder();

    static void linha(String rotulo, String valor) {
        out.append(rotulo).append(" = ").append(valor).append('\n');
    }

    static String tenta(java.util.concurrent.Callable<String> c) {
        try {
            return c.call();
        } catch (IllegalArgumentException e) {
            return "IAE";
        } catch (Exception e) {
            return "EXC:" + e.getClass().getSimpleName();
        }
    }

    public static void main(String[] a) throws Exception {
        final String[] valores = {"0.00", "0.05", "1234.56", "-1234.56", "1000000.00", "99999999999999999.99"};
        final FormatadorMonetario[] perfis = {FormatadorMonetario.PT_BR, FormatadorMonetario.CONTABIL_PT_BR,
            FormatadorMonetario.NUMERO_PT_BR, FormatadorMonetario.SPED, FormatadorMonetario.DECIMAL_PONTO};
        final String[] nomes = {"PT_BR", "CONTABIL", "NUMERO", "SPED", "DECIMAL"};
        for (final String v : valores) {
            for (int i = 0; i < perfis.length; i++) {
                final FormatadorMonetario f = perfis[i];
                final Real r = Real.exato(v);
                final String s = tenta(new java.util.concurrent.Callable<String>() {
                    public String call() { return f.formatar(r); }
                });
                linha("fmt/" + nomes[i] + "/" + v, s);
                if (!"IAE".equals(s)) {
                    linha("ler/" + nomes[i] + "/" + v, tenta(new java.util.concurrent.Callable<String>() {
                        public String call() { return f.lerReais(s).getValor().toPlainString(); }
                    }));
                }
            }
        }
        // 38 noves, JPY/0, KWD/3
        linha("fmt/PT_BR/38noves", FormatadorMonetario.PT_BR.formatar(Real.exato(new java.math.BigDecimal(new java.math.BigInteger("99999999999999999999999999999999999999"), 2))));
        linha("fmt/PT_BR/JPY", FormatadorMonetario.PT_BR.formatar(Dinheiro.exato("1234567", Moeda.iso("JPY", 0))));
        linha("fmt/CONTABIL/KWD", FormatadorMonetario.CONTABIL_PT_BR.formatar(Dinheiro.exato("-1234.567", Moeda.iso("KWD", 3))));
        // símbolos customizados (ASCII, dígitos, parênteses, hífen, Latim, euro, espaços proibidos)
        String[] simbolos = {"R1", "(X)", "X-", "-", "US$", "€", "çã", "X Y", "X Y", " X", "X ", "⃀"};
        for (final String sim : simbolos) {
            final String rot = "simbolo/U+" + Integer.toHexString(sim.codePointAt(sim.length() > 1 ? 1 : 0)).toUpperCase() + "/len" + sim.length();
            linha(rot + "/cria", tenta(new java.util.concurrent.Callable<String>() {
                public String call() { Moeda m = Moeda.of("ESP", 2, sim); return "ok"; }
            }));
            linha(rot + "/PT_BR", tenta(new java.util.concurrent.Callable<String>() {
                public String call() { return FormatadorMonetario.PT_BR.formatar(Dinheiro.exato("42.10", Moeda.of("ESP", 2, sim))); }
            }));
            linha(rot + "/CONTABIL_neg", tenta(new java.util.concurrent.Callable<String>() {
                public String call() { return FormatadorMonetario.CONTABIL_PT_BR.formatar(Dinheiro.exato("-42.10", Moeda.of("ESP", 2, sim))); }
            }));
        }
        // vocabulário: repertório portável
        int[] cps = {'a', 'Z', ' ', '-', '\'', '1', '_', 0xC0, 0xD7, 0xE7, 0xF7, 0xFF, 0x100, 0x17F, 0x180, 0x20C0, 0x20AC,
            0x301, 0x200B, 0x202E, 0x2028, 0xA0, 0x3000, 0xE000, 0x1F4B0, 0x10FFFF};
        for (final int cp : cps) {
            final String nome = "x" + new String(Character.toChars(cp)) + "y";
            linha("vocab/U+" + Integer.toHexString(cp).toUpperCase(), tenta(new java.util.concurrent.Callable<String>() {
                public String call() { VocabularioMoedaExtenso.semSubunidade(nome, "p", GeneroGramatical.MASCULINO); return "ok"; }
            }));
        }
        // extenso
        final String[] ext = {"0.00", "0.01", "1.00", "2.01", "100.00", "101.00", "1000.00", "1001.00", "1100.00", "2000001.00", "2001200.00",
            "1000000.00", "200000000.00", "999999999999999999.99", "0.50"};
        for (final String v : ext) {
            linha("extenso/BRL/" + v, ExtensoMonetario.porExtenso(Real.exato(v)));
        }
        Moeda gbp = Moeda.iso("GBP", 2);
        ExtensoMonetario fem = ExtensoMonetario.PADRAO.comVocabulario(gbp, VocabularioMoedaExtenso.comSubunidade(
                "libra esterlina", "libras esterlinas", GeneroGramatical.FEMININO, "penny", "pence", GeneroGramatical.MASCULINO));
        for (String v : new String[] {"2000.00", "201000.02", "2001200.00", "2000001.00", "2002000.00", "21302.00"}) {
            linha("extenso/GBP/" + v, fem.formatar(Dinheiro.exato(v, gbp)));
        }
        // posicional
        FormatadorPosicionalMonetario cnab = FormatadorPosicionalMonetario.deLargura(15);
        linha("cnab/15/1234.56", cnab.formatar(Real.exato("1234.56")));
        linha("cnab/15/KWD12.340", cnab.formatar(Dinheiro.exato("12.340", Moeda.iso("KWD", 3))));
        StringBuilder filtrado = new StringBuilder();
        for (String l : out.toString().split("\n")) {
            if (!l.startsWith("simbolo/U+20C0/")) {
                filtrado.append(l).append('\n');
            }
        }
        String txt = filtrado.toString();
        java.io.PrintStream ps = new java.io.PrintStream(System.out, true, "UTF-8");
        ps.print(out.toString());
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] h = md.digest(txt.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : h) sb.append(String.format("%02x", b));
        ps.println("SHA256_SEM_MOEDA_U20C0 " + sb);
        ps.println("LINHAS_COMPARADAS " + txt.split("\n").length);
    }
}
