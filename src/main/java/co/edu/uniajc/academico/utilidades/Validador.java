package co.edu.uniajc.academico.utilidades;

import co.edu.uniajc.academico.excepcion.ExcepcionServicio;

/** Validaciones y conversiones de texto reutilizables por servicios y controladores. */
public final class Validador {
    private static final String PATRON_CORREO = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private Validador() { }

    public static void requerido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ExcepcionServicio("El campo \"" + campo + "\" es obligatorio.");
        }
    }

    public static void email(String valor) {
        requerido(valor, "email");
        if (!valor.matches(PATRON_CORREO)) {
            throw new ExcepcionServicio("El email no tiene un formato válido.");
        }
    }

    public static void patron(String valor, String regex, String mensaje) {
        if (valor == null || !valor.matches(regex)) throw new ExcepcionServicio(mensaje);
    }

    public static int entero(String valor, String campo) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (RuntimeException e) {
            throw new ExcepcionServicio("El campo \"" + campo + "\" debe ser un número entero.");
        }
    }

    /** Devuelve null si el texto está vacío; acepta coma o punto decimal. */
    public static Double decimalOpcional(String valor, String campo) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return Double.parseDouble(valor.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ExcepcionServicio("El campo \"" + campo + "\" debe ser un número.");
        }
    }
}
