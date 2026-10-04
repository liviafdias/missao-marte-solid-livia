package solidexercicio10.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Nave pilotada pelo jogador. Começa na plataforma (0,0) com 3 vidas.
 *
 * <p>Os métodos {@code moveUp/moveDown/moveLeft/moveRight} do original,
 * que não eram usados e ignoravam os limites, foram removidos. A
 * movimentação passa a seguir o contrato {@link Move}.</p>
 */
public class Nave extends MapGrid implements Move {
    private final String id;
    private final int capacidade;
    private int vidas = 3;
    private final List<Passageiro> passageiros = new ArrayList<>();

    public Nave(String id, int capacidade) {
        super(0, 0);
        this.id = id;
        this.capacidade = capacidade;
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

    /** Embarca o passageiro se houver espaço. */
    public boolean embarcar(Passageiro p) {
        if (passageiros.size() < capacidade) {
            passageiros.add(p);
            return true;
        }
        return false;
    }

    public void perderVida() {
        if (vidas > 0) {
            vidas--;
        }
    }

    public boolean estaDestruida() {
        return vidas == 0;
    }

    public String getId() {
        return id;
    }

    public int getVidas() {
        return vidas;
    }

    public int getCapacidade() {
        return capacidade;
    }

    /** Lista somente leitura: só é possível embarcar via {@link #embarcar}. */
    public List<Passageiro> getPassageiros() {
        return Collections.unmodifiableList(passageiros);
    }

    @Override
    public char getSimbolo() {
        return '@';
    }
}
