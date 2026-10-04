package solidexercicio10;

import java.util.Random;
import java.util.Scanner;
import solidexercicio10.presentation.GameController;
import solidexercicio10.repository.JsonRankingRepository;
import solidexercicio10.repository.RankingRepository;
import solidexercicio10.service.MissionGenerator;
import solidexercicio10.service.RankingService;

/**
 * Ponto de entrada e raiz de composição (composition root).
 *
 * <p><b>SRP:</b> só cria os objetos e os conecta. <b>DIP:</b> é o único
 * lugar que conhece a implementação concreta {@link JsonRankingRepository};
 * o resto do sistema enxerga apenas {@link RankingRepository}.</p>
 */
public class Main {
    /** Arquivo separado do original para os dois jogos não sobrescreverem o ranking um do outro. */
    private static final String ARQUIVO_RANKING = "ranking-solid.json";

    public static void main(String[] args) {
        RankingRepository repository = new JsonRankingRepository(ARQUIVO_RANKING);
        RankingService rankingService = new RankingService(repository);
        MissionGenerator missaoFactory = new MissionGenerator(new Random());

        try (Scanner scanner = new Scanner(System.in)) {
            GameController controller = new GameController(rankingService, missaoFactory, scanner);
            controller.executar();
        }
    }
}
