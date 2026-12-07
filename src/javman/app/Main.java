package javman.app;

import javax.swing.SwingUtilities;
import javman.controlador.ControladorJuego;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> new ControladorJuego().iniciar());
    }
}
