package model;

/** Guía turístico que colabora con Llanquihue Tour. */
public class GuiaTuristico extends EntidadAgencia {
    private final String idioma;

    public GuiaTuristico(String nombre, String identificador, String idioma) {
        super(nombre, identificador);
        this.idioma = requerido(idioma, "idioma");
    }

    public String getIdioma() { return idioma; }

    @Override
    public String mostrarResumen() {
        return "Guía turístico: " + getNombre() + " (ID: " + getIdentificador()
                + "), idioma: " + idioma + ".";
    }
}
