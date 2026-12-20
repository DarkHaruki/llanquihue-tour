package model;

import java.util.Objects;
import util.Validar;

/** Conserva la tarifa pactada aunque después cambie el precio del salida. */
public record Reserva(int numero, Cliente cliente, String codigo, int plazas,
                      int tarifa, boolean activa) implements Registrable {
    public Reserva {
        Validar.positivo(numero);
        Objects.requireNonNull(cliente);
        codigo = Validar.texto(codigo);
        Validar.positivo(plazas);
        Validar.positivo(tarifa);
    }

    public long total() { return (long) plazas * tarifa; }
    @Override public String mostrarResumen() { return toString(); }
    @Override public String clave() { return "R:" + numero; }
    @Override public String toString() {
        return "#" + numero + " | " + cliente.getNombre() + " | " + codigo
            + " | Plazas: " + plazas + " | Total: $" + total() + " CLP | "
            + (activa ? "Confirmada" : "Anulada");
    }
}
