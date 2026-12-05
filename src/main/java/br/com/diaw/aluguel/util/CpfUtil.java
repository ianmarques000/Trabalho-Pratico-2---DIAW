package br.com.diaw.aluguel.util;

public final class CpfUtil {

    private CpfUtil() { }

    public static String somenteDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    public static boolean valido(String valor) {
        String cpf = somenteDigitos(valor);
        if (cpf.length() != 11 || cpf.chars().distinct().count() == 1) {
            return false;
        }
        return digito(cpf.substring(0, 9)) == Character.getNumericValue(cpf.charAt(9))
            && digito(cpf.substring(0, 10)) == Character.getNumericValue(cpf.charAt(10));
    }

    private static int digito(String base) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += Character.getNumericValue(base.charAt(i)) * (base.length() + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    public static String formatar(String valor) {
        String c = somenteDigitos(valor);
        if (c.length() != 11) {
            return valor;
        }
        return c.substring(0, 3) + "." + c.substring(3, 6) + "." + c.substring(6, 9) + "-" + c.substring(9);
    }
}
