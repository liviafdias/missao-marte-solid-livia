package solidexercicio10.model;

/** Astronauta: vale 20 pontos (mesmo valor do código original). */
public class Astronauta extends Passageiro {
    public Astronauta(String nome, int x, int y) {
        super(nome, "Astronauta", x, y);
    }

    @Override
    public int getPontuacao() {
        return 20;
    }

    @Override
    public char getSimbolo() {
        return 'T';
    }
}
