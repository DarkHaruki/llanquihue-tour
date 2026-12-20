# LlanquihueTourApp

David Soto · Desarrollo Orientado a Objetos I · Duoc UC Online

## Semana 9 · Evaluación Final Transversal

Ejecutar **ui.FinalMain** sin argumentos con Java 17 o superior para abrir la ventana de reservas. Usar esta carpeta como directorio de trabajo. [Instrucciones de compilación, menú y demostración](../README.md).

### Archivos en resources

Se usa UTF-8. El catálogo original `tours.txt` separa nombre, tipo y precio con punto y coma. Los formularios de creación y edición de salidas toman el nombre y precio base de ese catálogo. Cada salida conserva su propia tarifa. Los tres nuevos archivos usan una barra vertical como separador y se leen en este orden.

1. `fichas.txt` — rol, RUT, nombre, correo, teléfono, calle, número, comuna y dato adicional (vacío para cliente, idioma para guía, vehículo para transporte o establecimiento para alojamiento).
2. `salidas.txt` — código, nombre, fecha y hora ISO, itinerario, RUT del guía, RUT del proveedor, precio en CLP y capacidad.
3. `reservas.txt` — número, RUT del cliente, código de salida, plazas, tarifa por persona y estado activo (true o false).

Los datos de demostración son ficticios. Si una fila es inválida, la carga se interrumpe con el nombre del archivo y la línea. Para restaurar el ejemplo, cerrar el programa, respaldar los TXT actuales y copiar los TXT de `test/datos` a `resources`.

El prototipo presupone una instancia abierta y una ficha por RUT. Controla cupos por salida. La coordinación de horarios entre salidas y los pagos quedan fuera del prototipo.
