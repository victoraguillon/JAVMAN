package javman.vista;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javman.app.Config;
import javman.controlador.ControladorJuego;
import javman.controlador.EntradaTeclado;

public class PanelJuego extends JPanel {

    private final ControladorJuego controlador;
    private final Renderizador renderizador;
    private final BufferedImage buffer;

    public PanelJuego(ControladorJuego controlador) {
        this.controlador = controlador;
        this.renderizador = new Renderizador(controlador.getJuego());
        this.buffer = new BufferedImage(Config.ANCHO_LOGICO, Config.ALTO_LOGICO,
                BufferedImage.TYPE_INT_RGB);

        setPreferredSize(new Dimension(Config.ANCHO_VENTANA, Config.ALTO_VENTANA));
        setBackground(Paleta.FONDO);
        setFocusable(true);
        setOpaque(true);

        EntradaTeclado.instalar(this, controlador);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
            }
        });
    }

    public ControladorJuego getControlador() {
        return controlador;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D lienzo = buffer.createGraphics();
        renderizador.dibujarMundo(lienzo);
        lienzo.dispose();

        Graphics2D salida = (Graphics2D) g.create();
        salida.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        salida.drawImage(buffer, 0, 0, getWidth(), getHeight(), null);
        salida.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        salida.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        salida.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        double escala = getWidth() / (double) Config.ANCHO_LOGICO;
        renderizador.dibujarTexto(salida, escala);
        salida.dispose();
    }
}
