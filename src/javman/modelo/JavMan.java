package javman.modelo;

import javman.app.Config;

public class JavMan {

    private int fila;
    private int columna;
    private double progreso;
    private Direccion direccion;
    private Direccion deseada;
    private double velocidad;
    private double boca;
    private boolean vivo;

    public JavMan() {
        reiniciar();
    }

    public final void reiniciar() {
        fila = Config.FILA_INICIO;
        columna = Config.COLUMNA_INICIO;
        progreso = 0.0;
        direccion = Direccion.NINGUNA;
        deseada = Direccion.NINGUNA;
        boca = 0.0;
        vivo = true;
    }

    public void setDireccion(Direccion nueva) {
        if (nueva != null && nueva != Direccion.NINGUNA) {
            deseada = nueva;
        }
    }

    public void setVelocidad(double velocidad) {
        this.velocidad = velocidad;
    }

    public void actualizar(double dt, Tablero tablero) {
        if (!vivo) {
            return;
        }
        boca += dt * 12.0;

        if (progreso <= 0.0001) {
            progreso = 0.0;
            if (puedeAvanzar(tablero, deseada)) {
                direccion = deseada;
            }
            if (direccion == Direccion.NINGUNA
                    || !puedeAvanzar(tablero, direccion)) {
                direccion = Direccion.NINGUNA;
                return;
            }
        }

        if (deseada != Direccion.NINGUNA && deseada == direccion.opuesta()
                && progreso > 0.0) {
            fila = envolverFila(fila + direccion.getDy());
            columna = Tablero.normalizarColumna(columna + direccion.getDx());
            progreso = 1.0 - progreso;
            direccion = deseada;
        }

        double distancia = velocidad * dt;
        int guardia = 0;
        while (distancia > 0.0001 && guardia++ < 64) {
            double hastaCentro = (1.0 - progreso) * Config.TILE;
            if (distancia < hastaCentro) {
                progreso += distancia / Config.TILE;
                return;
            }
            distancia -= hastaCentro;
            fila = envolverFila(fila + direccion.getDy());
            columna = Tablero.normalizarColumna(columna + direccion.getDx());
            progreso = 0.0;

            if (puedeAvanzar(tablero, deseada)) {
                direccion = deseada;
            }
            if (!puedeAvanzar(tablero, direccion)) {
                direccion = Direccion.NINGUNA;
                return;
            }
        }
    }

    private boolean puedeAvanzar(Tablero tablero, Direccion dir) {
        if (dir == null || dir == Direccion.NINGUNA) {
            return false;
        }
        return tablero.esTransitable(fila + dir.getDy(),
                columna + dir.getDx());
    }

    private int envolverFila(int nuevaFila) {
        return nuevaFila;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public int getFilaSiguiente() {
        return fila + direccion.getDy();
    }

    public int getColumnaSiguiente() {
        return Tablero.normalizarColumna(columna + direccion.getDx());
    }

    public double getX() {
        return columna * Config.TILE + Config.TILE / 2.0
                + direccion.getDx() * progreso * Config.TILE;
    }

    public double getY() {
        return fila * Config.TILE + Config.TILE / 2.0
                + direccion.getDy() * progreso * Config.TILE;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public double getBoca() {
        return boca;
    }

    public boolean isVivo() {
        return vivo;
    }

    public void setVivo(boolean vivo) {
        this.vivo = vivo;
    }

    public double getProgreso() {
        return progreso;
    }
}
