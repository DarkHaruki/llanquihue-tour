package model;

import java.time.LocalDateTime;
import java.util.Objects;
import util.Validar;

/** Cada código identifica una salida con su propia capacidad. */
public record Salida(String codigo, String nombre, LocalDateTime salida, String actividades,
                   GuiaAsignado guia, Proveedor proveedor, int precio, int capacidad) implements Registrable {
    public Salida {
        codigo = Validar.texto(codigo).toUpperCase(java.util.Locale.ROOT);
        nombre = Validar.texto(nombre);
        actividades = Validar.texto(actividades);
        Objects.requireNonNull(salida);
        Objects.requireNonNull(guia);
        Objects.requireNonNull(proveedor);
        Validar.positivo(precio);
        Validar.positivo(capacidad);
    }

    @Override public String mostrarResumen() { return toString(); }
    @Override public String clave() { return "T:" + codigo; }
    @Override public String toString() {
        return codigo + " | " + nombre + " | " + salida.toString().replace('T', ' ')
            + " | $" + precio + " CLP por persona | Capacidad: " + capacidad
            + "\n  Itinerario: " + actividades + "\n  Guía: " + guia.getNombre()
            + " | " + proveedor.rol() + ": " + proveedor.getNombre();
    }
}
