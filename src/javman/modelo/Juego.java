package javman.modelo;

import java.util.ArrayList;
import java.util.List;
import javman.app.Config;

public class Juego {

    public enum Evento {
        INICIO, PUNTO, POWER, FANTASMA, FRUTA, MUERTE, NIVEL, VIDA_EXTRA
    }

    private final Tablero tablero;
    private final JavMan javman;
    private final List<Fantasma> fantasmas;
    private final List<Evento> eventos = new ArrayList<>();

    private EstadoJuego estado;
    private int puntaje;
    private int vidas;
    private int nivel;
    private boolean vidaExtraEntregada;

    private double tiempoListo;
    private boolean gameOverPendiente;
    private boolean nivelPendiente;

    private double tiempoAsustado;
    private int fantasmasComidos;
    private int indiceFase;
    private boolean modoScatter;
    private double tiempoModo;

    private int puntosComidosNivel;
    private boolean frutaActiva;
    private int valorFruta;
    private double tiempoFruta;
    private boolean frutaGenerada70;
    private boolean frutaGenerada170;

    public Juego() {
        tablero = new Tablero();
        javman = new JavMan();
        fantasmas = new ArrayList<>();
        estado = EstadoJuego.MENU;
        puntaje = 0;
        vidas = Config.VIDAS_INICIALES;
        nivel = 1;
        reiniciarTemporizadoresNivel();
        prepararFantasmas();
    }

    public void iniciarPartida() {
        puntaje = 0;
        vidas = Config.VIDAS_INICIALES;
        nivel = 1;
        vidaExtraEntregada = false;
        gameOverPendiente = false;
        nivelPendiente = false;
        eventos.clear();
        tablero.reiniciar();
        reiniciarTemporizadoresNivel();
        reiniciarPosiciones();
        estado = EstadoJuego.LISTO;
        tiempoListo = 2.0;
        emitir(Evento.INICIO);
    }

    private void prepararNivel() {
        tablero.reiniciar();
        reiniciarTemporizadoresNivel();
        reiniciarPosiciones();
        gameOverPendiente = false;
        nivelPendiente = false;
        estado = EstadoJuego.LISTO;
        tiempoListo = 2.0;
        emitir(Evento.NIVEL);
    }

    private void reiniciarTemporizadoresNivel() {
        tiempoAsustado = 0.0;
        fantasmasComidos = 0;
        indiceFase = 0;
        modoScatter = true;
        tiempoModo = Config.duracionFase(0);
        puntosComidosNivel = 0;
        frutaActiva = false;
        valorFruta = 0;
        tiempoFruta = 0.0;
        frutaGenerada70 = false;
        frutaGenerada170 = false;
    }

    private void reiniciarPosiciones() {
        javman.reiniciar();
        javman.setVelocidad(Config.VELOCIDAD_BASE * Config.VELOCIDAD_PACMAN
                * Config.multiplicadorNivel(nivel));
        prepararFantasmas();
    }

    private void prepararFantasmas() {
        fantasmas.clear();
        double velocidad = Config.VELOCIDAD_BASE * Config.VELOCIDAD_FANTASMA
                * Config.multiplicadorNivel(nivel);

        Fantasma blinky = new Fantasma(Fantasma.Tipo.BLINKY, 11, 13,
                Fantasma.Estado.NORMAL);
        Fantasma pinky = new Fantasma(Fantasma.Tipo.PINKY, 13, 13,
                Fantasma.Estado.CASA);
        Fantasma inky = new Fantasma(Fantasma.Tipo.INKY, 13, 11,
                Fantasma.Estado.CASA);
        Fantasma clyde = new Fantasma(Fantasma.Tipo.CLYDE, 13, 15,
                Fantasma.Estado.CASA);

        for (Fantasma fantasma : new Fantasma[]{blinky, pinky, inky, clyde}) {
            fantasma.setVelocidadBase(velocidad);
            fantasmas.add(fantasma);
        }
    }

