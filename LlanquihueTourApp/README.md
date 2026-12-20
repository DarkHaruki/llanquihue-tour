# LlanquihueTourApp

David Soto · Desarrollo Orientado a Objetos I · Duoc UC Online

## Semana 9 · Evaluación Final Transversal

Ejecutar **ui.FinalMain** desde esta carpeta con Java 17 o superior. [Instrucciones de compilación, menú y demostración](../README.md).

### Archivos en resources

Se usa UTF-8. El catálogo original `tours.txt` separa nombre, tipo y precio con punto y coma. Las opciones 5 y 6 toman el nombre y precio base de ese catálogo. Cada salida conserva su propia tarifa. Los tres nuevos archivos usan una barra vertical como separador y se leen en este orden.

1. `fichas.txt` — rol, RUT, nombre, correo, teléfono, calle, número, comuna y dato adicional (vacío para cliente, idioma para guía, vehículo para transporte o establecimiento para alojamiento).
2. `salidas.txt` — código, nombre, fecha y hora ISO, itinerario, RUT del guía, RUT del proveedor, precio en CLP y capacidad.
3. `reservas.txt` — número, RUT del cliente, código de salida, plazas, tarifa por persona y estado activo (true o false).

Los datos de demostración son ficticios. Si una fila es inválida, la carga se interrumpe con el nombre del archivo y la línea. Para restaurar el ejemplo, cerrar el programa, respaldar los TXT actuales y copiar los TXT de `test/datos` a `resources`.

El prototipo presupone una instancia abierta y una ficha por RUT. Controla cupos por salida. La coordinación de horarios entre salidas y los pagos quedan fuera del prototipo.

---

## Semana 6 · Servicios turísticos

La actividad usa herencia simple para compartir el nombre y la duración de los servicios turísticos. Cada subclase agrega un atributo propio y sobrescribe `toString()` para mostrar sus datos completos.

| Paquete | Clase | Responsabilidad |
| --- | --- | --- |
| `model` | `ServicioTuristico` | Guarda el nombre y la duración en horas. |
| `model` | `RutaGastronomica` | Agrega el número de paradas. |
| `model` | `PaseoLacustre` | Agrega el tipo de embarcación. |
| `model` | `ExcursionCultural` | Agrega el lugar histórico. |
| `data` | `GestorServicios` | Crea seis ejemplos y los almacena en una lista de `ServicioTuristico`. |
| `ui` | `Main` | Recorre la lista y muestra los servicios en consola. |

## Semana 7 · Polimorfismo y colecciones genéricas

La jerarquía ahora define `mostrarInformacion()` en `ServicioTuristico` y lo sobrescribe en cada subclase con `@Override`. `GestorServicios` reúne seis objetos de distintos tipos en un `List<ServicioTuristico>`. `Main` recorre la lista con `for-each` y llama al método desde una referencia de la superclase, por lo que cada servicio muestra su información específica mediante despacho polimórfico.

Para compilar y ejecutar esta actividad desde la carpeta `LlanquihueTourApp`:

```powershell
$fuentes = Get-ChildItem -Path src -Recurse -Filter *.java
javac --release 17 -encoding UTF-8 -d out $fuentes.FullName
java -cp out ui.Main
```

### Ejecutar Main

En IntelliJ IDEA, abre `LlanquihueTourApp` con un JDK 17 o superior y ejecuta `src/ui/Main.java`. Si el IDE no reconoce los paquetes, marca `src` como **Sources Root**.

También se puede ejecutar desde la carpeta `LlanquihueTourApp` en PowerShell:

```powershell
$fuentes = Get-ChildItem -Path src -Recurse -Filter *.java
javac --release 17 -encoding UTF-8 -d out $fuentes.FullName
java -cp out ui.Main
```

## Semana 8 · Interfaces, polimorfismo y GUI

La aplicación incorpora una interfaz gráfica para registrar guías turísticos, vehículos y colaboradores externos. Las tres clases heredan de `EntidadAgencia` e implementan `Registrable`, cuyo método `mostrarResumen()` entrega los datos propios de cada tipo. `GestorEntidades` mantiene un `ArrayList<Registrable>`, recorre sus elementos y usa `instanceof` para agregar información específica de cada entidad.

### Ejecutar la actividad de Semana 8

En IntelliJ IDEA, ejecuta `src/ui/EntidadesMain.java` con Java 17 o superior. La ventana permite ingresar los tres tipos de entidades, consultar el resumen y salir. Los datos se mantienen en memoria durante la ejecución.

Desde PowerShell, ubicado en `LlanquihueTourApp`:

```powershell
$fuentes = Get-ChildItem -Path src -Recurse -Filter *.java
javac --release 17 -encoding UTF-8 -d out $fuentes.FullName
java -cp out ui.EntidadesMain
```
## Actividades anteriores

El registro de personas de Llanquihue Tour carga guías, operadores locales y proveedores de transporte desde un CSV. La consola permite listar los registros, buscar por una parte del nombre y filtrar por categoría. El proyecto también incluye el catálogo de tours de la Semana 4.

## Paquetes y clases

| Paquete | Clases |
| --- | --- |
| `model` | `Persona` contiene su propia `Direccion`. `Empleado` extiende `Persona` y agrega la categoría. `Tour` representa un servicio del catálogo. |
| `data` | `LectorPersonas` lee el CSV en UTF-8. `GestorDatos` lee el archivo de tours. |
| `service` | `RegistroPersonas` almacena los objetos en un `ArrayList`, controla correos duplicados y realiza las consultas. |
| `util` | `Validacion` comprueba campos obligatorios, correo y teléfono. |
| `ui` | `RegistroMain` abre el registro de personas. `CatalogoMain` ejecuta el catálogo de tours de la Semana 4. |

## Ejecutar en IntelliJ IDEA

1. Abre la carpeta `LlanquihueTourApp` y selecciona un JDK 17 o superior.
2. Si `src` aparece como carpeta normal, márcala como **Sources Root**.
3. Abre `src/ui/RegistroMain.java` y ejecuta el método `main`. Usa `LlanquihueTourApp` como directorio de trabajo para que el programa encuentre el CSV.

El archivo de ejemplo carga seis personas con datos ficticios. En la opción **2**, escribe `munoz` para encontrar a Daniela Muñoz. En la opción **3**, escribe `guia turistico` para ver los dos guías. Las consultas aceptan mayúsculas y texto sin tildes.

## Ejecutar el JAR

Desde `LlanquihueTourApp`, con Java 17 o superior:

```sh
java -jar dist/LlanquihueTourApp.jar
java -jar dist/LlanquihueTourApp.jar resources/personas.csv
```

Para reconstruir el JAR en PowerShell desde la carpeta del proyecto:

```powershell
$fuentes = Get-ChildItem -Path src -Recurse -Filter *.java
javac --release 17 -encoding UTF-8 -d out $fuentes.FullName
jar --create --file dist/LlanquihueTourApp.jar --main-class ui.RegistroMain -C out .
```

## Archivo de datos

`resources/personas.csv` usa el encabezado `nombre;correo;telefono;calle;numero;comuna;categoria`. Cada fila contiene siete campos separados por punto y coma. El lector indica el número de línea de los registros inválidos o con correo repetido y continúa con las filas siguientes. Si falta el archivo o el encabezado es incorrecto, la aplicación informa el error y termina.
