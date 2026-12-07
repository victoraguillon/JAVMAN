package javman.persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import javman.modelo.Puntaje;

public final class FormatoPuntajes {

    private static final int MAGIA = 0x5041434D;
    private static final int VERSION = 1;
    private static final int MAXIMO_REGISTROS = 1000;

    private FormatoPuntajes() {
    }

    public static void guardar(Path ruta, List<Puntaje> puntajes) throws IOException {
        Path temporal = ruta.resolveSibling(ruta.getFileName().toString() + ".tmp");
        try (DataOutputStream salida = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(temporal)))) {
            salida.writeInt(MAGIA);
            salida.writeInt(VERSION);
            salida.writeInt(puntajes.size());
            for (Puntaje puntaje : puntajes) {
                salida.writeUTF(puntaje.getNombre());
                salida.writeInt(puntaje.getPuntos());
                salida.writeInt(puntaje.getNivel());
                salida.writeLong(puntaje.getFechaMillis());
            }
        }
        try {
            Files.move(temporal, ruta, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temporal, ruta, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static List<Puntaje> cargar(Path ruta) throws IOException {
        List<Puntaje> puntajes = new ArrayList<>();
        if (!Files.exists(ruta)) {
            return puntajes;
        }
        try (DataInputStream entrada = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(ruta)))) {
            if (entrada.readInt() != MAGIA) {
                throw new IOException("Cabecera de puntajes inválida.");
            }
            int version = entrada.readInt();
            if (version != VERSION) {
                throw new IOException("Versión de puntajes no soportada: " + version);
            }
            int cantidad = entrada.readInt();
            if (cantidad < 0 || cantidad > MAXIMO_REGISTROS) {
                throw new IOException("Cantidad de puntajes inválida: " + cantidad);
            }
            for (int i = 0; i < cantidad; i++) {
                String nombre = entrada.readUTF();
                int puntos = entrada.readInt();
                int nivel = entrada.readInt();
                long fecha = entrada.readLong();
                if (nombre == null || nombre.isBlank() || puntos < 0 || nivel < 1) {
                    continue;
                }
                puntajes.add(new Puntaje(nombre, puntos, nivel, fecha));
            }
        }
        return puntajes;
    }
}
