package javman.controlador;

import javax.swing.Timer;
import javman.modelo.Juego;

public class BucleJuego {

    private static final int INTERVALO_MS = 16;
    private static final double PASO_MAXIMO = 0.05;

    private final Timer temporizador;
    private final Juego juego;
    private final ControladorJuego controlador;

    private long ultimoNano;

    public BucleJuego(Juego juego, ControladorJuego controlador) {
        this.juego = juego;
        this.controlador = controlador;
        this.temporizador = new Timer(INTERVALO_MS, e -> tick());
        this.temporizador.setCoalesce(true);
    }

    public void iniciar() {
        ultimoNano = System.nanoTime();
        temporizador.start();
    }

    public void detener() {
        temporizador.stop();
    }

    private void tick() {
        long ahora = System.nanoTime();
        double dt = (ahora - ultimoNano) / 1_000_000_000.0;
        ultimoNano = ahora;
        if (dt <= 0.0) {
            dt = 0.001;
        }
        if (dt > PASO_MAXIMO) {
            dt = PASO_MAXIMO;
        }
        juego.actualizar(dt);
        controlador.refrescarJuego();
    }
}
