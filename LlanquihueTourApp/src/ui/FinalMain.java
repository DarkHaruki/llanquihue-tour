package ui;

import data.Archivos;
import data.GestorEntidades;
import util.Validar;
import model.*;
import service.Agencia;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

/** Inicio gráfico por defecto. Use --consola para el menú de texto. Ejecutar desde la carpeta LlanquihueTourApp. */
public final class FinalMain {
    private final Scanner entrada = new Scanner(System.in);
    private final Archivos archivos = new Archivos(Path.of("resources"));
    private final Agencia agencia;

    public FinalMain() throws IOException { agencia = archivos.cargar(); }

    public static void main(String[] args) {
        if (args.length == 0 || !args[0].equals("--consola")) {
            Archivos datos = new Archivos(Path.of("resources"));
            javax.swing.SwingUtilities.invokeLater(() -> VentanaAgencia.abrir(datos));
            return;
        }
        try {
            new FinalMain().iniciar();
        } catch (IOException error) {
            System.err.println("No se pudo leer o guardar. Revise la carpeta resources: " + error.getMessage());
            System.exit(1);
        } catch (NoSuchElementException fin) {
            System.out.println("Fin de entrada.");
        }
    }

    private String pedir(String mensaje) {
        System.out.print(mensaje + ": ");
        String valor = entrada.nextLine().strip();
        return valor.isEmpty() ? valor : Validar.texto(valor);
    }

    private int numero(String mensaje) { return Integer.parseInt(pedir(mensaje)); }

    private void iniciar() throws IOException {
        System.out.println(this);
        while (true) {
            System.out.println("\n1 Directorio    2 Buscar RUT     3 Nueva persona    4 Consultar salidas");
            System.out.println("5 Nueva salida  6 Editar salida    7 Reservar         8 Ver reservas");
            System.out.println("9 Anular        10 Ver todo      11 Equipo          0 Salir");
            try {
                switch (pedir("Opción")) {
                    case "1" -> mostrar(agencia.listar(Ficha.class));
                    case "2" -> System.out.println(agencia.persona(new Rut(pedir("RUT"))));
                    case "3" -> nuevaFicha();
                    case "4" -> consultar();
                    case "5" -> editar(false);
                    case "6" -> editar(true);
                    case "7" -> reservar();
                    case "8" -> mostrar(agencia.listar(Reserva.class));
                    case "9" -> {
                        agencia.anular(numero("Número de reserva"));
                        archivos.guardarReservas(agencia);
                        System.out.println("Reserva anulada. Cupos liberados.");
                    }
                    case "10" -> mostrar(agencia.registros());
                    case "11" -> equipo();
                    case "0" -> { return; }
                    default -> System.out.println("Opción desconocida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero válido.");
            } catch (DateTimeParseException e) {
                System.out.println("Fecha u hora inválida. Ejemplo: 2027-02-06 09:00");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void mostrar(List<? extends Registrable> lista) {
        if (lista.isEmpty()) System.out.println("Sin registros.");
        for (Registrable elemento : lista) System.out.println(elemento.mostrarDatos());
    }

    private void nuevaFicha() throws IOException {
        String rol = switch (pedir("1 Cliente, 2 Guía, 3 Transporte, 4 Alojamiento")) {
            case "1" -> "Cliente";
            case "2" -> "Guía";
            case "3" -> "Transporte";
            case "4" -> "Alojamiento";
            default -> throw new IllegalArgumentException("Tipo inválido.");
        };
        Rut rut = new Rut(pedir("RUT"));
        String nombre = pedir("Nombre");
        String correo = pedir("Correo");
        String telefono = pedir("Teléfono");
        Direccion dir = new Direccion(pedir("Calle"), pedir("Número"), pedir("Comuna"));
        String campo = switch (rol) {
            case "Cliente" -> "Correo";
            case "Guía" -> "Idioma";
            case "Transporte" -> "Vehículo";
            default -> "Establecimiento";
        };
        agencia.agregar(Archivos.crearFicha(rol, rut, nombre, correo, telefono, dir,
            rol.equals("Cliente") ? "" : pedir(campo)));
        archivos.guardarFichas(agencia);
        System.out.println("Registro guardado.");
    }

    private void consultar() {
        List<Salida> salidas = agencia.filtrar(pedir("Texto o código (Enter para todas)"));
        if (salidas.isEmpty()) System.out.println("Sin coincidencias.");
        for (Salida t : salidas) {
            System.out.println(t);
            System.out.println("  Disponibles: " + agencia.disponibles(t));
        }
    }

    /** Reutiliza el resumen polimórfico de la semana 8. */
    private void equipo() {
        GestorEntidades gestor = new GestorEntidades();
        for (Ficha f : agencia.listar(Ficha.class)) {
            if (f instanceof GuiaAsignado g) gestor.agregar(g.perfil());
            if (f instanceof Proveedor p) gestor.agregar(p.perfil());
        }
        System.out.println(gestor.generarResumen());
    }

    private void editar(boolean modificar) throws IOException {
        String codigo = pedir("Código de salida");
        if (modificar) System.out.println(agencia.salida(codigo));
        mostrar(agencia.listar(GuiaAsignado.class));
        mostrar(agencia.listar(Proveedor.class));
        List<Tour> catalogo = archivos.catalogo();
        for (int i = 0; i < catalogo.size(); i++)
            System.out.println((i + 1) + " " + catalogo.get(i));
        int opcion = numero("Tour del catálogo (0 para uno personalizado)");
        if (opcion < 0 || opcion > catalogo.size()) throw new IllegalArgumentException("Tour inexistente.");
        Tour base = opcion == 0 ? new Tour(pedir("Nombre"), "personalizado", 0) : catalogo.get(opcion - 1);
        Salida t = new Salida(codigo, base.getNombre(),
            LocalDateTime.parse(pedir("Salida AAAA-MM-DD HH:MM").replace(' ', 'T')),
            pedir("Actividades y horarios"), agencia.guia(new Rut(pedir("RUT guía"))),
            agencia.proveedor(new Rut(pedir("RUT proveedor"))),
            precio(base), numero("Capacidad total"));
        if (modificar) agencia.modificar(t);
        else agencia.agregar(t);
        archivos.guardarSalidas(agencia);
        System.out.println("Salida guardada.");
    }

    private int precio(Tour base) {
        String valor = pedir("Precio CLP por persona (Enter para $" + base.getPrecio() + ")");
        return valor.isEmpty() ? base.getPrecio() : Integer.parseInt(valor);
    }

    private void reservar() throws IOException {
        Rut rut = new Rut(pedir("RUT cliente"));
        Salida t = agencia.salida(pedir("Código de salida"));
        System.out.println("Disponibles: " + agencia.disponibles(t));
        Reserva r = agencia.reservar(rut, t.codigo(), numero("Plazas"));
        archivos.guardarReservas(agencia);
        System.out.println(r);
    }

    @Override public String toString() { return "LLANQUIHUE TOUR  |  " + agencia; }
}
