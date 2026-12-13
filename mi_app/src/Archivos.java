package src;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/** Guarda y carga el estado del restaurante en datos/restaurante.dat. */
public final class Archivos {
    private static final Path ARCHIVO = Paths.get("datos", "restaurante.dat");
    private static final Path ARCHIVO_TEMPORAL = Paths.get("datos", "restaurante.tmp");

    private Archivos() {
    }

    /**
     * Si es la primera ejecución, crea el estado inicial.
     * Los errores de lectura se propagan para evitar sobrescribir un archivo dañado.
     */
    public static DatosRestaurante cargar() throws IOException, ClassNotFoundException {
        if (!Files.exists(ARCHIVO)) {
            return new DatosRestaurante();
        }

        try (ObjectInputStream entrada =
                new ObjectInputStream(Files.newInputStream(ARCHIVO))) {
            Object contenido = entrada.readObject();
            if (!(contenido instanceof DatosRestaurante)) {
                throw new IOException("El archivo no contiene datos del restaurante.");
            }
            return (DatosRestaurante) contenido;
        }
    }

    /**
     * Escribe primero en un temporal y luego reemplaza el archivo anterior.
     */
    public static void guardar(DatosRestaurante datos) throws IOException {
        Files.createDirectories(ARCHIVO.getParent());

        try (ObjectOutputStream salida =
                new ObjectOutputStream(Files.newOutputStream(ARCHIVO_TEMPORAL))) {
            salida.writeObject(datos);
        }

        try {
            Files.move(ARCHIVO_TEMPORAL, ARCHIVO,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(ARCHIVO_TEMPORAL, ARCHIVO,
                    StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
