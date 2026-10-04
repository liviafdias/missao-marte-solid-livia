package solidexercicio10.model;

/**
 * Direções de movimento no mapa.
 *
 * <p>Mantém a orientação do original: o eixo Y cresce para baixo
 * (a linha {@code minY} é desenhada no topo), então CIMA diminui Y.
 * O modelo não conhece teclas; a conversão w/a/s/d fica em
 * {@code ConsoleInput}.</p>
 */
public enum Direction {
    CIMA(0, -1),
    BAIXO(0, 1),
    ESQUERDA(-1, 0),
    DIREITA(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int getDx() {
        return dx;
    }

    public int getDy() {
        return dy;
    }
}
