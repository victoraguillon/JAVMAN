package javman.modelo;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Puntaje implements Comparable<Puntaje> {

    private static final DateTimeFormatter FORMATO_FECHA
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String nombre;
    private final int puntos;
    private final int nivel;
    private final long fechaMillis;

    public Puntaje(String nombre, int puntos, int nivel, long fechaMillis) {
        this.nombre = nombre;
        this.puntos = puntos;
        this.nivel = nivel;
        this.fechaMillis = fechaMillis;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getNivel() {
        return nivel;
    }

    public long getFechaMillis() {
        return fechaMillis;
    }

    public String getFechaTexto() {
        return Instant.ofEpochMilli(fechaMillis)
                .atZone(ZoneId.systemDefault())
                .format(FORMATO_FECHA);
    }

    @Override
    public int compareTo(Puntaje otro) {
        int comparacion = Integer.compare(otro.puntos, this.puntos);
        if (comparacion != 0) {
            return comparacion;
        }
        return Long.compare(this.fechaMillis, otro.fechaMillis);
    }
}
