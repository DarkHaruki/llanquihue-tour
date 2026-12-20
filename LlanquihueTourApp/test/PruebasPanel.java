import data.Archivos;
import ui.VentanaAgencia;
import java.nio.file.*;
import java.awt.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;

/** Comprueba el panel sin abrir ventanas ni cambiar los datos de la aplicación. */
public class PruebasPanel {
    private static <T> List<T> controles(Container padre, Class<T> tipo) {
        List<T> resultado = new ArrayList<>();
        for (Component c : padre.getComponents()) {
            if (tipo.isInstance(c)) resultado.add(tipo.cast(c));
            if (c instanceof Container hijo) resultado.addAll(controles(hijo, tipo));
        }
        return resultado;
    }

    private static void pulsar(Container panel, String texto) {
        controles(panel, JButton.class).stream().filter(b -> texto.equals(b.getText()))
            .findFirst().orElseThrow().doClick(0);
    }

    private static void verificar(boolean cumple, String caso) {
        if (!cumple) throw new AssertionError(caso);
        System.out.println("OK - " + caso);
    }

    private static void probar(Archivos datos) throws Exception {
        VentanaAgencia panel = new VentanaAgencia(datos);
        var tabs = controles(panel, JTabbedPane.class).get(0);
        var salidas = (Container) tabs.getComponentAt(0);
        var tabla = controles(salidas, JTable.class).get(0);
        var campos = controles(salidas, JTextField.class);
        campos.get(0).setText("T01");
        pulsar(panel, "Buscar");
        verificar(tabla.getRowCount() == 1 && tabla.getValueAt(0, 5).equals(6), "Filtro y cupos iniciales");
        var cantidad = campos.get(campos.size() - 1);
        cantidad.setText("4");
        pulsar(panel, "Reservar");
        verificar(tabla.getValueAt(0, 5).equals(2), "Actualización de cupos");
        cantidad.setText("3");
        pulsar(panel, "Reservar");
        verificar(controles(panel, JLabel.class).stream().anyMatch(l -> l.getText() != null
            && l.getText().contains("Cupos insuficientes")), "Rechazo de sobreventa");
        var nuevo = new VentanaAgencia(datos);
        var historial = controles(nuevo, JTable.class).get(1);
        verificar(historial.getRowCount() == 2 && historial.getValueAt(1, 4).equals("$100.000"),
            "Reserva persistida sin duplicados");
        var personas = (Container) tabs.getComponentAt(2);
        controles(personas, JTextField.class).get(0).setText("12345678-9");
        pulsar(panel, "Buscar RUT");
        verificar(controles(panel, JLabel.class).stream().anyMatch(l -> l.getText() != null
            && l.getText().startsWith("RUT inválido")), "RUT inválido");
    }

    public static void main(String[] args) throws Exception {
        Path copia = Files.createTempDirectory("panel-s9");
        List<String> nombres = List.of("fichas.txt", "tours.txt", "salidas.txt", "reservas.txt");
        try {
            for (String n : nombres) Files.copy(Path.of("test", "datos", n), copia.resolve(n));
            SwingUtilities.invokeAndWait(() -> {
                try { probar(new Archivos(copia)); }
                catch (Exception e) { throw new RuntimeException(e); }
            });
        } finally {
            for (String n : nombres) Files.deleteIfExists(copia.resolve(n));
            Files.deleteIfExists(copia);
        }
    }
}
