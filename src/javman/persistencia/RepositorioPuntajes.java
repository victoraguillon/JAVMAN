package javman.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javman.app.Config;
import javman.modelo.Puntaje;

public class RepositorioPuntajes {

    private final Path ruta;

    public RepositorioPuntajes() {
        this(Paths.get("datos", "puntajes.dat"));
    }

    public RepositorioPuntajes(Path ruta) {
        this.ruta = ruta;
    }

    public List<Puntaje> cargar() {
        try {
            List<Puntaje> puntajes = FormatoPuntajes.cargar(ruta);
            Collections.sort(puntajes);
            return limitar(puntajes);
        } catch (IOException ex) {
            respaldarArchivoCorrupto();
            return new ArrayList<>();
        }
    }

    public void agregar(Puntaje puntaje) {
        List<Puntaje> puntajes = cargar();
        puntajes.add(puntaje);
        Collections.sort(puntajes);
        puntajes = limitar(puntajes);
        try {
            Files.createDirectories(ruta.toAbsolutePath().getParent());
            FormatoPuntajes.guardar(ruta, puntajes);
        } catch (IOException ex) {
            System.err.println("No se pudo guardar el puntaje: " + ex.getMessage());
        }
    }

    private List<Puntaje> limitar(List<Puntaje> puntajes) {
        if (puntajes.size() <= Config.MAXIMO_PUNTAJES) {
            return puntajes;
        }
        return new ArrayList<>(puntajes.subList(0, Config.MAXIMO_PUNTAJES));
    }

    private void respaldarArchivoCorrupto() {
        if (!Files.exists(ruta)) {
            return;
        }
        String marca = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path respaldo = ruta.resolveSibling("puntajes-" + marca + ".bak");
        try {
            Files.move(ruta, respaldo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            System.err.println("No se pudo respaldar el archivo corrupto: "
                    + ex.getMessage());
        }
    }
}
