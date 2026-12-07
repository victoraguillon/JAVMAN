package javman.vista;

import java.io.ByteArrayOutputStream;
import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Efectos de sonido sintetizados en tiempo de ejecucion. No usa archivos de
 * audio: genera las ondas y las reproduce con javax.sound.sampled. Si la
 * maquina no tiene salida de audio, el juego sigue funcionando en silencio.
 */
public final class Sonido {

    public enum Efecto {
        INICIO, CHOMP, POWER, FANTASMA, FRUTA, MUERTE, NIVEL, VIDA_EXTRA
    }

    private static final float FRECUENCIA = 22050f;
    private static final AudioFormat FORMATO = new AudioFormat(
            FRECUENCIA, 16, 1, true, false);
    private static final Map<Efecto, Clip> CLIPS = new EnumMap<>(Efecto.class);

    private static boolean silencio;
    private static boolean disponible = true;
    private static int contadorChomp;

    private Sonido() {
    }

    public static synchronized void reproducir(Efecto efecto) {
        if (silencio || !disponible) {
            return;
        }
        try {
            Clip clip = CLIPS.get(efecto);
            if (clip == null) {
                byte[] datos = generar(efecto);
                clip = AudioSystem.getClip();
                clip.open(FORMATO, datos, 0, datos.length);
                CLIPS.put(efecto, clip);
            }
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (Exception | LinkageError e) {
            disponible = false;
        }
    }

    public static synchronized void alternarSilencio() {
        silencio = !silencio;
        if (silencio) {
            for (Clip clip : CLIPS.values()) {
                clip.stop();
            }
        }
    }

    public static boolean isSilencio() {
        return silencio;
    }

    private static byte[] generar(Efecto efecto) {
        Pista pista = new Pista();
        switch (efecto) {
            case INICIO:
                pista.nota(494, 115, 0.22, true);
                pista.nota(988, 115, 0.22, true);
                pista.nota(740, 115, 0.22, true);
                pista.nota(622, 115, 0.22, true);
                pista.nota(988, 115, 0.22, true);
                pista.nota(740, 115, 0.22, true);
                pista.nota(622, 115, 0.22, true);
                pista.nota(523, 115, 0.22, true);
                pista.nota(1047, 115, 0.22, true);
                pista.nota(784, 115, 0.22, true);
                pista.nota(659, 115, 0.22, true);
                pista.nota(1047, 115, 0.22, true);
                pista.nota(784, 115, 0.22, true);
                pista.nota(659, 115, 0.22, true);
                pista.nota(494, 115, 0.22, true);
                pista.nota(988, 115, 0.22, true);
                pista.nota(740, 115, 0.22, true);
                pista.nota(622, 115, 0.22, true);
                pista.nota(988, 115, 0.22, true);
                pista.nota(740, 230, 0.22, true);
                break;
            case CHOMP:
                if ((contadorChomp++ & 1) == 0) {
                    pista.nota(320, 45, 0.18, true);
                    pista.nota(210, 45, 0.18, true);
                } else {
                    pista.nota(210, 45, 0.18, true);
                    pista.nota(320, 45, 0.18, true);
                }
                break;
            case POWER:
                pista.barrido(140, 90, 170, 0.20, true);
                pista.silencio(35);
                pista.barrido(90, 150, 120, 0.18, true);
                break;
            case FANTASMA:
                pista.nota(440, 55, 0.20, true);
                pista.nota(660, 55, 0.20, true);
                pista.nota(880, 55, 0.20, true);
                pista.nota(1320, 90, 0.20, true);
                break;
            case FRUTA:
                pista.nota(880, 70, 0.20, false);
                pista.silencio(25);
                pista.nota(1320, 105, 0.20, false);
                break;
            case MUERTE:
                pista.barrido(700, 70, 950, 0.22, true);
                break;
            case NIVEL:
                pista.nota(523, 85, 0.20, true);
                pista.nota(659, 85, 0.20, true);
                pista.nota(784, 85, 0.20, true);
                pista.nota(1047, 150, 0.20, true);
                break;
            case VIDA_EXTRA:
                pista.nota(660, 75, 0.20, true);
                pista.nota(880, 75, 0.20, true);
                pista.nota(1100, 75, 0.20, true);
                pista.nota(1320, 130, 0.20, true);
                break;
            default:
                pista.silencio(50);
                break;
        }
        return pista.toByteArray();
    }

    private static final class Pista {

        private final ByteArrayOutputStream salida = new ByteArrayOutputStream();

        void nota(double hz, double milisegundos, double volumen,
                boolean cuadrada) {
            int muestras = (int) (FRECUENCIA * milisegundos / 1000.0);
            double fase = 0.0;
            for (int i = 0; i < muestras; i++) {
                double onda = cuadrada
                        ? (Math.sin(fase) >= 0.0 ? 1.0 : -1.0)
                        : Math.sin(fase);
                escribir(onda, i, muestras, volumen);
                fase += 2.0 * Math.PI * hz / FRECUENCIA;
            }
        }

        void barrido(double hzInicio, double hzFin, double milisegundos,
                double volumen, boolean cuadrada) {
            int muestras = (int) (FRECUENCIA * milisegundos / 1000.0);
            double fase = 0.0;
            for (int i = 0; i < muestras; i++) {
                double avance = muestras <= 1 ? 1.0 : (double) i / (muestras - 1);
                double hz = hzInicio + (hzFin - hzInicio) * avance;
                double onda = cuadrada
                        ? (Math.sin(fase) >= 0.0 ? 1.0 : -1.0)
                        : Math.sin(fase);
                escribir(onda, i, muestras, volumen);
                fase += 2.0 * Math.PI * hz / FRECUENCIA;
            }
        }

        void silencio(double milisegundos) {
            int muestras = (int) (FRECUENCIA * milisegundos / 1000.0);
            for (int i = 0; i < muestras; i++) {
                escribir(0.0, i, muestras, 1.0);
            }
        }

        private void escribir(double onda, int i, int muestras,
                double volumen) {
            double ataque = Math.min(1.0, i / (FRECUENCIA * 0.004));
            double liberacion = Math.min(1.0,
                    (muestras - i) / (FRECUENCIA * 0.012));
            double envolvente = Math.max(0.0, Math.min(ataque, liberacion));
            short valor = (short) (onda * envolvente * volumen
                    * Short.MAX_VALUE);
            salida.write(valor & 0xFF);
            salida.write((valor >> 8) & 0xFF);
        }

        byte[] toByteArray() {
            return salida.toByteArray();
        }
    }
}
