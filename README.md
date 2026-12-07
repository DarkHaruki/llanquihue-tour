# Llanquihue Tour

Proyecto de Desarrollo Orientado a Objetos I para representar y gestionar servicios turísticos de Llanquihue.

La actividad actual aplica herencia y polimorfismo: distintos servicios se almacenan en una lista común y muestran su información mediante métodos sobrescritos.

## Ejecutar

Se requiere Java 17 o superior. Desde la carpeta `LlanquihueTourApp`:

```powershell
$fuentes = Get-ChildItem -Path src -Recurse -Filter *.java
javac --release 17 -encoding UTF-8 -d out $fuentes.FullName
java -cp out ui.Main
```

[Abrir el proyecto](LlanquihueTourApp/README.md)
