package ui;

import data.Archivos;
import model.*;
import service.Agencia;
import util.Validar;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.List;


/** Panel de operaciones de la agencia. Las reglas se mantienen en Agencia. */
public final class VentanaAgencia extends JPanel {
    private final Archivos archivos;
    private Agencia agencia;
    private final JTabbedPane secciones = new JTabbedPane();
    private final JTable salidas = tabla("Código", "Salida", "Fecha y hora", "Tarifa", "Capacidad", "Disponibles");
    private final JTable reservas = tabla("N.º", "Cliente", "Código", "Plazas", "Total", "Estado");
    private final JTable personas = tabla("RUT", "Nombre", "Rol", "Correo", "Teléfono");
    private final JTextField filtro = new JTextField(17);
    private final JTextField rut = new JTextField(12);
    private final JComboBox<String> clientes = new JComboBox<>();
    private final JTextField plazas = new JTextField("1", 4);
    private final JLabel estado = new JLabel("Seleccione una salida y un cliente para reservar.");
    private final JLabel detalle = new JLabel(" ");
    private static final Color MAR = new Color(14, 55, 77);
    private static final Color VERDE = new Color(0, 111, 100);

    public VentanaAgencia(Archivos archivos) throws IOException {
        super(new BorderLayout(0, 12));
        this.archivos = archivos;
        agencia = archivos.cargar();
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(MAR);
        cabecera.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JLabel titulo = new JLabel("Llanquihue Tour");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 26f));
        titulo.setForeground(Color.WHITE);
        cabecera.add(titulo);
        cabecera.add(boton("Salir", () -> SwingUtilities.getWindowAncestor(this).dispose()), BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);

        filtro.addActionListener(e -> listarSalidas());
        rut.addActionListener(e -> ejecutar(this::buscarPersona));
        salidas.getSelectionModel().addListSelectionListener(e -> mostrarSalida());
        secciones.addTab("  Salidas y cupos  ", panel(salidas,
            fila(new JLabel("Código o actividad"), filtro, boton("Buscar", this::listarSalidas),
                boton("Ver todas", () -> { filtro.setText(""); listarSalidas(); }),
                boton("Nueva salida", () -> editar(null)), boton("Editar", () -> editar(seleccion()))),
            fila(new JLabel("Cliente"), clientes, new JLabel("Plazas"), plazas, boton("Reservar", this::reservar))));
        secciones.addTab("  Reservas  ", panel(reservas,
            fila(new JLabel("Historial de reservas"), boton("Anular selección", this::anular)),
            fila(new JLabel("Las reservas anuladas se conservan en el historial."))));
        secciones.addTab("  Personas  ", panel(personas,
            fila(new JLabel("RUT"), rut, boton("Buscar RUT", this::buscarPersona),
                boton("Ver todas", () -> { rut.setText(""); listarPersonas(); }),
                boton("Nueva persona", this::nuevaPersona)),
            fila(new JLabel("Directorio de clientes, guías y proveedores"))));
        secciones.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        add(secciones);
        estado.setBorder(BorderFactory.createEmptyBorder(0, 24, 16, 24));
        estado.setForeground(MAR);
        add(estado, BorderLayout.SOUTH);
        actualizar();
    }

    private JPanel panel(JTable tabla, JPanel arriba, JPanel abajo) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(arriba, BorderLayout.NORTH);
        p.add(new JScrollPane(tabla));
        JPanel pie = new JPanel(new BorderLayout());
        if (tabla == salidas) pie.add(detalle, BorderLayout.NORTH);
        pie.add(abajo);
        p.add(pie, BorderLayout.SOUTH);
        return p;
    }

    private static JPanel fila(Component... componentes) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        for (Component c : componentes) p.add(c);
        return p;
    }

    private static JTable tabla(String... columnas) {
        JTable t = new JTable(new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int f, int c) { return false; }
        });
        t.setRowHeight(36);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(new Color(201, 237, 231));
        t.setSelectionForeground(MAR);
        t.setGridColor(new Color(221, 230, 235));
        t.setShowVerticalLines(false);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setPreferredSize(new Dimension(0, 34));
        t.getColumnModel().getColumn(1).setPreferredWidth(180);
        t.getColumnModel().getColumn(columnas.length == 5 ? 3 : 2).setPreferredWidth(155);
        return t;
    }

    private static DefaultTableModel limpiar(JTable tabla) {
        DefaultTableModel m = (DefaultTableModel) tabla.getModel();
        m.setRowCount(0);
        return m;
    }

    @FunctionalInterface
    private interface Accion { void realizar() throws IOException; }

    private JButton boton(String nombre, Accion accion) {
        JButton b = new JButton(nombre);
        b.setForeground(Color.WHITE);
        b.setBackground(VERDE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        b.addActionListener(e -> ejecutar(accion));
        return b;
    }

    private void ejecutar(Accion accion) {
        try {
            estado.setText(" ");
            accion.realizar();
        } catch (NumberFormatException e) {
            error("Ingrese un número entero válido.");
        } catch (DateTimeParseException e) {
            error("Fecha inválida. Ejemplo: 2027-02-06 09:00");
        } catch (IllegalArgumentException e) {
            error(e.getMessage());
        } catch (IOException e) {
            error("Error de archivo: " + e.getMessage());
        }
    }

    private void error(String mensaje) {
        estado.setForeground(new Color(166, 45, 22));
        estado.setText(mensaje);
    }

    private void exito(String mensaje) {
        estado.setForeground(VERDE);
        estado.setText(mensaje);
    }

    private static String pesos(long valor) {
        return "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor);
    }

    private void actualizar() {
        listarSalidas();
        listarPersonas();
        DefaultTableModel m = limpiar(reservas);
        for (Reserva r : agencia.listar(Reserva.class))
            m.addRow(new Object[]{r.numero(), r.cliente().getNombre(), r.codigo(), r.plazas(),
                pesos(r.total()), r.activa() ? "Confirmada" : "Anulada"});
        clientes.removeAllItems();
        for (Cliente c : agencia.listar(Cliente.class)) clientes.addItem(etiqueta(c));
    }

    private static String etiqueta(Ficha f) { return f.getNombre() + " · " + f.getRut(); }

    private void listarPersonas() {
        limpiar(personas);
        for (Ficha f : agencia.listar(Ficha.class)) filaPersona(f);
    }

    private void filaPersona(Ficha f) {
        ((DefaultTableModel) personas.getModel()).addRow(new Object[]{
            f.getRut(), f.getNombre(), f.rol(), f.getCorreo(), f.getTelefono()});
    }

    private void buscarPersona() {
        Ficha f = agencia.persona(new Rut(rut.getText()));
        limpiar(personas);
        filaPersona(f);
        exito(f.mostrarDatos());
    }

    private void listarSalidas() {
        DefaultTableModel m = limpiar(salidas);
        for (Salida s : agencia.filtrar(filtro.getText().strip()))
            m.addRow(new Object[]{s.codigo(), s.nombre(), s.salida().toString().replace('T', ' '),
                pesos(s.precio()), s.capacidad(), agencia.disponibles(s)});
        if (m.getRowCount() > 0) salidas.setRowSelectionInterval(0, 0);
        else detalle.setText("Sin coincidencias.");
    }

    private Salida seleccion() {
        int fila = salidas.getSelectedRow();
        if (fila < 0) throw new IllegalArgumentException("Seleccione una salida.");
        return agencia.salida((String) salidas.getValueAt(fila, 0));
    }

    private void mostrarSalida() {
        if (salidas.getSelectedRow() < 0) return;
        Salida s = seleccion();
        detalle.setText("Guía: " + s.guia().getNombre() + "    |    " + s.proveedor().getNombre()
            + "    |    " + s.actividades());
        detalle.setToolTipText(detalle.getText());
    }

    private void enfocar(String codigo) {
        for (int i = 0; i < salidas.getRowCount(); i++)
            if (codigo.equals(salidas.getValueAt(i, 0))) salidas.setRowSelectionInterval(i, i);
    }

    // Publicar el nuevo estado solo si se pudo guardar correctamente.
    private void guardar(Agencia cambios, String mensaje) {
        agencia = cambios;
        actualizar();
        exito(mensaje);
    }

    private void reservar() throws IOException {
        if (clientes.getSelectedIndex() < 0) throw new IllegalArgumentException("Registre un cliente primero.");
        Cliente cliente = agencia.listar(Cliente.class).get(clientes.getSelectedIndex());
        String codigo = seleccion().codigo();
        Agencia cambios = archivos.cargar();
        Reserva r = cambios.reservar(cliente.getRut(), codigo, Integer.parseInt(plazas.getText().strip()));
        archivos.guardarReservas(cambios);
        guardar(cambios, "Reserva #" + r.numero() + " confirmada para " + cliente.getNombre()
            + "   ·   Total " + pesos(r.total()) + "   ·   Cupos disponibles: " + cambios.disponibles(cambios.salida(codigo)));
        enfocar(codigo);
        int ultima = reservas.getRowCount() - 1;
        reservas.setRowSelectionInterval(ultima, ultima);
        reservas.scrollRectToVisible(reservas.getCellRect(ultima, 0, true));
    }

    private void anular() throws IOException {
        int fila = reservas.getSelectedRow();
        if (fila < 0) throw new IllegalArgumentException("Seleccione una reserva.");
        int numero = (Integer) reservas.getValueAt(fila, 0);
        if ("Anulada".equals(reservas.getValueAt(fila, 5)))
            throw new IllegalArgumentException("La reserva ya está anulada.");
        if (JOptionPane.showConfirmDialog(this, "¿Anular la reserva #" + numero + " de "
                + reservas.getValueAt(fila, 1) + "?", "Anular reserva", JOptionPane.YES_NO_OPTION) != 0) return;
        Agencia cambios = archivos.cargar();
        cambios.anular(numero);
        archivos.guardarReservas(cambios);
        guardar(cambios, "Reserva #" + numero + " anulada. Cupos liberados.");
    }

    private static final class Formulario extends JPanel {
        Formulario() { super(new GridLayout(0, 2, 10, 8)); }
        <T extends JComponent> T campo(String nombre, T campo) {
            add(new JLabel(nombre));
            add(campo);
            return campo;
        }
        JTextField texto(String nombre, String valor) {
            return campo(nombre, new JTextField(valor, 24));
        }
        void mostrar(Component padre, String titulo, Accion aceptar) throws IOException {
            while (JOptionPane.showConfirmDialog(padre, this, titulo, JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
                try {
                    aceptar.realizar();
                    return;
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    String aviso = e instanceof DateTimeParseException ? "Use fecha y hora como 2027-02-06 09:00"
                        : e instanceof NumberFormatException ? "Precio y capacidad deben ser enteros." : e.getMessage();
                    JOptionPane.showMessageDialog(padre, aviso, titulo, JOptionPane.WARNING_MESSAGE);
                }
            }
        }
    }

    private static String leer(JTextField campo) { return Validar.texto(campo.getText()); }

    private void nuevaPersona() throws IOException {
        Formulario f = new Formulario();
        var rol = f.campo("Rol", new JComboBox<>(new String[]{"Cliente", "Guía", "Transporte", "Alojamiento"}));
        var id = f.texto("RUT", "");
        var nombre = f.texto("Nombre", "");
        var correo = f.texto("Correo", "");
        var telefono = f.texto("Teléfono", "");
        var calle = f.texto("Calle", "");
        var numero = f.texto("Número", "");
        var comuna = f.texto("Comuna", "");
        var extra = f.texto("Idioma / vehículo / alojamiento", "");
        extra.setEnabled(false);
        rol.addActionListener(e -> extra.setEnabled(rol.getSelectedIndex() != 0));
        f.mostrar(this, "Nueva persona", () -> {
            Agencia cambios = archivos.cargar();
            Ficha ficha = Archivos.crearFicha((String) rol.getSelectedItem(), new Rut(leer(id)),
                leer(nombre), leer(correo), leer(telefono), new Direccion(leer(calle), leer(numero), leer(comuna)),
                extra.isEnabled() ? leer(extra) : "");
            cambios.agregar(ficha);
            archivos.guardarFichas(cambios);
            rut.setText("");
            guardar(cambios, "Ficha guardada: " + ficha.getNombre());
            if (ficha instanceof Cliente) clientes.setSelectedItem(etiqueta(ficha));
        });
    }

    private JComboBox<String> responsables(List<? extends Ficha> opciones, Ficha actual) {
        var lista = new JComboBox<String>();
        for (Ficha ficha : opciones) lista.addItem(etiqueta(ficha));
        if (actual != null) lista.setSelectedItem(etiqueta(actual));
        return lista;
    }

    private void editar(Salida s) throws IOException {
        Formulario f = new Formulario();
        var codigo = f.texto("Código", s == null ? "" : s.codigo());
        codigo.setEditable(s == null);
        var tours = archivos.catalogo();
        var opciones = new JComboBox<String>();
        opciones.addItem("Personalizado");
        for (Tour t : tours) opciones.addItem(t.getNombre());
        f.campo("Catálogo", opciones);
        var nombre = f.texto("Nombre", s == null ? "" : s.nombre());
        var fecha = f.texto("Fecha y hora (AAAA-MM-DD HH:MM)", s == null ? "" : s.salida().toString().replace('T', ' '));
        var itinerario = f.texto("Itinerario", s == null ? "" : s.actividades());
        var guias = agencia.listar(GuiaAsignado.class);
        var proveedores = agencia.listar(Proveedor.class);
        if (guias.isEmpty() || proveedores.isEmpty())
            throw new IllegalArgumentException("Registre un guía y un proveedor antes de crear salidas.");
        var guia = f.campo("Guía", responsables(guias, s == null ? null : s.guia()));
        var proveedor = f.campo("Proveedor", responsables(proveedores, s == null ? null : s.proveedor()));
        var tarifa = f.texto("Precio por persona (CLP)", s == null ? "" : "" + s.precio());
        var capacidad = f.texto("Capacidad", s == null ? "" : "" + s.capacidad());
        opciones.addActionListener(e -> {
            if (opciones.getSelectedIndex() > 0) {
                Tour t = tours.get(opciones.getSelectedIndex() - 1);
                nombre.setText(t.getNombre());
                tarifa.setText("" + t.getPrecio());
            }
        });
        f.mostrar(this, s == null ? "Nueva salida" : "Editar salida", () -> {
            Agencia cambios = archivos.cargar();
            Salida nueva = new Salida(leer(codigo), leer(nombre), LocalDateTime.parse(leer(fecha).replace(' ', 'T')),
                leer(itinerario), cambios.guia(guias.get(guia.getSelectedIndex()).getRut()),
                cambios.proveedor(proveedores.get(proveedor.getSelectedIndex()).getRut()),
                Integer.parseInt(leer(tarifa)), Integer.parseInt(leer(capacidad)));
            if (s == null) cambios.agregar(nueva);
            else cambios.modificar(nueva);
            archivos.guardarSalidas(cambios);
            filtro.setText("");
            guardar(cambios, "Salida guardada: " + nueva.codigo());
            enfocar(nueva.codigo());
        });
    }

    public static void abrir(Archivos archivos) {
        try {
            JFrame ventana = new JFrame("Llanquihue Tour | Gestión de reservas");
            ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            ventana.setContentPane(new VentanaAgencia(archivos));
            ventana.setMinimumSize(new Dimension(980, 560));
            ventana.setSize(1130, 650);
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Revise la carpeta resources. " + e.getMessage(),
                "No se pudieron cargar los datos", JOptionPane.ERROR_MESSAGE);
        }
    }
}
