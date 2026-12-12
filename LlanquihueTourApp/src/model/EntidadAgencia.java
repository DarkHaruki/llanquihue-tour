package model;

/** Datos comunes de los recursos y colaboradores registrados por la agencia. */
public abstract class EntidadAgencia implements Registrable {
    private final String nombre;
    private final String identificador;

    protected EntidadAgencia(String nombre, String identificador) {
        this.nombre = requerido(nombre, "nombre");
        this.identificador = requerido(identificador, "identificador");
    }

    public String getNombre() { return nombre; }
    public String getIdentificador() { return identificador; }

    protected static String requerido(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }
}
