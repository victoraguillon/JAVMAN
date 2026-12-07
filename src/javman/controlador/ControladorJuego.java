package javman.controlador;

import javman.app.Config;
import javman.modelo.EstadoJuego;
import javman.modelo.Juego;
import javman.modelo.Puntaje;
import javman.persistencia.RepositorioPuntajes;
import javman.vista.Sonido;
import javman.vista.VentanaPrincipal;

public class ControladorJuego {

    private final Juego juego;
    private final RepositorioPuntajes repositorio;
    private final BucleJuego bucle;

    private VentanaPrincipal ventana;
    private boolean finProcesado;
    private int puntajeFinal;
    private int nivelFinal;

    public ControladorJuego() {
        this.juego = new Juego();
        this.repositorio = new RepositorioPuntajes();
        this.bucle = new BucleJuego(juego, this);
    }

    public void iniciar() {
        ventana = new VentanaPrincipal(this);
        ventana.setVisible(true);
        ventana.mostrarMenu();
    }

    public Juego getJuego() {
        return juego;
    }

    public void nuevaPartida() {
        finProcesado = false;
        puntajeFinal = 0;
        nivelFinal = 1;
        juego.iniciarPartida();
        ventana.mostrarJuego();
        bucle.iniciar();
    }

    public void refrescarJuego() {
        procesarEventos();
        ventana.repintarJuego();
        if (juego.getEstado() == EstadoJuego.GAME_OVER && !finProcesado) {
            finProcesado = true;
            bucle.detener();
            puntajeFinal = juego.getPuntaje();
            nivelFinal = juego.getNivel();
            ventana.mostrarNombre(puntajeFinal, nivelFinal);
        }
    }

    private void procesarEventos() {
        for (Juego.Evento evento : juego.consumirEventos()) {
            switch (evento) {
                case INICIO:
                    Sonido.reproducir(Sonido.Efecto.INICIO);
                    break;
                case PUNTO:
                    Sonido.reproducir(Sonido.Efecto.CHOMP);
                    break;
                case POWER:
                    Sonido.reproducir(Sonido.Efecto.POWER);
                    break;
                case FANTASMA:
                    Sonido.reproducir(Sonido.Efecto.FANTASMA);
                    break;
                case FRUTA:
                    Sonido.reproducir(Sonido.Efecto.FRUTA);
                    break;
                case MUERTE:
                    Sonido.reproducir(Sonido.Efecto.MUERTE);
                    break;
                case NIVEL:
                    Sonido.reproducir(Sonido.Efecto.NIVEL);
                    break;
                case VIDA_EXTRA:
                    Sonido.reproducir(Sonido.Efecto.VIDA_EXTRA);
                    break;
                default:
                    break;
            }
        }
    }

    public void guardarPuntaje(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.isEmpty()) {
            limpio = "JUGADOR";
        }
        if (limpio.length() > Config.MAXIMO_CARACTERES_NOMBRE) {
            limpio = limpio.substring(0, Config.MAXIMO_CARACTERES_NOMBRE);
        }
        Puntaje puntaje = new Puntaje(limpio.toUpperCase(), puntajeFinal,
                nivelFinal, System.currentTimeMillis());
        repositorio.agregar(puntaje);
        ventana.mostrarRanking(repositorio.cargar());
    }

    public void verRanking() {
        bucle.detener();
        ventana.mostrarRanking(repositorio.cargar());
    }

    public void verInstrucciones() {
        bucle.detener();
        ventana.mostrarInstrucciones();
    }

    public void volverAlMenu() {
        bucle.detener();
        juego.volverAlMenu();
        ventana.mostrarMenu();
    }

    public void alternarPausa() {
        EstadoJuego estado = juego.getEstado();
        if (estado == EstadoJuego.JUGANDO || estado == EstadoJuego.PAUSA) {
            juego.alternarPausa();
        }
    }
}
