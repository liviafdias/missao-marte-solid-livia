package solidexercicio10.model;

/**
 * Base abstrata de tudo que ocupa uma casa do mapa: nave, passageiros,
 * asteroides e inimigos.
 *
 * <p>Centraliza posição, comparação de posição e colisão, que antes
 * estavam duplicadas em {@code Asteroide.colideCom}, {@code Inimigo.colideCom}
 * e {@code Main.posicaoOcupada}.</p>
 */
public abstract class MapGrid implements Coordinates {
    protected int x;
    protected int y;

    protected MapGrid(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getY() {
        return y;
    }

    /** Indica se o elemento está exatamente na casa (x, y). */
    public boolean estaEm(int x, int y) {
        return this.x == x && this.y == y;
    }

    /** Há colisão quando os dois elementos ocupam a mesma casa. */
    public boolean colideCom(Coordinates outro) {
        return outro.getX() == x && outro.getY() == y;
    }

    /**
     * Símbolo usado pela camada de apresentação. Substitui os
     * {@code instanceof} do método {@code desenharMapa} original (OCP).
     */
    public abstract char getSimbolo();
}
