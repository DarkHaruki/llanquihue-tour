# Llanquihue Tour · Semana 9

Evaluación Final Transversal de Desarrollo Orientado a Objetos I. Aplicación de escritorio en Java Swing para registrar clientes, guías y proveedores, organizar salidas del catálogo y gestionar reservas sin exceder los cupos disponibles.

## Abrir la evaluación en IntelliJ IDEA

```sh
git clone --branch semana-9 https://github.com/DarkHaruki/llanquihue-tour.git
cd llanquihue-tour/LlanquihueTourApp
```

1. Abrir **LlanquihueTourApp** como proyecto con JDK 17 o superior. Si se descargó el ZIP de la rama, extraerlo antes.
2. Marcar **src** como *Sources Root* si el IDE no reconoce los paquetes. Seleccionar UTF-8.
3. Ejecutar [src/ui/FinalMain.java](LlanquihueTourApp/src/ui/FinalMain.java). El directorio de trabajo debe ser la carpeta que contiene `resources`, es decir, `LlanquihueTourApp`.
4. Para las pruebas, marcar **test** como *Test Sources Root* y ejecutar `Pruebas.main()`.

### Alternativa por terminal

Desde la carpeta LlanquihueTourApp, con un JDK instalado, ejecutar en PowerShell, macOS o Linux.

```sh
javac -encoding UTF-8 -d out "@fuentes-s9.txt"
java -cp out ui.FinalMain
```

Ejecutar `java -cp out Pruebas` para las 20 comprobaciones de lógica y `java -cp out PruebasPanel` para las cinco comprobaciones de la interfaz. Ambas usan copias temporales.

## Interfaz gráfica

En IntelliJ, abrir **FinalMain.java** y pulsar el triángulo verde junto a **main**. Elegir **Run** sin argumentos. Se abre una ventana independiente. El botón **Salir** la cierra. Usar una sola instancia a la vez.

- **Salidas y cupos** permite filtrar por código, nombre o actividad, crear o editar salidas y reservar para un cliente. La tabla muestra la disponibilidad y el pie indica el resultado.
- **Reservas** muestra el importe y el estado. Seleccionar una fila confirmada y pulsar **Anular selección** para liberar las plazas.
- **Personas** permite buscar por RUT y registrar clientes, guías y proveedores.

### Demostración con los datos iniciales

1. Buscar `T01` en Salidas y cupos. La Ruta del Kuchen tiene seis plazas libres de ocho.
2. Elegir Ana Lagos y reservar cuatro plazas. El total es $100.000 y quedan dos cupos.
3. Solicitar tres plazas para Diego Prado. La agencia rechaza el pedido.
4. Cerrar y volver a ejecutar. En Reservas, seleccionar la última reserva confirmada de Ana por cuatro plazas y anularla. Volver a Salidas y cupos para comprobar que hay seis plazas disponibles.

## Menú opcional de consola

Ejecutar `java -cp out ui.FinalMain --consola` para usar estas opciones.

| Opciones | Acción |
| --- | --- |
| 1 a 3 | Listar, buscar por RUT o registrar una ficha. Se valida el RUT, el teléfono y el correo. |
| 4 | Buscar salidas por código, nombre o actividad. Enter muestra todas. |
| 5 y 6 | Crear o editar una salida. Elegir un tour del catálogo o ingresar uno personalizado con 0. Completar todos los campos, incluida la fecha en formato 2027-02-06 09:00. |
| 7 a 9 | Reservar, consultar el historial y anular por número. |
| 10 y 11 | Mostrar la lista polimórfica completa o el resumen de guías y proveedores. |
| 0 | Cerrar el programa. Cada operación se guarda al completarse. |

## Diseño del sistema

| Paquete | Clases y funciones |
| --- | --- |
| ui | FinalMain inicia VentanaAgencia, que presenta las tablas y los formularios en Swing. También admite el modo de consola. |
| model | Ficha hereda de Persona, que encapsula los datos de contacto y una Direccion. Cliente, GuiaAsignado y Proveedor especializan Ficha. Transporte y Alojamiento heredan de Proveedor. Rut valida el dígito con módulo 11. |
| model | Tour representa una oferta del catálogo. Salida concreta su horario, actividades, tarifa, capacidad y responsables. Reserva guarda la tarifa pactada y el estado para conservar el historial. |
| model y data | Registrable conserva mostrarResumen y agrega métodos por defecto para registrar y mostrar datos. GestorEntidades reutiliza GuiaTuristico y ColaboradorExterno en la opción 11. |
| service | Agencia guarda un LinkedHashMap, recorre listas polimórficas, sobrecarga agregar y usa instanceof para verificar los roles. Solo las reservas activas ocupan plazas. |
| data | Archivos utiliza GestorDatos para leer el catálogo, reconstruye las referencias por RUT y código, y guarda los cambios en TXT. |
| util y exceptions | Validacion comprueba datos de contacto. Validar comprueba cantidades y texto. RutInvalidoException distingue errores del identificador. |

[Archivos de datos de la Semana 9](LlanquihueTourApp/README.md)
