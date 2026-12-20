package model;

/** Contrato común para las entidades administradas por la agencia. */
public interface Registrable {
    String mostrarResumen();

    default String clave() { return mostrarResumen(); }

    default void registrar(java.util.Map<String, Registrable> indice) {
        if (indice.putIfAbsent(clave(), this) != null)
            throw new IllegalArgumentException("Registro duplicado: " + clave());
    }

    default String mostrarDatos() { return mostrarResumen(); }
}
