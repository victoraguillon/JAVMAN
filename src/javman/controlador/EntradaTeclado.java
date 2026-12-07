package javman.controlador;

import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javman.modelo.Direccion;
import javman.vista.Sonido;

public final class EntradaTeclado {

    private EntradaTeclado() {
    }

    public static void instalar(JComponent componente, ControladorJuego controlador) {
        InputMap entrada = componente.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap acciones = componente.getActionMap();

        enlazar(entrada, acciones, "pressed UP", "arriba",
                () -> controlador.getJuego().setDireccion(Direccion.ARRIBA));
        enlazar(entrada, acciones, "pressed DOWN", "abajo",
                () -> controlador.getJuego().setDireccion(Direccion.ABAJO));
        enlazar(entrada, acciones, "pressed LEFT", "izquierda",
                () -> controlador.getJuego().setDireccion(Direccion.IZQUIERDA));
        enlazar(entrada, acciones, "pressed RIGHT", "derecha",
                () -> controlador.getJuego().setDireccion(Direccion.DERECHA));

        enlazar(entrada, acciones, "pressed W", "arribaW",
                () -> controlador.getJuego().setDireccion(Direccion.ARRIBA));
        enlazar(entrada, acciones, "pressed S", "abajoS",
                () -> controlador.getJuego().setDireccion(Direccion.ABAJO));
        enlazar(entrada, acciones, "pressed A", "izquierdaA",
                () -> controlador.getJuego().setDireccion(Direccion.IZQUIERDA));
        enlazar(entrada, acciones, "pressed D", "derechaD",
                () -> controlador.getJuego().setDireccion(Direccion.DERECHA));

        enlazar(entrada, acciones, "released P", "pausa",
                controlador::alternarPausa);
        enlazar(entrada, acciones, "released M", "silencio",
                Sonido::alternarSilencio);
        enlazar(entrada, acciones, "released ESCAPE", "menu",
                controlador::volverAlMenu);
    }

    private static void enlazar(InputMap entrada, ActionMap acciones, String tecla,
            String nombre, Runnable accion) {
        entrada.put(KeyStroke.getKeyStroke(tecla), nombre);
        acciones.put(nombre, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
    }
}
