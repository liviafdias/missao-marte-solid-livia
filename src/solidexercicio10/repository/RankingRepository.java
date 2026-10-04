package solidexercicio10.repository;

import java.util.List;
import solidexercicio10.model.Ranking;

/**
 * Contrato de persistência do ranking.
 *
 * <p><b>DIP:</b> {@code RankingService} depende só desta interface;
 * apenas {@code Main} conhece a implementação concreta.</p>
 * <p><b>ISP:</b> três operações, todas usadas pelo serviço. Regras como
 * "Top 5" e "recorde" não ficam aqui, ficam em {@code RankingService}.</p>
 */
public interface RankingRepository {
    /** Lê todos os registros salvos (lista vazia se não houver). */
    List<Ranking> carregar();

    /** Substitui o conteúdo salvo pela lista informada. */
    void salvar(List<Ranking> ranking);

    /** Apaga todos os registros. */
    void limpar();
}
