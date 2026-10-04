package solidexercicio10;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import solidexercicio10.model.Asteroide;
import solidexercicio10.model.Astronauta;
import solidexercicio10.model.Dificuldade;
import solidexercicio10.model.Direction;
import solidexercicio10.model.Engenheiro;
import solidexercicio10.model.Inimigo;
import solidexercicio10.model.MapLimits;
import solidexercicio10.model.Missao;
import solidexercicio10.model.Nave;
import solidexercicio10.model.Passageiro;
import solidexercicio10.model.Professor;
import solidexercicio10.model.Ranking;
import solidexercicio10.presentation.ConsoleInput;
import solidexercicio10.repository.JsonRankingRepository;
import solidexercicio10.repository.MemoryRankingRepository;
import solidexercicio10.repository.RankingRepository;
import solidexercicio10.service.Game;
import solidexercicio10.service.GameResult;
import solidexercicio10.service.GameSession;
import solidexercicio10.service.MissionGenerator;
import solidexercicio10.service.RankingService;

/**
 * Testes automatizados sem bibliotecas externas (basta o JDK).
 *
 * <p>Compilar e executar a partir da raiz do projeto:</p>
 * <pre>
 * javac -encoding UTF-8 -d out (todos os .java de src/solidexercicio10 e test/solidexercicio10)
 * java -cp out solidexercicio10.TestesAutomatizados
 * </pre>
 */
public class TestesAutomatizados {
    private static int total;
    private static int falhas;

    public static void main(String[] args) throws Exception {
        testarPassageirosLsp();
        testarNaveRespeitaLimites();
        testarInimigoNuncaSaiDoMapa();
        testarEmbarqueECapacidade();
        testarColisaoEVidas();
        testarVitoria();
        testarRetorneAPlataforma();
        testarCombustivel();
        testarMissionGenerator();
        testarRankingServiceComMemoria();
        testarJsonCompativelComOriginal();
        testarConsoleInputDirecoes();
        testarDificuldade();

        System.out.printf("%n%d verificações, %d falha(s)%n", total, falhas);
        if (falhas > 0) {
            System.exit(1);
        }
    }

    // ----------------------------------------------------------------- model

    private static void testarPassageirosLsp() {
        secao("LSP: subclasses usadas como Passageiro");
        List<Passageiro> lista = Arrays.asList(
                new Professor("P", 1, 1), new Engenheiro("E", 2, 2), new Astronauta("A", 3, 3));
        int soma = 0;
        StringBuilder simbolos = new StringBuilder();
        for (Passageiro p : lista) {
            soma += p.getPontuacao();
            simbolos.append(p.getSimbolo());
        }
        verificar("pontos 10 + 15 + 20 = 45 (valores do original)", soma == 45);
        verificar("símbolos P, E, T", simbolos.toString().equals("PET"));
        verificar("tipo do Engenheiro", lista.get(1).getTipo().equals("Engenheiro"));
    }

    private static void testarNaveRespeitaLimites() {
        secao("Nave: movimento e limites");
        MapLimits limites = new MapLimits(1);
        Nave nave = new Nave("A-1", 5);
        verificar("começa em (0,0)", nave.estaEm(0, 0));
        nave.mover(Direction.CIMA, limites);
        verificar("CIMA diminui Y (tecla w do original)", nave.estaEm(0, -1));
        nave.mover(Direction.CIMA, limites);
        verificar("não passa do limite superior", nave.estaEm(0, -1));
        nave.mover(Direction.DIREITA, limites);
        nave.mover(Direction.DIREITA, limites);
        verificar("não passa do limite direito", nave.estaEm(1, -1));
        boolean imutavel;
        try {
            nave.getPassageiros().add(new Professor("x", 0, 0));
            imutavel = false;
        } catch (UnsupportedOperationException e) {
            imutavel = true;
        }
        verificar("lista de passageiros a bordo é somente leitura", imutavel);
    }

