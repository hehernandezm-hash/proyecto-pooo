# Proyecto POO: Ricos BBQ

## Integrantes
- Kevin Eduardo Lesmes Leiva
- Marcela Sofia Pineda Rodriguez
- Juan David Pinzon Hurtado
- Diego Andres Betancourt Garcia
- Helen Tatiana Hernandez Moreno

## Requisitos
- JDK 17 o superior.
- NetBeans opcional; el proyecto conserva la configuración Ant de NetBeans.

## Ejecución
Al ejecutar `src.Main` sin argumentos se abre la interfaz gráfica. También se puede iniciar desde la consola con el argumento `--consola`.

Desde la raíz del repositorio, una compilación directa puede hacerse así:

```sh
javac --release 17 -d build/classes mi_app/src/*.java
java -cp build/classes src.Main
```

Para la versión de consola:

```sh
java -cp build/classes src.Main --consola
```

## Datos guardados
El programa guarda inventario, mesas, pedidos, facturas, caja, ventas y el pedido en curso en `datos/restaurante.dat`, relativo al directorio de ejecución. La interfaz guarda los cambios al realizarlos y vuelve a guardar al cerrar la ventana.
