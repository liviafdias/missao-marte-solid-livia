package solidexercicio10.repository;

import java.util.ArrayList;
import java.util.List;
import solidexercicio10.model.Ranking;

/**
 * Implementação em memória do ranking, usada em testes.
 *
 * <p>Mostra o benefício do DIP na prática: {@code RankingService} pode
 * ser testado sem criar arquivos, apenas trocando a implementação
 * passada no construtor.</p>
 */
public class MemoryRankingRepository implements RankingRepository {
    private final List<Ranking> registros = new ArrayList<>();

    @Override
    public List<Ranking> carregar() {
        return new ArrayList<>(registros);
    }

    @Override
    public void salvar(List<Ranking> ranking) {
        registros.clear();
        registros.addAll(ranking);
    }

    @Override
    public void limpar() {
        registros.clear();
    }
}
