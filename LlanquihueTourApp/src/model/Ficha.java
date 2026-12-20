package model;

import java.util.Objects;

/** Amplía la persona de las primeras semanas con una identidad estable para reservas. */
public abstract class Ficha extends Persona implements Registrable {
    private final Rut rut;

    protected Ficha(Rut rut, String nombre, String correo, String telefono, Direccion direccion) {
        super(nombre, correo, telefono, direccion);
        this.rut = Objects.requireNonNull(rut);
    }

    public Rut getRut() { return rut; }
    public abstract String rol();
    public abstract String detalle();

    @Override public String clave() { return "P:" + rut; }
    @Override public String mostrarResumen() { return toString(); }
    @Override public String toString() { return rol() + " | " + rut + " | " + super.toString(); }
}
