package data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.ColaboradorExterno;
import model.EntidadAgencia;
import model.GuiaTuristico;
import model.Registrable;
import model.Vehiculo;

/** Administra una colección polimórfica de entidades de la agencia. */
public class GestorEntidades {
    private final ArrayList<Registrable> entidades = new ArrayList<>();

    public void agregar(Registrable entidad) {
        if (entidad == null) {
            throw new IllegalArgumentException("La entidad no puede ser nula.");
        }
        entidades.add(entidad);
    }

    public List<Registrable> listar() {
        return Collections.unmodifiableList(entidades);
    }

    /** Usa instanceof para añadir información específica a cada subtipo. */
    public String generarResumen() {
        if (entidades.isEmpty()) {
            return "Aún no hay entidades registradas.";
        }
        StringBuilder resumen = new StringBuilder("ENTIDADES REGISTRADAS\n\n");
        for (Registrable entidad : entidades) {
            resumen.append(entidad.mostrarResumen());
            if (entidad instanceof GuiaTuristico guia) {
                resumen.append("\n  Tipo de registro: personal de terreno; idioma ")
                        .append(guia.getIdioma());
            } else if (entidad instanceof Vehiculo vehiculo) {
                resumen.append("\n  Tipo de registro: transporte; capacidad ")
                        .append(vehiculo.getCapacidad()).append(" pasajeros");
            } else if (entidad instanceof ColaboradorExterno colaborador) {
                resumen.append("\n  Tipo de registro: proveedor; servicio ")
                        .append(colaborador.getServicio());
            } else if (entidad instanceof EntidadAgencia) {
                resumen.append("\n  Tipo de registro: entidad de la agencia");
            }
            resumen.append("\n\n");
        }
        resumen.append("Total: ").append(entidades.size());
        return resumen.toString();
    }
}
