package solidexercicio10.model;

/**
 * Perigo móvel. A cada turno anda uma casa em uma direção sorteada,
 * sem sair do mapa.
 *
 * <p>No original o próprio inimigo sorteava a direção com um
 * {@code Random}. Agora quem sorteia é {@link Missao#moverInimigos},
 * e o inimigo apenas cumpre o contrato {@link Move}, igual à nave.</p>
 */
public class Inimigo extends MapGrid implements Move {
    public Inimigo(int x, int y) {
        super(x, y);
    }

    @Override
    public void mover(Direction direcao, MapLimits limites) {
        int novoX = x + direcao.getDx();
        int novoY = y + direcao.getDy();
        if (limites.contem(novoX, novoY)) {
            x = novoX;
            y = novoY;
        }
    }

    @Override
    public char getSimbolo() {
        return 'X';
    }
}
