package model;

/** Colaborador externo que presta servicios a la agencia. */
public class ColaboradorExterno extends EntidadAgencia {
    private final String servicio;

    public ColaboradorExterno(String nombre, String identificador, String servicio) {
        super(nombre, identificador);
        this.servicio = requerido(servicio, "servicio");
    }

    public String getServicio() { return servicio; }

    @Override
    public String mostrarResumen() {
        return "Colaborador externo: " + getNombre() + " (ID: " + getIdentificador()
                + "), servicio: " + servicio + ".";
    }
}
