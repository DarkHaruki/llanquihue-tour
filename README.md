# Llanquihue Tour · Semana 9

Evaluación Final Transversal de Desarrollo Orientado a Objetos I. Prototipo de consola en Java para registrar clientes, guías y proveedores, organizar salidas del catálogo y gestionar reservas sin exceder los cupos disponibles.

## Abrir la evaluación en IntelliJ IDEA

```sh
git clone --branch semana-9 https://github.com/DarkHaruki/llanquihue-tour.git
cd llanquihue-tour/LlanquihueTourApp
```

1. Abrir **LlanquihueTourApp** como proyecto con JDK 17 o superior. Si se descargó el ZIP de la rama, extraerlo antes.
2. Marcar **src** como *Sources Root* si el IDE no reconoce los paquetes. Seleccionar UTF-8.
3. Ejecutar [src/ui/FinalMain.java](LlanquihueTourApp/src/ui/FinalMain.java). El directorio de trabajo debe ser la carpeta que contiene `resources`, es decir, `LlanquihueTourApp`.
4. Para las pruebas, marcar **test** como *Test Sources Root* y ejecutar `Pruebas.main()`. Los programas `ui.Main`, `ui.EntidadesMain`, `ui.CatalogoMain`, `ui.RegistroMain` y el JAR de registro corresponden a actividades anteriores.

### Alternativa por terminal

Desde la carpeta LlanquihueTourApp, con un JDK instalado, ejecutar en PowerShell, macOS o Linux.

```sh
javac -encoding UTF-8 -d out "@fuentes-s9.txt"
java -cp out ui.FinalMain
```

Después de salir con 0, ejecutar `java -cp out Pruebas` para realizar las 20 comprobaciones. Se usan copias temporales de los archivos de prueba.

## Menú

| Opciones | Acción |
| --- | --- |
| 1 a 3 | Listar, buscar por RUT o registrar una ficha. Se valida el RUT, el teléfono y el correo. |
| 4 | Buscar salidas por código, nombre o actividad. Enter muestra todas. |
| 5 y 6 | Crear o editar una salida. Elegir un tour del catálogo o ingresar uno personalizado con 0. Completar todos los campos, incluida la fecha en formato 2027-02-06 09:00. |
| 7 a 9 | Reservar, consultar el historial y anular por número. |
| 10 y 11 | Mostrar la lista polimórfica completa o el resumen de guías y proveedores. |
| 0 | Cerrar el programa. Cada operación se guarda al completarse. |

## Cómo comprobar el control de cupos

Consultar T01, Ruta del Kuchen. Hay ocho plazas y dos ocupadas. En la opción 7 ingresar `12345678-5`, `T01` y `4`. El total es $100.000 y quedan dos plazas. Solicitar tres para `11111111-1` en la misma salida. La aplicación rechaza el pedido. Reiniciar, consultar con 8, anular la reserva 2 con 9 y volver a buscar T01. Quedan seis plazas.

## Diseño y continuidad del proyecto

| Paquete | Clases y funciones |
| --- | --- |
| ui | FinalMain controla la consola y recupera el menú ante entradas inválidas. |
| model | Ficha hereda de Persona, que encapsula los datos de contacto y una Direccion. Cliente, GuiaAsignado y Proveedor especializan Ficha. Transporte y Alojamiento heredan de Proveedor. Rut valida el dígito con módulo 11. |
| model | Tour representa una oferta del catálogo. Salida concreta su horario, actividades, tarifa, capacidad y responsables. Reserva guarda la tarifa pactada y el estado para conservar el historial. |
| model y data | Registrable conserva mostrarResumen y agrega métodos por defecto para registrar y mostrar datos. GestorEntidades reutiliza GuiaTuristico y ColaboradorExterno en la opción 11. |
| service | Agencia guarda un LinkedHashMap, recorre listas polimórficas, sobrecarga agregar y usa instanceof para verificar los roles. Solo las reservas activas ocupan plazas. |
| data | Archivos utiliza GestorDatos para leer el catálogo, reconstruye las referencias por RUT y código, y guarda los cambios en TXT. |
| util y exceptions | Validacion comprueba datos de contacto. Validar comprueba cantidades y texto. RutInvalidoException distingue errores del identificador. |

[Formatos de archivos y documentación de actividades anteriores](LlanquihueTourApp/README.md)
