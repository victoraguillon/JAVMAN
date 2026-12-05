package javman.modelo;

public enum Direccion {

    ARRIBA(0, -1),
    ABAJO(0, 1),
    IZQUIERDA(-1, 0),
    DERECHA(1, 0),
    NINGUNA(0, 0);

    private final int dx;
    private final int dy;

    Direccion(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }

    public Direccion opuesta() {
        switch (this) {
            case ARRIBA:
                return ABAJO;
            case ABAJO:
                return ARRIBA;
            case IZQUIERDA:
                return DERECHA;
            case DERECHA:
                return IZQUIERDA;
            default:
                return NINGUNA;
        }
    }
}
