package solidexercicio10.model;

/**
 * Registro imutável de uma partida no ranking.
 *
 * <p>No original era a classe interna {@code Main.RankingEntry}. Fica no
 * pacote model para que service e repository usem o mesmo tipo sem que
 * o domínio dependa de nenhum outro pacote.</p>
 */
public class Ranking {
    private final String nome;
    private final int pontuacao;
    private final Dificuldade dificuldade;
    private final int passageirosColetados;
    private final String dataHora;
    private final long tempoJogo;

    public Ranking(String nome, int pontuacao, Dificuldade dificuldade,
                   int passageirosColetados, String dataHora, long tempoJogo) {
        this.nome = nome;
        this.pontuacao = pontuacao;
        this.dificuldade = dificuldade;
        this.passageirosColetados = passageirosColetados;
        this.dataHora = dataHora;
        this.tempoJogo = tempoJogo;
    }

    public String getNome() {
        return nome;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public int getPassageirosColetados() {
        return passageirosColetados;
    }

    public String getDataHora() {
        return dataHora;
    }

    public long getTempoJogo() {
        return tempoJogo;
    }
}
