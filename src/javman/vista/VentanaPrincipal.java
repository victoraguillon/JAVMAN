package javman.vista;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javman.app.Config;
import javman.controlador.ControladorJuego;
import javman.modelo.Puntaje;

public class VentanaPrincipal extends JFrame {

    private static final String MENU = "menu";
    private static final String JUEGO = "juego";
    private static final String RANKING = "ranking";
    private static final String INSTRUCCIONES = "instrucciones";
    private static final String NOMBRE = "nombre";

    private final CardLayout tarjetas;
    private final JPanel contenedor;
    private final PanelJuego panelJuego;
    private final PanelMenu panelMenu;
    private final PanelRanking panelRanking;
    private final PanelInstrucciones panelInstrucciones;
    private final PanelNombre panelNombre;

    public VentanaPrincipal(ControladorJuego controlador) {
        super("JAVMAN");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        tarjetas = new CardLayout();
        contenedor = new JPanel(tarjetas);
        contenedor.setPreferredSize(new Dimension(Config.ANCHO_VENTANA,
                Config.ALTO_VENTANA));

        panelJuego = new PanelJuego(controlador);
        panelMenu = new PanelMenu(controlador);
        panelRanking = new PanelRanking(controlador);
        panelInstrucciones = new PanelInstrucciones(controlador);
        panelNombre = new PanelNombre(controlador);

        contenedor.add(panelMenu, MENU);
        contenedor.add(panelJuego, JUEGO);
        contenedor.add(panelRanking, RANKING);
        contenedor.add(panelInstrucciones, INSTRUCCIONES);
        contenedor.add(panelNombre, NOMBRE);

        setContentPane(contenedor);
        pack();
        setLocationRelativeTo(null);
    }

    public void mostrarMenu() {
        tarjetas.show(contenedor, MENU);
        panelMenu.requestFocusInWindow();
    }

    public void mostrarJuego() {
        tarjetas.show(contenedor, JUEGO);
        panelJuego.requestFocusInWindow();
    }

    public void mostrarRanking(List<Puntaje> puntajes) {
        panelRanking.actualizar(puntajes);
        tarjetas.show(contenedor, RANKING);
        panelRanking.requestFocusInWindow();
    }

    public void mostrarInstrucciones() {
        tarjetas.show(contenedor, INSTRUCCIONES);
        panelInstrucciones.requestFocusInWindow();
    }

    public void mostrarNombre(int puntos, int nivel) {
        panelNombre.configurar(puntos, nivel);
        tarjetas.show(contenedor, NOMBRE);
        panelNombre.requestFocusInWindow();
    }

    public void repintarJuego() {
        panelJuego.repaint();
    }
}
