package solidexercicio10.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import solidexercicio10.model.Ranking;
import solidexercicio10.repository.RankingRepository;

/**
 * Regras do ranking: Top 5, recorde e quando uma pontuação entra.
 *
 * <p><b>DIP:</b> depende apenas do contrato {@link RankingRepository}.
 * Trocar o arquivo JSON por banco de dados ou memória não altera esta
 * classe. <b>SRP:</b> o repositório só lê e grava; as regras ficam aqui.</p>
 */
public class RankingService {
    private static final int LIMITE = 5;

    private final RankingRepository repository;

    public RankingService(RankingRepository repository) {
        this.repository = repository;
    }

    /** Ranking ordenado da maior para a menor pontuação, até 5 registros. */
    public List<Ranking> listarTop() {
        return repository.carregar().stream()
                .sorted(Comparator.comparingInt(Ranking::getPontuacao).reversed())
                .limit(LIMITE)
                .collect(Collectors.toList());
    }

    /** Primeiro colocado, se existir. */
    public Optional<Ranking> getRecorde() {
        List<Ranking> top = listarTop();
        return top.isEmpty() ? Optional.empty() : Optional.of(top.get(0));
    }

    /** Entra no Top 5 se ainda há vaga ou se supera o último colocado. */
    public boolean isTopScore(int pontuacao) {
        List<Ranking> top = listarTop();
        if (top.size() < LIMITE) {
            return true;
        }
        return pontuacao > top.get(top.size() - 1).getPontuacao();
    }

    /**
     * Registra a partida se a pontuação for positiva e entrar no Top 5.
     *
     * @return {@code true} se o registro entrou no ranking
     */
    public boolean registrar(Ranking e) {
        if (e.getPontuacao() <= 0 || !isTopScore(e.getPontuacao())) {
            return false;
        }
        List<Ranking> todos = repository.carregar();
        todos.add(e);
        List<Ranking> top = todos.stream()
                .sorted(Comparator.comparingInt(Ranking::getPontuacao).reversed())
                .limit(LIMITE)
                .collect(Collectors.toList());
        repository.salvar(top);
        return true;
    }

    public void resetar() {
        repository.limpar();
    }
}
