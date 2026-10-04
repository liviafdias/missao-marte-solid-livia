package solidexercicio10.presentation;

import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;
import solidexercicio10.model.Dificuldade;
import solidexercicio10.model.Direction;
import solidexercicio10.model.MapLimits;
import solidexercicio10.model.Missao;
import solidexercicio10.model.Ranking;
import solidexercicio10.service.GameResult;
import solidexercicio10.service.GameSession;
import solidexercicio10.service.MissionGenerator;
import solidexercicio10.service.RankingService;

/**
 * Conduz o fluxo do jogo: menu, partida, ranking e reset.
 *
 * <p>Não contém regras: lê comandos com {@link ConsoleInput}, delega aos
 * serviços e mostra o resultado com {@link ConsoleDisplay} e
 * {@link MapRenderer}. Corresponde ao laço de {@code main} e ao fluxo de
 * {@code jogarPartida} do original.</p>
 */
public class GameController {
    private final ConsoleInput entrada;
    private final ConsoleDisplay view;
    private final MapRenderer mapaRenderer;
    private final RankingService rankingService;
    private final MissionGenerator missaoFactory;

    public GameController(RankingService rankingService, MissionGenerator missaoFactory, Scanner scanner) {
        this.entrada = new ConsoleInput(scanner);
        this.view = new ConsoleDisplay();
        this.mapaRenderer = new MapRenderer();
        this.rankingService = rankingService;
        this.missaoFactory = missaoFactory;
    }

    public void executar() {
        view.exibirBoasVindas();

        boolean rodando = true;
        while (rodando) {
            view.exibirMenu();
            String opcao = entrada.lerLinha("Escolha uma opção: ", "1");
            switch (opcao) {
                case "1":
                    jogarPartida();
                    break;
                case "2":
                    exibirRanking();
                    break;
                case "3":
                    resetarRanking();
                    break;
                case "4":
                    rodando = false;
                    view.exibirMensagem("\nObrigado por jogar a Missão Marte Unifor!");
                    break;
                default:
                    view.exibirMensagem("Opção inválida. Tente novamente.");
            }
        }
    }

    private void jogarPartida() {
        String piloto = entrada.lerNomePiloto();
        Dificuldade dificuldade = entrada.lerDificuldade();
        MapLimits limites = new MapLimits(entrada.lerTamanhoMapa());

        view.exibirMensagem("\nIniciando missão na dificuldade " + dificuldade + "...");
        view.exibirMensagem("Pressione Enter para decolar!");
        entrada.lerLinha("", "");

        Missao missao = missaoFactory.criar(dificuldade, limites);
        GameSession partida = new GameSession(missao, piloto, dificuldade, new Random());

        while (partida.isAtiva()) {
            mapaRenderer.desenhar(missao, partida.getPontuacao(), piloto);
            view.exibirStatus(partida);

            char tecla = entrada.lerTecla();
            if (tecla == ConsoleInput.SEM_TECLA) {
                continue;
            }

            GameResult resultado;
            Optional<Direction> direcao = entrada.paraDirecao(tecla);
            if (tecla == 'q') {
                view.exibirMensagem("Missão abortada pelo piloto.");
                partida.abortar();
                continue;
            } else if (tecla == 'c') {
                resultado = partida.embarcarPassageiro();
            } else if (direcao.isPresent()) {
                resultado = partida.moverNave(direcao.get());
            } else {
                view.exibirMensagem("Comando inválido.");
                continue;
            }

            view.exibirResultado(resultado);

            if (partida.isVitoria()) {
                finalizarComVitoria(partida);
            }
        }
    }

    /** Estatísticas e, se for o caso, registro no Top 5. */
    private void finalizarComVitoria(GameSession partida) {
        Optional<Ranking> recorde = rankingService.getRecorde();
        view.exibirEstatisticas(partida, recorde);
        try {
            if (rankingService.registrar(partida.gerarRegistroRanking())) {
                view.exibirMensagem("Parabéns! Você entrou para o Top 5 de pilotos!");
            }
        } catch (UncheckedIOException e) {
            view.exibirMensagem("Não foi possível salvar o ranking: " + e.getCause().getMessage());
        }
    }

    private void exibirRanking() {
        view.exibirRanking(rankingService.listarTop());
    }

    private void resetarRanking() {
        if (entrada.confirmar("Você realmente deseja limpar o histórico de ranking? (s/n): ")) {
            try {
                rankingService.resetar();
                view.exibirMensagem("Ranking resetado com sucesso!");
            } catch (UncheckedIOException e) {
                view.exibirMensagem("Erro ao resetar ranking: " + e.getCause().getMessage());
            }
        } else {
            view.exibirMensagem("Operação cancelada.");
        }
    }
}