    public void actualizar(double dt) {
        if (estado == EstadoJuego.LISTO) {
            tiempoListo -= dt;
            if (tiempoListo <= 0.0) {
                if (gameOverPendiente) {
                    estado = EstadoJuego.GAME_OVER;
                } else if (nivelPendiente) {
                    nivel++;
                    prepararNivel();
                } else {
                    estado = EstadoJuego.JUGANDO;
                }
            }
            return;
        }
        if (estado != EstadoJuego.JUGANDO) {
            return;
        }

        javman.setVelocidad(Config.VELOCIDAD_BASE * Config.VELOCIDAD_PACMAN
                * Config.multiplicadorNivel(nivel));
        javman.actualizar(dt, tablero);
        comerPunto();
        actualizarModos(dt);
        actualizarFantasmas(dt);
        actualizarFruta(dt);
        comprobarColisiones();

        if (estado == EstadoJuego.JUGANDO && !tablero.quedanPuntos()) {
            nivelPendiente = true;
            estado = EstadoJuego.LISTO;
            tiempoListo = 2.0;
        }
    }

    private void comerPunto() {
        int fila = javman.getFila();
        int columna = javman.getColumna();
        boolean power = tablero.esPowerPellet(fila, columna);
        int puntos = tablero.comer(fila, columna);
        if (puntos <= 0) {
            return;
        }
        sumarPuntos(puntos);
        puntosComidosNivel++;
        emitir(power ? Evento.POWER : Evento.PUNTO);
        if (power) {
            asustarFantasmas();
        }
        if (!frutaGenerada70 && puntosComidosNivel >= 70) {
            generarFruta();
            frutaGenerada70 = true;
        }
        if (!frutaGenerada170 && puntosComidosNivel >= 170) {
            generarFruta();
            frutaGenerada170 = true;
        }
    }

    private void asustarFantasmas() {
        double duracion = Config.duracionAsustado(nivel);
        if (duracion <= 0.0) {
            return;
        }
        tiempoAsustado = duracion;
        fantasmasComidos = 0;
        for (Fantasma fantasma : fantasmas) {
            fantasma.asustar();
        }
    }

    private void actualizarModos(double dt) {
        if (tiempoAsustado > 0.0) {
            tiempoAsustado -= dt;
            if (tiempoAsustado <= 0.0) {
                tiempoAsustado = 0.0;
                for (Fantasma fantasma : fantasmas) {
                    fantasma.calmar();
                }
            }
            return;
        }

        tiempoModo -= dt;
        if (tiempoModo <= 0.0) {
            indiceFase++;
            modoScatter = indiceFase % 2 == 0;
            tiempoModo = Config.duracionFase(indiceFase);
        }
    }

    private void actualizarFantasmas(double dt) {
        for (Fantasma fantasma : fantasmas) {
            if (fantasma.estaEnCasa()) {
                if (fantasma.getTipo() == Fantasma.Tipo.PINKY
                        && puntosComidosNivel >= 7) {
                    fantasma.liberar();
                } else if (fantasma.getTipo() == Fantasma.Tipo.INKY
                        && puntosComidosNivel >= 17) {
                    fantasma.liberar();
                } else if (fantasma.getTipo() == Fantasma.Tipo.CLYDE
                        && puntosComidosNivel >= 32) {
                    fantasma.liberar();
                }
            }
        }

        int pacFila = javman.getFila();
        int pacColumna = javman.getColumna();
        Direccion direccionPac = javman.getDireccion();

        for (Fantasma fantasma : fantasmas) {
            int objetivoFila = pacFila;
            int objetivoColumna = pacColumna;

            if (fantasma.getTipo() == Fantasma.Tipo.PINKY) {
                objetivoFila = pacFila + direccionPac.getDy() * 4;
                objetivoColumna = Tablero.normalizarColumna(
                        pacColumna + direccionPac.getDx() * 4);
            } else if (fantasma.getTipo() == Fantasma.Tipo.INKY) {
                int pf = pacFila + direccionPac.getDy() * 2;
                int pc = Tablero.normalizarColumna(
                        pacColumna + direccionPac.getDx() * 2);
                Fantasma blinky = buscarFantasma(Fantasma.Tipo.BLINKY);
                if (blinky != null) {
                    objetivoFila = 2 * pf - blinky.getFila();
                    objetivoColumna = Tablero.normalizarColumna(
                            2 * pc - blinky.getColumna());
                }
            } else if (fantasma.getTipo() == Fantasma.Tipo.CLYDE) {
                double df = fantasma.getFila() - pacFila;
                double dc = fantasma.getColumna() - pacColumna;
                if (df * df + dc * dc <= 64.0) {
                    objetivoFila = 0;
                    objetivoColumna = 30;
                }
            }

            if (modoScatter && tiempoAsustado <= 0.0) {
                switch (fantasma.getTipo()) {
                    case BLINKY:
                        objetivoFila = 0;
                        objetivoColumna = 25;
                        break;
                    case PINKY:
                        objetivoFila = 0;
                        objetivoColumna = 2;
                        break;
                    case INKY:
                        objetivoFila = 30;
                        objetivoColumna = 27;
                        break;
                    default:
                        objetivoFila = 30;
                        objetivoColumna = 0;
                        break;
                }
            }

            fantasma.setObjetivo(objetivoFila, objetivoColumna);
            fantasma.actualizar(dt, tablero);
        }
    }

