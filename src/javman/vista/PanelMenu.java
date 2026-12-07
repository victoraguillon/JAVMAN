package javman.vista;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javman.controlador.ControladorJuego;

public class PanelMenu extends JPanel {

    private static final int OPCIONES = 3;

    private final ControladorJuego controlador;
    private final BotonArcade[] botones = new BotonArcade[OPCIONES];
    private final JLabel titulo;
    private final JLabel pista;
    private final Timer animador;

    private double tiempo;
    private int seleccion;

    public PanelMenu(ControladorJuego controlador) {
        this.controlador = controlador;
        setLayout(new BorderLayout());
        setBackground(Paleta.FONDO);
        setFocusable(true);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));

        titulo = new JLabel("JAVMAN");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(Paleta.fuente(Font.BOLD, 78));
        titulo.setForeground(Paleta.AMARILLO);

        JLabel subtitulo = new JLabel("come puntos, evita fantasmas");
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitulo.setFont(Paleta.fuente(Font.PLAIN, 16));
        subtitulo.setForeground(Paleta.APAGADO);

        botones[0] = crearBoton(0, "JUGAR", controlador::nuevaPartida);
        botones[1] = crearBoton(1, "RANKING", controlador::verRanking);
        botones[2] = crearBoton(2, "INSTRUCCIONES",
                controlador::verInstrucciones);

        pista = new JLabel("ENTER  JUGAR    R  RANKING    I  INSTRUCCIONES");
        pista.setAlignmentX(Component.CENTER_ALIGNMENT);
        pista.setFont(Paleta.fuente(Font.BOLD, 13));
        pista.setForeground(Paleta.APAGADO);

        columna.add(titulo);
        columna.add(Box.createVerticalStrut(6));
        columna.add(subtitulo);
        columna.add(Box.createVerticalStrut(38));
        for (int i = 0; i < OPCIONES; i++) {
            if (i > 0) {
                columna.add(Box.createVerticalStrut(14));
            }
            columna.add(botones[i]);
        }
        columna.add(Box.createVerticalStrut(22));
        columna.add(pista);

        centro.add(columna);
        add(centro, BorderLayout.CENTER);

        JLabel pie = new JLabel("Ruben Adarme  ::  Victor M. Aguillon",
                SwingConstants.CENTER);
        pie.setFont(Paleta.fuente(Font.PLAIN, 12));
        pie.setForeground(Paleta.APAGADO);
        pie.setBorder(new EmptyBorder(0, 0, 18, 0));
        add(pie, BorderLayout.SOUTH);

        instalarTeclas();
        actualizarSeleccion();

        animador = new Timer(33, e -> animar());
        animador.start();
    }

    private BotonArcade crearBoton(int indice, String texto, Runnable accion) {
        BotonArcade boton = new BotonArcade(texto);
        boton.addActionListener(e -> accion.run());
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                seleccion = indice;
                actualizarSeleccion();
            }
        });
        return boton;
    }

    private void animar() {
        if (!isShowing()) {
            return;
        }
        tiempo += 0.033;
        double onda = (Math.sin(tiempo * 2.2) + 1.0) / 2.0;
        titulo.setForeground(mezclar(Paleta.AMARILLO, Paleta.BRILLO,
                0.25 + 0.75 * onda));
        pista.setForeground(Math.sin(tiempo * 4.0) > -0.2
                ? Paleta.BRILLO : Paleta.APAGADO);
        repaint();
    }

    private void actualizarSeleccion() {
        for (int i = 0; i < OPCIONES; i++) {
            botones[i].setResaltado(i == seleccion);
        }
    }

    private void mover(int paso) {
        if (!isShowing()) {
            return;
        }
        seleccion = (seleccion + paso + OPCIONES) % OPCIONES;
        actualizarSeleccion();
    }

    private void activar() {
        if (!isShowing()) {
            return;
        }
        switch (seleccion) {
            case 0:
                controlador.nuevaPartida();
                break;
            case 1:
                controlador.verRanking();
                break;
            default:
                controlador.verInstrucciones();
                break;
        }
    }

    private void instalarTeclas() {
        InputMap entrada = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap acciones = getActionMap();
        enlazar(entrada, acciones, "pressed UP", "arribaMenu",
                () -> mover(-1));
        enlazar(entrada, acciones, "pressed DOWN", "abajoMenu",
                () -> mover(1));
        enlazar(entrada, acciones, "pressed W", "arribaMenuW",
                () -> mover(-1));
        enlazar(entrada, acciones, "pressed S", "abajoMenuS",
                () -> mover(1));
        enlazar(entrada, acciones, "pressed ENTER", "jugar",
                this::activar);
        enlazar(entrada, acciones, "pressed SPACE", "jugarEspacio",
                this::activar);
        enlazar(entrada, acciones, "pressed R", "ranking",
                () -> {
                    if (isShowing()) {
                        controlador.verRanking();
                    }
                });
        enlazar(entrada, acciones, "pressed I", "instrucciones",
                () -> {
                    if (isShowing()) {
                        controlador.verInstrucciones();
                    }
                });
        enlazar(entrada, acciones, "pressed M", "silencioMenu",
                Sonido::alternarSilencio);
    }

    private void enlazar(InputMap entrada, ActionMap acciones, String tecla,
            String nombre, Runnable accion) {
        entrada.put(KeyStroke.getKeyStroke(tecla), nombre);
        acciones.put(nombre, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        dibujarFondo(g2);
        dibujarBrilloTitulo(g2);
        dibujarDesfile(g2);
        g2.dispose();
    }

    private void dibujarFondo(Graphics2D g2) {
        int ancho = getWidth();
        int alto = getHeight();

        g2.setPaint(new GradientPaint(0, 0, Paleta.FONDO_ALTO,
                0, alto, Paleta.FONDO));
        g2.fillRect(0, 0, ancho, alto);

        for (int x = 0; x < ancho; x += 28) {
            for (int y = 0; y < alto; y += 28) {
                int alfa = 32 + (int) (18 * (Math.sin(tiempo * 1.8
                        + x * 0.04 + y * 0.03) + 1.0) / 2.0);
                g2.setColor(new Color(43, 59, 255, alfa));
                g2.fillRect(x, y, 2, 2);
            }
        }

        for (int i = 0; i < 70; i++) {
            double px = ruido(i * 3 + 1) * ancho;
            double py = ruido(i * 7 + 2) * alto;
            double onda = (Math.sin(tiempo * 1.6 + i * 0.9) + 1.0) / 2.0;
            int alfa = 20 + (int) (80 * onda);
            g2.setColor(new Color(242, 242, 255, alfa));
            int tamano = i % 5 == 0 ? 2 : 1;
            g2.fillRect((int) px, (int) py, tamano, tamano);
        }
    }

    private void dibujarBrilloTitulo(Graphics2D g2) {
        if (titulo.getWidth() <= 0) {
            return;
        }
        Rectangle r = SwingUtilities.convertRectangle(titulo.getParent(),
                titulo.getBounds(), this);
        double intensidad = (Math.sin(tiempo * 2.2) + 1.0) / 2.0;
        for (int i = 5; i >= 1; i--) {
            int alfa = 8 + (int) (14 * intensidad);
            g2.setColor(new Color(255, 225, 59, alfa));
            g2.fill(new RoundRectangle2D.Double(
                    r.x - i * 8, r.y - i * 5,
                    r.width + i * 16, r.height + i * 10, 40, 40));
        }
    }

    private void dibujarDesfile(Graphics2D g2) {
        int base = getHeight() - Math.max(70,
                Math.round(getHeight() * 0.137f));
        double recorrido = getWidth() + 300.0;
        double x = (tiempo * 62.0) % recorrido - 150.0;
        double bobbing = Math.sin(tiempo * 4.0) * 3.0;

        for (int i = 0; i < 5; i++) {
            g2.setColor(new Color(255, 224, 176, 110));
            g2.fill(new Ellipse2D.Double(x - 32 - i * 16, base + 7, 3, 3));
        }

        dibujarPacman(g2, x, base + bobbing, 11.0,
                12.0 + 20.0 * Math.abs(Math.sin(tiempo * 7.0)));

        Color[] colores = {Paleta.ROJO, Paleta.ROSA, Paleta.CIAN,
            Paleta.NARANJA};
        for (int i = 0; i < colores.length; i++) {
            double gx = x + 72 + i * 48;
            double gy = base + bobbing + Math.sin(tiempo * 4.0 + i) * 4.0;
            dibujarFantasma(g2, gx, gy, 9.0, colores[i], i % 2 == 0);
        }
    }

    private void dibujarPacman(Graphics2D g2, double cx, double cy,
            double radio, double apertura) {
        g2.setColor(Paleta.AMARILLO);
        g2.fill(new Arc2D.Double(cx - radio, cy - radio, radio * 2,
                radio * 2, apertura, 360.0 - apertura * 2.0, Arc2D.PIE));
    }

    private void dibujarFantasma(Graphics2D g2, double cx, double cy,
            double radio, Color color, boolean miraDerecha) {
        g2.setColor(color);
        g2.fill(new Arc2D.Double(cx - radio, cy - radio * 1.15,
                radio * 2, radio * 2, 0, 180, Arc2D.PIE));
        g2.fillRect((int) Math.round(cx - radio),
                (int) Math.round(cy - radio * 0.15),
                (int) Math.round(radio * 2), (int) Math.round(radio * 0.95));

        int[] xs = new int[5];
        int[] ys = new int[5];
        for (int i = 0; i < 5; i++) {
            xs[i] = (int) Math.round(cx - radio + i * radio / 2.0);
            ys[i] = (int) Math.round(cy + radio * (i % 2 == 0 ? 1.05 : 0.65));
        }
        g2.fillPolygon(xs, ys, 5);

        g2.setColor(Paleta.BLANCO);
        double ojoY = cy - radio * 0.45;
        g2.fill(new Ellipse2D.Double(cx - radio * 0.6, ojoY,
                radio * 0.5, radio * 0.6));
        g2.fill(new Ellipse2D.Double(cx + radio * 0.1, ojoY,
                radio * 0.5, radio * 0.6));
        g2.setColor(new Color(0x101040));
        double dx = miraDerecha ? radio * 0.18 : -radio * 0.05;
        g2.fill(new Ellipse2D.Double(cx - radio * 0.42 + dx,
                ojoY + radio * 0.2, radio * 0.24, radio * 0.26));
        g2.fill(new Ellipse2D.Double(cx + radio * 0.28 + dx,
                ojoY + radio * 0.2, radio * 0.24, radio * 0.26));
    }

    private static double ruido(int semilla) {
        double valor = Math.sin(semilla * 12.9898) * 43758.5453;
        return valor - Math.floor(valor);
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

    private static final class BotonArcade extends JButton {

        private boolean resaltado;

        BotonArcade(String texto) {
            super(texto);
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setFont(Paleta.fuente(Font.BOLD, 21));
            setForeground(Paleta.AMARILLO);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setRolloverEnabled(false);
            setMaximumSize(new Dimension(330, 54));
            setPreferredSize(new Dimension(330, 54));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        void setResaltado(boolean resaltado) {
            this.resaltado = resaltado;
            setForeground(resaltado ? Paleta.BRILLO : Paleta.AMARILLO);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int ancho = getWidth();
            int alto = getHeight();

            if (resaltado) {
                g2.setColor(new Color(255, 225, 59, 26));
                g2.fillRoundRect(-5, -5, ancho + 10, alto + 10, 24, 24);
            }

            g2.setColor(resaltado ? Paleta.PANEL_CLARO : Paleta.PANEL);
            g2.fillRoundRect(0, 0, ancho - 1, alto - 1, 16, 16);
            g2.setColor(resaltado ? Paleta.BRILLO : Paleta.PARED);
            g2.setStroke(new BasicStroke(resaltado ? 3.0f : 2.0f));
            g2.drawRoundRect(1, 1, ancho - 3, alto - 3, 16, 16);

            if (resaltado) {
                g2.setColor(Paleta.BRILLO);
                int medio = alto / 2;
                g2.fillPolygon(new int[]{16, 25, 16},
                        new int[]{medio - 7, medio, medio + 7}, 3);
                g2.fillPolygon(new int[]{ancho - 17, ancho - 26, ancho - 17},
                        new int[]{medio - 7, medio, medio + 7}, 3);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
