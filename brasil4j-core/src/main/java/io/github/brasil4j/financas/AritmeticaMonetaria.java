package io.github.brasil4j.financas;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Rotinas aritméticas, de rateio exato e de validação compartilhadas no pacote {@code financas}.
 */
final class AritmeticaMonetaria {
    static final int TAMANHO_MAXIMO_STRING = 64;
    static final int ESCALA_MINIMA = -18;
    static final int ESCALA_MAXIMA = 38;

    private static final int PRECISAO_INTERMEDIARIA_MAXIMA = 180;
    private static final int ESCALA_INTERMEDIARIA_MINIMA = -60;
    private static final int ESCALA_INTERMEDIARIA_MAXIMA = 180;
    private static final int CASAS_EXPANSAO_DIVISAO_CUSTOM = 34;
    private static final BigInteger DEZ_ELEVADO_34 = BigInteger.TEN.pow(CASAS_EXPANSAO_DIVISAO_CUSTOM);

    private AritmeticaMonetaria() {
    }

    static MoedaPadrao capturarSnapshot(Moeda moeda) {
        return ValidacaoMoeda.capturarSnapshot(moeda);
    }

    static void exigirArredondamento(MetodoArredondamento arredondamento) {
        Objects.requireNonNull(arredondamento, "A política de arredondamento não pode ser nula.");
    }

    /**
     * Confirma que o resultado de um {@link LeitorMonetario} implementado por consumidor é do tipo
     * canônico esperado pelos atalhos {@code default}, evitando {@link ClassCastException}.
     */
    static <T extends Dinheiro> T exigirResultadoDoLeitor(Dinheiro lido, Class<T> tipoEsperado) {
        if (!tipoEsperado.isInstance(lido)) {
            throw new IllegalArgumentException(
                    "O leitor monetário devolveu um valor ausente ou de tipo diferente do esperado para a moeda solicitada.");
        }
        return tipoEsperado.cast(lido);
    }

    /** Valida um <b>argumento</b>: nulo falha com {@link NullPointerException}; subclasse de {@link BigDecimal} com {@link IllegalArgumentException}. */
    static void exigirBigDecimalPadrao(BigDecimal valor) {
        Objects.requireNonNull(valor, "O valor decimal não pode ser nulo.");
        if (valor.getClass() != BigDecimal.class) {
            throw new IllegalArgumentException(
                    "Subclasses customizadas de BigDecimal não são aceitas; forneça java.math.BigDecimal padrão.");
        }
    }

    /**
     * Valida o <b>retorno</b> de um callback do consumidor ({@link CalculoFinanceiro}, {@link MetodoArredondamento}):
     * nulo ou subclasse de {@link BigDecimal} falham com {@link IllegalArgumentException} de mensagem estática (D-17).
     */
    static BigDecimal exigirRetornoDecimalPadrao(BigDecimal retorno) {
        if (retorno == null) {
            throw new IllegalArgumentException("O valor devolvido pelo cálculo ou pela política não pode ser nulo.");
        }
        exigirBigDecimalPadrao(retorno);
        return retorno;
    }

    static BigDecimal parseDecimalCanonico(String texto) {
        BigDecimal parsed = parseDecimalSemLimitesEscala(texto);
        validarLimitesDecimal(parsed);
        return parsed;
    }

