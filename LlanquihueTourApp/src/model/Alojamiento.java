package model;

import util.Validar;

/** Alojamiento con información específica de su función en la agencia. */
public final class Alojamiento extends Proveedor {
    private final String establecimiento;

    public Alojamiento(Rut rut, String nombre, String correo, String telefono, Direccion direccion, String establecimiento) {
        super(rut, nombre, correo, telefono, direccion);
        this.establecimiento = Validar.texto(establecimiento);
    }

    @Override public String rol() { return "Alojamiento"; }
    @Override public String detalle() { return establecimiento; }
    @Override public String toString() { return super.toString() + " | " + establecimiento; }
}
