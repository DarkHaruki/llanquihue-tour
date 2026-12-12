package ui;

import data.GestorEntidades;
import java.util.Locale;
import javax.swing.JOptionPane;
import model.ColaboradorExterno;
import model.GuiaTuristico;
import model.Vehiculo;

/** Menú gráfico para ingresar y consultar entidades de Llanquihue Tour. */
public class EntidadesMain {
    private final GestorEntidades gestor = new GestorEntidades();

    public static void main(String[] args) {
        EntidadesMain aplicacion = new EntidadesMain();
        aplicacion.iniciar();
    }

    private void iniciar() {
        while (true) {
            String opcion = JOptionPane.showInputDialog(null,
                    "LLANQUIHUE TOUR\n\n"
                            + "1. Registrar guía turístico\n"
                            + "2. Registrar vehículo\n"
                            + "3. Registrar colaborador externo\n"
                            + "4. Ver entidades registradas\n"
                            + "0. Salir",
                    "Gestión de entidades", JOptionPane.QUESTION_MESSAGE);
            if (opcion == null || opcion.trim().equals("0")) {
                return;
            }
            try {
                switch (opcion.trim()) {
                    case "1" -> registrarGuia();
                    case "2" -> registrarVehiculo();
                    case "3" -> registrarColaborador();
                    case "4" -> mostrarEntidades();
                    default -> informar("Selecciona una opción entre 0 y 4.", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException error) {
                informar("La capacidad debe ser un número entero.", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException error) {
                informar(error.getMessage(), JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void registrarGuia() {
        String nombre = solicitar("Nombre del guía:");
        if (nombre == null) return;
        String identificador = solicitar("Identificador del guía:");
        if (identificador == null) return;
        String idioma = solicitar("Idioma que habla:");
        if (idioma == null) return;
        GuiaTuristico guia = new GuiaTuristico(nombre, identificador, idioma);
        gestor.agregar(guia);
        informar("Registro agregado:\n" + guia.mostrarResumen(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void registrarVehiculo() {
        String nombre = solicitar("Nombre o modelo del vehículo:");
        if (nombre == null) return;
        String identificador = solicitar("Identificador interno:");
        if (identificador == null) return;
        String patente = solicitar("Patente:");
        if (patente == null) return;
        String textoCapacidad = solicitar("Capacidad de pasajeros:");
        if (textoCapacidad == null) return;
        int capacidad = Integer.parseInt(textoCapacidad.trim());
        Vehiculo vehiculo = new Vehiculo(nombre, identificador, patente, capacidad);
        gestor.agregar(vehiculo);
        informar("Registro agregado:\n" + vehiculo.mostrarResumen(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void registrarColaborador() {
        String nombre = solicitar("Nombre del colaborador:");
        if (nombre == null) return;
        String identificador = solicitar("Identificador del colaborador:");
        if (identificador == null) return;
        String servicio = solicitar("Servicio que presta:");
        if (servicio == null) return;
        ColaboradorExterno colaborador = new ColaboradorExterno(nombre, identificador, servicio);
        gestor.agregar(colaborador);
        informar("Registro agregado:\n" + colaborador.mostrarResumen(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarEntidades() {
        informar(gestor.generarResumen(), JOptionPane.INFORMATION_MESSAGE);
        System.out.println(gestor.generarResumen());
    }

    private static String solicitar(String mensaje) {
        String dato = JOptionPane.showInputDialog(null, mensaje, "Nuevo registro", JOptionPane.QUESTION_MESSAGE);
        if (dato == null) return null;
        return dato.trim();
    }

    private static void informar(String mensaje, int tipo) {
        JOptionPane.showMessageDialog(null, mensaje, "Llanquihue Tour", tipo);
    }
}
