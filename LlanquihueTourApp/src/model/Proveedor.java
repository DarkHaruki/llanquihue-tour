package model;

/** Una salida puede contratar transporte o alojamiento. */
public abstract class Proveedor extends Ficha {
    protected Proveedor(Rut rut, String nombre, String correo, String telefono, Direccion direccion) {
        super(rut, nombre, correo, telefono, direccion);
    }
    public ColaboradorExterno perfil() {
        return new ColaboradorExterno(getNombre(), getRut().valor(), rol() + " - " + detalle());
    }

    @Override public String toString() { return "Proveedor de " + super.toString(); }
}
