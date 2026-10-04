package solidexercicio10.model;

/** Obstáculo fixo. Colidir com ele custa uma vida. */
public class Asteroide extends MapGrid {
    public Asteroide(int x, int y) {
        super(x, y);
    }

    @Override
    public char getSimbolo() {
        return '#';
    }
}
