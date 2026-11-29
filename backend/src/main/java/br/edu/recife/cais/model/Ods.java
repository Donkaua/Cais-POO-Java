package br.edu.recife.cais.model;

import java.util.Locale;

/** Normaliza os 17 Objetivos de Desenvolvimento Sustentavel. */
public final class Ods {
    private Ods() {}
    public static String normalizar(String valor) {
        if (valor == null) throw new IllegalArgumentException("ODS obrigatoria.");
        String texto = valor.trim().toUpperCase(Locale.ROOT);
        if (!texto.matches("(?:ODS[- ]?)?0?(?:[1-9]|1[0-7])")) {
            throw new IllegalArgumentException("Informe uma ODS de 1 a 17.");
        }
        int numero = Integer.parseInt(texto.replaceAll("[^0-9]", ""));
        return String.format(Locale.ROOT, "ODS-%02d", numero);
    }
}