    static BigDecimal parseDecimalSemLimitesEscala(String texto) {
        Objects.requireNonNull(texto, "O texto decimal não pode ser nulo.");
        if (texto.isEmpty() || texto.length() > TAMANHO_MAXIMO_STRING) {
            throw new IllegalArgumentException("Representação textual monetária inválida.");
        }
        int inicio = 0;
        char primeiro = texto.charAt(0);
        if (primeiro == '+' || primeiro == '-') {
            inicio = 1;
            if (texto.length() == 1) {
                throw new IllegalArgumentException("Representação textual monetária inválida.");
            }
        }
        int indicePonto = -1;
        int digitosAntes = 0;
        int digitosDepois = 0;
        for (int i = inicio; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == '.') {
                if (indicePonto >= 0) {
                    throw new IllegalArgumentException("Representação textual monetária inválida.");
                }
                indicePonto = i;
            } else if (c >= '0' && c <= '9') {
                if (indicePonto < 0) {
                    digitosAntes++;
                } else {
                    digitosDepois++;
                }
            } else {
                throw new IllegalArgumentException("Representação textual monetária inválida.");
            }
        }
        if (digitosAntes == 0 || (indicePonto >= 0 && digitosDepois == 0)) {
            throw new IllegalArgumentException("Representação textual monetária inválida.");
        }
        return new BigDecimal(texto);
    }

    static void validarLimitesDecimal(BigDecimal valor) {
        exigirBigDecimalPadrao(valor);
        if (valor.scale() < ESCALA_MINIMA
                || valor.scale() > ESCALA_MAXIMA
                || valor.unscaledValue().bitLength() > 130
                || valor.precision() > LimitesMonetarios.PRECISAO_MAXIMA) {
            throw new IllegalArgumentException(
                    "O valor decimal excede os limites suportados de precisão (38) ou escala (-18..38).");
        }
    }

    static void validarLimitesIntermediariosArredondamento(BigDecimal valor) {
        exigirBigDecimalPadrao(valor);
        if (valor.scale() < ESCALA_INTERMEDIARIA_MINIMA
                || valor.scale() > ESCALA_INTERMEDIARIA_MAXIMA
                || valor.unscaledValue().bitLength() > 600
                || valor.precision() > PRECISAO_INTERMEDIARIA_MAXIMA) {
            throw new IllegalArgumentException(
                    "O valor decimal excede os limites suportados de arredondamento.");
        }
    }

    static BigDecimal aplicarArredondamentoIntermediario(
            BigDecimal valorIntermediario, int casasDecimais, MetodoArredondamento arredondamento) {
        validarLimitesIntermediariosArredondamento(valorIntermediario);
        ValidacaoMoeda.validarCasasDecimais(casasDecimais);
        exigirArredondamento(arredondamento);

        return arredondarParaMoeda(valorIntermediario, casasDecimais, arredondamento);
    }

    /**
     * Único despacho de arredondamento para a escala da moeda: política padrão por {@link RoundingMode} ou
     * política customizada validada contra os vizinhos {@code FLOOR} e {@code CEILING}.
     */
    static BigDecimal arredondarParaMoeda(BigDecimal exato, int casasDecimais, MetodoArredondamento arredondamento) {
        RoundingMode modo = modoPadrao(arredondamento);
        if (modo == null) {
            return aplicarPoliticaCustomizadaValidandoVizinhos(exato, casasDecimais, arredondamento);
        }
        BigDecimal res = exato.setScale(casasDecimais, modo);
        validarResultadoMonetario(res);
        return normalizarZero(res, casasDecimais);
    }

    /** Modo JDK da política padrão da biblioteca, ou {@code null} para política customizada. */
    static RoundingMode modoPadrao(MetodoArredondamento arredondamento) {
        return arredondamento instanceof ModoArredondamentoPadrao
                ? ((ModoArredondamentoPadrao) arredondamento).roundingMode()
                : null;
    }

    static BigDecimal multiplicarPorFatorValidado(
            BigDecimal valor, BigDecimal fatorCanonico, int casasDecimais, MetodoArredondamento arredondamento) {
        exigirArredondamento(arredondamento);
        return arredondarParaMoeda(valor.multiply(fatorCanonico), casasDecimais, arredondamento);
    }

    static BigDecimal normalizarDecimalPlano(BigDecimal valor) {
        if (valor.signum() == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal stripped = valor.stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0, RoundingMode.UNNECESSARY) : stripped;
    }

    static BigDecimal[] reconciliarFaixas(
            BigDecimal totalEscalado,
            int casasDecimais,
            BigDecimal[] valoresExatosNaoNegativos,
            CriterioResiduo criterio) {
        exigirCriterio(criterio);
        int k = valoresExatosNaoNegativos.length;
        BigInteger[] cotas = new BigInteger[k];
        BigDecimal[] fracoes = new BigDecimal[k];
        int escalaMax = 0;
        BigInteger somaCotas = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigDecimal emUnidadesMinimas = valoresExatosNaoNegativos[i].movePointRight(casasDecimais);
            BigDecimal parteInteira = emUnidadesMinimas.setScale(0, RoundingMode.DOWN);
            BigDecimal fracao = emUnidadesMinimas.subtract(parteInteira);
            cotas[i] = parteInteira.unscaledValue();
            fracoes[i] = fracao;
            somaCotas = somaCotas.add(cotas[i]);
            if (fracao.scale() > escalaMax) {
                escalaMax = fracao.scale();
            }
        }

        BigInteger[] restos = new BigInteger[k];
        for (int i = 0; i < k; i++) {
            restos[i] = fracoes[i].setScale(escalaMax, RoundingMode.UNNECESSARY).unscaledValue();
        }

        int faltantes = totalEscalado.unscaledValue().subtract(somaCotas).intValueExact();
        distribuirResiduo(cotas, restos, faltantes, criterio);

        BigDecimal[] resultado = new BigDecimal[k];
        for (int i = 0; i < k; i++) {
            resultado[i] = normalizarZero(new BigDecimal(cotas[i], casasDecimais), casasDecimais);
        }
        return resultado;
    }

    /** Texto dos atalhos de {@link LeitorMonetario}, validado antes de invocar o leitor do consumidor. */
    static void exigirTexto(String texto) {
        Objects.requireNonNull(texto, "O texto monetário não pode ser nulo.");
    }

    static void exigirMoeda(Moeda moeda) {
        Objects.requireNonNull(moeda, "A moeda não pode ser nula.");
    }

    static void exigirCriterio(CriterioResiduo criterio) {
        Objects.requireNonNull(criterio, "O critério de resíduo não pode ser nulo.");
    }

    /** Aplica a regra de quantidade de itens e, depois dela, o teto absoluto (invariante de memória). */
    static void exigirQuantidadeDeItens(int quantidade, RegraDominio<Integer> regra) {
        Objects.requireNonNull(regra, "A regra de quantidade de itens não pode ser nula.");
        AplicacaoRegra.exigir(regra, quantidade, "A regra de quantidade de itens devolveu um resultado nulo.");
        if (quantidade < 1) {
            throw new IllegalArgumentException("A quantidade de itens deve ser positiva.");
        }
        if (quantidade > LimitesMonetarios.TETO_ABSOLUTO_ITENS) {
            throw new IllegalArgumentException("A quantidade de itens excede o teto absoluto permitido.");
        }
    }

    /**
     * Pergunta ao critério quais dos {@code restos} (já só os elegíveis) recebem uma unidade: entrega cópia
     * defensiva, copia o retorno e o valida (tamanho, faixa e repetição) com mensagem estática.
     */
    static int[] escolherResiduo(CriterioResiduo criterio, BigInteger[] restos, int unidades) {
        int[] devolvido = criterio.escolher(restos.clone(), unidades);
        if (devolvido == null) {
            throw escolhaInvalida();
        }
        int[] escolha = devolvido.clone();
        if (escolha.length != unidades) {
            throw escolhaInvalida();
        }
        boolean[] vistos = new boolean[restos.length];
        for (int indice : escolha) {
            if (indice < 0 || indice >= restos.length || vistos[indice]) {
                throw escolhaInvalida();
            }
            vistos[indice] = true;
        }
        return escolha;
    }

    private static IllegalArgumentException escolhaInvalida() {
        return new IllegalArgumentException("O critério de resíduo devolveu uma escolha inválida.");
    }

    /** Credita uma unidade aos itens escolhidos pelo critério entre os de resto fracionário positivo. */
    private static void distribuirResiduo(
            BigInteger[] cotas, BigInteger[] restos, int faltantes, CriterioResiduo criterio) {
        if (faltantes <= 0) {
            return;
        }
        int[] indiceDoElegivel = new int[cotas.length];
        BigInteger[] elegiveis = new BigInteger[cotas.length];
        int quantidade = 0;
        for (int i = 0; i < cotas.length; i++) {
            if (restos[i].signum() > 0) {
                indiceDoElegivel[quantidade] = i;
                elegiveis[quantidade++] = restos[i];
            }
        }
        int[] escolha = escolherResiduo(criterio, Arrays.copyOf(elegiveis, quantidade), faltantes);
        for (int escolhido : escolha) {
            int item = indiceDoElegivel[escolhido];
            cotas[item] = cotas[item].add(BigInteger.ONE);
        }
    }

    static void validarResultadoMonetario(BigDecimal valor) {
        if (valor.precision() > LimitesMonetarios.PRECISAO_MAXIMA) {
            throw new IllegalArgumentException("O resultado monetário excede a precisão máxima suportada (38 dígitos).");
        }
    }

    static BigDecimal normalizarZero(BigDecimal escalado, int casasDecimais) {
        if (escalado.signum() == 0) {
            return BigDecimal.ZERO.setScale(casasDecimais, RoundingMode.UNNECESSARY);
        }
        return escalado;
    }

    static BigDecimal aplicarArredondamentoSeguro(
            BigDecimal valor, int casasDecimais, MetodoArredondamento arredondamento) {
        validarLimitesDecimal(valor);
        ValidacaoMoeda.validarCasasDecimais(casasDecimais);
        exigirArredondamento(arredondamento);

        return arredondarParaMoeda(valor, casasDecimais, arredondamento);
    }

    static BigDecimal aplicarPoliticaCustomizadaValidandoVizinhos(
            BigDecimal valorIntermediario, int casasDecimais, MetodoArredondamento customizado) {
        BigDecimal floor = normalizarZero(valorIntermediario.setScale(casasDecimais, RoundingMode.FLOOR), casasDecimais);
        BigDecimal ceiling =
                normalizarZero(valorIntermediario.setScale(casasDecimais, RoundingMode.CEILING), casasDecimais);

        BigDecimal candidato = exigirRetornoDecimalPadrao(customizado.arredondar(valorIntermediario, casasDecimais));
        if (candidato.scale() != casasDecimais) {
            throw new IllegalArgumentException(
                    "A política de arredondamento customizada deve retornar valor na escala da moeda.");
        }
        BigDecimal normalizado = normalizarZero(candidato, casasDecimais);
        if (!floor.equals(normalizado) && !ceiling.equals(normalizado)) {
            throw new IllegalArgumentException(
                    "A política de arredondamento customizada deve retornar um dos vizinhos imediatos (FLOOR ou CEILING).");
        }
        validarResultadoMonetario(normalizado);
        return normalizado;
    }

    static BigDecimal escalarExato(BigDecimal valor, int casasDecimais) {
        validarLimitesDecimal(valor);
        ValidacaoMoeda.validarCasasDecimais(casasDecimais);
        if (valor.scale() > casasDecimais) {
            throw new IllegalArgumentException(
                    "A entrada possui mais casas decimais que o permitido pela moeda no modo exato.");
        }
        BigDecimal escalado = valor.setScale(casasDecimais, RoundingMode.UNNECESSARY);
        validarResultadoMonetario(escalado);
        return normalizarZero(escalado, casasDecimais);
    }

    static BigDecimal deInteiroEscalado(long unidadesPrincipais, int casasDecimais) {
        ValidacaoMoeda.validarCasasDecimais(casasDecimais);
        BigDecimal res = BigDecimal.valueOf(unidadesPrincipais).setScale(casasDecimais, RoundingMode.UNNECESSARY);
        validarResultadoMonetario(res);
        return normalizarZero(res, casasDecimais);
    }

    static BigDecimal deUnidadesMinimasEscalado(long unidadesMinimas, int casasDecimais) {
        ValidacaoMoeda.validarCasasDecimais(casasDecimais);
        BigDecimal res = BigDecimal.valueOf(unidadesMinimas, casasDecimais);
        validarResultadoMonetario(res);
        return normalizarZero(res, casasDecimais);
    }

    static BigDecimal somarEscalado(BigDecimal a, BigDecimal b, int casasDecimais) {
        BigDecimal soma = a.add(b);
        validarResultadoMonetario(soma);
        return normalizarZero(soma, casasDecimais);
    }

    static BigDecimal subtrairEscalado(BigDecimal a, BigDecimal b, int casasDecimais) {
        BigDecimal dif = a.subtract(b);
        validarResultadoMonetario(dif);
        return normalizarZero(dif, casasDecimais);
    }

    static BigDecimal multiplicarPorLong(BigDecimal valor, long fator, int casasDecimais) {
        BigDecimal prod = valor.multiply(BigDecimal.valueOf(fator)).setScale(casasDecimais, RoundingMode.UNNECESSARY);
        validarResultadoMonetario(prod);
        return normalizarZero(prod, casasDecimais);
    }

    static BigDecimal multiplicarPorDecimal(
            BigDecimal valor, BigDecimal fator, int casasDecimais, MetodoArredondamento arredondamento) {
        validarLimitesDecimal(fator);
        exigirArredondamento(arredondamento);
        return arredondarParaMoeda(valor.multiply(fator), casasDecimais, arredondamento);
    }

    static BigDecimal dividirPorLong(
            BigDecimal valor, long divisor, int casasDecimais, MetodoArredondamento arredondamento) {
        if (divisor == 0L) {
            throw new IllegalArgumentException("O divisor não pode ser zero.");
        }
        return dividirExato(valor, BigDecimal.valueOf(divisor), casasDecimais, arredondamento);
    }

    static BigDecimal dividirExato(
            BigDecimal numerador, BigDecimal denominador, int casasDestino, MetodoArredondamento arredondamento) {
        exigirArredondamento(arredondamento);
        if (denominador.signum() == 0) {
            throw new IllegalArgumentException("O divisor não pode ser zero.");
        }
        RoundingMode modo = modoPadrao(arredondamento);
        if (modo != null) {
            BigDecimal quociente = numerador.divide(denominador, casasDestino, modo);
            validarResultadoMonetario(quociente);
            return normalizarZero(quociente, casasDestino);
        }

        BigDecimal intermediario;
        try {
            intermediario = numerador.divide(denominador, MathContext.UNLIMITED);
        } catch (ArithmeticException ex) {
            intermediario = aproximarDivisaoNaoTerminante(numerador, denominador, casasDestino);
        }
        return aplicarPoliticaCustomizadaValidandoVizinhos(intermediario, casasDestino, arredondamento);
    }

    private static BigDecimal aproximarDivisaoNaoTerminante(
            BigDecimal numerador, BigDecimal denominador, int casasDestino) {
        BigDecimal escaladoAlvo = numerador.movePointRight(casasDestino);
        int escalaComum = Math.max(0, Math.max(escaladoAlvo.scale(), denominador.scale()));
        BigInteger numInt = escaladoAlvo.setScale(escalaComum, RoundingMode.UNNECESSARY).unscaledValue();
        BigInteger denInt = denominador.setScale(escalaComum, RoundingMode.UNNECESSARY).unscaledValue();

        BigInteger quociente = numInt.multiply(DEZ_ELEVADO_34).divide(denInt);
        long sinal = ((numInt.signum() > 0) == (denInt.signum() > 0)) ? 1L : -1L;
        BigInteger comSticky = quociente.multiply(BigInteger.TEN).add(BigInteger.valueOf(sinal));
        return new BigDecimal(comSticky, casasDestino + CASAS_EXPANSAO_DIVISAO_CUSTOM + 1);
    }

    static BigDecimal[] ratearEscalado(
            BigDecimal valor,
            int casasDecimais,
            int parcelas,
            CriterioResiduo criterio,
            RegraDominio<Integer> regraParcelas) {
        exigirCriterio(criterio);
        exigirQuantidadeDeItens(parcelas, regraParcelas);
        BigInteger total = valor.unscaledValue();
        BigInteger[] qr = total.divideAndRemainder(BigInteger.valueOf(parcelas));
        BigInteger quociente = qr[0];
        BigInteger ajuste = BigInteger.valueOf(total.signum());

        boolean[] recebeResiduo = new boolean[parcelas];
        int unidades = qr[1].abs().intValue();
        if (unidades > 0) {
            BigInteger[] restos = new BigInteger[parcelas];
            Arrays.fill(restos, qr[1].abs());
            for (int escolhido : escolherResiduo(criterio, restos, unidades)) {
                recebeResiduo[escolhido] = true;
            }
        }
        BigDecimal[] resultado = new BigDecimal[parcelas];
        for (int i = 0; i < parcelas; i++) {
            BigInteger cota = recebeResiduo[i] ? quociente.add(ajuste) : quociente;
            resultado[i] = normalizarZero(new BigDecimal(cota, casasDecimais), casasDecimais);
        }
        return resultado;
    }

    static BigDecimal[] alocarHamiltonEscalado(
            BigDecimal valor,
            int casasDecimais,
            List<BigDecimal> pesos,
            CriterioResiduo criterio,
            RegraDominio<Integer> regraPesos) {
        exigirCriterio(criterio);
        Objects.requireNonNull(pesos, "A lista de pesos não pode ser nula.");
        int tamanho = pesos.size();
        exigirQuantidadeDeItens(tamanho, regraPesos);
        Object[] bruto = pesos.toArray();
        if (bruto.length != tamanho) {
            throw new IllegalArgumentException("A lista de pesos foi alterada durante a alocação.");
        }
        int k = bruto.length;
        BigDecimal[] copiaPesos = new BigDecimal[k];
        int escalaMax = 0;
        for (int i = 0; i < k; i++) {
            Object item = Objects.requireNonNull(bruto[i], "O peso de alocação não pode ser nulo.");
            if (!(item instanceof BigDecimal)) {
                throw new IllegalArgumentException("O peso de alocação deve ser um BigDecimal.");
            }
            BigDecimal p = (BigDecimal) item;
            validarLimitesDecimal(p);
            if (p.signum() < 0) {
                throw new IllegalArgumentException("Os pesos de alocação não podem ser negativos.");
            }
            copiaPesos[i] = p;
            if (p.scale() > escalaMax) {
                escalaMax = p.scale();
            }
        }

        BigInteger[] pesosInt = new BigInteger[k];
        BigInteger somaPesos = BigInteger.ZERO;
        for (int i = 0; i < k; i++) {
            pesosInt[i] = copiaPesos[i].setScale(escalaMax, RoundingMode.UNNECESSARY).unscaledValue();
            somaPesos = somaPesos.add(pesosInt[i]);
        }
        if (somaPesos.signum() <= 0) {
            throw new IllegalArgumentException("A soma dos pesos de alocação deve ser estritamente positiva.");
        }

        int sinal = valor.signum();
        BigDecimal[] resultado = new BigDecimal[k];
        if (sinal == 0) {
            BigDecimal zero = BigDecimal.ZERO.setScale(casasDecimais, RoundingMode.UNNECESSARY);
            Arrays.fill(resultado, zero);
            return resultado;
        }

        BigInteger totalAbs = valor.unscaledValue().abs();
        BigInteger[] cotas = new BigInteger[k];
        BigInteger[] restos = new BigInteger[k];
        BigInteger somaCotas = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger[] qr = totalAbs.multiply(pesosInt[i]).divideAndRemainder(somaPesos);
            cotas[i] = qr[0];
            restos[i] = qr[1];
            somaCotas = somaCotas.add(qr[0]);
        }

        int faltantes = totalAbs.subtract(somaCotas).intValueExact();
        distribuirResiduo(cotas, restos, faltantes, criterio);

        for (int i = 0; i < k; i++) {
            BigInteger cotaComSinal = sinal < 0 ? cotas[i].negate() : cotas[i];
            resultado[i] = normalizarZero(new BigDecimal(cotaComSinal, casasDecimais), casasDecimais);
        }
        return resultado;
    }
}