    private static void testarInimigoNuncaSaiDoMapa() {
        secao("Inimigo: 10.000 movimentos aleatórios");
        MapLimits limites = new MapLimits(2);
        Missao missao = new Missao(new Nave("A-1", 5), limites);
        Inimigo inimigo = new Inimigo(2, 2);
        missao.adicionarInimigo(inimigo);
        Random random = new Random(42);
        boolean dentro = true;
        for (int i = 0; i < 10_000; i++) {
            missao.moverInimigos(random);
            dentro &= limites.contem(inimigo.getX(), inimigo.getY());
        }
        verificar("permanece dentro dos limites", dentro);
    }

    private static void testarEmbarqueECapacidade() {
        secao("Missao: embarque e capacidade");
        Nave nave = new Nave("A-1", 1);
        Missao missao = new Missao(nave, new MapLimits(2));
        missao.adicionarPassageiro(new Professor("Dr. A", 0, 0));
        missao.adicionarPassageiro(new Engenheiro("Eng. B", 0, 0));
        verificar("encontra passageiro na posição", missao.passageiroNaPosicao() != null);
        verificar("primeiro embarque aceito", missao.embarcarPassageiroNaPosicao());
        verificar("segundo embarque recusado (nave cheia)", !missao.embarcarPassageiroNaPosicao());
        verificar("passageiro recusado continua no mapa", missao.getPassageiros().size() == 1);
    }

    private static void testarColisaoEVidas() {
        secao("Colisão e vidas");
        Nave nave = new Nave("A-1", 5);
        Missao missao = new Missao(nave, new MapLimits(2));
        missao.adicionarAsteroide(new Asteroide(0, 1));
        missao.adicionarPassageiro(new Professor("Dr. Longe", 2, 2));
        GameSession partida = new GameSession(missao, "Teste", Dificuldade.MEDIO, new Random(1));

        GameResult r1 = partida.moverNave(Direction.BAIXO);
        verificar("colisão gera evento COLISAO", r1.getEventos().contains(Game.COLISAO));
        verificar("restam 2 vidas", r1.getVidasRestantes() == 2);
        partida.embarcarPassageiro();
        GameResult r3 = partida.embarcarPassageiro();
        verificar("terceira colisão destrói a nave", r3.getEventos().contains(Game.NAVE_DESTRUIDA));
        verificar("partida encerrada", !partida.isAtiva() && !partida.isVitoria());
    }

    // --------------------------------------------------------------- service

