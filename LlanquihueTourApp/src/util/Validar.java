package util;

/** Reglas compartidas por la consola y la importación de archivos. */
public final class Validar {
    private Validar() {}

    public static String texto(String valor) {
        if (valor == null || valor.isBlank() || valor.matches("(?s).*[|\\r\\n].*"))
            throw new IllegalArgumentException("Ingrese texto sin barras verticales ni saltos de línea.");
        return valor.strip();
    }

    public static int positivo(int valor) {
        if (valor < 1) throw new IllegalArgumentException("El valor debe ser positivo.");
        return valor;
    }

    @Override public String toString() { return "Validador"; }
}
