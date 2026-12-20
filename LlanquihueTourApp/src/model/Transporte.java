package model;

import util.Validar;

/** Transporte con información específica de su función en la agencia. */
public final class Transporte extends Proveedor {
    private final String vehiculo;

    public Transporte(Rut rut, String nombre, String correo, String telefono, Direccion direccion, String vehiculo) {
        super(rut, nombre, correo, telefono, direccion);
        this.vehiculo = Validar.texto(vehiculo);
    }

    @Override public String rol() { return "Transporte"; }
    @Override public String detalle() { return vehiculo; }
    @Override public String toString() { return super.toString() + " | " + vehiculo; }
}
