package javman.modelo;

import javman.app.Config;

public class Tablero {

    private final char[][] celdas;
    private int puntosRestantes;

    public Tablero() {
        celdas = new char[Config.FILAS][Config.COLUMNAS];
        reiniciar();
    }

    public void reiniciar() {
        puntosRestantes = 0;
        for (int fila = 0; fila < Config.FILAS; fila++) {
            String linea = Mapa.FILAS[fila];
            for (int columna = 0; columna < Config.COLUMNAS; columna++) {
                char valor = linea.charAt(columna);
                celdas[fila][columna] = valor;
                if (valor == '.' || valor == 'o') {
                    puntosRestantes++;
                }
            }
        }
    }

    public char getCelda(int fila, int columna) {
        if (fila < 0 || fila >= Config.FILAS) {
            return '#';
        }
        return celdas[fila][normalizarColumna(columna)];
    }

    public boolean esPared(int fila, int columna) {
        return getCelda(fila, columna) == '#';
    }

    public boolean esTransitable(int fila, int columna) {
        char valor = getCelda(fila, columna);
        return valor != '#' && valor != '-';
    }

    public boolean esTransitableOjos(int fila, int columna) {
        return getCelda(fila, columna) != '#';
    }

    public int comer(int fila, int columna) {
        if (fila < 0 || fila >= Config.FILAS) {
            return 0;
        }
        int col = normalizarColumna(columna);
        char valor = celdas[fila][col];
        if (valor == '.') {
            celdas[fila][col] = ' ';
            puntosRestantes--;
            return 10;
        }
        if (valor == 'o') {
            celdas[fila][col] = ' ';
            puntosRestantes--;
            return 50;
        }
        return 0;
    }

    public int getPuntosRestantes() {
        return puntosRestantes;
    }

    public boolean quedanPuntos() {
        return puntosRestantes > 0;
    }

    public boolean esPowerPellet(int fila, int columna) {
        return getCelda(fila, columna) == 'o';
    }

    public boolean enTunel(int fila, int columna) {
        return fila == 14 && (normalizarColumna(columna) < 6
                || normalizarColumna(columna) > 21);
    }

    public static int normalizarColumna(int columna) {
        return ((columna % Config.COLUMNAS) + Config.COLUMNAS) % Config.COLUMNAS;
    }

    public Direccion direccionHacia(int fila, int columna, int objetivoFila,
            int objetivoColumna) {
        int inicio = fila * Config.COLUMNAS + normalizarColumna(columna);
        int objetivo = objetivoFila * Config.COLUMNAS + normalizarColumna(objetivoColumna);
        if (inicio == objetivo) {
            return Direccion.NINGUNA;
        }

        int total = Config.FILAS * Config.COLUMNAS;
        int[] anterior = new int[total];
        boolean[] visitado = new boolean[total];
        for (int i = 0; i < total; i++) {
            anterior[i] = -1;
        }

        java.util.ArrayDeque<Integer> cola = new java.util.ArrayDeque<>();
        cola.add(inicio);
        visitado[inicio] = true;

        while (!cola.isEmpty()) {
            int actual = cola.poll();
            int f = actual / Config.COLUMNAS;
            int c = actual % Config.COLUMNAS;
            for (Direccion dir : new Direccion[]{Direccion.ARRIBA,
                Direccion.IZQUIERDA, Direccion.ABAJO, Direccion.DERECHA}) {
                int nf = f + dir.getDy();
                int nc = normalizarColumna(c + dir.getDx());
                if (nf < 0 || nf >= Config.FILAS) {
                    continue;
                }
                int siguiente = nf * Config.COLUMNAS + nc;
                if (visitado[siguiente] || !esTransitableOjos(nf, nc)) {
                    continue;
                }
                visitado[siguiente] = true;
                anterior[siguiente] = actual;
                if (siguiente == objetivo) {
                    return primerPaso(anterior, inicio, objetivo);
                }
                cola.add(siguiente);
            }
        }
        return Direccion.NINGUNA;
    }

    private Direccion primerPaso(int[] anterior, int inicio, int objetivo) {
        int actual = objetivo;
        while (anterior[actual] != -1 && anterior[actual] != inicio) {
            actual = anterior[actual];
        }
        int f = inicio / Config.COLUMNAS;
        int c = inicio % Config.COLUMNAS;
        int nf = actual / Config.COLUMNAS;
        int nc = actual % Config.COLUMNAS;
        int df = nf - f;
        int dc = nc - c;
        for (Direccion dir : Direccion.values()) {
            if (dir != Direccion.NINGUNA && dir.getDx() == dc && dir.getDy() == df) {
                return dir;
            }
        }
        return Direccion.NINGUNA;
    }
}
