package br.com.genuinovictor.bolsistas.comum;

/** Validação e mascaramento de CPF. */
public final class Cpf {

    private Cpf() {
    }

    /** Remove pontuação: "529.982.247-25" vira "52998224725". */
    public static String normalizar(String cpf) {
        return cpf == null ? null : cpf.replaceAll("\\D", "");
    }

    /** Verifica tamanho e os dois dígitos verificadores. */
    public static boolean valido(String cpf) {
        String d = normalizar(cpf);
        if (d == null || d.length() != 11 || d.chars().distinct().count() == 1) {
            return false;
        }
        return digito(d, 9) == d.charAt(9) - '0' && digito(d, 10) == d.charAt(10) - '0';
    }

    private static int digito(String d, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (d.charAt(i) - '0') * (tamanho + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    /** Exibe só os dígitos do meio, seguindo a orientação da LGPD: ***.982.247-** */
    public static String mascarar(String cpf) {
        String d = normalizar(cpf);
        if (d == null || d.length() != 11) {
            return "***";
        }
        return "***." + d.substring(3, 6) + "." + d.substring(6, 9) + "-**";
    }
}
