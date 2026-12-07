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

    public Renderizador(Juego juego) {
        this.juego = juego;
    }

    /**
     * Dibuja el mundo del juego en la resolucion logica de 224 x 288. El texto
     * se dibuja aparte, a resolucion completa, para que quede nitido.
     */
    public void dibujarMundo(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(Paleta.FONDO);
        g.fillRect(0, 0, Config.ANCHO_LOGICO, Config.ALTO_LOGICO);

        dibujarLaberinto(g);
        dibujarFruta(g);
        dibujarFantasmas(g);
        dibujarJavMan(g);
    }

    /**
     * Dibuja el HUD y los mensajes sobre la imagen ya escalada. Al usar la
     * resolucion real de la ventana, las letras no se pixelan.
     */
    public void dibujarTexto(Graphics2D g, double escala) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_OFF);

        int ancho = redondear(Config.ANCHO_LOGICO * escala);
        int alto = redondear(Config.ALTO_LOGICO * escala);

        Font chica = Paleta.fuente(Font.BOLD, tamano(8, escala));
        Font media = Paleta.fuente(Font.BOLD, tamano(11, escala));
        Font grande = Paleta.fuente(Font.BOLD, tamano(17, escala));

        texto(g, "PUNTOS", x(8, escala), y(8, escala), chica,
                Paleta.APAGADO, escala);
        texto(g, String.format("%06d", juego.getPuntaje()), x(8, escala),
                y(19, escala), media, Paleta.TEXTO, escala);

        textoDerecha(g, "NIVEL", ancho - x(2, escala), y(8, escala), chica,
                Paleta.APAGADO, escala);
        textoDerecha(g, String.valueOf(juego.getNivel()), ancho - x(2, escala),
                y(19, escala), media, Paleta.AMARILLO, escala);

        int lineaVidas = y(279, escala);
        for (int i = 0; i < juego.getVidas(); i++) {
            dibujarPacmanMini(g, x(10 + i * 12, escala), lineaVidas, escala);
        }

        texto(g, "NIVEL " + juego.getNivel(), x(96, escala), y(282, escala),
                chica, Paleta.APAGADO, escala);
        textoDerecha(g, "P: PAUSA", ancho - x(2, escala), y(282, escala),
                chica, Paleta.APAGADO, escala);

        dibujarMensajes(g, escala, ancho, alto, chica, media, grande);
    }

    private void dibujarMensajes(Graphics2D g, double escala, int ancho,
            int alto, Font chica, Font media, Font grande) {
        EstadoJuego estado = juego.getEstado();
        if (estado == EstadoJuego.PAUSA) {
            g.setColor(new Color(0, 0, 0, 165));
            g.fillRect(0, 0, ancho, alto);
            textoCentrado(g, "PAUSA", alto / 2 - y(12, escala), grande,
                    Paleta.AMARILLO, escala, ancho);
            textoCentrado(g, "P para continuar", alto / 2 + y(14, escala),
                    chica, Paleta.TEXTO, escala, ancho);
            return;
        }
        if (estado == EstadoJuego.LISTO) {
            double pulso = 0.55 + 0.45
                    * Math.abs(Math.sin(System.currentTimeMillis() / 190.0));
            Color color = mezclar(Paleta.AMARILLO, Paleta.BRILLO, pulso);
            textoCentrado(g, "READY!", alto / 2 + y(12, escala), media, color,
                    escala, ancho);
        }
    }

    private void dibujarPacmanMini(Graphics2D g, int cx, int cy,
            double escala) {
        double radio = 4.0 * escala;
        g.setColor(Paleta.AMARILLO);
        g.fill(new Arc2D.Double(cx - radio, cy - radio, radio * 2, radio * 2,
                30, 300, Arc2D.PIE));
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
                    double pulso = 2.0 + 0.9
                            * (Math.sin(ahora / 180.0) + 1.0) / 2.0;
                    g.setColor(new Color(255, 224, 176, 90));
                    g.fill(new Ellipse2D.Double(x + 4 - pulso - 1,
                            y + 4 - pulso - 1, (pulso + 1) * 2,
                            (pulso + 1) * 2));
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

    private void dibujarPared(Graphics2D g, Tablero tablero, int fila,
            int columna, int x, int y) {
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
                g.fillRect((int) Math.round(x - 2), (int) Math.round(y - 2),
                        1, 1);
                g.fillRect((int) Math.round(x + 1), (int) Math.round(y - 2),
                        1, 1);
                g.drawLine((int) Math.round(x - 2), (int) Math.round(y + 2),
                        (int) Math.round(x + 2), (int) Math.round(y + 2));
            } else {
                dibujarOjos(g, x, y, fantasma.getDireccion(), Paleta.BLANCO);
            }
        }
    }

    private void dibujarOjos(Graphics2D g, double x, double y,
            Direccion direccion, Color color) {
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

        double apertura = 10.0 + 22.0
                * Math.abs(Math.sin(javman.getBoca()));
        g.setColor(Paleta.AMARILLO);
        g.fill(new Arc2D.Double(x - 4, y - 4, 8, 8,
                base + apertura, 360.0 - apertura * 2.0, Arc2D.PIE));
    }

    private void texto(Graphics2D g, String cadena, int x, int y, Font fuente,
            Color color, double escala) {
        g.setFont(fuente);
        int sombra = Math.max(1, redondear(escala * 0.7));
        g.setColor(Paleta.SOMBRA);
        g.drawString(cadena, x + sombra, y + sombra);
        g.setColor(color);
        g.drawString(cadena, x, y);
    }

    private void textoDerecha(Graphics2D g, String cadena, int derecha, int y,
            Font fuente, Color color, double escala) {
        g.setFont(fuente);
        int ancho = g.getFontMetrics().stringWidth(cadena);
        texto(g, cadena, derecha - ancho, y, fuente, color, escala);
    }

    private void textoCentrado(Graphics2D g, String cadena, int y, Font fuente,
            Color color, double escala, int anchoPanel) {
        g.setFont(fuente);
        int ancho = g.getFontMetrics().stringWidth(cadena);
        texto(g, cadena, (anchoPanel - ancho) / 2, y, fuente, color, escala);
    }

    private static int tamano(int base, double escala) {
        return Math.max(base, redondear(base * escala));
    }

    private static int x(int valor, double escala) {
        return redondear(valor * escala);
    }

    private static int y(int valor, double escala) {
        return redondear(valor * escala);
    }

    private static int redondear(double valor) {
        return (int) Math.round(valor);
    }

    private static Color mezclar(Color a, Color b, double factor) {
        double f = Math.max(0.0, Math.min(1.0, factor));
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * f),
                (int) Math.round(a.getGreen()
                        + (b.getGreen() - a.getGreen()) * f),
                (int) Math.round(a.getBlue()
                        + (b.getBlue() - a.getBlue()) * f));
    }
}
