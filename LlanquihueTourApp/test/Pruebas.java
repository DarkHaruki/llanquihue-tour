import data.Archivos;
import exceptions.RutInvalidoException;
import model.*;
import service.Agencia;
import java.nio.file.*;
import java.io.IOException;
import java.util.List;

/** Pruebas independientes de los datos de trabajo. Usar los datos iniciales de test. */
public final class Pruebas {
    private static int total;

    private static void verificar(boolean cumple, String prueba) {
        if (!cumple) throw new AssertionError(prueba);
        System.out.println("OK " + ++total + " - " + prueba);
    }

    private static void rechazar(Runnable accion, String prueba) {
        try {
            accion.run();
            throw new AssertionError(prueba);
        } catch (IllegalArgumentException esperada) {
            verificar(true, prueba);
        }
    }

    public static void main(String[] args) throws IOException {
        Path copia = Files.createTempDirectory("agencia");
        List<String> archivos = List.of("tours.txt", "fichas.txt", "salidas.txt", "reservas.txt");
        try {
            for (String nombre : archivos) Files.copy(Path.of("test", "datos", nombre), copia.resolve(nombre));
            Archivos datos = new Archivos(copia);
            Agencia a = datos.cargar();
            verificar(datos.catalogo().size() == 6, "Catálogo original");
            Rut ana = new Rut("12.345.678-5");
            verificar(ana.equals(new Rut("123456785")), "Normalización del RUT");
            verificar(new Rut("6-k").valor().equals("6-K"), "Verificador K");
            try {
                new Rut("12345678-9");
                throw new AssertionError("RUT inválido aceptado");
            } catch (RutInvalidoException e) {
                verificar(true, "Excepción personalizada");
            }
            verificar(a.registros().size() == 10, "Colección polimórfica");
            rechazar(() -> a.agregar(a.persona(ana)), "Ficha duplicada");
            rechazar(() -> a.reservar(new Rut("22222222-2"), "T01", 1), "Guía como cliente");
            rechazar(() -> a.reservar(ana, "T01", 0), "Cantidad cero");
            rechazar(() -> a.reservar(ana, "T99", 1), "Salida inexistente");
            Salida t = a.salida("t01");
            verificar(a.filtrar("MUSEO").contains(t), "Filtro por actividad");
            verificar(a.disponibles(t) == 6, "Disponibilidad inicial");
            Reserva r = a.reservar(ana, "T01", 4);
            verificar(r.total() == 100000 && a.disponibles(t) == 2, "Total y cupos");
            rechazar(() -> a.reservar(ana, "T01", 3), "Sobreventa");
            rechazar(() -> a.modificar(new Salida("T01", t.nombre(), t.salida(), t.actividades(),
                t.guia(), t.proveedor(), 30000, 5)), "Reducción bajo ocupación");
            a.modificar(new Salida("T01", t.nombre(), t.salida(), t.actividades(),
                t.guia(), t.proveedor(), 30000, 8));
            a.agregar(new Cliente(new Rut("66666666-6"), "Eva", "eva@example.org", "912345678", new Direccion("Sur", "2", "Osorno")));
            a.agregar(new Salida("T04", "Mirador", t.salida().plusDays(5), "Visita",
                t.guia(), t.proveedor(), 12000, 5));
            datos.guardarFichas(a);
            datos.guardarSalidas(a);
            datos.guardarReservas(a);
            Agencia b = datos.cargar();
            verificar(b.salida("T01").precio() == 30000 && b.listar(Reserva.class).get(1).total() == 100000,
                "Tarifa original después de editar y recargar");
            verificar(b.listar(Cliente.class).size() == 3 && b.salida("T04").capacidad() == 5, "Altas persistentes");
            b.anular(r.numero());
            rechazar(() -> b.anular(r.numero()), "Doble anulación");
            datos.guardarReservas(b);
            Agencia c = datos.cargar();
            verificar(c.disponibles(c.salida("T01")) == 6, "Liberación de cupos tras reinicio");
            c.reservar(ana, "T01", 6);
            verificar(c.disponibles(c.salida("T01")) == 0, "Capacidad exacta");
            Files.writeString(copia.resolve("salidas.txt"), "fila incompleta");
            try {
                datos.cargar();
                throw new AssertionError("Fila inválida aceptada");
            } catch (IOException e) {
                verificar(e.getMessage().contains("salidas.txt, línea 1"), "Archivo y fila del error");
            }
        } finally {
            for (String nombre : archivos) Files.deleteIfExists(copia.resolve(nombre));
            Files.deleteIfExists(copia);
        }
    }

    @Override public String toString() { return "Pruebas de integración"; }
}
