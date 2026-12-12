package model;

/** Vehículo disponible para los recorridos de la agencia. */
public class Vehiculo extends EntidadAgencia {
    private final String patente;
    private final int capacidad;

    public Vehiculo(String nombre, String identificador, String patente, int capacidad) {
        super(nombre, identificador);
        this.patente = requerido(patente, "patente").toUpperCase();
        if (capacidad < 1) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero.");
        }
        this.capacidad = capacidad;
    }

    public String getPatente() { return patente; }
    public int getCapacidad() { return capacidad; }

    @Override
    public String mostrarResumen() {
        return "Vehículo: " + getNombre() + " (ID: " + getIdentificador()
                + "), patente: " + patente + ", capacidad: " + capacidad + " pasajeros.";
    }
}
