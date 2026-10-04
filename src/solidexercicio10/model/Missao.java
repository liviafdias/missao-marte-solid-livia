package solidexercicio10.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Estado de uma missão: a nave, os limites do mapa e os elementos
 * espalhados pela superfície.
 *
 * <p>Recebeu do Main original a regra {@code posicaoOcupada} e a
 * verificação de chegada à plataforma, que são conhecimento do domínio.</p>
 */
public class Missao {
    /**
     * Ordem de sorteio usada no movimento dos inimigos. Reproduz o
     * {@code switch (random.nextInt(4))} do Inimigo original:
     * 0 = x+1, 1 = x-1, 2 = y+1, 3 = y-1.
     */
    private static final Direction[] ORDEM_SORTEIO = {
            Direction.DIREITA, Direction.ESQUERDA, Direction.BAIXO, Direction.CIMA
    };

    private final Nave nave;
    private final MapLimits limites;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final List<Inimigo> inimigos = new ArrayList<>();

    public Missao(Nave nave, MapLimits limites) {
        this.nave = nave;
        this.limites = limites;
    }

    public void adicionarPassageiro(Passageiro p) {
        passageiros.add(p);
    }

    public void adicionarAsteroide(Asteroide a) {
        asteroides.add(a);
    }

    public void adicionarInimigo(Inimigo i) {
        inimigos.add(i);
    }

    /** Passageiro na mesma casa da nave, ou {@code null}. */
    public Passageiro passageiroNaPosicao() {
        for (Passageiro p : passageiros) {
            if (p.colideCom(nave)) return p;
        }
        return null;
    }

    /** Embarca o passageiro da casa atual, se houver espaço na nave. */
    public boolean embarcarPassageiroNaPosicao() {
        Iterator<Passageiro> it = passageiros.iterator();
        while (it.hasNext()) {
            Passageiro p = it.next();
            if (p.colideCom(nave)) {
                boolean ok = nave.embarcar(p);
                if (ok) it.remove();
                return ok;
            }
        }
        return false;
    }

    /** Cada inimigo anda uma casa em direção sorteada, sem sair do mapa. */
    public void moverInimigos(Random random) {
        for (Inimigo i : inimigos) {
            i.mover(ORDEM_SORTEIO[random.nextInt(ORDEM_SORTEIO.length)], limites);
        }
    }

    public boolean verificaColisao() {
        for (Asteroide a : asteroides) {
            if (a.colideCom(nave)) return true;
        }
        for (Inimigo i : inimigos) {
            if (i.colideCom(nave)) return true;
        }
        return false;
    }

    public boolean todosEmbarcados() {
        return passageiros.isEmpty();
    }

    /** A plataforma de pouso fica sempre em (0,0). */
    public boolean naveNaPlataforma() {
        return nave.estaEm(0, 0);
    }

    /** Verdadeiro se a casa já tem nave, passageiro, asteroide ou inimigo. */
    public boolean posicaoOcupada(int x, int y) {
        if (nave.estaEm(x, y)) return true;
        for (Passageiro p : passageiros) {
            if (p.estaEm(x, y)) return true;
        }
        for (Asteroide a : asteroides) {
            if (a.estaEm(x, y)) return true;
        }
        for (Inimigo i : inimigos) {
            if (i.estaEm(x, y)) return true;
        }
        return false;
    }

    public Nave getNave() {
        return nave;
    }

    public MapLimits getLimites() {
        return limites;
    }

    public List<Passageiro> getPassageiros() {
        return passageiros;
    }

    public List<Asteroide> getAsteroides() {
        return asteroides;
    }

    public List<Inimigo> getInimigos() {
        return inimigos;
    }
}
