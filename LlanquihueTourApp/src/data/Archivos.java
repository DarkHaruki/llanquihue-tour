package data;

import model.*;
import service.Agencia;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Consumer;

/** Lee en orden de dependencia y señala el archivo y la fila de cualquier error. */
public final class Archivos {
    private final Path carpeta;
    public Archivos(Path carpeta) { this.carpeta = carpeta; }

    private void leer(String archivo, int columnas, Consumer<String[]> procesar) throws IOException {
        int fila = 0;
        for (String linea : Files.readAllLines(carpeta.resolve(archivo))) {
            fila++;
            if (linea.isBlank() || linea.startsWith("#")) continue;
            try {
                String[] campos = linea.split("[|]", -1);
                if (campos.length != columnas) throw new IllegalArgumentException("Columnas incorrectas");
                procesar.accept(campos);
            } catch (RuntimeException error) {
                throw new IOException(archivo + ", línea " + fila + ": " + error.getMessage(), error);
            }
        }
    }

    public static Ficha crearFicha(String rol, Rut rut, String nombre, String correo, String telefono, Direccion dir, String dato) {
        return switch (rol) {
            case "Cliente" -> new Cliente(rut, nombre, correo, telefono, dir);
            case "Guía" -> new GuiaAsignado(rut, nombre, correo, telefono, dir, dato);
            case "Transporte" -> new Transporte(rut, nombre, correo, telefono, dir, dato);
            case "Alojamiento" -> new Alojamiento(rut, nombre, correo, telefono, dir, dato);
            default -> throw new IllegalArgumentException("Rol desconocido.");
        };
    }

    /** Reutiliza el catálogo de la actividad de colecciones. */
    public List<Tour> catalogo() throws IOException {
        return new GestorDatos().cargarTours(carpeta.resolve("tours.txt").toString());
    }

    public Agencia cargar() throws IOException {
        Agencia a = new Agencia();
        leer("fichas.txt", 9, c -> a.agregar(crearFicha(c[0], new Rut(c[1]), c[2], c[3], c[4],
            new Direccion(c[5], c[6], c[7]), c[8])));
        leer("salidas.txt", 8, c -> a.agregar(new Salida(c[0], c[1], LocalDateTime.parse(c[2]), c[3],
            a.guia(new Rut(c[4])), a.proveedor(new Rut(c[5])), Integer.parseInt(c[6]), Integer.parseInt(c[7]))));
        leer("reservas.txt", 6, c -> {
            if (!Set.of("true", "false").contains(c[5])) throw new IllegalArgumentException("Estado inválido");
            a.agregar(new Reserva(Integer.parseInt(c[0]), a.cliente(new Rut(c[1])), c[2],
                Integer.parseInt(c[3]), Integer.parseInt(c[4]), Boolean.parseBoolean(c[5])));
        });
        return a;
    }

    // Cada acción modifica un único archivo. Se escribe primero una copia temporal.
    private void escribir(String nombre, List<String> filas) throws IOException {
        Path temporal = Files.createTempFile(carpeta, "datos", ".tmp");
        try {
            Files.write(temporal, filas);
            Files.move(temporal, carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    public void guardarFichas(Agencia a) throws IOException {
        escribir("fichas.txt", a.listar(Ficha.class).stream().map(p -> String.join("|",
            p.rol(), p.getRut().valor(), p.getNombre(), p.getCorreo(), p.getTelefono(),
            p.getDireccion().getCalle(), p.getDireccion().getNumero(),
            p.getDireccion().getComuna(), p.detalle())).toList());
    }

    public void guardarSalidas(Agencia a) throws IOException {
        escribir("salidas.txt", a.listar(Salida.class).stream().map(t -> String.join("|", t.codigo(),
            t.nombre(), t.salida().toString(), t.actividades(), t.guia().getRut().valor(),
            t.proveedor().getRut().valor(), "" + t.precio(), "" + t.capacidad())).toList());
    }

    public void guardarReservas(Agencia a) throws IOException {
        escribir("reservas.txt", a.listar(Reserva.class).stream().map(r -> String.join("|",
            "" + r.numero(), r.cliente().getRut().valor(), r.codigo(), "" + r.plazas(),
            "" + r.tarifa(), "" + r.activa())).toList());
    }

    @Override public String toString() { return carpeta.toAbsolutePath().toString(); }
}
