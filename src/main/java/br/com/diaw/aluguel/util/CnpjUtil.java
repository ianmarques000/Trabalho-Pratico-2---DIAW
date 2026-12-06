package br.com.diaw.aluguel.util;

public final class CnpjUtil {

    private static final int[] PESOS_12 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_13 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private CnpjUtil() { }

    public static String somenteDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    public static boolean valido(String valor) {
        String cnpj = somenteDigitos(valor);
        if (cnpj.length() != 14 || cnpj.chars().distinct().count() == 1) {
            return false;
        }
        return digito(cnpj, PESOS_12) == Character.getNumericValue(cnpj.charAt(12))
            && digito(cnpj, PESOS_13) == Character.getNumericValue(cnpj.charAt(13));
    }

    private static int digito(String cnpj, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += Character.getNumericValue(cnpj.charAt(i)) * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    public static String formatar(String valor) {
        String c = somenteDigitos(valor);
        if (c.length() != 14) {
            return valor == null ? "" : valor;
        }
        return c.substring(0, 2) + "." + c.substring(2, 5) + "." + c.substring(5, 8)
            + "/" + c.substring(8, 12) + "-" + c.substring(12);
    }
}
