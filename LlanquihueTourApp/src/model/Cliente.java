package model;

/** Titular de una o más reservas. */
public final class Cliente extends Ficha {
    public Cliente(Rut rut, String nombre, String correo, String telefono, Direccion direccion) {
        super(rut, nombre, correo, telefono, direccion);
    }
    @Override public String rol() { return "Cliente"; }
    @Override public String detalle() { return ""; }
    @Override public String toString() { return super.toString(); }
}
