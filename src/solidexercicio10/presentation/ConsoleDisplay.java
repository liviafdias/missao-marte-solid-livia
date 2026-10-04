package solidexercicio10.presentation;

import java.util.List;
import java.util.Optional;
import solidexercicio10.model.Missao;
import solidexercicio10.model.Nave;
import solidexercicio10.model.Passageiro;
import solidexercicio10.model.Ranking;
import solidexercicio10.service.Game;
import solidexercicio10.service.GameResult;
import solidexercicio10.service.GameSession;

/**
 * Todas as mensagens de texto do jogo (menus, status, eventos,
 * estatísticas e ranking). Os textos são os mesmos do original.
 */
public class ConsoleDisplay {
    private static final String LINHA = "================================================================";

    public void exibirBoasVindas() {
        System.out.println(LINHA);
        System.out.println("          MISSÃO MARTE UNIFOR - VERSÃO 10.0 (SOLID)             ");
        System.out.println(LINHA);
        System.out.println("  Pilote sua nave, salve os passageiros e desvie dos perigos!   ");
        System.out.println(LINHA);
    }

    public void exibirMenu() {
        System.out.println("\n--- MENU PRINCIPAL ---");
        System.out.println("1. Iniciar Nova Missão");
        System.out.println("2. Visualizar Ranking Top 5");
        System.out.println("3. Resetar Histórico de Ranking");
        System.out.println("4. Sair do Jogo");
        System.out.println("----------------------");
    }

    public void exibirStatus(GameSession partida) {
        Missao missao = partida.getMissao();
        Nave nave = missao.getNave();
        System.out.printf("Nave em (%d,%d) | Pontos: %d | Vidas: %d | A bordo: %d/%d | Restantes: %d%n",
                nave.getX(), nave.getY(), partida.getPontuacao(), nave.getVidas(),
                nave.getPassageiros().size(), nave.getCapacidade(),
                missao.getPassageiros().size());
    }

    /** Traduz cada evento do turno na mensagem correspondente. */
    public void exibirResultado(GameResult r) {
        for (Game evento : r.getEventos()) {
            switch (evento) {
                case PASSAGEIRO_EMBARCADO:
                    Passageiro p = r.getPassageiroEmbarcado();
                    System.out.printf("Passageiro %s embarcado com sucesso! +%d pontos!%n", p.getNome(), p.getPontuacao());
                    break;
                case SEM_PASSAGEIRO:
                    System.out.println("Nenhum passageiro nesta posição.");
                    break;
                case NAVE_CHEIA:
                    System.out.println("Nave cheia! Não há espaço para mais passageiros.");
                    break;
                case COLISAO:
                    System.out.printf("Alerta! Colisão detectada! Vidas restantes: %d%n", r.getVidasRestantes());
                    break;
                case NAVE_DESTRUIDA:
                    System.out.println("GAME OVER! A nave foi destruída.");
                    break;
                case COMBUSTIVEL_ESGOTADO:
                    System.out.println("Combustível/Pontuação zerada! Missão perdida.");
                    break;
                case RETORNE_A_PLATAFORMA:
                    System.out.println("✨ ALERTA: Todos os passageiros resgatados! Retorne para a Plataforma de Pouso 'L' em (0,0) para completar a missão.");
                    break;
                case MISSAO_CUMPRIDA:
                    System.out.println("\n" + LINHA);
                    System.out.println("🚀 DECOLAGEM AUTORIZADA! Nave acoplada à plataforma em (0,0).");
                    System.out.println("Retornando à órbita marciana com todos os passageiros. Missão cumprida!");
                    System.out.println(LINHA);
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Estatísticas de fim de partida. O recorde é o do ranking
     * <i>antes</i> de registrar esta partida, como no original.
     */
    public void exibirEstatisticas(GameSession partida, Optional<Ranking> recorde) {
        int score = partida.getPontuacao();
        System.out.println("Estatísticas da Partida:");
        System.out.printf(" - Pontuação Final: %d pontos%n", score);
        System.out.printf(" - Movimentos Efetuados: %d%n", partida.getMovimentos());
        System.out.printf(" - Tempo de Jogo: %d segundos%n", partida.getTempoSegundos());
        System.out.printf(" - Passageiros Resgatados: %d%n", partida.getMissao().getNave().getPassageiros().size());

        int pontosRecorde = recorde.map(Ranking::getPontuacao).orElse(0);
        if (score > pontosRecorde && pontosRecorde > 0) {
            System.out.println("🏆 Novo recorde absoluto do sistema!");
        } else if (pontosRecorde > 0) {
            System.out.printf(" - Recorde atual a ser batido: %d pontos (Piloto: %s)%n",
                    pontosRecorde, recorde.get().getNome());
        }
        System.out.println(LINHA);
    }

    public void exibirRanking(List<Ranking> ranking) {
        System.out.println("\n====== RANKING TOP 5 PILOTOS ======");
        if (ranking.isEmpty()) {
            System.out.println(" - Nenhum registro encontrado. Seja o primeiro a jogar!");
        } else {
            int pos = 1;
            for (Ranking entry : ranking) {
                System.out.printf("%d. %s - %d pts | Dificuldade: %s | Coletados: %d | Tempo: %ds | %s%n",
                        pos++, entry.getNome(), entry.getPontuacao(), entry.getDificuldade(),
                        entry.getPassageirosColetados(), entry.getTempoJogo(), entry.getDataHora());
            }
        }
        System.out.println("===================================");
    }

    public void exibirMensagem(String texto) {
        System.out.println(texto);
    }
}
