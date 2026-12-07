package javman.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javman.app.Config;

public class Fantasma {

    public enum Tipo {
        BLINKY, PINKY, INKY, CLYDE
    }

    public enum Estado {
        CASA, SALIENDO, NORMAL, ASUSTADO, OJOS
    }

    private static final Random AZAR = new Random();

    private final Tipo tipo;
    private int fila;
    private int columna;
    private double progreso;
    private Direccion direccion;
    private Estado estado;
    private double velocidadBase;
    private double esperaCasa;
    private boolean revivido;
    private int objetivoFila;
    private int objetivoColumna;

    public Fantasma(Tipo tipo, int fila, int columna, Estado estado) {
        this.tipo = tipo;
        reiniciar(fila, columna, estado);
    }

    public final void reiniciar(int fila, int columna, Estado estado) {
        this.fila = fila;
        this.columna = columna;
        this.progreso = 0.0;
        this.direccion = Direccion.NINGUNA;
        this.estado = estado;
        this.esperaCasa = 0.0;
        this.revivido = false;
        this.objetivoFila = fila;
        this.objetivoColumna = columna;
    }

    public void setVelocidadBase(double velocidadBase) {
        this.velocidadBase = velocidadBase;
    }

    public void setObjetivo(int fila, int columna) {
        this.objetivoFila = fila;
        this.objetivoColumna = columna;
    }

    public void liberar() {
        fila = Config.FILA_PUERTA;
        columna = Config.COLUMNA_PUERTA;
        progreso = 0.0;
        direccion = Direccion.ARRIBA;
        estado = Estado.NORMAL;
        revivido = false;
        esperaCasa = 0.0;
    }

    public void asustar() {
        if (estado == Estado.NORMAL) {
            estado = Estado.ASUSTADO;
        }
    }

    public void calmar() {
        if (estado == Estado.ASUSTADO) {
            estado = Estado.NORMAL;
        }
    }

    public void comido() {
        estado = Estado.OJOS;
        progreso = 0.0;
    }

    public void actualizar(double dt, Tablero tablero) {
        if (estado == Estado.CASA) {
            if (revivido) {
                esperaCasa -= dt;
                if (esperaCasa <= 0.0) {
                    liberar();
                }
            }
            return;
        }
        if (estado == Estado.SALIENDO) {
            liberar();
        }

        if (progreso <= 0.0001) {
            progreso = 0.0;
            Direccion nueva = elegirDireccion(tablero);
            if (nueva == Direccion.NINGUNA) {
                return;
            }
            direccion = nueva;
        }

        double distancia = velocidadActual(tablero) * dt;
        int guardia = 0;
        while (distancia > 0.0001 && guardia++ < 64) {
            double hastaCentro = (1.0 - progreso) * Config.TILE;
            if (distancia < hastaCentro) {
                progreso += distancia / Config.TILE;
                return;
            }
            distancia -= hastaCentro;
            fila = fila + direccion.getDy();
            columna = Tablero.normalizarColumna(columna + direccion.getDx());
            progreso = 0.0;

            if (estado == Estado.OJOS && fila == Config.FILA_PUERTA
                    && (columna == 13 || columna == 14)) {
                entrarCasa();
                return;
            }

            Direccion nueva = elegirDireccion(tablero);
            if (nueva == Direccion.NINGUNA) {
                direccion = Direccion.NINGUNA;
                return;
            }
            direccion = nueva;
        }
    }

    private void entrarCasa() {
        fila = 13;
        columna = 13;
        progreso = 0.0;
        direccion = Direccion.NINGUNA;
        estado = Estado.CASA;
        revivido = true;
        esperaCasa = 0.8;
    }

    private Direccion elegirDireccion(Tablero tablero) {
        if (estado == Estado.OJOS) {
            Direccion directa = tablero.direccionHacia(fila, columna,
                    Config.FILA_PUERTA, Config.COLUMNA_PUERTA);
            if (directa != Direccion.NINGUNA) {
                return directa;
            }
            if (fila == Config.FILA_PUERTA
                    && (columna == 13 || columna == 14)) {
                entrarCasa();
                return Direccion.NINGUNA;
            }
        }

        List<Direccion> opciones = new ArrayList<>();
        boolean ojos = estado == Estado.OJOS;
        for (Direccion dir : Direccion.values()) {
            if (dir == Direccion.NINGUNA) {
                continue;
            }
            if (dir == direccion.opuesta()) {
                continue;
            }
            if (puedeIr(tablero, dir, ojos)) {
                opciones.add(dir);
            }
        }
        if (opciones.isEmpty()) {
            Direccion atras = direccion.opuesta();
            if (atras != Direccion.NINGUNA && puedeIr(tablero, atras, ojos)) {
                opciones.add(atras);
            }
        }
        if (opciones.isEmpty()) {
            return Direccion.NINGUNA;
        }

        if (estado == Estado.ASUSTADO) {
            return opciones.get(AZAR.nextInt(opciones.size()));
        }

        Direccion mejor = opciones.get(0);
        double mejorDistancia = Double.MAX_VALUE;
        for (Direccion dir : opciones) {
            int nf = fila + dir.getDy();
            int nc = Tablero.normalizarColumna(columna + dir.getDx());
            double df = nf - objetivoFila;
            double dc = nc - objetivoColumna;
            double distancia = df * df + dc * dc;
            if (distancia < mejorDistancia) {
                mejorDistancia = distancia;
                mejor = dir;
            }
        }
        return mejor;
    }

    private boolean puedeIr(Tablero tablero, Direccion dir, boolean ojos) {
        int nf = fila + dir.getDy();
        int nc = columna + dir.getDx();
        return ojos ? tablero.esTransitableOjos(nf, nc)
                : tablero.esTransitable(nf, nc);
    }

    private double velocidadActual(Tablero tablero) {
        double velocidad = velocidadBase;
        if (estado == Estado.ASUSTADO) {
            velocidad *= Config.VELOCIDAD_ASUSTADO;
        } else if (estado == Estado.OJOS) {
            velocidad *= Config.VELOCIDAD_OJOS;
        } else if (tablero.enTunel(fila, columna)) {
            velocidad *= Config.VELOCIDAD_TUNEL;
        }
        return velocidad;
    }

    public double getX() {
        return columna * Config.TILE + Config.TILE / 2.0
                + direccion.getDx() * progreso * Config.TILE;
    }

    public double getY() {
        return fila * Config.TILE + Config.TILE / 2.0
                + direccion.getDy() * progreso * Config.TILE;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public Estado getEstado() {
        return estado;
    }

    public boolean estaEnCasa() {
        return estado == Estado.CASA;
    }

    public boolean estaRevivido() {
        return revivido;
    }

    public boolean estaPeligroso() {
        return estado == Estado.NORMAL;
    }

    public boolean estaComestible() {
        return estado == Estado.ASUSTADO;
    }

    public boolean esOjos() {
        return estado == Estado.OJOS;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public Direccion getDireccion() {
        return direccion;
    }
}
