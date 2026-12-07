package javman.vista;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class Paleta {

    private Paleta() {
    }

    public static final Color FONDO = new Color(0x070714);
    public static final Color FONDO_ALTO = new Color(0x0C0C2A);
    public static final Color PANEL = new Color(0x10102A);
    public static final Color PANEL_CLARO = new Color(0x1A1A44);
    public static final Color PARED = new Color(0x2B3BFF);
    public static final Color PARED_OSCURA = new Color(0x101A6B);
    public static final Color PARED_BRILLO = new Color(0x6A7BFF);
    public static final Color PUNTO = new Color(0xFFE0B0);
    public static final Color AMARILLO = new Color(0xFFE13B);
    public static final Color BRILLO = new Color(0xFFF4B0);
    public static final Color ROJO = new Color(0xFF4D5E);
    public static final Color ROSA = new Color(0xFFA8D8);
    public static final Color CIAN = new Color(0x54E1FF);
    public static final Color NARANJA = new Color(0xFFB347);
    public static final Color BLANCO = Color.WHITE;
    public static final Color TEXTO = new Color(0xF2F2FF);
    public static final Color APAGADO = new Color(0x8790B8);
    public static final Color PUERTA = new Color(0xFFB8D8);
    public static final Color SOMBRA = new Color(0, 0, 0, 170);

    private static final String FAMILIA = elegirFamilia();

    private static String elegirFamilia() {
        Set<String> disponibles = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment()
                        .getAvailableFontFamilyNames()));
        if (disponibles.contains("Consolas")) {
            return "Consolas";
        }
        if (disponibles.contains("Lucida Console")) {
            return "Lucida Console";
        }
        return Font.MONOSPACED;
    }

    public static Font fuente(int estilo, int tamano) {
        return new Font(FAMILIA, estilo, tamano);
    }
}
