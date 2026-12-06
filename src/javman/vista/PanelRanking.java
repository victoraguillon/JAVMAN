package javman.vista;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javman.controlador.ControladorJuego;
import javman.modelo.Puntaje;

public class PanelRanking extends JPanel {

    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final JLabel mensaje;

    public PanelRanking(ControladorJuego controlador) {
        setLayout(new BorderLayout());
        setBackground(Paleta.FONDO);
        setFocusable(true);

        JPanel norte = new JPanel();
        norte.setOpaque(false);
        norte.setLayout(new BorderLayout());

        JLabel titulo = new JLabel("MEJORES PUNTAJES", SwingConstants.CENTER);
        titulo.setFont(Paleta.fuente(Font.BOLD, 32));
        titulo.setForeground(Paleta.AMARILLO);
        titulo.setBorder(new EmptyBorder(26, 0, 10, 0));
        norte.add(titulo, BorderLayout.NORTH);

        mensaje = new JLabel("Todavía no hay puntajes registrados",
                SwingConstants.CENTER);
        mensaje.setFont(Paleta.fuente(Font.PLAIN, 14));
        mensaje.setForeground(Paleta.APAGADO);
        mensaje.setBorder(new EmptyBorder(0, 0, 8, 0));
        mensaje.setVisible(false);
        norte.add(mensaje, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);

        modelo = new DefaultTableModel(
                new Object[]{"#", "NOMBRE", "PUNTOS", "NIVEL", "FECHA"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setFont(Paleta.fuente(Font.PLAIN, 15));
        tabla.setRowHeight(32);
        tabla.setBackground(Paleta.PANEL);
        tabla.setForeground(Paleta.TEXTO);
        tabla.setSelectionBackground(Paleta.PARED_OSCURA);
        tabla.setSelectionForeground(Paleta.BLANCO);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 6));
        tabla.setFillsViewportHeight(true);
        tabla.setFocusable(false);
        tabla.getTableHeader().setFont(Paleta.fuente(Font.BOLD, 14));
        tabla.getTableHeader().setBackground(Paleta.PARED_OSCURA);
        tabla.getTableHeader().setForeground(Paleta.TEXTO);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(34);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(170);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(170);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(new EmptyBorder(0, 62, 0, 62));
        scroll.getViewport().setBackground(Paleta.FONDO);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER));
        sur.setOpaque(false);
        sur.setBorder(new EmptyBorder(12, 0, 26, 0));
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

    public void actualizar(List<Puntaje> puntajes) {
        modelo.setRowCount(0);
        int posicion = 1;
        for (Puntaje puntaje : puntajes) {
            modelo.addRow(new Object[]{
                posicion++,
                puntaje.getNombre(),
                String.format("%06d", puntaje.getPuntos()),
                puntaje.getNivel(),
                puntaje.getFechaTexto()
            });
        }
        mensaje.setVisible(puntajes.isEmpty());
    }
}