    private static void testarVitoria() {
        secao("GameSession: vitória");
        Missao missao = new Missao(new Nave("A-1", 5), new MapLimits(2));
        missao.adicionarPassageiro(new Professor("Dr. Silva", 0, 1));
        GameSession partida = new GameSession(missao, "Bocó", Dificuldade.MEDIO, new Random(1));

        partida.moverNave(Direction.BAIXO);
        GameResult embarque = partida.embarcarPassageiro();
        verificar("embarque gera PASSAGEIRO_EMBARCADO",
                embarque.getEventos().contains(Game.PASSAGEIRO_EMBARCADO));
        verificar("embarque pede retorno à plataforma",
                embarque.getEventos().contains(Game.RETORNE_A_PLATAFORMA));
        GameResult volta = partida.moverNave(Direction.CIMA);
        verificar("voltar a (0,0) gera MISSAO_CUMPRIDA", volta.getEventos().contains(Game.MISSAO_CUMPRIDA));
        verificar("pontuação 20 - 1 + 10 - 1 = 28", partida.getPontuacao() == 28);
        verificar("2 movimentos", partida.getMovimentos() == 2);
        verificar("vitória encerra a partida", partida.isVitoria() && !partida.isAtiva());
        Ranking registro = partida.gerarRegistroRanking();
        verificar("registro com nome, pontos e passageiros",
                registro.getNome().equals("Bocó") && registro.getPontuacao() == 28
                        && registro.getPassageirosColetados() == 1);
        verificar("data no formato aaaa-mm-dd hh:mm:ss", registro.getDataHora().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    private static void testarRetorneAPlataforma() {
        secao("GameSession: sem passageiro na posição");
        Missao missao = new Missao(new Nave("A-1", 5), new MapLimits(2));
        missao.adicionarPassageiro(new Professor("Dr. Silva", 2, 2));
        GameSession partida = new GameSession(missao, "T", Dificuldade.FACIL, new Random(1));
        GameResult r = partida.embarcarPassageiro();
        verificar("evento SEM_PASSAGEIRO", r.getEventos().equals(List.of(Game.SEM_PASSAGEIRO)));
        verificar("embarcar não consome ponto", partida.getPontuacao() == 30);
    }

    private static void testarCombustivel() {
        secao("GameSession: combustível");
        Missao missao = new Missao(new Nave("A-1", 5), new MapLimits(3));
        missao.adicionarPassageiro(new Professor("Dr. Longe", 3, 3));
        GameSession partida = new GameSession(missao, "T", Dificuldade.DIFICIL, new Random(1));
        GameResult ultimo = null;
        int jogadas = 0;
        while (partida.isAtiva()) {
            ultimo = partida.moverNave(jogadas % 2 == 0 ? Direction.ESQUERDA : Direction.DIREITA);
            jogadas++;
        }
        verificar("acaba após 15 movimentos no Difícil", jogadas == 15);
        verificar("evento COMBUSTIVEL_ESGOTADO", ultimo.getEventos().contains(Game.COMBUSTIVEL_ESGOTADO));
    }

    private static void testarMissionGenerator() {
        secao("MissionGenerator");
        for (Dificuldade d : Dificuldade.values()) {
            Missao m = new MissionGenerator(new Random(7)).criar(d, new MapLimits(5));
            boolean qtds = m.getPassageiros().size() == d.getQtdPassageiros()
                    && m.getAsteroides().size() == d.getQtdAsteroides()
                    && m.getInimigos().size() == d.getQtdInimigos();
            verificar(d + ": quantidades corretas", qtds);
            verificar(d + ": nave com capacidade 5", m.getNave().getCapacidade() == 5);
            verificar(d + ": ninguém sobre a nave nem sobreposto", semSobreposicao(m));
        }
        Missao m = new MissionGenerator(new Random(7)).criar(Dificuldade.MEDIO, new MapLimits(5));
        List<String> tipos = new ArrayList<>();
        for (Passageiro p : m.getPassageiros()) tipos.add(p.getTipo());
        verificar("sequência Professor, Engenheiro, Professor, Engenheiro, Astronauta",
                tipos.equals(List.of("Professor", "Engenheiro", "Professor", "Engenheiro", "Astronauta")));
    }

    private static boolean semSobreposicao(Missao m) {
        List<String> ocupadas = new ArrayList<>();
        ocupadas.add("0,0");
        List<solidexercicio10.model.MapGrid> todos = new ArrayList<>();
        todos.addAll(m.getPassageiros());
        todos.addAll(m.getAsteroides());
        todos.addAll(m.getInimigos());
        for (solidexercicio10.model.MapGrid e : todos) {
            String chave = e.getX() + "," + e.getY();
            if (ocupadas.contains(chave)) return false;
            ocupadas.add(chave);
        }
        return true;
    }

    private static void testarRankingServiceComMemoria() {
        secao("RankingService com MemoryRankingRepository (DIP)");
        RankingService service = new RankingService(new MemoryRankingRepository());
        verificar("ranking vazio", service.listarTop().isEmpty() && service.getRecorde().isEmpty());
        verificar("pontuação zero não entra", !service.registrar(registro("Zero", 0)));
        int[] pontos = {30, 10, 50, 20, 40};
        for (int p : pontos) service.registrar(registro("P" + p, p));
        verificar("5 registros", service.listarTop().size() == 5);
        verificar("ordenado do maior para o menor", service.listarTop().get(0).getPontuacao() == 50
                && service.listarTop().get(4).getPontuacao() == 10);
        verificar("recorde é 50", service.getRecorde().get().getPontuacao() == 50);
        verificar("10 não entra com Top 5 cheio", !service.isTopScore(10));
        verificar("35 entra", service.registrar(registro("Novo", 35)));
        verificar("continua com 5 e o 10 saiu", service.listarTop().size() == 5
                && service.listarTop().get(4).getPontuacao() == 20);
        service.resetar();
        verificar("reset limpa o ranking", service.listarTop().isEmpty());
    }

    // ------------------------------------------------------------ repository

    private static void testarJsonCompativelComOriginal() throws Exception {
        secao("JsonRankingRepository");
        Path arquivo = Files.createTempFile("ranking", ".json");
        String formatoOriginal = "[{\"name\":\"Ana \\\"Piloto\\\"\",\"score\":42,\"dificuldade\":\"DIFICIL\","
                + "\"passageirosColetados\":5,\"dataHora\":\"2026-10-04 12:00:00\",\"tempoJogo\":31}]";
        Files.write(arquivo, formatoOriginal.getBytes(StandardCharsets.UTF_8));

        RankingRepository repo = new JsonRankingRepository(arquivo.toString());
        List<Ranking> lidos = repo.carregar();
        verificar("lê arquivo gravado pelo jogo original", lidos.size() == 1
                && lidos.get(0).getNome().equals("Ana \"Piloto\"")
                && lidos.get(0).getDificuldade() == Dificuldade.DIFICIL
                && lidos.get(0).getTempoJogo() == 31);

        repo.salvar(lidos);
        String regravado = new String(Files.readAllBytes(arquivo), StandardCharsets.UTF_8);
        verificar("grava no mesmo formato do original", regravado.equals(formatoOriginal));

        repo.limpar();
        verificar("limpar apaga o arquivo", !Files.exists(arquivo) && repo.carregar().isEmpty());
    }

    // ---------------------------------------------------------- presentation

    private static void testarConsoleInputDirecoes() {
        secao("ConsoleInput: teclas");
        ConsoleInput in = new ConsoleInput(new java.util.Scanner(""));
        verificar("w = CIMA", in.paraDirecao('w').get() == Direction.CIMA);
        verificar("s = BAIXO", in.paraDirecao('s').get() == Direction.BAIXO);
        verificar("a = ESQUERDA", in.paraDirecao('a').get() == Direction.ESQUERDA);
        verificar("d = DIREITA", in.paraDirecao('d').get() == Direction.DIREITA);
        verificar("c não é direção", in.paraDirecao('c').isEmpty());
    }

    private static void testarDificuldade() {
        secao("Dificuldade");
        verificar("aceita acento", Dificuldade.deString("Difícil") == Dificuldade.DIFICIL);
        verificar("valor desconhecido vira Médio", Dificuldade.deString("xyz") == Dificuldade.MEDIO);
        verificar("pontuação inicial 30/20/15", Dificuldade.FACIL.getPontuacaoInicial() == 30
                && Dificuldade.MEDIO.getPontuacaoInicial() == 20 && Dificuldade.DIFICIL.getPontuacaoInicial() == 15);
        verificar("exibição com acento", Dificuldade.FACIL.toString().equals("Fácil"));
    }

    // ------------------------------------------------------------- auxiliares

    private static Ranking registro(String nome, int pontos) {
        return new Ranking(nome, pontos, Dificuldade.MEDIO, 1, "2026-10-04 12:00:00", 10);
    }

    private static void secao(String nome) {
        System.out.println("\n[" + nome + "]");
    }

    private static void verificar(String descricao, boolean ok) {
        total++;
        if (!ok) falhas++;
        System.out.println((ok ? "  OK    " : "  FALHA ") + descricao);
    }
}
