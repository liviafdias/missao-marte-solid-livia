package solidexercicio10.model;

/**
 * Níveis de dificuldade com seus parâmetros.
 *
 * <p><b>OCP:</b> no original os valores estavam espalhados em dois
 * {@code switch}/{@code if} da classe Main ({@code definirPontuacaoInicial}
 * e {@code criarNovaMissao}). Agora cada constante carrega os próprios
 * parâmetros; uma nova dificuldade é só uma nova constante.</p>
 */
public enum Dificuldade {
    //      pontos, passageiros, asteroides, inimigos
    FACIL(30, 4, 1, 1),
    MEDIO(20, 5, 2, 2),
    DIFICIL(15, 5, 3, 3);

    private final int pontuacaoInicial;
    private final int qtdPassageiros;
    private final int qtdAsteroides;
    private final int qtdInimigos;

    Dificuldade(int pontuacaoInicial, int qtdPassageiros, int qtdAsteroides, int qtdInimigos) {
        this.pontuacaoInicial = pontuacaoInicial;
        this.qtdPassageiros = qtdPassageiros;
        this.qtdAsteroides = qtdAsteroides;
        this.qtdInimigos = qtdInimigos;
    }

    public int getPontuacaoInicial() {
        return pontuacaoInicial;
    }

    public int getQtdPassageiros() {
        return qtdPassageiros;
    }

    public int getQtdAsteroides() {
        return qtdAsteroides;
    }

    public int getQtdInimigos() {
        return qtdInimigos;
    }

    /** Aceita com ou sem acento; qualquer outro valor vira MEDIO. */
    public static Dificuldade deString(String s) {
        if (s == null) return MEDIO;
        switch (s.trim().toLowerCase()) {
            case "facil":
            case "fácil":
                return FACIL;
            case "dificil":
            case "difícil":
                return DIFICIL;
            default:
                return MEDIO;
        }
    }

    @Override
    public String toString() {
        switch (this) {
            case FACIL: return "Fácil";
            case DIFICIL: return "Difícil";
            default: return "Médio";
        }
    }
}
