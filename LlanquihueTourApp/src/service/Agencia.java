package service;

import model.*;
import java.util.*;

/** Centraliza las reglas de negocio, independientes de los archivos y del menú. */
public final class Agencia {
    private final Map<String, Registrable> indice = new LinkedHashMap<>();

    public void agregar(Ficha persona) { persona.registrar(indice); }
    public void agregar(Salida salida) {
        validarResponsables(salida);
        salida.registrar(indice);
    }

    private void validarResponsables(Salida salida) {
        if (persona(salida.guia().getRut()) != salida.guia()
                || persona(salida.proveedor().getRut()) != salida.proveedor())
            throw new IllegalArgumentException("Responsables ajenos a la agencia.");
    }

    public List<Registrable> registros() { return List.copyOf(indice.values()); }

    /** Filtra por tipo sin exponer el mapa interno. */
    public <T extends Registrable> List<T> listar(Class<T> tipo) {
        return indice.values().stream().filter(tipo::isInstance).map(tipo::cast).toList();
    }

    private Registrable buscar(String clave) {
        Registrable dato = indice.get(clave);
        if (dato == null) throw new IllegalArgumentException("No existe el registro " + clave);
        return dato;
    }

    public Ficha persona(Rut rut) { return (Ficha) buscar("P:" + rut); }
    public Salida salida(String codigo) { return (Salida) buscar("T:" + codigo.strip().toUpperCase(Locale.ROOT)); }

    public GuiaAsignado guia(Rut rut) {
        if (persona(rut) instanceof GuiaAsignado guia) return guia;
        throw new IllegalArgumentException("El responsable debe ser guía.");
    }

    public Proveedor proveedor(Rut rut) {
        if (persona(rut) instanceof Proveedor proveedor) return proveedor;
        throw new IllegalArgumentException("Se requiere un proveedor.");
    }

    public Cliente cliente(Rut rut) {
        if (persona(rut) instanceof Cliente cliente) return cliente;
        throw new IllegalArgumentException("Solo un cliente puede reservar.");
    }

    private int ocupados(String codigo) {
        return listar(Reserva.class).stream()
            .filter(r -> r.activa() && r.codigo().equals(codigo))
            .mapToInt(Reserva::plazas).sum();
    }

    public int disponibles(Salida salida) { return salida.capacidad() - ocupados(salida.codigo()); }

    public List<Salida> filtrar(String texto) {
        String filtro = texto.toLowerCase(Locale.ROOT);
        return listar(Salida.class).stream()
            .filter(t -> (t.codigo() + " " + t.nombre() + " " + t.actividades())
                .toLowerCase(Locale.ROOT).contains(filtro)).toList();
    }

    public void modificar(Salida nuevo) {
        salida(nuevo.codigo());
        validarResponsables(nuevo);
        if (nuevo.capacidad() < ocupados(nuevo.codigo()))
            throw new IllegalArgumentException("Capacidad inferior a las plazas reservadas.");
        indice.put(nuevo.clave(), nuevo);
    }

    /** También se comprueban las reservas importadas de los archivos. */
    public void agregar(Reserva reserva) {
        Salida salida = salida(reserva.codigo());
        if (cliente(reserva.cliente().getRut()) != reserva.cliente()
                || !salida.codigo().equals(reserva.codigo()))
            throw new IllegalArgumentException("Referencias de reserva inválidas.");
        int libres = disponibles(salida);
        if (reserva.activa() && reserva.plazas() > libres)
            throw new IllegalArgumentException("Cupos insuficientes. Disponibles: " + libres);
        reserva.registrar(indice);
    }

    public Reserva reservar(Rut rut, String codigo, int plazas) {
        Salida salida = salida(codigo);
        int numero = listar(Reserva.class).stream().mapToInt(Reserva::numero).max().orElse(0) + 1;
        Reserva reserva = new Reserva(numero, cliente(rut), salida.codigo(), plazas, salida.precio(), true);
        agregar(reserva);
        return reserva;
    }

    /** La anulación libera las plazas sin borrar el historial. */
    public void anular(int numero) {
        Reserva r = (Reserva) buscar("R:" + numero);
        if (!r.activa()) throw new IllegalArgumentException("Reserva ya anulada.");
        indice.put(r.clave(), new Reserva(numero, r.cliente(), r.codigo(), r.plazas(), r.tarifa(), false));
    }

    @Override public String toString() {
        return listar(Ficha.class).size() + " fichas | " + listar(Salida.class).size()
            + " salidas | " + listar(Reserva.class).size() + (listar(Reserva.class).size() == 1 ? " reserva" : " reservas");
    }
}
