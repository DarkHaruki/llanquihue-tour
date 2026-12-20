package model;

import util.Validar;

/** Guía con información específica de su función en la agencia. */
public final class GuiaAsignado extends Ficha {

    private final String idioma;

    public GuiaTuristico perfil() {
        return new GuiaTuristico(getNombre(), getRut().valor(), idioma);
    }

    public GuiaAsignado(Rut rut, String nombre, String correo, String telefono, Direccion direccion, String idioma) {
        super(rut, nombre, correo, telefono, direccion);
        this.idioma = Validar.texto(idioma);
    }

    @Override public String rol() { return "Guía"; }
    @Override public String detalle() { return idioma; }
    @Override public String toString() { return super.toString() + " | " + idioma; }
}
