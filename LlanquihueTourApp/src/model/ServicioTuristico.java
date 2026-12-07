package model;

public class ServicioTuristico {
    private final String nombre;
    private final double duracionHoras;

    public ServicioTuristico(String nombre, double duracionHoras) {
        this.nombre = nombre;
        this.duracionHoras = duracionHoras;
    }

    public String getNombre() {
        return nombre;
    }

    public double getDuracionHoras() {
        return duracionHoras;
    }

    /** Muestra la información común del servicio turístico. */
    public void mostrarInformacion() {
        System.out.println(toString());
    }

    @Override
    public String toString() {
        return nombre + " | Duración: " + duracionHoras + " h";
    }
}