    private Fantasma buscarFantasma(Fantasma.Tipo tipo) {
        for (Fantasma fantasma : fantasmas) {
            if (fantasma.getTipo() == tipo) {
                return fantasma;
            }
        }
        return null;
    }

    private void generarFruta() {
        frutaActiva = true;
        valorFruta = Config.valorFruta(nivel);
        tiempoFruta = 9.5;
    }

    private void actualizarFruta(double dt) {
        if (!frutaActiva) {
            return;
        }
        tiempoFruta -= dt;
        if (tiempoFruta <= 0.0) {
            frutaActiva = false;
            return;
        }
        double dx = javman.getX() - (Config.COLUMNA_FRUTA * Config.TILE
                + Config.TILE / 2.0);
        double dy = javman.getY() - (Config.FILA_FRUTA * Config.TILE
                + Config.TILE / 2.0);
        if (dx * dx + dy * dy <= 64.0) {
            sumarPuntos(valorFruta);
            frutaActiva = false;
            emitir(Evento.FRUTA);
        }
    }

    private void comprobarColisiones() {
        for (Fantasma fantasma : fantasmas) {
            if (fantasma.estaEnCasa() || fantasma.esOjos()) {
                continue;
            }
            double dx = javman.getX() - fantasma.getX();
            double dy = javman.getY() - fantasma.getY();
            if (dx * dx + dy * dy > 36.0) {
                continue;
            }
            if (fantasma.estaComestible()) {
                fantasmasComidos++;
                int potencia = Math.min(fantasmasComidos - 1, 3);
                sumarPuntos(200 * (1 << potencia));
                fantasma.comido();
                emitir(Evento.FANTASMA);
            } else if (fantasma.estaPeligroso()) {
                perderVida();
                return;
            }
        }
    }

    private void perderVida() {
        vidas--;
        tiempoAsustado = 0.0;
        emitir(Evento.MUERTE);
        if (vidas <= 0) {
            gameOverPendiente = true;
            estado = EstadoJuego.LISTO;
            tiempoListo = 1.6;
        } else {
            estado = EstadoJuego.LISTO;
            tiempoListo = 1.6;
            reiniciarPosiciones();
        }
    }

    private void sumarPuntos(int puntos) {
        puntaje += puntos;
        if (!vidaExtraEntregada && puntaje >= Config.PUNTOS_VIDA_EXTRA) {
            vidas++;
            vidaExtraEntregada = true;
            emitir(Evento.VIDA_EXTRA);
        }
    }

    private void emitir(Evento evento) {
        eventos.add(evento);
    }

    public List<Evento> consumirEventos() {
        if (eventos.isEmpty()) {
            return List.of();
        }
        List<Evento> copia = new ArrayList<>(eventos);
        eventos.clear();
        return copia;
    }

    public void setDireccion(Direccion direccion) {
        if (estado == EstadoJuego.JUGANDO) {
            javman.setDireccion(direccion);
        }
    }

    public void alternarPausa() {
        if (estado == EstadoJuego.JUGANDO) {
            estado = EstadoJuego.PAUSA;
        } else if (estado == EstadoJuego.PAUSA) {
            estado = EstadoJuego.JUGANDO;
        }
    }

    public void volverAlMenu() {
        eventos.clear();
        estado = EstadoJuego.MENU;
    }

    public EstadoJuego getEstado() {
        return estado;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getVidas() {
        return vidas;
    }

    public int getNivel() {
        return nivel;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public JavMan getJavMan() {
        return javman;
    }

    public List<Fantasma> getFantasmas() {
        return fantasmas;
    }

    public boolean isFrutaActiva() {
        return frutaActiva;
    }

    public int getValorFruta() {
        return valorFruta;
    }

    public double getTiempoAsustado() {
        return tiempoAsustado;
    }

    public double getTiempoListo() {
        return tiempoListo;
    }
}
