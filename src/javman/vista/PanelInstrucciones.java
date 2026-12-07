package javman.vista;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javman.controlador.ControladorJuego;

public class PanelInstrucciones extends JPanel {

    public PanelInstrucciones(ControladorJuego controlador) {
        setLayout(new BorderLayout());
        setBackground(Paleta.FONDO);
        setFocusable(true);

        JLabel titulo = new JLabel("CÓMO JUGAR", SwingConstants.CENTER);
        titulo.setFont(Paleta.fuente(Font.BOLD, 34));
        titulo.setForeground(Paleta.AMARILLO);
        titulo.setBorder(new EmptyBorder(28, 0, 18, 0));
        add(titulo, BorderLayout.NORTH);

        JTextArea texto = new JTextArea();
        texto.setEditable(false);
        texto.setOpaque(false);
        texto.setForeground(Paleta.TEXTO);
        texto.setFont(Paleta.fuente(Font.PLAIN, 15));
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setBorder(new EmptyBorder(6, 70, 6, 70));
        texto.setText(
                "OBJETIVO\n"
                + "Recorre el laberinto y come todos los puntos sin que los "
                + "fantasmas te atrapen.\n\n"
                + "PUNTAJES\n"
                + "  Punto ................ 10\n"
                + "  Pildora de poder ..... 50\n"
                + "  Fantasma comestible .. 200 / 400 / 800 / 1600\n"
                + "  Fruta ................ varía según el nivel\n\n"
                + "PILDORAS DE PODER\n"
                + "Al comer una pildora grande los fantasmas se vuelven azules "
                + "por unos segundos. Puedes comértelos y sumar puntos extra.\n\n"
                + "CONTROLES\n"
                + "  Flechas o WASD ....... mover a JAVMAN\n"
                + "  P .................... pausar o reanudar\n"
                + "  M .................... silenciar o activar sonido\n"
                + "  Esc .................. volver al menu\n"
                + "  Enter ................ confirmar en los menus\n\n"
                + "SONIDO\n"
                + "Los efectos se generan por codigo, sin archivos de audio.\n\n"
                + "VIDAS\n"
                + "Empiezas con 3 vidas. Ganas una vida extra al llegar a "
                + "10.000 puntos.\n\n"
                + "RANKING\n"
                + "Al terminar la partida puedes guardar tu nombre. Se "
                + "conservan los 10 mejores puntajes.\n");
        texto.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(texto);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        add(scroll, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER));
        sur.setOpaque(false);
        sur.setBorder(new EmptyBorder(10, 0, 26, 0));
        JButton volver = new JButton("VOLVER AL MENU");
        volver.setFont(Paleta.fuente(Font.BOLD, 15));
        volver.setForeground(Paleta.AMARILLO);
        volver.setBackground(Paleta.PANEL);
        volver.setFocusPainted(false);
        volver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        volver.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Paleta.PARED, 2),
                new EmptyBorder(8, 24, 8, 24)));
        volver.addActionListener(e -> controlador.volverAlMenu());
        sur.add(volver);
        add(sur, BorderLayout.SOUTH);
    }
}
