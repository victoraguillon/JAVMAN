package javman.app;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;

public final class Config {

    private Config() {
    }

    public static final int TILE = 8;
    public static final int COLUMNAS = 28;
    public static final int FILAS = 31;

    public static final int ANCHO_LOGICO = 224;
    public static final int ALTO_LOGICO = 288;
    public static final int OFFSET_Y = 24;

    /**
     * Escala entera del lienzo. Se ajusta sola para que la ventana completa
     * entre en la pantalla, evitando que los botones inferiores queden fuera
     * del escritorio en monitores bajos.
     */
    public static final int ESCALA = calcularEscala();

    public static final int ANCHO_VENTANA = ANCHO_LOGICO * ESCALA;
    public static final int ALTO_VENTANA = ALTO_LOGICO * ESCALA;

    private static int calcularEscala() {
        try {
            Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getMaximumWindowBounds();
            int vertical = (area.height - 48) / ALTO_LOGICO;
            int horizontal = (area.width - 48) / ANCHO_LOGICO;
            return Math.max(1, Math.min(3, Math.min(vertical, horizontal)));
        } catch (RuntimeException ex) {
            return 3;
        }
    }

    public static final double VELOCIDAD_BASE = 78.0;
    public static final double VELOCIDAD_PACMAN = 0.80;
    public static final double VELOCIDAD_FANTASMA = 0.75;
    public static final double VELOCIDAD_ASUSTADO = 0.50;
    public static final double VELOCIDAD_OJOS = 1.80;
    public static final double VELOCIDAD_TUNEL = 0.40;

    public static final int VIDAS_INICIALES = 3;
    public static final int PUNTOS_VIDA_EXTRA = 10000;
    public static final int MAXIMO_PUNTAJES = 10;
    public static final int MAXIMO_CARACTERES_NOMBRE = 12;

    public static final int FILA_INICIO = 23;
    public static final int COLUMNA_INICIO = 13;
    public static final int FILA_PUERTA = 12;
    public static final int COLUMNA_PUERTA = 13;
    public static final int FILA_FRUTA = 17;
    public static final int COLUMNA_FRUTA = 13;

    public static final int[] VALOR_FRUTA = {
        100, 300, 500, 700, 1000, 2000, 3000, 5000
    };

    private static final double[] DURACION_ASUSTADO = {
        6.0, 5.0, 4.0, 3.0, 2.0, 5.0, 2.0, 2.0, 1.0, 5.0,
        2.0, 1.0, 1.0, 3.0, 1.0, 1.0, 0.0, 1.0, 0.0, 0.0, 0.0
    };

    private static final double[] DURACION_FASE = {
        7.0, 20.0, 7.0, 20.0, 5.0, 20.0, 5.0, 20.0, 5.0, 20.0
    };

    public static double multiplicadorNivel(int nivel) {
        return Math.min(1.45, 1.0 + 0.05 * (nivel - 1));
    }

    public static double duracionAsustado(int nivel) {
        int indice = Math.min(nivel - 1, DURACION_ASUSTADO.length - 1);
        return Math.max(0.0, DURACION_ASUSTADO[indice]);
    }

    public static double duracionFase(int indice) {
        int posicion = Math.min(indice, DURACION_FASE.length - 1);
        return DURACION_FASE[posicion];
    }

    public static int valorFruta(int nivel) {
        int indice = Math.min(nivel - 1, VALOR_FRUTA.length - 1);
        return VALOR_FRUTA[indice];
    }
}
