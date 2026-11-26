package br.com.oficina.domain;

public final class Textos {
    private Textos() {
    }

    public static boolean emBranco(String s) {
        return s == null || s.isBlank();
    }

    public static String aparadoOuNulo(String s) {
        return emBranco(s) ? null : s.trim();
    }
}
