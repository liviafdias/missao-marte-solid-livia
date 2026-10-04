package solidexercicio10.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import solidexercicio10.model.Dificuldade;
import solidexercicio10.model.Direction;
import solidexercicio10.model.Missao;
import solidexercicio10.model.Nave;
import solidexercicio10.model.Passageiro;
import solidexercicio10.model.Ranking;

/**
 * Regras de uma partida: pontuação, movimentos, tempo, colisões,
 * combustível e vitória.
 *
 * <p><b>SRP / testabilidade:</b> não usa {@code Scanner} nem
 * {@code System.out}. Cada ação devolve um {@link GameResult} e a camada
 * de apresentação decide como exibir. No original toda esta lógica ficava
 * dentro de {@code Main.jogarPartida}, misturada com leitura e impressão.</p>
 */
public class GameSession {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Missao missao;
    private final String piloto;
    private final Dificuldade dificuldade;
    private final Random random;
    private int pontuacao;
    private int movimentos;
    private final long inicioMillis;
    private long fimMillis;
    private boolean ativa = true;
    private boolean vitoria;

    public GameSession(Missao missao, String piloto, Dificuldade dificuldade, Random random) {
        this.missao = missao;
        this.piloto = piloto;
        this.dificuldade = dificuldade;
        this.random = random;
        this.pontuacao = dificuldade.getPontuacaoInicial();
        this.inicioMillis = System.currentTimeMillis();
    }

    /**
     * Move a nave. Como no original, cada comando de movimento custa 1 ponto
     * e conta como movimento mesmo quando a nave está na borda e não sai do lugar.
     */
    public GameResult moverNave(Direction direcao) {
        GameResult resultado = new GameResult();
        missao.getNave().mover(direcao, missao.getLimites());
        pontuacao--;
        movimentos++;
        concluirTurno(resultado);
        return resultado;
    }

    /** Tenta embarcar o passageiro que está na mesma casa da nave. */
    public GameResult embarcarPassageiro() {
        GameResult resultado = new GameResult();
        Passageiro p = missao.passageiroNaPosicao();
        if (p == null) {
            resultado.adicionar(Game.SEM_PASSAGEIRO);
        } else if (missao.embarcarPassageiroNaPosicao()) {
            pontuacao += p.getPontuacao();
            resultado.registrarEmbarque(p);
            resultado.adicionar(Game.PASSAGEIRO_EMBARCADO);
        } else {
            resultado.adicionar(Game.NAVE_CHEIA);
        }
        concluirTurno(resultado);
        return resultado;
    }

    public void abortar() {
        ativa = false;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public boolean isVitoria() {
        return vitoria;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getMovimentos() {
        return movimentos;
    }

    /** Tempo de jogo; após a vitória fica congelado no momento da chegada. */
    public long getTempoSegundos() {
        long fim = vitoria ? fimMillis : System.currentTimeMillis();
        return (fim - inicioMillis) / 1000;
    }

    public Missao getMissao() {
        return missao;
    }

    /** Monta o registro da partida para o ranking. */
    public Ranking gerarRegistroRanking() {
        return new Ranking(
                piloto,
                pontuacao,
                dificuldade,
                missao.getNave().getPassageiros().size(),
                LocalDateTime.now().format(FORMATO_DATA),
                getTempoSegundos());
    }

    /**
     * Fim de turno, na mesma ordem do original: inimigos se movem,
     * verifica colisão, verifica combustível e verifica vitória.
     */
    private void concluirTurno(GameResult r) {
        Nave nave = missao.getNave();
        missao.moverInimigos(random);

        if (missao.verificaColisao()) {
            nave.perderVida();
            if (nave.estaDestruida()) {
                r.adicionar(Game.NAVE_DESTRUIDA);
                ativa = false;
            } else {
                r.adicionar(Game.COLISAO);
            }
        }
        r.registrarVidas(nave.getVidas());

        if (pontuacao <= 0) {
            r.adicionar(Game.COMBUSTIVEL_ESGOTADO);
            ativa = false;
        }

        if (missao.todosEmbarcados() && ativa) {
            if (missao.naveNaPlataforma()) {
                fimMillis = System.currentTimeMillis();
                vitoria = true;
                ativa = false;
                r.adicionar(Game.MISSAO_CUMPRIDA);
            } else {
                r.adicionar(Game.RETORNE_A_PLATAFORMA);
            }
        }
    }
}
