package solidexercicio10.service;

import java.util.Random;
import solidexercicio10.model.Asteroide;
import solidexercicio10.model.Astronauta;
import solidexercicio10.model.Dificuldade;
import solidexercicio10.model.Engenheiro;
import solidexercicio10.model.Inimigo;
import solidexercicio10.model.MapLimits;
import solidexercicio10.model.Missao;
import solidexercicio10.model.Nave;
import solidexercicio10.model.Passageiro;
import solidexercicio10.model.Professor;

/**
 * Cria missões novas com elementos em posições aleatórias.
 *
 * <p><b>OCP:</b> único lugar do sistema que instancia os tipos concretos
 * de passageiro. Um novo tipo exige uma subclasse de {@link Passageiro} e
 * uma linha em {@link #criarPassageiro}; o restante do jogo não muda.</p>
 */
public class MissionGenerator {
    private static final String ID_NAVE = "A-1";
    private static final int CAPACIDADE_NAVE = 5;

    private final Random random;

    public MissionGenerator(Random random) {
        this.random = random;
    }

    public Missao criar(Dificuldade d, MapLimits limites) {
        Missao missao = new Missao(new Nave(ID_NAVE, CAPACIDADE_NAVE), limites);

        while (missao.getPassageiros().size() < d.getQtdPassageiros()) {
            int[] pos = posicaoLivreAleatoria(missao);
            int indice = missao.getPassageiros().size();
            missao.adicionarPassageiro(criarPassageiro(indice, pos[0], pos[1]));
        }
        while (missao.getAsteroides().size() < d.getQtdAsteroides()) {
            int[] pos = posicaoLivreAleatoria(missao);
            missao.adicionarAsteroide(new Asteroide(pos[0], pos[1]));
        }
        while (missao.getInimigos().size() < d.getQtdInimigos()) {
            int[] pos = posicaoLivreAleatoria(missao);
            missao.adicionarInimigo(new Inimigo(pos[0], pos[1]));
        }
        return missao;
    }

    /** Mesma sequência de passageiros do original. */
    private Passageiro criarPassageiro(int indice, int x, int y) {
        switch (indice % 5) {
            case 0: return new Professor("Dr. Silva", x, y);
            case 1: return new Engenheiro("Eng. Rosa", x, y);
            case 2: return new Professor("Dr. Lima", x, y);
            case 3: return new Engenheiro("Eng. Carlos", x, y);
            default: return new Astronauta("Ast. Maria", x, y);
        }
    }

    /**
     * Sorteia casas até encontrar uma livre, como no original.
     * Limitação mantida: se o mapa não tiver casas livres suficientes
     * (ex.: tamanho 1 em Médio/Difícil), o laço não termina.
     */
    private int[] posicaoLivreAleatoria(Missao m) {
        MapLimits l = m.getLimites();
        while (true) {
            int x = random.nextInt(l.getMaxX() - l.getMinX() + 1) + l.getMinX();
            int y = random.nextInt(l.getMaxY() - l.getMinY() + 1) + l.getMinY();
            if (!m.posicaoOcupada(x, y)) {
                return new int[] {x, y};
            }
        }
    }
}
