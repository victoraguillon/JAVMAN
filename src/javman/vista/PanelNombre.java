package javman.vista;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javman.app.Config;
import javman.controlador.ControladorJuego;

public class PanelNombre extends JPanel {

    private final ControladorJuego controlador;
    private final JLabel etiquetaPuntaje;
    private final JTextField campo;

    public PanelNombre(ControladorJuego controlador) {
        this.controlador = controlador;
        setLayout(new GridBagLayout());
        setBackground(Paleta.FONDO);
        setFocusable(true);

        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("FIN DEL JUEGO");
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(Paleta.fuente(Font.BOLD, 40));
        titulo.setForeground(Paleta.ROJO);

        etiquetaPuntaje = new JLabel("PUNTAJE 0   NIVEL 1");
        etiquetaPuntaje.setAlignmentX(Component.CENTER_ALIGNMENT);
        etiquetaPuntaje.setFont(Paleta.fuente(Font.BOLD, 18));
        etiquetaPuntaje.setForeground(Paleta.TEXTO);

        JLabel instruccion = new JLabel("Ingresa tu nombre para el ranking");
        instruccion.setAlignmentX(Component.CENTER_ALIGNMENT);
        instruccion.setFont(Paleta.fuente(Font.PLAIN, 14));
        instruccion.setForeground(Paleta.APAGADO);

        campo = new JTextField(Config.MAXIMO_CARACTERES_NOMBRE);
        campo.setFont(Paleta.fuente(Font.BOLD, 22));
        campo.setHorizontalAlignment(SwingConstants.CENTER);
        campo.setForeground(Paleta.AMARILLO);
        campo.setBackground(Paleta.PANEL);
        campo.setCaretColor(Paleta.AMARILLO);
        campo.setMaximumSize(new Dimension(320, 46));
        campo.setPreferredSize(new Dimension(320, 46));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Paleta.PARED, 2),
                new EmptyBorder(6, 12, 6, 12)));
        campo.addActionListener(e -> guardar());
        limitarNombre();

        JButton guardar = new JButton("GUARDAR");
        guardar.setAlignmentX(Component.CENTER_ALIGNMENT);
        guardar.setFont(Paleta.fuente(Font.BOLD, 18));
        guardar.setForeground(Paleta.AMARILLO);
        guardar.setBackground(Paleta.PANEL);
        guardar.setFocusPainted(false);
        guardar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        guardar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Paleta.PARED, 2),
                new EmptyBorder(10, 34, 10, 34)));
        guardar.addActionListener(e -> guardar());

        columna.add(titulo);
        columna.add(Box.createVerticalStrut(14));
        columna.add(etiquetaPuntaje);
        columna.add(Box.createVerticalStrut(34));
        columna.add(instruccion);
        columna.add(Box.createVerticalStrut(10));
        columna.add(campo);
        columna.add(Box.createVerticalStrut(18));
        columna.add(guardar);

        add(columna);
    }

    private void limitarNombre() {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String texto,
                    AttributeSet atributos) throws BadLocationException {
                if (texto == null) {
                    return;
                }
                if (fb.getDocument().getLength() + texto.length()
                        <= Config.MAXIMO_CARACTERES_NOMBRE) {
                    super.insertString(fb, offset, texto, atributos);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int longitud,
                    String texto, AttributeSet atributos)
                    throws BadLocationException {
                int disponible = Config.MAXIMO_CARACTERES_NOMBRE
                        - (fb.getDocument().getLength() - longitud);
                if (texto == null) {
                    super.replace(fb, offset, longitud, "", atributos);
                    return;
                }
                if (texto.length() <= disponible) {
                    super.replace(fb, offset, longitud, texto, atributos);
                } else {
                    super.replace(fb, offset, longitud,
                            texto.substring(0, Math.max(0, disponible)),
                            atributos);
                }
            }
        });
    }

    public void configurar(int puntos, int nivel) {
        etiquetaPuntaje.setText(String.format(
                "PUNTAJE %06d   NIVEL %d", puntos, nivel));
        campo.setText("");
        SwingUtilities.invokeLater(campo::requestFocusInWindow);
    }

    private void guardar() {
        if (!isShowing()) {
            return;
        }
        controlador.guardarPuntaje(campo.getText());
    }
}
