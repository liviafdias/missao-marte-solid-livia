package solidexercicio10.presentation;

import solidexercicio10.model.Asteroide;
import solidexercicio10.model.Inimigo;
import solidexercicio10.model.MapLimits;
import solidexercicio10.model.Missao;
import solidexercicio10.model.Passageiro;

/**
 * Desenha o mapa da missão no console.
 *
 * <p>Usa {@code getSimbolo()} de cada elemento em vez de {@code instanceof}
 * (OCP): um novo tipo de passageiro aparece no mapa sem alterar esta classe.
 * Mantém a orientação e a ordem de prioridade dos símbolos do original.</p>
 */
public class MapRenderer {

    public void desenhar(Missao missao, int pontuacao, String piloto) {
        MapLimits l = missao.getLimites();

        System.out.println();
        System.out.printf("Mapa da Missão (Pontos: %d) - Piloto: %s%n", pontuacao, piloto);
        System.out.print("    ");
        for (int x = l.getMinX(); x <= l.getMaxX(); x++) {
            System.out.printf(" %2d", x);
        }
        System.out.println();
        System.out.print("    ");
        for (int x = l.getMinX(); x <= l.getMaxX(); x++) {
            System.out.print(" __");
        }
        System.out.println();

        for (int y = l.getMinY(); y <= l.getMaxY(); y++) {
            System.out.printf("%3d|", y);
            for (int x = l.getMinX(); x <= l.getMaxX(); x++) {
                System.out.printf(" %2c", simboloEm(missao, x, y));
            }
            System.out.println();
        }

        System.out.println("Legenda: @=Nave, P=Professor, E=Engenheiro, T=Astronauta, #=Asteroide, X=Inimigo, L=Plataforma de Pouso, .=Vazio");
        System.out.println("Comandos: w/s/a/d (mover), c (embarcar), q (sair)");
        listarPassageiros(missao);
    }

    /** Prioridade: nave, passageiro, asteroide, inimigo, plataforma, vazio. */
    private char simboloEm(Missao missao, int x, int y) {
        if (missao.getNave().estaEm(x, y)) {
            return missao.getNave().getSimbolo();
        }
        for (Passageiro p : missao.getPassageiros()) {
            if (p.estaEm(x, y)) return p.getSimbolo();
        }
        for (Asteroide a : missao.getAsteroides()) {
            if (a.estaEm(x, y)) return a.getSimbolo();
        }
        for (Inimigo i : missao.getInimigos()) {
            if (i.estaEm(x, y)) return i.getSimbolo();
        }
        if (x == 0 && y == 0) {
            return 'L';
        }
        return '.';
    }

    private void listarPassageiros(Missao missao) {
        System.out.println("Passageiros na superfície marciana:");
        for (Passageiro p : missao.getPassageiros()) {
            System.out.printf(" - %s (%s) em (%d,%d)%n", p.getNome(), p.getTipo(), p.getX(), p.getY());
        }
    }
}
