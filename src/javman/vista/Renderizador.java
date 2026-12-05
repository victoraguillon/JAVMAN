package javman.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import javman.app.Config;
import javman.modelo.Direccion;
import javman.modelo.EstadoJuego;
import javman.modelo.Fantasma;
import javman.modelo.JavMan;
import javman.modelo.Juego;
import javman.modelo.Tablero;

public class Renderizador {

    private final Juego juego;
    private final Font fuenteChica = new Font("Monospaced", Font.BOLD, 8);
    private final Font fuenteMedia = new Font("Monospaced", Font.BOLD, 11);
    private final Font fuenteGrande = new Font("Monospaced", Font.BOLD, 16);

    public Renderizador(Juego juego) {
        this.juego = juego;
    }

    public void dibujar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(Paleta.FONDO);
        g.fillRect(0, 0, Config.ANCHO_LOGICO, Config.ALTO_LOGICO);

        dibujarHud(g);
        dibujarLaberinto(g);
        dibujarFruta(g);
        dibujarFantasmas(g);
        dibujarJavMan(g);
        dibujarMensajes(g);
    }

    private void dibujarHud(Graphics2D g) {
        g.setFont(fuenteChica);
        g.setColor(Paleta.APAGADO);
        g.drawString("PUNTOS", 8, 8);
        g.setColor(Paleta.TEXTO);
        g.setFont(fuenteMedia);
        g.drawString(String.format("%06d", juego.getPuntaje()), 8, 19);

        g.setFont(fuenteChica);
        g.setColor(Paleta.APAGADO);
        g.drawString("NIVEL", Config.ANCHO_LOGICO - 42, 8);
        g.setColor(Paleta.AMARILLO);
        g.setFont(fuenteMedia);
        g.drawString(String.valueOf(juego.getNivel()), Config.ANCHO_LOGICO - 20, 19);

        int y = Config.ALTO_LOGICO - 9;
        for (int i = 0; i < juego.getVidas(); i++) {
            dibujarPacmanMini(g, 10 + i * 12, y);
        }

        g.setFont(fuenteChica);
        g.setColor(Paleta.APAGADO);
        g.drawString("NIVEL " + juego.getNivel(), 96, y + 3);
        g.drawString("P: PAUSA", Config.ANCHO_LOGICO - 54, y + 3);
    }

    private void dibujarPacmanMini(Graphics2D g, int x, int y) {
        g.setColor(Paleta.AMARILLO);
        g.fill(new Arc2D.Double(x - 4, y - 4, 8, 8, 30, 300, Arc2D.PIE));
    }

    private void dibujarLaberinto(Graphics2D g) {
        Tablero tablero = juego.getTablero();
        long ahora = System.currentTimeMillis();

        for (int fila = 0; fila < Config.FILAS; fila++) {
            for (int columna = 0; columna < Config.COLUMNAS; columna++) {
                char valor = tablero.getCelda(fila, columna);
                int x = columna * Config.TILE;
                int y = fila * Config.TILE + Config.OFFSET_Y;

                if (valor == '#') {
                    dibujarPared(g, tablero, fila, columna, x, y);
                } else if (valor == '.') {
                    g.setColor(Paleta.PUNTO);
                    g.fillRect(x + 3, y + 3, 2, 2);
                } else if (valor == 'o') {
                    double pulso = 2.0 + 0.9 * (Math.sin(ahora / 180.0) + 1.0) / 2.0;
                    g.setColor(new Color(255, 224, 176, 90));
                    g.fill(new Ellipse2D.Double(x + 4 - pulso - 1,
                            y + 4 - pulso - 1, (pulso + 1) * 2, (pulso + 1) * 2));
                    g.setColor(Paleta.PUNTO);
                    g.fill(new Ellipse2D.Double(x + 4 - pulso, y + 4 - pulso,
                            pulso * 2, pulso * 2));
                } else if (valor == '-') {
                    g.setColor(Paleta.PUERTA);
                    g.fillRect(x, y + 3, Config.TILE, 2);
                }
            }
        }
    }

    private void dibujarPared(Graphics2D g, Tablero tablero, int fila, int columna,
            int x, int y) {
        g.setColor(Paleta.PARED_OSCURA);
        g.fillRect(x, y, Config.TILE, Config.TILE);

        g.setColor(Paleta.PARED);
        if (!tablero.esPared(fila - 1, columna)) {
            g.fillRect(x, y, Config.TILE, 1);
        }
        if (!tablero.esPared(fila + 1, columna)) {
            g.fillRect(x, y + Config.TILE - 1, Config.TILE, 1);
        }
        if (!tablero.esPared(fila, columna - 1)) {
            g.fillRect(x, y, 1, Config.TILE);
        }
        if (!tablero.esPared(fila, columna + 1)) {
            g.fillRect(x + Config.TILE - 1, y, 1, Config.TILE);
        }
    }

    private void dibujarFruta(Graphics2D g) {
        if (!juego.isFrutaActiva()) {
            return;
        }
        int x = Config.COLUMNA_FRUTA * Config.TILE;
        int y = Config.FILA_FRUTA * Config.TILE + Config.OFFSET_Y;
        g.setColor(Paleta.ROJO);
        g.fill(new Ellipse2D.Double(x + 1, y + 4, 3.4, 3.4));
        g.fill(new Ellipse2D.Double(x + 4.4, y + 4, 3.4, 3.4));
        g.setColor(Paleta.CIAN);
        g.setStroke(new BasicStroke(0.8f));
        g.drawLine(x + 4, y + 4, x + 5, y + 1);
        g.drawLine(x + 5, y + 1, x + 7, y + 1);
    }

    private void dibujarFantasmas(Graphics2D g) {
        for (Fantasma fantasma : juego.getFantasmas()) {
            double x = fantasma.getX();
            double y = fantasma.getY() + Config.OFFSET_Y;
            Color color = colorDe(fantasma);

            if (fantasma.esOjos()) {
                dibujarOjos(g, x, y, fantasma.getDireccion(), Paleta.CIAN);
                continue;
            }

            g.setColor(color);
            g.fill(new Arc2D.Double(x - 4, y - 5, 8, 8, 0, 180, Arc2D.PIE));
            g.fillRect((int) Math.round(x - 4), (int) Math.round(y - 1), 8, 5);

            int[] xs = {(int) Math.round(x - 4), (int) Math.round(x - 2),
                (int) Math.round(x), (int) Math.round(x + 2),
                (int) Math.round(x + 4)};
            int[] ys = {(int) Math.round(y + 4), (int) Math.round(y + 2),
                (int) Math.round(y + 4), (int) Math.round(y + 2),
                (int) Math.round(y + 4)};
            g.fillPolygon(xs, ys, 5);

            if (fantasma.estaComestible()) {
                g.setColor(Paleta.BLANCO);
                g.fillRect((int) Math.round(x - 2), (int) Math.round(y - 2), 1, 1);
                g.fillRect((int) Math.round(x + 1), (int) Math.round(y - 2), 1, 1);
                g.drawLine((int) Math.round(x - 2), (int) Math.round(y + 2),
                        (int) Math.round(x + 2), (int) Math.round(y + 2));
            } else {
                dibujarOjos(g, x, y, fantasma.getDireccion(), Paleta.BLANCO);
            }
        }
    }

    private void dibujarOjos(Graphics2D g, double x, double y, Direccion direccion,
            Color color) {
        g.setColor(color);
        g.fill(new Ellipse2D.Double(x - 2.4, y - 2.6, 2.6, 3.0));
        g.fill(new Ellipse2D.Double(x + 0.2, y - 2.6, 2.6, 3.0));

        double dx = direccion.getDx() * 0.6;
        double dy = direccion.getDy() * 0.6;
        g.setColor(new Color(0x101040));
        g.fill(new Ellipse2D.Double(x - 1.5 + dx, y - 1.8 + dy, 1.2, 1.4));
        g.fill(new Ellipse2D.Double(x + 1.1 + dx, y - 1.8 + dy, 1.2, 1.4));
    }

    private Color colorDe(Fantasma fantasma) {
        if (fantasma.estaComestible()) {
            if (juego.getTiempoAsustado() < 2.0
                    && (System.currentTimeMillis() / 180) % 2 == 0) {
                return Paleta.BLANCO;
            }
            return new Color(0x3344FF);
        }
        switch (fantasma.getTipo()) {
            case BLINKY:
                return Paleta.ROJO;
            case PINKY:
                return Paleta.ROSA;
            case INKY:
                return Paleta.CIAN;
            default:
                return Paleta.NARANJA;
        }
    }

    private void dibujarJavMan(Graphics2D g) {
        JavMan javman = juego.getJavMan();
        double x = javman.getX();
        double y = javman.getY() + Config.OFFSET_Y;

        int base;
        switch (javman.getDireccion()) {
            case ARRIBA:
                base = 90;
                break;
            case IZQUIERDA:
                base = 180;
                break;
            case ABAJO:
                base = 270;
                break;
            default:
                base = 0;
                break;
        }

        double apertura = 10.0 + 22.0 * Math.abs(Math.sin(javman.getBoca()));
        g.setColor(Paleta.AMARILLO);
        g.fill(new Arc2D.Double(x - 4, y - 4, 8, 8,
                base + apertura, 360.0 - apertura * 2.0, Arc2D.PIE));
    }

    private void dibujarMensajes(Graphics2D g) {
        EstadoJuego estado = juego.getEstado();
        if (estado == EstadoJuego.PAUSA) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, Config.ANCHO_LOGICO, Config.ALTO_LOGICO);
            dibujarCentrado(g, "PAUSA", Config.ALTO_LOGICO / 2 - 10,
                    fuenteGrande, Paleta.AMARILLO);
            dibujarCentrado(g, "P para continuar", Config.ALTO_LOGICO / 2 + 10,
                    fuenteChica, Paleta.TEXTO);
            return;
        }
        if (estado == EstadoJuego.LISTO) {
            dibujarCentrado(g, "READY!", Config.ALTO_LOGICO / 2 + 10,
                    fuenteMedia, Paleta.AMARILLO);
        }
    }

    private void dibujarCentrado(Graphics2D g, String texto, int y, Font fuente,
            Color color) {
        g.setFont(fuente);
        g.setColor(color);
        int ancho = g.getFontMetrics().stringWidth(texto);
        g.drawString(texto, (Config.ANCHO_LOGICO - ancho) / 2, y);
    }
}
