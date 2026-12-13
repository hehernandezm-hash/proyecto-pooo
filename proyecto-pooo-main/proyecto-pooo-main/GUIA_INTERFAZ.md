# Interfaz gráfica

Se agregó una interfaz Swing con pestañas para inventario, mesas, pedidos, caja y reportes. El programa conserva el menú de consola.

## Abrir en NetBeans

Abre la carpeta `proyecto-pooo-main-gui` como proyecto. Ejecuta `src.Main` para abrir la interfaz. Si quieres usar el menú anterior en consola, ejecuta `src.Main` con el argumento `--consola`.

## Compilar y ejecutar desde PowerShell

Desde la carpeta `proyecto-pooo-main-gui`:

```powershell
New-Item -ItemType Directory -Force build\classes | Out-Null
$archivosJava = Get-ChildItem mi_app\src -Filter *.java -File | ForEach-Object { $_.FullName }
javac -d build\classes $archivosJava
java -cp build\classes src.Main
```

Para abrir la versión de consola:

```powershell
java -cp build\classes src.Main --consola
```
