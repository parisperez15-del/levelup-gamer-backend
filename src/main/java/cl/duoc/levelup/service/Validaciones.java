package cl.duoc.levelup.service;

import java.util.List;

public final class Validaciones {

    public static final List<String> DOMINIOS_PERMITIDOS = List.of("duoc.cl", "profesor.duoc.cl", "gmail.com");

    private Validaciones() {}

    public static String limpiarRun(String run) {
        return run == null ? "" : run.replaceAll("[^0-9kK]", "").toUpperCase();
    }

    public static boolean runValido(String run) {
        String limpio = limpiarRun(run);
        if (limpio.length() < 7 || limpio.length() > 9) return false;
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        if (!cuerpo.matches("\\d+")) return false;
        int suma = 0, multiplo = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += multiplo * (cuerpo.charAt(i) - '0');
            multiplo = multiplo < 7 ? multiplo + 1 : 2;
        }
        int resto = 11 - (suma % 11);
        char esperado = resto == 11 ? '0' : resto == 10 ? 'K' : (char) ('0' + resto);
        return dv == esperado;
    }

    public static boolean correoPermitido(String correo) {
        if (correo == null || !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) return false;
        String dominio = correo.substring(correo.indexOf('@') + 1).toLowerCase();
        return DOMINIOS_PERMITIDOS.contains(dominio);
    }

    public static boolean contrasenaValida(String c) {
        return c != null && c.length() >= 4 && c.length() <= 10;
    }
}
